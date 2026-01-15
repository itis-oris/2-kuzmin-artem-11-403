package client;
import com.fasterxml.jackson.databind.JsonNode;
import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    private JsonNode state;
    private final int TILE = 20;

    public void updateState(JsonNode state) { this.state = state; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (state == null) return;
        setBackground(Color.BLACK);


        g.setColor(Color.RED);
        for (JsonNode f : state.get("food")) 
            g.fillOval(f.get("x").asInt()*TILE, f.get("y").asInt()*TILE, TILE, TILE);


        for (JsonNode s : state.get("snakes")) {
            g.setColor(s.get("isAlive").asBoolean() ? Color.GREEN : Color.GRAY);
            for (JsonNode b : s.get("body"))
                g.fillRect(b.get("x").asInt()*TILE, b.get("y").asInt()*TILE, TILE-1, TILE-1);
        }

    }
}