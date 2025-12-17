package ch.epfl.cs107.icmaze.actor.enemies;

import ch.epfl.cs107.icmaze.actor.util.Cooldown;
import ch.epfl.cs107.icmaze.actor.Health;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

/**
 * Classe abstraite représentant un ennemi dans le jeu ICMaze.
 *
 * Un ennemi est caractérisé par:
 * - Des points de vie (HP) qui diminuent quand il subit des dégâts
 * - Un nombre maximal de points de vie (défini par les sous-classes)
 * - Une période d'immunité après avoir subi des dégâts
 * - Une animation de mort (nuage de disparition)
 *
 * Les ennemis sont des acteurs mobiles capables d'interagir avec d'autres entités.
 */
public abstract class Enemy extends MovableAreaEntity implements Interactor, Interactable {

    // ===== CONSTANTES =====

    /** Durée de l'animation de disparition en frames */
    private static final int VANISH_ANIMATION_DURATION = 24;

    /** Durée de la période d'immunité après avoir subi des dégâts */
    private static final float IMMUNITY_DURATION = 0.5f;

    // ===== ATTRIBUTS =====

    /** Points de vie actuels de l'ennemi */
    private int healthPoints;

    /** Barre de vie graphique de l'ennemi */
    private Health healthBar;

    /** Indique si l'ennemi est en train de mourir (animation de disparition) */
    private boolean isDying;

    /** Indique si l'ennemi est mort et doit être supprimé */
    private boolean isDead;

    /** Animation de disparition (nuage) jouée à la mort */
    private Animation vanishAnimation;

    /** Compteur pour la période d'immunité */
    private Cooldown immunityCooldown;

    /** Indique si l'ennemi est actuellement en période d'immunité */
    private boolean isImmune;

    /** Compteur de frames pour l'effet de clignotement pendant l'immunité */
    private int immunityBlinkCounter;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur de la classe Enemy.
     *
     * @param area L'aire dans laquelle l'ennemi évolue
     * @param orientation L'orientation initiale de l'ennemi
     * @param position La position initiale de l'ennemi (coordonnées discrètes)
     */
    public Enemy(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);

        // Initialiser les points de vie au maximum
        this.healthPoints = getMaxHealthPoints();

        // Créer la barre de vie (rouge car ennemi = pas amical)
        this.healthBar = new Health(
                this,
                ch.epfl.cs107.play.math.Transform.I.translated(0, 1.75f),
                getMaxHealthPoints(),
                false  // false = ennemi, donc barre rouge
        );

        // États initiaux
        this.isDying = false;
        this.isDead = false;
        this.isImmune = false;
        this.immunityBlinkCounter = 0;

        // Cooldown pour l'immunité
        this.immunityCooldown = new Cooldown(IMMUNITY_DURATION);

