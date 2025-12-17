package ch.epfl.cs107.icmaze.actor;

import ch.epfl.cs107.icmaze.actor.collectable.Heart;
import ch.epfl.cs107.icmaze.actor.collectable.Key;
import ch.epfl.cs107.icmaze.actor.collectable.Pickaxe;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Button;
import ch.epfl.cs107.play.window.Canvas;
import ch.epfl.cs107.play.window.Keyboard;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static ch.epfl.cs107.icmaze.KeyBindings.PLAYER_KEY_BINDINGS;

public class ICMazePlayer extends ICMazeActor implements Interactor {

    private enum State {
        IDLE,
        INTERACTING,
        ATTACKING_WITH_PICKAXE
    }

    private State state;

    // Constantes
    private static final int MOVE_DURATION = 8;
    private static final int ANIMATION_DURATION = 4;
    private static final int PICKAXE_ANIMATION_DURATION = 5;
    private static final String SPRITE_PREFIX = "icmaze/player";
    private static final int MAX_HEALTH = 10;

    // Animations
    private final OrientedAnimation baseAnimation;
    private final OrientedAnimation pickaxeAnimation;
    private final ICMazePlayerInteractionHandler handler;

    // Santé
    private int healthPoints;
    private Health healthBar;

    // Inventaire
    private final Set<Integer> collectedKeys = new HashSet<>();
    private boolean hasPickaxe = false;

    // Portail à traverser
    private Portal portalToEnter = null;

    public ICMazePlayer(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);

        state = State.IDLE;
        handler = new ICMazePlayerInteractionHandler();

        // Initialiser la santé
        this.healthPoints = MAX_HEALTH;
        this.healthBar = new Health(
                this,
                ch.epfl.cs107.play.math.Transform.I.translated(0, 1.5f),
                MAX_HEALTH,
                true  // true = joueur (barre verte)
        );

        // Animation de base
        Vector anchor = new Vector(0f, 0f);
        Orientation[] orders = {
                Orientation.DOWN,
                Orientation.RIGHT,
                Orientation.UP,
                Orientation.LEFT
        };

        baseAnimation = new OrientedAnimation(
                SPRITE_PREFIX,
                ANIMATION_DURATION,
                this,
                anchor,
                orders,
                4,
                1,
                2,
                16,
                32,
                true
        );

        // Animation de pioche
        Vector pickaxeAnchor = new Vector(-0.5f, 0f);
        Orientation[] pickaxeOrders = {
                Orientation.DOWN,
                Orientation.UP,
                Orientation.RIGHT,
                Orientation.LEFT
        };

