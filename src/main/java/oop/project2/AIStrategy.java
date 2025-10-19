package oop.project2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AIStrategy {
    private final AIDifficulty difficulty;
    private final Random random = new Random();
    
    public AIStrategy(AIDifficulty difficulty) {
        this.difficulty = difficulty;
    }
    
    public static class Move {
        public BigField bigField;
        public TableVector2d smallPosition;
        
        public Move(BigField bigField, TableVector2d smallPosition) {
            this.bigField = bigField;
            this.smallPosition = smallPosition;
        }
    }
    
    public Move getBestMove(Map map, List<Move> availableMoves) {
        if (availableMoves.isEmpty()) {
            return null;
        }
        
        switch (difficulty) {
            case EASY:
                return getEasyMove(availableMoves);
            case MEDIUM:
                return getMediumMove(map, availableMoves);
            case HARD:
                return getHardMove(map, availableMoves);
            default:
                return getEasyMove(availableMoves);
        }
    }
    
    // Easy: Random move
    private Move getEasyMove(List<Move> availableMoves) {
        return availableMoves.get(random.nextInt(availableMoves.size()));
    }
    
    // Medium: Try to win or block, otherwise random
    private Move getMediumMove(Map map, List<Move> availableMoves) {
        FieldContent computerSymbol = map.getComputerSymbol();
        FieldContent playerSymbol = computerSymbol.next();
        
        // 1. Try to win a small field
        Move winMove = findWinningMove(availableMoves, computerSymbol);
        if (winMove != null) return winMove;
        
        // 2. Block player from winning a small field
        Move blockMove = findWinningMove(availableMoves, playerSymbol);
        if (blockMove != null) return blockMove;
        
        // 3. Try to win a big field
        Move bigWinMove = findBigFieldWinningMove(availableMoves, computerSymbol);
        if (bigWinMove != null) return bigWinMove;
        
        // 4. Block player from winning a big field
        Move bigBlockMove = findBigFieldWinningMove(availableMoves, playerSymbol);
        if (bigBlockMove != null) return bigBlockMove;
        
        // 5. Random move
        return getEasyMove(availableMoves);
    }
    
    // Hard: Advanced strategy with minimax-like thinking
    private Move getHardMove(Map map, List<Move> availableMoves) {
        FieldContent computerSymbol = map.getComputerSymbol();
        FieldContent playerSymbol = computerSymbol.next();
        
        // 1. Try to win the game
        Move gameWinMove = findGameWinningMove(map, availableMoves, computerSymbol);
        if (gameWinMove != null) return gameWinMove;
        
        // 2. Block player from winning the game
        Move gameBlockMove = findGameWinningMove(map, availableMoves, playerSymbol);
        if (gameBlockMove != null) return gameBlockMove;
        
        // 3. Try to win a big field
        Move bigWinMove = findBigFieldWinningMove(availableMoves, computerSymbol);
        if (bigWinMove != null) return bigWinMove;
        
        // 4. Block player from winning a big field
        Move bigBlockMove = findBigFieldWinningMove(availableMoves, playerSymbol);
        if (bigBlockMove != null) return bigBlockMove;
        
        // 5. Try to win a small field
        Move winMove = findWinningMove(availableMoves, computerSymbol);
        if (winMove != null) return winMove;
        
        // 6. Block player from winning a small field
        Move blockMove = findWinningMove(availableMoves, playerSymbol);
        if (blockMove != null) return blockMove;
        
        // 7. Strategic positioning - avoid sending opponent to good positions
        Move strategicMove = findStrategicMove(map, availableMoves, computerSymbol, playerSymbol);
        if (strategicMove != null) return strategicMove;
        
        // 8. Take corner positions (better than center for control)
        Move cornerMove = findCornerMove(availableMoves);
        if (cornerMove != null && random.nextDouble() > 0.3) return cornerMove;
        
        // 9. Take center positions
        Move centerMove = findCenterMove(availableMoves);
        if (centerMove != null) return centerMove;
        
        // 10. Random move
        return getEasyMove(availableMoves);
    }
    
    private Move findStrategicMove(Map map, List<Move> availableMoves, FieldContent computerSymbol, FieldContent playerSymbol) {
        // Evaluate each move and choose the one that doesn't give opponent an advantage
        List<Move> goodMoves = new ArrayList<>();
        
        for (Move move : availableMoves) {
            TableVector2d nextBigField = move.smallPosition;
            
            // Check if this move would send opponent to a bad position for them
            IField targetField = map.getFields().get(nextBigField);
            
            if (targetField != null) {
                // If target field is already won or complete, this is a good move
                if (targetField.getContent() != null || targetField.isComplete()) {
                    goodMoves.add(move);
                    continue;
                }
                
                // Check if target field has many available spots (bad for opponent)
                BigField targetBigField = (BigField) targetField;
                int availableSpots = 0;
                int opponentThreats = 0;
                
                for (TableVector2d pos : targetBigField.getFields().keySet()) {
                    IField smallField = targetBigField.getFields().get(pos);
                    if (smallField.getContent() == null) {
                        availableSpots++;
                    }
                    if (wouldWinSmallField(targetBigField, pos, playerSymbol)) {
                        opponentThreats++;
                    }
                }
                
                // Prefer moves that send opponent to fields with fewer threats
                if (opponentThreats == 0 && availableSpots > 3) {
                    goodMoves.add(move);
                }
            }
        }
        
        // Return a random good move if any exist
        if (!goodMoves.isEmpty()) {
            return goodMoves.get(random.nextInt(goodMoves.size()));
        }
        
        return null;
    }
    
    private Move findWinningMove(List<Move> availableMoves, FieldContent symbol) {
        for (Move move : availableMoves) {
            if (wouldWinSmallField(move.bigField, move.smallPosition, symbol)) {
                return move;
            }
        }
        return null;
    }
    
    private Move findBigFieldWinningMove(List<Move> availableMoves, FieldContent symbol) {
        for (Move move : availableMoves) {
            if (wouldWinBigField(move.bigField, move.smallPosition, symbol)) {
                return move;
            }
        }
        return null;
    }
    
    private Move findGameWinningMove(Map map, List<Move> availableMoves, FieldContent symbol) {
        for (Move move : availableMoves) {
            // Simulate the move
            BigField bigField = move.bigField;
            TableVector2d smallPos = move.smallPosition;
            
            // Check if this move would win the big field
            if (wouldWinBigField(bigField, smallPos, symbol)) {
                // Check if winning this big field would win the game
                if (wouldWinGame(map, bigField.getPosition(), symbol)) {
                    return move;
                }
            }
        }
        return null;
    }
    
    private Move findCenterMove(List<Move> availableMoves) {
        TableVector2d center = new TableVector2d(1, 1);
        for (Move move : availableMoves) {
            if (move.smallPosition.equals(center)) {
                return move;
            }
        }
        return null;
    }
    
    private Move findCornerMove(List<Move> availableMoves) {
        List<TableVector2d> corners = new ArrayList<>();
        corners.add(new TableVector2d(0, 0));
        corners.add(new TableVector2d(0, 2));
        corners.add(new TableVector2d(2, 0));
        corners.add(new TableVector2d(2, 2));
        
        for (Move move : availableMoves) {
            for (TableVector2d corner : corners) {
                if (move.smallPosition.equals(corner)) {
                    return move;
                }
            }
        }
        return null;
    }
    
    private boolean wouldWinSmallField(BigField bigField, TableVector2d position, FieldContent symbol) {
        // Simulate placing the symbol
        int count = 0;
        
        // Check row
        for (int j = 0; j < 3; j++) {
            IField field = bigField.getFields().get(new TableVector2d(position.getRow(), j));
            if (j == position.getColumn() || field.getContent() == symbol) {
                count++;
            }
        }
        if (count == 3) return true;
        
        // Check column
        count = 0;
        for (int i = 0; i < 3; i++) {
            IField field = bigField.getFields().get(new TableVector2d(i, position.getColumn()));
            if (i == position.getRow() || field.getContent() == symbol) {
                count++;
            }
        }
        if (count == 3) return true;
        
        // Check diagonals
        if (position.getRow() == position.getColumn()) {
            count = 0;
            for (int i = 0; i < 3; i++) {
                IField field = bigField.getFields().get(new TableVector2d(i, i));
                if (i == position.getRow() || field.getContent() == symbol) {
                    count++;
                }
            }
            if (count == 3) return true;
        }
        
        if (position.getRow() + position.getColumn() == 2) {
            count = 0;
            for (int i = 0; i < 3; i++) {
                IField field = bigField.getFields().get(new TableVector2d(i, 2 - i));
                if (i == position.getRow() || field.getContent() == symbol) {
                    count++;
                }
            }
            if (count == 3) return true;
        }
        
        return false;
    }
    
    private boolean wouldWinBigField(BigField bigField, TableVector2d position, FieldContent symbol) {
        // Check if this move would complete the big field with a win
        return wouldWinSmallField(bigField, position, symbol);
    }
    
    private boolean wouldWinGame(Map map, TableVector2d bigFieldPosition, FieldContent symbol) {
        int count = 0;
        
        // Check row
        for (int j = 0; j < 3; j++) {
            IField field = map.getFields().get(new TableVector2d(bigFieldPosition.getRow(), j));
            if (j == bigFieldPosition.getColumn() || field.getContent() == symbol) {
                count++;
            }
        }
        if (count == 3) return true;
        
        // Check column
        count = 0;
        for (int i = 0; i < 3; i++) {
            IField field = map.getFields().get(new TableVector2d(i, bigFieldPosition.getColumn()));
            if (i == bigFieldPosition.getRow() || field.getContent() == symbol) {
                count++;
            }
        }
        if (count == 3) return true;
        
        // Check diagonals
        if (bigFieldPosition.getRow() == bigFieldPosition.getColumn()) {
            count = 0;
            for (int i = 0; i < 3; i++) {
                IField field = map.getFields().get(new TableVector2d(i, i));
                if (i == bigFieldPosition.getRow() || field.getContent() == symbol) {
                    count++;
                }
            }
            if (count == 3) return true;
        }
        
        if (bigFieldPosition.getRow() + bigFieldPosition.getColumn() == 2) {
            count = 0;
            for (int i = 0; i < 3; i++) {
                IField field = map.getFields().get(new TableVector2d(i, 2 - i));
                if (i == bigFieldPosition.getRow() || field.getContent() == symbol) {
                    count++;
                }
            }
            if (count == 3) return true;
        }
        
        return false;
    }
}
