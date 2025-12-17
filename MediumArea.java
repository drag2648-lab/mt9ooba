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
 * Aire labyrinthique de taille moyenne (16x16).
 *
 * La MediumArea est une aire de difficulté intermédiaire:
 * - Taille: 16x16 cellules
 * - Labyrinthe plus complexe que SmallArea
 * - Plus d'ennemis (max 3)
 * - Deuxième niveau labyrinthique
 *
 * Elle contient:
 * - Un labyrinthe généré procéduralement
 * - Une clé pour ouvrir la porte de sortie
 * - Des monstres troncs plus actifs
 */
public class MediumArea extends ICMazeArea {

    // ===== CONSTANTES =====

    /** Taille du côté de l'aire */
    public static final int SIZE = 16;

    /** Identifiant de la clé de sortie */
    public static final int EXIT_KEY_ID = 2;

    /** Nombre maximum d'ennemis dans cette aire */
    private static final int MAX_ENEMIES = 3;

    /** Niveau de difficulté */
    private static final int DEFAULT_DIFFICULTY = Difficulty.HARD;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur par défaut de MediumArea.
     */
    public MediumArea() {
        super("icmaze/MediumArea[2]", "MediumArea", SIZE);
    }

    // ===== CRÉATION DE L'AIRE =====

    /**
     * Crée le contenu de l'aire.
     */
    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION MEDIUM AREA ===");

        // ===== PORTAILS =====

        // Portail Ouest (entrée depuis SmallArea) - OUVERT
        addPortal(AreaPortals.W,
                "icmaze/SmallArea[1]",
                getArrivalPosition(AreaPortals.E),
                Portal.NO_KEY_ID,
                Portal.State.OPEN);

        // Portail Est (sortie vers LargeArea) - VERROUILLÉ
        addPortal(AreaPortals.E,
                "icmaze/LargeArea[3]",
                getArrivalPosition(AreaPortals.W),
                EXIT_KEY_ID,
                Portal.State.LOCKED);

        // ===== LABYRINTHE =====
        System.out.println("Génération du labyrinthe MediumArea...");
        generateMazeRocks(DEFAULT_DIFFICULTY);

        // ===== CLÉ =====
        System.out.println("Placement de la clé...");
        placeKey();

        // ===== ENNEMIS =====
        System.out.println("Génération des ennemis...");
        generateLogMonsters(DEFAULT_DIFFICULTY, MAX_ENEMIES);

        System.out.println("=== MEDIUM AREA CRÉÉE ===\n");
    }

    /**
     * Place la clé de sortie dans le labyrinthe.
     */
    private void placeKey() {
        List<DiscreteCoordinates> walkableCells = getWalkableCells();

        if (!walkableCells.isEmpty()) {
            Collections.shuffle(walkableCells,
                    new java.util.Random(RandomGenerator.rng.nextLong()));
            DiscreteCoordinates keyPos = walkableCells.get(0);

            System.out.println("Clé MediumArea placée à: " + keyPos);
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