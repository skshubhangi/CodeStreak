//final main
package com.javafx;

import com.javafx.fire.firebase;
import com.javafx.Login.Login;

import javafx.application.Application;


import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize Firebase Firestore once
        firebase.initializeFirebase();

        // Launch the login window
        Login loginWindow = new Login();
        loginWindow.start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}