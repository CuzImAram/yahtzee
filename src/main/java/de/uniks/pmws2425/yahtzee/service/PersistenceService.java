package de.uniks.pmws2425.yahtzee.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.uniks.pmws2425.yahtzee.model.Player;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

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

    public void savePlayer(Player player) {
        try {
            String playerFileName = player.getName() + ".json";
            File playerFile = new File(DATA_FOLDER, playerFileName);

            if (playerFile.exists()) {
                Player savedPlayer = objectMapper.readValue(playerFile, Player.class);
                if (player.getScore() > savedPlayer.getScore()) {
                    savedPlayer.setScore(player.getScore());
                }
                savedPlayer.setWins(player.getWins());
                savedPlayer.setLosses(player.getLosses());
                objectMapper.writeValue(playerFile, savedPlayer);
            } else {
                objectMapper.writeValue(playerFile, player);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void savePlayers(List<Player> players) {
        for (Player player : players) {
            savePlayer(player);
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

    public List<Player> loadPlayers() {
        List<Player> players = new ArrayList<>();
        File folder = new File(DATA_FOLDER);
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                try {
                    Player player = objectMapper.readValue(file, Player.class);
                    players.add(player);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return players;
    }
}
