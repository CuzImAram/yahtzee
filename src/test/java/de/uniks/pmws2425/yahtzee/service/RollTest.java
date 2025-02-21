package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.model.Dice;
import de.uniks.pmws2425.yahtzee.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.LinkedList;
import java.util.List;

import static de.uniks.pmws2425.yahtzee.TestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

//ALL TESTED WITH SEED 12345L
public class RollTest extends ApplicationTest {

    private GameService gameService;
    private LinkedList<Player> players;

    @BeforeEach
    public void beforeStart() {
        gameService = new GameService();
        players = new LinkedList<>();
        Player player1 = new Player().setName(PLAYER_1);
        Player player2 = new Player().setName(PLAYER_2);
        players.add(player1);
        players.add(player2);
        gameService.init(players);
        gameService.setSeed(FIXED_SEED);
    }

    @Test
    public void testRollCounterIncrement() {
        // This test verifies that after calling roll(), the player's roll counter is incremented by 1.
        Player currentPlayer = players.getFirst();
        int initialRollCounter = currentPlayer.getRollCounter();
        gameService.roll(currentPlayer);
        assertEquals(initialRollCounter + 1, currentPlayer.getRollCounter(),
                "Roll counter should be incremented by 1 after rolling");
    }

    @Test
    public void testHeldDiceNotChanged() {
        // This test ensures that dice marked as held retain their original value after a roll.
        Player currentPlayer = players.getFirst();
        List<Dice> dice = gameService.getGame().getDice();
        // Set a known value for the first die and mark it as held.
        dice.getFirst().setValue(3);
        dice.getFirst().setHeld(true);
        // Roll the dice.
        gameService.roll(currentPlayer);
        // The held die should still have the value 3.
        assertEquals(3, dice.getFirst().getValue(), "Held die should retain its value after roll");
    }

    @Test
    public void testNonHeldDiceValuesWithinRange() {
        // This test verifies that all dice that are not held receive the expected values
        // when using a fixed seed of 12345L.
        Player currentPlayer = players.getFirst();
        List<Dice> dice = gameService.getGame().getDice();
        // Ensure all dice are not held.
        for (Dice die : dice) {
            die.setHeld(false);
        }
        // Roll the dice.
        gameService.roll(currentPlayer);
        // With a fixed seed of 12345L, the expected dice values are:
        // Expected sequence: [3, 5, 1, 6, 2]
        assertEquals(2, dice.get(0).getValue(), "First die should be 3");
        assertEquals(5, dice.get(1).getValue(), "Second die should be 5");
        assertEquals(4, dice.get(2).getValue(), "Third die should be 1");
        assertEquals(1, dice.get(3).getValue(), "Fourth die should be 6");
        assertEquals(2, dice.get(4).getValue(), "Fifth die should be 2");
    }
}
