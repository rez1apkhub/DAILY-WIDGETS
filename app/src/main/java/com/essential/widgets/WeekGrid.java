package com.essential.widgets;
import java.time.LocalDate;
import java.time.DayOfWeek;
/** A fixed Sunday-to-Saturday week, including month/year rollover. */
final class WeekGrid {
    static LocalDate[] days(LocalDate today){
        LocalDate sunday=today.minusDays(today.getDayOfWeek().getValue()%7);
        LocalDate[] week=new LocalDate[7];
        for(int i=0;i<7;i++)week[i]=sunday.plusDays(i);
        return week;
    }
    static boolean holiday(LocalDate day){
        return day.getDayOfWeek()==DayOfWeek.FRIDAY||day.getDayOfWeek()==DayOfWeek.SATURDAY;
    }
    static boolean expanded(int w,int h){return w>=250 && h>=94;}
    private WeekGrid(){}
}
