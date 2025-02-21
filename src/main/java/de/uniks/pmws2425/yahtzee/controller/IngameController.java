package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.controller.subcontroller.ScorecardPlayerSubController;
import de.uniks.pmws2425.yahtzee.model.Dice;
import de.uniks.pmws2425.yahtzee.model.Game;
import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.*;

import static de.uniks.pmws2425.yahtzee.Constants.*;
import static de.uniks.pmws2425.yahtzee.service.RessourceService.*;

public class IngameController implements Controller {
    // FXML
    @FXML
    public HBox playerInputFields;
    @FXML
    public Label rollCountLabel;
    @FXML
    public Button rollButton;
    @FXML
    public Button leaveButton;
    @FXML
    public ImageView die1;
    @FXML
    public ImageView die2;
    @FXML
    public ImageView die3;
    @FXML
    public ImageView die4;
    @FXML
    public ImageView die5;
    @FXML
    public Label bonusThrLabel;
    @FXML
    public Label bonusPtsLabel;

    // App
    private App app;
    private Parent parent;

    // Services
    private GameService gameService;
    private Game game;

    // help
    private Player currentPlayer;
    private boolean[] heldDice;
    private List<ImageView> diceImages = new ArrayList<>();

    // SubController
    private ScorecardPlayerSubController spsc;
    private List<Controller> subControllers = new ArrayList<>();

    // Listener
    private PropertyChangeListener currentPlayerNextListener;


    public IngameController(App app, GameService gameService) {
        this.app = app;
        this.gameService = gameService;
        this.game = gameService.getGame();
        this.currentPlayer = game.getCurrentPlayer();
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
        createPlayerInputFields();
        startView();

        leaveGameButton();
        rollDiceButton();

        ingameListener();
        return parent;
    }

