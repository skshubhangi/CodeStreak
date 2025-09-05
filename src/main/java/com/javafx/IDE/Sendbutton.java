package com.javafx.IDE;

// package com.javafx.Trial;

// import com.google.api.core.ApiFuture;
// import com.google.auth.oauth2.GoogleCredentials;
// import com.google.cloud.firestore.*;
// import com.google.cloud.storage.Acl;
// import com.google.cloud.storage.BlobId;
// import com.google.cloud.storage.BlobInfo;
// import com.google.cloud.storage.Storage;
// import com.google.cloud.storage.StorageOptions;
// import com.google.firebase.FirebaseApp;
// import com.google.firebase.FirebaseOptions;
// import com.google.firebase.cloud.FirestoreClient;
// import com.google.firebase.cloud.StorageClient;
// import javafx.application.Application;
// import javafx.application.Platform;
// import javafx.collections.FXCollections;
// import javafx.collections.ObservableList;
// import javafx.geometry.Pos;
// import javafx.scene.Scene;
// import javafx.scene.control.*;
// import javafx.scene.image.Image;
// import javafx.scene.image.ImageView;
// import javafx.scene.image.WritableImage;
// import javafx.scene.layout.HBox;
// import javafx.scene.layout.VBox;
// import javafx.stage.FileChooser;
// import javafx.stage.Stage;

// import java.io.*;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.nio.file.Paths;
// import java.util.*;
// import java.util.concurrent.ExecutionException;

// public class Name extends Application {

//     private Firestore db;
//     private String user = "Isha";
//     private ObservableList<String> friendIds = FXCollections.observableArrayList();
//     private static final String BUCKET_NAME = "javafx-3614e.appspot.com"; // Replace with your bucket name

//     @Override
//     public void start(Stage primaryStage) throws Exception {
//         FileInputStream serviceAccount = new FileInputStream("codestreak\\src\\main\\resources\\Assets\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json");
//         FirebaseOptions options = new FirebaseOptions.Builder()
//                 .setCredentials(GoogleCredentials.fromStream(serviceAccount))
//                 .setStorageBucket(BUCKET_NAME)
//                 .build();
//         FirebaseApp.initializeApp(options);

//         // Initialize Firestore
//         db = FirestoreClient.getFirestore();

//         // Button to select and send image
//         Button selectImageButton = new Button("Select Image");
//         selectImageButton.setOnAction(e -> {
//          // Logic to take a snapshot
//          WritableImage snapshot = primaryStage.getScene().snapshot(null);

//     // Open friend selection window with the snapshot
//     openFriendSelectionWindow(primaryStage, snapshot);
// });
// private void openFriendSelectionWindow(Stage primaryStage, WritableImage snapshot) {
//     Stage stage = new Stage();
//     VBox root = new VBox();
//     Scene scene = new Scene(root, 400, 300);

//     ListView<String> friendsListView = new ListView<>();
//     friendsListView.setItems(friendIds);
//     friendsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

//     Button sendImageButton = new Button("Send Image");
//     sendImageButton.setOnAction(e -> {
//         List<String> selectedFriends = friendsListView.getSelectionModel().getSelectedItems();
//         if (!selectedFriends.isEmpty()) {
//             try {
//                 sendSnapshotToFriends(snapshot, selectedFriends, user);
//                 stage.close();
//             } catch (IOException ex) {
//                 ex.printStackTrace();
//             }
//         } else {
//             System.out.println("Please select friends to send the snapshot to.");
//         }
//     });

//     root.getChildren().addAll(friendsListView, sendImageButton);
//     stage.setScene(scene);
//     stage.show();
// }
// private void sendSnapshotToFriends(WritableImage snapshot, List<String> selectedFriends, String senderUsername) throws IOException {
//     String imageUrl = ""; // Placeholder for Google Cloud Storage URL or path

//     try {
//         // Generate a random UUID for the image file name
//         String uuid = UUID.randomUUID().toString();
//         String uploadFileName = uuid + "_snapshot.png"; // Use a unique name for the snapshot

//         // Convert WritableImage to BufferedImage for saving as PNG
//         BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);

//         // Save BufferedImage to temporary file
//         File tempFile = saveSnapshotToFile(bufferedImage, uploadFileName);

