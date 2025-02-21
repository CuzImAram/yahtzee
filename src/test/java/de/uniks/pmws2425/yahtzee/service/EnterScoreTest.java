package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.model.Dice;
import de.uniks.pmws2425.yahtzee.model.LowerSection;
import de.uniks.pmws2425.yahtzee.model.UpperSection;
import de.uniks.pmws2425.yahtzee.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.LinkedList;
import java.util.List;

import static de.uniks.pmws2425.yahtzee.Board.*;
import static de.uniks.pmws2425.yahtzee.Constants.*;
import static de.uniks.pmws2425.yahtzee.TestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

//ALL TESTED WITH SEED 12345L
public class EnterScoreTest extends ApplicationTest {

    private GameService gameService;
    private LinkedList<Player> players;
    private Player currentPlayer;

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
        currentPlayer = players.getFirst();
    }

    @Test
    public void testEnterScoreUpperSection() {
        // This test verifies that for an upper section index (e.g. 3 for "threes"),
        // the score is calculated correctly, the corresponding upper section field is updated,
        // and the player's roll counter is reset.
        List<Dice> dice = gameService.getGame().getDice();
        // Set up dice: two dice with value 3 and others with arbitrary values.
        dice.get(0).setValue(3);
        dice.get(1).setValue(3);
        dice.get(2).setValue(2);
        dice.get(3).setValue(4);
        dice.get(4).setValue(5);
        // Call enterScore for upper section "threes" (index 3).
        int returnedScore = gameService.enterScore(3, currentPlayer);
        // Expected score is 3+3 = 6.
        assertEquals(6, returnedScore, "Returned score for upper section 'threes' should be 6");

        // Verify that the upper section field "threes" is set.
        UpperSection us = currentPlayer.getUpperSection();
        assertEquals(6, us.getThrees(), "Upper section 'threes' should be set to 6");
        // Verify that the roll counter is reset.
        assertEquals(0, currentPlayer.getRollCounter(), "Roll counter should be reset to 0 after entering score");
        // Verify that the overall score is updated (bonus is 0 in this case).
        assertEquals(6, currentPlayer.getScore(), "Player's overall score should be increased by 6");
    }

    @Test
    public void testEnterScoreLowerSectionThreeKind() {
        // This test checks that for a lower section input ("threeKind"),
        // the correct score is calculated and the lower section field is updated.
        List<Dice> dice = gameService.getGame().getDice();
        // Set up dice to form three of a kind: [2,2,2,4,5] yields sum = 15.
        dice.get(0).setValue(2);
        dice.get(1).setValue(2);
        dice.get(2).setValue(2);
        dice.get(3).setValue(4);
        dice.get(4).setValue(5);
        // Use index corresponding to "threeKind".
        int index = THREEKIND.getValue();
        int returnedScore = gameService.enterScore(index, currentPlayer);
        assertEquals(15, returnedScore, "Returned score for 'threeKind' should be 15");

        // Verify that the lower section field "threeKind" is set.
        LowerSection ls = currentPlayer.getLowerSection();
        assertEquals(15, ls.getThreeKind(), "Lower section 'threeKind' should be set to 15");
        // Verify that the roll counter is reset.
        assertEquals(0, currentPlayer.getRollCounter(), "Roll counter should be reset to 0");
        // Verify that the overall score is updated by the score (bonus is 0 for lower section).
        assertEquals(15, currentPlayer.getScore(), "Player's overall score should be increased by 15");
    }

    @Test
    public void testEnterScoreYahtzeeBonus() {
        // This test verifies that when the dice fulfill the Yahtzee condition (all dice the same)
        // and the player's lower section yahtzee field equals YAHTZEE_POINTS, the Yahtzee bonus is applied.
        List<Dice> dice = gameService.getGame().getDice();
        // Set all dice to 4.
        for (Dice die : dice) {
            die.setValue(4);
        }
        // Set the lower section yahtzee field to YAHTZEE_POINTS to meet the bonus condition.
        currentPlayer.getLowerSection().setYahtzee(YAHTZEE_POINTS);
        // Ensure initial yahtzee bonus is 0.
        currentPlayer.setYahtzee_bonus(0);
        // Use index corresponding to "yahtzee".
        int index = YAHTZEE.getValue();
        int returnedScore = gameService.enterScore(index, currentPlayer);
        // calcYahtzee returns YAHTZEE_POINTS if all dice are equal.
        assertEquals(YAHTZEE_POINTS, returnedScore, "Returned score for 'yahtzee' should equal YAHTZEE_POINTS");

        // Verify that the yahtzee bonus was applied.
        assertEquals(1, currentPlayer.getYahtzee_bonus(), "Yahtzee bonus should be incremented to 1");
        // Verify that the player's overall score includes both the score and the bonus points.
        assertEquals(YAHTZEE_POINTS + YAHTZEE_BONUS_POINTS, currentPlayer.getScore(),
                "Player's overall score should include yahtzee bonus points");
    }
}
