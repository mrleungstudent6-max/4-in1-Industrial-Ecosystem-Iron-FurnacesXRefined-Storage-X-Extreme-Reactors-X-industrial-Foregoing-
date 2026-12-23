package industrialnexus.back;

public enum PlayerSkin$Model {
    SLIM("slim"), WIDE("default");

    private final String id;

    PlayerSkin$Model(String id) { this.id = id; }

    public String id() { return id; }
}
