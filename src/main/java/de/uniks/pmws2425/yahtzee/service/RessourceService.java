package de.uniks.pmws2425.yahtzee.service;

import javafx.scene.image.Image;

import java.io.InputStream;

public class RessourceService {
    private static final String DICE_FOLDER = "/de/uniks/pmws2425/yahtzee/dice/";
    private static final String DEFAULT_ICON = "/de/uniks/pmws2425/yahtzee/dice/question.png";

    public static Image loadDie(String die) {
        return loadImage(DICE_FOLDER + die + ".png");
    }

    public static Image loadDieStart(String die) {
        return loadImage(DICE_FOLDER + die + "_start.png");
    }

    private static Image loadImage(String resourcePath) {
        InputStream resourceStream = RessourceService.class.getResourceAsStream(resourcePath);
        if (resourceStream == null) {
            resourceStream = RessourceService.class.getResourceAsStream(RessourceService.DEFAULT_ICON);
        }
        if (resourceStream != null) {
            return new Image(resourceStream);
        } else {
            throw new IllegalArgumentException("Resource not found: " + resourcePath);
        }
    }
}
