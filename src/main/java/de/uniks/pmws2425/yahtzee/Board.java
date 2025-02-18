package de.uniks.pmws2425.yahtzee;

public enum Board {
    TOTALUP(7, "totalUp"),
    BONUSUP(8, "bonusUp"),
    TOTALWHOLEUP(9, "totalWholeUp"),
    THREEKIND(10, "threeKind"),
    FOURKIND(11, "fourKind"),
    FULLHOUSE(12, "fullHouse"),
    SMALLSTRAIGHT(13, "smallStraight"),
    LARGESTRAIGHT(14, "largeStraight"),
    YAHTZEE(15, "yahtzee"),
    CHANCE(16, "chance"),
    YAHTZEEBONUS(17, "yahtzeeBonus"),
    TOTALLOW(18, "totalLow"),
    TOTALUPLOW(19, "totalUpLow"),
    GRANDTOTAL(20, "grandTotal");

    private final int value;
    private final String name;

    Board(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public static String getNameByValue(int value) {
        for (Board bord : Board.values()) {
            if (bord.getValue() == value) {
                return bord.getName();
            }
        }
        return "Unknown";
    }

}
