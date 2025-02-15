package de.uniks.pmws2425.yahtzee.model;
import java.util.Objects;
import java.beans.PropertyChangeSupport;

public class LowerSection
{
   public static final String PROPERTY_THREE_OF_A_KIND = "three_of_a_kind";
   public static final String PROPERTY_FOUR_OF_A_KIND = "four_of_a_kind";
   public static final String PROPERTY_FULL_HOUSE = "full_house";
   public static final String PROPERTY_SMALL_STRAIGHT = "small_straight";
   public static final String PROPERTY_LARGE_STRAIGHT = "large_straight";
   public static final String PROPERTY_YAHTZEE = "yahtzee";
   public static final String PROPERTY_CHANCE = "chance";
   public static final String PROPERTY_PLAYER = "player";
   private Integer three_of_a_kind;
   private Integer four_of_a_kind;
   private Integer full_house;
   private Integer small_straight;
   private Integer large_straight;
   private Integer yahtzee;
   private Integer chance;
   private Player player;
   protected PropertyChangeSupport listeners;

   public Integer getThree_of_a_kind()
   {
      return this.three_of_a_kind;
   }

   public LowerSection setThree_of_a_kind(Integer value)
   {
      if (Objects.equals(value, this.three_of_a_kind))
      {
         return this;
      }

      final Integer oldValue = this.three_of_a_kind;
      this.three_of_a_kind = value;
      this.firePropertyChange(PROPERTY_THREE_OF_A_KIND, oldValue, value);
      return this;
   }

   public Integer getFour_of_a_kind()
   {
      return this.four_of_a_kind;
   }

   public LowerSection setFour_of_a_kind(Integer value)
   {
      if (Objects.equals(value, this.four_of_a_kind))
      {
         return this;
      }

      final Integer oldValue = this.four_of_a_kind;
      this.four_of_a_kind = value;
      this.firePropertyChange(PROPERTY_FOUR_OF_A_KIND, oldValue, value);
      return this;
   }

   public Integer getFull_house()
   {
      return this.full_house;
   }

   public LowerSection setFull_house(Integer value)
   {
      if (Objects.equals(value, this.full_house))
      {
         return this;
      }

      final Integer oldValue = this.full_house;
      this.full_house = value;
      this.firePropertyChange(PROPERTY_FULL_HOUSE, oldValue, value);
      return this;
   }

   public Integer getSmall_straight()
   {
      return this.small_straight;
   }

   public LowerSection setSmall_straight(Integer value)
   {
      if (Objects.equals(value, this.small_straight))
      {
         return this;
      }

      final Integer oldValue = this.small_straight;
      this.small_straight = value;
      this.firePropertyChange(PROPERTY_SMALL_STRAIGHT, oldValue, value);
      return this;
   }

   public Integer getLarge_straight()
   {
      return this.large_straight;
   }

   public LowerSection setLarge_straight(Integer value)
   {
      if (Objects.equals(value, this.large_straight))
      {
         return this;
      }

      final Integer oldValue = this.large_straight;
      this.large_straight = value;
      this.firePropertyChange(PROPERTY_LARGE_STRAIGHT, oldValue, value);
      return this;
   }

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
