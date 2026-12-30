package com.essential.widgets;

import java.time.*;
import java.time.chrono.HijrahDate;
import java.time.temporal.ChronoField;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** The calendar-day timetable and the currently active prayer window. No Android dependencies. */
final class PrayerTable {
    static final String[] NAMES={"ফজর","যোহর","আসর","মাগরিব","এশা"};
    private static final String[] DAYS={"সোমবার","মঙ্গলবার","বুধবার","বৃহস্পতিবার","শুক্রবার","শনিবার","রবিবার"};
    private static final String[] MONTHS={"জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর"};
    private static final String[] SHORT_MONTHS={"জানু","ফেব্রু","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টে","অক্টো","নভে","ডিসে"};
    private static final String[] HIJRI={"মুহাররম","সফর","রবিউল আউয়াল","রবিউস সানি","জমাদিউল আউয়াল","জমাদিউস সানি","রজব","শাবান","রমজান","শাওয়াল","জিলকদ","জিলহজ"};
    static final class Window {
        final Instant start,end;
        Window(Instant start,Instant end){if(!start.isBefore(end))throw new IllegalArgumentException("Prayer window is invalid");this.start=start;this.end=end;}
        boolean contains(Instant t){return !t.isBefore(start)&&t.isBefore(end);}
    }
    final Window[] rows;
    final int current,next;
    final boolean previousIsha,tomorrowNext;
    final Instant transition;
    private PrayerTable(Window[] rows,int current,int next,boolean previousIsha,boolean tomorrowNext,Instant transition){
        this.rows=rows;this.current=current;this.next=next;this.previousIsha=previousIsha;this.tomorrowNext=tomorrowNext;this.transition=transition;
    }
    static Instant at(LocalDate date,int minute,ZoneId zone){return date.atTime(minute/60,minute%60).atZone(zone).toInstant();}
    /** End = sunrise, Asr start, Maghrib start, Isha start, following Fajr respectively. */
    static PrayerTable build(ZonedDateTime now,int[] today,int sunrise,int[] yesterday,int[] tomorrow){
        LocalDate d=now.toLocalDate();ZoneId zone=now.getZone();Instant t=now.toInstant();
        if(today.length!=5||yesterday.length!=5||tomorrow.length!=5||sunrise<=today[0]||sunrise>=today[1])
            throw new IllegalArgumentException("Inconsistent prayer windows");
        Window[] rows=new Window[5];
        int[] ends={sunrise,today[2],today[3],today[4],tomorrow[0]};
        for(int i=0;i<5;i++)rows[i]=new Window(at(d,today[i],zone),at(i==4?d.plusDays(1):d,ends[i],zone));
        int current=-1,next=-1;boolean previous=false;
        // Before today's Fajr, the ongoing Isha is the previous evening's prayer.
        if(t.isBefore(rows[0].start)){
            Window overnight=new Window(at(d.minusDays(1),yesterday[4],zone),rows[0].start);
            if(overnight.contains(t)){rows[4]=overnight;current=4;previous=true;}
        }
        for(int i=0;i<5;i++){
            if(rows[i].contains(t))current=i;
            if(next==-1&&rows[i].start.isAfter(t))next=i;
        }
        boolean tomorrowNext=next<0;
        if(tomorrowNext)next=0;
        Instant transition=d.plusDays(1).atStartOfDay(zone).toInstant();
        for(Window row:rows){
            if(row.start.isAfter(t)&&row.start.isBefore(transition))transition=row.start;
            if(row.end.isAfter(t)&&row.end.isBefore(transition))transition=row.end;
        }
        return new PrayerTable(rows,current,next,previous,tomorrowNext,transition);
    }
    Instant nextStart(){return tomorrowNext?rows[4].end:rows[next].start;}
    static String digits(String s){
        StringBuilder out=new StringBuilder(s.length());
        for(int i=0;i<s.length();i++){char ch=s.charAt(i);out.append(ch>='0'&&ch<='9'?(char)('০'+ch-'0'):ch);}
        return out.toString();
    }
    static String time(Instant instant,ZoneId zone){
        return digits(instant.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT)));
    }
    static String gregorian(LocalDate d,boolean compact){
        return DAYS[d.getDayOfWeek().getValue()-1]+", "+digits(d.getDayOfMonth()+" "+(compact?SHORT_MONTHS:MONTHS)[d.getMonthValue()-1]+" "+d.getYear());
    }
    static String hijri(LocalDate d,int adjustment){
        if(Math.abs((long)adjustment)>2)throw new IllegalArgumentException("Hijri adjustment must be -2 to 2");
        HijrahDate h=HijrahDate.from(d.plusDays(adjustment));
        return digits(h.get(ChronoField.DAY_OF_MONTH)+" "+HIJRI[h.get(ChronoField.MONTH_OF_YEAR)-1]+" "+h.get(ChronoField.YEAR_OF_ERA))+" হিজরি";
    }
}
