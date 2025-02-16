package de.uniks.pmws2425.yahtzee.model;
import java.util.Objects;
import java.beans.PropertyChangeSupport;

public class LowerSection
{
   public static final String PROPERTY_YAHTZEE = "yahtzee";
   public static final String PROPERTY_CHANCE = "chance";
   public static final String PROPERTY_PLAYER = "player";
   public static final String PROPERTY_THREE_KIND = "threeKind";
   public static final String PROPERTY_FOUR_KIND = "fourKind";
   public static final String PROPERTY_FULL_HOUSE = "fullHouse";
   public static final String PROPERTY_SMALL_STRAIGHT = "smallStraight";
   public static final String PROPERTY_LARGE_STRAIGHT = "largeStraight";
   private Integer yahtzee;
   private Integer chance;
   private Player player;
   protected PropertyChangeSupport listeners;
   private Integer threeKind;
   private Integer fourKind;
   private Integer fullHouse;
   private Integer smallStraight;
   private Integer largeStraight;

   public Integer getYahtzee()
   {
      return this.yahtzee;
   }

   public LowerSection setYahtzee(Integer value)
   {
      if (Objects.equals(value, this.yahtzee))
      {
         return this;
      }

      final Integer oldValue = this.yahtzee;
      this.yahtzee = value;
      this.firePropertyChange(PROPERTY_YAHTZEE, oldValue, value);
      return this;
   }

   public Integer getChance()
   {
      return this.chance;
   }

   public LowerSection setChance(Integer value)
   {
      if (Objects.equals(value, this.chance))
      {
         return this;
      }

      final Integer oldValue = this.chance;
      this.chance = value;
      this.firePropertyChange(PROPERTY_CHANCE, oldValue, value);
      return this;
   }

   public Player getPlayer()
   {
      return this.player;
   }

   public LowerSection setPlayer(Player value)
   {
      if (this.player == value)
      {
         return this;
      }

      final Player oldValue = this.player;
      if (this.player != null)
      {
         this.player = null;
         oldValue.setLowerSection(null);
      }
      this.player = value;
      if (value != null)
      {
         value.setLowerSection(this);
      }
      this.firePropertyChange(PROPERTY_PLAYER, oldValue, value);
      return this;
   }

   public Integer getThreeKind()
   {
      return this.threeKind;
   }

   public LowerSection setThreeKind(Integer value)
   {
      if (Objects.equals(value, this.threeKind))
      {
         return this;
      }

      final Integer oldValue = this.threeKind;
      this.threeKind = value;
      this.firePropertyChange(PROPERTY_THREE_KIND, oldValue, value);
      return this;
   }

   public Integer getFourKind()
   {
      return this.fourKind;
   }

   public LowerSection setFourKind(Integer value)
   {
      if (Objects.equals(value, this.fourKind))
      {
         return this;
      }

      final Integer oldValue = this.fourKind;
      this.fourKind = value;
      this.firePropertyChange(PROPERTY_FOUR_KIND, oldValue, value);
      return this;
   }

   public Integer getFullHouse()
   {
      return this.fullHouse;
   }

   public LowerSection setFullHouse(Integer value)
   {
      if (Objects.equals(value, this.fullHouse))
      {
         return this;
      }

      final Integer oldValue = this.fullHouse;
      this.fullHouse = value;
      this.firePropertyChange(PROPERTY_FULL_HOUSE, oldValue, value);
      return this;
   }

   public Integer getSmallStraight()
   {
      return this.smallStraight;
   }

   public LowerSection setSmallStraight(Integer value)
   {
      if (Objects.equals(value, this.smallStraight))
      {
         return this;
      }

      final Integer oldValue = this.smallStraight;
      this.smallStraight = value;
      this.firePropertyChange(PROPERTY_SMALL_STRAIGHT, oldValue, value);
      return this;
   }

   public Integer getLargeStraight()
   {
      return this.largeStraight;
   }

   public LowerSection setLargeStraight(Integer value)
   {
      if (Objects.equals(value, this.largeStraight))
      {
         return this;
      }

      final Integer oldValue = this.largeStraight;
      this.largeStraight = value;
      this.firePropertyChange(PROPERTY_LARGE_STRAIGHT, oldValue, value);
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
