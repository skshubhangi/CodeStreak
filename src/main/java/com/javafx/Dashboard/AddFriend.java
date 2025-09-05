// package com.javafx.Dashboard;

// import com.google.api.core.ApiFuture;
// import com.google.auth.oauth2.GoogleCredentials;
// import com.google.cloud.firestore.*;

// import javafx.application.Application;
// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.Scene;
// import javafx.scene.control.Button;
// import javafx.scene.control.TextField;
// import javafx.scene.image.Image;
// import javafx.scene.image.ImageView;
// import javafx.scene.layout.Background;
// import javafx.scene.layout.BackgroundImage;
// import javafx.scene.layout.BackgroundPosition;
// import javafx.scene.layout.BackgroundRepeat;
// import javafx.scene.layout.BackgroundSize;
// import javafx.scene.layout.VBox;
// import javafx.stage.Stage;


// import java.io.FileInputStream;
// import java.io.IOException;
// import java.util.HashMap;
// import java.util.Map;
// import java.util.concurrent.ExecutionException;
// import java.util.concurrent.Executor;
// import java.util.concurrent.Executors;

// public class AddFriend extends Application {
// public String username;

//     AddFriend(){
//         this.username = username;
//     }
//     private static final String FIREBASE_KEY_PATH = "E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json";
//     // private static final String PROJECT_ID = "45963082713";

//     private Firestore db;
//     private TextField usernameField;

//     // Executor to handle Firestore operations asynchronously
//     private Executor executor = Executors.newCachedThreadPool();

//     @Override
//     public void init() throws Exception {
//         // Initialize Firestore with service account credentials
//         GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream(FIREBASE_KEY_PATH));
//         FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
//                 .setCredentials(credentials)
//                 //.setProjectId(PROJECT_ID)
//                 .build();
//         db = firestoreOptions.getService();
//     }

//     @Override
//     public void start(Stage primaryStage) {
//         primaryStage.setTitle("Add Friend");

//         VBox root = new VBox(10);

//         // Set background image
//         // BackgroundImage backgroundImage = new BackgroundImage(
//         //         new Image(getClass().getResource("/Assets/images/bg.jpg").toExternalForm(), 800, 400, false, true),BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT,
//         //         BackgroundSize.DEFAULT);
//         // root.setBackground(new Background(backgroundImage));
//         Image backgroundImage = new Image("/assets/images/ok.jpg"); // Ensure this path is correct
//         // BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
//         // BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
//         BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
//         root.setBackground(new Background(background));

//         root.setAlignment(Pos.TOP_CENTER); // Align contents to the top center
//         root.setPadding(new Insets(20)); // Add padding around the VBox

//         Button backButton = new Button("Back");
//        // backButton.setPadding(new Insets(0, , 0, 100));;
//        backButton.setStyle("-fx-background-radius:10px;");
//        backButton.setStyle("-fx-backround-color:white");
//         backButton.setOnAction(e -> {
//             // Implement your back navigation logic here
//             Dashboard db=new Dashboard(username);
//             db.start(primaryStage);
//             //System.out.println("Back button pressed");
//         });

//         usernameField = new TextField();
//         usernameField.setPromptText("Enter username");
//         usernameField.setMaxSize(400, 300);

//         Button addButton = new Button("Add Friend");
//         addButton.setPrefHeight(500);
//         addButton.setPrefWidth(100);
//         addButton.setStyle("-fx-background-radius:10px;");
//         addButton.setOnAction(e -> addFriend());

//         VBox hb = new VBox();
//         hb.setStyle("-fx-background-color:yellow");
//         hb.setMaxHeight(200);

//         // Add username field and button to VBox
//         root.getChildren().addAll(usernameField, addButton, hb,backButton);
//         VBox.setMargin(usernameField, new Insets(10)); // Adjust margin for usernameField

//         // Add image at the bottom
//         Image bottomImage = new Image(getClass().getResource("/assets/images/add.png").toExternalForm());
//         ImageView imageView = new ImageView(bottomImage);
//         root.getChildren().add(imageView);
//         // VBox.setMargin(imageView, new Insets(10)); // Adjust margin for imageView
//        // VBox.setPadding(new Insets(10, 20,20, 30));
//        VBox.setMargin(imageView, new Insets(10,10,10,70));

