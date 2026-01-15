package server;
import java.awt.Point;
import java.util.*;

public class Snake {
    public int id;
    public String name;
    public List<Point> body = new LinkedList<>();
    public String direction = "RIGHT";
    public boolean isAlive = true;

    public Snake(int id, String name, int startX, int startY) {
        this.id = id;
        this.name = name;
        body.add(new Point(startX, startY));
        body.add(new Point(startX - 1, startY));
    }

    public void move() {
        if (!isAlive) return;
        Point head = body.get(0);
        Point newHead = new Point(head.x, head.y);
        switch (direction) {
            case "UP" -> newHead.y--;
            case "DOWN" -> newHead.y++;
            case "LEFT" -> newHead.x--;
            case "RIGHT" -> newHead.x++;
        }
        body.add(0, newHead);
        body.remove(body.size() - 1);
    }

    public void grow() {
        Point tail = body.get(body.size() - 1);
        body.add(new Point(tail.x, tail.y));
    }
}