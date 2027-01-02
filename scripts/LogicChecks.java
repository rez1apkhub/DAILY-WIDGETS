package com.essential.widgets;
import java.time.*;
import java.util.*;
public class LogicChecks {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args){
        for(int y=1900;y<=2100;y++)for(int m=1;m<=12;m++){
            LocalDate d=LocalDate.of(y,m,1);
            int[] cells=CalendarGrid.cells(d);int expected=1;
            for(int i=0;i<cells.length;i++)if(cells[i]!=0){
                int n=cells[i];
                check(n==expected++,"Incorrect month cell order");
                check(i%7==d.withDayOfMonth(n).getDayOfWeek().getValue()%7,"Sunday-first alignment");
            }
            check(expected==d.lengthOfMonth()+1,"Missing calendar day");
            check(CalendarGrid.rows(d)>=4&&CalendarGrid.rows(d)<=6,"Week count");
        }
        int[] december=CalendarGrid.cells(LocalDate.of(2026,12,29));
        check(december[0]==0&&december[1]==0&&december[2]==1&&december[30]==29,"December Sunday-first");
        check(CalendarGrid.rows(LocalDate.of(2027,1,1))==6,"Six-row January");
        check(CalendarGrid.cells(LocalDate.of(2027,1,1))[5]==1,"Friday column");
        int count26=0,count27=0;
        for(int y=2026;y<=2027;y++)for(LocalDate d=LocalDate.of(y,1,1);d.getYear()==y;d=d.plusDays(1)){
            if(BangladeshHolidays.governmentHoliday(d)){if(y==2026)count26++;else count27++;}
            boolean weekend=d.getDayOfWeek()==DayOfWeek.FRIDAY||d.getDayOfWeek()==DayOfWeek.SATURDAY;
            check(BangladeshHolidays.red(d)==(weekend||BangladeshHolidays.governmentHoliday(d)),"Holiday color policy");
        }
        check(count26==29&&count27==27,"Nationwide holiday snapshot counts");
        for(String date:new String[]{"2026-02-11","2026-02-12","2026-03-18","2026-05-25","2026-12-16","2027-01-24","2027-02-21","2027-03-10","2027-04-14","2027-05-20","2027-11-07","2027-12-16"})
            check(BangladeshHolidays.governmentHoliday(LocalDate.parse(date)),"Missing verified holiday: "+date);
        for(String date:new String[]{"2026-04-13","2027-04-13","2027-01-06","2028-02-21"})
            check(!BangladeshHolidays.governmentHoliday(LocalDate.parse(date)),"Regional, optional or unpublished date: "+date);
        check(BangladeshHolidays.red(LocalDate.of(2027,1,1)),"Friday red");
        check(BangladeshHolidays.red(LocalDate.of(2027,1,2)),"Saturday red");
        check(!BangladeshHolidays.red(LocalDate.of(2027,1,3)),"Ordinary Sunday white");
        System.out.println("PASS: Sunday-first month grid, 56 government holiday dates, holiday exclusions and weekend color.");
        LocalDate holidayToday=LocalDate.of(2026,12,29);
        BangladeshHolidays.Holiday nextHoliday=BangladeshHolidays.next(holidayToday);
        check(nextHoliday.date.equals(LocalDate.of(2027,1,24))&&nextHoliday.name.equals("শবে বরাত"),"Next holiday screenshot");
        check(BangladeshHolidays.remaining(holidayToday,nextHoliday)==26,"26 days remaining");
        check(BangladeshHolidays.remaining(nextHoliday.date,BangladeshHolidays.next(nextHoliday.date))==0,"Today holiday shown");
        check(BangladeshHolidays.month(YearMonth.of(2026,12)).size()==2,"Full December list includes elapsed holidays");
        check(BangladeshHolidays.month(YearMonth.of(2027,3)).size()==8,"March holiday dates");
        check(BangladeshHolidays.groups(YearMonth.of(2027,3)).size()==4,"Group consecutive Eid leave");
        for(int y=2026;y<=2027;y++)for(int m=1;m<=12;m++){
            YearMonth month=YearMonth.of(y,m);
            List<BangladeshHolidays.Holiday> daily=BangladeshHolidays.month(month);
            List<BangladeshHolidays.Group> groups=BangladeshHolidays.groups(month);
            check(groups.size()<=5,"Five visible rows cover this published month");
            List<LocalDate> grouped=new ArrayList<>();
            for(BangladeshHolidays.Group group:groups)for(LocalDate d=group.start;!d.isAfter(group.end);d=d.plusDays(1))grouped.add(d);
            check(grouped.size()==daily.size(),"Group coverage");
            for(int i=0;i<daily.size();i++)check(daily.get(i).date.equals(grouped.get(i))&&!daily.get(i).name.isEmpty(),"Chronological visible month list");
        }
        check(BangladeshHolidays.next(LocalDate.of(2027,12,26))==null,"No invented future holiday");
        check(!BangladeshHolidays.covered(2028)&&BangladeshHolidays.next(LocalDate.of(2028,1,1))==null,"Unpublished year");
        System.out.println("PASS: 26-day holiday countdown, next-date rollover, all 24 grouped months, unpublished-year guard.");
        LocalDate day=LocalDate.of(2026,12,28);
        LocalDate[] week=WeekGrid.days(day);
        check(week[0].equals(day.minusDays(1))&&week[6].equals(LocalDate.of(2027,1,2)),"Week rollover");
        check(WeekGrid.holiday(week[5])&&WeekGrid.holiday(week[6])&&!WeekGrid.holiday(week[0]),"Holiday");
        check(WeekGrid.monthHeading(day).equals("DECEMBER 2026"),"December heading");
        check(WeekGrid.monthHeading(LocalDate.of(2027,1,1)).equals("JANUARY 2027"),"Year rollover heading");
        check(WeekGrid.label(week[0],true).equals("SUN")&&WeekGrid.label(week[6],false).equals("SA"),"Compact weekday labels");
        check(WeekGrid.days(LocalDate.of(2027,1,1))[0].equals(LocalDate.of(2026,12,27)),"Week rollover preserves previous-month Sunday");
        for(int n=0;n<366;n++){
            LocalDate d=LocalDate.of(2024,1,1).plusDays(n);
            LocalDate[] grid=WeekGrid.days(d);
            check(grid[0].getDayOfWeek()==DayOfWeek.SUNDAY&&grid[6].getDayOfWeek()==DayOfWeek.SATURDAY,"Seven-column table order");
            check(Arrays.asList(grid).contains(d),"Current day in table");
        }
        System.out.println("PASS: seven-column clock week table, compact headers, month/year rollover.");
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
        LocalDate testDay=LocalDate.of(2026,12,29);
        int[] today=PrayerSchedule.calculate(testDay,23.8103,90.4125,zone,18,18,2,zero);
        int[] prev=PrayerSchedule.calculate(testDay.minusDays(1),23.8103,90.4125,zone,18,18,2,zero);
        int[] next=PrayerSchedule.calculate(testDay.plusDays(1),23.8103,90.4125,zone,18,18,2,zero);
        int sunrise=PrayerSchedule.sunrise(testDay,23.8103,90.4125,zone,0);
        check(sunrise>today[0]&&sunrise<today[1],"Sunrise ordering");
        check(PrayerSchedule.sunrise(testDay,23.8103,90.4125,zone,-2)==sunrise-2,"Sunrise correction");
        // Test each minute of the day, including previous Isha, Fajr end, daytime gap and next-day rollover.
        for(int minute=0;minute<1440;minute++){
            ZonedDateTime now=testDay.atTime(minute/60,minute%60).atZone(zone);
            PrayerTable t=PrayerTable.build(now,today,sunrise,prev,next);
            int expected=minute<today[0]?4:minute<sunrise?0:minute<today[1]?-1:minute<today[2]?1:minute<today[3]?2:minute<today[4]?3:4;
            int wantNext=minute<today[0]?0:minute<today[1]?1:minute<today[2]?2:minute<today[3]?3:minute<today[4]?4:0;
            check(t.current==expected&&t.next==wantNext,"Active/next prayer at "+minute);
            check(t.previousIsha==(minute<today[0]),"Overnight Isha");
            check(t.tomorrowNext==(minute>=today[4]),"Tomorrow label");
            check(t.transition.isAfter(now.toInstant()),"Boundary must be future");
            if(expected>=0)check(t.rows[expected].contains(now.toInstant()),"Countdown active window");
            if(minute==419)check(t.current==-1&&t.next==1,"Screenshot regression, 06:59 should show next Dhuhr");
        }
        PrayerTable noon=PrayerTable.build(testDay.atTime(12,30).atZone(zone),today,sunrise,prev,next);
        check(noon.rows[4].end.equals(PrayerTable.at(testDay.plusDays(1),next[0],zone)),"Isha end tomorrow");
        check(PrayerTable.gregorian(testDay,false).equals("মঙ্গলবার, ২৯ ডিসেম্বর ২০২৬"),"Bengali Gregorian date");
        check(PrayerTable.hijri(testDay,0).contains("হিজরি")&&!PrayerTable.hijri(testDay,0).equals(PrayerTable.hijri(testDay,1)),"Hijri offset");
        System.out.println("PASS: all 1440 minutes of 29 Dec 2026, next-prayer regression, sunrise, overnight Isha, Bengali dates.");
        int[] sample=PrayerSchedule.calculate(day,23.8103,90.4125,zone,18,18,2,zero);
        check(PrayerSchedule.next(sample,day.atStartOfDay(zone))==0,"Next Fajr");
        check(PrayerSchedule.next(sample,day.atTime(23,59).atZone(zone))==-1,"Next day rollover");
        check(Arrays.equals(PrayerSchedule.offsets("1,0,-2,3,0"),new int[]{1,0,-2,3,0}),"Offsets parser");
        boolean unavailable=false;try{PrayerSchedule.calculate(LocalDate.of(2026,6,21),80,0,ZoneId.of("UTC"),18,18,2,zero);}catch(IllegalArgumentException e){unavailable=true;}
        check(unavailable,"Polar unavailable");
        System.out.println("PASS: 2412 month grids, week rollover, resize, Bangla new year, 365 Dhaka schedules, Asr convention, offsets and polar handling.");
        LifeLogic.Shift early=LifeLogic.shift(testDay.atTime(2,0).atZone(zone),LocalTime.of(22,0),LocalTime.of(6,0));
        check(early.active&&early.start.toLocalDate().equals(testDay.minusDays(1))&&early.end.toLocalDate().equals(testDay),"Overnight shift");
        LifeLogic.Shift off=LifeLogic.shift(testDay.atTime(6,0).atZone(zone),LocalTime.of(22,0),LocalTime.of(6,0));
        check(!off.active&&off.nextBoundary.equals(testDay.atTime(22,0).atZone(zone)),"Shift boundary");
        check(LifeLogic.anniversary(MonthDay.of(2,29),LocalDate.of(2027,2,27)).equals(LocalDate.of(2027,2,28)),"Leap birthday");
        check(LifeLogic.anniversary(MonthDay.of(1,1),testDay).equals(LocalDate.of(2027,1,1)),"Annual rollover");
        check(LifeLogic.bearing(23.8103,90.4125)>270&&LifeLogic.bearing(23.8103,90.4125)<285,"Dhaka Qibla bearing");
        check(LifeLogic.distanceKm(23.8103,90.4125)>4900&&LifeLogic.distanceKm(23.8103,90.4125)<5500,"Dhaka Kaaba distance");
        check(LifeLogic.duration(3661000).equals("01:01:01")&&LifeLogic.duration(-5).equals("00:00:00"),"Countdown");
        check(PrayerSchedule.sunset(testDay,23.8103,90.4125,zone)>sunrise,"Solar ordering");
        System.out.println("PASS: overnight duty, boundary, annual event, Qibla, duration and sunset.");
        ZonedDateTime thursday=LocalDate.of(2026,12,31).atTime(8,0).atZone(zone);
        check(LifeLogic.nextUserAlarm(thursday,420,2).toLocalDate().equals(LocalDate.of(2027,1,3)),"Sun–Thu alarm skips Friday/Saturday and crosses year");
        check(LifeLogic.nextUserAlarm(thursday,540,2).equals(thursday.plusHours(1)),"Same-day workday alarm");
        check(LifeLogic.nextUserAlarm(thursday,420,1).toLocalDate().equals(LocalDate.of(2027,1,1)),"Daily alarm rolls tomorrow");
        check(LifeLogic.nextUserAlarm(thursday,420,0).toLocalDate().equals(LocalDate.of(2027,1,1)),"One-shot alarm rolls tomorrow");
        check(LifeLogic.dayProgress(LocalDate.of(2026,12,31).atTime(12,0).atZone(zone))==50,"Noon progress");
        check(LifeLogic.dayProgress(LocalDate.of(2026,12,31).atStartOfDay(zone))==0,"Midnight progress");
        System.out.println("PASS: repeat alarm weekend/year rollover, one-shot rollover, day progress.");
        YearMonth dec=YearMonth.of(2026,12),jan=YearMonth.of(2027,1);
        check(CalendarGrid.move(dec,dec,1).equals(jan),"Calendar next across year");
        check(CalendarGrid.move(dec,jan,-1).equals(dec),"Calendar previous across year");
        check(CalendarGrid.move(dec,jan,0).equals(dec),"Calendar reset to today");
        check(CalendarGrid.viewed(dec,"").equals(dec)&&CalendarGrid.viewed(dec,"bad").equals(dec),"Calendar follow and invalid storage");
        check(CalendarGrid.viewed(dec,"2027-01").equals(jan),"Saved month per instance");
        check(CalendarGrid.move(dec,YearMonth.of(2100,12),1).equals(YearMonth.of(2100,12)),"Calendar upper guard");
        check(CalendarGrid.move(dec,YearMonth.of(1900,1),-1).equals(YearMonth.of(1900,1)),"Calendar lower guard");
        check(CalendarGrid.cells(LocalDate.of(2028,2,1))[30]==29 || Arrays.stream(CalendarGrid.cells(LocalDate.of(2028,2,1))).max().orElse(0)==29,"Leap February");
        check(!CalendarGrid.todayCell(testDay,testDay.plusMonths(1))&&CalendarGrid.todayCell(testDay,testDay),"Highlight exact date only");
        Set<Integer> alarmIds=new HashSet<>();
        for(int i=0;i<LifeLogic.ALARM_COUNT;i++){
            int wire=LifeLogic.alarmWireId(i);
            check(wire!=LifeLogic.TIMER_ID && alarmIds.add(wire) && LifeLogic.alarmSlot(wire)==i,"Alarm wire mapping");
            if(i<3)check(wire==i,"Preserve legacy alarm ID");
        }
        check(LifeLogic.alarmSlot(LifeLogic.TIMER_ID)==-1,"Timer ID reserved");
        for(int rows=1;rows<=5;rows++){
            Set<Integer> reached=new HashSet<>();int page=0;
            do {for(int i=page;i<Math.min(5,page+rows);i++)reached.add(i);page=LifeLogic.alarmNextPage(page,rows);}while(page!=0);
            check(reached.size()==5,"Every alarm reachable via pages at size "+rows);
        }
        check(LifeLogic.alarmVisibleRows(108)==2&&LifeLogic.alarmVisibleRows(180)==5,"Responsive row count");
        for(int minute=0;minute<1440;minute++){
            ZonedDateTime at=testDay.atStartOfDay(zone).plusMinutes(minute);
            PrayerTable t=PrayerTable.build(at,today,sunrise,prev,next);
            check(t.nextStart().isAfter(at.toInstant()),"Next prayer must be in future");
            check(t.nextStart().equals(t.tomorrowNext?t.rows[4].end:t.rows[t.next].start),"Tomorrow Fajr or actual next prayer");
        }
        System.out.println("PASS: calendar month browsing, five-slot wire ID mapping, compact paging, next prayer countdown.");
        Set<Integer> allAlarmWires=new HashSet<>();allAlarmWires.add(LifeLogic.TIMER_ID);
        for(int slot=0;slot<LifeLogic.ALARM_COUNT;slot++){
            check(allAlarmWires.add(LifeLogic.alarmWireId(slot)),"Unique regular alarm wire");
            int sw=LifeLogic.snoozeWireId(slot);
            check(allAlarmWires.add(sw)&&LifeLogic.snoozeSlot(sw)==slot,"Unique snooze wire");
            check(LifeLogic.alarmSlot(sw)==-1&&LifeLogic.snoozeSlot(LifeLogic.alarmWireId(slot))==-1,"No snooze/regular collision");
        }
        check(LifeLogic.snoozeSlot(LifeLogic.TIMER_ID)==-1,"No snooze/timer collision");
        long at=Instant.parse("2026-12-31T23:58:00Z").toEpochMilli();
        check(LifeLogic.snoozeDue(at,5)==at+300000L,"Snooze rolls over midnight");
        check(Math.abs(LifeLogic.alarmGain(80,true,0)-.12f)<.0001f,"Ramp begins at 15% of cap");
        check(Math.abs(LifeLogic.alarmGain(80,true,15000)-.46f)<.0001f,"Ramp midpoint");
        check(Math.abs(LifeLogic.alarmGain(80,true,30000)-.8f)<.0001f,"Ramp ends at cap");
        check(Math.abs(LifeLogic.alarmGain(50,false,0)-.5f)<.0001f,"Fixed volume");
        check(LifeLogic.alarmGain(0,true,30000)==0f&&LifeLogic.alarmGain(150,false,0)==1f,"Volume bounds");
        System.out.println("PASS: five independent snooze IDs, timer isolation, midnight snooze, per-alarm volume and 30-second ramp.");
        System.out.println("Sample calculated Dhaka 2026-12-28: "+Arrays.toString(sample)+" minutes after midnight");
    }
}
