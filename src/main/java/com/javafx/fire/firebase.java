package com.javafx.fire;

// // import java.io.FileInputStream;
// // import java.io.IOException;

// // import com.google.auth.oauth2.GoogleCredentials;
// // import com.google.cloud.firestore.Firestore;
// // import com.google.cloud.storage.Storage;
// // import com.google.cloud.storage.StorageOptions;
// // import com.google.firebase.FirebaseApp;
// // import com.google.firebase.FirebaseOptions;
// // //import com.google.firebase.cloud.FirestoreClient;
// // import com.google.firebase.cloud.FirestoreClient;

// // // public class firebase {
// // //     private static Firestore db;
// // //     private static Storage storage;
// // //      public static void initializeFirebase() throws IOException {
// // //         FileInputStream serviceAccount = new FileInputStream("E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json");

// // //         FirebaseOptions options = new FirebaseOptions.Builder()
// // //                 .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// // //                 .build();

// // //         storage =StorageOptions.newBuilder()
// // //                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// // //                     .build()
// // //                     .getService();
      

// // //         FirebaseApp.initializeApp(options);
// // //         db = FirestoreClient.getFirestore();

        
// // //     }
// // //     public static Firestore getDb() {
// // //         return db;
// // //     }
// // //     public static Storage getStorage() {
        
// // //         return storage;
// // //     }
// // // }
// // import com.google.auth.oauth2.GoogleCredentials;
// // import com.google.cloud.firestore.Firestore;
// // import com.google.cloud.firestore.FirestoreOptions;
// // import com.google.cloud.storage.Storage;
// // import com.google.cloud.storage.StorageOptions;
// // import com.google.firebase.FirebaseApp;
// // import com.google.firebase.FirebaseOptions;
// // import com.google.firebase.cloud.FirestoreClient;
// // import java.io.FileInputStream;
// // import java.io.IOException;

// // public class firebase {

// //     private static Firestore db;
// //     private static Storage storage;

// //     public static void initializeFirebase() {
// //         try {
// //             // Initialize Firestore
// //             FileInputStream serviceAccount = new FileInputStream("E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json");
// //             FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
// //                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                     .build();
// //             db = FirestoreClient.getFirestore();

// //             // Initialize Storage
// //             StorageOptions storageOptions = StorageOptions.newBuilder()
// //                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                     .build();
// //             storage = storageOptions.getService();

// //             // Initialize FirebaseApp if not already initialized
// //             if (FirebaseApp.getApps().isEmpty()) {
// //                 FirebaseOptions options = new FirebaseOptions.Builder()
// //                         .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                         .build();
// //                 FirebaseApp.initializeApp(options);
// //             }

// //             System.out.println("Firebase initialized successfully.");

// //         } catch (IOException e) {
// //             e.printStackTrace();
// //         }
// //     }

// //     public static Firestore getDb() {
// //         return db;
// //     }

// //     public static Storage getStorage() {
// //         return storage;
// //     }
// // }
// import com.google.auth.oauth2.GoogleCredentials;
// import com.google.cloud.firestore.Firestore;
// import com.google.cloud.firestore.FirestoreOptions;
// import com.google.cloud.storage.Storage;
// import com.google.cloud.storage.StorageOptions;
// import com.google.firebase.FirebaseApp;
// import com.google.firebase.FirebaseOptions;
// import com.google.firebase.cloud.FirestoreClient;
// import java.io.FileInputStream;
// import java.io.IOException;

// // public class firebase {

// //     private static Firestore db;
// //     private static Storage storage;

// //     public static void initializeFirebase() {
// //         try {
// //             // Initialize Firestore
// //             FileInputStream serviceAccount = new FileInputStream("E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json");
// //             FirestoreOptions firestoreOptions = FirestoreOptions.newBuilder()
// //                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                     .build();
// //             db = FirestoreClient.getFirestore();

// //             // Initialize Storage
// //             StorageOptions storageOptions = StorageOptions.newBuilder()
// //                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                     .build();
// //             storage = storageOptions.getService();

// //             // Initialize FirebaseApp if not already initialized
// //             if (FirebaseApp.getApps().isEmpty()) {
// //                 FirebaseOptions options = new FirebaseOptions.Builder()
// //                         .setCredentials(GoogleCredentials.fromStream(serviceAccount))
// //                         .build();
// //                 FirebaseApp.initializeApp(options);
// //             }

// //             System.out.println("Firebase initialized successfully.");

// //         } catch (IOException e) {
// //             e.printStackTrace();
// //         }
// //     }

// //     public static Firestore getDb() {
// //         return db;
// //     }

// //     public static Storage getStorage() {
// //         return storage;
// //     }
// // }


// import com.google.auth.oauth2.GoogleCredentials;
// import com.google.firebase.FirebaseApp;
// import com.google.firebase.FirebaseOptions;
// import com.google.firebase.cloud.FirestoreClient;
// import com.google.cloud.storage.Storage;
// import com.google.cloud.storage.StorageOptions;
// import javafx.application.Application;
// import javafx.stage.Stage;

// import java.io.FileInputStream;
// import java.io.IOException;

// public class firebase{

   

//     public static void initializeFirebase() {
//         try {
//             // Initialize Firestore
//             FileInputStream serviceAccount = new FileInputStream("E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-firebase-json.json");
//             FirebaseOptions options = new FirebaseOptions.Builder()
//                     .setCredentials(GoogleCredentials.fromStream(serviceAccount))
//                     .build();
//             FirebaseApp.initializeApp(options);

//             // Initialize Firebase Storage
//             Storage storage = StorageOptions.newBuilder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build().getService();

//             // Example of initializing Firestore (optional if you are using it)
//             FirestoreClient.getFirestore();

//         } catch (IOException e) {
//             e.printStackTrace();
//         }
//     }

//     public static Storage getStorage() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'getStorage'");
//     }

//     public static Firestore getDb() {
//         // TODO Auto-generated method stub
//         throw new UnsupportedOperationException("Unimplemented method 'getDb'");
//     }

// }

import java.io.FileInputStream;
import java.io.IOException;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
//import com.google.firebase.cloud.FirestoreClient;
import com.google.firebase.cloud.FirestoreClient;

public class firebase {
    private static Firestore db;
     public static void initializeFirebase() throws IOException {
        FileInputStream serviceAccount = new FileInputStream("E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\db\\javafx-codestreak-project-firebase-adminsdk.json");

        FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

        FirebaseApp.initializeApp(options);
        db = FirestoreClient.getFirestore();

        
    }
    public static Firestore getDb() {
        return db;
    }
}