package com.javafx.Chat;

import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.javafx.Dashboard.Dashboard;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextFlow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.google.cloud.storage.Acl;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class Contacts extends Application {

    private static Firestore db;
    private ObservableList<String> friendIds = FXCollections.observableArrayList();
    private ListView<String> listView = new ListView<>();
    private String username ;
    private static final String BUCKET_NAME = "javafx-3614e.appspot.com";

    public Contacts(String username){
        this.username=username;
    }
    
    VBox chatContent = new VBox();
    private Scene scene;
    ImageView img= new ImageView();

    @Override
    public void start(Stage primaryStage) throws Exception {
        db = FirestoreClient.getFirestore();
        VBox root = new VBox();
        Label lb = new Label("Friends");
       // lb.setMaxHeight(200);
        //lb.setStyle("-fx-font-weight: bold; -fx-font-size: 30;-fx-background-color: rgba(255, 255, 255, 0.5);-fx-padding: 10px");
        Button backButtonlist = new Button();
        backButtonlist.setStyle("-fx-background-color: transparent;");
        Image ib = new Image("file:codestreak\\src\\main\\resources\\assets\\images\\back.png");

        // Create an ImageView to display the image
        ImageView imageView2 = new ImageView(ib);

    
        imageView2.setFitWidth(40);
        imageView2.setFitHeight(40);
        //sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        backButtonlist.setGraphic(imageView2);

        backButtonlist.setPrefHeight(50);
        backButtonlist.setPrefWidth(100);
        backButtonlist.setStyle("-fx-background-color:white;-fx-background-radius:100");
        backButtonlist.setOnAction(event -> {
            Dashboard db = new Dashboard(username);// Navigate back to the main scene
            db.start(primaryStage);
        });

        ImageView iconbell = new ImageView(new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\alarm.png"));
        iconbell.setFitHeight(50);
        iconbell.setFitWidth(50);
        HBox bell = new HBox(iconbell);
       
    
        HBox hbl= new HBox(lb);
        hbl.setAlignment(Pos.CENTER);
        hbl.setStyle("-fx-background-radius: 20;-fx-background-color: rgba(255, 255, 255, 0.5)");
        hbl.setMaxHeight(50);
        hbl.setPrefWidth(900);
      //  hbl.

        HBox hbt= new HBox(backButtonlist);
        //hbt.setPadding(new Insets(10,10,10,10));
        hbt.setAlignment(Pos.CENTER_LEFT);
        //back
        
        HBox hbmain= new HBox(50,hbt,hbl,bell);
        hbmain.setPadding(new Insets(25,20,20,10));
        
        hbmain.setStyle("-fx-background-radius: 10; -fx-background-insets: 0; -fx-background-color:black; ");
       // hbmain.setStyle("-fx-background-color:lavender;");
        // HBox hbt = new HBox(backButtonlist);


        
        listView.setPrefHeight(900);
        VBox hblist = new VBox(listView);
        //listView.setMaxWidth(1000);
        // hblist.setStyle("-fx-background-color:lavender;-fx-background-radius: 20;");
        //hbl.setPrefWidth(800);
        root.getChildren().addAll(hbmain,hblist);
        

        scene = new Scene(root, 1250, 880);

        primaryStage.setTitle("Firestore Friends List");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Initialize Firebase and read user data
        //initializeFirebase();
        readUserData(username);

        // Handle item click to open chat
        listView.setOnMouseClicked(event -> {
            String selectedFriend = listView.getSelectionModel().getSelectedItem();
            if (selectedFriend != null) {
                openChatPage(selectedFriend, primaryStage);
            }
        });
    }

    // public static void initializeFirebase() {
    //     try {
    //         FileInputStream serviceAccount = new FileInputStream("codestreak\\src\\main\\resources\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json");

    //         FirebaseOptions options = new FirebaseOptions.Builder()
    //                 .setCredentials(GoogleCredentials.fromStream(serviceAccount))
    //                 .setStorageBucket("javafx-3614e.appspot.com")
    //                 .build();


    //         FirebaseApp.initializeApp(options);

    //         db = FirestoreClient.getFirestore();
    //     } catch (IOException e) {
    //         e.printStackTrace();
    //     }
    // }

    public void readUserData(String username) {
        if (username == null || username.isEmpty()) {
            System.out.println("Username is null or empty.");
            return;
        }

        DocumentReference userDocRef = db.collection("users").document(username);
        try {
            ApiFuture<DocumentSnapshot> userSnapshot = userDocRef.get();
            DocumentSnapshot userDocSnap = userSnapshot.get();

            if (userDocSnap.exists()) {
                // Read friends data
                readFriendsData(username);
            } else {
                System.out.println("User Document Not Found");
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    
    public void readFriendsData(String username) {
        DocumentReference userDocRef = db.collection("users").document(username);
        CollectionReference friendsCollection = userDocRef.collection("Friends");
       
        
    
        try {
            ApiFuture<QuerySnapshot> friendsSnapshot = friendsCollection.get();
            List<QueryDocumentSnapshot> friendsDocs = friendsSnapshot.get().getDocuments();
    
            if (!friendsDocs.isEmpty()) {
                Platform.runLater(() -> {
                    friendIds.clear(); // Clear previous data
                    for (QueryDocumentSnapshot friendDoc : friendsDocs) {
                        friendIds.add(friendDoc.getId());
                    }
                    listView.setItems(friendIds);
                

                    listView.setCellFactory(param -> new ListCell<String>() {
                        @Override
                        protected void updateItem(String item, boolean empty) {
                            super.updateItem(item, empty);
                            if (empty || item == null) {
                                setText(null);

    
                                setGraphic(null);
                                //setPrefHeight(50); // Set height of empty cell
                                setStyle("-fx-background-image: url('assets/images/bgchat.jpg');-fx-background-radius: 10;"); 
                            } else {
                                setStyle("-fx-font-weight: bold; -fx-font-size: 30;");

                                // Label titleLabel = new Label("Chat");
                                // titleLabel.setStyle("-fx-font-size: 40; -fx-font-weight: bold;");
                                // Create an HBox to hold the icon and label
                                HBox hbox = new HBox();
                                hbox.setSpacing(10);
                                
    
                                ImageView icondp = new ImageView(new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\dp.png"));
                                icondp.setFitHeight(60);
                                icondp.setFitWidth(60);
                                //icondp.setStyle("-fx-background-radius:60");
                                
                                // Icon image view
                                ImageView icon = new ImageView(new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\fire.png"));
                                // icon.setAlignment(Pos.CENTER_RIGHT);
                                //icon.setFitHeight(30);
                                //icon.setFitWidth(23);
                                
                             
    
                                // Label with streak information
                                Label streakLabel1 = new Label(" "+item);
                                streakLabel1.setFont(Font.font("Arial", FontWeight.BOLD, 30));

                                Label streakLabel = new Label("  "+ getStreak(username,item)+" ");
                                streakLabel.setFont(Font.font("Arial", FontWeight.BOLD, 33));

                                HBox hb = new HBox(icondp,streakLabel1);
                               // hb.setPadding(new Insets(25,25,25,25));
                                hb.setPrefWidth(950);


                               // hb.setStyle("-fx-background-color:pink;-fx-background-radius: 10;");
                                HBox hb1 = new HBox(streakLabel,icon);
                                hb1.setPrefWidth(150);
                               // hb1.setPadding(new Insets(20,20,20,20));
                                //hb1.setAlignment(Pos.BOTTOM_RIGHT);
                                
                                // streakLabel.setStyle("-fx-background-color: lavender; -fx-background-radius: 0;");

                                
    
                                // Add icon and streak label to the HBox
                                hbox.getChildren().addAll(hb,hb1);
                                hbox.setPadding(new Insets(20,20,20,20));
                                hbox.setPrefHeight(50);
                                hbox.setStyle("-fx-border-color: black;-fx-border-width: 2px;-fx-border-radius: 20px;");

                                
                                //hbox.setStyle("-fx-background-color:Lavender;-fx-background-radius: 10;");

                                HBox hbmain =new HBox(hbox);
                                hbmain.setPadding(new Insets(10));
                                // hbmain.setStyle("-fx-background-image: url('assets/images/bgchat1.jpg');");
                                //hbmain.getStyleClass().add("hbox-border");
                                //hbmain.setMinWidth(800);

                                

                               
    
                                setGraphic(hbmain);
                            }
                        }

                        
                    });
                });
            } else {
                System.out.println("No friends found for user: " + username);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    public int getStreak(String sender, String receiver) {
        DocumentReference senderDocRef = db.collection("users").document(sender);
        DocumentReference receiverDocRef = db.collection("users").document(receiver);
    
        // Get today's date
        LocalDate today = LocalDate.now();
        String streakDateKey = today.toString(); // Store streak for each date
    
        int streaks = 0;
        int streakr = 0;
        int count = 0;
    
        // Check if both sender and receiver have already incremented the streak today
        try {
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver).get();
            ApiFuture<DocumentSnapshot> receiverFriendFuture = receiverDocRef.collection("Friends").document(sender).get();
    
            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
            DocumentSnapshot receiverFriendDoc = receiverFriendFuture.get();
    
            if (senderFriendDoc.exists()) {
                Map<String, Object> senderData = senderFriendDoc.getData();
                if (senderData.containsKey("lastUpdate") && senderData.get("lastUpdate").equals(streakDateKey)) {
                    streaks++;
                }
            }
    
            if (receiverFriendDoc.exists()) {
                Map<String, Object> receiverData = receiverFriendDoc.getData();
                if (receiverData.containsKey("lastUpdate") && receiverData.get("lastUpdate").equals(streakDateKey)) {
                    streakr++;
                }
            }
    
            if (streaks == streakr) {
                count = incrementStreakCount(sender, receiver, streakDateKey);
            }
    
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    
        return count;
    }
    
    private int incrementStreakCount(String sender, String receiver, String streakDateKey) {
        DocumentReference senderDocRef = db.collection("users").document(sender);
        DocumentReference receiverDocRef = db.collection("users").document(receiver);
    
        int currentStreak = 0;
        
        try {
            // Get the current streak count and individual send counts
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver).get();
            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
        
            ApiFuture<DocumentSnapshot> receiverFriendFuture = receiverDocRef.collection("Friends").document(sender).get();
            DocumentSnapshot receiverFriendDoc = receiverFriendFuture.get();
        
            if (senderFriendDoc.exists() && receiverFriendDoc.exists()) {
                Map<String, Object> senderData = senderFriendDoc.getData();
                Map<String, Object> receiverData = receiverFriendDoc.getData();
        
                if (senderData.containsKey("count")) {
                    currentStreak = ((Long) senderData.get("count")).intValue();
                }
        
                if (senderData.containsKey("senderCount") && senderData.containsKey("receiverCount") &&
                    senderData.containsKey("lastUpdate") && senderData.get("lastUpdate").equals(streakDateKey)) {
                    
                    int senderCount = ((Long) senderData.get("senderCount")).intValue();
                    int receiverCount = ((Long) receiverData.get("receiverCount")).intValue();
        
                    // Check if both sender and receiver have sent at least one image today
                    if (senderCount > 0 && receiverCount > 0) {
                        currentStreak++;
                        
                        // Reset daily counters
                        senderCount = 0;
                        receiverCount = 0;
                    }
                    
                    // Update the streak count and last update date in both sender's and receiver's documents
                    Map<String, Object> streakUpdate = new HashMap<>();
                    streakUpdate.put("count", currentStreak);
                    streakUpdate.put("lastUpdate", streakDateKey);
                    streakUpdate.put("senderCount", senderCount);
                    streakUpdate.put("receiverCount", receiverCount);
        
                    senderDocRef.collection("Friends").document(receiver).update(streakUpdate);
                    receiverDocRef.collection("Friends").document(sender).update(streakUpdate);
        
                    return currentStreak; // Streak already updated for today
                }
            }
        
            // Increment the individual send counts
            Map<String, Object> senderUpdate = new HashMap<>();
            Map<String, Object> receiverUpdate = new HashMap<>();
        
            senderUpdate.put("lastUpdate", streakDateKey);
            receiverUpdate.put("lastUpdate", streakDateKey);
        
            if (senderFriendDoc.exists()) {
                int senderCount = ((Long) senderFriendDoc.get("senderCount")).intValue();
                senderUpdate.put("senderCount", senderCount + 1);
            } else {
                senderUpdate.put("senderCount", 1);
            }
        
            if (receiverFriendDoc.exists()) {
                int receiverCount = ((Long) receiverFriendDoc.get("receiverCount")).intValue();
                receiverUpdate.put("receiverCount", receiverCount + 1);
            } else {
                receiverUpdate.put("receiverCount", 1);
            }
        
            senderDocRef.collection("Friends").document(receiver).set(senderUpdate, SetOptions.merge());
            receiverDocRef.collection("Friends").document(sender).set(receiverUpdate, SetOptions.merge());
        
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    
        return currentStreak;
    }
    public void sendMessageToFriend(String username, String friend, String message, String imageUrl) {
        DocumentReference userDocRef = db.collection("users").document(username);
        DocumentReference friendDocRef = userDocRef.collection("Friends").document(friend);
    
        // Create a new message document
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("sender", username);
        messageData.put("message", message);
        messageData.put("imageUrl", imageUrl);
        messageData.put("timestamp", FieldValue.serverTimestamp());
    
        // Add message to the friend's collection
        ApiFuture<DocumentReference> future = friendDocRef.collection("Messages").add(messageData);
    
        // Add message to the sender's collection
        ApiFuture<DocumentReference> future2 = db.collection("users").document(friend)
                .collection("Friends").document(username).collection("Messages").add(messageData);
    
        try {
            future.get(); // This blocks until the operation is complete
            future2.get(); // This blocks until the operation is complete
            System.out.println("Message sent successfully!");
    
            // Update UI to display the sent message immediately
            Platform.runLater(() -> {
                // Create message box
                HBox messageBox = new HBox();
                messageBox.setPadding(new Insets(10));
                messageBox.setStyle("-fx-background-radius: 15; -fx-padding: 10;");
                messageBox.setAlignment(Pos.TOP_RIGHT);
                messageBox.setStyle("-fx-background-color: #ccebff; -fx-background-radius: 15; -fx-padding: 10;");
                //setStyle("-fx-font-weight: bold; -fx-font-size: 30;");
    
                // Add label for message
                if (message != null && !message.isEmpty()) {
                    Label messageLabel = new Label(message);
                    messageLabel.setWrapText(true); // Allow text wrapping
                    
                    messageBox.getChildren().add(messageLabel);
                }
    
                // Add image if present
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    System.out.println("Adding image to message box: " + imageUrl); // Debug log
                    try {
                        Image image = new Image(imageUrl);
                        ImageView imageView = new ImageView(image);
                        imageView.setPreserveRatio(true);
                        imageView.setFitWidth(200); // Adjust the width as needed
                        messageBox.getChildren().add(imageView);
                    } catch (Exception e) {
                        System.err.println("Error loading image: " + e.getMessage());
                    }
                }
    
                // Add message box to chat content
                chatContent.getChildren().add(messageBox);
            });
    
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error sending message: " + e.getMessage());
        }
    }
    

    public void openChatPage(String friend, Stage primaryStage) {
        VBox chatLayout = new VBox();
        chatLayout.setStyle("-fx-padding: 10; -fx-spacing: 10; -fx-background-color:white;");
        //chatLayout.setStyle("-fx-background-radius: 10; -fx-background-insets: 0; -fx-effect: dropshadow(gaussian, black, 10, 0.5, 0.5); -fx-background-radius: 10; -fx-background-color: linear-gradient(to bottom, lavender, #FF69B4);");
        chatLayout.setPadding(new Insets(0, 20, 0, 20));
        
        Label chatTitle = new Label("Chat with " + friend);

        chatTitle.setStyle("-fx-font-size: 30; -fx-font-weight: bold;");
        ImageView iconprof = new ImageView(new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\pr.png"));
        iconprof.setFitHeight(40);
        iconprof.setFitWidth(50);
        HBox hicon=new HBox(iconprof);
        hicon.setPadding(new Insets(2, 0, 2, 5));

        // ImageView iconcall = new ImageView(new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\call.png"));
        // iconcall.setFitHeight(30);
        // iconcall.setFitWidth(30);
        Button backButton = new Button();
        backButton.setStyle("-fx-background-color: transparent;");
        Image ib = new Image("file:codestreak\\src\\main\\resources\\assets\\images\\back.png");

        // Create an ImageView to display the image
        ImageView imageView2 = new ImageView(ib);

    
        imageView2.setFitWidth(40);
        imageView2.setFitHeight(40);
        //sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        backButton.setGraphic(imageView2);
       // backButton.setStyle("-fx-background-color:transperant;");
        backButton.setOnAction(event -> {
            primaryStage.setScene(scene); // Navigate back to the main scene
        });


        HBox chat= new HBox(20,hicon,chatTitle);
        chat.setPrefWidth(1100);
        //chat.setPadding(new Insets(0, 50, 0, 50));
        HBox chat1 = new HBox(chat,backButton);
        chat1.setPadding(new Insets(10, 50, 0, 50));
        
        chat.setStyle("-fx-background-color: white;-fx-background-radius:40;");
        chat.setPrefHeight(50);


        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setPadding(new Insets(20,50,0,50));
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
        
        //scrollPane.setStyle("-fx-background-radius: 10; -fx-background-insets: 0; -fx-effect: dropshadow(gaussian, black, 10, 0.5, 0.5); -fx-background-radius: 10; -fx-background-color: linear-gradient(to bottom, lavender, #FF69B4);");
        //scrollPane.setMaxHeight(700);
        VBox chatContent = new VBox();
        chatContent.setPadding(new Insets(20, 20, 10, 10));
        chatContent.setSpacing(15);
        chatContent.setPrefHeight(550);
        //chatContent.setPrefWidth(200); 
        
        chatContent.setStyle("-fx-background-radius: 10; -fx-background-insets: 0; ");
        scrollPane.setContent(chatContent);
        chatContent.heightProperty().addListener((observable, oldValue, newValue) -> scrollPane.setVvalue(1.0));
        

        HBox inputBox = new HBox();
        inputBox.setSpacing(10);
        inputBox.setPrefHeight(100);

        TextField chatInput = new TextField();
        chatInput.setMinWidth(600);
        chatInput.setPromptText("Type your message...");
        chatInput.setStyle("-fx-pref-width: 250px; -fx-padding: 10;");

        Button sendButton = new Button();
        sendButton.setStyle("-fx-background-color: transparent;");
        Image is = new Image("assets/images/file.png");

        // Create an ImageView to display the image
        ImageView imageView = new ImageView(is);

    
        imageView.setFitWidth(30);
        imageView.setFitHeight(30);
        //sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        sendButton.setGraphic(imageView);
    //    sendButton.setPrefHeight(50);
    //     sendButton.setPrefWidth(200);
        sendButton.setOnAction(event -> {
            String message = chatInput.getText();
            if (!message.isEmpty()) {
                sendMessageToFriend(username, friend, message, null); // Send message to friend
                chatInput.clear();
            }
        });
        //ImageView imageView = new ImageView();
        Button uploadButton = new Button();
        uploadButton.setStyle("-fx-background-color: transparent;");
        Image im = new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\up.png");

        // Create an ImageView to display the image
        ImageView imageView1 = new ImageView(im);

    
        imageView1.setFitWidth(30);
        imageView1.setFitHeight(30);
        //sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        uploadButton.setGraphic(imageView1);
        // uploadButton.setPrefHeight(50);
        // uploadButton.setPrefWidth(200);
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", ".png", ".jpg", "*.jpeg"));
                uploadButton.setOnAction(event -> {
                    File selectedFile = fileChooser.showOpenDialog(primaryStage);
                    if (selectedFile != null) {
                        String imageUrl = uploadImage(selectedFile.getPath(), selectedFile.getName());
                
                        if (imageUrl != null) {
                            sendMessageToFriend(username, friend, "", imageUrl); // Send message with image URL
                        }
                    }
                });
                
        inputBox.getChildren().addAll(chatInput, sendButton, uploadButton);
        inputBox.setPadding(new Insets(0, 50, 0, 50));

        // Button backButton = new Button("Back");
        // backButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        // backButton.setOnAction(event -> {
        //     primaryStage.setScene(scene); // Navigate back to the main scene
        // });

      
    
        
        chat.setStyle("-fx-background-color: white;-fx-background-radius:40;");
        chat.setPrefHeight(50);

        chatLayout.getChildren().addAll(chat1, scrollPane, inputBox);
        

       
        
        
        

        // Fetch and display messages from Firestore
        fetchAndDisplayMessages(username, friend, chatContent);

        Scene chatScene = new Scene(chatLayout, 1250, 880);

        primaryStage.setScene(chatScene);
        primaryStage.setTitle("Chat with " + friend);
        primaryStage.show();
    }
    
    public void fetchAndDisplayMessages(String username, String friend, VBox chatContent) {
        DocumentReference userDocRef = db.collection("users").document(username);
        DocumentReference friendDocRef = userDocRef.collection("Friends").document(friend);
        CollectionReference messagesRef = friendDocRef.collection("Messages");
    
        messagesRef.orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        System.err.println("Error fetching messages: " + error.getMessage());
                        return;
                    }
    
                    if (snapshot != null) {
                        Platform.runLater(() -> {
                            for (DocumentChange doc : snapshot.getDocumentChanges()) {
                                if (doc.getType() == DocumentChange.Type.ADDED) {
                                    Map<String, Object> messageData = doc.getDocument().getData();
                                    String sender = (String) messageData.get("sender");
                                    String message = (String) messageData.get("message");
                                    String imageUrl = (String) messageData.get("imageUrl");
    
                                    HBox messageBox = new HBox();
                                messageBox.setPadding(new Insets(10));
                                messageBox.setStyle("-fx-background-radius: 15; -fx-padding: 10;");
                                messageBox.setAlignment(sender.equals(username) ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
                                messageBox.setStyle(sender.equals(username) ? "-fx-background-color: #ccebff; -fx-background-radius: 15; -fx-padding: 10;" : "-fx-background-color: #d9fdd3; -fx-background-radius: 15; -fx-padding: 10;");

                                    //  // Add label for message
                                    //  if (message != null && !message.isEmpty()) {
                                    //     Label messageLabel = new Label(message);
                                    //     messageLabel.setPadding(new Insets(10));
                                    //     messageLabel.setMaxWidth(Region.USE_PREF_SIZE); // Set to preferred size
                                    //     messageLabel.setWrapText(true); // Allow text wrapping
                                    //     messageLabel.setStyle("-fx-background-color: lightblue; -fx-background-radius: 10;");

                                    // }

                                    Label messageLabel = new Label(message);
                                    messageLabel.setPadding(new Insets(10));
                                    messageLabel.setMaxWidth(Region.USE_PREF_SIZE); // Set to preferred size
                                    messageLabel.setWrapText(true); // Allow text wrapping
                                    //messageLabel.setAlignment(Pos.TOP_RIGHT);
                                    //messageLabel.setStyle("-fx-background-color: lightblue; -fx-background-radius: 10;");
                                    
                                    // HBox messageBox = new HBox(messageLabel);
                                    // messageBox.setPadding(new Insets(10));
                                    // messageBox.setAlignment(sender.equals(username) ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
                                    // messageBox.setMaxWidth(Region.USE_PREF_SIZE); 

                                    if (sender.equals(username)) {
                                        messageLabel.setAlignment(Pos.TOP_RIGHT);
                                        messageBox.setStyle("-fx-background-color: lightgreen; -fx-background-radius: 10;");
                                        messageBox.setAlignment(Pos.TOP_RIGHT);
                                        messageBox.setMaxWidth(Region.USE_PREF_SIZE);
                                        
                                    

                                    } else {
                                        messageLabel.setAlignment(Pos.TOP_LEFT);
                                        messageBox.setStyle("-fx-background-color: lightblue; -fx-background-radius: 15; -fx-padding: 10;");
                                        messageBox.setMaxWidth(Region.USE_PREF_SIZE); 
                                        messageBox.setAlignment(Pos.TOP_LEFT);
                                    }
    
                                   
    
                                    // Add image if present
                                    if (imageUrl != null && !imageUrl.isEmpty()) {
                                        System.out.println("Loading image from URL: " + imageUrl); // Debug log
                                        try {
                                            Image image = new Image(imageUrl);
                                            ImageView imageView = new ImageView(image);
                                            imageView.setPreserveRatio(true);
                                            imageView.setFitWidth(200); // Set fixed width for the image
                                            imageView.setFitHeight(150); 
                                            if (sender.equals(username)) {
                                                imageView.setStyle("-fx-background-color: lightgreen; -fx-background-radius: 10;");
                                                
                                            } else {
                                                
                                                imageView.setStyle("-fx-background-color: lightblue; -fx-background-radius: 15; -fx-padding: 10;");
                                            }
                                            messageBox.getChildren().add(imageView);
                                        } catch (Exception e) {
                                            System.err.println("Error loading image: " + e.getMessage());
                                        }
                                    }
    
                                    // Add message box to chat content
                                    chatContent.getChildren().add(messageBox);
                                }
                            }
                        });
                    }
                });
    }
    
     
    private void updateStreak(String sender, String receiver) {
        DocumentReference senderDocRef = db.collection("users").document(sender);
        DocumentReference receiverDocRef = db.collection("users").document(receiver);
    
        // Get today's date
        LocalDate today = LocalDate.now();
        String streakDateKey = today.toString(); // Store streak for each date
    
        // Check if sender's streak needs to be updated
        try {
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver).get();
            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
    
            if (senderFriendDoc.exists()) {
                Map<String, Object> senderData = senderFriendDoc.getData();
                if (senderData.containsKey("streak") && senderData.get("streak").equals(streakDateKey)) {
                    // Sender has already incremented streak today
                    System.out.println("Sender's streak already updated for today!");
                    return;
                }
            }
    
            // Update sender's streak
            Map<String, Object> streakUpdate = new HashMap<>();
            streakUpdate.put("streak", streakDateKey);
    
            ApiFuture<WriteResult> updateSenderStreak = senderDocRef.collection("Friends").document(receiver).update(streakUpdate);
    
            // Wait for sender's streak update to complete
            updateSenderStreak.get();
            System.out.println("Sender's streak incremented for today!");
    
            // Refresh UI to display the updated streak
            Platform.runLater(() -> {
                readFriendsData(sender);
            });
    
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error updating streak: " + e.getMessage());
        }
    }
    
    public static String uploadImage(String localFilePath, String uploadFileName) {
        try {
            FileInputStream serviceAccount = new FileInputStream("codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json");
    
            Storage storage = StorageOptions.newBuilder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build()
                    .getService();
            Path path = Paths.get(localFilePath);
            byte[] bytes = Files.readAllBytes(path);
    
            BlobId blobId = BlobId.of(BUCKET_NAME, uploadFileName);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType("image/jpeg")
                    .setAcl(Arrays.asList(Acl.of(Acl.User.ofAllUsers(), Acl.Role.OWNER))) // Make file publicly accessible
                    .build();
            storage.create(blobInfo, bytes);
    
            // String imageUrl = 
            // System.out.println("Uploaded image URL: " + imageUrl); // Debug log
            return "https://storage.googleapis.com/" + BUCKET_NAME + "/" + uploadFileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

}