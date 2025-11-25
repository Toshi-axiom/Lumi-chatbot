import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * JavaFX UI for the chat application.
 * Fixed issues:
 * - keeps masterHistoryItems to avoid delete-on-filter bugs
 * - safe file handling
 * - improved formatting/parsing of file names
 */
public class NeonChatbotUI extends Application {
    private VBox chatBox;
    private TextField inputField;
    private ListView<ChatHistoryItem> historyList;
    private static final String HISTORY_DIR = "data/chat_history/";
    private String currentChatFile;
    private ChatbotProcessor processor;
    private ObservableList<ChatHistoryItem> historyItems; // visible list
    private List<ChatHistoryItem> masterHistoryItems; // full master list
    private TextField searchField;

    // Chat history item (kept as inner class with same name)
    public static class ChatHistoryItem {
        private final String fileName;
        private final String displayName;
        private final String lastMessage;
        private final LocalDateTime timestamp;

        public ChatHistoryItem(String fileName, String displayName, String lastMessage, LocalDateTime timestamp) {
            this.fileName = fileName;
            this.displayName = displayName;
            this.lastMessage = lastMessage;
            this.timestamp = timestamp;
        }

        public String getFileName() { return fileName; }
        public String getDisplayName() { return displayName; }
        public String getLastMessage() { return lastMessage; }
        public LocalDateTime getTimestamp() { return timestamp; }

        @Override
        public String toString() {
            return displayName;
        }
    }

    @Override
    public void start(Stage stage) {
        processor = new ChatbotProcessor();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0a0a1a, #14142b);");

        // --- LEFT SIDEBAR ---
        historyList = new ListView<>();
        historyList.setPrefWidth(260);
        historyList.setStyle("-fx-background-color: #0e0e1a; -fx-text-fill: white;");

        historyList.setCellFactory(lv -> new ListCell<ChatHistoryItem>() {
            @Override
            protected void updateItem(ChatHistoryItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    VBox vbox = new VBox(3);
                    Label title = new Label(item.getDisplayName());
                    title.setTextFill(Color.valueOf("#00ffff"));
                    title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));

                    Label preview = new Label(item.getLastMessage());
                    preview.setTextFill(Color.valueOf("#aaaaaa"));
                    preview.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
                    preview.setWrapText(true);

                    Label timeLabel = new Label(formatDateTime(item.getTimestamp()));
                    timeLabel.setTextFill(Color.valueOf("#888888"));
                    timeLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 10));

                    vbox.getChildren().addAll(title, preview, timeLabel);
                    vbox.setPadding(new Insets(5));