    @Override
    public void destroy() {
        game.listeners().removePropertyChangeListener(Game.PROPERTY_CURRENT_PLAYER, currentPlayerNextListener);

        subControllers.forEach(Controller::destroy);
        subControllers.clear();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void createPlayerInputFields() throws IOException {
        for (int i = 0; i < gameService.getGame().getPlayers().size(); i++) {
            spsc = new ScorecardPlayerSubController(app, gameService, i, this);
            spsc.init();
            Parent render = spsc.render();
            playerInputFields.getChildren().add(render);
            subControllers.add(spsc);
        }
    }

    private void startView() {
        rollCountLabel.setText(game.getPlayers().getFirst() + " can throw the dice " + MAX_ROLLS + " times");
        diceImages.addAll(List.of(die1, die2, die3, die4, die5));
        heldDice = new boolean[diceImages.size()];
        bonusThrLabel.setText("if total ≥ " + BONUS_THRESHOLD);
        bonusPtsLabel.setText("Bonus: " + BONUS_POINTS);
        markCurrentPlayer();
    }

    public void markCurrentPlayer() {
        for (Node node : playerInputFields.getChildren()) {
            if (node instanceof VBox vbox) {
                if (vbox.getId().equals(currentPlayer.getName())) {
                    vbox.getChildren().getFirst().getStyleClass().add("current-player");
                } else {
                    vbox.getChildren().getFirst().getStyleClass().remove("current-player");
                }
            }
        }
    }

    private void deMarkLastPlayer() {
        Node node = playerInputFields.getChildren().getLast();
        if (node instanceof VBox vbox) {
            vbox.getChildren().getFirst().getStyleClass().remove("current-player");
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Listener                                                                                                     ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void ingameListener() {
        currentPlayerNextListener = this::currentPlayerNextListener;
        game.listeners().addPropertyChangeListener(Game.PROPERTY_CURRENT_PLAYER, currentPlayerNextListener);
    }

    private void currentPlayerNextListener(PropertyChangeEvent propertyChangeEvent) {
        currentPlayer = (Player) propertyChangeEvent.getNewValue();

        helpCounterText(currentPlayer, false);
        heldDice = new boolean[diceImages.size()];
        rollButton.setDisable(false);
        diceImages.forEach(iv -> iv.setDisable(false));
        for (int i = 0; i < game.getDice().size(); i++) {
            Dice dice = game.getDice().get(i);
            dice.setHeld(false);
            setDiceImage(diceImages.get(i), i + 1, dice.isHeld(), -1);
        }
        disableAllButtons();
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

            int rollCounter = currentPlayer.getRollCounter();
            if (rollCounter == 0)  {
               disableAllButtonsExcept(currentPlayer.getName());
            }

            if (rollCounter < MAX_ROLLS) {
                gameService.roll(currentPlayer);
            }

            for (int i = 0; i < game.getDice().size(); i++) {
                if (game.getDice().get(i).isHeld()) {
                    heldDice[i] = true;
                }
            }

            boolean allHeld = game.getDice().stream().allMatch(Dice::isHeld) || rollCounter == MAX_ROLLS - 1;

            if (allHeld) {
                rollButton.setDisable(true);
                diceImages.forEach(iv -> iv.setDisable(true));
                gameService.holdAllDice();
            }

            helpCounterText(currentPlayer, allHeld);

            for (int i = 0; i < game.getDice().size(); i++) {
                Dice dice = game.getDice().get(i);
                int value = dice.getValue();
                boolean held = dice.isHeld();
                ImageView imageView = diceImages.get(i);
                setDiceImage(imageView, value, held, rollCounter);
            }
        });
    }

    @FXML
    public void clickDie(MouseEvent mouseEvent) {
        int rollCounter = currentPlayer.getRollCounter();
        if (rollCounter == MAX_ROLLS || rollCounter == 0) {
            return;
        }

        ImageView imageView = (ImageView) mouseEvent.getSource();
        int index = diceImages.indexOf(imageView);
        if (heldDice[index]) {
            return;
        }

        Dice dice = game.getDice().get(index);
        dice.setHeld(!dice.isHeld());
        setDiceImage(imageView, dice.getValue(), dice.isHeld(), rollCounter);
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void setDiceImage(ImageView imageView, int value, boolean held, int rollCounter) {
        if (rollCounter == -1) { // initial == -1
            imageView.setImage(loadDie("die_" + value, "start"));
            return;
        }

        if (rollCounter == MAX_ROLLS) {
            held = true;
        }

        Image die = held ? loadDie("die_" + value, "held")  : loadDie("die_" + value);
        imageView.setImage(die);
    }

    private void helpCounterText(Player currentPlayer, boolean allHeld) {
        String text;
        int rollCounter = currentPlayer.getRollCounter();

        if (rollCounter == MAX_ROLLS || allHeld) {
            text = currentPlayer.getName() + " choose a category";
        } else {
            int diff = MAX_ROLLS - rollCounter;
            text = currentPlayer + " can throw the dice " + diff + (diff == 1 ? " time" : " times") + " again";
        }
        rollCountLabel.setText(text);
    }

    public void disableAllButtons() {
        for (Node node : playerInputFields.getChildren()) {
            if (node instanceof VBox vbox) {
                for (Node child : vbox.getChildren()) {
                    if (child instanceof Button button) {
                        button.setDisable(true);
                    }
                }
            }
        }
    }

    public void disableAllButtonsExcept(String vboxId) {
        for (Node node : playerInputFields.getChildren()) {
            if (node instanceof VBox vbox) {
                boolean isTargetVBox = vbox.getId().equals(vboxId);

                for (Node child : vbox.getChildren()) {
                    if (child instanceof Button button && button.getText().isEmpty()) {
                        button.setDisable(!isTargetVBox);
                    }
                }
            }
        }
    }

    public void onGameEnd() {
        deMarkLastPlayer();
        app.show(new ResultController(app, gameService, subControllers));
        destroy();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
