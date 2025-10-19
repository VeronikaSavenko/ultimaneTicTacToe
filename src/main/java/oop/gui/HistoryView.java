package oop.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import oop.project2.GameHistory;

import java.util.List;

public class HistoryView {
    
    public static void showHistory(Stage parentStage) {
        Stage historyStage = new Stage();
        historyStage.initModality(Modality.APPLICATION_MODAL);
        historyStage.initOwner(parentStage);
        historyStage.setTitle("Game History");
        
        VBox mainLayout = new VBox(15);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: #f5f5f5;");
        
        Label title = new Label("Game History");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #2c3e50;");
        
        // Create table view
        ListView<VBox> historyList = new ListView<>();
        historyList.setPrefHeight(500);
        historyList.setPrefWidth(800);
        historyList.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 1;");
        
        // Load and display history
        refreshHistoryList(historyList);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button viewDetailsButton = new Button("View Details");
        Button editButton = new Button("Edit Selected");
        Button deleteButton = new Button("Delete Selected");
        Button clearAllButton = new Button("Clear All");
        Button closeButton = new Button("Close");
        
        viewDetailsButton.setOnAction(e -> {
            int selectedIndex = historyList.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                showGameDetails(selectedIndex);
            } else {
                showAlert("Please select a game to view details");
            }
        });
        
