package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.model.*;
import javafx.scene.control.Button;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameService {
    Game game;
    List<Player> players = new ArrayList<>();
    private static long seed;
    private static Random random;

    public void init(List<Player> players) {
        game = new Game().setName("Yahtzee");
        seed = System.currentTimeMillis();
        random = new Random(seed);

        for (int i = 0; i < 5; i++) {
            game.withDice(new Dice().setValue(i + 1));
        }

        game.withPlayers(players);

        for (int i = 0; i < players.size(); i++) {
            players.get(i).setLowerSection(new LowerSection())
                    .setUpperSection(new UpperSection())
                    .setNext(players.get((i + 1) % players.size()));
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Logic                                                                                                        ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public void roll(Player player) {
        for (Dice dice : game.getDice()) {
            if (!dice.isHeld()) {
                dice.setValue(random.nextInt(6) + 1);
            }
        }
        player.setRollCounter(player.getRollCounter() + 1);
    }

    public int calcScore(int index, Player player) {
        List<Dice> dice = game.getDice();

        return 1;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// help                                                                                                         ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public void holdAllDice() {
        for (Dice dice : game.getDice()) {
            dice.setHeld(true);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Getter                                                                                                       ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public Game getGame() {
        return game;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

}
