package ch.epfl.cs107.icmaze.handler;

import ch.epfl.cs107.icmaze.actor.enemies.Enemy;
import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.enemies.LogMonster;
import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.actor.Rock;
import ch.epfl.cs107.icmaze.actor.collectable.Heart;
import ch.epfl.cs107.icmaze.actor.collectable.Key;
import ch.epfl.cs107.icmaze.actor.collectable.Pickaxe;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;

/**
 * Interface définissant toutes les méthodes d'interaction possibles dans ICMaze.
 *
 * Cette interface utilise le pattern Visitor pour gérer les interactions
 * entre les différents acteurs du jeu. Chaque méthode a une implémentation
 * par défaut vide, permettant aux classes implémentant cette interface
 * de ne redéfinir que les interactions qui les concernent.
 *
 * Les interactions peuvent être:
 * - De contact (isCellInteraction = true): quand deux acteurs partagent une cellule
 * - À distance (isCellInteraction = false): quand un acteur est dans le champ de vision
 */
public interface ICMazeInteractionVisitor extends AreaInteractionVisitor {

    // ===== INTERACTIONS AVEC LE JOUEUR =====

    /**
     * Interaction avec le personnage principal (ICMazePlayer).
     *
     * @param player Le joueur avec qui interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(ICMazePlayer player, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    // ===== INTERACTIONS AVEC LES OBJETS COLLECTABLES =====

    /**
     * Interaction avec une pioche.
     *
     * @param pickaxe La pioche avec laquelle interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Pickaxe pickaxe, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    /**
     * Interaction avec un coeur (soin).
     *
     * @param heart Le coeur avec lequel interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Heart heart, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    /**
     * Interaction avec une clé.
     *
     * @param key La clé avec laquelle interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Key key, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    // ===== INTERACTIONS AVEC LES ÉLÉMENTS DE L'ENVIRONNEMENT =====

    /**
     * Interaction avec un portail.
     *
     * @param portal Le portail avec lequel interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Portal portal, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    /**
     * Interaction avec un rocher.
     *
     * @param rock Le rocher avec lequel interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Rock rock, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    // ===== INTERACTIONS AVEC LES ENNEMIS =====

    /**
     * Interaction avec un ennemi générique.
     * Cette méthode est appelée pour tous les types d'ennemis
     * si aucune méthode plus spécifique n'est définie.
     *
     * @param enemy L'ennemi avec lequel interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(Enemy enemy, boolean isCellInteraction) {
        // Par défaut, pas d'interaction
    }

    /**
     * Interaction avec un monstre tronc (LogMonster).
     *
     * @param monster Le monstre tronc avec lequel interagir
     * @param isCellInteraction true si interaction de contact
     */
    default void interactWith(LogMonster monster, boolean isCellInteraction) {
        // Par défaut, déléguer à la méthode générique Enemy
        interactWith((Enemy) monster, isCellInteraction);
    }
}