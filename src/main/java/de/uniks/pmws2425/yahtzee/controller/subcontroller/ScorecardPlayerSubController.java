package de.uniks.pmws2425.yahtzee.controller.subcontroller;

import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.controller.Controller;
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

public class ScorecardPlayerSubController implements Controller {

    // FXML
    @FXML
    public Label playerNameLabel;
    @FXML
    public Button aces;
    @FXML
    public Button twos;
    @FXML
    public Button threes;
    @FXML
    public Button fours;
    @FXML
    public Button fives;
    @FXML
    public Button sixes;
    @FXML
    public Label totalUp;
    @FXML
    public Label bonusUp;
    @FXML
    public Label totalWholeUp;
    @FXML
    public Button threeKind;
    @FXML
    public Button fourKind;
    @FXML
    public Button fullHouse;
    @FXML
    public Button smallStraight;
    @FXML
    public Button largeStraight;
    @FXML
    public Button yahtzee;
    @FXML
    public Button chance;
    @FXML
    public Label yahtzeeBonus;
    @FXML
    public Label totalLow;
    @FXML
    public Label totalUpLow;
    @FXML
    public Label grandTotal;
    @FXML
    public VBox playerVbox;


    private GameService gameService;
    private List<Player> players;
    private int playerIndex;
    private Player currentPlayer;
    private Parent parent;

    public ScorecardPlayerSubController(GameService gameService, int i, Player currentPlayer) {
        this.gameService = gameService;
        this.players = gameService.getGame().getPlayers();
        this.playerIndex = i;
        this.currentPlayer = currentPlayer;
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

    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void startView() {
        String playerName = players.get(playerIndex).getName();
        playerNameLabel.setText(playerName);
        playerVbox.setId(playerName);
    }

    @FXML
    public void handleClick(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        VBox parentVBox = (VBox) button.getParent();

        int index = parentVBox.getChildren().indexOf(button);

        button.setDisable(true);
    }

    @FXML
    public void handleMouseEnter(MouseEvent mouseEvent) {
        Button button = (Button) mouseEvent.getSource();
        VBox parentVBox = (VBox) button.getParent();

        int index = parentVBox.getChildren().indexOf(button);

        int score = gameService.calcScore(index, currentPlayer);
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
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
