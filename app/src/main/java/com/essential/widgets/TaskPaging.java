package com.essential.widgets;

/** Compact visual viewport: a header and one to four fixed-height task slots. */
final class TaskPaging {
    static final int HEADER_DP=48, ROW_DP=32, DIVIDER_DP=1, SLOT_DP=ROW_DP+DIVIDER_DP, MAX_SLOTS=4;
    static final int MIN_CARD_DP=HEADER_DP+SLOT_DP, MAX_CARD_DP=HEADER_DP+MAX_SLOTS*SLOT_DP;
    static final class Viewport {
        final int slots,listSlots,cardHeight;
        final boolean overflow;
        Viewport(int slots,int pending){
            this.slots=slots;this.listSlots=slots;
            cardHeight=HEADER_DP+slots*SLOT_DP;
            overflow=pending>listSlots;
        }
    }
    static int capacity(int availableHeight){
        return Math.max(1,Math.min(MAX_SLOTS,(Math.max(0,availableHeight)-HEADER_DP)/SLOT_DP));
    }
    static Viewport viewport(int availableHeight,int pending){
        pending=Math.max(0,pending);
        int capacity=capacity(availableHeight);
        // Reserve one slot for the empty message; a note never changes the card height.
        int rows=Math.max(1,Math.min(capacity,pending));
        return new Viewport(rows,pending);
    }
    private TaskPaging(){}
}
