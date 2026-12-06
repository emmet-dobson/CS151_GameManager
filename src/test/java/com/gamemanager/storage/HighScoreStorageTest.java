package com.gamemanager.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.gamemanager.model.HighScore;

class HighScoreStorageTest {

    @TempDir
    Path tempDir;

    private HighScoreStorage storage;

    @BeforeEach
    void setUp() {
        storage = new HighScoreStorage(tempDir.resolve("high_scores.txt"));
    }

    @Test
    void returnsEmptyWhenNoFile() {
        assertTrue(storage.loadScores().isEmpty());
    }

    @Test
    void savingKeepsScores() {
        storage.saveScores(List.of(new HighScore("eric", "Snake", 12)));
        List<HighScore> loaded = storage.loadScores();
        assertEquals(1, loaded.size());
        assertEquals("eric", loaded.get(0).getUsername());
        assertEquals("Snake", loaded.get(0).getGameName());
        assertEquals(12, loaded.get(0).getScore());
    }

    @Test
    void setDefaultsworks() {
        storage.setDefaults("eric");
        List<HighScore> scores = storage.loadScores();
        assertEquals(3, scores.size());
        assertEquals(HighScoreStorage.DEFAULT_SCORE, scores.get(0).getScore());
    }

    @Test
    void firstScoreReplacesDefault() {
        storage.setDefaults("eric");
        storage.submitScore("eric", "Snake", 7);
        List<HighScore> top = storage.getTopScores("Snake", 5);
        assertEquals(1, top.size());
        assertEquals(7, top.get(0).getScore());
    }

    @Test
    void onlyBestScorePerUserIsKept() {
        storage.submitScore("eric", "Snake", 20);
        storage.submitScore("eric", "Snake", 5);
        assertEquals(20, storage.getTopScores("Snake", 5).get(0).getScore());
        storage.submitScore("eric", "Snake", 30);
        assertEquals(1, storage.getTopScores("Snake", 5).size());
        assertEquals(30, storage.getTopScores("Snake", 5).get(0).getScore());
    }

    @Test
    void topScoresAreSorted() {
        storage.submitScore("a", "Snake", 5);
        storage.submitScore("b", "Snake", 30);
        storage.submitScore("c", "Snake", 12);
        List<HighScore> top = storage.getTopScores("Snake", 5);
        assertEquals("b", top.get(0).getUsername());
        assertEquals("c", top.get(1).getUsername());
        assertEquals("a", top.get(2).getUsername());
    }

    @Test
    void topScoresStopsLimit() {
        for (int i = 1; i <= 7; i++) {
            storage.submitScore("user" + i, "Snake", i * 10);
        }
        assertEquals(5, storage.getTopScores("Snake", 5).size());
    }

    @Test
    void topScoresHidesDefaults() {
        storage.setDefaults("eric");
        storage.submitScore("eric", "Blackjack", 1500);
        assertEquals(1, storage.getTopScores("Blackjack", 5).size());
        assertTrue(storage.getTopScores("Snake", 5).isEmpty());
    }
}
