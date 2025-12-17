package ch.epfl.cs107.icmaze.area;

import ch.epfl.cs107.icmaze.Difficulty;
import ch.epfl.cs107.icmaze.RandomGenerator;
import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.actor.collectable.Key;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.Collections;
import java.util.List;

/**
 * Aire labyrinthique de petite taille (8x8).
 *
 * La SmallArea est la première aire labyrinthique du jeu:
 * - Taille: 8x8 cellules
 * - Labyrinthe simple
 * - Peu d'ennemis (max 2)
 * - Premier niveau après Spawn
 *
 * Elle contient:
 * - Un labyrinthe généré procéduralement
 * - Une clé pour ouvrir la porte de sortie
 * - Des monstres troncs endormis ou en patrouille aléatoire
 */
public class SmallArea extends ICMazeArea {

    // ===== CONSTANTES =====

    /** Taille du côté de l'aire */
    public static final int SIZE = 8;

    /** Identifiant de la clé de sortie */
    public static final int EXIT_KEY_ID = 1;

    /** Nombre maximum d'ennemis dans cette aire */
    private static final int MAX_ENEMIES = 2;

    /** Niveau de difficulté */
    private static final int DEFAULT_DIFFICULTY = Difficulty.EASY;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur par défaut de SmallArea.
     */
    public SmallArea() {
        super("icmaze/SmallArea[1]", "SmallArea", SIZE);
    }

    // ===== CRÉATION DE L'AIRE =====

    /**
     * Crée le contenu de l'aire.
     */
    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION SMALL AREA ===");

        // ===== PORTAILS =====

        // Portail Ouest (entrée depuis Spawn) - OUVERT
        addPortal(AreaPortals.W,
                "icmaze/Spawn",
                new DiscreteCoordinates(6, 4),
                Portal.NO_KEY_ID,
                Portal.State.OPEN);

        // Portail Est (sortie vers MediumArea) - VERROUILLÉ
        addPortal(AreaPortals.E,
                "icmaze/MediumArea[2]",
                getArrivalPosition(AreaPortals.W),
                EXIT_KEY_ID,
                Portal.State.LOCKED);

        // ===== LABYRINTHE =====
        System.out.println("Génération du labyrinthe SmallArea...");
        generateMazeRocks(DEFAULT_DIFFICULTY);

        // ===== CLÉ =====
        System.out.println("Placement de la clé...");
        placeKey();

        // ===== ENNEMIS =====
        System.out.println("Génération des ennemis...");
        generateLogMonsters(DEFAULT_DIFFICULTY, MAX_ENEMIES);

        System.out.println("=== SMALL AREA CRÉÉE ===\n");
    }

    /**
     * Place la clé de sortie dans le labyrinthe.
     */
    private void placeKey() {
        List<DiscreteCoordinates> walkableCells = getWalkableCells();

        if (!walkableCells.isEmpty()) {
            Collections.shuffle(walkableCells,
                    new java.util.Random(RandomGenerator.rng.nextLong()));
            DiscreteCoordinates keyPos = walkableCells.getFirst();

            System.out.println("Clé SmallArea placée à: " + keyPos);
            Key key = new Key(this, Orientation.DOWN, keyPos, EXIT_KEY_ID);
            registerActor(key);
        }
    }

    // ===== POSITION DE SPAWN =====

    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return getArrivalPosition(AreaPortals.W);
    }
}