        editButton.setOnAction(e -> {
            int selectedIndex = historyList.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                editRecord(selectedIndex, historyList);
            } else {
                showAlert("Please select a record to edit");
            }
        });
        
        deleteButton.setOnAction(e -> {
            int selectedIndex = historyList.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0) {
                List<GameHistory.GameRecord> history = GameHistory.loadHistory();
                history.remove(selectedIndex);
                GameHistory.saveHistory(history);
                refreshHistoryList(historyList);
            } else {
                showAlert("Please select a record to delete");
            }
        });
        
        clearAllButton.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Clear");
            confirm.setHeaderText("Clear all history?");
            confirm.setContentText("This action cannot be undone.");
            
            if (confirm.showAndWait().get() == ButtonType.OK) {
                GameHistory.clearHistory();
                refreshHistoryList(historyList);
            }
        });
        
        closeButton.setOnAction(e -> historyStage.close());
        
        buttonBox.getChildren().addAll(viewDetailsButton, editButton, deleteButton, clearAllButton, closeButton);
        
        mainLayout.getChildren().addAll(title, historyList, buttonBox);
        
        Scene scene = new Scene(mainLayout, 850, 650);
        historyStage.setScene(scene);
        historyStage.show();
    }
    
    private static void refreshHistoryList(ListView<VBox> historyList) {
        historyList.getItems().clear();
        List<GameHistory.GameRecord> history = GameHistory.loadHistory();
        
        if (history.isEmpty()) {
            VBox emptyBox = new VBox();
            Label emptyLabel = new Label("No games played yet");
            emptyLabel.setFont(Font.font("Arial", 14));
            emptyLabel.setStyle("-fx-text-fill: #7f8c8d;");
            emptyBox.getChildren().add(emptyLabel);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(20));
            historyList.getItems().add(emptyBox);
        } else {
            for (int i = 0; i < history.size(); i++) {
                GameHistory.GameRecord record = history.get(i);
                VBox gameBox = createGameRecordBox(record, i + 1);
                historyList.getItems().add(gameBox);
            }
        }
    }
    
    private static VBox createGameRecordBox(GameHistory.GameRecord record, int gameNumber) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        
        // Game number and timestamp
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label gameNumLabel = new Label("Game #" + gameNumber);
        gameNumLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gameNumLabel.setStyle("-fx-text-fill: #3498db;");
        
        Label timestampLabel = new Label(record.getTimestamp());
        timestampLabel.setFont(Font.font("Arial", 12));
        timestampLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        headerBox.getChildren().addAll(gameNumLabel, timestampLabel);
        
        // Winner and game mode
        HBox infoBox = new HBox(20);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        
        Label winnerLabel = new Label("Winner: " + record.getWinner());
        winnerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        String winnerColor = record.getWinner().equals("Draw") ? "#f39c12" : "#27ae60";
        winnerLabel.setStyle("-fx-text-fill: " + winnerColor + ";");
        
        Label modeLabel = new Label("Mode: " + record.getGameMode());
        modeLabel.setFont(Font.font("Arial", 12));
        modeLabel.setStyle("-fx-text-fill: #34495e;");
        
        infoBox.getChildren().addAll(winnerLabel, modeLabel);
        
        // Moves
        if (record.getMoves() != null && !record.getMoves().isEmpty()) {
            Label movesLabel = new Label("Moves:");
            movesLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
            movesLabel.setStyle("-fx-text-fill: #7f8c8d;");
            
            String movesText = record.getMoves();
            if (movesText.length() > 100) {
                movesText = movesText.substring(0, 100) + "...";
            }
            
            Label movesContent = new Label(movesText);
            movesContent.setFont(Font.font("Monospaced", 10));
            movesContent.setStyle("-fx-text-fill: #555;");
            movesContent.setWrapText(true);
            movesContent.setMaxWidth(750);
            
            box.getChildren().addAll(headerBox, infoBox, movesLabel, movesContent);
        } else {
            box.getChildren().addAll(headerBox, infoBox);
        }
        
        return box;
    }
    
    private static void editRecord(int index, ListView<VBox> historyList) {
        List<GameHistory.GameRecord> history = GameHistory.loadHistory();
        GameHistory.GameRecord record = history.get(index);
        
        Stage editStage = new Stage();
        editStage.initModality(Modality.APPLICATION_MODAL);
        editStage.setTitle("Edit Record");
        
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        
        Label timestampLabel = new Label("Timestamp: " + record.getTimestamp());
        
        Label winnerLabel = new Label("Winner:");
        TextField winnerField = new TextField(record.getWinner());
        
        Label gameModeLabel = new Label("Game Mode:");
        ComboBox<String> gameModeCombo = new ComboBox<>();
        gameModeCombo.getItems().addAll("Player vs Player", "Player vs Computer");
        gameModeCombo.setValue(record.getGameMode());
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");
        
        saveButton.setOnAction(e -> {
            record.setWinner(winnerField.getText());
            record.setGameMode(gameModeCombo.getValue());
            GameHistory.saveHistory(history);
            refreshHistoryList(historyList);
            editStage.close();
        });
        
        cancelButton.setOnAction(e -> editStage.close());
        
        buttonBox.getChildren().addAll(saveButton, cancelButton);
        
        layout.getChildren().addAll(
            timestampLabel,
            winnerLabel, winnerField,
            gameModeLabel, gameModeCombo,
            buttonBox
        );
        
        Scene scene = new Scene(layout, 400, 250);
        editStage.setScene(scene);
        editStage.show();
    }
    
    private static void showGameDetails(int index) {
        List<GameHistory.GameRecord> history = GameHistory.loadHistory();
        GameHistory.GameRecord record = history.get(index);
        
        Stage detailsStage = new Stage();
        detailsStage.initModality(Modality.APPLICATION_MODAL);
        detailsStage.setTitle("Game Details - Game #" + (index + 1));
        
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(30));
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        // Title
        Label titleLabel = new Label("Game #" + (index + 1) + " Details");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: white;");
        
        // Info card
        VBox infoCard = new VBox(15);
        infoCard.setPadding(new Insets(25));
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);");
        infoCard.setMaxWidth(600);
        
        // Timestamp
        HBox timestampBox = new HBox(10);
        Label timestampTitle = new Label("Date & Time:");
        timestampTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        timestampTitle.setStyle("-fx-text-fill: #7f8c8d;");
        Label timestampValue = new Label(record.getTimestamp());
        timestampValue.setFont(Font.font("Arial", 14));
        timestampValue.setStyle("-fx-text-fill: #2c3e50;");
        timestampBox.getChildren().addAll(timestampTitle, timestampValue);
        
        // Winner
        HBox winnerBox = new HBox(10);
        Label winnerTitle = new Label("Winner:");
        winnerTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        winnerTitle.setStyle("-fx-text-fill: #7f8c8d;");
        Label winnerValue = new Label(record.getWinner());
        winnerValue.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        String winnerColor = record.getWinner().equals("Draw") ? "#f39c12" : "#27ae60";
        winnerValue.setStyle("-fx-text-fill: " + winnerColor + ";");
        winnerBox.getChildren().addAll(winnerTitle, winnerValue);
        
        // Game Mode
        HBox modeBox = new HBox(10);
        Label modeTitle = new Label("Game Mode:");
        modeTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        modeTitle.setStyle("-fx-text-fill: #7f8c8d;");
        Label modeValue = new Label(record.getGameMode());
        modeValue.setFont(Font.font("Arial", 14));
        modeValue.setStyle("-fx-text-fill: #2c3e50;");
        modeBox.getChildren().addAll(modeTitle, modeValue);
        
        infoCard.getChildren().addAll(timestampBox, winnerBox, modeBox);
        
        // Moves section
        if (record.getMoves() != null && !record.getMoves().isEmpty()) {
            VBox movesCard = new VBox(10);
            movesCard.setPadding(new Insets(20));
            movesCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 15, 0, 0, 5);");
            movesCard.setMaxWidth(600);
            
            Label movesTitle = new Label("Game Moves:");
            movesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            movesTitle.setStyle("-fx-text-fill: #2c3e50;");
            
            ScrollPane movesScroll = new ScrollPane();
            movesScroll.setFitToWidth(true);
            movesScroll.setPrefHeight(200);
            movesScroll.setStyle("-fx-background: transparent; -fx-background-color: #f8f9fa;");
            
            VBox movesList = new VBox(5);
            movesList.setPadding(new Insets(10));
            
            String[] moves = record.getMoves().split("; ");
            for (int i = 0; i < moves.length; i++) {
                HBox moveBox = new HBox(10);
                moveBox.setAlignment(Pos.CENTER_LEFT);
                
                Label moveNum = new Label((i + 1) + ".");
                moveNum.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                moveNum.setStyle("-fx-text-fill: #7f8c8d; -fx-min-width: 30;");
                
                Label moveText = new Label(moves[i]);
                moveText.setFont(Font.font("Monospaced", 12));
                
                if (moves[i].startsWith("CROSS")) {
                    moveText.setStyle("-fx-text-fill: #2980b9;");
                } else {
                    moveText.setStyle("-fx-text-fill: #e67e22;");
                }
                
                moveBox.getChildren().addAll(moveNum, moveText);
                movesList.getChildren().add(moveBox);
            }
            
            movesScroll.setContent(movesList);
            movesCard.getChildren().addAll(movesTitle, movesScroll);
            
            mainLayout.getChildren().addAll(titleLabel, infoCard, movesCard);
        } else {
            mainLayout.getChildren().addAll(titleLabel, infoCard);
        }
        
        // Close button
        Button closeButton = new Button("Close");
        closeButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        closeButton.setStyle("-fx-background-color: white; -fx-text-fill: #667eea; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;");
        closeButton.setOnMouseEntered(e -> closeButton.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #667eea; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;"));
        closeButton.setOnMouseExited(e -> closeButton.setStyle("-fx-background-color: white; -fx-text-fill: #667eea; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;"));
        closeButton.setOnAction(e -> detailsStage.close());
        
        mainLayout.getChildren().add(closeButton);
        
        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        Scene scene = new Scene(scrollPane, 700, 600);
        detailsStage.setScene(scene);
        detailsStage.show();
    }
    
    private static void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
