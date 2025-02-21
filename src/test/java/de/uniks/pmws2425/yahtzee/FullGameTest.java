package de.uniks.pmws2425.yahtzee;

import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.service.PersistenceService;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.File;
import java.util.List;

import static de.uniks.pmws2425.yahtzee.TestConstants.*;
import static de.uniks.pmws2425.yahtzee.service.RessourceService.*;
import static javafx.scene.input.KeyCode.ENTER;
import static org.junit.jupiter.api.Assertions.*;

public class FullGameTest extends ApplicationTest {

    private App app = new App();
    private Stage stage;
    private PersistenceService persistenceService = new PersistenceService();

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        deleteDataScoreboard();
        ensureFullscreen();
        app.start(stage);
    }

    // A full journey test that simulates the entire game from setup to result view with Bob and Alex.
    // Alex loses with 26 to 86 points against Bob
    // seed: SEE TESTCONSTANS.
    // TEST WORKS WITH ANY SEED (is dynamically calculated)
    @Test
    public void testFullJourney() {
        // --- Setup Phase ---
        clickOn("#twoButton");
        clickOn("#player1Field").write(PLAYER_1);
        clickOn("#player2Field").write(PLAYER_2);
        clickOn("#startButton");

        // Set fixed seed for deterministic dice rolls
        app.getGameService().setSeed(FIXED_SEED);

        ensureFullscreen();
        assertTrue(stage.getTitle().contains("Ingame"), "Stage title must contain 'Ingame'");

        // --- Ingame: Check initial state of dice ---
        diceCheck();

        // --- Simulate Scorecard Turn ---
        simulateTurn();

        // After the turn, the player changes – check that all dice return to their initial state
        checkDiceImagesAllType("start");

        // --- Complete Game Journey ---
        simulateFullGameJourney();

        // --- Result View ---
        ensureFullscreen();
        assertTrue(stage.getTitle().contains("Result"), "Stage title must contain 'Result'");
        checkResultView();

        // Check persistence statistics (winners/losers)
        verifyPersistenceStats();

        // --- Return to Setup View ---
        clickOn("#backToStartButton");
        ensureFullscreen();
        assertTrue(stage.getTitle().contains("Setup"), "Stage title must contain 'Setup'");

        checkTableView();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View Checks                                                                                                  ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void checkResultView() {
        HBox playerFields = lookup("#playerFields").queryAs(HBox.class);
        assertNotNull(playerFields, "Player fields container should exist in the Result view");

        // For each player's scorecard in the Result view:
        for (Node node : playerFields.getChildren()) {
            if (node instanceof VBox scorecard) {
                // Retrieve labels by their fx:id
                Label totalUpLabel = (Label) scorecard.lookup("#totalUp");
                Label bonusUpLabel = (Label) scorecard.lookup("#bonusUp");
                Label totalUpSecLabel = (Label) scorecard.lookup("#totalUpSec");
                Label yahtzeeBonusLabel = (Label) scorecard.lookup("#yahtzeeBonus");
                Label totalLowSecLabel = (Label) scorecard.lookup("#totalLowSec");
                Label totalUpSecLowLabel = (Label) scorecard.lookup("#totalUpSecLow");
                Label grandTotalLabel = (Label) scorecard.lookup("#grandTotal");

                assertNotNull(totalUpLabel, "totalUp label should exist");
                assertNotNull(bonusUpLabel, "bonusUp label should exist");
                assertNotNull(totalUpSecLabel, "totalUpSec label should exist");
                assertNotNull(yahtzeeBonusLabel, "yahtzeeBonus label should exist");
                assertNotNull(totalLowSecLabel, "totalLowSec label should exist");
                assertNotNull(totalUpSecLowLabel, "totalUpSecLow label should exist");
                assertNotNull(grandTotalLabel, "grandTotal label should exist");

                int totalUp = Integer.parseInt(totalUpLabel.getText().trim());
                int bonusUp = Integer.parseInt(bonusUpLabel.getText().trim());
                int totalUpSec = Integer.parseInt(totalUpSecLabel.getText().trim());
                int yahtzeeBonus = Integer.parseInt(yahtzeeBonusLabel.getText().trim());
                int totalLowSec = Integer.parseInt(totalLowSecLabel.getText().trim());
                int totalUpSecLow = Integer.parseInt(totalUpSecLowLabel.getText().trim());
                int grandTotal = Integer.parseInt(grandTotalLabel.getText().trim());

                // Verify that totalUpSec equals totalUp plus bonusUp
                assertEquals(totalUp + bonusUp, totalUpSec,
                        "Total Upper Section should equal Upper Total plus Bonus");
                // Verify that totalUpSecLow equals totalUpSec
                assertEquals(totalUpSec, totalUpSecLow,
                        "Total Upper Section (lower view) should equal Total Upper Section");
                // Verify that grandTotal equals totalUpSecLow plus totalLowSec plus yahtzeeBonus
                assertEquals(totalUpSecLow + totalLowSec + yahtzeeBonus, grandTotal,
                        "Grand Total should equal Total Upper Section (lower view) plus Total Lower Section plus Yahtzee Bonus");
            }
        }
    }

    private void checkTableView() {
        TableView<?> tableView = lookup("#tableView").queryAs(TableView.class);
        List<?> items = tableView.getItems();
        assertFalse(items.isEmpty(), "TableView must not be empty");
        Player firstPlayer = (Player) items.get(0);
        Player secondPlayer = (Player) items.get(1);
        assertTrue(firstPlayer.getWins() >= secondPlayer.getWins(), "The winning player must appear above the loser");
    }

    private void diceCheck() {
        checkDiceImagesAllType("start");

        // Check that the round label contains the current player's name
        Label roundLabel = lookup("#rollCountLabel").queryAs(Label.class);
        assertNotNull(roundLabel, "Round label should exist");
        assertTrue(roundLabel.getText().contains(PLAYER_1), "Round label must contain the current player's name");

        // Sequence: Hold and Roll
        // Click twice on the first die (die1)
        clickOn("#rollButton");
        Image die1ImageBeforeClick = lookup("#die1").queryAs(ImageView.class).getImage();
        clickOn("#die1");
        clickOn("#die1");
        Image die1ImageAfterClick = lookup("#die1").queryAs(ImageView.class).getImage();
        checkDiceImagesURL(die1ImageBeforeClick, die1ImageAfterClick, "After second click on die1, it should not be held");

        // Click on the second die (die2); it should now be held
        clickOn("#die2");
        Image die2BeforeRoll = lookup("#die2").queryAs(ImageView.class).getImage();
        // (The check will occur after the next roll.)

        // Now roll
        clickOn("#rollButton");

        // Check that die2 is now in the held state
        Image die2AfterRoll = lookup("#die2").queryAs(ImageView.class).getImage();
        checkDiceImagesURL(die2BeforeRoll, die2AfterRoll, "Die2 should be held after clicking");

        // Try clicking die2 – it should not change
        clickOn("#die2");
        Image die2AfterClick = lookup("#die2").queryAs(ImageView.class).getImage();
        checkDiceImagesURL(die2BeforeRoll, die2AfterClick, "Die2 should still be held after clicking");

        // Roll again
        clickOn("#rollButton");

        // Verify that all dice are now in the held state
        checkDiceImagesAllType("held");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help: Stage and File Operations                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void ensureFullscreen() {
        interact(() -> {
            if (!stage.isFullScreen()) {
                stage.setFullScreen(true);
            }
        });
        assertTrue(stage.isFullScreen(), "Stage must be in fullscreen mode");
    }

    private void deleteDataScoreboard() {
        File folder = new File(PersistenceService.DATA_FOLDER);
        if (folder.exists()) {
            deleteDirectoryRecursively(folder);
        }
    }

    private void deleteDirectoryRecursively(File directory) {
        if (directory.isDirectory()) {
            for (File file : directory.listFiles()) {
                deleteDirectoryRecursively(file);
            }
        }
        directory.delete();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help: Dice Image Verification                                                                                ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void checkDiceImagesAllType(String type) {
        for (int i = 1; i <= 5; i++) {
            ImageView die = lookup("#die" + i).queryAs(ImageView.class);
            String actualURL = getImageUrl(die.getImage());
            assertNotNull(actualURL, "Die " + i + " should have an URL");
            Image expectedImage = loadDie("die_" + i, type);
            String expectedURL = getImageUrl(expectedImage);

            String actualDir = actualURL.substring(0, actualURL.lastIndexOf('/') + 1);
            String expectedDir = expectedURL.substring(0, expectedURL.lastIndexOf('/') + 1);
            assertEquals(expectedDir, actualDir, "Paths should match for die " + i);

            String actualFile = actualURL.substring(actualURL.lastIndexOf('/') + 1);
            assertTrue(actualFile.contains(type), "File name should contain '" + type + "' for die " + i);
        }
    }

    private void checkDiceImagesURL(Image image1, Image image2, String message) {
        String url1 = getImageUrl(image1);
        String url2 = getImageUrl(image2);
        assertEquals(url1, url2, message);
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help: Persistence and Turn Simulation                                                                        ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void verifyPersistenceStats() {
        List<?> savedPlayers = persistenceService.loadPlayers();
        assertEquals(2, savedPlayers.size(), "There must be 2 players saved");
        Object p1Obj = savedPlayers.stream()
                .filter(p -> ((Player) p).getName().equals(PLAYER_1))
                .findFirst().orElse(null);
        Object p2Obj = savedPlayers.stream()
                .filter(p -> ((Player) p).getName().equals(PLAYER_2))
                .findFirst().orElse(null);
        assertNotNull(p1Obj);
        assertNotNull(p2Obj);
        Player p1 = (Player) p1Obj;
        Player p2 = (Player) p2Obj;
        if (p1.getScore() > p2.getScore()) {
            assertTrue(p1.getWins() >= 1, "Winner must have at least +1 win");
            assertTrue(p2.getLosses() >= 1, "Loser must have at least +1 loss");
        } else if (p2.getScore() > p1.getScore()) {
            assertTrue(p2.getWins() >= 1, "Winner must have at least +1 win");
            assertTrue(p1.getLosses() >= 1, "Loser must have at least +1 loss");
        } else {
            assertEquals(p1.getWins(), p2.getWins(), "Draw: Wins must be equal");
        }
    }

    private void simulateTurn() {
        // Check if the roll button is available and enabled, then simulate pressing ENTER to roll the dice
        if (lookup("#rollButton").tryQuery().isPresent() &&
                !lookup("#rollButton").queryAs(Button.class).isDisabled()) {
            press(ENTER).release(ENTER);
        }

        // Retrieve the label displaying the current round information
        Label roundLabel = lookup("#rollCountLabel").queryAs(Label.class);
        // Extract the current player's name from the round label text
        String currentPlayerName = extractPlayerNameFromLabel(roundLabel.getText());

        // Retrieve the player's scorecard VBox using the player's name as the identifier
        VBox scorecard = lookup("#" + currentPlayerName).queryAs(VBox.class);
        // Find the next score button within the player's scorecard
        Button scoreButton = findNextScoreButton(scorecard);

        // Ensure that a valid score button is found for the current player
        assertNotNull(scoreButton, "Score button must exist for " + currentPlayerName);

        // Move the cursor to the score button
        moveTo(scoreButton);
        // Get the hover text from the score button, which should represent a score value
        String hoverText = scoreButton.getText().trim();

        int expectedScore;
        try {
            // Parse the hover text to get the expected score as an integer
            expectedScore = Integer.parseInt(hoverText);
        } catch (NumberFormatException e) {
            // Fail the test if the hover text is not a valid number
            fail("Hover text is not a valid number: " + hoverText);
            return;
        }

        // Simulate clicking on the score button to submit the score
        clickOn(scoreButton);
        // Verify that the score button now displays the final calculated score
        int finalScore = Integer.parseInt(scoreButton.getText());
        assertEquals(expectedScore, finalScore, "Score button must display the final calculated score");
        VBox parentVBox = (VBox) scoreButton.getParent();
        int index = parentVBox.getChildren().indexOf(scoreButton);
        assertEquals(finalScore, app.getGameService().calcScore(index), "Player's score must be updated");
        // Ensure that the score button is disabled after clicking
        assertTrue(scoreButton.isDisabled(), "Score button must be disabled after clicking");

        // Attempt to click the disabled score button and verify that its text remains unchanged
        clickOn(scoreButton);
        assertEquals(String.valueOf(expectedScore), scoreButton.getText(), "Disabled score button must not change");
    }

    private String extractPlayerNameFromLabel(String text) {
        String[] tokens = text.split(" ");
        return tokens[0];
    }

    private Button findNextScoreButton(VBox scorecard) {
        for (Node node : scorecard.getChildren()) {
            if (node instanceof Button btn) {
                if (!btn.isDisabled() && (btn.getText() == null || btn.getText().trim().isEmpty())) {
                    return btn;
                }
            }
        }
        return null;
    }

    // Simulates the complete game journey (e.g., 26 turns for 2 players)
    private void simulateFullGameJourney() {
        for (int i = 1; i < TOTAL_ROUNDS_2_Player; i++) {
            simulateTurn();
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
