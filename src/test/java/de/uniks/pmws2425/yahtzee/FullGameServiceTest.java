package de.uniks.pmws2425.yahtzee;

import de.uniks.pmws2425.yahtzee.model.Dice;
import de.uniks.pmws2425.yahtzee.model.Game;
import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.service.GameService;

import static de.uniks.pmws2425.yahtzee.Board.*;
import static de.uniks.pmws2425.yahtzee.Constants.*;
import static de.uniks.pmws2425.yahtzee.TestConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

//THIS TEST IS JUST FOR ME FOR TESTING EVERYTHING IN GAMESEVICE
public class FullGameServiceTest extends ApplicationTest {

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
    public void testInitialization() {
        Game game = gameService.getGame();
        assertNotNull(game, "Game should be initialized");
        assertEquals("Yahtzee", game.getName(), "Game name must be 'Yahtzee'");
        assertEquals(5, game.getDice().size(), "Game should have 5 dice");
        assertEquals(PLAYER_1, game.getCurrentPlayer().getName(), "Current player must be PLAYER_1");
    }

    @Test
    public void testRoll() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Hold one die so that it isn't re-rolled
        dice.getFirst().setHeld(true);
        int heldValueBefore = dice.getFirst().getValue();
        int initialRollCounter = currentPlayer.getRollCounter();
        gameService.roll(currentPlayer);
        assertEquals(initialRollCounter + 1, currentPlayer.getRollCounter(), "Roll counter should increment by 1 after rolling");
        // The held die should keep its value; others should be in [1,6]
        int heldValueAfter = dice.getFirst().getValue();
        assertEquals(heldValueBefore, heldValueAfter, "Held die must retain its value after roll");
        for (int i = 1; i < dice.size(); i++) {
            int value = dice.get(i).getValue();
            assertTrue(value >= 1 && value <= 6, "Die value must be between 1 and 6");
        }
    }

    @Test
    public void testUpperSectionScoring() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Setting three dice to value 3 for upper section "threes"
        dice.get(0).setValue(3);
        dice.get(1).setValue(3);
        dice.get(2).setValue(3);
        dice.get(3).setValue(4);
        dice.get(4).setValue(5);

        // Simulate filling in all upper section fields to test bonus calculation
        currentPlayer.getUpperSection().setOnes(3);
        currentPlayer.getUpperSection().setTwos(6);
        currentPlayer.getUpperSection().setFours(12);
        currentPlayer.getUpperSection().setFives(15);
        currentPlayer.getUpperSection().setSixes(18);

        int score = gameService.enterScore(3, currentPlayer);
        assertEquals(9, score, "Score for upper section threes should be 9");

        gameService.enterScore(1, currentPlayer);
        assertEquals(BONUS_POINTS, currentPlayer.getUpperSection().getBonus(), "Upper section bonus should be applied correctly");
    }

    @Test
    public void testThreeOfAKind() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Three of a kind: three dice with value 2 and two with other values
        dice.get(0).setValue(2);
        dice.get(1).setValue(2);
        dice.get(2).setValue(2);
        dice.get(3).setValue(4);
        dice.get(4).setValue(5);
        int score = gameService.enterScore(THREEKIND.getValue(), currentPlayer);
        // Expected score is the sum of all dice: 2+2+2+4+5 = 15
        assertEquals(15, score, "Score for three of a kind should be sum of dice values (15)");
    }

    @Test
    public void testFourOfAKind() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Four of a kind: four dice with value 3
        dice.get(0).setValue(3);
        dice.get(1).setValue(3);
        dice.get(2).setValue(3);
        dice.get(3).setValue(3);
        dice.get(4).setValue(5);
        int score = gameService.enterScore(FOURKIND.getValue(), currentPlayer);
        // Expected score is the sum of all dice: 3+3+3+3+5 = 17
        assertEquals(17, score, "Score for four of a kind should be sum of dice values (17)");
    }

    @Test
    public void testFullHouse() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Full house: three dice with 2 and two dice with 3
        dice.get(0).setValue(2);
        dice.get(1).setValue(2);
        dice.get(2).setValue(2);
        dice.get(3).setValue(3);
        dice.get(4).setValue(3);
        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(FULL_HOUSE_POINTS, score, "Score for full house should be FULL_HOUSE_POINTS");
    }

    @Test
    public void testSmallStraight() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Small straight: sequence 1-2-3-4
        dice.get(0).setValue(1);
        dice.get(1).setValue(2);
        dice.get(2).setValue(3);
        dice.get(3).setValue(4);
        dice.get(4).setValue(6);
        int score = gameService.enterScore(SMALLSTRAIGHT.getValue(), currentPlayer);
        assertEquals(SMALL_STRAIGHT_POINTS, score, "Score for small straight should be SMALL_STRAIGHT_POINTS");
    }

    @Test
    public void testLargeStraight() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Large straight: sequence 2-3-4-5-6
        dice.get(0).setValue(2);
        dice.get(1).setValue(3);
        dice.get(2).setValue(4);
        dice.get(3).setValue(5);
        dice.get(4).setValue(6);
        int score = gameService.enterScore(LARGESTRAIGHT.getValue(), currentPlayer);
        assertEquals(LARGE_STRAIGHT_POINTS, score, "Score for large straight should be LARGE_STRAIGHT_POINTS");
    }

    @Test
    public void testYahtzee() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Yahtzee: all dice have the same value
        for (Dice die : dice) {
            die.setValue(4);
        }
        int score = gameService.enterScore(YAHTZEE.getValue(), currentPlayer);
        assertEquals(YAHTZEE_POINTS, score, "Score for yahtzee should be YAHTZEE_POINTS");
    }

    @Test
    public void testChance() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        List<Dice> dice = gameService.getGame().getDice();
        // Chance: any combination; sum of all dice
        dice.get(0).setValue(1);
        dice.get(1).setValue(3);
        dice.get(2).setValue(4);
        dice.get(3).setValue(5);
        dice.get(4).setValue(6);
        int score = gameService.enterScore(CHANCE.getValue(), currentPlayer);
        // Expected sum is 1+3+4+5+6 = 19
        assertEquals(19, score, "Score for chance should be sum of dice values (19)");
    }

    @Test
    public void testNextPlayer() {
        Game game = gameService.getGame();
        Player current = game.getCurrentPlayer();
        gameService.nextPlayer();
        Player next = game.getCurrentPlayer();
        assertNotEquals(current.getName(), next.getName(), "Next player should have a different name than current player");
    }

    @Test
    public void testFindWinner() {
        Player player1 = players.get(0);
        Player player2 = players.get(1);
        player1.setScore(100);
        player2.setScore(80);
        List<Player> winners = gameService.findWinner();
        assertEquals(1, winners.size(), "There should be exactly one winner");
        assertEquals(PLAYER_1, winners.getFirst().getName(), "Winner should be PLAYER_1");
        assertEquals(1, player1.getWins(), "Player1 wins count should be incremented");
        assertEquals(1, player2.getLosses(), "Player2 losses count should be incremented");
    }

    @Test
    public void testYahtzeeBonus() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        // Set the lower section yahtzee field to simulate a previous yahtzee
        currentPlayer.getLowerSection().setYahtzee(YAHTZEE_POINTS);
        setAllDiceToSix();
        gameService.enterScore(6, currentPlayer);
        assertTrue(currentPlayer.getYahtzee_bonus() > 0, "Yahtzee bonus should be greater than 0 after additional yahtzee");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// YAHTZEE EDGE CASES                                                                                           ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /*
    corresponding field x null: nfilled
    corresponding field x filled: filled
    yahtzee field x: (y(x))
     */

    @Test
    public void testYahtzeeEdge_nFilled_y0() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(null);
        currentPlayer.getLowerSection().setYahtzee(0);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(0, score, "Score should be 0 when upper section is not filled and yahtzee score is 0");
    }

    @Test
    public void testYahtzeeEdge_nFilled_yNull() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(null);
        currentPlayer.getLowerSection().setYahtzee(null);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(0, score, "Score should be 0 when upper section is not filled and yahtzee score is null");
    }

    @Test
    public void testYahtzeeEdge_nFilled_yY() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(null);
        currentPlayer.getLowerSection().setYahtzee(YAHTZEE_POINTS);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(0, score, "Score should be 0 when upper section is not filled and yahtzee score is YAHTZEE_POINTS");
    }

    @Test
    public void testYahtzeeEdge_filled_y0() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(18);
        currentPlayer.getLowerSection().setYahtzee(0);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(FULL_HOUSE_POINTS, score, "Score should be FULL_HOUSE_POINTS when upper section is filled and yahtzee score is 0");
    }

    @Test
    public void testYahtzeeEdge_filled_yNull() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(18);
        currentPlayer.getLowerSection().setYahtzee(null);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(0, score, "Score should be 0 when upper section is filled and yahtzee score is null");
    }

    @Test
    public void testYahtzeeEdge_filled_yY() {
        Player currentPlayer = gameService.getGame().getCurrentPlayer();
        setAllDiceToSix();
        currentPlayer.getUpperSection().setSixes(18);
        currentPlayer.getLowerSection().setYahtzee(YAHTZEE_POINTS);

        int score = gameService.enterScore(FULLHOUSE.getValue(), currentPlayer);
        assertEquals(FULL_HOUSE_POINTS, score, "Score should be FULL_HOUSE_POINTS when upper section is filled and yahtzee score is YAHTZEE_POINTS");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void setAllDiceToSix() {
        List<Dice> dice = gameService.getGame().getDice();
        for (Dice die : dice) {
            die.setValue(6);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
