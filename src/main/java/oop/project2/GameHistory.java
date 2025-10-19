package oop.project2;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GameHistory {
    private static final String HISTORY_FILE = "game_history.txt";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static class GameRecord {
        private String timestamp;
        private String winner;
        private String gameMode;
        private String moves;
        
        public GameRecord(String timestamp, String winner, String gameMode, String moves) {
            this.timestamp = timestamp;
            this.winner = winner;
            this.gameMode = gameMode;
            this.moves = moves;
        }
        
        public String getTimestamp() {
            return timestamp;
        }
        
        public String getWinner() {
            return winner;
        }
        
        public String getGameMode() {
            return gameMode;
        }
        
        public String getMoves() {
            return moves;
        }
        
        public void setWinner(String winner) {
            this.winner = winner;
        }
        
        public void setGameMode(String gameMode) {
            this.gameMode = gameMode;
        }
        
        public void setMoves(String moves) {
            this.moves = moves;
        }
        
        @Override
        public String toString() {
            return timestamp + " | " + winner + " | " + gameMode + " | " + moves;
        }
        
        public static GameRecord fromString(String line) {
            String[] parts = line.split(" \\| ");
            if (parts.length >= 3) {
                String moves = parts.length >= 4 ? parts[3] : "";
                return new GameRecord(parts[0], parts[1], parts[2], moves);
            }
            return null;
        }
    }
    
    public static void addWin(String winner, boolean isPlayerVsComputer, String moves) {
        String timestamp = LocalDateTime.now().format(DATE_FORMAT);
        String gameMode = isPlayerVsComputer ? "Player vs Computer" : "Player vs Player";
        GameRecord record = new GameRecord(timestamp, winner, gameMode, moves);
        
        List<GameRecord> history = loadHistory();
        history.add(record);
        saveHistory(history);
    }
    
    public static List<GameRecord> loadHistory() {
        List<GameRecord> history = new ArrayList<>();
        File file = new File(HISTORY_FILE);
        
        if (!file.exists()) {
            return history;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                GameRecord record = GameRecord.fromString(line);
                if (record != null) {
                    history.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading history: " + e.getMessage());
        }
        
        return history;
    }
    
    public static void saveHistory(List<GameRecord> history) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE))) {
            for (GameRecord record : history) {
                writer.write(record.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving history: " + e.getMessage());
        }
    }
    
    public static void clearHistory() {
        saveHistory(new ArrayList<>());
    }
}