//         // Initialize Google Cloud Storage
//         FileInputStream serviceAccount = new FileInputStream("path/to/your/firebase-admin-sdk.json");
//         Storage storage = StorageOptions.newBuilder()
//                 .setCredentials(GoogleCredentials.fromStream(serviceAccount))
//                 .build()
//                 .getService();

//         // Upload snapshot to Google Cloud Storage
//         BlobId blobId = BlobId.of(BUCKET_NAME, uploadFileName);
//         BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
//                 .setContentType("image/png")
//                 .setAcl(Arrays.asList(Acl.of(Acl.User.ofAllUsers(), Acl.Role.OWNER))) // Make file publicly accessible
//                 .build();
//         storage.create(blobInfo, Files.readAllBytes(tempFile.toPath()));

//         // Get the download URL
//         imageUrl = "https://storage.googleapis.com/" + BUCKET_NAME + "/" + uploadFileName;
//     } catch (IOException e) {
//         e.printStackTrace();
//         return;
//     }

//     // Prepare message data to send to Firestore
//     Map<String, Object> messageData = new HashMap<>();
//     messageData.put("sender", senderUsername);
//     messageData.put("message", ""); // Optional: Add message text if needed
//     messageData.put("imageUrl", imageUrl);
//     messageData.put("timestamp", FieldValue.serverTimestamp());

//     // Add message to sender's collection in Firestore
//     for (String friend : selectedFriends) {
//         DocumentReference senderDocRef = db.collection("users").document(senderUsername)
//                 .collection("Friends").document(friend);
//         try {
//             senderDocRef.collection("Messages").add(messageData);
//             System.out.println("Message added to sender's collection for " + friend);
//         } catch (Exception e) {
//             System.err.println("Error adding message to sender's collection for " + friend + ": " + e.getMessage());
//         }
//     }

//     // Add message to receiver's collection in Firestore
//     for (String receiver : selectedFriends) {
//         DocumentReference receiverDocRef = db.collection("users").document(receiver)
//                 .collection("Friends").document(senderUsername);
//         try {
//             receiverDocRef.collection("Messages").add(messageData);
//             System.out.println("Message added to receiver's collection for " + receiver);
//         } catch (Exception e) {
//             System.err.println("Error adding message to receiver's collection for " + receiver + ": " + e.getMessage());
//         }
//     }
// }

// // Method to save BufferedImage to a temporary file
// private File saveSnapshotToFile(BufferedImage image, String fileName) throws IOException {
//     File tempFile = File.createTempFile(fileName, ".png");
//     ImageIO.write(image, "png", tempFile);
//     return tempFile;
// }

//         VBox root = new VBox(selectImageButton);
//         Scene scene = new Scene(root, 400, 300);

//         primaryStage.setScene(scene);
//         primaryStage.show();

//         // Load friends data on startup
//         readFriendsData(user);
//     }

//     // Method to read friends data from Firestore
//     public void readFriendsData(String username) {
//         DocumentReference userDocRef = db.collection("users").document(username);
//         CollectionReference friendsCollection = userDocRef.collection("Friends");

//         try {
//             QuerySnapshot friendsSnapshot = friendsCollection.get().get();
//             List<QueryDocumentSnapshot> friendsDocs = friendsSnapshot.getDocuments();

//             if (!friendsDocs.isEmpty()) {
//                 Platform.runLater(() -> {
//                     friendIds.clear(); // Clear previous data
//                     for (QueryDocumentSnapshot friendDoc : friendsDocs) {
//                         friendIds.add(friendDoc.getId());
//                     }
//                 });
//             } else {
//                 System.out.println("No friends found for user: " + username);
//             }
//         } catch (InterruptedException | ExecutionException e) {
//             e.printStackTrace();
//         }
//     }

//     // Method to display selected image
//     private void displaySelectedImage(File file) throws FileNotFoundException {
//         Stage stage = new Stage();
//         ImageView imageView = new ImageView(new Image(new FileInputStream(file)));
//         imageView.setFitWidth(400);
//         imageView.setFitHeight(300);
//         imageView.setPreserveRatio(true);

//         Scene scene = new Scene(new HBox(imageView), 400, 300);
//         stage.setScene(scene);
//         stage.show();
//     }

//     // Method to open friend selection window
//     private void openFriendSelectionWindow(Stage primaryStage, File selectedImageFile) {
//         Stage stage = new Stage();
//         VBox root = new VBox();
//         Scene scene = new Scene(root, 400, 300);

