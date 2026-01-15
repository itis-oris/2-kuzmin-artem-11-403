package shared;

public class GameMessage {
    public MessageType type;
    public String playerName;
    public String data;

    public GameMessage() {}
    public GameMessage(MessageType type, String data) {
        this.type = type;
        this.data = data;
    }
}