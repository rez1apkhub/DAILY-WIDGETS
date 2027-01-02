package com.essential.widgets;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Pure calculations shared by interactive widgets, independent of Android. */
final class LifeLogic {
    static final class Shift {
        final boolean active;final ZonedDateTime start,end,nextBoundary;
        Shift(boolean a,ZonedDateTime s,ZonedDateTime e,ZonedDateTime b){active=a;start=s;end=e;nextBoundary=b;}
    }
    static Shift shift(ZonedDateTime now,LocalTime start,LocalTime end){
        if(start.equals(end))throw new IllegalArgumentException("Start and end must differ");
        LocalDate day=now.toLocalDate();ZoneId zone=now.getZone();
        for(int delta=-1;delta<=1;delta++){
            LocalDate d=day.plusDays(delta);
            ZonedDateTime a=d.atTime(start).atZone(zone),b=(end.isAfter(start)?d:d.plusDays(1)).atTime(end).atZone(zone);
            if(!now.isBefore(a)&&now.isBefore(b))return new Shift(true,a,b,b);
            if(now.isBefore(a))return new Shift(false,a,b,a);
        }
        throw new IllegalStateException("No shift");
    }
    static LocalDate anniversary(MonthDay day,LocalDate from){
        LocalDate value=day.atYear(from.getYear());
        return value.isBefore(from)?day.atYear(from.getYear()+1):value;
    }
    static long remainingDays(LocalDate from,LocalDate to){return ChronoUnit.DAYS.between(from,to);}
    static double bearing(double lat,double lon){
        checkCoordinates(lat,lon);
        double p=Math.toRadians(lat),target=Math.toRadians(21.4225),d=Math.toRadians(39.8262-lon);
        return normalize(Math.toDegrees(Math.atan2(Math.sin(d)*Math.cos(target),Math.cos(p)*Math.sin(target)-Math.sin(p)*Math.cos(target)*Math.cos(d))));
    }
    static double distanceKm(double lat,double lon){
        checkCoordinates(lat,lon);
        double p=Math.toRadians(lat),q=Math.toRadians(21.4225);
        double a=Math.pow(Math.sin((q-p)/2),2)+Math.cos(p)*Math.cos(q)*Math.pow(Math.sin(Math.toRadians(39.8262-lon)/2),2);
        return 6371.0088*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,a))));
    }
    static void checkCoordinates(double lat,double lon){
        if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)throw new IllegalArgumentException("Invalid coordinates");
    }
    static double normalize(double degrees){return (degrees%360+360)%360;}
    static String compass(double degrees){return new String[]{"N","NE","E","SE","S","SW","W","NW"}[(int)Math.round(normalize(degrees)/45)%8];}
    static String duration(long ms){
        long sec=Math.max(0,ms/1000),h=sec/3600,m=(sec%3600)/60;
        return String.format(Locale.ROOT,"%02d:%02d:%02d",h,m,sec%60);
    }
    static String money(double amount){return String.format(Locale.ROOT,"%,.2f",amount);}
    static String size(long bytes){
        double value=Math.max(0,bytes);String[] units={"B","KB","MB","GB","TB"};int i=0;
        while(value>=1024&&i<units.length-1){value/=1024;i++;}
        return String.format(Locale.ROOT,i==0?"%.0f %s":"%.1f %s",value,units[i]);
    }
    /** Next local occurrence; once/daily/Sunday–Thursday. DST follows the zone rules. */
    static ZonedDateTime nextUserAlarm(ZonedDateTime now,int minute,int mode){
        if(minute<0||minute>=1440||mode<0||mode>2)throw new IllegalArgumentException();
        for(int day=0;day<8;day++){
            LocalDate d=now.toLocalDate().plusDays(day);
            if(mode==2&&(d.getDayOfWeek()==DayOfWeek.FRIDAY||d.getDayOfWeek()==DayOfWeek.SATURDAY))continue;
            ZonedDateTime candidate=d.atTime(minute/60,minute%60).atZone(now.getZone());
            if(candidate.isAfter(now))return candidate;
        }
        throw new IllegalStateException("No next alarm");
    }
    static int dayProgress(ZonedDateTime now){
        ZonedDateTime start=now.toLocalDate().atStartOfDay(now.getZone()),end=now.toLocalDate().plusDays(1).atStartOfDay(now.getZone());
        return Math.max(0,Math.min(100,(int)(100*Duration.between(start,now).toMillis()/Math.max(1,Duration.between(start,end).toMillis()))));
    }
    private LifeLogic(){}

    // The legacy timer uses wire ID 3. New alarm slots must never collide with it.
    static final int ALARM_COUNT=5, TIMER_ID=3;
    static int alarmWireId(int slot){if(slot<0||slot>=ALARM_COUNT)throw new IllegalArgumentException("Alarm slot");return slot<TIMER_ID?slot:slot+1;}
    static int alarmSlot(int wire){if(wire<0||wire==TIMER_ID||wire>ALARM_COUNT)return -1;return wire<TIMER_ID?wire:wire-1;}
    static int alarmVisibleRows(int height){return Math.max(1,Math.min(ALARM_COUNT,(height-49)/24));}
    static int alarmPageStart(int storedSlot,int rows){rows=Math.max(1,Math.min(ALARM_COUNT,rows));return Math.floorDiv(Math.max(0,Math.min(ALARM_COUNT-1,storedSlot)),rows)*rows;}
    static int alarmNextPage(int slot,int rows){int next=alarmPageStart(slot,rows)+rows;return next>=ALARM_COUNT?0:next;}

    static final int SNOOZE_BASE=20;
    static int snoozeWireId(int slot){if(slot<0||slot>=ALARM_COUNT)throw new IllegalArgumentException("Alarm slot");return SNOOZE_BASE+slot;}
    static int snoozeSlot(int wire){int slot=wire-SNOOZE_BASE;return slot>=0&&slot<ALARM_COUNT?slot:-1;}
    static long snoozeDue(long now,int minutes){if(minutes<1||minutes>30)throw new IllegalArgumentException("Snooze minutes");return now+minutes*60000L;}
    static float alarmGain(int percent,boolean gradual,long elapsed){
        float cap=Math.max(0,Math.min(100,percent))/100f;
        if(!gradual)return cap;
        float progress=Math.max(0f,Math.min(1f,elapsed/30000f));
        return cap*(.15f+.85f*progress);
    }
}
