package com.essential.widgets;

import java.time.LocalDate;

/** Monday-first, fixed-width calendar cells. Zero denotes an empty slot. */
final class CalendarGrid {
    static int[] cells(LocalDate date) {
        LocalDate first = date.withDayOfMonth(1);
        int[] days = new int[42];
        int offset = first.getDayOfWeek().getValue() - 1;
        for (int n = 1; n <= first.lengthOfMonth(); n++) days[offset + n - 1] = n;
        return days;
    }
    static int rows(LocalDate date) {
        return (date.withDayOfMonth(1).getDayOfWeek().getValue() - 1 + date.lengthOfMonth() + 6) / 7;
    }
    // A full month always remains; only the date information card is optional.
    static boolean expanded(int width, int height) { return width >= 280 && height >= 140; }
    private CalendarGrid() {}
}
