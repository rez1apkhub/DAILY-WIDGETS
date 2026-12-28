package com.essential.widgets;
import java.time.*;
import java.util.*;
public class LogicChecks {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(int y=1900;y<=2100;y++)for(int m=1;m<=12;m++){
            LocalDate d=LocalDate.of(y,m,1);
            int[] cells=CalendarGrid.cells(d);int expected=1;
            for(int n:cells)if(n!=0)check(n==expected++,"Incorrect month cell order");
            check(expected==d.lengthOfMonth()+1,"Missing calendar day");
            check(CalendarGrid.rows(d)>=4&&CalendarGrid.rows(d)<=6,"Week count");
        }
        LocalDate day=LocalDate.of(2026,12,28);
        LocalDate[] week=WeekGrid.days(day);
        check(week[0].equals(day.minusDays(1))&&week[6].equals(LocalDate.of(2027,1,2)),"Week rollover");
        check(WeekGrid.holiday(week[5])&&WeekGrid.holiday(week[6])&&!WeekGrid.holiday(week[0]),"Holiday");
        check(CalendarGrid.expanded(300,160)&&!CalendarGrid.expanded(200,160),"Calendar resize");
        check(WeekGrid.expanded(300,110)&&!WeekGrid.expanded(200,110),"Clock resize");
        check(BanglaDate.format(LocalDate.of(2026,4,14)).equals("১ বৈশাখ ১৪৩৩"),"Bangla New Year");
        ZoneId zone=ZoneId.of("Asia/Dhaka");int[] zero=new int[5];
        for(int n=0;n<365;n++){
            LocalDate d=LocalDate.of(2026,1,1).plusDays(n);
            int[] hanafi=PrayerSchedule.calculate(d,23.8103,90.4125,zone,18,18,2,zero);
            int[] standard=PrayerSchedule.calculate(d,23.8103,90.4125,zone,18,18,1,zero);
            check(hanafi[0]>=220&&hanafi[0]<=350&&hanafi[1]>=660&&hanafi[1]<=780,"Dhaka sanity range");
            check(hanafi[2]>standard[2],"Asr shadow convention");
            int[] changed=PrayerSchedule.calculate(d,23.8103,90.4125,zone,18,18,2,new int[]{1,2,3,4,5});
            for(int i=0;i<5;i++)check(changed[i]==hanafi[i]+i+1,"Offsets");
        }
        int[] sample=PrayerSchedule.calculate(day,23.8103,90.4125,zone,18,18,2,zero);
        check(PrayerSchedule.next(sample,day.atStartOfDay(zone))==0,"Next Fajr");
        check(PrayerSchedule.next(sample,day.atTime(23,59).atZone(zone))==-1,"Next day rollover");
        check(Arrays.equals(PrayerSchedule.offsets("1,0,-2,3,0"),new int[]{1,0,-2,3,0}),"Offsets parser");
        boolean unavailable=false;try{PrayerSchedule.calculate(LocalDate.of(2026,6,21),80,0,ZoneId.of("UTC"),18,18,2,zero);}catch(IllegalArgumentException e){unavailable=true;}
        check(unavailable,"Polar unavailable");
        System.out.println("PASS: 2412 month grids, week rollover, resize, Bangla new year, 365 Dhaka schedules, Asr convention, offsets and polar handling.");
        System.out.println("Sample calculated Dhaka 2026-12-28: "+Arrays.toString(sample)+" minutes after midnight");
    }
}
