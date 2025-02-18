package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.controller.subcontroller.ScorecardPlayerSubController;
import de.uniks.pmws2425.yahtzee.model.Game;
import de.uniks.pmws2425.yahtzee.model.LowerSection;
import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.model.UpperSection;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static de.uniks.pmws2425.yahtzee.Constants.YAHTZEE_BONUS_POINTS;

public class ResultController implements Controller {

    @FXML
    public HBox playerFields;
    @FXML
    public Button backToStartButton;

    private App app;
    private Parent parent;
    private GameService gameService;
    private List<Controller> subControllers;

    public ResultController(App app, GameService gameService, List<Controller> subControllers) {
        this.app = app;
        this.gameService = gameService;
        this.subControllers = subControllers;
    }

    @Override
    public String getTitle() {
        return "Yahtzee - Result";
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/ResultView.fxml"));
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
       createPlayerFields();
        updateWinner();

        backToStartButton();
        return parent;
    }

    @Override
    public void destroy() {
        subControllers.forEach(Controller::destroy);
        subControllers.clear();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void createPlayerFields() {
        for (Controller cntr : subControllers) {
            try {
                Parent render = cntr.render();
                playerFields.getChildren().add(render);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void updateWinner() {
        Player winner = gameService.findWinner();
        for (Controller cntr : subControllers) {
            if (cntr instanceof ScorecardPlayerSubController) {
                ScorecardPlayerSubController spsc = (ScorecardPlayerSubController) cntr;
                if (spsc.playerNameLabel.getText().equals(winner.getName())) {
                    spsc.grandTotal.setStyle("-fx-background-color: #B6E388;");
                } else {
                    spsc.grandTotal.setStyle("-fx-background-color: #FF7F7F;");
                }
            }
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Buttons                                                                                                      ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void backToStartButton() {
        backToStartButton.setOnAction(e -> app.show(new SetupController(app, gameService)));
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
