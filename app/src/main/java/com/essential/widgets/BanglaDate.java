package com.essential.widgets;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
/** Fixed Bangladesh civil calendar (April 14 new year; leap Falgun). */
final class BanglaDate {
    private static final String[] MONTHS={"বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র"};
    static String format(LocalDate d){
        LocalDate start=LocalDate.of(d.getYear(),4,14);
        if(d.isBefore(start))start=start.minusYears(1);
        int y=start.getYear()-593;
        int n=(int)ChronoUnit.DAYS.between(start,d),m=0;
        int[] days={31,31,31,31,31,31,30,30,30,30,Year.isLeap(start.getYear()+1)?30:29,30};
        while(m<11&&n>=days[m])n-=days[m++];
        return digits(n+1)+" "+MONTHS[m]+" "+digits(y);
    }
    private static String digits(int x){String s=Integer.toString(x);StringBuilder b=new StringBuilder();for(char c:s.toCharArray())b.append((char)('০'+c-'0'));return b.toString();}
}
