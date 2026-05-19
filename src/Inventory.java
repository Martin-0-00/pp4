import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Inventory {

    private final List<String> items = new ArrayList<>();
    private final Label label = new Label();
    private boolean open = false;
    private ImageView pictureView;
    private Label letterLabel;
    private Label letterContent;

    public Inventory() {
        label.setTextFill(Color.WHITE);
        label.setLayoutX(700);
        label.setLayoutY(20);
    }

    public void addItem(String item) {
        if (!items.contains(item)) {
            items.add(item);
        }
        refresh();
    }

    public void removeItem(String item) {
        items.remove(item);
        refresh();
    }

    public boolean hasItem(String item) {
        return items.contains(item);
    }

    public List<String> getItems() {
        return new ArrayList<>(items);
    }

    public void toggle(Pane root) {
        open = !open;

        if (open) {
            refresh();
            if (!root.getChildren().contains(label)) {
                root.getChildren().add(label);
            }

            // Display picture if in inventory
            if (items.contains("Old Photo") && pictureView == null) {
                try {
                    Image pictureImage = new Image(new FileInputStream("src/pictrue.png"));
                    pictureView = new ImageView(pictureImage);
                    pictureView.setFitWidth(100);
                    pictureView.setFitHeight(75);
                    pictureView.setLayoutX(50);
                    pictureView.setLayoutY(100);
                    root.getChildren().add(pictureView);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Display letter if in inventory
            if (items.contains("Family Letter") && letterLabel == null) {
                letterLabel = new Label("Family Letter");
                letterLabel.setTextFill(Color.WHITE);
                letterLabel.setStyle("-fx-font-size: 14px;");
                letterLabel.setLayoutX(200);
                letterLabel.setLayoutY(100);

                letterContent = new Label(
                    "My dearest,\n\n" +
                    "I hope this finds you well.\n" +
                    "Remember who you are.\n\n" +
                    "With love"
                );
                letterContent.setTextFill(Color.WHITE);
                letterContent.setStyle("-fx-font-size: 12px;");
                letterContent.setLayoutX(200);
                letterContent.setLayoutY(130);

                root.getChildren().add(letterLabel);
                root.getChildren().add(letterContent);
            }
        } else {
            root.getChildren().remove(label);
            if (pictureView != null) {
                root.getChildren().remove(pictureView);
                pictureView = null;
            }
            if (letterLabel != null) {
                root.getChildren().remove(letterLabel);
                letterLabel = null;
            }
            if (letterContent != null) {
                root.getChildren().remove(letterContent);
                letterContent = null;
            }
        }
    }

    public void refresh() {
        StringBuilder text = new StringBuilder("Inventory:\n");

        if (items.isEmpty()) {
            text.append("(empty)");
        } else {
            for (String item : items) {
                text.append("- ").append(item).append("\n");
            }
        }

        label.setText(text.toString());
    }
}