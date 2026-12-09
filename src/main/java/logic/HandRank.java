package logic;

public enum HandRank {
    POK_NINE(7, "ป๊อก 9"),
    POK_EIGHT(6, "ป๊อก 8"),
    THREE_OF_A_KIND(5, "ตอง"),
    STRAIGHT_FLUSH(4, "สเตรทฟลัช"),
    STRAIGHT(3, "เรียง"),
    THREE_YELLOW(2, "เซียน / สามเหลือง"),
    NORMAL(1, "ไพ่ธรรมดา");

    private final int priority;
    private final String displayName;

    HandRank(int priority, String displayName) {
        this.priority = priority;
        this.displayName = displayName;
    }

    public int getPriority() {
        return priority;
    }

    public String getDisplayName() {
        return displayName;
    }
}
