package com.javafx.Dashboard;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class AboutUs extends Application {

    @Override
    public void start(Stage primaryStage) {
        
        Image image = new Image("/assets/images/AboutUs.jpg");
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(1250);
        imageView.setFitHeight(880);
        
        HBox hb = new HBox(imageView);

        // Create a Scene with the BorderPane
        Scene scene = new Scene(hb, 1250, 880);

        // Set up the Stage
        primaryStage.setTitle("JavaFX Background Image Example");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}