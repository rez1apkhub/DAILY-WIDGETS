package com.essential.widgets;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Offline snapshot of nationwide general and executive holidays; same dates for both calendar and holiday widget. */
final class BangladeshHolidays {
    static final ZoneId ZONE=ZoneId.of("Asia/Dhaka");
    private static final String[] MONTHS={"জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর"};
    private static final String[] WEEK={"সোম","মঙ্গল","বুধ","বৃহস্পতি","শুক্র","শনি","রবি"};
    static final class Holiday {
        final LocalDate date;
        final String name;
        final boolean tentative;
        Holiday(LocalDate date,String name,boolean tentative){this.date=date;this.name=name;this.tentative=tentative;}
    }
    static final class Group {
        final LocalDate start,end;
        final String name;
        final boolean tentative;
        Group(LocalDate start,LocalDate end,String name,boolean tentative){this.start=start;this.end=end;this.name=name;this.tentative=tentative;}
    }
    private static final NavigableMap<LocalDate,Holiday> DATES;
    static {
        TreeMap<LocalDate,Holiday> days=new TreeMap<>();
        // 2026 annual gazette + verified national executive additions. Dates maintained from v1.7.
        add(days,2026,"শবে বরাত",true,"02-04");
        add(days,2026,"জাতীয় নির্বাচন ও গণভোট",false,"02-11","02-12");
        add(days,2026,"শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস",false,"02-21");
        add(days,2026,"শবে কদর",true,"03-17");
        add(days,2026,"ঈদুল ফিতরের ছুটি",true,"03-18","03-19","03-20","03-21","03-22","03-23");
        add(days,2026,"জুমাতুল বিদা",false,"03-20");
        add(days,2026,"স্বাধীনতা ও জাতীয় দিবস",false,"03-26");
        add(days,2026,"বাংলা নববর্ষ",false,"04-14");
        add(days,2026,"মে দিবস",false,"05-01");
        add(days,2026,"বুদ্ধপূর্ণিমা",true,"05-01");
        add(days,2026,"ঈদুল আজহার ছুটি",true,"05-25","05-26","05-27","05-28","05-29","05-30","05-31");
        add(days,2026,"আশুরা",true,"06-26");
        add(days,2026,"জুলাই গণঅভ্যুত্থান দিবস",false,"08-05");
        add(days,2026,"ঈদে মিলাদুন্নবী (সা.)",true,"08-26");
        add(days,2026,"জন্মাষ্টমী",false,"09-04");
        add(days,2026,"দুর্গাপূজা (নবমী)",false,"10-20");
        add(days,2026,"দুর্গাপূজা (বিজয়া দশমী)",false,"10-21");
        add(days,2026,"বিজয় দিবস",false,"12-16");
        add(days,2026,"বড়দিন",false,"12-25");

        // 2027 annual gazette, 13 Nov 2026. Published dates are provisional where marked by the gazette.
        add(days,2027,"শবে বরাত",true,"01-24");
        add(days,2027,"শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস",false,"02-21");
        add(days,2027,"জুমাতুল বিদা",false,"03-05");
        add(days,2027,"শবে কদর",true,"03-07");
        add(days,2027,"ঈদুল ফিতরের ছুটি",true,"03-08","03-09","03-10","03-11","03-12");
        add(days,2027,"স্বাধীনতা ও জাতীয় দিবস",false,"03-26");
        add(days,2027,"বাংলা নববর্ষ",false,"04-14");
        add(days,2027,"মে দিবস",false,"05-01");
        add(days,2027,"ঈদুল আজহার ছুটি",true,"05-15","05-16","05-17","05-18","05-19","05-20");
        add(days,2027,"বুদ্ধপূর্ণিমা",true,"05-20");
        add(days,2027,"আশুরা",true,"06-16");
        add(days,2027,"জুলাই গণঅভ্যুত্থান দিবস",false,"08-05");
        add(days,2027,"ঈদে মিলাদুন্নবী (সা.)",true,"08-15");
        add(days,2027,"জন্মাষ্টমী",false,"08-25");
        add(days,2027,"দুর্গাপূজা (নবমী)",false,"10-09");
        add(days,2027,"দুর্গাপূজা (বিজয়া দশমী)",false,"10-10");
        add(days,2027,"জাতীয় বিপ্লব ও সংহতি দিবস",false,"11-07");
        add(days,2027,"বিজয় দিবস",false,"12-16");
        add(days,2027,"বড়দিন",false,"12-25");
        DATES=Collections.unmodifiableNavigableMap(days);
    }
    private static void add(Map<LocalDate,Holiday> days,int year,String name,boolean tentative,String... monthDays){
        for(String md:monthDays){
            LocalDate date=LocalDate.parse(year+"-"+md);
            Holiday previous=days.get(date);
            days.put(date,new Holiday(date,previous==null?name:previous.name+" · "+name,tentative||(previous!=null&&previous.tentative)));
        }
    }
    static boolean governmentHoliday(LocalDate date){return DATES.containsKey(date);}
    static boolean weekend(LocalDate date){return WeekGrid.holiday(date);}
    static boolean red(LocalDate date){return weekend(date)||governmentHoliday(date);}
    static boolean covered(int year){return year==2026||year==2027;}
    static Holiday next(LocalDate from){
        Map.Entry<LocalDate,Holiday> entry=DATES.ceilingEntry(from);
        // Do not imply that uncovered years before the dataset have a verified next holiday.
        return covered(from.getYear())&&entry!=null?entry.getValue():null;
    }
    static long remaining(LocalDate today,Holiday next){return ChronoUnit.DAYS.between(today,next.date);}
    static List<Holiday> month(YearMonth month){
        return new ArrayList<>(DATES.subMap(month.atDay(1),true,month.atEndOfMonth(),true).values());
    }
    /** Combine only consecutive dates with identical descriptions, keeping overlapping holiday names visible. */
    static List<Group> groups(YearMonth month){
        ArrayList<Group> out=new ArrayList<>();
        for(Holiday item:month(month)){
            Group previous=out.isEmpty()?null:out.get(out.size()-1);
            if(previous!=null&&item.date.equals(previous.end.plusDays(1))&&item.name.equals(previous.name)&&item.tentative==previous.tentative){
                out.set(out.size()-1,new Group(previous.start,item.date,item.name,item.tentative));
            }else out.add(new Group(item.date,item.date,item.name,item.tentative));
        }
        return out;
    }
    static String monthTitle(YearMonth m){return MONTHS[m.getMonthValue()-1]+" "+PrayerTable.digits(Integer.toString(m.getYear()));}
    static String groupDates(Group g){
        String first=PrayerTable.digits(Integer.toString(g.start.getDayOfMonth()));
        if(g.start.equals(g.end))return first+" · "+WEEK[g.start.getDayOfWeek().getValue()-1];
        return first+"–"+PrayerTable.digits(Integer.toString(g.end.getDayOfMonth()));
    }
    private BangladeshHolidays(){}
}
