package de.uniks.pmws2425.yahtzee.model;
import java.beans.PropertyChangeSupport;

public class Dice
{
   public static final String PROPERTY_VALUE = "value";
   public static final String PROPERTY_HELD = "held";
   public static final String PROPERTY_GAME = "game";
   private int value;
   private boolean held;
   private Game game;
   protected PropertyChangeSupport listeners;

   public int getValue()
   {
      return this.value;
   }

   public Dice setValue(int value)
   {
      if (value == this.value)
      {
         return this;
      }

      final int oldValue = this.value;
      this.value = value;
      this.firePropertyChange(PROPERTY_VALUE, oldValue, value);
      return this;
   }

   public boolean isHeld()
   {
      return this.held;
   }

   public Dice setHeld(boolean value)
   {
      if (value == this.held)
      {
         return this;
      }

      final boolean oldValue = this.held;
      this.held = value;
      this.firePropertyChange(PROPERTY_HELD, oldValue, value);
      return this;
   }

   public Game getGame()
   {
      return this.game;
   }

   public Dice setGame(Game value)
   {
      if (this.game == value)
      {
         return this;
      }

      final Game oldValue = this.game;
      if (this.game != null)
      {
         this.game = null;
         oldValue.withoutDice(this);
      }
      this.game = value;
      if (value != null)
      {
         value.withDice(this);
      }
      this.firePropertyChange(PROPERTY_GAME, oldValue, value);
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

   public void removeYou()
   {
      this.setGame(null);
   }
}
