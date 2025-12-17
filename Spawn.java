package ch.epfl.cs107.icmaze.area.maps;

import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.actor.Rock;
import ch.epfl.cs107.icmaze.actor.collectable.*;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

/**
 * Aire de départ du jeu ICMaze.
 *
 * Le Spawn est l'aire où le joueur commence la partie.
 * C'est une aire simple sans labyrinthe, servant de tutoriel.
 *
 * Elle contient:
 * - Le personnage principal (ICMazePlayer)
 * - Une pioche à collecter
 * - Un coeur (soin)
 * - Des clés de test
 * - Un rocher destructible (pour tester la pioche)
 * - Un portail verrouillé vers la première aire labyrinthique
 *
 * Le joueur doit collecter la clé pour ouvrir le portail et progresser.
 */
public class Spawn extends ICMazeArea {

    // ===== CONSTANTES =====

    /** Taille de l'aire (8x8) */
    private static final int SIZE = 8;

    /** Position de spawn du joueur */
    private static final DiscreteCoordinates PLAYER_SPAWN = new DiscreteCoordinates(5, 7);

    /** Identifiant de la clé pour le portail Est */
    private static final int EXIT_KEY_ID = Integer.MAX_VALUE;

    // ===== ATTRIBUTS =====

    /** Référence au joueur créé dans cette aire */
    private ICMazePlayer player;

    // ===== CONSTRUCTEUR =====

    /**
     * Constructeur de l'aire Spawn.
     */
    public Spawn() {
        super("icmaze/Spawn", "SmallArea", SIZE);
    }

    // ===== GETTER JOUEUR =====

    /**
     * Retourne le joueur créé dans cette aire.
     * Utilisé par ICMaze pour récupérer le joueur au lancement.
     *
     * @return L'instance du joueur
     */
    public ICMazePlayer getPlayer() {
        return player;
    }

    // ===== CRÉATION DE L'AIRE =====

    /**
     * Crée le contenu de l'aire Spawn.
     */
    @Override
    protected void createArea() {
        System.out.println("\n=== CRÉATION SPAWN ===");

        // ===== JOUEUR =====
        player = new ICMazePlayer(
                this,
                Orientation.DOWN,
                PLAYER_SPAWN
        );
        registerActor(player);
        System.out.println("Joueur créé à: " + PLAYER_SPAWN);

        // ===== OBJETS COLLECTABLES =====

        // Pioche - nécessaire pour détruire les rochers et attaquer
        Pickaxe pickaxe = new Pickaxe(
                this,
                Orientation.DOWN,
                new DiscreteCoordinates(5, 4)
        );
        registerActor(pickaxe);
        System.out.println("Pioche placée");

        // Coeur - restaure des points de vie
        Heart heart = new Heart(
                this,
                new DiscreteCoordinates(4, 5)
        );
        registerActor(heart);
        System.out.println("Coeur placé");

        // Clé pour le portail Est (vers SmallArea)
        Key key1 = new Key(
                this,
                Orientation.DOWN,
                new DiscreteCoordinates(6, 5),
                EXIT_KEY_ID
        );
        registerActor(key1);
        System.out.println("Clé principale placée");

        // Clé de test (ne sert à rien pour l'instant)
        Key key2 = new Key(
                this,
                Orientation.DOWN,
                new DiscreteCoordinates(1, 2),
                EXIT_KEY_ID - 1
        );
        registerActor(key2);

        // ===== ROCHER DE TEST =====
        Rock rock = new Rock(
                this,
                Orientation.DOWN,
                new DiscreteCoordinates(4, 4)
        );
        registerActor(rock);
        System.out.println("Rocher de test placé");

        // ===== PORTAIL VERS SMALLAREA =====
        addPortal(AreaPortals.E,
                "icmaze/SmallArea[1]",
                getArrivalPosition(AreaPortals.W),
                EXIT_KEY_ID,
                Portal.State.LOCKED);
        System.out.println("Portail Est créé (verrouillé)");

        System.out.println("=== SPAWN CRÉÉ ===\n");
    }

    // ===== POSITION DE SPAWN =====

    /**
     * Retourne la position de spawn du joueur.
     */
    @Override
    public DiscreteCoordinates getPlayerSpawnPosition() {
        return PLAYER_SPAWN;
    }
}