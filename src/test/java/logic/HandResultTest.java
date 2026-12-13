package logic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandResultTest {
    @Test
    void testIsPok() {
        HandResult pok9 = new HandResult(HandRank.POK_NINE, 9);
        HandResult pok8 = new HandResult(HandRank.POK_EIGHT, 8);
        HandResult threeOfAKind = new HandResult(HandRank.THREE_OF_A_KIND, 3);
        HandResult normal9 = new HandResult(HandRank.NORMAL, 9);

        assertTrue(pok9.isPok());
        assertTrue(pok8.isPok());
        assertFalse(threeOfAKind.isPok());
        assertFalse(normal9.isPok());
    }

    @Test
    void testCompareToDifferentRanks() {
        HandResult pok8 = new HandResult(HandRank.POK_EIGHT, 8);
        HandResult threeOfAKind = new HandResult(HandRank.THREE_OF_A_KIND, 9);
        HandResult threeYellow = new HandResult(HandRank.THREE_YELLOW, 0);
        HandResult normal9 = new HandResult(HandRank.NORMAL, 9);

        assertTrue(pok8.compareTo(threeOfAKind) > 0);
        assertTrue(threeYellow.compareTo(normal9) > 0);
        assertTrue(normal9.compareTo(threeYellow) < 0);
    }

    @Test
    void testCompareToSameRank() {
        HandResult normal7 = new HandResult(HandRank.NORMAL, 7);
        HandResult normal4 = new HandResult(HandRank.NORMAL, 4);
        HandResult anotherNormal7 = new HandResult(HandRank.NORMAL, 7);

        assertTrue(normal7.compareTo(normal4) > 0);
        assertTrue(normal4.compareTo(normal7) < 0);
        assertEquals(0, normal7.compareTo(anotherNormal7));
    }

    @Test
    void testToStringFormat() {
        HandResult normal5 = new HandResult(HandRank.NORMAL, 5);
        HandResult straight = new HandResult(HandRank.STRAIGHT, 6);

        assertEquals("5 แต้ม", normal5.toString());
        assertEquals("เรียง", straight.toString());
    }
}
