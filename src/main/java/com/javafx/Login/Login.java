package com.javafx.Login;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.javafx.Dashboard.Dashboard;
import com.javafx.fire.firebase;
import com.javafx.Registration.Registration;

public class Login extends Application {
    private Stage primaryStage;
    private TextField usernameField;
    private PasswordField passwordField;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Login");
       
        // Main VBox container
        HBox mainBox = new HBox();
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setSpacing(20);
        mainBox.setPadding(new Insets(40));

        // Set background image
        Image backgroundImage = new Image("assets/images/loginbg4.png"); // Make sure this path is correct
        BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
        mainBox.setBackground(new Background(background));
        //backgroundImage.setPreserveRatio(true);

     

        Image logoImage = new Image("assets/images/error.gif");
        ImageView logoImageView = new ImageView(logoImage);
        logoImageView.setFitWidth(300);
        logoImageView.setFitHeight(300);
        logoImageView.setPreserveRatio(true);
       

        // Create a circle clip for the image
        // Circle clip = new Circle(radius, radius, radius);
        // logoImageView.setClip(clip);
        

        HBox img = new HBox(30,logoImageView);
        img.setPadding(new Insets(20, 20, 20, 20));
        img.setStyle("-fx-background-radius:50");
        img.setAlignment(Pos.CENTER);

        Text titleText = new Text("Welcome to Your App");
        //titleText.setStyle("-fx-text-fill:white;");
        titleText.setFill(Color.WHITE);

        titleText.setFont(Font.font("Serif", FontWeight.BOLD, 30));

        // Login Form VBox
        VBox loginFormBox = new VBox();
        loginFormBox.setAlignment(Pos.CENTER);
       // loginFormBox.setSpacing(20);

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(300);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setMinWidth(150);
        loginButton.setStyle("-fx-background-color: #C738BD; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 30;");
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            try {
                // Check if the entered credentials match the ones stored in Firebase
                if (checkCredentials(username, password)) {
                    System.out.println("Login successful");
                    showAlert(Alert.AlertType.INFORMATION, "Login Successful", "Welcome back, " + username + "!");
                    clearFields(); // Clear fields after successful login
                    Dashboard dashboard = new Dashboard(username);
                    dashboard.start(primaryStage);

                } else {
                    System.out.println("Invalid username or password");
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
                }
            } catch (InterruptedException | ExecutionException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Error checking credentials: " + ex.getMessage());
            }
        });

        Hyperlink registerLink = new Hyperlink("Not a user? Register now");
        registerLink.setStyle("-fx-font-size: 20px; -fx-text-fill: yellow;");
        registerLink.setOnAction(e -> {
            Registration registration = new Registration();
            try {
                registration.start(primaryStage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        VBox hb =new VBox(titleText, usernameField, passwordField, loginButton, registerLink);
        hb.setSpacing(15);
        hb.setAlignment(Pos.CENTER);
        loginFormBox.getChildren().addAll(hb);

        // Add logo and title to main VBox
        HBox main = new HBox(50, img, loginFormBox);
        main.setStyle("-fx-background-color: rgba(255, 255, 255, 0.3); -fx-background-radius: 20;");
        main.setPrefSize(800, 100);
        main.setAlignment(Pos.CENTER);

        HBox fnl = new HBox(main);
        mainBox.getChildren().addAll(fnl);
        //fnl.setPrefSize(800, 600);

        // Scene setup
        Scene scene = new Scene(mainBox,1250,880);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private boolean checkCredentials(String username, String password) throws InterruptedException, ExecutionException {
        Firestore db = firebase.getDb();
        DocumentReference docRef = db.collection("users").document(username);
        DocumentReference credentialsDocRef = docRef.collection("credentials").document(username);
        DocumentSnapshot docSnap = credentialsDocRef.get().get();
        if (docSnap.exists()) {
            String storedPassword = docSnap.getString("password");
            return storedPassword.equals(password);
        }
        return false;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearFields() {
        usernameField.clear();
        passwordField.clear();
    }
}