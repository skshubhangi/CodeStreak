package com.javafx.Registration;

import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteBatch;
import com.javafx.fire.firebase;
import com.javafx.Login.Login;


public class Registration extends Application {
    private static Firestore db;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("User Registration");

        // GridPane for registration fields
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setPadding(new Insets(25, 25, 25, 25));

        // Title Label
        Label titleLabel = new Label("User Registration");
        // titleLabel.setFont(Font.font("Arial", 24));
        titleLabel.setStyle("-fx-text-fill:white;");
        
        titleLabel.setFont(Font.font("Serif", FontWeight.BOLD, 30));

        //titleLabel.setTextFill(Color.rgb(68, 108, 179));
        GridPane.setHalignment(titleLabel, HPos.CENTER);
        grid.add(titleLabel, 0, 0, 2, 1);

        // Firstname Label and TextField
        Label firstnameLabel = new Label("First Name:");
        firstnameLabel.setStyle("-fx-text-fill:white;");
        grid.add(firstnameLabel, 0, 1);
        TextField firstnameTextField = new TextField();
        grid.add(firstnameTextField, 1, 1);
        firstnameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));


        // Lastname Label and TextField
        Label lastnameLabel = new Label("Last Name:");
        lastnameLabel.setStyle("-fx-text-fill:white;");
        grid.add(lastnameLabel, 0, 2);
        TextField lastnameTextField = new TextField();
        grid.add(lastnameTextField, 1, 2);
        lastnameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        // Mobile Number Label and TextField
        Label mobileNumberLabel = new Label("Mobile Number:");
        mobileNumberLabel.setStyle("-fx-text-fill:white;");
        grid.add(mobileNumberLabel, 0, 3);
        TextField mobileNumberTextField = new TextField();
        grid.add(mobileNumberTextField, 1, 3);
        mobileNumberLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        // Username Label and TextField
        Label usernameLabel = new Label("Username:");
        usernameLabel.setStyle("-fx-text-fill:white;");
        grid.add(usernameLabel, 0, 4);
        TextField usernameTextField = new TextField();
        grid.add(usernameTextField, 1, 4);
        usernameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        // Password Label and PasswordField
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-text-fill:white;");
        grid.add(passwordLabel, 0, 5);
        PasswordField passwordField = new PasswordField();
        grid.add(passwordField, 1, 5);
        passwordLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        // Register Button
        Button registerButton = new Button("Register");
        registerButton.setMinWidth(150);
        registerButton.setStyle("-fx-background-color: #C738BD; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 30;");
        registerButton.setOnAction(e -> {
            String firstname = firstnameTextField.getText();
            String lastname = lastnameTextField.getText();
            String mobileNumber = mobileNumberTextField.getText();
            String username = usernameTextField.getText();
            String password = passwordField.getText();

            try {
                if (validateFields(firstname, lastname, mobileNumber, username, password)) {
                    // Check username uniqueness synchronously
                    if (isUsernameUnique(username)) {
                        // Validate mobile number format synchronously
                        if (isMobileNumberValid(mobileNumber)) {
                            // Validate password complexity synchronously
                            if (isPasswordValid(password)) {
                                // Create user if all checks pass
                                createUser(firstname, lastname, mobileNumber, username, password);
                                showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "You can log in now..!");
                                clearFields();
                                // Navigate back to login window
                                new Login().start(primaryStage);
                            } else {
                                showAlert(Alert.AlertType.ERROR, "Password Error", "Password must contain at least one digit, one lowercase letter, one uppercase letter, one special character, and be at least 5 characters long.");
                            }
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Mobile Number Error", "Invalid mobile number format.");
                        }
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Username Error", "Username already exists. Please choose another.");
                    }
                }
            } catch (InterruptedException | ExecutionException ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Error registering user: " + ex.getMessage());
            }
        });

        // VBox for registration form and register button
        VBox vbox = new VBox(20);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(20));
        //vbox.setBackground(new Background(new BackgroundFill(Color.rgb(240, 240, 240), new CornerRadii(10), Insets.EMPTY)));
       // vbox.setBorder(new Border(new BorderStroke(Color.rgb(200, 200, 200), BorderStrokeStyle.SOLID, new CornerRadii(10), BorderWidths.DEFAULT)));
        //DropShadow dropShadow = new DropShadow();
       // dropShadow.setRadius(5);
       // dropShadow.setColor(Color.rgb(150, 150, 150));
        //vbox.setEffect(dropShadow);
        vbox.getChildren().addAll(grid, registerButton);

        
        Image logoImage = new Image("/assets/images/error.gif");
        ImageView logoImageView = new ImageView(logoImage);
        logoImageView.setFitWidth(300);
        logoImageView.setFitHeight(300);
        logoImageView.setPreserveRatio(true);
        HBox img = new HBox(logoImageView);
       // img.setPadding(new Insets(20, 20, 20, 20));
        img.setStyle("-fx-background-radius:50");
        img.setAlignment(Pos.CENTER);
        HBox hb1=new HBox(img,vbox);
        hb1.setStyle("-fx-background-color: rgba(255, 255, 255, 0.3); -fx-background-radius: 20;");
        hb1.setPrefSize(800, 400);
        hb1.setAlignment(Pos.CENTER);
        

        // Outer VBox for spacing and background color
        HBox outerVBox = new HBox(hb1);
        outerVBox.setPadding(new Insets(50));
        outerVBox.setAlignment(Pos.CENTER);
        
        //outerVBox.setBackground(new Background(new BackgroundFill(Color.rgb(240, 248, 255), new CornerRadii(0), Insets.EMPTY)));
        
        //outerVBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8); -fx-background-radius: 20;");
        //outerVBox.setPrefSize(800, 400);
        //outerVBox.setAlignment(Pos.CENTER);

        Image backgroundImage = new Image("assets/images/loginbg4.png"); // Ensure this path is correct
       // BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,BackgroundSize.DEFAULT);
        outerVBox.setBackground(new Background(background));
        

        // Set scene and show stage
        Scene scene = new Scene(outerVBox, 1250, 880);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void createUser(String firstname, String lastname, String mobileNumber, String username, String password)
            throws InterruptedException, ExecutionException {
        Firestore db = firebase.getDb();
        // Ensure db is initialized properly before usage
        if (db == null) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Firestore database is not initialized.");
            return;
        }

        // Create user document
        DocumentReference userDocRef = db.collection("users").document(username);
        Map<String, Object> userData = new HashMap<>();
        userData.put("firstname", firstname);
        userData.put("lastname", lastname);
        userData.put("mobileNumber", mobileNumber);
        userDocRef.set(userData);

        // Create credentials document
        DocumentReference credentialsDocRef = userDocRef.collection("credentials").document(username);
        Map<String, Object> credentials = new HashMap<>();
        credentials.put("username", username);
        credentials.put("password", password);
        credentialsDocRef.set(credentials);

        // Create the messages collection
        WriteBatch batch = db.batch();
        DocumentReference messagesDocRef = userDocRef.collection("Friends").document(username); 
        Map<String, Object> data = new HashMap<>(); 
        data.put("msg", "Hello");
        batch.set(messagesDocRef, data); 
        batch.commit().get();
    }

    private boolean validateFields(String firstname, String lastname, String mobileNumber, String username, String password) {
        // Perform validation here
        if (firstname.isEmpty() || lastname.isEmpty() || mobileNumber.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "All fields are required.");
            return false;
        }
        if (!username.matches("[a-zA-Z0-9_]+")) {
            showAlert(Alert.AlertType.ERROR, "Username Error", "Username can only contain letters, numbers, and underscores.");
            return false;
        }
        if (!isMobileNumberValid(mobileNumber)) {
            showAlert(Alert.AlertType.ERROR, "Mobile Number Error", "Invalid mobile number format.");
            return false;
        }
        if (!isPasswordValid(password)) {
            showAlert(Alert.AlertType.ERROR, "Password Error", "Password must contain at least one digit, one lowercase letter, one uppercase letter, one special character, and be at least 5 characters long.");
            return false;
        }
        return true;
    }

    private boolean isUsernameUnique(String username) throws InterruptedException, ExecutionException {
        Firestore db = firebase.getDb();
        if (db == null) {
            throw new IllegalStateException("Firestore database is not initialized.");
        }

        DocumentReference usernameRef = db.collection("users").document(username);
        return !usernameRef.get().get().exists();
    }

    private boolean isMobileNumberValid(String mobileNumber) {
        // Validate mobile number format (example: 10-digit number)
        return mobileNumber.matches("\\d{10}"); // Example: 10-digit mobile number
    }

    private boolean isPasswordValid(String password) {
        // Password complexity check
        if (password.length() < 5) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }

            // If all criteria are met, no need to continue checking
            if (hasUppercase && hasLowercase && hasDigit && hasSpecialChar) {
                return true;
            }
        }

        return hasUppercase && hasLowercase && hasDigit && hasSpecialChar;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearFields() {
        // Clear all input fields
    }

   
}