        // Créer l'animation de disparition (nuage)
        createVanishAnimation();
    }

    // ===== MÉTHODES ABSTRAITES =====

    /**
     * Retourne le nombre maximal de points de vie de l'ennemi.
     * Cette méthode doit être implémentée par chaque sous-classe car
     * chaque type d'ennemi peut avoir un nombre de HP différent.
     *
     * @return Le nombre maximal de points de vie
     */
    public abstract int getMaxHealthPoints();

    // ===== MÉTHODES DE GESTION DES DÉGÂTS =====

    /**
     * Inflige des dégâts à l'ennemi.
     * L'ennemi perd des points de vie sauf s'il est en période d'immunité.
     * Si les HP tombent à 0 ou moins, l'ennemi commence à mourir.
     *
     * @param damage Le nombre de points de dégâts à infliger
     */
    public void takeDamage(int damage) {
        // Ne pas infliger de dégâts si l'ennemi est immunisé ou déjà en train de mourir
        if (isImmune || isDying || isDead) {
            return;
        }

        // Réduire les points de vie
        healthPoints -= damage;
        healthBar.decrease(damage);

        // Activer la période d'immunité
        isImmune = true;
        immunityCooldown.reset();

        // Vérifier si l'ennemi doit mourir
        if (healthPoints <= 0) {
            startDying();
        }
    }

    /**
     * Démarre la séquence de mort de l'ennemi.
     * L'animation de disparition est lancée et l'ennemi sera supprimé
     * une fois l'animation terminée.
     */
    private void startDying() {
        isDying = true;
        if (vanishAnimation != null) {
            vanishAnimation.reset();
        }
    }

    /**
     * Crée l'animation de disparition (nuage de fumée).
     */
    private void createVanishAnimation() {
        vanishAnimation = new Animation(
                VANISH_ANIMATION_DURATION / 7,
                Sprite.extractSprites(
                        "icmaze/vanish",
                        7,
                        2, 2,
                        this,
                        new Vector(-0.5f, 0f),
                        32, 32
                ),
                false  // Ne pas boucler l'animation
        );
    }

    // ===== MÉTHODES DE MISE À JOUR =====

    /**
     * Met à jour l'état de l'ennemi à chaque frame.
     * Gère l'immunité, l'animation de mort et la suppression de l'ennemi.
     *
     * @param deltaTime Le temps écoulé depuis la dernière mise à jour
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        // Gérer la période d'immunité
        if (isImmune) {
            immunityBlinkCounter++;
            if (immunityCooldown.ready(deltaTime)) {
                isImmune = false;
                immunityBlinkCounter = 0;
            }
        }

        // Gérer l'animation de mort
        if (isDying) {
            vanishAnimation.update(deltaTime);
            if (vanishAnimation.isCompleted()) {
                isDead = true;
                // Supprimer l'ennemi de l'aire
                getOwnerArea().unregisterActor(this);
            }
        }
    }

    /**
     * Dessine l'ennemi sur le canvas.
     * Applique un effet de clignotement pendant la période d'immunité.
     *
     * @param canvas Le canvas sur lequel dessiner
     */
    @Override
    public void draw(Canvas canvas) {
        // Si en train de mourir, dessiner l'animation de disparition
        if (isDying) {
            vanishAnimation.draw(canvas);
            return;
        }

        // Effet de clignotement pendant l'immunité (dessiner une frame sur deux)
        if (isImmune && immunityBlinkCounter % 2 == 0) {
            return;  // Ne pas dessiner cette frame
        }

        // Dessiner l'ennemi (implémenté par les sous-classes via drawEnemy)
        drawEnemy(canvas);

        // Dessiner la barre de vie si pas immunisé et encore en vie
        if (!isImmune && healthPoints > 0) {
            healthBar.draw(canvas);
        }
    }

    /**
     * Méthode à implémenter par les sous-classes pour dessiner l'ennemi spécifique.
     *
     * @param canvas Le canvas sur lequel dessiner
     */
    protected abstract void drawEnemy(Canvas canvas);

    // ===== IMPLÉMENTATION DE INTERACTABLE =====

    /**
     * Indique si l'ennemi occupe l'espace de sa cellule.
     * Un ennemi mort ne bloque plus le passage.
     *
     * @return true si l'ennemi est vivant, false sinon
     */
    @Override
    public boolean takeCellSpace() {
        return !isDead && !isDying;
    }

    /**
     * Indique si l'ennemi peut subir des interactions de contact (collision).
     *
     * @return true (les ennemis peuvent être touchés)
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Indique si l'ennemi peut subir des interactions à distance (champ de vision).
     *
     * @return true (les ennemis peuvent être ciblés à distance)
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }

    /**
     * Retourne les cellules actuellement occupées par l'ennemi.
     *
     * @return Liste contenant uniquement la cellule principale
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    /**
     * Accepte une interaction avec un visiteur.
     * Délègue au visiteur ICMaze spécifique.
     *
     * @param v Le visiteur d'interaction
     * @param isCellInteraction true si c'est une interaction de contact
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICMazeInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    // ===== IMPLÉMENTATION DE INTERACTOR =====

    /**
     * Retourne les cellules du champ de vision de l'ennemi.
     * Par défaut, retourne les mêmes cellules que getCurrentCells.
     * Les sous-classes peuvent redéfinir cette méthode pour un champ de vision plus large.
     *
     * @return Liste des cellules dans le champ de vision
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return getCurrentCells();
    }

    /**
     * Indique si l'ennemi veut interagir avec les cellules (contact).
     * Par défaut, les ennemis ne demandent pas d'interaction de contact.
     *
     * @return false par défaut
     */
    @Override
    public boolean wantsCellInteraction() {
        return false;
    }

    /**
     * Indique si l'ennemi veut interagir à distance.
     * Par défaut, les ennemis ne demandent pas d'interaction à distance.
     *
     * @return false par défaut
     */
    @Override
    public boolean wantsViewInteraction() {
        return false;
    }

    /**
     * Gère l'interaction avec une autre entité.
     *
     * @param other L'entité avec laquelle interagir
     * @param isCellInteraction true si c'est une interaction de contact
     */
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        // Par défaut, ne fait rien. Les sous-classes peuvent redéfinir.
    }

    // ===== GETTERS =====

    /**
     * Retourne les points de vie actuels de l'ennemi.
     *
     * @return Les points de vie actuels
     */
    public int getHealthPoints() {
        return healthPoints;
    }

    /**
     * Indique si l'ennemi est mort.
     *
     * @return true si l'ennemi est mort
     */
    public boolean isDead() {
        return isDead;
    }

    /**
     * Indique si l'ennemi est en train de mourir (animation en cours).
     *
     * @return true si l'animation de mort est en cours
     */
    public boolean isDying() {
        return isDying;
    }

    /**
     * Indique si l'ennemi est en période d'immunité.
     *
     * @return true si l'ennemi est immunisé aux dégâts
     */
    public boolean isImmune() {
        return isImmune;
    }
}