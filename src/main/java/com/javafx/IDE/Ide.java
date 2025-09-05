package com.javafx.IDE;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import com.javafx.Dashboard.Dashboard;

public class Ide extends Application {

    private TextArea outputArea;
    private TextArea editorArea;
    private ListView<String> fileListView;
    private BufferedWriter processInput;
    private Process runProcess;
    private String username;

    public Ide(String username){
        this.username=username;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JavaFX IDE");

        // Menu Bar
        MenuBar menuBar = new MenuBar();
        menuBar.setStyle("-fx-background-color: #1e1e1e");
        Menu fileMenu = new Menu("File");
        fileMenu.setStyle("-fx-text-fill: white");
        MenuItem openMenuItem = new MenuItem("Open");
        MenuItem saveMenuItem = new MenuItem("Save");
        fileMenu.getItems().addAll(openMenuItem, saveMenuItem);
        menuBar.getMenus().addAll(fileMenu);
        
        // Tool Bar
        ToolBar toolBar = new ToolBar();
        toolBar.setStyle("-fx-background-color: #1e1e1e");
        Button newButton = new Button("New");
        Button openButton = new Button("Open");
        Button saveButton = new Button("Save");
        Button compileButton = new Button("Compile");
        Button runButton = new Button("Run");
        Button sendButton = new Button("Send");
        Button backButtonlist = new Button("Back");


        toolBar.getItems().addAll(newButton, openButton, saveButton, compileButton, runButton,sendButton,backButtonlist);

        // Status Bar
        Label statusBar = new Label("Status: Ready");
       

        // Tab Pane for Editor
        TabPane tabPane = new TabPane();
        createNewTab(tabPane);

        // VBox on the left side
        fileListView = new ListView<>();
        fileListView.setStyle("-fx-control-inner-background: #343a40; -fx-text-fill: white;");
        fileListView.setMinHeight(600);
        VBox leftVBox = new VBox();
       // leftVBox.setMinHeight(400);
        leftVBox.getChildren().add(new Label("Project Explorer"));
        leftVBox.getChildren().add(fileListView);

        // Output Area
        outputArea = new TextArea("Output:");
        outputArea.setStyle("-fx-control-inner-background: #343a40; -fx-text-fill: white;-fx-font-weight: bold;");
        outputArea.setEditable(true);

        // Layout
        BorderPane layout = new BorderPane();
        layout.setTop(menuBar);
        layout.setLeft(leftVBox);
        layout.setCenter(tabPane);
        layout.setBottom(outputArea);
        layout.setTop(toolBar);

        Scene scene = new Scene(layout, 1250, 880);
        primaryStage.setScene(scene);
        primaryStage.show();
        

        newButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        openButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        compileButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        runButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        sendButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        // Event Handlers
        newButton.setOnAction(event -> createNewTab(tabPane));
        openButton.setOnAction(event -> openFile(primaryStage, tabPane));
        saveButton.setOnAction(event -> saveFile(primaryStage, tabPane));
        compileButton.setOnAction(event -> compileFile(tabPane));
        runButton.setOnAction(event -> runFile(tabPane));
        
        // backButtonlist.setPrefHeight(50);
        // backButtonlist.setPrefWidth(100);
        // backButtonlist.setStyle("-fx-background-color:white;-fx-background-radius:100");
       
        backButtonlist.setOnAction(event -> {
            Dashboard db = new Dashboard(username);// Navigate back to the main scene
            db.start(primaryStage);
        });
        sendButton.setOnAction(event -> {
            Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
            if (selectedTab != null) {
                TextArea textArea = (TextArea) selectedTab.getContent();
                WritableImage snapshot = textArea.snapshot(null, null);

                try {
                    Sendbutton1 sb = new Sendbutton1(snapshot,username);
                    sb.start(primaryStage);
                } catch (Exception e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }

                // Save or display the image (in this example, saving to sfile)
                /*FileChooser fileChooser = new FileChooser();
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
                File file = fileChooser.showSaveDialog(primaryStage);
                if (file != null) {
                    try {
                        ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", file);
                        outputArea.appendText("Image saved.\n");
                    } catch (IOException e) {
                        e.printStackTrace();
                        outputArea.appendText("Error saving image.\n");
                    }
                }*/
            }
        });

        outputArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                try {
                    // Get the last line of input
                    String inputText = outputArea.getText().split("\n")[outputArea.getText().split("\n").length - 1];
                    processInput.write(inputText + "\n");
                    processInput.flush();
                    outputArea.appendText("\n");  // Move cursor to a new line
                } catch (IOException e) {
                    e.printStackTrace();
                }
                event.consume();
            }
        });
    }

    private void createNewTab(TabPane tabPane) {
        Tab tab = new Tab("Untitled");
        editorArea = new TextArea();
        editorArea.setFont(new Font(20));
        editorArea.addEventFilter(KeyEvent.KEY_PRESSED, this::handleIndentation);
        tab.setContent(editorArea);
        tabPane.getTabs().add(tab);
        tabPane.getSelectionModel().select(tab);
        //editorArea.setStyle("-fx-control-inner-background: #495057; -fx-text-fill: white;");
        editorArea.setStyle("-fx-control-inner-background: #495057; -fx-text-fill: white; -fx-font-size: 20px; -fx-font-family: 'Courier New';");

    }
    
    private void handleIndentation(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            int caretPosition = editorArea.getCaretPosition();
            String currentText = editorArea.getText();
            int lineStartIndex = currentText.lastIndexOf("\n", caretPosition - 1) + 1;
            String currentLineText = currentText.substring(lineStartIndex, caretPosition);

            String indentation = getIndentationForNewLine(currentLineText);
            Platform.runLater(() -> {
                int newCaretPosition = editorArea.getCaretPosition();
                editorArea.insertText(newCaretPosition, indentation);
                editorArea.positionCaret(newCaretPosition + indentation.length());
            });
        }
    }

    private String getIndentationForNewLine(String currentLineText) {
        StringBuilder indentation = new StringBuilder();
        int spaceCount = 0;
        boolean inString = false;

        for (char c : currentLineText.toCharArray()) {
            if (c == '"' && (spaceCount == 0 || currentLineText.charAt(spaceCount - 1) != '\\')) {
                inString = !inString;
            }
            if (!inString) {
                if (c == ' ' || c == '\t') {
                    indentation.append(c);
                } else if (c == '{') {
                    indentation.append(c).append("\n").append(indentation.toString());
                } else {
                    break;
                }
            }
            spaceCount++;
        }

        if (currentLineText.trim().endsWith("{")) {
            indentation.append("    "); // Add indentation for the new block
        } else if (currentLineText.trim().endsWith("}")) {
            indentation.setLength(indentation.length() - 4); // Remove one level of indentation
        }

        return indentation.toString();
    }

    private void openFile(Stage stage, TabPane tabPane) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                Tab tab = new Tab(file.getName());
                TextArea textArea = new TextArea();
                String line;
                while ((line = reader.readLine()) != null) {
                    textArea.appendText(line + "\n");
                }
                textArea.setStyle("-fx-control-inner-background: #1e1e1e; -fx-text-fill: white;");
                tab.setContent(textArea);
                tabPane.getTabs().add(tab);
                tabPane.getSelectionModel().select(tab);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveFile(Stage stage, TabPane tabPane) {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null) {
            TextArea textArea = (TextArea) selectedTab.getContent();
            FileChooser fileChooser = new FileChooser();
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
            File file = fileChooser.showSaveDialog(stage);
            if (file != null) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(textArea.getText());
                    selectedTab.setText(file.getName());  // Update the tab title with the file name

                    // Add file name to the file list view
                    fileListView.getItems().add(file.getName());

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String extractClassName(String code) {
        Pattern pattern = Pattern.compile("class\\s+([a-zA-Z_$][a-zA-Z\\d_$]*)");
        Matcher matcher = pattern.matcher(code);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private void compileFile(TabPane tabPane) {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null) {
            TextArea textArea = (TextArea) selectedTab.getContent();
            String code = textArea.getText();
            String className = extractClassName(code);
            if (className == null) {
                outputArea.appendText("No class found in the code.\n");
                return;
            }
            Executors.newSingleThreadExecutor().submit(() -> {
                try {
                    // Save the code to a temporary file
                    File tempFile = new File(className + ".java");
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                        writer.write(code);
                    }

                    // Compile the file
                    ProcessBuilder pb = new ProcessBuilder("javac", tempFile.getName());
                    Process process = pb.start();
                    BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                    StringBuilder errorOutput = new StringBuilder();
                    String line;
                    while ((line = errorReader.readLine()) != null) {
                        errorOutput.append(line).append("\n");
                    }
                    process.waitFor();
                    Platform.runLater(() -> {
                        if (process.exitValue() == 0) {
                            outputArea.appendText("Compilation successful.\n");
                        } else {
                            outputArea.appendText("Compilation failed:\n" + errorOutput);
                        }
                    });
                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private void runFile(TabPane tabPane) {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null) {
            TextArea textArea = (TextArea) selectedTab.getContent();
            String code = textArea.getText();
            String className = extractClassName(code);
            if (className == null) {
                outputArea.appendText("No class found in the code.\n");
                return;
            }
            Executors.newSingleThreadExecutor().submit(() -> {
                try {
                    // Save the code to a temporary file
                    File tempFile = new File(className + ".java");
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                        writer.write(code);
                    }

                    // Compile the file
                    ProcessBuilder compilePb = new ProcessBuilder("javac", tempFile.getName());
                    Process compileProcess = compilePb.start();
                    compileProcess.waitFor(5, TimeUnit.SECONDS);

                    if (compileProcess.exitValue() != 0) {
                        Platform.runLater(() -> outputArea.appendText("Compilation failed.\n"));
                        return;
                    }

                    // Run the file
                    ProcessBuilder runPb = new ProcessBuilder("java", className);
                    runPb.redirectErrorStream(true);
                    runProcess = runPb.start();

                    // Thread to capture and display the process output
                    Executors.newSingleThreadExecutor().submit(() -> {
                        try (BufferedReader inputReader = new BufferedReader(new InputStreamReader(runProcess.getInputStream()))) {
                            String line;
                            while ((line = inputReader.readLine()) != null) {
                                final String outputLine = line;
                                Platform.runLater(() -> outputArea.appendText(outputLine + "\n"));
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });

                    // Redirect user input from the output area to the process input stream
                    processInput = new BufferedWriter(new OutputStreamWriter(runProcess.getOutputStream()));

                    runProcess.waitFor();
                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                }
            });
        }
    }
}
