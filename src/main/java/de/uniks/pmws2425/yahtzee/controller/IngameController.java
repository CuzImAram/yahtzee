package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.Main;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;

public class IngameController implements Controller {
    private App app;
    private GameService gameService;
    private Parent parent;

    public IngameController(App app, GameService gameService) {
        this.app = app;
        this.gameService = gameService;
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
        return parent;
    }

    @Override
    public void destroy() {

    }
}
