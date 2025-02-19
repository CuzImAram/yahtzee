package de.uniks.pmws2425.yahtzee.controller.subcontroller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.controller.Controller;
import de.uniks.pmws2425.yahtzee.controller.IngameController;
import de.uniks.pmws2425.yahtzee.controller.ResultController;
import de.uniks.pmws2425.yahtzee.model.Game;
import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static de.uniks.pmws2425.yahtzee.Constants.YAHTZEE_BONUS_POINTS;

public class ScorecardPlayerSubController implements Controller {

    // FXML
    @FXML
    public Label playerNameLabel;
    @FXML
    public VBox playerVbox;
    @FXML
    public Label totalUp;
    @FXML
    public Label bonusUp;
    @FXML
    public Label totalUpSec;
    @FXML
    public Label yahtzeeBonus;
    @FXML
    public Label totalLowSec;
    @FXML
    public Label totalUpSecLow;
    @FXML
    public Label grandTotal;


    private GameService gameService;
    private List<Player> players;
    private int playerIndex;
    private Game game;
    private Parent parent;
    private App app;
    private IngameController ingameController;

    private boolean gameEnded;

    public ScorecardPlayerSubController(App app, GameService gameService, int i, IngameController ingameController) {
        this.app = app;
        this.gameService = gameService;
        this.game = gameService.getGame();
        this.players = game.getPlayers();
        this.playerIndex = i;
        this.ingameController = ingameController;
    }

    @Override
    public String getTitle() {
        return "";
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/subview/ScorecardPlayerView.fxml"));
        fxmlLoader.setControllerFactory(c -> this);
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            System.err.println("Failed to load Setup.fxml");
            throw new RuntimeException(e);
        }
    }

    @Override
    public Parent render() throws IOException {
        startView();
        return parent;
    }

    @Override
    public void destroy() {
        app = null;
        gameService = null;
        parent = null;
        ingameController = null;
        game = null;
        players = null;
        }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void startView() {
        String playerName = players.get(playerIndex).getName();
        playerNameLabel.setText(playerName);
        playerVbox.setId(playerName);
    }

    private void updateViewAfterClick(int index, int score, Button button) {
        button.setText(String.valueOf(score));
        button.setDisable(true);

        if (index <= 6) {
            viewUpperSection(score);
        } else {
            viewLowerSection(score, index);
        }
    }

    private void viewUpperSection(int score) {
        int oldTotalUp = 0;
        if (!totalUp.getText().isEmpty()) {
            oldTotalUp = Integer.parseInt(totalUp.getText());
        }
        totalUp.setText(String.valueOf(oldTotalUp + score));
        Integer bonus = game.getCurrentPlayer().getUpperSection().getBonus();
        int totalUpSecInt = oldTotalUp + score;
        if (bonus != null) {
            bonusUp.setText(String.valueOf(bonus));
            totalUpSecInt += bonus;
        } else if (upperIsFull()) {
            bonusUp.setText("0");
        }
        totalUpSec.setText(String.valueOf(totalUpSecInt));
        totalUpSecLow.setText(String.valueOf(totalUpSecInt));

        viewYahtzeeBonusAndGrandTotal();
    }

    private void viewLowerSection(int score, int index) {
        int oldTotalLowSec = 0;
        if (!totalLowSec.getText().isEmpty()) {
            oldTotalLowSec = Integer.parseInt(totalLowSec.getText());
        }
        totalLowSec.setText(String.valueOf(oldTotalLowSec + score));

        if (!totalUpSec.getText().isEmpty()) {
            totalUpSecLow.setText(totalUpSec.getText());
        }

        viewYahtzeeBonusAndGrandTotal();
    }

    private void viewYahtzeeBonusAndGrandTotal() {
        grandTotal.setText(String.valueOf(game.getCurrentPlayer().getScore()));

        if (game.getCurrentPlayer().getYahtzee_bonus() > 0 || Objects.equals(game.getCurrentPlayer().getLowerSection().getYahtzee(), 0)) {
            yahtzeeBonus.setText(String.valueOf(game.getCurrentPlayer().getYahtzee_bonus() * YAHTZEE_BONUS_POINTS));
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Buttons                                                                                                      ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    @FXML
    public void handleClick(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        VBox parentVBox = (VBox) button.getParent();
        int index = parentVBox.getChildren().indexOf(button);

        int score = gameService.enterScore(index, game.getCurrentPlayer());

        updateViewAfterClick(index, score, button);

        gameEnded = gameService.isSectionFull(game.getCurrentPlayer());

        if(gameEnded && Objects.equals(players.getLast(),game.getCurrentPlayer())) {
            notifyGameEnded();
        }

        gameService.nextPlayer();
    }

    @FXML
    public void handleMouseEnter(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        VBox parentVBox = (VBox) button.getParent();

        int index = parentVBox.getChildren().indexOf(button);

        int score = gameService.calcScore(index);
        button.setText(String.valueOf(score));
    }

    @FXML
    public void handleMouseExit(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        if (!button.isDisabled()) {
            button.setText("");
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private boolean upperIsFull() {
        Player player = game.getCurrentPlayer();
        return player.getUpperSection().getOnes() != null && player.getUpperSection().getTwos() != null &&
                player.getUpperSection().getThrees() != null && player.getUpperSection().getFours() != null &&
                player.getUpperSection().getFives() != null && player.getUpperSection().getSixes() != null;
    }

    private void notifyGameEnded() {
        ingameController.onGameEnd();
    }


    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
