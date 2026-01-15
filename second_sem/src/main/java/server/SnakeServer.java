package server;
import shared.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.Point;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class SnakeServer {
    private static final int PORT = 12345;
    private static final int WIDTH = 30;
    private static final int HEIGHT = 30;
    
    private static Map<Integer, Snake> snakes = new ConcurrentHashMap<>();
    private static List<Point> food = new CopyOnWriteArrayList<>();
    private static List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static ObjectMapper mapper = new ObjectMapper();
    private static ScoreManager scoreManager = new ScoreManager();
    private static int idCounter = 1;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Сервер запущен...");
        spawnFood();

        new Thread(() -> {
            while (true) {
                try {
                    synchronized (snakes) {
                        update();
                        broadcast();
                    }
                } catch (Exception e) {
                    System.err.println("Ошибка цикла: " + e.getMessage());
                    e.printStackTrace();
                }
                try { Thread.sleep(150); } catch (InterruptedException e) {}
            }
        }).start();

        while (true) {
            Socket s = serverSocket.accept();
            ClientHandler h = new ClientHandler(s, idCounter++);
            clients.add(h);
            new Thread(h).start();
        }
    }

    private static void spawnFood() {
        Random r = new Random();
        if (food.size() < 3) {
            food.add(new Point(r.nextInt(WIDTH), r.nextInt(HEIGHT)));
        }
    }

    private static synchronized void update() {
        for (Snake s : snakes.values()) {
            if (!s.isAlive) continue;

            s.move();
            Point head = s.body.get(0);

            if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
                s.isAlive = false;
            }


            Point foodToEat = null;
            for (Point f : food) {
                if (f.x == head.x && f.y == head.y) {
                    foodToEat = f;
                    break;
                }
            }

            if (foodToEat != null) {
                s.grow();
                food.remove(foodToEat);
                spawnFood();
            }

            for (Snake other : snakes.values()) {
                for (int i = 0; i < other.body.size(); i++) {
                    if (s == other && i == 0) continue;
                    if (head.equals(other.body.get(i))) {
                        s.isAlive = false;
                    }
                }
            }

            if (!s.isAlive) {

                scoreManager.saveScore(s.name, s.body.size());

                sendGameOverToClient(s);

                snakes.remove(s.id);

            }
        }
    }
    private static void sendGameOverToClient(Snake s) {
        try {
            GameMessage gameOverMsg = new GameMessage(
                    MessageType.GAME_OVER,
                    "Игра окончена! Ваш счет: " + s.body.size()
            );

            String jsonString = mapper.writeValueAsString(gameOverMsg);

            for (ClientHandler client : clients) {
                if (client.getPlayerId() == s.id) {
                    client.send(jsonString);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Не удалось отправить сообщение GAME_OVER: " + e.getMessage());
        }
    }

    private static void broadcast() {
        try {
            Map<String, Object> state = Map.of("snakes", snakes.values(), "food", food);
            String json = mapper.writeValueAsString(new GameMessage(MessageType.UPDATE, mapper.writeValueAsString(state)));
            for (ClientHandler c : clients) c.send(json);
        } catch (Exception e) {}
    }

    public static void addSnake(int id, String name) {
        String playerName = (name == null || name.isEmpty()) ? "Player_" + id : name;

        Snake newSnake = new Snake(id, playerName, 10, 10);
        snakes.put(id, newSnake);

    }

    public static void setDir(int id, String dir) {
        if (snakes.containsKey(id)) snakes.get(id).direction = dir;
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private int id;
    private ObjectMapper mapper = new ObjectMapper();

    public ClientHandler(Socket s, int id) throws IOException {
        this.socket = s; this.id = id;
        this.out = new PrintWriter(s.getOutputStream(), true);
    }

    public void send(String msg) { out.println(msg); }

    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                GameMessage msg = mapper.readValue(line, GameMessage.class);
                if (msg.type == MessageType.CONNECT) SnakeServer.addSnake(id, msg.playerName);
                if (msg.type == MessageType.COMMAND) SnakeServer.setDir(id, msg.data);
            }
        } catch (IOException e) {}
    }
    public int getPlayerId() {
        return id;
    }
}