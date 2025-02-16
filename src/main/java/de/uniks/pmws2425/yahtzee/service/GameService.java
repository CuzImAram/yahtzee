package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.Bord;
import de.uniks.pmws2425.yahtzee.model.*;
import javafx.scene.control.Button;

import java.util.*;

import static de.uniks.pmws2425.yahtzee.Bord.getNameByValue;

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

        if (index <= 6) {
            return calcUpperSection(index, dice);
        } else {
            return calcLowerSection(index, dice);
        }
    }

    private int calcUpperSection(int index, List<Dice> dice) {
        int sum = 0;
        for (Dice die : dice) {
            if (die.getValue() == index) {
                sum += index;
            }
        }
        return sum;
    }

    private int calcLowerSection(int index, List<Dice> dice) {
        String name = getNameByValue(index);
        return switch (name) {
            case "threeKind" -> calcThreeOfAKind(dice);
            case "fourKind" -> calcFourOfAKind(dice);
            case "fullHouse" -> calcFullHouse(dice);
            case "smallStraight" -> calcSmallStraight(dice);
            case "largeStraight" -> calcLargeStraight(dice);
            case "yahtzee" -> calcYahtzee(dice);
            case "chance" -> calcChance(dice);
            default -> 0;
        };
    }

    private int calcThreeOfAKind(List<Dice> dice) {
        Map<Integer, Integer> counts = countDiceValues(dice);
        int sum = 0;
        for (Dice die : dice) {
            sum += die.getValue();
        }
        for (int count : counts.values()) {
            if (count >= 3) {
                return sum;
            }
        }
        return 0;
    }

    private int calcFourOfAKind(List<Dice> dice) {
        Map<Integer, Integer> counts = countDiceValues(dice);
        int sum = 0;
        for (Dice die : dice) {
            sum += die.getValue();
        }
        for (int count : counts.values()) {
            if (count >= 4) {
                return sum;
            }
        }
        return 0;
    }

    private int calcFullHouse(List<Dice> dice) {
        Map<Integer, Integer> counts = countDiceValues(dice);
        boolean hasThree = false, hasTwo = false;
        for (int count : counts.values()) {
            if (count == 3) {
                hasThree = true;
            } else if (count == 2) {
                hasTwo = true;
            }
        }
        if (hasThree && hasTwo) {
            return 25;
        }
        return 0;
    }

    private int calcSmallStraight(List<Dice> dice) {
        boolean[] present = new boolean[7];
        for (Dice die : dice) {
            present[die.getValue()] = true;
        }
        if ((present[1] && present[2] && present[3] && present[4]) ||
                (present[2] && present[3] && present[4] && present[5]) ||
                (present[3] && present[4] && present[5] && present[6])) {
            return 30;
        }
        return 0;
    }

    private int calcLargeStraight(List<Dice> dice) {
        boolean[] present = new boolean[7];
        for (Dice die : dice) {
            present[die.getValue()] = true;
        }
        if ((present[1] && present[2] && present[3] && present[4] && present[5]) ||
                (present[2] && present[3] && present[4] && present[5] && present[6])) {
            return 40;
        }
        return 0;
    }

    private int calcYahtzee(List<Dice> dice) {
        int firstValue = dice.getFirst().getValue();
        for (Dice die : dice) {
            if (die.getValue() != firstValue) {
                return 0;
            }
        }
        return 50;
    }

    private int calcChance(List<Dice> dice) {
        int sum = 0;
        for (Dice die : dice) {
            sum += die.getValue();
        }
        return sum;
    }

    private Map<Integer, Integer> countDiceValues(List<Dice> dice) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (Dice die : dice) {
            int value = die.getValue();
            counts.put(value, counts.getOrDefault(value, 0) + 1);
        }
        return counts;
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
