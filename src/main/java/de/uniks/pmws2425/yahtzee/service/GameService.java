package de.uniks.pmws2425.yahtzee.service;

import de.uniks.pmws2425.yahtzee.model.*;

import java.util.*;

import static de.uniks.pmws2425.yahtzee.Board.getNameByValue;
import static de.uniks.pmws2425.yahtzee.Constants.*;

public class GameService {
    Game game;

    private static long seed;
    private static Random random;

    public void init(List<Player> players) {
        game = new Game().setName("Yahtzee")
                .setCurrentPlayer(players.getFirst());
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

    public int enterScore(int index, Player player) {
        int score = calcScore(index);

        // Normal Joker rule
        boolean isYahtzeeConditionDice = checkYahtzeeConditionDice(game.getDice());
        Integer yahtzeeInt = game.getCurrentPlayer().getLowerSection().getYahtzee();
        boolean isYahtzeeConditionField = false;
        if (Objects.nonNull(yahtzeeInt)) {
            isYahtzeeConditionField = yahtzeeInt == YAHTZEE_POINTS;
        }

        boolean isYahtzee = isYahtzeeConditionDice && isYahtzeeConditionField;

        if (isYahtzee) {
            game.getCurrentPlayer()
                    .setYahtzee_bonus(game.getCurrentPlayer().getYahtzee_bonus() + 1)
                    .setScore(game.getCurrentPlayer().getScore() + YAHTZEE_BONUS_POINTS);
        }

        int bonus = 0;
        if (index <= 6) {
            bonus = enterUpperSection(index, score, player);
        } else {
            enterLowerSection(index, score, player);
        }

        if (Objects.nonNull(player.getUpperSection().getBonus())) {
            bonus = 0;
        }

        player.setRollCounter(0);
        player.setScore(player.getScore() + score + bonus);

        return score;
    }

    public int calcScore(int index) {
        List<Dice> dice = game.getDice();

        if (index <= 6) {
            return calcUpperSection(index, dice);
        } else {
            return calcLowerSection(index, dice);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Section ENTER                                                                                               ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private int enterUpperSection(int index, int score, Player player) {
        UpperSection upperSection = player.getUpperSection();
        switch (index) {
            case 1 -> upperSection.setOnes(score);
            case 2 -> upperSection.setTwos(score);
            case 3 -> upperSection.setThrees(score);
            case 4 -> upperSection.setFours(score);
            case 5 -> upperSection.setFives(score);
            case 6 -> upperSection.setSixes(score);
        }
        return calcBonusUp(player);
    }

    private void enterLowerSection(int index, int score, Player player) {
        String name = getNameByValue(index);
        LowerSection lowerSection = player.getLowerSection();
        switch (name) {
            case "threeKind" -> lowerSection.setThreeKind(score);
            case "fourKind" -> lowerSection.setFourKind(score);
            case "fullHouse" -> lowerSection.setFullHouse(score);
            case "smallStraight" -> lowerSection.setSmallStraight(score);
            case "largeStraight" -> lowerSection.setLargeStraight(score);
            case "yahtzee" -> lowerSection.setYahtzee(score);
            case "chance" -> lowerSection.setChance(score);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Section CALC                                                                                                 ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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

        boolean isYahtzeeUpperSection = checkUpperSectionFieldFilled(dice);
        boolean isYahtzeeConditionDice = checkYahtzeeConditionDice(dice);
        Integer yahtzeeInt = game.getCurrentPlayer().getLowerSection().getYahtzee();
        boolean isYahtzeeConditionField = Objects.nonNull(yahtzeeInt);

        boolean isYahtzeeUpper = isYahtzeeConditionDice && isYahtzeeUpperSection && isYahtzeeConditionField;

        return switch (name) {
            case "threeKind" -> calcThreeOfAKind(dice);
            case "fourKind" -> calcFourOfAKind(dice);
            case "fullHouse" -> calcFullHouse(dice, isYahtzeeUpper);
            case "smallStraight" -> calcSmallStraight(dice, isYahtzeeUpper);
            case "largeStraight" -> calcLargeStraight(dice, isYahtzeeUpper);
            case "yahtzee" -> calcYahtzee(dice);
            case "chance" -> calcChance(dice);
            default -> 0;
        };
    }

    private int calcBonusUp(Player player) {
        int sum = 0;
        UpperSection upperSection = player.getUpperSection();
        sum += upperSection.getOnes() != null ? upperSection.getOnes() : 0;
        sum += upperSection.getTwos() != null ? upperSection.getTwos() : 0;
        sum += upperSection.getThrees() != null ? upperSection.getThrees() : 0;
        sum += upperSection.getFours() != null ? upperSection.getFours() : 0;
        sum += upperSection.getFives() != null ? upperSection.getFives() : 0;
        sum += upperSection.getSixes() != null ? upperSection.getSixes() : 0;

        if (sum >= BONUS_THRESHOLD) {
            upperSection.setBonus(BONUS_POINTS);
            return BONUS_POINTS;
        }
        return 0;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// SECTION YAHTZEE                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private boolean checkYahtzeeConditionDice(List<Dice> dice) {
        int firstValue = dice.getFirst().getValue();
        for (Dice die : dice) {
            if (die.getValue() != firstValue) {
                return false;
            }
        }
        return true;
    }

    private boolean checkUpperSectionFieldFilled(List<Dice> dice) {
        int value = dice.getFirst().getValue();
        UpperSection upperSection = game.getCurrentPlayer().getUpperSection();

        return switch (value) {
            case 1 -> upperSection.getOnes() != null;
            case 2 -> upperSection.getTwos() != null;
            case 3 -> upperSection.getThrees() != null;
            case 4 -> upperSection.getFours() != null;
            case 5 -> upperSection.getFives() != null;
            case 6 -> upperSection.getSixes() != null;
            default -> false;
        };
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// SECTION CALC SINGLE                                                                                          ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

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

    private int calcFullHouse(List<Dice> dice, boolean isYahtzee) {
        if (isYahtzee) {
            return FULL_HOUSE_POINTS;
        }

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
            return FULL_HOUSE_POINTS;
        }
        return 0;
    }

    private int calcSmallStraight(List<Dice> dice, boolean isYahtzee) {
        if (isYahtzee) {
            return SMALL_STRAIGHT_POINTS;
        }

        boolean[] present = new boolean[7];
        for (Dice die : dice) {
            present[die.getValue()] = true;
        }
        if ((present[1] && present[2] && present[3] && present[4]) ||
                (present[2] && present[3] && present[4] && present[5]) ||
                (present[3] && present[4] && present[5] && present[6])) {
            return SMALL_STRAIGHT_POINTS;
        }
        return 0;
    }

    private int calcLargeStraight(List<Dice> dice, boolean isYahtzee) {
        if (isYahtzee) {
            return LARGE_STRAIGHT_POINTS;
        }

        boolean[] present = new boolean[7];
        for (Dice die : dice) {
            present[die.getValue()] = true;
        }
        if ((present[1] && present[2] && present[3] && present[4] && present[5]) ||
                (present[2] && present[3] && present[4] && present[5] && present[6])) {
            return LARGE_STRAIGHT_POINTS;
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
        return YAHTZEE_POINTS;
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

    public void nextPlayer() {
        game.setCurrentPlayer(game.getCurrentPlayer().getNext());
    }

    public boolean isSectionFull(Player player) {
        return isUpperSectionFull(player.getUpperSection()) && isLowerSectionFull(player.getLowerSection());
    }

    private boolean isUpperSectionFull(UpperSection upperSection) {
        return upperSection.getOnes() != null &&
                upperSection.getTwos() != null &&
                upperSection.getThrees() != null &&
                upperSection.getFours() != null &&
                upperSection.getFives() != null &&
                upperSection.getSixes() != null;
    }

    private boolean isLowerSectionFull(LowerSection lowerSection) {
        return lowerSection.getThreeKind() != null &&
                lowerSection.getFourKind() != null &&
                lowerSection.getFullHouse() != null &&
                lowerSection.getSmallStraight() != null &&
                lowerSection.getLargeStraight() != null &&
                lowerSection.getYahtzee() != null &&
                lowerSection.getChance() != null;
    }

    public List<Player> findWinner() {
        if (game.getPlayers().isEmpty()) {
            return new ArrayList<>();
        }
        
        Player firstPlayer = game.getPlayers().getFirst();
        int maxScore = firstPlayer.getScore();
        for (Player player : game.getPlayers()) {
            if (player.getScore() > maxScore) {
                maxScore = player.getScore();
            }
        }
        
        List<Player> winners = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (player.getScore() == maxScore) {
                winners.add(player);
            }
        }
        
        for (Player player : game.getPlayers()) {
            if (player.getScore() == maxScore) {
                player.setWins(player.getWins() + 1);
            } else {
                player.setLosses(player.getLosses() + 1);
            }
        }

        return winners;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /// Getter // Setter                                                                                             ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public Game getGame() {
        return game;
    }

    public void setSeed(long seed) {
        GameService.seed = seed;
        random = new Random(seed);
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ///                                                                                                              ///
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}
