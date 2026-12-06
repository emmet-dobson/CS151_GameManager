package com.gamemanager.storage;

import com.gamemanager.model.HighScore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Reads and writes the single high_scores.txt file shared by all games.
public class HighScoreStorage {

    public static final int DEFAULT_SCORE = 1000;
    public static final List<String> GAME_NAMES = List.of("Blackjack", "Snake", "Connect Four");
    private final Path file;

    public HighScoreStorage() {
        this.file = Paths.get("data/high_scores.txt");
    }

    public HighScoreStorage(Path file) {
        this.file = file;
    }

    // ---------- Reading/Writing to the file ----------

    public List<HighScore> loadScores() {
        List<HighScore> scores = new ArrayList<>();
        if (!Files.exists(file)) {
            return scores;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (String line : lines) {
                HighScore score = toScore(line);
                if (score != null) {
                    scores.add(score);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file, e);
        }   
        return scores;
    }

    public void saveScores(List<HighScore> scores) {
        List<String> lines = new ArrayList<>();
        for (HighScore score : bestUserScore(scores)) {
            lines.add(toLine(score));
        }
        try {
            Path folder = file.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.write(file, lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }

    // ---------- Set HighScore ----------

    public void setDefaults(String username) {
        List<HighScore> scores = loadScores();
        boolean changed = false;
        for (String game : GAME_NAMES) {
            if (findEntry(scores, username, game) == null) {
                scores.add(new HighScore(username, game, DEFAULT_SCORE));
                changed = true;
            }
        }
        if (changed) {
            saveScores(scores);
        }
    }

    public void submitScore(String username, String gameName, int score) {
        List<HighScore> scores = loadScores();
        scores.add(new HighScore(username, gameName, score));
        saveScores(scores);
    }

    public List<HighScore> getTopScores(String gameName, int count) {
        List<HighScore> forGame = new ArrayList<>();
        for (HighScore entry : bestUserScore(loadScores())) {
            if (entry.getGameName().equals(gameName) 
                    && !(entry.getScore() == DEFAULT_SCORE)) {
                forGame.add(entry);
            }
        }
        sortScores(forGame);
        int end = Math.min(count, forGame.size());
        return new ArrayList<>(forGame.subList(0, end));
    }

    // ---------- Helpers ----------
    private List<HighScore> bestUserScore(List<HighScore> scores) {
        List<HighScore> bestScores = new ArrayList<>();
        for (HighScore score : scores) {
            int index = indexOfEntry(bestScores, score.getUsername(), score.getGameName());
            if (index < 0) {
                bestScores.add(score);
            } else if (isBetter(score, bestScores.get(index))) {
                bestScores.set(index, score);
            }
        }
        return bestScores;
    }

    private boolean isBetter(HighScore score, HighScore current) {
        if (current.getScore() == DEFAULT_SCORE) {
            return true;
        }
        return score.getScore() > current.getScore();
    }

    private HighScore findEntry(List<HighScore> scores, String username, String gameName) {
        int index = indexOfEntry(scores, username, gameName);
        if (index < 0) {
            return null;
        } else {
            return scores.get(index);
        }

    }

    private int indexOfEntry(List<HighScore> scores, String username, String gameName) {
        for (int i = 0; i < scores.size(); i++) {
            HighScore entry = scores.get(i);
            if (entry.getUsername().equalsIgnoreCase(username) 
                    && entry.getGameName().equals(gameName)) {
                return i;
            }
        }
        return -1;
    }

    // Bubble sort to sort scores list
    private void sortScores(List<HighScore> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - 1 - i; j++) {
                if (list.get(j).getScore() < list.get(j + 1).getScore()) {
                    HighScore temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    private String toLine(HighScore score) {
        String line = score.getUsername() + ":" + score.getGameName()
                + ":" + score.getScore();
        if (score.getScore() == DEFAULT_SCORE) {
            line += ": default";
        }
        return line;
    }

    private HighScore toScore(String line) {
        String[] parts = line.split(":");
        if (parts.length != 3 && parts.length != 4) {
            return null;
        }
        try {
            int score = Integer.parseInt(parts[2].trim());
            return new HighScore(parts[0], parts[1], score);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getFilePath() {
        return file.toString();
    }
}
