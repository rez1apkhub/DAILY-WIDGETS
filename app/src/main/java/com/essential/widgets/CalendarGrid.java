package com.essential.widgets;

import java.time.LocalDate;
import java.time.YearMonth;

/** Sunday-first, fixed-width calendar cells. Zero denotes an empty slot. */
final class CalendarGrid {
    static int[] cells(LocalDate date) {
        LocalDate first = date.withDayOfMonth(1);
        int[] days = new int[42];
        int offset = first.getDayOfWeek().getValue() % 7;
        for (int n = 1; n <= first.lengthOfMonth(); n++) days[offset + n - 1] = n;
        return days;
    }
    static int rows(LocalDate date) {
        return (date.withDayOfMonth(1).getDayOfWeek().getValue() % 7 + date.lengthOfMonth() + 6) / 7;
    }
    // A full month always remains; only the date information card is optional.
    static boolean expanded(int width, int height) { return width >= 280 && height >= 140; }
    static YearMonth viewed(YearMonth current,String stored){
        if(stored==null||stored.isEmpty())return current;
        try{YearMonth m=YearMonth.parse(stored);return m.getYear()<1900||m.getYear()>2100?current:m;}catch(RuntimeException e){return current;}
    }
    static YearMonth move(YearMonth current,YearMonth viewed,int direction){
        if(direction==0)return current;
        YearMonth m=viewed.plusMonths(direction<0?-1:1);
        return m.getYear()<1900||m.getYear()>2100?viewed:m;
    }
    static boolean todayCell(LocalDate today,LocalDate cell){return cell!=null&&cell.equals(today);}
    private CalendarGrid() {}
}
