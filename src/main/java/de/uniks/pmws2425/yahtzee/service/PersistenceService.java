package de.uniks.pmws2425.yahtzee.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.uniks.pmws2425.yahtzee.model.Player;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class PersistenceService {
    private final ObjectMapper objectMapper = new ObjectMapper();
    public static final String DATA_FOLDER = "dataScoreboard";

    public PersistenceService() {
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.activateDefaultTyping(
                objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL
        );

        File folder = new File(DATA_FOLDER);
        if (!folder.exists()) {
            folder.mkdir();
        }
    }

    public void savePlayer(Player player, boolean isWinner) {
        try {
            String playerFileName = player.getName() + ".json";
            File playerFile = new File(DATA_FOLDER, playerFileName);

            int currentWins = 0;
            Map<String, Object> playerData = new HashMap<>();

            int newScore = player.getScore();

            if (playerFile.exists()) {
                JsonNode jsonNode = objectMapper.readTree(playerFile);
                System.out.println(jsonNode);
                JsonNode dataNode = jsonNode;
                if (jsonNode.isArray() && jsonNode.size() >= 2) {
                    dataNode = jsonNode.get(1);
                }
                if (dataNode.has("wins")) {
                    currentWins = dataNode.get("wins").asInt();
                }
                int oldScore = 0;
                if (dataNode.has("score")) {
                    oldScore = dataNode.get("score").asInt();
                }
                playerData.put("name", player.getName());
                playerData.put("score", oldScore + newScore);
            } else {
                playerData.put("name", player.getName());
                playerData.put("score", newScore);
            }

            if (isWinner) {
                currentWins++;
            }
            playerData.put("wins", currentWins);
            objectMapper.writeValue(playerFile, playerData);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void savePlayers(List<Player> players, Player winner) {
        for (Player player : players) {
            boolean isWinner = false;
            if (winner != null) {
                isWinner = player.getName().equals(winner.getName());
            }
            savePlayer(player, isWinner);
        }
    }

    public void deletePlayer(Player player) {
        try {
            String playerFileName = player.getName() + ".json";
            File file = new File(DATA_FOLDER, playerFileName);
            if(file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void copyPlayerFile(String originalplayerName) {
        try {
            String originalFileName = originalplayerName + ".json";
            String copiedFileName = originalplayerName + "_copy.json";

            File originalFile = new File(DATA_FOLDER, originalFileName);
            File copiedFile = new File(DATA_FOLDER, copiedFileName);

            if (!originalFile.exists()) {
                throw new IOException("Original missing: " + originalFile.getAbsolutePath());
            }

            Files.copy(originalFile.toPath(), copiedFile.toPath());
        } catch (IOException e) {
            System.err.println("Copy error: " + e.getMessage());
        }
    }

    public boolean areJsonFilesEqual(String fileName1, String fileName2) {
        try {
            File file1 = new File(DATA_FOLDER, fileName1);
            File file2 = new File(DATA_FOLDER, fileName2);

            if (!file1.exists() || !file2.exists()) {
                throw new IOException("One File is missing: " +
                        file1.getAbsolutePath() + ", " + file2.getAbsolutePath());
            }

            Object json1 = objectMapper.readTree(file1);
            Object json2 = objectMapper.readTree(file2);

            return json1.equals(json2);
        } catch (IOException e) {
            System.err.println("Error comparing files: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> loadPlayerSummaries() {
        List<Map<String, Object>> summaries = new ArrayList<>();
        File folder = new File(DATA_FOLDER);
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                try {
                    JsonNode jsonNode = objectMapper.readTree(file);
                    JsonNode dataNode = jsonNode;
                    if (jsonNode.isArray() && jsonNode.size() >= 2) {
                        dataNode = jsonNode.get(1);
                    }
                    String name = dataNode.has("name") ? dataNode.get("name").asText() : "Unbekannt";
                    int score = dataNode.has("score") ? dataNode.get("score").asInt() : 0;
                    int wins = dataNode.has("wins") ? dataNode.get("wins").asInt() : 0;

                    Map<String, Object> summary = new HashMap<>();
                    summary.put("player", name);
                    summary.put("score", score);
                    summary.put("wins", wins);
                    summaries.add(summary);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return summaries;
    }

}
