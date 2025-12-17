package ch.epfl.cs107.icmaze.actor.enemies;

import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.areagame.AreaGraph;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Classe abstraite représentant un ennemi capable de naviguer dans un labyrinthe.
 *
 * Les PathFinderEnemy peuvent:
 * - Calculer le plus court chemin vers une cible en utilisant le graphe de l'aire
 * - Se déplacer intelligemment dans les labyrinthes
 * - Avoir un champ de perception pour détecter le joueur
 *
 * Cette classe fournit les mécanismes de base pour la navigation,
 * les sous-classes définissent la stratégie de déplacement spécifique.
 */
public abstract class PathFinderEnemy extends Enemy {

    // ===== CONSTANTES =====

    /** Durée par défaut d'un déplacement en frames */
    protected static final int MOVE_DURATION = 10;

    // ===== ATTRIBUTS =====

    /** Cible actuelle de l'ennemi (généralement un ICMazePlayer) */
    private ICMazePlayer target;

    /** Rayon de perception de l'ennemi (carré autour de sa position) */
    private final int perceptionRadius;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur de PathFinderEnemy.
     *
     * @param area L'aire dans laquelle l'ennemi évolue
     * @param orientation L'orientation initiale
     * @param position La position initiale
     * @param perceptionRadius Le rayon de perception (en cellules)
     */
    public PathFinderEnemy(Area area, Orientation orientation,
                           DiscreteCoordinates position, int perceptionRadius) {
        super(area, orientation, position);
        this.perceptionRadius = perceptionRadius;
        this.target = null;
    }

    // ===== MÉTHODES ABSTRAITES =====

    /**
     * Détermine la prochaine orientation à prendre pour se déplacer.
     * Cette méthode doit être implémentée par chaque sous-classe selon
     * sa stratégie de navigation spécifique.
     *
     * @return La prochaine orientation, ou null si aucun déplacement n'est possible
     */
    protected abstract Orientation getNextOrientation();

    // ===== MÉTHODES DE NAVIGATION =====

    /**
     * Calcule l'orientation pour suivre le plus court chemin vers la cible.
     * Utilise le graphe de l'aire pour trouver le chemin optimal.
     *
     * @return L'orientation vers le prochain noeud du chemin, ou null si pas de chemin
     */
    protected Orientation getOrientationTowardsTarget() {
        // Vérifier qu'on a une cible
        if (target == null) {
            return null;
        }

        // Récupérer le graphe de l'aire
        AreaGraph graph = getAreaGraph();
        if (graph == null) {
            return null;
        }

        // Calculer le plus court chemin
        DiscreteCoordinates currentPos = getCurrentMainCellCoordinates();
        DiscreteCoordinates targetPos = target.getCurrentMainCellCoordinates();

        Queue<Orientation> path = graph.shortestPath(currentPos, targetPos);

        // Retourner la première orientation du chemin
        if (path != null && !path.isEmpty()) {
            return path.poll();
        }

        return null;
    }

    /**
     * Récupère le graphe de l'aire de manière sécurisée.
     * Évite d'exposer directement le graphe via un getter.
     *
     * @return Le graphe de l'aire, ou null si indisponible
     */
    private AreaGraph getAreaGraph() {
        Area area = getOwnerArea();
        if (area instanceof ICMazeArea) {
            return ((ICMazeArea) area).getAreaGraph();
        }
        return null;
    }

    /**
     * Effectue un déplacement d'une case dans l'orientation actuelle.
     *
     * @param duration La durée du déplacement en frames
     * @return true si le déplacement a été initié avec succès
     */
    protected boolean moveOneStep(int duration) {
        if (!isDisplacementOccurs()) {
            return move(duration);
        }
        return false;
    }

    /**
     * Change l'orientation de l'ennemi puis effectue un déplacement.
     *
     * @param newOrientation La nouvelle orientation
     * @param duration La durée du déplacement en frames
     * @return true si le déplacement a été initié avec succès
     */
    protected boolean orientateAndMove(Orientation newOrientation, int duration) {
        if (newOrientation != null && !isDisplacementOccurs()) {
            orientate(newOrientation);
            return move(duration);
        }
        return false;
    }

    // ===== GESTION DU CHAMP DE VISION =====

    /**
     * Retourne toutes les cellules dans le champ de perception de l'ennemi.
     * Le champ de perception est un carré centré sur l'ennemi.
     *
     * @return Liste des coordonnées des cellules perçues
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        List<DiscreteCoordinates> fieldOfView = new ArrayList<>();
        DiscreteCoordinates center = getCurrentMainCellCoordinates();

        // Parcourir le carré de perception
        for (int dx = -perceptionRadius; dx <= perceptionRadius; dx++) {
            for (int dy = -perceptionRadius; dy <= perceptionRadius; dy++) {
                int x = center.x + dx;
                int y = center.y + dy;

                // Vérifier que les coordonnées sont valides (positives)
                if (x >= 0 && y >= 0) {
                    fieldOfView.add(new DiscreteCoordinates(x, y));
                }
            }
        }

        return fieldOfView;
    }

    /**
     * Les PathFinderEnemy veulent des interactions à distance pour détecter le joueur.
     *
     * @return true (veut toujours scanner son champ de vision)
     */
    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    /**
     * Les PathFinderEnemy ne veulent pas d'interaction de contact par défaut.
     * Les sous-classes peuvent redéfinir ce comportement.
     *
     * @return false par défaut
     */
    @Override
    public boolean wantsCellInteraction() {
        return false;
    }

    // ===== GESTION DE LA CIBLE =====

    /**
     * Définit la cible de l'ennemi.
     *
     * @param player Le joueur à cibler, ou null pour effacer la cible
     */
    public void setTarget(ICMazePlayer player) {
        this.target = player;
    }

    /**
     * Retourne la cible actuelle de l'ennemi.
     *
     * @return La cible actuelle, ou null si aucune cible
     */
    public ICMazePlayer getTarget() {
        return target;
    }

    /**
     * Vérifie si l'ennemi a une cible valide.
     *
     * @return true si une cible est définie
     */
    public boolean hasTarget() {
        return target != null;
    }

    /**
     * Efface la cible actuelle.
     */
    public void clearTarget() {
        this.target = null;
    }

    /**
     * Vérifie si la cible est dans le champ de perception.
     *
     * @return true si la cible est à portée de perception
     */
    public boolean isTargetInRange() {
        if (target == null) {
            return false;
        }

        DiscreteCoordinates myPos = getCurrentMainCellCoordinates();
        DiscreteCoordinates targetPos = target.getCurrentMainCellCoordinates();

        // Vérifier si la cible est dans le carré de perception
        int dx = Math.abs(targetPos.x - myPos.x);
        int dy = Math.abs(targetPos.y - myPos.y);

        return dx <= perceptionRadius && dy <= perceptionRadius;
    }

    /**
     * Vérifie si la cible est juste en face de l'ennemi (cellule adjacente).
     *
     * @return true si la cible est dans la cellule devant l'ennemi
     */
    public boolean isTargetInFront() {
        if (target == null) {
            return false;
        }

        DiscreteCoordinates frontCell = getCurrentMainCellCoordinates()
                .jump(getOrientation().toVector());
        DiscreteCoordinates targetPos = target.getCurrentMainCellCoordinates();

        return frontCell.equals(targetPos);
    }

    // ===== GETTERS =====

    /**
     * Retourne le rayon de perception de l'ennemi.
     *
     * @return Le rayon de perception en nombre de cellules
     */
    public int getPerceptionRadius() {
        return perceptionRadius;
    }
}