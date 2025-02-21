package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.TestConstants;
import de.uniks.pmws2425.yahtzee.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.LinkedList;
import java.util.List;

import static de.uniks.pmws2425.yahtzee.TestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

//ALL TESTED WITH SEED 12345L
public class FindWinnerTest extends ApplicationTest {

    private GameService gameService;
    private LinkedList<Player> players;

    @BeforeEach
    public void beforeStart() {
        gameService = new GameService();
        players = new LinkedList<>();
        Player p1 = new Player().setName(PLAYER_1);
        Player p2 = new Player().setName(PLAYER_2);
        players.add(p1);
        players.add(p2);
        gameService.init(players);
        // Set fixed seed for consistency.
        gameService.setSeed(FIXED_SEED);
    }

    @Test
    public void testFindWinnerClearWinner() {
        // This test verifies that with two players, when one has a higher score,
        // findWinner() returns that player as the sole winner and updates win/loss counts.
        players.get(0).setScore(100);
        players.get(1).setScore(80);

        List<Player> winners = gameService.findWinner();

        // Expect exactly one winner: Alex.
        assertEquals(1, winners.size(), "There should be exactly one winner");
        assertEquals(PLAYER_1, winners.getFirst().getName(), "Winner should be " + PLAYER_1);

        // Verify win/loss counts.
        assertEquals(1, players.get(0).getWins(), PLAYER_1 + "'s wins count should be incremented");
        assertEquals(1, players.get(1).getLosses(), PLAYER_2 + "'s losses count should be incremented");
    }

    @Test
    public void testFindWinnerTieScenario() {
        // This test verifies that with two players having equal scores,
        // findWinner() returns both players as winners and increments their win counts, without losses.
        players.get(0).setScore(90); // Alex
        players.get(1).setScore(90); // Bob

        List<Player> winners = gameService.findWinner();

        // Both players should be winners in a tie.
        assertEquals(2, winners.size(), "Both players should be winners in a tie scenario");
        assertTrue(winners.stream().anyMatch(p -> p.getName().equals(PLAYER_1)), PLAYER_1 + " should be a winner");
        assertTrue(winners.stream().anyMatch(p -> p.getName().equals(PLAYER_2)), PLAYER_2 + " should be a winner");

        // In a tie, both should have wins incremented and no losses.
        assertEquals(1, players.get(0).getWins(), PLAYER_1 + "'s wins count should be incremented in a tie scenario");
        assertEquals(1, players.get(1).getWins(), PLAYER_2 + "'s wins count should be incremented in a tie scenario");
        assertEquals(0, players.get(0).getLosses(), PLAYER_1 + "'s losses count should remain 0 in a tie scenario");
        assertEquals(0, players.get(1).getLosses(), PLAYER_2 + "'s losses count should remain 0 in a tie scenario");
    }

    @Test
    public void testFindWinnerFourPlayersTwoWinTwoLose() {
        // This test verifies that with two players winning and two losing
        // (two highest scores and two lowest scores), findWinner() returns the winners and updates win/loss counts.

        Player p1 = new Player().setName(PLAYER_1);
        Player p2 = new Player().setName(PLAYER_2);
        Player p3 = new Player().setName(PLAYER_3);
        Player p4 = new Player().setName(PLAYER_4);
        LinkedList<Player> fourPlayers = new LinkedList<>(List.of(p1, p2, p3, p4));
        gameService.init(fourPlayers);
        gameService.setSeed(FIXED_SEED);

        // Assign scores: Alex and Charlie get the highest score (100); Bob and Diana get lower scores.
        p1.setScore(100);
        p2.setScore(80);
        p3.setScore(100);
        p4.setScore(70);

        List<Player> winners = gameService.findWinner();

        // Expect exactly two winners: Alex and Charlie.
        assertEquals(2, winners.size(), "There should be exactly two winners");
        assertTrue(winners.stream().anyMatch(p -> p.getName().equals(PLAYER_1)), PLAYER_1 + " should be a winner");
        assertTrue(winners.stream().anyMatch(p -> p.getName().equals(PLAYER_3)), PLAYER_3 + " should be a winner");

        // Verify win/loss counts: Winners get wins incremented; losers get losses incremented.
        assertEquals(1, p1.getWins(), PLAYER_1 + "'s wins count should be incremented");
        assertEquals(1, p3.getWins(), PLAYER_3 + "'s wins count should be incremented");
        assertEquals(1, p2.getLosses(), PLAYER_2 + "'s losses count should be incremented");
        assertEquals(1, p4.getLosses(), PLAYER_4 + "'s losses count should be incremented");
    }
}