//         ListView<String> friendsListView = new ListView<>();
//         friendsListView.setItems(friendIds);
//         friendsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

//         Button sendImageButton = new Button("Send Image");
//         sendImageButton.setOnAction(e -> {
//             List<String> selectedFriends = friendsListView.getSelectionModel().getSelectedItems();
//             if (!selectedFriends.isEmpty()) {
//                 try {
//                     sendImageToFriends(selectedImageFile, selectedFriends, user);
//                     stage.close();
//                 } catch (FileNotFoundException ex) {
//                     ex.printStackTrace();
//                 }
//             } else {
//                 // Handle case where no friends are selected
//                 System.out.println("Please select friends to send the image to.");
//             }
//         });

//         root.getChildren().addAll(friendsListView, sendImageButton);
//         stage.setScene(scene);
//         stage.show();
//     }

//     // Method to send image to selected friends using Google Cloud Storage
//     private void sendImageToFriends(File selectedImageFile, List<String> selectedFriends, String senderUsername)
//             throws FileNotFoundException {
//         String imageUrl = ""; // Placeholder for Google Cloud Storage URL or path

//         try {
//             // Generate a random UUID for the image file name
//             String uuid = UUID.randomUUID().toString();
//             String uploadFileName = uuid + "_" + selectedImageFile.getName();

//             // Read image bytes
//             byte[] fileBytes = readBytesFromFile(selectedImageFile);

//             // Initialize Google Cloud Storage
//             FileInputStream serviceAccount = new FileInputStream(
//                     "codestreak\\src\\main\\resources\\Assets\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json");
//             Storage storage = StorageOptions.newBuilder()
//                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
//                     .build()
//                     .getService();

//             // Upload image to Google Cloud Storage
//             BlobId blobId = BlobId.of(BUCKET_NAME, uploadFileName);
//             BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
//                     .setContentType("image/jpeg")
//                     .setAcl(Arrays.asList(Acl.of(Acl.User.ofAllUsers(), Acl.Role.OWNER))) // Make file publicly
//                                                                                           // accessible
//                     .build();
//             storage.create(blobInfo, fileBytes);

//             // Get the download URL
//             imageUrl = "https://storage.googleapis.com/" + BUCKET_NAME + "/" + uploadFileName;
//         } catch (IOException e) {
//             e.printStackTrace();
//             return;
//         }

//         // Prepare message data to send to Firestore
//         Map<String, Object> messageData = new HashMap<>();
//         messageData.put("sender", senderUsername);
//         messageData.put("message", ""); // Optional: Add message text if needed
//         messageData.put("imageUrl", imageUrl);
//         messageData.put("timestamp", FieldValue.serverTimestamp());

//         // Add message to sender's collection in Firestore
//         for (String friend : selectedFriends) {
//             DocumentReference senderDocRef = db.collection("users").document(senderUsername)
//                     .collection("Friends").document(friend);
//             try {
//                 senderDocRef.collection("Messages").add(messageData);
//                 System.out.println("Message added to sender's collection for " + friend);
//             } catch (Exception e) {
//                 System.err.println("Error adding message to sender's collection for " + friend + ": " + e.getMessage());
//             }
//         }

//         // Add message to receiver's collection in Firestore
//         for (String receiver : selectedFriends) {
//             DocumentReference receiverDocRef = db.collection("users").document(receiver)
//                     .collection("Friends").document(senderUsername);
//             try {
//                 receiverDocRef.collection("Messages").add(messageData);
//                 System.out.println("Message added to receiver's collection for " + receiver);
//             } catch (Exception e) {
//                 System.err.println(
//                         "Error adding message to receiver's collection for " + receiver + ": " + e.getMessage());
//             }
//         }
//     }

//     // Method to read bytes from a file
//     private byte[] readBytesFromFile(File file) throws IOException {
//         InputStream inputStream = new FileInputStream(file);
//         ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//         byte[] buffer = new byte[1024];
//         int length;
//         while ((length = inputStream.read(buffer)) != -1) {
//             outputStream.write(buffer, 0, length);
//         }
//         inputStream.close();
//         return outputStream.toByteArray();
//     }

//     public static void main(String[] args) {
//         launch(args);
//     }
// }


