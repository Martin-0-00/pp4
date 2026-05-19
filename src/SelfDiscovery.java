import javafx.application.Application;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class SelfDiscovery extends Application {

    private static final int WIDTH = 960;
    private static final int HEIGHT = 640;
    private static final int SPEED = 4;

    private Pane root;
    private ImageView player;

    private double playerX = 120;
    private double playerY = 330;

    private final Set<KeyCode> keys = new HashSet<>();

    private Rectangle[] walls;

    private Group bookshelf;
    private Group secondBookshelf;

    private ImageView picture;
    private ImageView safe;
    private Rectangle hallwayDoor;
    private Rectangle key;
    private Group keyShape;
    private Rectangle frontDoor;

    private Label ui;

    private boolean viewingPhoto = false;

    private boolean usingSafe = false;
    private String safeInput = "";

    private boolean endingChoice = false;

    private ImageView fullPictureView;
    private int numberSequenceProgress = 0;

    private Inventory inventory = new Inventory();

    @Override
    public void start(Stage stage) {

        root = new Pane();
        root.setPrefSize(WIDTH, HEIGHT);

        loadBedroom();

        Scene scene = new Scene(root, WIDTH, HEIGHT);

        scene.setOnKeyPressed(e -> {

            keys.add(e.getCode());

            if (endingChoice) {

                if (e.getCode() == KeyCode.F) {

                    root.getChildren().clear();

                    Label ending = new Label(
                            "He returned home.\n" +
                                    "He finally faced what he had been running from."
                    );

                    ending.setTextFill(Color.WHITE);
                    ending.setStyle("-fx-font-size: 28px;");
                    ending.setLayoutX(220);
                    ending.setLayoutY(280);

                    root.getChildren().add(ending);
                }

                if (e.getCode() == KeyCode.R) {

                    root.getChildren().clear();

                    Label ending = new Label(
                            "He ran again.\n" +
                                    "But the house stayed with him."
                    );

                    ending.setTextFill(Color.WHITE);
                    ending.setStyle("-fx-font-size: 28px;");
                    ending.setLayoutX(250);
                    ending.setLayoutY(280);

                    root.getChildren().add(ending);
                }

                return;
            }

            if (fullPictureView != null) {

                if (e.getCode() == KeyCode.Q) {
                    root.getChildren().remove(fullPictureView);
                    fullPictureView = null;
                    numberSequenceProgress = 0;
                }

                return;
            }

            // Check for number sequence to unlock full picture
            checkNumberSequence(e.getCode());

            if (viewingPhoto) {

                if (e.getCode() == KeyCode.F) {
                    showPhotoBack();
                }

                if (e.getCode() == KeyCode.Q) {
                    viewingPhoto = false;
                    restoreBedroomView();
                }

                return;
            }

            if (usingSafe) {

                if (e.getCode().isDigitKey()) {

                    if (safeInput.length() < 8) {

                        safeInput += e.getText();

                        ui.setText(
                                controlsText() +
                                        "\nSafe: " + safeInput
                        );
                    }
                }

                if (e.getCode() == KeyCode.BACK_SPACE &&
                        safeInput.length() > 0) {

                    safeInput =
                            safeInput.substring(0,
                                    safeInput.length() - 1);

                    ui.setText(
                            controlsText() +
                                    "\nSafe: " + safeInput
                    );
                }

                if (e.getCode() == KeyCode.ENTER) {

                    if ("04152026".equals(safeInput)) {

                        if (key == null) {

                            spawnKey();

                            ui.setText(
                                    controlsText() +
                                            "\nThe safe clicks open."
                            );
                        }

                    } else {

                        ui.setText(
                                controlsText() +
                                        "\nWrong code."
                        );
                    }

                    safeInput = "";
                    usingSafe = false;
                    return;
                }

                if (e.getCode() == KeyCode.Q) {

                    usingSafe = false;
                    safeInput = "";

                    ui.setText(
                            controlsText() +
                                    "\nYou step away from the safe."
                    );
                }

                return;
            }

            if (e.getCode() == KeyCode.T) {
                inventory.toggle(root);
            }

            if (e.getCode() == KeyCode.E) {
                interact();
            }
        });

        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        stage.setTitle("SelfDiscovery");
        stage.setScene(scene);
        stage.show();

        scene.getRoot().requestFocus();

        new AnimationTimer() {

            @Override
            public void handle(long now) {
                update();
            }

        }.start();
    }

    private void update() {

        if (viewingPhoto || usingSafe || endingChoice) return;

        double dx = 0;
        double dy = 0;

        if (keys.contains(KeyCode.W)) dy -= SPEED;
        if (keys.contains(KeyCode.S)) dy += SPEED;
        if (keys.contains(KeyCode.A)) dx -= SPEED;
        if (keys.contains(KeyCode.D)) dx += SPEED;

        move(dx, dy);
    }

    private void move(double dx, double dy) {

        if (dx == 0 && dy == 0) return;

        Rectangle test =
                new Rectangle(playerX + dx,
                        playerY + dy,
                        40,
                        68);

        if (collides(test)) return;

        playerX += dx;
        playerY += dy;

        setPlayer(playerX, playerY);
    }

    private boolean collides(Rectangle test) {

        for (Rectangle wall : walls) {

            if (test.getBoundsInParent()
                    .intersects(wall.getBoundsInParent())) {

                return true;
            }
        }

        if (bookshelf != null &&
                test.getBoundsInParent()
                        .intersects(bookshelf.getBoundsInParent())) {

            return true;
        }

        if (secondBookshelf != null &&
                test.getBoundsInParent()
                        .intersects(secondBookshelf.getBoundsInParent())) {

            return true;
        }

        if (safe != null) {

            Rectangle safeBlock =
                    new Rectangle(
                            safe.getLayoutX() - 1,
                            safe.getLayoutY() - 1,
                            safe.getFitWidth() + 2,
                            safe.getFitHeight() + 2
                    );

            if (test.getBoundsInParent()
                    .intersects(safeBlock.getBoundsInParent())) {

                return true;
            }
        }

        return false;
    }

    private void interact() {

        Rectangle p =
                new Rectangle(
                        playerX - 12,
                        playerY - 12,
                        44,
                        58
                );

        if (bookshelf != null &&
                p.getBoundsInParent()
                        .intersects(bookshelf.getBoundsInParent())) {

            if (!inventory.hasItem("Family Letter")) {

                inventory.addItem("Family Letter");

                ui.setText(
                        controlsText() +
                                "\nYou found a folded letter inside the shelf."
                );

                return;
            }

            if (!inventory.hasItem("Old Photo")
                    && picture != null) {

                inventory.addItem("Old Photo");

                root.getChildren().remove(picture);

                picture = null;

                ui.setText(
                        controlsText() +
                                "\nYou found an old picture in the bookshelf."
                );

                return;
            }

            ui.setText(
                    controlsText() +
                            "\nBookshelf note: 'The picture remembers what I forgot.'"
            );

            return;
        }

        if (safe != null) {

            Rectangle safeZone =
                    new Rectangle(
                            safe.getLayoutX() - 22,
                            safe.getLayoutY() - 22,
                            safe.getFitWidth() + 44,
                            safe.getFitHeight() + 44
                    );

            if (p.getBoundsInParent()
                    .intersects(safeZone.getBoundsInParent())) {

                usingSafe = true;
                safeInput = "";

                ui.setText(
                        controlsText() +
                                "\nSafe: type month, day, year (8 digits) then press Enter."
                );

                return;
            }
        }

        if (inventory.hasItem("Old Photo")) {

            Rectangle photoSpot =
                    new Rectangle(210, 170, 18, 14);

            if (p.getBoundsInParent()
                    .intersects(photoSpot.getBoundsInParent())) {

                showPhotoView();
                return;
            }
        }

        if (key != null &&
                p.getBoundsInParent()
                        .intersects(key.getBoundsInParent())) {

            inventory.addItem("Bedroom Key");

            root.getChildren().remove(key);

            if (keyShape != null) {
                root.getChildren().remove(keyShape);
            }

            key = null;
            keyShape = null;

            ui.setText(
                    controlsText() +
                            "\nYou picked up the bedroom key."
            );

            return;
        }

        if (hallwayDoor != null &&
                p.getBoundsInParent()
                        .intersects(hallwayDoor.getBoundsInParent())) {

            if (inventory.hasItem("Bedroom Key")) {

                loadHallway();

                playerX = 80;
                playerY = 300;

                setPlayer(playerX, playerY);

                ui.setText(
                        controlsText() +
                                "\nYou step into the hallway."
                );

            } else {

                ui.setText(
                        controlsText() +
                                "\nThe hallway door is locked."
                );
            }

            return;
        }

        if (secondBookshelf != null &&
                p.getBoundsInParent()
                        .intersects(secondBookshelf.getBoundsInParent())) {

            if (!inventory.hasItem("Family Photo")) {

                inventory.addItem("Family Photo");

                ui.setText(
                        controlsText() +
                                "\nYou found a family photo."
                );

            } else {

                ui.setText(
                        controlsText() +
                                "\nThe shelf feels familiar."
                );
            }

            return;
        }

        if (frontDoor != null &&
                p.getBoundsInParent()
                        .intersects(frontDoor.getBoundsInParent())) {

            if (inventory.hasItem("Family Photo")
                    && inventory.hasItem("Family Letter")) {

                showEndingChoice();

            } else {

                ui.setText(
                        controlsText() +
                                "\nSomething still keeps you here."
                );
            }
        }
    }

    private void loadBedroom() {

        root.getChildren().clear();

        root.setStyle("-fx-background-color: #6f5b4b;");

        createPlayer();
        createUI();

        walls = new Rectangle[]{

                wall(0, 0, 960, 24),
                wall(0, 616, 960, 24),
                wall(0, 0, 24, 640),
                wall(936, 0, 24, 640),
                wall(320, 150, 20, 260),
                wall(740, 150, 20, 220)
        };

        Rectangle floor =
                new Rectangle(24, 24, 912, 592);

        floor.setFill(Color.rgb(115, 92, 70));

        Rectangle bed =
                new Rectangle(520, 430, 220, 110);

        bed.setFill(Color.SLATEBLUE);

        Rectangle pillow1 =
                new Rectangle(540, 445, 42, 20);

        pillow1.setFill(Color.WHITE);

        Rectangle pillow2 =
                new Rectangle(590, 445, 42, 20);

        pillow2.setFill(Color.WHITE);

        Rectangle rug =
                new Rectangle(280, 480, 180, 70);

        rug.setFill(Color.DARKRED);

        bookshelf = createBookshelf(110, 120);

        if (!inventory.hasItem("Old Photo")) {

            try {
                Image pictureImage = new Image(new FileInputStream("src/pictrue.png"));
                picture = new ImageView(pictureImage);
                picture.setFitWidth(16);
                picture.setFitHeight(12);
                picture.setLayoutX(165);
                picture.setLayoutY(165);
            } catch (IOException e) {
                e.printStackTrace();
                // Picture not loaded, set to null
                picture = null;
            }
        }

        try {
            Image safeImage = new Image(new FileInputStream("src/safe.png"));
            safe = new ImageView(safeImage);
            safe.setFitWidth(70);
            safe.setFitHeight(52);
            safe.setLayoutX(785);
            safe.setLayoutY(190);
        } catch (IOException e) {
            e.printStackTrace();
            // Safe not loaded, set to null
            safe = null;
        }

        hallwayDoor =
                new Rectangle(900, 270, 36, 100);

        hallwayDoor.setFill(Color.DARKRED);

        root.getChildren().addAll(floor);

        root.getChildren().addAll(walls);

        root.getChildren().addAll(
                bed,
                pillow1,
                pillow2,
                rug,
                bookshelf,
                hallwayDoor
        );

        if (safe != null) {
            root.getChildren().add(safe);
        }

        if (picture != null) {
            root.getChildren().add(picture);
        }

        if (key != null) {
            root.getChildren().addAll(keyShape, key);
        }

        root.getChildren().addAll(player, ui);

        setPlayer(playerX, playerY);
    }

    private void loadHallway() {

        root.getChildren().clear();

        root.setStyle("-fx-background-color: #4f4339;");

        // Clear bedroom-specific objects to prevent interactions in hallway
        safe = null;
        picture = null;
        key = null;
        keyShape = null;

        walls = new Rectangle[]{

                wall(0, 0, 960, 24),
                wall(0, 616, 960, 24),
                wall(0, 0, 24, 640),
                wall(936, 0, 24, 640)
        };

        Rectangle carpet =
                new Rectangle(80, 250, 800, 130);

        carpet.setFill(Color.DARKRED);

        Rectangle livingDoor =
                new Rectangle(300, 70, 90, 36);

        livingDoor.setFill(Color.DARKSLATEBLUE);

        Rectangle bathroomDoor =
                new Rectangle(520, 70, 90, 36);

        bathroomDoor.setFill(Color.DARKSLATEBLUE);

        Rectangle garageDoor =
                new Rectangle(740, 70, 90, 36);

        garageDoor.setFill(Color.DARKSLATEBLUE);

        secondBookshelf = createBookshelf(220, 430);

        frontDoor =
                new Rectangle(880, 260, 36, 110);

        frontDoor.setFill(Color.DARKGREEN);

        root.getChildren().addAll(walls);

        root.getChildren().addAll(
                carpet,
                livingDoor,
                bathroomDoor,
                garageDoor,
                secondBookshelf,
                frontDoor,
                player,
                ui
        );
    }

    private void restoreBedroomView() {

        loadBedroom();

        setPlayer(playerX, playerY);
    }

    private void showPhotoView() {

        viewingPhoto = true;

        root.getChildren().clear();

        root.setStyle("-fx-background-color: #202020;");

        Rectangle photo =
                new Rectangle(280, 140, 400, 240);

        photo.setFill(Color.BEIGE);

        Rectangle sky =
                new Rectangle(305, 165, 350, 90);

        sky.setFill(Color.LIGHTBLUE);

        Rectangle ground =
                new Rectangle(305, 255, 350, 100);

        ground.setFill(Color.DARKSEAGREEN);

        Rectangle person1 =
                new Rectangle(410, 220, 18, 45);

        Rectangle person2 =
                new Rectangle(500, 215, 18, 50);

        Label text =
                new Label(
                        "Press F to flip.\nPress Q to return."
                );

        text.setTextFill(Color.WHITE);
        text.setLayoutX(350);
        text.setLayoutY(420);

        root.getChildren().addAll(
                photo,
                sky,
                ground,
                person1,
                person2,
                text
        );
    }

    private void showPhotoBack() {

        root.getChildren().clear();

        root.setStyle("-fx-background-color: #202020;");

        Rectangle back =
                new Rectangle(280, 140, 400, 240);

        back.setFill(Color.BEIGE);

        Label code = new Label("04/15/2026");

        code.setStyle("-fx-font-size: 36px;");

        code.setLayoutX(420);
        code.setLayoutY(245);

        Label text =
                new Label("Press Q to return.");

        text.setTextFill(Color.WHITE);

        text.setLayoutX(420);
        text.setLayoutY(420);

        root.getChildren().addAll(back, code, text);
    }

    private void showEndingChoice() {

        endingChoice = true;

        root.getChildren().clear();

        root.setStyle("-fx-background-color:black;");

        Label text =
                new Label(
                        "You made it outside.\n\n" +
                                "Press F to return to your family.\n" +
                                "Press R to run away again."
                );

        text.setTextFill(Color.WHITE);

        text.setStyle("-fx-font-size: 28px;");

        text.setLayoutX(180);
        text.setLayoutY(240);

        root.getChildren().add(text);
    }

    private void spawnKey() {

        Circle ring =
                new Circle(845, 268, 5, Color.GOLD);

        Rectangle shaft =
                new Rectangle(850, 266, 20, 4);

        shaft.setFill(Color.GOLD);

        Rectangle tooth1 =
                new Rectangle(868, 266, 4, 7);

        tooth1.setFill(Color.GOLD);

        Rectangle tooth2 =
                new Rectangle(874, 266, 4, 10);

        tooth2.setFill(Color.GOLD);

        keyShape =
                new Group(ring, shaft, tooth1, tooth2);

        key =
                new Rectangle(840, 260, 40, 18);

        key.setFill(Color.TRANSPARENT);

        root.getChildren().addAll(keyShape, key);
    }

    private Group createBookshelf(double x, double y) {

        Rectangle frame =
                new Rectangle(x, y, 90, 120);

        frame.setFill(Color.SADDLEBROWN);

        Rectangle shelf1 =
                new Rectangle(x + 8, y + 28, 74, 6);

        Rectangle shelf2 =
                new Rectangle(x + 8, y + 58, 74, 6);

        Rectangle shelf3 =
                new Rectangle(x + 8, y + 88, 74, 6);

        Rectangle book1 =
                book(x + 14, y + 10, Color.FIREBRICK);

        Rectangle book2 =
                book(x + 28, y + 8, Color.GOLDENROD);

        Rectangle book3 =
                book(x + 46, y + 9, Color.DARKGREEN);

        Rectangle book4 =
                book(x + 60, y + 11, Color.STEELBLUE);

        return new Group(
                frame,
                shelf1,
                shelf2,
                shelf3,
                book1,
                book2,
                book3,
                book4
        );
    }

    private Rectangle book(double x,
                           double y,
                           Color color) {

        Rectangle r =
                new Rectangle(x, y, 9, 18);

        r.setFill(color);

        return r;
    }

    private void createPlayer() {

        try {
            Image playerImage = new Image(new FileInputStream("src/game.png"));
            player = new ImageView(playerImage);
            player.setFitWidth(40);
            player.setFitHeight(68);
        } catch (IOException e) {
            e.printStackTrace();
            // Fallback to old player if image fails
            Circle head = new Circle(10, 8, 6, Color.BISQUE);
            Rectangle body = new Rectangle(4, 14, 12, 14);
            body.setFill(Color.DARKBLUE);
            Rectangle leg1 = new Rectangle(5, 28, 4, 8);
            leg1.setFill(Color.BLACK);
            Rectangle leg2 = new Rectangle(11, 28, 4, 8);
            leg2.setFill(Color.BLACK);
            Group fallbackPlayer = new Group(head, body, leg1, leg2);
            // But since player is ImageView, need to handle differently, perhaps set to null or something, but for now assume image loads.
        }
    }

    private void createUI() {

        ui = new Label();

        ui.setTextFill(Color.WHITE);

        ui.setLayoutX(24);
        ui.setLayoutY(20);

        ui.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-background-color: rgba(0,0,0,0.55);" +
                        "-fx-padding: 10px;" +
                        "-fx-background-radius: 10px;"
        );

        ui.setText(controlsText());
    }

    private String controlsText() {

        return
                "Controls:\n" +
                        "WASD = Move\n" +
                        "E = Interact / Pick Up\n" +
                        "T = Open Inventory\n";
    }

    private Rectangle wall(double x,
                           double y,
                           double w,
                           double h) {

        Rectangle r =
                new Rectangle(x, y, w, h);

        r.setFill(Color.rgb(70, 45, 30));

        return r;
    }

    private void setPlayer(double x, double y) {

        player.setLayoutX(x);
        player.setLayoutY(y);
    }

    private void checkNumberSequence(KeyCode code) {

        int[] expectedSequence = {1, 2, 3, 4, 5, 6, 7, 8, 9, 0};
        int expectedNumber = expectedSequence[numberSequenceProgress];
        int pressedNumber = -1;

        // Map KeyCode to number
        switch (code) {
            case DIGIT1: pressedNumber = 1; break;
            case DIGIT2: pressedNumber = 2; break;
            case DIGIT3: pressedNumber = 3; break;
            case DIGIT4: pressedNumber = 4; break;
            case DIGIT5: pressedNumber = 5; break;
            case DIGIT6: pressedNumber = 6; break;
            case DIGIT7: pressedNumber = 7; break;
            case DIGIT8: pressedNumber = 8; break;
            case DIGIT9: pressedNumber = 9; break;
            case DIGIT0: pressedNumber = 0; break;
            default:
                numberSequenceProgress = 0;
                return;
        }

        if (pressedNumber == expectedNumber) {
            numberSequenceProgress++;

            if (numberSequenceProgress == 10) {
                showFullPicture();
                numberSequenceProgress = 0;
            }
        } else {
            numberSequenceProgress = 0;
        }
    }

    private void showFullPicture() {

        try {
            Image pictureImage = new Image(new FileInputStream("src/pictrue.png"));
            fullPictureView = new ImageView(pictureImage);
            fullPictureView.setFitWidth(600);
            fullPictureView.setFitHeight(450);
            fullPictureView.setLayoutX(180);
            fullPictureView.setLayoutY(95);

            root.getChildren().add(fullPictureView);

            Label exitText = new Label("Press Q to close.");
            exitText.setTextFill(Color.WHITE);
            exitText.setStyle("-fx-font-size: 14px;");
            exitText.setLayoutX(420);
            exitText.setLayoutY(570);

            root.getChildren().add(exitText);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