        pickaxeAnimation = new OrientedAnimation(
                SPRITE_PREFIX + ".pickaxe",
                PICKAXE_ANIMATION_DURATION,
                this,
                pickaxeAnchor,
                pickaxeOrders,
                4,
                2,
                2,
                32,
                32,
                true
        );
    }

    @Override
    public boolean takeCellSpace() {
        return true;
    }

    @Override
    public void update(float deltaTime) {
        Keyboard keyboard = getOwnerArea().getKeyboard();

        switch (state) {
            case IDLE:
                handleMovementInputs();

                // Interaction à distance
                if (!isDisplacementOccurs()
                        && keyboard.get(PLAYER_KEY_BINDINGS.interact()).isPressed()) {
                    state = State.INTERACTING;
                }

                // Attaque avec pioche
                if (!isDisplacementOccurs() && hasPickaxe
                        && keyboard.get(PLAYER_KEY_BINDINGS.pickaxe()).isPressed()) {
                    state = State.ATTACKING_WITH_PICKAXE;
                    pickaxeAnimation.reset();
                }

                // Animation de base
                if (isDisplacementOccurs()) {
                    baseAnimation.update(deltaTime);
                } else {
                    baseAnimation.reset();
                }
                break;

            case INTERACTING:
                if (!keyboard.get(PLAYER_KEY_BINDINGS.interact()).isDown()) {
                    state = State.IDLE;
                }
                break;

            case ATTACKING_WITH_PICKAXE:
                pickaxeAnimation.update(deltaTime);
                state = State.IDLE;
                break;
        }

        super.update(deltaTime);
    }

    private void handleMovementInputs() {
        Keyboard keyboard = getOwnerArea().getKeyboard();

        moveIfPressed(Orientation.UP, keyboard.get(PLAYER_KEY_BINDINGS.up()));
        moveIfPressed(Orientation.LEFT, keyboard.get(PLAYER_KEY_BINDINGS.left()));
        moveIfPressed(Orientation.DOWN, keyboard.get(PLAYER_KEY_BINDINGS.down()));
        moveIfPressed(Orientation.RIGHT, keyboard.get(PLAYER_KEY_BINDINGS.right()));
    }

    private void moveIfPressed(Orientation orientation, Button b) {
        if (b != null && b.isDown()) {
            if (!isDisplacementOccurs()) {
                orientate(orientation);
                move(MOVE_DURATION);
            }
        }
    }

    @Override
    public void draw(Canvas canvas) {
        // Dessiner le joueur
        switch (state) {
            case ATTACKING_WITH_PICKAXE:
                pickaxeAnimation.draw(canvas);
                break;
            default:
                baseAnimation.draw(canvas);
                break;
        }

        // Dessiner la barre de vie
        if (healthPoints > 0) {
            healthBar.draw(canvas);
        }
    }

    // ===== GESTION DE LA SANTÉ =====

    /**
     * Inflige des dégâts au joueur.
     *
     * @param damage Nombre de points de dégâts
     */
    public void takeDamage(int damage) {
        healthPoints -= damage;
        healthBar.decrease(damage);

        if (healthPoints <= 0) {
            healthPoints = 0;
            // Gérer la mort du joueur ici (game over, etc.)
        }
    }

    /**
     * Soigne le joueur.
     *
     * @param amount Nombre de points de vie à restaurer
     */
    public void heal(int amount) {
        healthPoints += amount;
        if (healthPoints > MAX_HEALTH) {
            healthPoints = MAX_HEALTH;
        }
        healthBar.increase(amount);
    }

    /**
     * Retourne les points de vie actuels.
     */
    public int getHealthPoints() {
        return healthPoints;
    }

    /**
     * Vérifie si le joueur est mort.
     */
    public boolean isDead() {
        return healthPoints <= 0;
    }

    /**
     * Réinitialise la santé au maximum.
     */
    public void resetHealth() {
        healthPoints = MAX_HEALTH;
        healthBar.resetHealth();
    }

    // ===== Interactor implementation =====
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return Collections.singletonList(
                getCurrentMainCellCoordinates().jump(getOrientation().toVector())
        );
    }

    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    @Override
    public boolean wantsViewInteraction() {
        return state == State.INTERACTING || state == State.ATTACKING_WITH_PICKAXE;
    }

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(handler, isCellInteraction);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICMazeInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    // ===== Getters/Setters =====
    public boolean hasKey(int keyId) {
        return collectedKeys.contains(keyId);
    }

    public Portal getPortalToEnter() {
        return portalToEnter;
    }

    public void clearPortalToEnter() {
        portalToEnter = null;
    }

    public boolean hasPickaxe() {
        return hasPickaxe;
    }

    public void setHasPickaxe(boolean hasPickaxe) {
        this.hasPickaxe = hasPickaxe;
    }

    // ===== Player Interaction Handler =====
    private class ICMazePlayerInteractionHandler implements ICMazeInteractionVisitor {

        @Override
        public void interactWith(Pickaxe pickaxe, boolean isCellInteraction) {
            if (isCellInteraction) {
                pickaxe.collect();
                hasPickaxe = true;
            }
        }

        @Override
        public void interactWith(Heart heart, boolean isCellInteraction) {
            if (isCellInteraction) {
                heart.collect();
                heal(2);  // Le coeur restaure 2 HP
            }
        }

        @Override
        public void interactWith(Key key, boolean isCellInteraction) {
            if (isCellInteraction) {
                collectedKeys.add(key.getKeyId());
                key.collect();
            }
        }

        @Override
        public void interactWith(Portal portal, boolean isCellInteraction) {
            // Interaction de vue : essayer d'ouvrir un portail verrouillé
            if (!isCellInteraction && state == State.INTERACTING) {
                int keyId = portal.getKeyId();
                if (keyId != Portal.NO_KEY_ID && hasKey(keyId)) {
                    portal.open();
                }
            }

            // Interaction de cellule : marcher sur un portail ouvert
            if (isCellInteraction && portal.isOpen()) {
                portalToEnter = portal;
            }
        }

        @Override
        public void interactWith(Rock rock, boolean isCellInteraction) {
            // Attaque avec pioche
            if (state == State.ATTACKING_WITH_PICKAXE && hasPickaxe) {
                rock.takeDamage(1);
            }
        }

        @Override
        public void interactWith(ICMazePlayer player, boolean isCellInteraction) {
            // Rien à faire
        }
    }
}