//         // Set up scene
//         Scene scene = new Scene(root, 1250, 880);
//         primaryStage.setScene(scene);
//         primaryStage.show();
//     }

//     private void addFriend() {
//         String username = usernameField.getText().trim();
//         if (!username.isEmpty()) {
//             // Reference to the current user's document
//             String currentUser = username; // Replace with actual username
//             DocumentReference currentUserDocRef = db.collection("users").document(currentUser);

//             // Reference to the 'Friends' collection within the current user's document
//             CollectionReference currentUserFriendsCollection = currentUserDocRef.collection("Friends");

//             // Data to be set (can be empty or you can set any data you need)
//             Map<String, Object> friendData = new HashMap<>();

//             // Add a new document for the friend in the current user's 'Friends' collection
//             ApiFuture<WriteResult> currentUserFuture = currentUserFriendsCollection.document(username).set(friendData);

//             // Reference to the friend's document
//             DocumentReference friendUserDocRef = db.collection("users").document(username);

//             // Reference to the 'Friends' collection within the friend's document
//             CollectionReference friendUserFriendsCollection = friendUserDocRef.collection("Friends");

//             // Add a new document for the current user in the friend's 'Friends' collection
//             ApiFuture<WriteResult> friendUserFuture = friendUserFriendsCollection.document(currentUser).set(friendData);

//             // Asynchronously handle task completion for both operations
//             currentUserFuture.addListener(() -> {
//                 try {
//                     // Get the result of the operation for the current user
//                     WriteResult currentUserResult = currentUserFuture.get();
//                     System.out.println("Friend added to current user's list successfully! Result: " + currentUserResult);
//                 } catch (InterruptedException | ExecutionException ex) {
//                     System.err.println("Error adding friend to current user's list: " + ex.getMessage());
//                 }
//             }, executor);

//             friendUserFuture.addListener(() -> {
//                 try {
//                     // Get the result of the operation for the friend user
//                     WriteResult friendUserResult = friendUserFuture.get();
//                     System.out.println("Current user added to friend's list successfully! Result: " + friendUserResult);
//                 } catch (InterruptedException | ExecutionException ex) {
//                     System.err.println("Error adding current user to friend's list: " + ex.getMessage());
//                 }
//             }, executor);
//         }
//     }
// }


// // import com.google.api.core.ApiFuture;
// // import com.google.auth.oauth2.GoogleCredentials;
// // import com.google.cloud.firestore.*;

// // import javafx.application.Application;
// // import javafx.geometry.Insets;
// // import javafx.geometry.Pos;
// // import javafx.scene.Scene;
// // import javafx.scene.control.Button;
// // import javafx.scene.control.TextField;
// // import javafx.scene.image.Image;
// // import javafx.scene.image.ImageView;
// // import javafx.scene.layout.*;
// // import javafx.stage.Stage;

// // import java.io.FileInputStream;
// // import java.io.IOException;
// // import java.util.HashMap;
// // import java.util.Map;
// // import java.util.concurrent.CompletableFuture;
// // import java.util.concurrent.ExecutionException;
// // import java.util.concurrent.Executor;
// // import java.util.concurrent.Executors;

// // import javax.swing.plaf.InsetsUIResource;

// // public class AddFriend extends Application {



// //     private static final String FIREBASE_KEY_PATH = "codestreak\\src\\main\\resources\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json";
// //     private Firestore db;
// //     private TextField usernameField;
// //     private Executor executor = Executors.newCachedThreadPool();
// //     public String username;
// //     public AddFriend(username){
// //         this.username = username;
// //     }

// //     @Override
// //     public void init() throws Exception {

// //         // Initialize Firestore with service account credentials
// //         GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream(FIREBASE_KEY_PATH));
// //         FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
// //                 .setCredentials(credentials)
// //                 .build();
// //         db = firestoreOptions.getService();
// //     }

// //     // @Override
// //     // public void start(Stage primaryStage) {
// //     //     primaryStage.setTitle("Add Friend");

// //     //     VBox root = new VBox(10);

