package client;
import shared.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class SnakeClient extends JFrame {
    private GamePanel panel = new GamePanel();
    private PrintWriter out;
    private ObjectMapper mapper = new ObjectMapper();

    public SnakeClient() {
        setSize(615, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        JPanel top = new JPanel();
        JTextField name = new JTextField("Player", 10);
        JButton btn = new JButton("Connect");
        top.add(name); top.add(btn);
        
        add(top, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        btn.addActionListener(e -> {
            connect(name.getText());
            btn.setEnabled(false);
            this.requestFocus();
        });

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                String dir = switch(e.getKeyCode()) {
                    case KeyEvent.VK_UP -> "UP";
                    case KeyEvent.VK_DOWN -> "DOWN";
                    case KeyEvent.VK_LEFT -> "LEFT";
                    case KeyEvent.VK_RIGHT -> "RIGHT";
                    default -> null;
                };
                if (dir != null) send(new GameMessage(MessageType.COMMAND, dir));
            }
        });
        setVisible(true);
    }

    private void connect(String playerName) {
        try {
            Socket s = new Socket("localhost", 12345);
            out = new PrintWriter(s.getOutputStream(), true);


            GameMessage msg = new GameMessage();
            msg.type = MessageType.CONNECT;
            msg.playerName = playerName;
            msg.data = "";


            send(msg);


            new Thread(() -> {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
                    String line;
                    while ((line = in.readLine()) != null) {
                        GameMessage serverMsg = mapper.readValue(line, GameMessage.class);
                        if (serverMsg.type == MessageType.UPDATE) {
                            panel.updateState(mapper.readTree(serverMsg.data));
                            panel.repaint();
                        } else if (serverMsg.type == MessageType.GAME_OVER) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(this, serverMsg.data);
                            });
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Соединение закрыто");
                }
            }).start();

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Не удалось подключиться к серверу");
        }
    }

    private void send(GameMessage m) {
        try { out.println(mapper.writeValueAsString(m)); } catch (Exception e) {}
    }

    public static void main(String[] args) { new SnakeClient(); }
}