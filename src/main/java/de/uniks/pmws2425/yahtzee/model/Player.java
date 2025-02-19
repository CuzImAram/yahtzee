package de.uniks.pmws2425.yahtzee.model;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Objects;
import java.beans.PropertyChangeSupport;

public class Player
{
   public static final String PROPERTY_NAME = "name";
   public static final String PROPERTY_SCORE = "score";
   public static final String PROPERTY_YAHTZEE_BONUS = "yahtzee_bonus";
   public static final String PROPERTY_LOWER_SECTION = "lowerSection";
   public static final String PROPERTY_UPPER_SECTION = "upperSection";
   public static final String PROPERTY_GAME = "game";
   public static final String PROPERTY_ROLL_COUNTER = "rollCounter";
   public static final String PROPERTY_NEXT = "next";
   public static final String PROPERTY_WINS = "wins";
   public static final String PROPERTY_LOSSES = "losses";
   private String name;
   private int score;
   @JsonIgnore
   private int yahtzee_bonus;
   @JsonIgnore
   private LowerSection lowerSection;
   @JsonIgnore
   private UpperSection upperSection;
   @JsonIgnore
   private Game game;
   protected PropertyChangeSupport listeners;
   @JsonIgnore
   private int rollCounter;
   @JsonIgnore
   private Player next;
   private int wins;
   private int losses;

   public String getName()
   {
      return this.name;
   }

   public Player setName(String value)
   {
      if (Objects.equals(value, this.name))
      {
         return this;
      }

      final String oldValue = this.name;
      this.name = value;
      this.firePropertyChange(PROPERTY_NAME, oldValue, value);
      return this;
   }

   public int getScore()
   {
      return this.score;
   }

   public Player setScore(int value)
   {
      if (value == this.score)
      {
         return this;
      }

      final int oldValue = this.score;
      this.score = value;
      this.firePropertyChange(PROPERTY_SCORE, oldValue, value);
      return this;
   }

   public int getYahtzee_bonus()
   {
      return this.yahtzee_bonus;
   }

   public Player setYahtzee_bonus(int value)
   {
      if (value == this.yahtzee_bonus)
      {
         return this;
      }

      final int oldValue = this.yahtzee_bonus;
      this.yahtzee_bonus = value;
      this.firePropertyChange(PROPERTY_YAHTZEE_BONUS, oldValue, value);
      return this;
   }

   public LowerSection getLowerSection()
   {
      return this.lowerSection;
   }

   public Player setLowerSection(LowerSection value)
   {
      if (this.lowerSection == value)
      {
         return this;
      }

      final LowerSection oldValue = this.lowerSection;
      if (this.lowerSection != null)
      {
         this.lowerSection = null;
         oldValue.setPlayer(null);
      }
      this.lowerSection = value;
      if (value != null)
      {
         value.setPlayer(this);
      }
      this.firePropertyChange(PROPERTY_LOWER_SECTION, oldValue, value);
      return this;
   }

   public UpperSection getUpperSection()
   {
      return this.upperSection;
   }

   public Player setUpperSection(UpperSection value)
   {
      if (this.upperSection == value)
      {
         return this;
      }

      final UpperSection oldValue = this.upperSection;
      if (this.upperSection != null)
      {
         this.upperSection = null;
         oldValue.setPlayer(null);
      }
      this.upperSection = value;
      if (value != null)
      {
         value.setPlayer(this);
      }
      this.firePropertyChange(PROPERTY_UPPER_SECTION, oldValue, value);
      return this;
   }

   public Game getGame()
   {
      return this.game;
   }

   public Player setGame(Game value)
   {
      if (this.game == value)
      {
         return this;
      }

      final Game oldValue = this.game;
      if (this.game != null)
      {
         this.game = null;
         oldValue.withoutPlayers(this);
      }
      this.game = value;
      if (value != null)
      {
         value.withPlayers(this);
      }
      this.firePropertyChange(PROPERTY_GAME, oldValue, value);
      return this;
   }

   public int getRollCounter()
   {
      return this.rollCounter;
   }

   public Player setRollCounter(int value)
   {
      if (value == this.rollCounter)
      {
         return this;
      }

      final int oldValue = this.rollCounter;
      this.rollCounter = value;
      this.firePropertyChange(PROPERTY_ROLL_COUNTER, oldValue, value);
      return this;
   }

   public Player getNext()
   {
      return this.next;
   }

   public Player setNext(Player value)
   {
      if (Objects.equals(value, this.next))
      {
         return this;
      }

      final Player oldValue = this.next;
      this.next = value;
      this.firePropertyChange(PROPERTY_NEXT, oldValue, value);
      return this;
   }

   public int getWins()
   {
      return this.wins;
   }

   public Player setWins(int value)
   {
      if (value == this.wins)
      {
         return this;
      }

      final int oldValue = this.wins;
      this.wins = value;
      this.firePropertyChange(PROPERTY_WINS, oldValue, value);
      return this;
   }

   public int getLosses()
   {
      return this.losses;
   }

   public Player setLosses(int value)
   {
      if (value == this.losses)
      {
         return this;
      }

      final int oldValue = this.losses;
      this.losses = value;
      this.firePropertyChange(PROPERTY_LOSSES, oldValue, value);
      return this;
   }

   public boolean firePropertyChange(String propertyName, Object oldValue, Object newValue)
   {
      if (this.listeners != null)
      {
         this.listeners.firePropertyChange(propertyName, oldValue, newValue);
         return true;
      }
      return false;
   }

   public PropertyChangeSupport listeners()
   {
      if (this.listeners == null)
      {
         this.listeners = new PropertyChangeSupport(this);
      }
      return this.listeners;
   }

   @Override
   public String toString()
   {
      final StringBuilder result = new StringBuilder();
      result.append(' ').append(this.getName());
      return result.substring(1);
   }

   public void removeYou()
   {
      this.setLowerSection(null);
      this.setUpperSection(null);
      this.setGame(null);
   }
}
