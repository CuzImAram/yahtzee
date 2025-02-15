package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.controller.subcontroller.ScorecardPlayerSubController;
import de.uniks.pmws2425.yahtzee.model.Game;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class IngameController implements Controller {
    @FXML
    public HBox playerInputFields;
    @FXML
    public Label rollCountLabel;
    @FXML
    public Button rollButton;
    @FXML
    public Button leaveButton;

    private ScorecardPlayerSubController spsc;
    private List<Controller> subControllers = new ArrayList<>();

    private App app;
    private GameService gameService;
    private Game game;
    private Parent parent;

    public IngameController(App app, GameService gameService) {
        this.app = app;
        this.gameService = gameService;
        this.game = gameService.getGame();
    }

    @Override
    public String getTitle() {
        return "Yahtzee - Ingame";
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/IngameView.fxml"));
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
        createPlayerInputFields();

        leaveGameButton();
        rollDiceButton();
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

    private void createPlayerInputFields() throws IOException {
        for (int i = 0; i < gameService.getGame().getPlayers().size(); i++) {
            spsc = new ScorecardPlayerSubController(gameService, i);
            spsc.init();
            Parent render = spsc.render();
            playerInputFields.getChildren().add(render);
            subControllers.add(spsc);
        }
    }

    private void startView() {
        rollCountLabel.setText(game.getPlayers().getFirst() + " can throw the dice 3 times again");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Buttons                                                                                                      ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void leaveGameButton() {
        leaveButton.setOnAction(event -> {
            destroy();
            app.show(new SetupController(app, new GameService()));
        });
    }

    private void rollDiceButton() {
        rollButton.setOnAction(event -> {
        });
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
