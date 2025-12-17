package ch.epfl.cs107.icmaze.actor.enemies;

import ch.epfl.cs107.icmaze.Difficulty;
import ch.epfl.cs107.icmaze.RandomGenerator;
import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.util.Cooldown;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

/**
 * Le monstre tronc (LogMonster) est un ennemi capable de naviguer dans les labyrinthes.
 *
 * Il possède trois états distincts:
 * - SLEEPING: Endormi, inoffensif, tourne sur lui-même
 * - RANDOM_WALKING: Se déplace aléatoirement dans le labyrinthe
 * - TARGET_WALKING: Poursuit activement le joueur via le plus court chemin
 *
 * Les transitions entre états dépendent du niveau de difficulté de l'aire:
 * - Plus l'aire est difficile, plus les monstres sont actifs
 * - Plus l'aire est difficile, moins ils se rendorment
 */
public class LogMonster extends PathFinderEnemy {

    // ===== ÉNUMÉRATION DES ÉTATS =====

    /**
     * États possibles du monstre tronc.
     */
    public enum State {
        /** Endormi - tourne sur place, inoffensif */
        SLEEPING,
        /** Déplacement aléatoire - explore le labyrinthe */
        RANDOM_WALKING,
        /** Poursuite ciblée - traque le joueur */
        TARGET_WALKING
    }

    // ===== CONSTANTES =====

    /** Points de vie maximum du monstre tronc */
    private static final int MAX_HEALTH_POINTS = 3;

    /** Rayon de perception (en cellules) */
    private static final int PERCEPTION_RADIUS = 5;

    /** Durée d'animation */
    private static final int ANIMATION_DURATION = 12;

    /** Dégâts infligés au joueur par attaque */
    private static final int ATTACK_DAMAGE = 1;

    /** Temps d'attente pour la réorientation (en secondes) */
    private static final float REORIENTATION_COOLDOWN = 0.75f;

    /** Temps d'attente pour les transitions d'état (en secondes) */
    private static final float TRANSITION_COOLDOWN = 3.0f;

    // ===== ATTRIBUTS =====

    /** État actuel du monstre */
    private State state;

    /** Niveau de difficulté de l'aire (affecte les probabilités de transition) */
    private int difficulty;

    /** Compteur pour la réorientation */
    private Cooldown reorientationCooldown;

    /** Compteur pour les transitions d'état */
    private Cooldown transitionCooldown;

    /** Animation pour l'état de poursuite ciblée */
    private OrientedAnimation targetAnimation;

    /** Animation pour l'état de déplacement aléatoire */
    private OrientedAnimation randomAnimation;

    /** Animation pour l'état endormi */
    private OrientedAnimation sleepingAnimation;

    /** Handler pour les interactions */
    private final LogMonsterInteractionHandler handler;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur du monstre tronc.
     *
     * @param area L'aire dans laquelle le monstre évolue
     * @param orientation L'orientation initiale
     * @param position La position initiale
     * @param initialState L'état initial du monstre
     * @param difficulty Le niveau de difficulté de l'aire
     */
    public LogMonster(Area area, Orientation orientation, DiscreteCoordinates position,
                      State initialState, int difficulty) {
        super(area, orientation, position, PERCEPTION_RADIUS);

        this.state = initialState;
        this.difficulty = difficulty;
        this.handler = new LogMonsterInteractionHandler();

        // Initialiser les cooldowns
        this.reorientationCooldown = new Cooldown(REORIENTATION_COOLDOWN);
        this.transitionCooldown = new Cooldown(TRANSITION_COOLDOWN);

        // Créer les animations
        createAnimations();
    }

