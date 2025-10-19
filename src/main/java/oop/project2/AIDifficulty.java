package oop.project2;

public enum AIDifficulty {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");
    
    private final String displayName;
    
    AIDifficulty(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