// //     //     // Set background image
// //     //     // BackgroundImage backgroundImage = new BackgroundImage(
// //     //     //         new Image(getClass().getResource("/Assets/images/bg.jpg").toExternalForm(), 800, 400, false, true),BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT,
// //     //     //         BackgroundSize.DEFAULT);
// //     //     // root.setBackground(new Background(backgroundImage));
// //     //     Image backgroundImage = new Image("/Assets/images/ok.jpg"); // Ensure this path is correct
// //     //     // BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
// //     //     // BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
// //     //     BackgroundImage background = new BackgroundImage(backgroundImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
// //     //     root.setBackground(new Background(background));

// //     //     root.setAlignment(Pos.TOP_CENTER); // Align contents to the top center
// //     //     root.setPadding(new Insets(20)); // Add padding around the VBox

// //     //     Button backButton = new Button("Back");
// //     //    // backButton.setPadding(new Insets(0, , 0, 100));;
// //     //    backButton.setStyle("-fx-background-radius:10px;");
// //     //    backButton.setStyle("-fx-backround-color:");
// //     //     backButton.setOnAction(e -> {
// //     //         // Implement your back navigation logic here
// //     //         Dashboard db=new Dashboard(username);
// //     //         db.start(primaryStage);
// //     //         //System.out.println("Back button pressed");
// //     //     });

// //     //     usernameField = new TextField();
// //     //     usernameField.setPromptText("Enter username");
// //     //     usernameField.setMaxSize(400, 300);

// //     //     Button addButton = new Button("Add Friend");
// //     //     addButton.setPrefHeight(500);
// //     //     addButton.setPrefWidth(100);
// //     //     addButton.setStyle("-fx-background-radius:10px;");
// //     //     addButton.setOnAction(e -> addFriend());

// //     //     VBox hb = new VBox();
// //     //     hb.setStyle("-fx-background-color:yellow");
// //     //     hb.setMaxHeight(200);

// //     //     // Add username field and button to VBox
// //     //     root.getChildren().addAll(usernameField, addButton, hb,backButton);
// //     //     VBox.setMargin(usernameField, new Insets(10)); // Adjust margin for usernameField

// //     //     // Add image at the bottom
// //     //     Image bottomImage = new Image(getClass().getResource("/Assets/images/add.png").toExternalForm());
// //     //     ImageView imageView = new ImageView(bottomImage);
// //     //     root.getChildren().add(imageView);
// //     //     // VBox.setMargin(imageView, new Insets(10)); // Adjust margin for imageView
// //     //    // VBox.setPadding(new Insets(10, 20,20, 30));
// //     //    VBox.setMargin(imageView, new Insets(10,10,10,70));

// //     //     // Set up scene
// //     //     Scene scene = new Scene(root, 800, 400);
// //     //     primaryStage.setScene(scene);
// //     //     primaryStage.show();
// //     // }

// //     private void addFriend() {
// //         String username = usernameField.getText().trim();
// //         if (!username.isEmpty()) {
// //             // Reference to the current user's document

// //             DocumentReference currentUserDocRef = db.collection("users").document(username);

// //             // Data to be set (can be empty or you can set any data you need)
// //             Map<String, Object> friendData = new HashMap<>();

// //             // Add a new document for the friend in the current user's 'Friends' collection
// //             ApiFuture<WriteResult> currentUserFuture = currentUserDocRef.collection("Friends").document(username).set(friendData);

// //             // Reference to the friend's document
// //             DocumentReference friendUserDocRef = db.collection("users").document(username);

// //             // Add a new document for the current user in the friend's 'Friends' collection
// //             ApiFuture<WriteResult> friendUserFuture = friendUserDocRef.collection("Friends").document(usernameField.getText().trim()).set(friendData);

