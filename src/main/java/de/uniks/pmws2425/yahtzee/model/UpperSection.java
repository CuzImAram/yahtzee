package de.uniks.pmws2425.yahtzee.model;
import java.util.Objects;
import java.beans.PropertyChangeSupport;

public class UpperSection
{
   public static final String PROPERTY_ONES = "ones";
   public static final String PROPERTY_TWOS = "twos";
   public static final String PROPERTY_THREES = "threes";
   public static final String PROPERTY_FIVES = "fives";
   public static final String PROPERTY_SIXES = "sixes";
   public static final String PROPERTY_BONUS = "bonus";
   public static final String PROPERTY_PLAYER = "player";
   public static final String PROPERTY_FOURS = "fours";
   private Integer ones;
   private Integer twos;
   private Integer threes;
   private Integer fives;
   private Integer sixes;
   private Integer bonus;
   private Player player;
   protected PropertyChangeSupport listeners;
   private Integer fours;

   public Integer getOnes()
   {
      return this.ones;
   }

   public UpperSection setOnes(Integer value)
   {
      if (Objects.equals(value, this.ones))
      {
         return this;
      }

      final Integer oldValue = this.ones;
      this.ones = value;
      this.firePropertyChange(PROPERTY_ONES, oldValue, value);
      return this;
   }

   public Integer getTwos()
   {
      return this.twos;
   }

   public UpperSection setTwos(Integer value)
   {
      if (Objects.equals(value, this.twos))
      {
         return this;
      }

      final Integer oldValue = this.twos;
      this.twos = value;
      this.firePropertyChange(PROPERTY_TWOS, oldValue, value);
      return this;
   }

   public Integer getThrees()
   {
      return this.threes;
   }

   public UpperSection setThrees(Integer value)
   {
      if (Objects.equals(value, this.threes))
      {
         return this;
      }

      final Integer oldValue = this.threes;
      this.threes = value;
      this.firePropertyChange(PROPERTY_THREES, oldValue, value);
      return this;
   }

   public Integer getFives()
   {
      return this.fives;
   }

   public UpperSection setFives(Integer value)
   {
      if (Objects.equals(value, this.fives))
      {
         return this;
      }

      final Integer oldValue = this.fives;
      this.fives = value;
      this.firePropertyChange(PROPERTY_FIVES, oldValue, value);
      return this;
   }

   public Integer getSixes()
   {
      return this.sixes;
   }

   public UpperSection setSixes(Integer value)
   {
      if (Objects.equals(value, this.sixes))
      {
         return this;
      }

      final Integer oldValue = this.sixes;
      this.sixes = value;
      this.firePropertyChange(PROPERTY_SIXES, oldValue, value);
      return this;
   }

   public Integer getBonus()
   {
      return this.bonus;
   }

   public UpperSection setBonus(Integer value)
   {
      if (Objects.equals(value, this.bonus))
      {
         return this;
      }

      final Integer oldValue = this.bonus;
      this.bonus = value;
      this.firePropertyChange(PROPERTY_BONUS, oldValue, value);
      return this;
   }

   public Player getPlayer()
   {
      return this.player;
   }

   public UpperSection setPlayer(Player value)
   {
      if (this.player == value)
      {
         return this;
      }

      final Player oldValue = this.player;
      if (this.player != null)
      {
         this.player = null;
         oldValue.setUpperSection(null);
      }
      this.player = value;
      if (value != null)
      {
         value.setUpperSection(this);
      }
      this.firePropertyChange(PROPERTY_PLAYER, oldValue, value);
      return this;
   }

   public Integer getFours()
   {
      return this.fours;
   }

   public UpperSection setFours(Integer value)
   {
      if (Objects.equals(value, this.fours))
      {
         return this;
      }

      final Integer oldValue = this.fours;
      this.fours = value;
      this.firePropertyChange(PROPERTY_FOURS, oldValue, value);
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
      this.setPlayer(null);
   }
}
