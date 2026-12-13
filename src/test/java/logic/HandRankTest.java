package logic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandRankTest {
    @Test
    void testHandRankPriorityOrder() {
        assertTrue(HandRank.POK_NINE.getPriority() > HandRank.POK_EIGHT.getPriority());
        assertTrue(HandRank.POK_EIGHT.getPriority() > HandRank.THREE_OF_A_KIND.getPriority());
        assertTrue(HandRank.THREE_OF_A_KIND.getPriority() > HandRank.STRAIGHT_FLUSH.getPriority());
        assertTrue(HandRank.STRAIGHT_FLUSH.getPriority() > HandRank.STRAIGHT.getPriority());
        assertTrue(HandRank.STRAIGHT.getPriority() > HandRank.THREE_YELLOW.getPriority());
        assertTrue(HandRank.THREE_YELLOW.getPriority() > HandRank.NORMAL.getPriority());
    }

    @Test
    void testHandRankDisplayNamesAndCount() {
        assertEquals(7, HandRank.values().length);
        assertEquals("ป๊อก 9", HandRank.POK_NINE.getDisplayName());
        assertEquals("ป๊อก 8", HandRank.POK_EIGHT.getDisplayName());
        assertEquals("ตอง", HandRank.THREE_OF_A_KIND.getDisplayName());
        assertEquals("สเตรทฟลัช", HandRank.STRAIGHT_FLUSH.getDisplayName());
        assertEquals("เรียง", HandRank.STRAIGHT.getDisplayName());
        assertEquals("ไพ่หน้า 3 ใบ", HandRank.THREE_YELLOW.getDisplayName());
        assertEquals("ไพ่ธรรมดา", HandRank.NORMAL.getDisplayName());
    }
}