// //             // Using CompletableFuture for asynchronous handling
// //             CompletableFuture<Void> bothOperations = CompletableFuture.allOf(
// //                     CompletableFuture.runAsync(() -> {
// //                         try {
// //                             // Get the result of the operation for the current user
// //                             WriteResult currentUserResult = currentUserFuture.get();
// //                             System.out.println("Friend added to current user's list successfully! Result: " + currentUserResult);
// //                         } catch (InterruptedException | ExecutionException ex) {
// //                             System.err.println("Error adding friend to current user's list: " + ex.getMessage());
// //                         }
// //                     }, executor),
// //                     CompletableFuture.runAsync(() -> {
// //                         try {
// //                             // Get the result of the operation for the friend user
// //                             WriteResult friendUserResult = friendUserFuture.get();
// //                             System.out.println("Current user added to friend's list successfully! Result: " + friendUserResult);
// //                         } catch (InterruptedException | ExecutionException ex) {
// //                             System.err.println("Error adding current user to friend's list: " + ex.getMessage());
// //                         }
// //                     }, executor)
// //             );

// //             // Handle any potential exceptions
// //             bothOperations.exceptionally(ex -> {
// //                 System.err.println("Error executing Firestore operations: " + ex.getMessage());
// //                 return null;
// //             });
// //         }
// //     }
// // }

package com.javafx.Dashboard;

import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.Image;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class AddFriend extends Application {
public String username;

    AddFriend(){
        this.username = username;
    }
    private static final String FIREBASE_KEY_PATH = "E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json";
    // private static final String PROJECT_ID = "45963082713";

    private Firestore db;
    private TextField usernameField;

    // Executor to handle Firestore operations asynchronously
    private Executor executor = Executors.newCachedThreadPool();

    @Override
    public void init() throws Exception {
        // Initialize Firestore with service account credentials
        GoogleCredentials credentials = GoogleCredentials.fromStream(new FileInputStream(FIREBASE_KEY_PATH));
        FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
                .setCredentials(credentials)
                //.setProjectId(PROJECT_ID)
                .build();
        db = firestoreOptions.getService();
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Add Friend");

        // Create UI components
        VBox root = new VBox(10);
        root.setStyle("-fx-background-radius: 10; -fx-background-insets: 0; -fx-background-image: url('/assets/mcbg.jpg');");

        usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setMaxSize(500,300);

        Button addButton = new Button("Add Friend");

        addButton.setOnAction(e -> addFriend());

        root.getChildren().addAll(usernameField, addButton);

        // Set up scene
        Scene scene = new Scene(root, 1250, 880);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void addFriend() {
        String username = usernameField.getText().trim();
        if (!username.isEmpty()) {
            // Reference to the current user's document
            String currentUser = username; // Replace with actual username
            DocumentReference currentUserDocRef = db.collection("users").document(currentUser);

            // Reference to the 'Friends' collection within the current user's document
            CollectionReference currentUserFriendsCollection = currentUserDocRef.collection("Friends");

            // Data to be set (can be empty or you can set any data you need)
            Map<String, Object> friendData = new HashMap<>();

            // Add a new document for the friend in the current user's 'Friends' collection
            ApiFuture<WriteResult> currentUserFuture = currentUserFriendsCollection.document(username).set(friendData);

            // Reference to the friend's document
            DocumentReference friendUserDocRef = db.collection("users").document(username);

            // Reference to the 'Friends' collection within the friend's document
            CollectionReference friendUserFriendsCollection = friendUserDocRef.collection("Friends");

            // Add a new document for the current user in the friend's 'Friends' collection
            ApiFuture<WriteResult> friendUserFuture = friendUserFriendsCollection.document(currentUser).set(friendData);

            // Asynchronously handle task completion for both operations
            currentUserFuture.addListener(() -> {
                try {
                    // Get the result of the operation for the current user
                    WriteResult currentUserResult = currentUserFuture.get();
                    System.out.println("Friend added to current user's list successfully! Result: " + currentUserResult);
                } catch (InterruptedException | ExecutionException ex) {
                    System.err.println("Error adding friend to current user's list: " + ex.getMessage());
                }
            }, executor);

            friendUserFuture.addListener(() -> {
                try {
                    // Get the result of the operation for the friend user
                    WriteResult friendUserResult = friendUserFuture.get();
                    System.out.println("Current user added to friend's list successfully! Result: " + friendUserResult);
                } catch (InterruptedException | ExecutionException ex) {
                    System.err.println("Error adding current user to friend's list: " + ex.getMessage());
                }
            }, executor);
        }
    }
}