package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.model.Player;
import de.uniks.pmws2425.yahtzee.service.GameService;
import de.uniks.pmws2425.yahtzee.service.PersistenceService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.*;

public class SetupController implements Controller {
    // FXML
    @FXML
    public Button twoButton;
    @FXML
    public Button threeButton;
    @FXML
    public Button fourButton;
    @FXML
    public VBox fieldVbox;
    @FXML
    public TextField player1Field;
    @FXML
    public TextField player2Field;
    @FXML
    public TextField player3Field;
    @FXML
    public TextField player4Field;
    @FXML
    public Button startButton;
    @FXML
    public TableView tableView;

    // App
    private App app;
    private Parent parent;

    // Services
    private GameService gameService;
    private PersistenceService persistenceService = new PersistenceService();

    // help
    private int numPlayers = 2;

    public SetupController(App app, GameService gameService) {
        this.app = app;
        this.gameService = gameService;
    }

    @Override
    public String getTitle() {
        return "Yahtzee - Setup";
    }

    @Override
    public void init() {
        final FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("view/SetupView.fxml"));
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
        numPlayersButtons();
        startGameButton();
        updateTableView();

        return parent;
    }

    @Override
    public void destroy() {
        app = null;
        gameService = null;
        persistenceService = null;
        parent = null;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// View                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void startView() {
        player3Field.setVisible(false);
        player4Field.setVisible(false);
        twoButton.getStyleClass().add("number-button");
        threeButton.getStyleClass().add("number-button");
        fourButton.getStyleClass().add("number-button");

        selectNumberButton(twoButton);

    }

    private void updateSetupView() {
        player2Field.setVisible(numPlayers >= 2);
        player3Field.setVisible(numPlayers >= 3);
        player4Field.setVisible(numPlayers >= 4);

        if (numPlayers < 4) {
            player4Field.clear();
        }
        if (numPlayers < 3) {
            player3Field.clear();
        }
    }

    private void updateTableView() {
        List<Player> players = persistenceService.loadPlayers();
        ObservableList<Player> data = FXCollections.observableArrayList(players);
        tableView.setItems(data);

        TableColumn<Player, String> playerColumn = (TableColumn<Player, String>) tableView.getColumns().get(0);
        TableColumn<Player, Integer> highscoreColumn = (TableColumn<Player, Integer>) tableView.getColumns().get(1);
        TableColumn<Player, Integer> winsColumn = (TableColumn<Player, Integer>) tableView.getColumns().get(2);
        TableColumn<Player, Integer> lossesColumn = (TableColumn<Player, Integer>) tableView.getColumns().get(3);

        playerColumn.setCellValueFactory(cellData
                -> new SimpleStringProperty(cellData.getValue().getName()));
        highscoreColumn.setCellValueFactory(cellData
                -> new SimpleIntegerProperty(cellData.getValue().getScore()).asObject());
        winsColumn.setCellValueFactory(cellData
                -> new SimpleIntegerProperty(cellData.getValue().getWins()).asObject());
        lossesColumn.setCellValueFactory(cellData
                -> new SimpleIntegerProperty(cellData.getValue().getLosses()).asObject());

        tableView.getSortOrder().addAll(winsColumn, lossesColumn, highscoreColumn, playerColumn);
        tableView.sort();
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Buttons                                                                                                      ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void numPlayersButtons() {
        twoButton.setOnAction(event -> {
            numPlayers = 2;
            updateSetupView();
            selectNumberButton(twoButton);
        });
        threeButton.setOnAction(event -> {
            numPlayers = 3;
            updateSetupView();
            selectNumberButton(threeButton);
        });
        fourButton.setOnAction(event -> {
            numPlayers = 4;
            updateSetupView();
            selectNumberButton(fourButton);
        });
    }

    private void startGameButton() {
        startButton.setOnAction(event -> {
            startGame();
        });
    }

    public void handleEnter(ActionEvent actionEvent) {
        startGame();
    }

    private void startGame() {
        if (validatePlayerNames()) {
            List<Player> loadedPlayers = persistenceService.loadPlayers();
            List<Player> players = new ArrayList<>();

            players.add(getPlayerFromName(player1Field.getText().trim(), loadedPlayers));
            players.add(getPlayerFromName(player2Field.getText().trim(), loadedPlayers));
            if (numPlayers >= 3) {
                players.add(getPlayerFromName(player3Field.getText().trim(), loadedPlayers));
            }
            if (numPlayers >= 4) {
                players.add(getPlayerFromName(player4Field.getText().trim(), loadedPlayers));
            }

            gameService.init(players);
            app.show(new IngameController(app, gameService));
        }
    }

    private Player getPlayerFromName(String name, List<Player> loadedPlayers) {
        for (Player loadedPlayer : loadedPlayers) {
            if (loadedPlayer.getName().equals(name)) {
                return new Player()
                        .setName(name)
                        .setWins(loadedPlayer.getWins())
                        .setLosses(loadedPlayer.getLosses());
            }
        }
        return new Player().setName(name);
    }


    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private boolean validatePlayerNames() {
        Set<String> playerNames = new HashSet<>();
        Set<String> duplicateNames = new HashSet<>();

        resetTextFieldStyles();

        Map<TextField, String> players = new HashMap<>();
        players.put(player1Field, player1Field.getText().trim());
        players.put(player2Field, player2Field.getText().trim());
        if (numPlayers >= 3) players.put(player3Field, player3Field.getText().trim());
        if (numPlayers >= 4) players.put(player4Field, player4Field.getText().trim());

        boolean isValid = true;

        for (Map.Entry<TextField, String> entry : players.entrySet()) {
            TextField field = entry.getKey();
            String name = entry.getValue();

            if (name.isEmpty()) {
                markInvalid(field);
                isValid = false;
            } else if (!playerNames.add(name)) {
                duplicateNames.add(name);
            }
        }

        for (Map.Entry<TextField, String> entry : players.entrySet()) {
            if (duplicateNames.contains(entry.getValue())) {
                markInvalid(entry.getKey());
                isValid = false;
            }
        }

        return isValid;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// CSS                                                                                                          ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private void selectNumberButton(Button selected) {
        twoButton.getStyleClass().remove("selected");
        threeButton.getStyleClass().remove("selected");
        fourButton.getStyleClass().remove("selected");

        selected.getStyleClass().add("selected");
    }

    private void resetTextFieldStyles() {
        player1Field.getStyleClass().remove("invalid-field");
        player2Field.getStyleClass().remove("invalid-field");
        player3Field.getStyleClass().remove("invalid-field");
        player4Field.getStyleClass().remove("invalid-field");
    }

    private void markInvalid(TextField field) {
        field.getStyleClass().add("invalid-field");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
