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
 * Aire labyrinthique de grande taille (32x32).
 *
 * La LargeArea est l'aire la plus difficile avant le boss:
 * - Taille: 32x32 cellules
 * - Labyrinthe complexe et étendu
 * - Beaucoup d'ennemis (max 4)
 * - Dernier niveau avant BossArea
 *
 * Elle contient:
 * - Un labyrinthe généré procéduralement
 * - Une clé pour ouvrir la porte vers le Boss
 * - Des monstres troncs très actifs et agressifs
 */
public class LargeArea extends ICMazeArea {

    // ===== CONSTANTES =====

    /** Taille du côté de l'aire */
    public static final int SIZE = 32;

    /** Identifiant de la clé de sortie (vers Boss) */
    public static final int EXIT_KEY_ID = 4;

    /** Identifiant de la clé d'entrée */
    public static final int ENTRANCE_KEY_ID = 3;

    /** Nombre maximum d'ennemis dans cette aire */
    private static final int MAX_ENEMIES = 4;

    /** Niveau de difficulté */
    private static final int DEFAULT_DIFFICULTY = Difficulty.HARDEST;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur par défaut de LargeArea.
     */
    public LargeArea() {
        super("icmaze/LargeArea[3]", "LargeArea", SIZE);
    }

    // ===== CRÉATION DE L'AIRE =====

    /**
     * Crée le contenu de l'aire.
     */
    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION LARGE AREA ===");

        // ===== PORTAILS =====

        // Portail Ouest (entrée depuis MediumArea) - VERROUILLÉ
        addPortal(AreaPortals.W,
                "icmaze/MediumArea[2]",
                new DiscreteCoordinates(30, 8),
                ENTRANCE_KEY_ID,
                Portal.State.LOCKED);

        // Portail Est (sortie vers BossArea) - VERROUILLÉ
        addPortal(AreaPortals.E,
                "icmaze/Boss",
                new DiscreteCoordinates(1, 4),
                EXIT_KEY_ID,
                Portal.State.LOCKED);

        // ===== LABYRINTHE =====
        System.out.println("Génération du labyrinthe LargeArea...");
        generateMazeRocks(DEFAULT_DIFFICULTY);

        // ===== CLÉ =====
        System.out.println("Placement de la clé pour BossArea...");
        placeKey(EXIT_KEY_ID);

        // ===== ENNEMIS =====
        System.out.println("Génération des ennemis...");
        generateLogMonsters(DEFAULT_DIFFICULTY, MAX_ENEMIES);

        System.out.println("=== LARGE AREA CRÉÉE ===\n");
    }

    /**
     * Place la clé de sortie dans le labyrinthe.
     *
     * @param keyId L'identifiant de la clé à placer
     */
    private void placeKey(int keyId) {
        List<DiscreteCoordinates> walkableCells = getWalkableCells();

        if (!walkableCells.isEmpty()) {
            Collections.shuffle(walkableCells,
                    new java.util.Random(RandomGenerator.rng.nextLong()));
            DiscreteCoordinates keyPos = walkableCells.get(0);

            System.out.println("Clé LargeArea pour BossArea placée à: " + keyPos + " (ID=" + keyId + ")");
            Key key = new Key(this, Orientation.DOWN, keyPos, keyId);
            registerActor(key);
        }
    }

    // ===== POSITION DE SPAWN =====

    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        // Si on arrive par l'Ouest, on apparaît à droite
        return new DiscreteCoordinates(1, getSize() / 2 + 1);
    }
}