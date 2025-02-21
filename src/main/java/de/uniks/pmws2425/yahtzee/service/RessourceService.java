package de.uniks.pmws2425.yahtzee.service;

import javafx.scene.image.Image;

import java.net.URL;

public class RessourceService {
    private static final String DICE_FOLDER = "de/uniks/pmws2425/yahtzee/dice/";
    private static final String DEFAULT_ICON = "de/uniks/pmws2425/yahtzee/dice/question.png";

    public static Image loadDie(String die, String type) {
        return loadImage(DICE_FOLDER + die + "_" + type + ".png");
    }

    public static Image loadDie(String die) {
        return loadImage(DICE_FOLDER + die + ".png");
    }

    public static String getImageUrl(Image image) {
        return image.getUrl();
    }

    private static Image loadImage(String resourcePath) {
        URL resourceUrl = RessourceService.class.getClassLoader().getResource(resourcePath);
        if (resourceUrl == null) {
            resourceUrl = RessourceService.class.getClassLoader().getResource(RessourceService.DEFAULT_ICON);
        }
        if (resourceUrl != null) {
            return new Image(resourceUrl.toExternalForm());
        } else {
            throw new IllegalArgumentException("Resource not found: " + resourcePath);
        }
    }

}
