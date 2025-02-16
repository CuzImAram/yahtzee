package de.uniks.pmws2425.yahtzee.model;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;
import java.util.Collection;
import java.beans.PropertyChangeSupport;

public class Game
{
   public static final String PROPERTY_NAME = "name";
   public static final String PROPERTY_PLAYERS = "players";
   public static final String PROPERTY_DICE = "dice";
   public static final String PROPERTY_CURRENT_PLAYER = "currentPlayer";
   private String name;
   private List<Player> players;
   private List<Dice> dice;
   protected PropertyChangeSupport listeners;
   private Player currentPlayer;

   public String getName()
   {
      return this.name;
   }

   public Game setName(String value)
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

   public List<Player> getPlayers()
   {
      return this.players != null ? Collections.unmodifiableList(this.players) : Collections.emptyList();
   }

   public Game withPlayers(Player value)
   {
      if (this.players == null)
      {
         this.players = new ArrayList<>();
      }
      if (!this.players.contains(value))
      {
         this.players.add(value);
         value.setGame(this);
         this.firePropertyChange(PROPERTY_PLAYERS, null, value);
      }
      return this;
   }

   public Game withPlayers(Player... value)
   {
      for (final Player item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Game withPlayers(Collection<? extends Player> value)
   {
      for (final Player item : value)
      {
         this.withPlayers(item);
      }
      return this;
   }

   public Game withoutPlayers(Player value)
   {
      if (this.players != null && this.players.remove(value))
      {
         value.setGame(null);
         this.firePropertyChange(PROPERTY_PLAYERS, value, null);
      }
      return this;
   }

   public Game withoutPlayers(Player... value)
   {
      for (final Player item : value)
      {
         this.withoutPlayers(item);
      }
      return this;
   }

   public Game withoutPlayers(Collection<? extends Player> value)
   {
      for (final Player item : value)
      {
         this.withoutPlayers(item);
      }
      return this;
   }

   public List<Dice> getDice()
   {
      return this.dice != null ? Collections.unmodifiableList(this.dice) : Collections.emptyList();
   }

   public Game withDice(Dice value)
   {
      if (this.dice == null)
      {
         this.dice = new ArrayList<>();
      }
      if (!this.dice.contains(value))
      {
         this.dice.add(value);
         value.setGame(this);
         this.firePropertyChange(PROPERTY_DICE, null, value);
      }
      return this;
   }

   public Game withDice(Dice... value)
   {
      for (final Dice item : value)
      {
         this.withDice(item);
      }
      return this;
   }

   public Game withDice(Collection<? extends Dice> value)
   {
      for (final Dice item : value)
      {
         this.withDice(item);
      }
      return this;
   }

   public Game withoutDice(Dice value)
   {
      if (this.dice != null && this.dice.remove(value))
      {
         value.setGame(null);
         this.firePropertyChange(PROPERTY_DICE, value, null);
      }
      return this;
   }

   public Game withoutDice(Dice... value)
   {
      for (final Dice item : value)
      {
         this.withoutDice(item);
      }
      return this;
   }

   public Game withoutDice(Collection<? extends Dice> value)
   {
      for (final Dice item : value)
      {
         this.withoutDice(item);
      }
      return this;
   }

   public Player getCurrentPlayer()
   {
      return this.currentPlayer;
   }

   public Game setCurrentPlayer(Player value)
   {
      if (Objects.equals(value, this.currentPlayer))
      {
         return this;
      }

      final Player oldValue = this.currentPlayer;
      this.currentPlayer = value;
      this.firePropertyChange(PROPERTY_CURRENT_PLAYER, oldValue, value);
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
      this.withoutPlayers(new ArrayList<>(this.getPlayers()));
      this.withoutDice(new ArrayList<>(this.getDice()));
   }
}