    /**
     * Crée toutes les animations du monstre tronc.
     */
    private void createAnimations() {
        Vector anchor = new Vector(-0.5f, -0.5f);

        // Animation de poursuite ciblée
        Orientation[] targetOrders = {
                Orientation.DOWN, Orientation.UP,
                Orientation.RIGHT, Orientation.LEFT
        };
        targetAnimation = new OrientedAnimation(
                "icmaze/logMonster",
                ANIMATION_DURATION / 3,
                this,
                anchor,
                targetOrders,
                4, 2, 2, 32, 32,
                true
        );

        // Animation de déplacement aléatoire
        Orientation[] randomOrders = {
                Orientation.DOWN, Orientation.UP,
                Orientation.RIGHT, Orientation.LEFT
        };
        randomAnimation = new OrientedAnimation(
                "icmaze/logMonster_random",
                ANIMATION_DURATION / 3,
                this,
                anchor,
                randomOrders,
                4, 2, 2, 32, 32,
                true
        );

        // Animation de sommeil
        Orientation[] sleepOrders = {
                Orientation.DOWN, Orientation.LEFT,
                Orientation.UP, Orientation.RIGHT
        };
        sleepingAnimation = new OrientedAnimation(
                "icmaze/logMonster.sleeping",
                ANIMATION_DURATION / 3,
                this,
                anchor,
                sleepOrders,
                4, 2, 2, 32, 32,
                true
        );
    }

    // ===== IMPLÉMENTATION DES MÉTHODES ABSTRAITES =====

    /**
     * Retourne le nombre maximal de points de vie.
     *
     * @return MAX_HEALTH_POINTS
     */
    @Override
    public int getMaxHealthPoints() {
        return MAX_HEALTH_POINTS;
    }

    /**
     * Détermine la prochaine orientation selon l'état actuel.
     *
     * @return La prochaine orientation ou null
     */
    @Override
    protected Orientation getNextOrientation() {
        switch (state) {
            case SLEEPING:
                // Quand endormi, tourne à gauche
                return getOrientation().hisLeft();

            case RANDOM_WALKING:
                // Orientation aléatoire
                Orientation[] orientations = Orientation.values();
                return orientations[RandomGenerator.rng.nextInt(orientations.length)];

            case TARGET_WALKING:
                // Suivre le chemin vers la cible
                return getOrientationTowardsTarget();

            default:
                return null;
        }
    }

    // ===== LOGIQUE DE MISE À JOUR =====

    /**
     * Met à jour le monstre tronc à chaque frame.
     * Gère les comportements selon l'état et les transitions.
     *
     * @param deltaTime Le temps écoulé depuis la dernière frame
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        // Si mort ou en train de mourir, ne rien faire
        if (isDead() || isDying()) {
            return;
        }

        // Mettre à jour l'animation courante
        getCurrentAnimation().update(deltaTime);

        // Comportement selon l'état
        switch (state) {
            case SLEEPING:
                updateSleeping(deltaTime);
                break;
            case RANDOM_WALKING:
                updateRandomWalking(deltaTime);
                break;
            case TARGET_WALKING:
                updateTargetWalking(deltaTime);
                break;
        }
    }

    /**
     * Comportement à l'état endormi.
     * Tourne périodiquement et peut transiter vers RANDOM_WALKING.
     */
    private void updateSleeping(float deltaTime) {
        // Tourner périodiquement à gauche
        if (reorientationCooldown.ready(deltaTime)) {
            orientate(getOrientation().hisLeft());
        }

        // Possibilité de se réveiller
        if (transitionCooldown.ready(deltaTime)) {
            double pTransition = calculateTransitionProbability();
            if (RandomGenerator.rng.nextDouble() < pTransition) {
                state = State.RANDOM_WALKING;
            }
        }
    }

    /**
     * Comportement à l'état de déplacement aléatoire.
     * Se déplace au hasard et peut transiter vers TARGET_WALKING si cible détectée.
     */
    private void updateRandomWalking(float deltaTime) {
        // Changer d'orientation et se déplacer périodiquement
        if (reorientationCooldown.ready(deltaTime)) {
            Orientation newOrientation = getNextOrientation();
            orientateAndMove(newOrientation, MOVE_DURATION);
        }

        // Si une cible est en vue, possibilité de passer en mode poursuite
        if (transitionCooldown.ready(deltaTime) && hasTarget()) {
            double pTransition = calculateTransitionProbability();
            if (RandomGenerator.rng.nextDouble() < pTransition) {
                state = State.TARGET_WALKING;
            }
        }
    }

