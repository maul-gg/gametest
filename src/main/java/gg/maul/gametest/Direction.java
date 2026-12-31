package gg.maul.gametest;

public enum Direction {
    FORWARD("w"),
    BACK("s"),
    LEFT("a"),
    RIGHT("d");

    private final String key;

    Direction(String key) {
        this.key = key;
    }

    String key() {
        return key;
    }
}
