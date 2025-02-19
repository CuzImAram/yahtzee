package de.uniks.pmws2425.yahtzee.model;

import org.fulib.builder.ClassModelDecorator;
import org.fulib.builder.ClassModelManager;
import org.fulib.builder.reflect.Link;

import java.util.List;

public class GenModel implements ClassModelDecorator {
    @Override
    public void decorate(ClassModelManager mm) {mm.haveNestedClasses(GenModel.class);}

    class Dice {
        int value;
        boolean held;

        @Link("dice")
        Game game;
    }

    class Game {
        String name;
        Player currentPlayer; //added after task 1: currentPlayer needed for round management

        @Link("game")
        List<Player> players;

        @Link("game")
        List<Dice> dice;
    }

    class Player {
        String name;
        int score;
        int rollCounter;
        int yahtzee_bonus;
        Player next; //added after task 1: next needed for round management
        int wins; //added after task 1: wins needed 2.5
        int losses; //added after task 1: losses needed 2.5

        @Link("players")
        Game game;

        @Link("player")
        UpperSection upperSection;

        @Link("player")
        LowerSection lowerSection;
    }

    class UpperSection {
        Integer ones;
        Integer twos;
        Integer threes;
        Integer fours;
        Integer fives;
        Integer sixes;
        Integer bonus;

        @Link("upperSection")
        Player player;
    }

    class LowerSection {
        Integer threeKind;
        Integer fourKind;
        Integer fullHouse;
        Integer smallStraight;
        Integer largeStraight;
        Integer yahtzee;
        Integer chance;

        @Link("lowerSection")
        Player player;
    }
}

