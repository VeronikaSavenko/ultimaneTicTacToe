package oop.project2;

public class Map extends AbstractMap {
    private FieldContent currentSymbol;
    private boolean isPlayerVsComputer;
    private FieldContent computerSymbol;
    private AIDifficulty aiDifficulty;

    public Map(FieldContent currentSymbol) {
        this(currentSymbol, false, AIDifficulty.MEDIUM);
    }

    public Map(FieldContent currentSymbol, boolean isPlayerVsComputer) {
        this(currentSymbol, isPlayerVsComputer, AIDifficulty.MEDIUM);
    }

    public Map(FieldContent currentSymbol, boolean isPlayerVsComputer, AIDifficulty aiDifficulty) {
        this.currentSymbol = currentSymbol;
        this.isPlayerVsComputer = isPlayerVsComputer;
        this.computerSymbol = currentSymbol.next();
        this.aiDifficulty = aiDifficulty;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                fields.put(new TableVector2d(i, j), new BigField(new TableVector2d(i, j)));
            }
        }
    }

    public void nextCurrentSymbol() {
        currentSymbol = currentSymbol.next();
    }

    public FieldContent getCurrentSymbol() {
        return currentSymbol;
    }

    public boolean isPlayerVsComputer() {
        return isPlayerVsComputer;
    }

    public FieldContent getComputerSymbol() {
        return computerSymbol;
    }

    public boolean isComputerTurn() {
        return isPlayerVsComputer && currentSymbol == computerSymbol;
    }

    public AIDifficulty getAIDifficulty() {
        return aiDifficulty;
    }

    public FieldContent clicked(BigField field, TableVector2d position) {
        field.getFields().get(position).placeSymbol(currentSymbol);
        FieldContent fieldWinner = field.checkIfWon();
        boolean complete = field.checkIfComplete();

        if (fieldWinner != null) {
            field.placeSymbol(fieldWinner);
            FieldContent winner = checkIfWon();
            if (winner != null) {
                setAllToDisabled();
                return winner;
            }
        }

        if (complete) {
            field.setToDisabled();
        }

        setAllToDisabled();

        // Determine which big field(s) should be enabled for the next move
        IField nextBigField = fields.get(position);
        
        System.out.println("Next move should be in big field: " + position + 
                         ", content: " + nextBigField.getContent() + 
                         ", isComplete: " + nextBigField.isComplete());
        
        // If the target big field is already won or complete, enable all available big fields
        if (nextBigField.getContent() != null || nextBigField.isComplete()) {
            System.out.println("Target field is won/complete, enabling all available fields");
            setAllToEnabled();
            
            // Debug: check how many fields were enabled
            int enabledCount = 0;
            for (IField f : fields.values()) {
                if (!f.isDisabled()) enabledCount++;
            }
            System.out.println("Enabled " + enabledCount + " big fields");
        }
        else {
            // Otherwise, only enable the specific big field
            System.out.println("Enabling only big field: " + position);
            nextBigField.setToEnabled();
        }

        nextCurrentSymbol();

        return null;
    }

    @Override
    public boolean checkIfComplete() {
        if (super.checkIfComplete()) {
            return true;
        }

        for (IField field : fields.values()) {
            if (!field.isComplete()) {
                return false;
            }
        }

        return true;
    }
}
