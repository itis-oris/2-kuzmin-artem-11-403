package server;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.util.*;

public class ScoreManager {
    private final File file = new File("highscores.json");
    private final ObjectMapper mapper = new ObjectMapper();
    public synchronized void saveScore(String name, int score) {
        try {
            List<Map<String, Object>> scores = new ArrayList<>();
            

            if (file.exists() && file.length() > 0) {
                scores = mapper.readValue(file, new TypeReference<List<Map<String, Object>>>() {});
            }
            Map<String, Object> newEntry = new HashMap<>();
            newEntry.put("name", name);
            newEntry.put("score", score);
            newEntry.put("date", new Date().toString());
            
            scores.add(newEntry);

            mapper.writerWithDefaultPrettyPrinter().writeValue(file, scores);


        } catch (IOException e) {
            System.err.println("ОШИБКА при сохранении рекорда!");
            e.printStackTrace();
        }
    }
}