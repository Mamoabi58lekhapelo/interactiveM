package com.example.demo;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.*;

public class HelloApplication extends Application {
    private final Map<String, List<String>> albums = new LinkedHashMap<>();
    private final Map<String, String> selectedImages = new HashMap<>();

    private BorderPane root;
    private VBox sidebar;
    private VBox contentBox;
    private Label titleLabel;

    private String currentAlbum = null;

    private static final int IMAGE_BUTTON_WIDTH = 140;
    private static final int IMAGE_BUTTON_HEIGHT = 100;

    @Override
    public void start(Stage primaryStage) {
        setupAlbums();

        root = new BorderPane();

        // Sidebar
        sidebar = createSidebar();

        // Title
        titleLabel = new Label("Image Gallery");
        titleLabel.setFont(Font.font(24));
        titleLabel.setPadding(new Insets(15));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setStyle("-fx-background-color: #2E3B4E;");

        contentBox = new VBox(15);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(15));

        root.setLeft(sidebar);
        root.setTop(titleLabel);
        root.setCenter(contentBox);

        showAllPictures();

        Scene scene = new Scene(root, 1000, 700);
        scene.setFill(Color.LIGHTGRAY);
        primaryStage.setTitle("Modern Image Gallery");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #1F2A38;");
        sidebar.setPrefWidth(180);
        sidebar.setAlignment(Pos.TOP_CENTER);

        Label navTitle = new Label("Navigation");
        navTitle.setTextFill(Color.WHITE);
        navTitle.setFont(Font.font(16));

        Button allPicsBtn = new Button("All Pictures");
        Button albumsBtn = new Button("Albums");

        for (Button btn : List.of(allPicsBtn, albumsBtn)) {
            btn.setPrefWidth(140);
            btn.setStyle("-fx-background-color: #2E3B4E; -fx-text-fill: white;");
            btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #3A4A60; -fx-text-fill: white;"));
            btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #2E3B4E; -fx-text-fill: white;"));
        }

        allPicsBtn.setOnAction(e -> {
            currentAlbum = null;
            showAllPictures();
        });

        albumsBtn.setOnAction(e -> {
            currentAlbum = null;
            showAlbumList();
        });

        sidebar.getChildren().addAll(navTitle, allPicsBtn, albumsBtn);
        return sidebar;
    }

    private void setupAlbums() {
        albums.put("Favorites", new ArrayList<>(List.of("cake.jpeg", "popi.jpeg")));
        albums.put("School Boy", new ArrayList<>(List.of("schoolboy.jpeg")));
        albums.put("School", new ArrayList<>(List.of("schoolboy.jpeg", "school.jpeg")));
        albums.put("My Birthday", new ArrayList<>(List.of("cake.jpeg")));
        albums.put("Others", new ArrayList<>(List.of("car.jpeg")));    }

    private void showAllPictures() {
        titleLabel.setText("All Photos");
        contentBox.getChildren().clear();

        Set<String> allImages = new LinkedHashSet<>();
        for (List<String> imgs : albums.values()) {
            allImages.addAll(imgs);
        }
        List<String> imageList = new ArrayList<>(allImages);
        Collections.reverse(imageList);

        if (imageList.isEmpty()) {
            Label label = new Label("No Photos found.");
            label.setTextFill(Color.GRAY);
            contentBox.getChildren().add(label);
            return;
        }

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        int col = 0, row = 0;
        for (String imageName : imageList) {
            VBox imageCard = createImageCard(imageName, null);
            grid.add(imageCard, col++, row);
            if (col >= 4) {
                col = 0;
                row++;
            }
        }

        contentBox.getChildren().add(grid);
    }

    private void showAlbumList() {
        titleLabel.setText("Albums");
        contentBox.getChildren().clear();

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        int col = 0, row = 0;
        for (String albumName : albums.keySet()) {
            List<String> imgs = albums.get(albumName);
            String thumbnail = !imgs.isEmpty() ? imgs.get(imgs.size() - 1) : "default.png";

            ImageView thumbView = new ImageView(new Image(getClass().getResource("/images/" + thumbnail).toExternalForm(), 120, 90, true, true));
            Button btn = new Button();
            btn.setGraphic(thumbView);
            btn.setStyle("-fx-background-color: #fff; -fx-border-radius: 10; -fx-background-radius: 10;");
            btn.setOnAction(e -> {
                currentAlbum = albumName;
                showImagesInAlbum(albumName);
            });

            Label label = new Label(albumName + " (" + imgs.size() + ")");
            VBox card = new VBox(8, btn, label);
            card.setAlignment(Pos.CENTER);

            grid.add(card, col++, row);
            if (col >= 3) {
                col = 0;
                row++;
            }
        }

        ;

        contentBox.getChildren().add(grid);
    }

    private void showImagesInAlbum(String albumName) {
        titleLabel.setText("Album: " + albumName);
        contentBox.getChildren().clear();

        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> {
            currentAlbum = null;
            showAlbumList();
        });

        FlowPane flow = new FlowPane();
        flow.setHgap(15);
        flow.setVgap(15);
        flow.setPadding(new Insets(10));
        flow.setAlignment(Pos.TOP_CENTER);

        List<String> imgs = albums.get(albumName);
        if (imgs == null || imgs.isEmpty()) {
            Label label = new Label("No images in this album.");
            contentBox.getChildren().addAll(backBtn, label);
            return;
        }

        List<String> reversed = new ArrayList<>(imgs);
        Collections.reverse(reversed);
        for (String img : reversed) {
            flow.getChildren().add(createImageCard(img, albumName));
        }

        contentBox.getChildren().addAll(backBtn, flow);
    }

    private VBox createImageCard(String imageName, String album) {
        ImageView view = new ImageView(new Image(getClass().getResource("/images/" + imageName).toExternalForm(), IMAGE_BUTTON_WIDTH, IMAGE_BUTTON_HEIGHT, true, true));

        Button imgBtn = new Button();
        imgBtn.setGraphic(view);
        imgBtn.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
        imgBtn.setOnMouseClicked((MouseEvent e) -> {
            if (e.getClickCount() == 2) {
                openImagePopup("/images/" + imageName, imageName, album);
            }
        });

        Label name = new Label(imageName);
        name.setFont(Font.font(12));
        VBox box = new VBox(5, imgBtn, name);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void openImagePopup(String path, String name, String albumOfImage) {
        selectedImages.clear();
        selectedImages.put(name, albumOfImage);

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(name);

        ImageView imageView = new ImageView(new Image(getClass().getResource(path).toExternalForm()));
        imageView.setFitWidth(520);
        imageView.setPreserveRatio(true);


        VBox layout = new VBox(10, imageView);
        layout.setStyle("-fx-background-color: #1e1e1e;");
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 550, 600);
        scene.setFill(Color.BLACK);
        popup.setScene(scene);
        popup.showAndWait();
    }



    private void showAddAlbumDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("New Album");

        TextField nameField = new TextField();
        Label error = new Label();
        error.setTextFill(Color.RED);

        Button add = new Button("Add");
        add.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) error.setText("Cannot be empty.");
            else if (albums.containsKey(name)) error.setText("Already exists.");
            else {
                albums.put(name, new ArrayList<>());
                dialog.close();
                showAlbumList();
            }
        });

        VBox box = new VBox(10, new Label("Album Name:"), nameField, error, add);
        box.setPadding(new Insets(15));
        dialog.setScene(new Scene(box, 300, 150));
        dialog.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
