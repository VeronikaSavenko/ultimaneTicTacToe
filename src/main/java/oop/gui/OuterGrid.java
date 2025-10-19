package oop.gui;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import oop.project2.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;

public class OuterGrid {
    private final Label currentMove;
    private final Label gameResultLabel;
    private final GridPane grid;
    private final VBox XMoves;
    private final VBox OMoves;
    private final HBox wrapper;
    private final VBox mainContainer;
    private final Map map;
    private final Button restartButton;
    private final Button historyButton;
    private final Runnable onRestart;
    private final javafx.stage.Stage parentStage;
    private final StringBuilder allMoves = new StringBuilder();

    public Timeline timer = null;

    private final HashMap<TableVector2d, InnerGrid> innerGrids = new LinkedHashMap<>();

    public OuterGrid(Map map, int timerValue, Runnable onRestart, javafx.stage.Stage parentStage) {
        this.map = map;
        this.onRestart = onRestart;
        this.parentStage = parentStage;

        currentMove = new Label("Current player: Cross");
        currentMove.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        currentMove.setStyle("-fx-text-fill: #2c3e50; -fx-padding: 10;");
        
        gameResultLabel = new Label("");
        gameResultLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        gameResultLabel.setStyle("-fx-text-fill: #27ae60; -fx-padding: 20; -fx-background-color: #ecf0f1; -fx-background-radius: 10;");
        gameResultLabel.setVisible(false);

        if (timerValue != 0) {
            timer = new Timeline(new KeyFrame(Duration.seconds(timerValue), event -> {
                map.nextCurrentSymbol();
                currentMove.setText("Current player: " + map.getCurrentSymbol().toString());
            }));

            timer.setCycleCount(Timeline.INDEFINITE);
            timer.play();
        }

        grid = new GridPane();

        XMoves = new VBox(10);
        XMoves.setAlignment(Pos.CENTER);
        XMoves.setStyle("-fx-padding: 10; -fx-background-color: #e8f4f8; -fx-background-radius: 5;");
        OMoves = new VBox(10);
        OMoves.setAlignment(Pos.CENTER);
        OMoves.setStyle("-fx-padding: 10; -fx-background-color: #fef5e7; -fx-background-radius: 5;");
        
        Label crossLabel = new Label("X - Cross Moves");
        crossLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        crossLabel.setStyle("-fx-text-fill: #2980b9;");
        XMoves.getChildren().add(crossLabel);
        
        Label circleLabel = new Label("O - Circle Moves");
        circleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        circleLabel.setStyle("-fx-text-fill: #e67e22;");
        OMoves.getChildren().add(circleLabel);

        ScrollPane XMovesList = new ScrollPane();
        ScrollPane OMovesList = new ScrollPane();
        XMovesList.setContent(XMoves);
        OMovesList.setContent(OMoves);
        XMovesList.setFitToHeight(true);
        OMovesList.setFitToHeight(true);
        XMovesList.setFitToWidth(true);
        OMovesList.setFitToWidth(true);
        XMovesList.setPrefWidth(150);
        OMovesList.setPrefWidth(150);
        XMovesList.setMinWidth(150);
        OMovesList.setMinWidth(150);
        XMovesList.setVvalue(1);
        OMovesList.setVvalue(1);
        XMovesList.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        OMovesList.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        restartButton = new Button("Restart Game");
        restartButton.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        restartButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        restartButton.setOnMouseEntered(e -> restartButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        restartButton.setOnMouseExited(e -> restartButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        restartButton.setOnAction(event -> {
            if (timer != null) {
                timer.stop();
            }
            onRestart.run();
        });

        historyButton = new Button("View History");
        historyButton.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        historyButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        historyButton.setOnMouseEntered(e -> historyButton.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        historyButton.setOnMouseExited(e -> historyButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        historyButton.setOnAction(event -> {
            HistoryView.showHistory(parentStage);
        });

        VBox leftPanel = new VBox(15, currentMove, restartButton, historyButton);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setStyle("-fx-padding: 20; -fx-background-color: #f8f9fa; -fx-background-radius: 10;");

        HBox gameArea = new HBox(20, leftPanel, grid, XMovesList, OMovesList);
        gameArea.setAlignment(Pos.CENTER);
        gameArea.setStyle("-fx-padding: 20;");
        
        mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getChildren().addAll(gameResultLabel, gameArea);
        mainContainer.setStyle("-fx-background-color: #ffffff;");
        
        wrapper = new HBox(mainContainer);
        wrapper.setAlignment(Pos.CENTER);

        for (int i=0; i<3; i++) {
            for (int j=0; j<3; j++) {
                innerGrids.put(new TableVector2d(i, j), new InnerGrid(this));
            }
        }

        makeGrid();
    }

    public void makeGrid() {
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();
        grid.getChildren().clear();

        for (int i=0; i<3; i++) {
            grid.getRowConstraints().add(new RowConstraints(240));
        }

        for (int i=0; i<3; i++) {
            grid.getColumnConstraints().add(new ColumnConstraints(240));
        }

        for (int i=0; i<3; i++) {
            for (int j=0; j<3; j++) {
                StackPane pane = new StackPane();
                InnerGrid innerGrid = innerGrids.get(new TableVector2d(i, j));
                pane.getChildren().add(innerGrid.getGrid());
                IField field = map.getFields().get(new TableVector2d(i, j));

                if (field.getContent() != null) {
                    String path;
                    if (field.getContent() == FieldContent.CIRCLE) {
                        path = "src\\main\\resources\\circle_image.png";
                    }
                    else {
                        path = "src\\main\\resources\\cross_image.png";
                    }

                    Image image = null;
                    try {
                        image = new Image(new FileInputStream(path));
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }

                    ImageView imageView = new ImageView(image);
                    imageView.setFitHeight(170);
                    imageView.setFitWidth(170);
                    pane.getChildren().add(imageView);
                }

                innerGrid.makeInnerGrid((BigField) field);

                pane.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID,
                        CornerRadii.EMPTY, new BorderWidths(2, 2, 2, 2))));
                grid.add(pane, j, i);
            }
        }
    }

    public HBox getWrapper() {
        return wrapper;
    }

    public void addMove(TableVector2d bigFieldPosition, TableVector2d smallFieldPosition, FieldContent symbol) {
        int row = smallFieldPosition.getRow() + bigFieldPosition.getRow() * 3;
        int column = smallFieldPosition.getColumn() + bigFieldPosition.getColumn() * 3;
        String move = "(" + row + ", " + column + ")";
        Label newMove = new Label(move);
        newMove.setFont(Font.font("Monospaced", 12));
        newMove.setStyle("-fx-padding: 2;");
        
        // Add to moves history
        if (allMoves.length() > 0) {
            allMoves.append("; ");
        }
        allMoves.append(symbol).append(move);

        if (symbol == FieldContent.CIRCLE) {
            newMove.setStyle("-fx-text-fill: #e67e22; -fx-padding: 2;");
            OMoves.getChildren().add(newMove);
        }
        else {
            newMove.setStyle("-fx-text-fill: #2980b9; -fx-padding: 2;");
            XMoves.getChildren().add(newMove);
        }
    }

    public void innerGridClick(BigField bigField, IField smallField) {
        System.out.println("Player clicked: big field " + bigField.getPosition() + ", small field " + smallField.getPosition());
        
        FieldContent winner = map.clicked(bigField, smallField.getPosition());
        addMove(bigField.getPosition(), smallField.getPosition(), smallField.getContent());
        if (timer != null) {
            timer.stop();
            timer.playFromStart();
        }

        currentMove.setText("Current player: " + map.getCurrentSymbol().toString());

        System.out.println("After player move - winner: " + winner + ", complete: " + map.checkIfComplete() + 
                         ", isComputerTurn: " + map.isComputerTurn());

        if (winner != null) {
            currentMove.setText("Winner: " + winner);
            showGameResult(winner.toString() + " WINS!", "#27ae60");
            GameHistory.addWin(winner.toString(), map.isPlayerVsComputer(), allMoves.toString());
        }
        else if (map.checkIfComplete()) {
            currentMove.setText("No winner");
            showGameResult("DRAW!", "#f39c12");
            GameHistory.addWin("Draw", map.isPlayerVsComputer(), allMoves.toString());
        }
        else if (map.isComputerTurn()) {
            System.out.println("Scheduling computer move...");
            // Computer makes a move after a short delay
            PauseTransition pause = new PauseTransition(Duration.millis(500));
            pause.setOnFinished(event -> makeComputerMove());
            pause.play();
        }
    }

    private void makeComputerMove() {
        // Check if game is already over
        if (map.checkIfComplete()) {
            return;
        }
        
        // Find all available moves
        List<AIStrategy.Move> availableMoves = new ArrayList<>();
        
        for (TableVector2d bigPos : map.getFields().keySet()) {
            BigField bigField = (BigField) map.getFields().get(bigPos);
            if (!bigField.isDisabled()) {
                for (TableVector2d smallPos : bigField.getFields().keySet()) {
                    IField smallField = bigField.getFields().get(smallPos);
                    // A field is available if it's not disabled (which means it's enabled by game rules)
                    if (!smallField.isDisabled()) {
                        availableMoves.add(new AIStrategy.Move(bigField, smallPos));
                    }
                }
            }
        }

        System.out.println("Computer turn - Available moves: " + availableMoves.size());
        
        if (!availableMoves.isEmpty()) {
            // Use AI strategy based on difficulty
            AIStrategy aiStrategy = new AIStrategy(map.getAIDifficulty());
            AIStrategy.Move move = aiStrategy.getBestMove(map, availableMoves);
            
            if (move == null) {
                move = availableMoves.get(0); // Fallback
            }
            
            System.out.println("Computer making move at big field: " + move.bigField.getPosition() + 
                             ", small field: " + move.smallPosition + " (Difficulty: " + map.getAIDifficulty() + ")");
            
            // Execute the move
            FieldContent winner = map.clicked(move.bigField, move.smallPosition);
            IField smallField = move.bigField.getFields().get(move.smallPosition);
            addMove(move.bigField.getPosition(), move.smallPosition, smallField.getContent());
            
            if (timer != null) {
                timer.stop();
                timer.playFromStart();
            }

            currentMove.setText("Current player: " + map.getCurrentSymbol().toString());
            makeGrid();

            if (winner != null) {
                currentMove.setText("Winner: " + winner);
                showGameResult(winner.toString() + " WINS!", "#27ae60");
                GameHistory.addWin(winner.toString(), map.isPlayerVsComputer(), allMoves.toString());
            }
            else if (map.checkIfComplete()) {
                currentMove.setText("No winner");
                showGameResult("DRAW!", "#f39c12");
                GameHistory.addWin("Draw", map.isPlayerVsComputer(), allMoves.toString());
            }
            
            // Debug: print enabled fields after computer move
            System.out.println("After computer move - enabled big fields:");
            for (TableVector2d bigPos : map.getFields().keySet()) {
                BigField bigField = (BigField) map.getFields().get(bigPos);
                if (!bigField.isDisabled()) {
                    System.out.println("  Big field " + bigPos + " is ENABLED");
                    int enabledSmallFields = 0;
                    for (TableVector2d smallPos : bigField.getFields().keySet()) {
                        if (!bigField.getFields().get(smallPos).isDisabled()) {
                            enabledSmallFields++;
                        }
                    }
                    System.out.println("    Has " + enabledSmallFields + " enabled small fields");
                }
            }
        } else {
            System.out.println("ERROR: No available moves for computer, but game is not complete!");
            System.out.println("Current symbol: " + map.getCurrentSymbol());
            System.out.println("Is computer turn: " + map.isComputerTurn());
            
            // Debug: print state of all fields
            for (TableVector2d bigPos : map.getFields().keySet()) {
                BigField bigField = (BigField) map.getFields().get(bigPos);
                System.out.println("BigField " + bigPos + " - disabled: " + bigField.isDisabled() + 
                                 ", content: " + bigField.getContent());
            }
        }
    }
    
    private void showGameResult(String message, String color) {
        gameResultLabel.setText(message);
        gameResultLabel.setStyle("-fx-text-fill: " + color + "; -fx-padding: 20; -fx-background-color: #ecf0f1; -fx-background-radius: 10; -fx-border-color: " + color + "; -fx-border-width: 3; -fx-border-radius: 10;");
        gameResultLabel.setVisible(true);
        
        // Animation effect
        javafx.animation.ScaleTransition scaleTransition = new javafx.animation.ScaleTransition(Duration.millis(300), gameResultLabel);
        scaleTransition.setFromX(0.5);
        scaleTransition.setFromY(0.5);
        scaleTransition.setToX(1.0);
        scaleTransition.setToY(1.0);
        scaleTransition.play();
    }
}
