package oop.gui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import oop.project2.*;

import java.util.Objects;

public class App extends Application {
    private Stage primaryStage;

    public void start(Stage primaryStage) throws IllegalArgumentException {
        this.primaryStage = primaryStage;
        
        VBox main = new VBox(8);
        main.setAlignment(Pos.CENTER);
        main.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%); -fx-padding: 40;");
        
        Label title = new Label("Ultimate Tic-Tac-Toe");
        title.setFont(Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 36));
        title.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
        main.getChildren().add(title);

        Menu menu = new Menu();
        main.getChildren().add(menu.getMenu());

        menu.getSubmit().setOnAction(event -> {
            try {
                startGame(main, menu);
            } catch (IllegalArgumentException ex) {
                ex.printStackTrace();
                System.exit(1);
            }
        });

        menu.getHistoryButton().setOnAction(event -> {
            HistoryView.showHistory(primaryStage);
        });

        Scene scene = new Scene(main, 1280, 880);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.setTitle("Ultimate Tic-Tac-Toe");
        primaryStage.show();
    }

    private void startGame(VBox main, Menu menu) {
        boolean isPlayerVsComputer = menu.isPlayerVsComputer();
        AIDifficulty aiDifficulty = menu.getAIDifficulty();
        Map map = new Map(FieldContent.CROSS, isPlayerVsComputer, aiDifficulty);
        int timer = menu.getTimerValue();
        
        OuterGrid grid = new OuterGrid(map, timer, () -> {
            // Restart callback - return to menu
            main.getChildren().clear();
            main.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%); -fx-padding: 40;");
            
            Label title = new Label("Ultimate Tic-Tac-Toe");
            title.setFont(Font.font("Arial", FontWeight.BOLD, FontPosture.REGULAR, 36));
            title.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
            main.getChildren().add(title);
            
            Menu newMenu = new Menu();
            main.getChildren().add(newMenu.getMenu());
            
            newMenu.getSubmit().setOnAction(event -> {
                try {
                    startGame(main, newMenu);
                } catch (IllegalArgumentException ex) {
                    ex.printStackTrace();
                    System.exit(1);
                }
            });
            
            newMenu.getHistoryButton().setOnAction(event -> {
                HistoryView.showHistory(primaryStage);
            });
        }, primaryStage);
        
        main.getChildren().clear();
        main.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 0;");
        main.getChildren().add(grid.getWrapper());
    }
}