import com.google.api.core.ApiFuture;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.*;
import com.google.cloud.storage.Acl;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.cloud.storage.StorageOptions.Builder;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.javafx.Dashboard.Dashboard;
import com.javafx.fire.firebase;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class Sendbutton extends Application {

    private Firestore db;
    private Storage storage;
    private String user = "Isha";
    private Scene scene;
    private ObservableList<String> friendIds = FXCollections.observableArrayList();
    private static final String BUCKET_NAME = "javafx-3614e.appspot.com"; // Replace with your bucket name
    private WritableImage snap;

    public Sendbutton(WritableImage snapshot) {
        this.snap = snapshot;
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // FileInputStream serviceAccount = new FileInputStream(
        //         "codestreak\\src\\main\\resources\\Assets\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json");
        // FirebaseOptions options = new FirebaseOptions.Builder()
        //         .setCredentials(GoogleCredentials.fromStream(serviceAccount))
        //         .setStorageBucket(BUCKET_NAME)
        //         .build();
        // FirebaseApp.initializeApp(options);

        // Initialize Firestore
        //db = FirestoreClient.getFirestore();
       // db=firebase.getDb();
        //storage=firebase.getStorage();
        // storage=Storage.ServiceAccount getServiceAccount(String var1);

        // Button to select and send image
        // Button selectImageButton = new Button("Select Image");
        // selectImageButton.setOnAction(e -> {
        // // Logic to take a snapshot
        // WritableImage snapshot = primaryStage.getScene().snapshot(null);

        // // Open friend selection window with the snapshot
        openFriendSelectionWindow(primaryStage, snap);
        // });

        // VBox root = new VBox(selectImageButton);
        // Scene scene = new Scene(root, 400, 300);

        // primaryStage.setScene(scene);
        // primaryStage.show();
        readFriendsData(user);

        // Load friends data on startup

    }

    // Method to read friends data from Firestore
    public void readFriendsData(String username) {
        DocumentReference userDocRef = db.collection("users").document(username);
        CollectionReference friendsCollection = userDocRef.collection("Friends");

        try {
            QuerySnapshot friendsSnapshot = friendsCollection.get().get();
            List<QueryDocumentSnapshot> friendsDocs = friendsSnapshot.getDocuments();

            if (!friendsDocs.isEmpty()) {
                Platform.runLater(() -> {
                    friendIds.clear(); // Clear previous data
                    for (QueryDocumentSnapshot friendDoc : friendsDocs) {
                        friendIds.add(friendDoc.getId());
                    }
                });
            } else {
                System.out.println("No friends found for user: " + username);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
    }

    // Method to open friend selection window
    void openFriendSelectionWindow(Stage primaryStage, WritableImage snapshot) {

        VBox root = new VBox();
        Label lb = new Label("Friends");
        // lb.setMaxHeight(200);
        // lb.setStyle("-fx-font-weight: bold; -fx-font-size: 30;-fx-background-color:
        // rgba(255, 255, 255, 0.5);-fx-padding: 10px");
        // Button backButtonlist = new Button("Back");

        // backButtonlist.setPrefHeight(50);
        // backButtonlist.setPrefWidth(100);
        // backButtonlist.setStyle("-fx-background-color:#white;-fx-background-radius:100");
        // backButtonlist.setOnAction(event -> {
        // primaryStage.setScene(scene); // Navigate back to the main scene
        // });

        Button backButton = new Button();
        backButton.setStyle("-fx-background-color: transparent;");
        Image ib = new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\send3.png");

        // Create an ImageView to display the image
        ImageView imageViewb = new ImageView(ib);

        imageViewb.setFitWidth(30);
        imageViewb.setFitHeight(30);
        // sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");

        ImageView iconbell = new ImageView(
                new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\alarm.png"));
        iconbell.setFitHeight(50);
        iconbell.setFitWidth(50);
        HBox bell = new HBox(iconbell);

        HBox hbl = new HBox(lb);
        hbl.setAlignment(Pos.CENTER);
        hbl.setStyle("-fx-background-radius: 20;-fx-background-color: rgba(255, 255, 255, 0.5)");
        hbl.setMaxHeight(50);
        hbl.setPrefWidth(700);
        // hbl.

        HBox hbt = new HBox(backButton);
        // hbt.setPadding(new Insets(10,10,10,10));
        hbt.setAlignment(Pos.CENTER_LEFT);
        // back

        HBox hbmain = new HBox(50, hbt, hbl, bell);
        hbmain.setPadding(new Insets(25, 20, 20, 10));

        hbmain.setStyle(
                "-fx-background-radius: 10; -fx-background-insets: 0; -fx-background-image: url('https://www.solidbackgrounds.com/images/1920x1080/1920x1080-violet-solid-color-background.jpg'); ");
        // hbmain.setStyle("-fx-background-color:lavender;");
        // HBox hbt = new HBox(backButtonlist);

        ListView<String> friendsListView = new ListView<>();

        friendsListView.setPrefHeight(700);
        VBox hblist = new VBox(friendsListView);
        hblist.setStyle("-fx-background-color:lavender;-fx-background-radius: 20;");
        // hbl.setPrefWidth(800);
        root.getChildren().addAll(hbmain, hblist);

        scene = new Scene(root, 1000, 800);
        readFriendsData(user);

        friendsListView.setItems(friendIds);
        friendsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        friendsListView.setCellFactory(param -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);

                    setGraphic(null);
                    // setPrefHeight(50); // Set height of empty cell
                    setStyle("-fx-background-color: white;-fx-background-radius: 10;");
                } else {
                    setStyle("-fx-font-weight: bold; -fx-font-size: 30;");

                    // Label titleLabel = new Label("Chat");
                    // titleLabel.setStyle("-fx-font-size: 40; -fx-font-weight: bold;");
                    // Create an HBox to hold the icon and label
                    HBox hbox = new HBox();
                    hbox.setSpacing(10);

                    ImageView icondp = new ImageView(
                            new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\dp.png"));
                    icondp.setFitHeight(60);
                    icondp.setFitWidth(60);
                    // icondp.setStyle("-fx-background-radius:60");

                    // Icon image view
                    ImageView icon = new ImageView(
                            new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\fire.png"));
                    // icon.setAlignment(Pos.CENTER_RIGHT);
                    // icon.setFitHeight(30);
                    // icon.setFitWidth(23);

                    // Label with streak information
                    Label streakLabel1 = new Label(" " + item);
                    streakLabel1.setFont(Font.font("Arial", FontWeight.BOLD, 30));

                    Label streakLabel = new Label("  " + getStreak(user, item) + " ");
                    streakLabel.setFont(Font.font("Arial", FontWeight.BOLD, 33));

                    HBox hb = new HBox(icondp, streakLabel1);
                    // hb.setPadding(new Insets(25,25,25,25));
                    hb.setPrefWidth(750);

                    // hb.setStyle("-fx-background-color:pink;-fx-background-radius: 10;");
                    HBox hb1 = new HBox(streakLabel, icon);
                    hb1.setPrefWidth(150);
                    // hb1.setPadding(new Insets(20,20,20,20));
                    // hb1.setAlignment(Pos.BOTTOM_RIGHT);

                    // streakLabel.setStyle("-fx-background-color: lavender; -fx-background-radius:
                    // 0;");

                    // Add icon and streak label to the HBox
                    hbox.getChildren().addAll(hb, hb1);
                    hbox.setPadding(new Insets(20, 20, 20, 20));
                    hbox.setPrefHeight(50);
                    hbox.setStyle("-fx-border-color: black;-fx-border-width: 2px;-fx-border-radius: 20px;");

                    // hbox.setStyle("-fx-background-color:Lavender;-fx-background-radius: 10;");

                    HBox hbmain = new HBox(hbox);
                    hbmain.setPadding(new Insets(10));
                    // hbmain.getStyleClass().add("hbox-border");
                    // hbmain.setMinWidth(800);

                    setGraphic(hbmain);
                }
            }

        });

        Button sendImageButton = new Button();
        sendImageButton.setStyle("-fx-background-color: transparent;");
        Image is = new Image("file:codestreak\\src\\main\\resources\\Assets\\images\\send3.png");

        // Create an ImageView to display the image
        ImageView imageView = new ImageView(is);

        imageView.setFitWidth(30);
        imageView.setFitHeight(30);
        // sendButton.setStyle("-fx-background-color:#33cccc;-fx-background-radius:10");
        sendImageButton.setGraphic(imageView);
        sendImageButton.setOnAction(e -> {
            List<String> selectedFriends = friendsListView.getSelectionModel().getSelectedItems();
            if (!selectedFriends.isEmpty()) {
                try {
                    Dashboard db = new Dashboard(null);
                    sendSnapshotToFriends(snapshot, selectedFriends, user, storage, BUCKET_NAME);
                    db.start(primaryStage);
                    
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            } else {
                System.out.println("Please select friends to send the snapshot to.");
            }
        });

        root.getChildren().addAll(friendsListView, sendImageButton);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public void imageSent(String sender, String receiver) {
        updateLastImageSentDate(sender, receiver);
        updateLastImageSentDate(receiver, sender);
        updateStreak(sender, receiver);
    }

    private void updateLastImageSentDate(String user, String friend) {
        DocumentReference userDocRef = db.collection("users").document(user);
        String streakDateKey = LocalDate.now().toString();
        Map<String, Object> lastImageSentUpdate = new HashMap<>();
        lastImageSentUpdate.put("lastImageSentDate", streakDateKey);
        userDocRef.collection("Friends").document(friend).update(lastImageSentUpdate);
    }

    private void updateStreak(String sender, String receiver) {
        DocumentReference senderDocRef = db.collection("users").document(sender);
        DocumentReference receiverDocRef = db.collection("users").document(receiver);

        // Get today's date
        LocalDate today = LocalDate.now();
        String streakDateKey = today.toString(); // Store streak for each date

        try {
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver)
                    .get();
            ApiFuture<DocumentSnapshot> receiverFriendFuture = receiverDocRef.collection("Friends").document(sender)
                    .get();

            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
            DocumentSnapshot receiverFriendDoc = receiverFriendFuture.get();

            boolean senderSentToday = false;
            boolean receiverSentToday = false;

            if (senderFriendDoc.exists() && senderFriendDoc.contains("lastImageSentDate")) {
                String senderLastSentDate = senderFriendDoc.getString("lastImageSentDate");
                senderSentToday = streakDateKey.equals(senderLastSentDate);
            }

            if (receiverFriendDoc.exists() && receiverFriendDoc.contains("lastImageSentDate")) {
                String receiverLastSentDate = receiverFriendDoc.getString("lastImageSentDate");
                receiverSentToday = streakDateKey.equals(receiverLastSentDate);
            }

            if (senderSentToday && receiverSentToday) {
                incrementStreak(senderDocRef, receiver, streakDateKey);
                incrementStreak(receiverDocRef, sender, streakDateKey);
            } else {
                resetStreak(senderDocRef, receiver);
                resetStreak(receiverDocRef, sender);
            }

            // Refresh UI to display the updated streak
            Platform.runLater(() -> readFriendsData(sender));

        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error updating streak: " + e.getMessage());
        }
    }

    private void incrementStreak(DocumentReference userDocRef, String friendId, String streakDateKey) {
        try {
            ApiFuture<DocumentSnapshot> friendFuture = userDocRef.collection("Friends").document(friendId).get();
            DocumentSnapshot friendDoc = friendFuture.get();

            long currentStreak = 0;
            if (friendDoc.exists() && friendDoc.contains("count")) {
                currentStreak = friendDoc.getLong("count");
            }

            Map<String, Object> streakUpdate = new HashMap<>();
            streakUpdate.put("count", currentStreak + 1);
            streakUpdate.put("lastUpdate", streakDateKey);

            userDocRef.collection("Friends").document(friendId).update(streakUpdate);
            System.out.println("Streak incremented for " + userDocRef.getId() + " and " + friendId);

        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error incrementing streak: " + e.getMessage());
        }
    }

    private void resetStreak(DocumentReference userDocRef, String friendId) {
        Map<String, Object> streakReset = new HashMap<>();
        streakReset.put("count", 0);

        userDocRef.collection("Friends").document(friendId).update(streakReset);
        System.out.println("Streak reset for " + userDocRef.getId() + " and " + friendId);
    }

    public int getStreak(String sender, String receiver) {
        DocumentReference senderDocRef = db.collection("users").document(sender);
        DocumentReference receiverDocRef = db.collection("users").document(receiver);

        // Get today's date
        LocalDate today = LocalDate.now();
        String streakDateKey = today.toString(); // Store streak for each date

        int count = 0;

        try {
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver)
                    .get();
            ApiFuture<DocumentSnapshot> receiverFriendFuture = receiverDocRef.collection("Friends").document(sender)
                    .get();

            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
            DocumentSnapshot receiverFriendDoc = receiverFriendFuture.get();

            boolean senderSentToday = false;
            boolean receiverSentToday = false;

            if (senderFriendDoc.exists()) {
                Map<String, Object> senderData = senderFriendDoc.getData();
                if (senderData.containsKey("lastUpdate") && senderData.get("lastUpdate").equals(streakDateKey)) {
                    senderSentToday = true;
                }
            }

            if (receiverFriendDoc.exists()) {
                Map<String, Object> receiverData = receiverFriendDoc.getData();
                if (receiverData.containsKey("lastUpdate") && receiverData.get("lastUpdate").equals(streakDateKey)) {
                    receiverSentToday = true;
                }
            }

            if (senderSentToday && receiverSentToday) {
                count = incrementStreakCount(sender, receiver, streakDateKey);
            } else {
                resetStreak(senderDocRef, receiver);
                resetStreak(receiverDocRef, sender);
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
            // Get the current streak count
            ApiFuture<DocumentSnapshot> senderFriendFuture = senderDocRef.collection("Friends").document(receiver)
                    .get();
            DocumentSnapshot senderFriendDoc = senderFriendFuture.get();

            if (senderFriendDoc.exists()) {
                Map<String, Object> senderData = senderFriendDoc.getData();
                if (senderData.containsKey("count")) {
                    currentStreak = ((Long) senderData.get("count")).intValue();
                }

                // Check if the streak has already been updated for today
                if (senderData.containsKey("lastUpdate") && senderData.get("lastUpdate").equals(streakDateKey)) {
                    return currentStreak; // Streak already updated for today
                }
            }

            // Increment the streak count
            currentStreak++;

            // Update the streak count and last update date in both sender's and receiver's
            // documents
            Map<String, Object> streakUpdate = new HashMap<>();
            streakUpdate.put("count", currentStreak);
            streakUpdate.put("lastUpdate", streakDateKey);

            senderDocRef.collection("Friends").document(receiver).update(streakUpdate);
            receiverDocRef.collection("Friends").document(sender).update(streakUpdate);

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        return currentStreak;
    }
    // public int getStreak(String sender, String receiver) {
    // DocumentReference senderDocRef = db.collection("users").document(sender);
    // DocumentReference receiverDocRef = db.collection("users").document(receiver);

    // // Get today's date
    // LocalDate today = LocalDate.now();
    // String streakDateKey = today.toString(); // Store streak for each date

    // int streaks = 0;
    // int streakr = 0;
    // int count = 0;

    // // Check if both sender and receiver have already incremented the streak
    // today
    // try {
    // ApiFuture<DocumentSnapshot> senderFriendFuture =
    // senderDocRef.collection("Friends").document(receiver)
    // .get();
    // ApiFuture<DocumentSnapshot> receiverFriendFuture =
    // receiverDocRef.collection("Friends").document(sender)
    // .get();

    // DocumentSnapshot senderFriendDoc = senderFriendFuture.get();
    // DocumentSnapshot receiverFriendDoc = receiverFriendFuture.get();

    // if (senderFriendDoc.exists()) {
    // Map<String, Object> senderData = senderFriendDoc.getData();
    // if (senderData.containsKey("lastUpdate") &&
    // senderData.get("lastUpdate").equals(streakDateKey)) {
    // streaks++;
    // }
    // }

    // if (receiverFriendDoc.exists()) {
    // Map<String, Object> receiverData = receiverFriendDoc.getData();
    // if (receiverData.containsKey("lastUpdate") &&
    // receiverData.get("lastUpdate").equals(streakDateKey)) {
    // streakr++;
    // }
    // }

    // if (streaks == streakr) {
    // count = incrementStreakCount(sender, receiver, streakDateKey);
    // }

    // } catch (InterruptedException | ExecutionException e) {
    // e.printStackTrace();
    // }

    // return count;
    // }

    // private int incrementStreakCount(String sender, String receiver, String
    // streakDateKey) {
    // DocumentReference senderDocRef = db.collection("users").document(sender);
    // DocumentReference receiverDocRef = db.collection("users").document(receiver);

    // int currentStreak = 0;

    // try {
    // // Get the current streak count
    // ApiFuture<DocumentSnapshot> senderFriendFuture =
    // senderDocRef.collection("Friends").document(receiver)
    // .get();
    // DocumentSnapshot senderFriendDoc = senderFriendFuture.get();

    // if (senderFriendDoc.exists()) {
    // Map<String, Object> senderData = senderFriendDoc.getData();
    // if (senderData.containsKey("count")) {
    // currentStreak = ((Long) senderData.get("count")).intValue();
    // }

    // // Check if the streak has already been updated for today
    // if (senderData.containsKey("lastUpdate") &&
    // senderData.get("lastUpdate").equals(streakDateKey)) {
    // return currentStreak; // Streak already updated for today
    // }
    // }

    // // Increment the streak count
    // currentStreak++;

    // // Update the streak count and last update date in both sender's and
    // receiver's
    // // documents
    // Map<String, Object> streakUpdate = new HashMap<>();
    // streakUpdate.put("count", currentStreak);
    // streakUpdate.put("lastUpdate", streakDateKey);

    // senderDocRef.collection("Friends").document(receiver).update(streakUpdate);
    // receiverDocRef.collection("Friends").document(sender).update(streakUpdate);

    // } catch (InterruptedException | ExecutionException e) {
    // e.printStackTrace();
    // }

    // return currentStreak;
    // }

    // Method to send snapshot to selected friends using Google Cloud Storage
    private void sendSnapshotToFriends(WritableImage snapshot, List<String> selectedFriends, String senderUsername,Storage storage,String BUCKET_NAME)
            throws IOException {
        String imageUrl = ""; // Placeholder for Google Cloud Storage URL or path

        try {
            // Generate a random UUID for the image file name
            String uuid = UUID.randomUUID().toString();
            String uploadFileName = uuid + "_snapshot.png"; // Use a unique name for the snapshot

            // Convert WritableImage to BufferedImage for saving as PNG
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);

            // Save BufferedImage to temporary file
            File tempFile = saveSnapshotToFile(bufferedImage, uploadFileName);

            // // Initialize Google Cloud Storage
            // FileInputStream serviceAccount = new FileInputStream(
            //         "codestreak\\src\\main\\resources\\Assets\\db\\javafx-3614e-firebase-adminsdk-b60qd-a0a4ef206a.json");
           
            // Upload snapshot to Google Cloud Storage
            BlobId blobId = BlobId.of(BUCKET_NAME, uploadFileName);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType("image/png")
                    .setAcl(Arrays.asList(Acl.of(Acl.User.ofAllUsers(), Acl.Role.OWNER))) // Make file publicly
                                                                                          // accessible
                    .build();
            
            storage.create(blobInfo, Files.readAllBytes(tempFile.toPath()));

            // Get the download URL
            imageUrl = "https://storage.googleapis.com/" + BUCKET_NAME + "/" + uploadFileName;
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        // Prepare message data to send to Firestore
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("sender", senderUsername);
        messageData.put("message", ""); // Optional: Add message text if needed
        messageData.put("imageUrl", imageUrl);
        messageData.put("timestamp", FieldValue.serverTimestamp());

        // Add message to sender's collection in Firestore
        for (String friend : selectedFriends) {
            DocumentReference senderDocRef = db.collection("users").document(senderUsername)
                    .collection("Friends").document(friend);
            try {
                senderDocRef.collection("Messages").add(messageData);
                System.out.println("Message added to sender's collection for " + friend);
            } catch (Exception e) {
                System.err.println("Error adding message to sender's collection for " + friend + ": " + e.getMessage());
            }
        }

        // Add message to receiver's collection in Firestore
        for (String receiver : selectedFriends) {
            DocumentReference receiverDocRef = db.collection("users").document(receiver)
                    .collection("Friends").document(senderUsername);
            try {
                receiverDocRef.collection("Messages").add(messageData);
                System.out.println("Message added to receiver's collection for " + receiver);
            } catch (Exception e) {
                System.err.println(
                        "Error adding message to receiver's collection for " + receiver + ": " + e.getMessage());
            }
        }
    }

    // Method to save BufferedImage to a temporary file
    private File saveSnapshotToFile(BufferedImage image, String fileName) throws IOException {
        File tempFile = File.createTempFile(fileName, ".png");
        ImageIO.write(image, "png", tempFile);
        return tempFile;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