    /**
     * Comportement à l'état de poursuite ciblée.
     * Traque le joueur et peut retomber endormi.
     */
    private void updateTargetWalking(float deltaTime) {
        // Si plus de cible, repasser en mode aléatoire
        if (!hasTarget()) {
            state = State.RANDOM_WALKING;
            return;
        }

        // Se déplacer vers la cible
        if (reorientationCooldown.ready(deltaTime)) {
            Orientation newOrientation = getOrientationTowardsTarget();
            if (newOrientation != null) {
                orientateAndMove(newOrientation, MOVE_DURATION);
            }
        }

        // Possibilité de se rendormir (probabilité inverse)
        if (transitionCooldown.ready(deltaTime)) {
            double pTransition = calculateTransitionProbability();
            double pSleep = 1.0 - pTransition;
            if (RandomGenerator.rng.nextDouble() < pSleep) {
                state = State.SLEEPING;
                clearTarget();
            }
        }
    }

    /**
     * Calcule la probabilité de transition entre états.
     * Dépend du niveau de difficulté de l'aire.
     *
     * @return La probabilité de transition (entre 0 et 1)
     */
    private double calculateTransitionProbability() {
        // Plus l'aire est difficile (difficulty faible), plus pTransition est élevé
        return (double) Difficulty.HARDEST / difficulty;
    }

    // ===== DESSIN =====

    /**
     * Dessine le monstre tronc avec l'animation appropriée à son état.
     *
     * @param canvas Le canvas sur lequel dessiner
     */
    @Override
    protected void drawEnemy(Canvas canvas) {
        getCurrentAnimation().draw(canvas);
    }

    /**
     * Retourne l'animation correspondant à l'état actuel.
     *
     * @return L'animation courante
     */
    private OrientedAnimation getCurrentAnimation() {
        switch (state) {
            case SLEEPING:
                return sleepingAnimation;
            case RANDOM_WALKING:
                return randomAnimation;
            case TARGET_WALKING:
            default:
                return targetAnimation;
        }
    }

    // ===== INTERACTIONS =====

    /**
     * Gère l'interaction avec une autre entité.
     *
     * @param other L'entité avec laquelle interagir
     * @param isCellInteraction true si interaction de contact
     */
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(handler, isCellInteraction);
    }

    /**
     * Vérifie si le monstre peut interagir (pas endormi).
     *
     * @return true si le monstre n'est pas endormi
     */
    public boolean canInteract() {
        return state != State.SLEEPING;
    }

    /**
     * Les monstres troncs veulent des interactions de contact quand ils ne dorment pas.
     */
    @Override
    public boolean wantsCellInteraction() {
        return canInteract();
    }

    /**
     * Les monstres troncs veulent des interactions à distance pour détecter le joueur.
     */
    @Override
    public boolean wantsViewInteraction() {
        return true;  // Toujours, pour pouvoir détecter le joueur
    }

    // ===== GETTERS / SETTERS =====

    /**
     * Retourne l'état actuel du monstre.
     *
     * @return L'état courant
     */
    public State getState() {
        return state;
    }

    /**
     * Force le monstre à s'endormir (utilisé quand le boss est vaincu).
     */
    public void forceSleep() {
        state = State.SLEEPING;
        clearTarget();
    }

    // ===== CLASSE INTERNE: GESTIONNAIRE D'INTERACTIONS =====

    /**
     * Gestionnaire d'interactions spécifique au monstre tronc.
     * Gère les interactions avec le joueur.
     */
    private class LogMonsterInteractionHandler implements ICMazeInteractionVisitor {

        /**
         * Interaction avec un joueur.
         * - À distance: mémoriser comme cible
         * - De contact: infliger des dégâts si en face
         *
         * @param player Le joueur avec qui interagir
         * @param isCellInteraction true si interaction de contact
         */
        @Override
        public void interactWith(ICMazePlayer player, boolean isCellInteraction) {
            // Ne pas interagir si endormi
            if (state == State.SLEEPING) {
                return;
            }

            if (isCellInteraction) {
                // Interaction de contact: attaquer si en face
                if (isTargetInFront()) {
                    player.takeDamage(ATTACK_DAMAGE);
                }
            } else {
                // Interaction à distance: mémoriser la cible
                setTarget(player);
            }
        }

        // Les autres méthodes par défaut ne font rien
    }
}