                    setGraphic(vbox);
                    setStyle("-fx-background-color: transparent; -fx-border-color: #333333; -fx-border-width: 0 0 1 0;");
                }
            }
        });

        searchField = new TextField();
        searchField.setPromptText("Search chat history...");
        searchField.setStyle("-fx-background-color: #1a1a33; -fx-text-fill: white; -fx-font-size: 12;");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterHistory(newVal));

        historyItems = FXCollections.observableArrayList();
        masterHistoryItems = new ArrayList<>();
        historyList.setItems(historyItems);
        loadHistoryList();

        historyList.setOnMouseClicked(e -> {
            ChatHistoryItem selected = historyList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                loadChat(selected.getFileName());
            }
        });

        Button newChatBtn = new Button("+ New Chat");
        newChatBtn.setOnAction(e -> createNewChatFile());

        Button deleteChatBtn = new Button("Delete Chat");
        deleteChatBtn.setOnAction(e -> deleteSelectedChat());

        Button clearHistoryBtn = new Button("Clear All");
        clearHistoryBtn.setOnAction(e -> clearAllHistory());

        Label sidebarTitle = new Label("💾 Chat History");
        sidebarTitle.setTextFill(Color.valueOf("#00ffff"));
        sidebarTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));

        VBox sidebar = new VBox(8, sidebarTitle, searchField, historyList, newChatBtn, deleteChatBtn, clearHistoryBtn);
        sidebar.setPadding(new Insets(10));
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #0a0a15, #101025); -fx-border-color: #00ffff44; -fx-border-width: 0 1 0 0;");

        // --- CHAT AREA ---
        chatBox = new VBox(8);
        chatBox.setPadding(new Insets(15));
        chatBox.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(chatBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // --- INPUT AREA ---
        inputField = new TextField();
        inputField.setPromptText("Message Lumi...");
        inputField.setStyle("-fx-background-color: #1a1a33; -fx-text-fill: white; -fx-font-size: 15;");

        Button sendButton = new Button("Send");
        sendButton.setOnAction(e -> handleUserInput());
        inputField.setOnAction(e -> handleUserInput());

        HBox inputBar = new HBox(8, inputField, sendButton);
        inputBar.setPadding(new Insets(10));
        inputBar.setAlignment(Pos.CENTER);

        BorderPane chatLayout = new BorderPane();
        chatLayout.setCenter(scrollPane);
        chatLayout.setBottom(inputBar);

        root.setLeft(sidebar);
        root.setCenter(chatLayout);

        Scene scene = new Scene(root, 980, 620);
        stage.setTitle("Lumi ✨ - AI Chat Assistant");
        stage.setScene(scene);
        stage.show();

        // Initialize with a chat
        if (masterHistoryItems.isEmpty()) createNewChatFile();
        else {
            // load the top-most
            ChatHistoryItem top = masterHistoryItems.get(0);
            loadChat(top.getFileName());
        }
    }

    private void handleUserInput() {
        String userText = inputField.getText();
        if (userText == null || userText.isBlank()) return;

        addMessage("You", userText, Color.CYAN);
        saveChat("You", userText);
        inputField.clear();

        // typing indicator
        Label typingLabel = new Label("Lumi is typing… 💭");
        typingLabel.setTextFill(Color.LIGHTGRAY);
        typingLabel.setFont(Font.font("Segoe UI", FontPosture.ITALIC, 14));
        chatBox.getChildren().add(typingLabel);

        // Use a PauseTransition to simulate typing (safe UI thread usage)
        PauseTransition pause = new PauseTransition(Duration.seconds(1.0));
        pause.setOnFinished(e -> {
            chatBox.getChildren().remove(typingLabel);
            String lumiResponse = processor.processMessage(userText);
            addMessage("Lumi", lumiResponse, Color.MAGENTA);
            saveChat("Lumi", lumiResponse);
            updateHistoryItem(currentChatFile);
        });
        pause.play();
    }

    private void addMessage(String sender, String text, Color color) {
        Text name = new Text(sender + ": ");
        name.setFill(color);
        name.setFont(Font.font("Consolas", FontWeight.BOLD, 15));

        Text msg = new Text(text);
        msg.setFill(Color.WHITE);
        msg.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 15));

        TextFlow bubble = new TextFlow(name, msg);
        bubble.setMaxWidth(560);
        bubble.setPadding(new Insets(8));
        bubble.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        chatBox.getChildren().add(bubble);

        FadeTransition ft = new FadeTransition(Duration.millis(200), bubble);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        Platform.runLater(() -> ((ScrollPane) chatBox.getParent()).setVvalue(1.0));
    }

    private void createNewChatFile() {
        File dir = new File(HISTORY_DIR);
        if (!dir.exists()) dir.mkdirs();

        String filename = "chat_" + LocalDate.now() + "_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")) + ".txt";
        currentChatFile = HISTORY_DIR + filename;

        try {
            new File(currentChatFile).createNewFile();
            String displayName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, HH:mm"));
            ChatHistoryItem newItem = new ChatHistoryItem(filename, displayName, "New chat", LocalDateTime.now());
            masterHistoryItems.add(0, newItem);
            refreshHistoryObservable();
        } catch (IOException e) {
            System.out.println("Error creating chat file: " + e.getMessage());
        }

        chatBox.getChildren().clear();
    }

    private void saveChat(String sender, String message) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(currentChatFile, true))) {
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            bw.write("[" + time + "] " + sender + ": " + message);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving chat: " + e.getMessage());
        }
    }

    private void loadChat(String filename) {
        chatBox.getChildren().clear();
        currentChatFile = HISTORY_DIR + filename;
        File f = new File(currentChatFile);
        if (!f.exists()) {
            showAlert("Error", "Chat file not found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            String lastMessage = "";
            while ((line = br.readLine()) != null) {
                if (line.contains("You:")) {
                    String message = line.substring(line.indexOf("You:") + 4).trim();
                    addMessage("You", message, Color.CYAN);
                    lastMessage = message;
                } else if (line.contains("Lumi:")) {
                    String message = line.substring(line.indexOf("Lumi:") + 5).trim();
                    addMessage("Lumi", message, Color.MAGENTA);
                    lastMessage = message;
                }
            }
            updateHistoryItem(filename, lastMessage);
        } catch (IOException e) {
            System.out.println("Error loading chat: " + e.getMessage());
        }
    }

    private void loadHistoryList() {
        File dir = new File(HISTORY_DIR);
        if (!dir.exists()) dir.mkdirs();

        masterHistoryItems.clear();

        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));
        if (files == null) {
            refreshHistoryObservable();
            return;
        }

        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());

        for (File file : files) {
            String filename = file.getName();
            String displayName = formatFileName(filename);
            String lastMessage = getLastMessageFromFile(file);
            LocalDateTime timestamp;
            try {
                timestamp = LocalDateTime.ofInstant(Files.getLastModifiedTime(file.toPath()).toInstant(), java.time.ZoneId.systemDefault());
            } catch (IOException e) {
                timestamp = LocalDateTime.now();
            }
            masterHistoryItems.add(new ChatHistoryItem(filename, displayName, lastMessage, timestamp));
        }
        refreshHistoryObservable();
    }

    private void refreshHistoryObservable() {
        Platform.runLater(() -> {
            historyItems.setAll(masterHistoryItems);
        });
    }

    private void updateHistoryItem(String filename) {
        updateHistoryItem(filename, null);
    }

    private void updateHistoryItem(String filename, String lastMessage) {
        File file = new File(HISTORY_DIR + filename);
        if (!file.exists()) return;

        if (lastMessage == null) lastMessage = getLastMessageFromFile(file);

        for (int i = 0; i < masterHistoryItems.size(); i++) {
            ChatHistoryItem item = masterHistoryItems.get(i);
            if (item.getFileName().equals(filename)) {
                LocalDateTime timestamp;
                try {
                    timestamp = LocalDateTime.ofInstant(Files.getLastModifiedTime(file.toPath()).toInstant(), java.time.ZoneId.systemDefault());
                } catch (IOException e) {
                    timestamp = LocalDateTime.now();
                }
                ChatHistoryItem updatedItem = new ChatHistoryItem(filename, item.getDisplayName(), lastMessage, timestamp);
                masterHistoryItems.remove(i);
                masterHistoryItems.add(0, updatedItem);
                refreshHistoryObservable();
                break;
            }
        }
    }

    private String getLastMessageFromFile(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String lastLine = "";
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) lastLine = line;
            }
            if (lastLine.contains("You:")) return lastLine.substring(lastLine.indexOf("You:") + 4).trim();
            if (lastLine.contains("Lumi:")) return lastLine.substring(lastLine.indexOf("Lumi:") + 5).trim();
            return lastLine;
        } catch (IOException e) {
            return "Error loading message";
        }
    }

    private String formatFileName(String filename) {
        try {
            String baseName = filename.replace(".txt", "").replace("chat_", "");
            String[] parts = baseName.split("_");
            if (parts.length >= 2) {
                String date = parts[0];
                String time = parts[1];
                if (date.length() == 10 && date.contains("-")) {
                    LocalDate parsedDate = LocalDate.parse(date);
                    date = parsedDate.format(DateTimeFormatter.ofPattern("MMM dd"));
                } else if (date.length() == 8) { // YYYYMMDD fallback
                    date = date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6);
                    LocalDate parsedDate = LocalDate.parse(date);
                    date = parsedDate.format(DateTimeFormatter.ofPattern("MMM dd"));
                }
                if (time.length() >= 4) {
                    time = time.substring(0, 2) + ":" + time.substring(2, 4);
                }
                return date + " at " + time;
            }
        } catch (Exception ignored) {
        }
        return filename.replace(".txt", "");
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM dd, HH:mm"));
    }

    private void filterHistory(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            historyItems.setAll(masterHistoryItems);
            return;
        }
        String lower = searchText.toLowerCase();
        List<ChatHistoryItem> filtered = new ArrayList<>();
        for (ChatHistoryItem item : masterHistoryItems) {
            if (item.getDisplayName().toLowerCase().contains(lower) ||
                    item.getLastMessage().toLowerCase().contains(lower) ||
                    item.getFileName().toLowerCase().contains(lower)) {
                filtered.add(item);
            }
        }
        historyItems.setAll(filtered);
    }

    private void deleteSelectedChat() {
        ChatHistoryItem selected = historyList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a chat to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Chat");
        alert.setContentText("Are you sure you want to delete this chat?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            File file = new File(HISTORY_DIR + selected.getFileName());
            if (file.exists() && file.delete()) {
                masterHistoryItems.removeIf(i -> i.getFileName().equals(selected.getFileName()));
                refreshHistoryObservable();
                if (currentChatFile != null && currentChatFile.endsWith(selected.getFileName())) {
                    createNewChatFile();
                }
            } else {
                showAlert("Error", "Failed to delete the chat file.");
            }
        }
    }

    private void clearAllHistory() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Clear");
        alert.setHeaderText("Clear All History");
        alert.setContentText("Are you sure you want to delete all chat history? This cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            File dir = new File(HISTORY_DIR);
            if (dir.exists()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) file.delete();
                }
            }
            masterHistoryItems.clear();
            refreshHistoryObservable();
            createNewChatFile();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void appendUserMessage(String message) {
        System.out.println("User: " + message);
    }

    public static void appendBotMessage(String message) {
        System.out.println("Lumi: " + message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
