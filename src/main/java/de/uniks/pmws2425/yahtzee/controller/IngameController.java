package de.uniks.pmws2425.yahtzee.controller;

import de.uniks.pmws2425.yahtzee.App;
import de.uniks.pmws2425.yahtzee.service.GameService;
import javafx.scene.Parent;

import java.io.IOException;

public class IngameController implements Controller {
    public IngameController(App app, GameService gameService) {
    }

    @Override
    public String getTitle() {
        return "";
    }

    @Override
    public void init() {

    }

    @Override
    public Parent render() throws IOException {
        return null;
    }

    @Override
    public void destroy() {

    }
}
