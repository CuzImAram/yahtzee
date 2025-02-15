package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.model.*;

import java.util.ArrayList;
import java.util.List;

public class GameService {
    Game game;
    List<Player> players = new ArrayList<>();
    private static final long seed = System.currentTimeMillis();

    public void init(List<Player> players) {
        game = new Game().setName("Yahtzee");

        //connect dice to game
        for (int i = 0; i < 5; i++) {
            game.withDice(new Dice().setValue(i + 1));
        }

        //connect players to game
        game.withPlayers(players);

        //connect sections to players
        for (Player player : players) {
            player.setLowerSection(new LowerSection())
                    .setUpperSection(new UpperSection());
        }
    }

    public Game getGame() {
        return game;
    }
}
