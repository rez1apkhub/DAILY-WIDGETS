package com.essential.widgets;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Offline solar-time approximation. Local mosque calendars may differ. */
final class PrayerSchedule {
    static final String[] NAMES={"Fajr","Dhuhr","Asr","Maghrib","Isha"};
    static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("h:mm a",Locale.ENGLISH);
    static int[] calculate(LocalDate date,double lat,double lon,ZoneId zone,double fajr,double isha,int factor,int[] adjustments){
        if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>=90||Math.abs(lon)>180||
            !Double.isFinite(fajr)||!Double.isFinite(isha)||fajr<10||fajr>22||isha<10||isha>22||
            (factor!=1&&factor!=2)||adjustments.length!=5)throw new IllegalArgumentException("Invalid calculation settings");
        double[] solar=solar(date,lat,lon,zone);
        double phi=solar[0],decl=solar[1],noon=solar[2];
        double asrAltitude=Math.atan(1/(factor+Math.tan(Math.abs(phi-decl))));
        double[] raw={noon-hour(phi,decl,-fajr),noon+2,noon+hour(phi,decl,Math.toDegrees(asrAltitude)),noon+hour(phi,decl,-.833),noon+hour(phi,decl,-isha)};
        int[] result=new int[5];
        for(int i=0;i<5;i++){
            if(!Double.isFinite(raw[i])||Math.abs((long)adjustments[i])>60)throw new IllegalArgumentException("Unavailable for this date or latitude");
            result[i]=(int)Math.round(raw[i])+adjustments[i];
            if(result[i]<0||result[i]>=1440||(i>0&&result[i]<=result[i-1]))throw new IllegalArgumentException("Prayer times cross midnight or offsets are inconsistent");
        }
        return result;
    }
    private static double[] solar(LocalDate date,double lat,double lon,ZoneId zone){
        double g=2*Math.PI/date.lengthOfYear()*(date.getDayOfYear()-1);
        double eq=229.18*(.000075+.001868*Math.cos(g)-.032077*Math.sin(g)-.014615*Math.cos(2*g)-.040849*Math.sin(2*g));
        double decl=.006918-.399912*Math.cos(g)+.070257*Math.sin(g)-.006758*Math.cos(2*g)+.000907*Math.sin(2*g)-.002697*Math.cos(3*g)+.00148*Math.sin(3*g);
        double phi=Math.toRadians(lat);
        int offset=date.atTime(12,0).atZone(zone).getOffset().getTotalSeconds()/60;
        double noon=720-4*lon-eq+offset;
        return new double[]{phi,decl,noon};
    }
    /** Sunrise, independent from the Fajr start adjustment. */
    static int sunrise(LocalDate date,double lat,double lon,ZoneId zone,int offset){
        if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>=90||Math.abs(lon)>180||Math.abs((long)offset)>60)
            throw new IllegalArgumentException("Invalid sunrise settings");
        double[] solar=solar(date,lat,lon,zone);
        double raw=solar[2]-hour(solar[0],solar[1],-.833);
        if(!Double.isFinite(raw))throw new IllegalArgumentException("Sunrise unavailable");
        int minute=(int)Math.round(raw)+offset;
        if(minute<0||minute>=1440)throw new IllegalArgumentException("Sunrise outside local day");
        return minute;
    }
    static int sunset(LocalDate date,double lat,double lon,ZoneId zone){
        LifeLogic.checkCoordinates(lat,lon);
        double[] solar=solar(date,lat,lon,zone);
        double raw=solar[2]+hour(solar[0],solar[1],-.833);
        if(!Double.isFinite(raw)||raw<0||raw>=1440)throw new IllegalArgumentException("Sunset unavailable");
        return (int)Math.round(raw);
    }
    private static double hour(double phi,double decl,double altitude){
        double cos=(Math.sin(Math.toRadians(altitude))-Math.sin(phi)*Math.sin(decl))/(Math.cos(phi)*Math.cos(decl));
        return 4*Math.toDegrees(Math.acos(cos));
    }
    static String format(int minute,boolean use24){
        LocalTime time=LocalTime.of(minute/60,minute%60);
        return time.format(use24?DateTimeFormatter.ofPattern("HH:mm",Locale.ENGLISH):FORMAT);
    }
    static int next(int[] times,ZonedDateTime at){
        int minute=at.getHour()*60+at.getMinute();
        for(int i=0;i<times.length;i++)if(times[i]>minute)return i;
        return -1;
    }
    static int[] offsets(String value){
        String[] fields=value.split(",",-1);
        if(fields.length!=5)throw new IllegalArgumentException("Enter 5 minute offsets");
        int[] out=new int[5];
        for(int i=0;i<5;i++){out[i]=Integer.parseInt(fields[i].trim());if(Math.abs((long)out[i])>60)throw new IllegalArgumentException("Offsets must be -60 to 60");}
        return out;
    }
}
