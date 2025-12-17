package ch.epfl.cs107.icmaze;

import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.area.LargeArea;
import ch.epfl.cs107.icmaze.area.MediumArea;
import ch.epfl.cs107.icmaze.area.SmallArea;
import ch.epfl.cs107.icmaze.area.maps.BossArea;
import ch.epfl.cs107.icmaze.area.maps.Spawn;
import ch.epfl.cs107.play.areagame.AreaGame;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.window.Keyboard;
import ch.epfl.cs107.play.window.Window;

public class ICMaze extends AreaGame {

    private ICMazePlayer player;

    @Override
    public String getTitle() {
        return "ICMaze";
    }

    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        System.out.println("=== STARTING ICMAZE ===");

        if (super.begin(window, fileSystem)) {
            // Créer les aires
            Spawn spawn = new Spawn();
            SmallArea smallArea = new SmallArea();
            MediumArea mediumArea = new MediumArea();
            LargeArea largeArea = new LargeArea();
            BossArea bossArea = new BossArea();

            // Ajouter les aires
            addArea(spawn);
            addArea(smallArea);
            addArea(mediumArea);
            addArea(largeArea);
            addArea(bossArea);

            // Connecter les aires
            connectAreas(spawn, smallArea, mediumArea, largeArea, bossArea);

            // Démarrer
            setCurrentArea("icmaze/Spawn", true);
            player = spawn.getPlayer();

            System.out.println("=== ICMAZE STARTED ===\n");
            return true;
        }
        return false;
    }

    private void connectAreas(Spawn spawn, SmallArea smallArea,
                              MediumArea mediumArea, LargeArea largeArea,
                              BossArea bossArea) {

        System.out.println("\n=== CONNECTING AREAS ===");

        // Spawn <-> SmallArea
        connectTwoAreas(spawn, ICMazeArea.AreaPortals.E,
                smallArea, ICMazeArea.AreaPortals.W);

        // SmallArea <-> MediumArea
        connectTwoAreas(smallArea, ICMazeArea.AreaPortals.E,
                mediumArea, ICMazeArea.AreaPortals.W);

        // MediumArea <-> LargeArea
        connectTwoAreas(mediumArea, ICMazeArea.AreaPortals.E,
                largeArea, ICMazeArea.AreaPortals.W);

        // LargeArea <-> BossArea
        connectTwoAreas(largeArea, ICMazeArea.AreaPortals.E,
                bossArea, ICMazeArea.AreaPortals.W);

        System.out.println("=== ALL AREAS CONNECTED ===\n");
    }

    private void connectTwoAreas(ICMazeArea fromArea, ICMazeArea.AreaPortals fromPortal,
                                 ICMazeArea toArea, ICMazeArea.AreaPortals toPortal) {

        // Connecter from -> to
        fromArea.setPortalDestination(fromPortal,
                toArea.getTitle(),
                toArea.getArrivalPosition(toPortal));

        // Connecter to -> from (retour)
        toArea.setPortalDestination(toPortal,
                fromArea.getTitle(),
                fromArea.getArrivalPosition(fromPortal));

        System.out.println("Connected: " + fromArea.getTitle() + ":" + fromPortal +
                " <-> " + toArea.getTitle() + ":" + toPortal);
    }

    @Override
    public void update(float deltaTime) {
        Keyboard keyboard = getWindow().getKeyboard();
        // Reset
        if (keyboard.get(KeyBindings.RESET_GAME).isPressed()) {
            end();
            player = null;
            begin(getWindow(), getFileSystem());
            return;
        }

        super.update(deltaTime);

        // Récupérer joueur
        if (player == null && getCurrentArea() instanceof Spawn spawn) {
            player = spawn.getPlayer();
        }

        if (player == null) return;

        // Transition via portail
        Portal portal = player.getPortalToEnter();
        if (portal != null && portal.isOpen()) {
            System.out.println("\n=== TRANSITION ===");
            System.out.println("From: " + getCurrentArea().getTitle());
            System.out.println("To: " + portal.getDestinationAreaName());

            try {
                // Quitter
                player.leaveArea();

                // Changer d'aire
                setCurrentArea(portal.getDestinationAreaName(), false);

                // Entrer
                ICMazeArea newArea = (ICMazeArea) getCurrentArea();
                player.enterArea(newArea, portal.getDestinationPosition());

                // IMPORTANT: Définir comme view candidate
                newArea.setViewCandidate(player);

                player.clearPortalToEnter();

                System.out.println("Success! Player in: " + newArea.getTitle());
                System.out.println("Player at: " + player.getCurrentMainCellCoordinates());
                System.out.println("==================\n");

            } catch (Exception e) {
                System.err.println("Transition error: " + e.getMessage());
                player.clearPortalToEnter();
            }
        }
    }
}