package com.javafx.Dashboard;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

import com.javafx.Chat.Contacts;
import com.javafx.IDE.Ide;


public class Dashboard extends Application {
    private int currentImageIndex = 0;
    public String username ;

    public Dashboard(String username){
        this.username=username;
    }
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Coding Streak Dashboard");

        BorderPane root = new BorderPane();

        // Navigation Pane
        HBox navPane = new HBox(10);
        navPane.setPadding(new Insets(15));
        navPane.setStyle("-fx-background-color: #1b3124;");
        navPane.setAlignment(Pos.CENTER);

        TextField searchBar = new TextField();
        searchBar.setPromptText("Search...");

        HBox.setHgrow(searchBar, Priority.ALWAYS);

        Button btnNotification = createNavBarButton("Notifications");   
      //  Button btnProfile = createProfileButton("P");
        // btnProfile.setOnAction(new EventHandler<ActionEvent>() {
        //     @Override
        //     public void handle(ActionEvent event) {
        //         Profileinfo pi = new Profileinfo();
        //         pi.start(primaryStage);
        //         System.out.println("profile");
    
        //     }    
        // });
       // btnProfile.setShape(new Circle(35));
       // btnProfile.setMinSize(30,30);
        //btnProfile.setMaxSize(35,35);

        VBox profileBox = createProfileBox(); // Create the profile VBox
        profileBox.setVisible(false); // Initially hide the profile box
        profileBox.setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY, CornerRadii.EMPTY, Insets.EMPTY)));

        // Button to toggle profile visibility
        Button btnProfile = createProfileButton("P");
        btnProfile.setShape(new Circle(35));
        btnProfile.setMinSize(30,30);
        btnProfile.setMaxSize(35,35);
       // profileButton.setStyle("-fx-background-color: #007ACC; -fx-text-fill: white;"); // Set button background and text color

        // Animation for profileBox sliding in/out
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), profileBox);
        slideIn.setFromX(200); // Offscreen to the right
        slideIn.setToX(0); // Slide to the left
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), profileBox);
        slideOut.setFromX(0); // Slide from the left
        slideOut.setToX(200); // Offscreen to the right

        btnProfile.setOnAction(e -> {
            if (!profileBox.isVisible()) {
                root.setRight(profileBox);
                BorderPane.setAlignment(profileBox, Pos.CENTER_RIGHT);
                slideIn.play();
                profileBox.setVisible(true);
            } else {
                slideOut.setOnFinished(evt -> root.setRight(null));
                slideOut.play();
                profileBox.setVisible(false);
            }
        });
        // private VBox createProfileBox() {
        //     VBox profileBox = new VBox(10);
        //     profileBox.setPadding(new Insets(20));
        //     profileBox.setStyle("-fx-background-color: TEAL; -fx-border-color: #ddd; -fx-border-width: 1px;");
    
        //     // Example circular image
        //     ImageView profileImage = new ImageView(new Image("/assets/images/dp.png"));
        //     profileImage.setFitWidth(100);
        //     profileImage.setFitHeight(100);
        //     Circle clip = new Circle(50, 50, 50);
        //     profileImage.setClip(clip);
    
        //     // Example user information
        //     Label usernameLabel = new Label("Username: sam");
        //     Label emailLabel = new Label("Email: john.doe@example.com");
    
        //     Button editProfileButton = new Button("Edit Profile");
        //     editProfileButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
    
        //     profileBox.getChildren().addAll(profileImage, usernameLabel, emailLabel, editProfileButton);
        //     profileBox.setAlignment(Pos.CENTER);
        //     VBox.setMargin(editProfileButton, new Insets(10, 0, 0, 0));
    
        //     return profileBox;
        // }


        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navPane.getChildren().addAll(spacer, searchBar, btnNotification, btnProfile);
        root.setTop(navPane);

        // Sidebar
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setStyle("-fx-background-color:#ffe8b1;");

        sidebar.setPrefWidth(200);
        sidebar.setAlignment(Pos.BASELINE_CENTER);
        InnerShadow innerShadow = new InnerShadow();
        innerShadow.setColor(Color.LIGHTPINK);
        innerShadow.setChoke(0.3);
        innerShadow.setRadius(25);
        sidebar.setEffect(innerShadow);

        Button btnHome = sidebarButton("Home");
        Button btnAdd = sidebarButton("Add Friends");
        btnAdd.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                
                new AddFriend().start(primaryStage);
                //System.out.println("aboutus");
                
            }    
        });
        Button btnSettings =sidebarButton("Settings");
        Button btnAboutUs = sidebarButton("About Us");
        btnAboutUs.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                
                new AboutUs().start(primaryStage);
                //System.out.println("aboutus");
                
            }    
        });

        sidebar.getChildren().addAll(btnHome,btnAdd, btnSettings, btnAboutUs);
        root.setLeft(sidebar);
        ImageView iconiv = new ImageView(new Image(getClass().getResourceAsStream("/assets/wccbg.png")));
        iconiv.setFitWidth(250); // Adjust the size as needed
        iconiv.setFitHeight(200); // Adjust the size as needed
        iconiv.setPreserveRatio(true);

        // Set the position of the ImageView to be half out of the welcome box
        iconiv.setLayoutX(sidebar.getPrefWidth() - 235); // Adjust the X position as needed
        iconiv.setLayoutY(-800); // Adjust the Y position as needed

        Pane iconsidebar = new Pane(iconiv);
        sidebar.getChildren().add(iconsidebar);

        // Main Content Area using Pane for absolute positioning
        Pane mainContent = new Pane();
        mainContent.setPrefSize(1000, 600); // Adjust size as needed
        mainContent.setLayoutX(50);
        mainContent.setLayoutY(100);
        mainContent.setStyle("-fx-background-color:white; -fx-padding: 10; -fx-border-radius: 10; -fx-background-radius: 10;");
        ImageView backgroundImageView = new ImageView(new Image(getClass().getResourceAsStream("/assets/mcbg2.jpg")));
        backgroundImageView.setFitWidth(1250);
        backgroundImageView.setFitHeight(850);
        backgroundImageView.setPreserveRatio(true);
        
        mainContent.getChildren().add(backgroundImageView);
        // Welcome Box
        VBox welcomeBox = new VBox(10);
        welcomeBox.setPadding(new Insets(10));
        welcomeBox.setStyle("-fx-border-color: black; -fx-border-width: 4; -fx-background-image: url('/assets/wcbbgd.png'); -fx-background-size: cover; -fx-border-radius: 10; -fx-background-radius: 10;");
        welcomeBox.setAlignment(Pos.CENTER_LEFT);
        welcomeBox.setMinSize(200, 200); // Minimum size of the welcome box
        welcomeBox.setPrefSize(600, 200); // Preferred size of the welcome box
        welcomeBox.setMaxSize(800, 200); // Maximum size of the welcome box

        // Add shadow effect to welcome box
        DropShadow shadow = new DropShadow();
        shadow.setOffsetX(5);
        shadow.setOffsetY(5);
        shadow.setColor(Color.LIGHTBLUE);
        welcomeBox.setEffect(shadow);

        Label lblWelcome = new Label("Welcome...!");
        lblWelcome.setStyle(
            "-fx-font-size: 35px;" +
            "-fx-font-family: 'Cooper Black';" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: black;" +  /* Red color */
            //"-fx-background-color: #f4a261;" +  /* Light orange background */
            "-fx-padding: 5px;" 
           // "-fx-underline: true;" 
           // "-fx-text-alignment: justify;" +
            //"-fx-effect: dropshadow(gaussian, lightpink, 5, 0.5, 1, 1);"
        );
        
        Label lblname = new Label(username);
        lblname.setStyle(
            "-fx-font-size: 45px;" +
            "-fx-font-family: 'Cooper Black';" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: black;" +  /* Red color */
            //"-fx-background-color: #f4a261;" +  /* Light orange background */
            "-fx-padding: 5px;" +
            "-fx-underline: true;" 
           // "-fx-text-alignment: justify;" +
            //"-fx-effect: dropshadow(gaussian, lightpink, 5, 0.5, 1, 1);"
        );
      
        Label lblQuote = new Label("Less Social Media , More Code");
       // lblQuote.setWrapText(true);
        lblQuote.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-family: 'Tahoma';" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #9E58FF;" +  /* Red color */
            //"-fx-background-color: #f4a261;" +  /* Light orange background */
            "-fx-padding: 5px;" +
            "-fx-underline: true;" +
            "-fx-text-alignment: center;" 
            //"-fx-effect: dropshadow(gaussian, purple, 5, 0.5, 1, 1);"
        );

        welcomeBox.getChildren().addAll(lblWelcome,lblname, lblQuote);

        // ImageView for icon
        ImageView iconImageView = new ImageView(new Image(getClass().getResourceAsStream("/assets/pcinhand-removebg.png")));
        iconImageView.setFitWidth(250); // Adjust the size as needed
        iconImageView.setFitHeight(200); // Adjust the size as needed
        iconImageView.setPreserveRatio(true);

        // Set the position of the ImageView to be half out of the welcome box
        iconImageView.setLayoutX(welcomeBox.getPrefWidth() - 235); // Adjust the X position as needed
        iconImageView.setLayoutY(-230); // Adjust the Y position as needed

        Pane iconPane = new Pane(iconImageView);
        welcomeBox.getChildren().add(iconPane);

        // Set the position of the welcome box
        welcomeBox.setLayoutX(50); // X-axis position
        welcomeBox.setLayoutY(60); // Y-axis position

        // Buttons
        VBox buttonsBox = new VBox(30);
        buttonsBox.setAlignment(Pos.CENTER);

        HBox row1 = new HBox(30);
        row1.setAlignment(Pos.CENTER);
        Button btnIDE = createButton("#1BCFB4","/assets/images/ide1.gif");
        btnIDE.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Ide ide = new Ide(username);
                ide.start(primaryStage);
                System.out.println("ide");
    
            }    
        });
       
        
        Button btnContact = createButton("#4BCBEB","/assets/images/contacts.gif/");
        // btnContact.setStyle(
        //     "-fx-background-image: url('E:\\CodeStreak_Project_JAVAfx\\codestreak\\src\\main\\resources\\assets\\images\\contacts.gif');" +
        //     "-fx-background-size: cover;" +
        //     "-fx-background-repeat: no-repeat;" +
        //     "-fx-background-position: center;" +
        //     "-fx-text-fill: white;" // Adjust text color as needed
        // );
        btnContact.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Contacts ct = new Contacts(username);
                try {
                    ct.start(primaryStage);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

               // System.out.println("contact");    
            }    
        });
    
        

        row1.getChildren().addAll(btnIDE, btnContact);

        HBox row2 = new HBox(30);
        row2.setAlignment(Pos.CENTER);
        Button btnClub = createButton("#FE9496","/assets/images/club.gif");
       // btnClub.setStyle("-fx-background-color:#FE9496;");
       
        

        Button btnStatistics = createButton("#9E58FF","/assets/images/statistics.gif");
      //  btnStatistics.setStyle("-fx-background-color:#9E58FF;");
       

        row2.getChildren().addAll(btnClub, btnStatistics);

        buttonsBox.getChildren().addAll(row1, row2);

        // Set the position of the buttons box
        buttonsBox.setLayoutX(50); // X-axis position
        buttonsBox.setLayoutY(300); // Y-axis position

        // Right Sidebar VBox within main content
        VBox rightVBox = new VBox(30);
        rightVBox.setPadding(new Insets(10));
        rightVBox.setStyle("-fx-background-color: #1b3124;");
        rightVBox.setAlignment(Pos.CENTER);

        rightVBox.setEffect(shadow);

        rightVBox.setPrefSize(340, 670);
        rightVBox.setMinSize(150, 70);
        rightVBox.setMaxSize(380, 670);

        // Add the sliding images feature
        List<Image> images = new ArrayList<>();
        images.add(new Image(getClass().getResourceAsStream("/assets/images/movingrightvbox.jpg")));
       // images.add(new Image(getClass().getResourceAsStream("/assets/blue2.jpg")));
       // images.add(new Image(getClass().getResourceAsStream("/assets/mcbg.jpg")));

        ImageView slidingImageView = new ImageView(images.get(0));
        slidingImageView.setFitWidth(320);
        slidingImageView.setFitHeight(650);
        slidingImageView.setPreserveRatio(false);

        rightVBox.getChildren().add(slidingImageView);
        
        Timeline imageSlider = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
            currentImageIndex = (currentImageIndex + 1) % images.size();
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), slidingImageView);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> {
                slidingImageView.setImage(images.get(currentImageIndex));
                FadeTransition fadeIn = new FadeTransition(Duration.millis(500), slidingImageView);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fadeOut.play();
        }));
        imageSlider.setCycleCount(Timeline.INDEFINITE);
        imageSlider.play();

        rightVBox.setLayoutX(680);
        rightVBox.setLayoutY(60);
        mainContent.getChildren().addAll(welcomeBox, buttonsBox, rightVBox);
        root.setCenter(mainContent);

        // Status Bar
        HBox statusBar = new HBox(10);
        statusBar.setPadding(new Insets(10));
        statusBar.setStyle("-fx-background-color: #ecf0f1;");
        statusBar.setAlignment(Pos.CENTER_LEFT);

        // Dummy icons for demonstration
        Button dummyIcon1 = new Button("Icon 1");
        Button dummyIcon2 = new Button("Icon 2");
        Button dummyIcon3 = new Button("Icon 3");

        Label lblStatus = new Label("Status: All systems operational.");
        statusBar.getChildren().addAll(dummyIcon1, dummyIcon2, dummyIcon3, lblStatus);
        root.setBottom(statusBar);

        Scene scened = new Scene(root, 1250, 880);
        primaryStage.setScene(scened);
        primaryStage.show();
    }

    private VBox createProfileBox() {
        VBox profileBox = new VBox(10);
        profileBox.setPadding(new Insets(20));
        profileBox.setStyle("-fx-background-color: TEAL; -fx-border-color: #ddd; -fx-border-width: 1px;");

        // Example circular image
        ImageView profileImage = new ImageView(new Image("/assets/images/dp.png"));
        profileImage.setFitWidth(100);
        profileImage.setFitHeight(100);
        Circle clip = new Circle(50, 50, 50);
        profileImage.setClip(clip);

        // Example user information
        Label usernameLabel = new Label("Username: sam");
        Label emailLabel = new Label("Email: john.doe@example.com");

        Button editProfileButton = new Button("Edit Profile");
        editProfileButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        profileBox.getChildren().addAll(profileImage, usernameLabel, emailLabel, editProfileButton);
        profileBox.setAlignment(Pos.CENTER);
        VBox.setMargin(editProfileButton, new Insets(10, 0, 0, 0));

        return profileBox;
    }






    private Button createButton( String defaultColor, String imagePath) {
        Button button = new Button();
        button.setMinSize(250, 200);
        button.setPrefSize(285, 200);
    
        Scale scale = new Scale(1.0, 1.0);
        button.getTransforms().add(scale);
    
        button.setStyle(
            "-fx-background-color: " + defaultColor + ";" +         /* Background color */
            "-fx-text-fill: white;" +                  /* Text color */
            "-fx-font-weight: bold;" +                 /* Font weight */
            "-fx-font-size: 30px;"  +
            "-fx-padding: 10px 20px;" +                /* Padding around the text */
            "-fx-border-color: white;" +             /* Border color */
            "-fx-border-width: 2px;" +                 /* Border width */
            "-fx-border-radius: 10px;" +                /* Border radius */
            "-fx-background-radius: 20px;" +            /* Background radius */
            "-fx-cursor: hand;"   +                 /* Cursor style on hover */
            "-fx-effect: dropshadow(gaussian, white, 15, 0.7, 3, 3);" +/* Drop shadow effect */
            "-fx-background-image: url('" + imagePath + "');" +
            "-fx-background-size: cover;" +
            "-fx-background-repeat: no-repeat;" +
            "-fx-background-position: center;" +
            "-fx-text-fill: white;"
        );
    
        button.setOnMouseEntered(e -> {
            button.setStyle(
                "-fx-background-color: pink;" +         /* Background color */
                "-fx-text-fill: white;" +                  /* Text color */
                "-fx-font-size: 30px;"  +
                "-fx-font-weight: bold;" +                 /* Font weight */
                "-fx-padding: 10px 20px;" +                /* Padding around the text */
                "-fx-border-color: white;" +             /* Border color */
                "-fx-border-width: 2px;" +                 /* Border width */
                "-fx-border-radius: 20px;" +                /* Border radius */
                "-fx-background-radius: 20px;" +            /* Background radius */
                "-fx-cursor: hand;"   +                 /* Cursor style on hover */
                "-fx-effect: dropshadow(gaussian, white, 15, 0.7, 3, 3);"+ /* Drop shadow effect */
                "-fx-background-image: url('" + imagePath + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-repeat: no-repeat;" +
                "-fx-background-position: center;" +
                "-fx-text-fill: white;"
            );
    
            button.setEffect(new DropShadow());
            scale.setX(1.05); // Scale up to 110% of original size
            scale.setY(1.05);
        });
    
        button.setOnMouseExited(e -> {
            button.setStyle(
                "-fx-background-color: " + defaultColor + ";" +         /* Background color */
                "-fx-text-fill: white;" +                  /* Text color */
                "-fx-font-size: 30px;"  +
                "-fx-font-weight: bold;" +                 /* Font weight */
                "-fx-padding: 10px 20px;" +                /* Padding around the text */
                "-fx-border-color: white;" +             /* Border color */
                "-fx-border-width: 2px;" +                 /* Border width */
                "-fx-border-radius: 20px;" +                /* Border radius */
                "-fx-background-radius: 20px;" +            /* Background radius */
                "-fx-cursor: hand;"   +                 /* Cursor style on hover */
                "-fx-effect: dropshadow(gaussian, white, 15, 0.7, 3, 3);" /* Drop shadow effect */+
                "-fx-background-image: url('" + imagePath + "');" +
                "-fx-background-size: cover;" +
                "-fx-background-repeat: no-repeat;" +
                "-fx-background-position: center;" +
                "-fx-text-fill: white;"
            );
    
            scale.setX(1.0); // Scale up to 110% of original size
            scale.setY(1.0);

            button.setEffect(null);
        });
        button.setOnMousePressed(e -> {
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), button);
            scaleTransition.setToX(0.95);
            scaleTransition.setToY(0.95);
            scaleTransition.playFromStart();
        });

        button.setOnMouseReleased(e -> {
            ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), button);
            scaleTransition.setToX(1);
            scaleTransition.setToY(1);
            scaleTransition.playFromStart();
        });
        return button;
    }
    private Button createNavBarButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;"+
                        "-fx-font-weight: bold;" +                 /* Font weight */
                        "-fx-padding: 10px 20px;"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: #1f4037;" +   // Darker color on hover
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 18px;"+
                            "-fx-font-weight: bold;" +                 /* Font weight */
                            "-fx-padding: 10px 20px;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 18px;" +
                            "-fx-font-weight: bold;" +                 /* Font weight */
                            "-fx-padding: 10px 20px;"
            );
        });

        return button;
    }

    private Button createProfileButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 50%;" +
                        "-fx-padding: 5px;" +
                        "-fx-min-width: 36px;"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: #1f4037;" +   // Darker color on hover
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 18px;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 50%;" +
                            "-fx-padding: 5px;" +
                            "-fx-min-width: 36px;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 18px;" +
                            "-fx-border-color: white;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 50%;" +
                            "-fx-padding: 5px;" +
                            "-fx-min-width: 36px;"
            );
        });

        return button;
    }

    private Button sidebarButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: Black;" +
                        "-fx-font-size: 18px;"+
                        "-fx-font-weight: bold;" +                 /* Font weight */
                        "-fx-padding: 10px 20px;"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: #1f4037;" +   // Darker color on hover
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 18px;"+
                            "-fx-font-weight: bold;" +                 /* Font weight */
                            "-fx-padding: 10px 20px;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: Black;" +
                            "-fx-font-size: 18px;"+
                            "-fx-font-weight: bold;" +                 /* Font weight */
                            "-fx-padding: 10px 20px;"
            );
        });

        return button;
    }
}


