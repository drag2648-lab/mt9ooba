package ch.epfl.cs107.icmaze.area.maps;

import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.math.DiscreteCoordinates;

/**
 * Aire du Boss - destination finale du jeu.
 *
 * La BossArea est l'aire finale où le joueur affronte le Boss.
 * C'est une aire simple sans labyrinthe, conçue pour le combat.
 *
 * Caractéristiques:
 * - Taille: 8x8 (petite pour un combat rapproché)
 * - Pas de labyrinthe (espace ouvert)
 * - Portail d'entrée verrouillé (on ne peut pas fuir une fois entré)
 * - Le Boss sera ajouté à l'étape 4
 *
 * Pour l'étape 3, cette aire sert de destination finale
 * mais ne contient pas encore le Boss.
 */
public class BossArea extends ICMazeArea {

    // ===== CONSTANTES =====

    /** Taille de l'aire */
    private static final int SIZE = 8;

    /** Identifiant de la clé d'entrée (portail Ouest depuis LargeArea) */
    public static final int ENTRANCE_KEY_ID = 4;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur de BossArea.
     */
    public BossArea() {
        super("icmaze/Boss", "SmallArea", SIZE);
    }

    // ===== CRÉATION DE L'AIRE =====

    /**
     * Crée le contenu de l'aire BossArea.
     *
     * Pour l'étape 3, on ne crée que les portails.
     * Le Boss sera ajouté à l'étape 4.
     */
    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION BOSS AREA ===");
        System.out.println("Titre: " + getTitle());

        // ===== PORTAIL OUEST (ENTRÉE DEPUIS LARGEAREA) =====
        // Ce portail est verrouillé - le joueur doit trouver la clé dans LargeArea
        addPortal(AreaPortals.W,
                "icmaze/LargeArea[3]",
                new DiscreteCoordinates(SIZE, SIZE / 2 + 1),  // Position de retour
                ENTRANCE_KEY_ID,
                Portal.State.LOCKED);
        System.out.println("Portail Ouest créé (verrouillé, ID=" + ENTRANCE_KEY_ID + ")");

        // ===== PORTAIL EST (POUR TEST/DEBUG) =====
        // Un portail ouvert pour pouvoir sortir pendant les tests
        addPortal(AreaPortals.E,
                "icmaze/LargeArea[3]",
                new DiscreteCoordinates(1, SIZE / 2 + 1),
                Portal.NO_KEY_ID,
                Portal.State.OPEN);
        System.out.println("Portail Est créé (ouvert, pour debug)");

        // TODO: Étape 4 - Ajouter le Boss ici
        // Boss boss = new Boss(this, ...);
        // registerActor(boss);

        System.out.println("=== BOSS AREA CRÉÉE ===\n");
    }

    // ===== POSITION DE SPAWN =====

    /**
     * Retourne la position de spawn du joueur.
     * Le joueur arrive par l'Ouest, donc apparaît à gauche de l'aire.
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return new DiscreteCoordinates(1, getSize() / 2 + 1);
    }
}