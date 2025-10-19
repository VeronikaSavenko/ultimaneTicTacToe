package oop.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import oop.project2.AIDifficulty;

import java.util.Objects;

public class Menu {
    private final VBox menu;
    private final Label startingPlayer;
    private final Label gameModeLabel;
    private final RadioButton playerVsPlayer;
    private final RadioButton playerVsComputer;
    private final ToggleGroup gameModeGroup;
    private final Label difficultyLabel;
    private final ComboBox<AIDifficulty> difficultyCombo;
    private final Label timerLabel;
    private final TextField timerText;
    private final Button submit;
    private final Button historyButton;

    public Menu() {
        menu = new VBox(15);
        menu.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);");
        menu.setMaxWidth(400);
        
        startingPlayer = new Label("Crosses start first");
        startingPlayer.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        startingPlayer.setStyle("-fx-text-fill: #2c3e50;");
        
        gameModeLabel = new Label("Game Mode:");
        gameModeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        gameModeLabel.setStyle("-fx-text-fill: #34495e;");
        gameModeGroup = new ToggleGroup();
        playerVsPlayer = new RadioButton("Player vs Player");
        playerVsPlayer.setToggleGroup(gameModeGroup);
        playerVsPlayer.setSelected(true);
        playerVsComputer = new RadioButton("Player vs Computer");
        playerVsComputer.setToggleGroup(gameModeGroup);
        
        difficultyLabel = new Label("AI Difficulty:");
        difficultyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        difficultyLabel.setStyle("-fx-text-fill: #34495e;");
        difficultyCombo = new ComboBox<>();
        difficultyCombo.getItems().addAll(AIDifficulty.EASY, AIDifficulty.MEDIUM, AIDifficulty.HARD);
        difficultyCombo.setValue(AIDifficulty.MEDIUM);
        difficultyCombo.setDisable(true); // Initially disabled
        
        // Enable/disable difficulty selector based on game mode
        playerVsPlayer.setOnAction(e -> difficultyCombo.setDisable(true));
        playerVsComputer.setOnAction(e -> difficultyCombo.setDisable(false));
        
        timerLabel = new Label("Time per move (seconds, 0 = no limit):");
        timerLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        timerLabel.setStyle("-fx-text-fill: #7f8c8d;");
        timerText = new TextField("0");
        timerText.setMaxWidth(100);
        timerText.setStyle("-fx-font-size: 14; -fx-padding: 8;");
        
        submit = new Button("Play!");
        submit.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        submit.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 12 40; -fx-background-radius: 25; -fx-cursor: hand;");
        submit.setOnMouseEntered(e -> submit.setStyle("-fx-background-color: #229954; -fx-text-fill: white; -fx-padding: 12 40; -fx-background-radius: 25; -fx-cursor: hand;"));
        submit.setOnMouseExited(e -> submit.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 12 40; -fx-background-radius: 25; -fx-cursor: hand;"));
        
        historyButton = new Button("View History");
        historyButton.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        historyButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;");
        historyButton.setOnMouseEntered(e -> historyButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;"));
        historyButton.setOnMouseExited(e -> historyButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 20; -fx-cursor: hand;"));
        menu.getChildren().addAll(startingPlayer, gameModeLabel, playerVsPlayer, playerVsComputer, 
                                  difficultyLabel, difficultyCombo, timerLabel, timerText, submit, historyButton);
        menu.setAlignment(Pos.CENTER);
    }

    public VBox getMenu() {
        return menu;
    }

    public Button getSubmit() {
        return submit;
    }

    public Button getHistoryButton() {
        return historyButton;
    }

    public int getTimerValue() throws IllegalArgumentException {
        String timer = timerText.getText();
        if (!Objects.equals(timer, "") && !isNumeric(timer)) {
            throw new IllegalArgumentException("Not valid timer value given");
        }

        return Integer.parseInt(timer);
    }

    public boolean isPlayerVsComputer() {
        return playerVsComputer.isSelected();
    }
    
    public AIDifficulty getAIDifficulty() {
        return difficultyCombo.getValue();
    }

    private boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            double d = Double.parseDouble(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }
}
