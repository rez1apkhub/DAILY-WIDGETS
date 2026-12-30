package com.essential.widgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Date;

/** Weather data from Open-Meteo.com (no API key needed for non-commercial use). */
public class WeatherWidget extends Base {
    private static final String REFRESH = "com.essential.widgets.WEATHER";

    private static final int[] LAYOUTS = {
            R.layout.widget_weather_0, R.layout.widget_weather_1, R.layout.widget_weather_2, R.layout.widget_weather_3};

    @Override
    RemoteViews build(Context c, int width, int height) {
        RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUTS[theme(c)]);
        v.setTextViewText(R.id.city, prefs(c).getString("city", "Dhaka"));
        v.setTextViewText(R.id.temp, prefs(c).getString("temp", "--°"));
        v.setTextViewText(R.id.condition, prefs(c).getString("condition", "Tap to refresh"));
        v.setTextViewText(R.id.range, prefs(c).getString("range", ""));
        v.setViewVisibility(R.id.details, width >= 180 ? View.VISIBLE : View.GONE);
        v.setOnClickPendingIntent(R.id.root, tap(c, REFRESH, 0));
        if(width<195){
            v.setTextViewTextSize(R.id.temp,2,width<145?19:24);
            for(int id:new int[]{R.id.city,R.id.condition,R.id.range})v.setTextViewTextSize(id,2,width<145?8:10);
            v.setViewVisibility(R.id.condition,width<145?android.view.View.GONE:android.view.View.VISIBLE);
        }
        return v;
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (REFRESH.equals(a) || AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(a)) {
            final PendingResult result = goAsync();
            final Context app = c.getApplicationContext();
            new Thread(() -> {
                try {
                    fetch(app);
                } finally {
                    result.finish();
                }
            }).start();
        }
    }

    static void fetch(Context c) {
        try {
            String city = prefs(c).getString("city", "Dhaka");
            JSONObject place = get("https://geocoding-api.open-meteo.com/v1/search?count=1&name="
                    + URLEncoder.encode(city, "UTF-8")).getJSONArray("results").getJSONObject(0);
            JSONObject data = get("https://api.open-meteo.com/v1/forecast?latitude=" + place.getDouble("latitude")
                    + "&longitude=" + place.getDouble("longitude")
                    + "&current=temperature_2m,weather_code,relative_humidity_2m,apparent_temperature,wind_speed_10m&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=7");
            JSONObject now = data.getJSONObject("current");
            JSONObject daily = data.getJSONObject("daily");
            if(!city.equals(prefs(c).getString("city","Dhaka")))return;
            String time = DateFormat.getTimeFormat(c).format(new Date()); // phone's 12/24h setting
            StringBuilder forecast=new StringBuilder();
            forecast.append("Current ").append(Math.round(now.getDouble("temperature_2m"))).append("°C · ").append(describe(now.getInt("weather_code"))).append("\nFeels like ").append(Math.round(now.getDouble("apparent_temperature"))).append("°C · Humidity ").append(now.getInt("relative_humidity_2m")).append("%\nWind ").append(now.getDouble("wind_speed_10m")).append(" km/h\n\n7-day forecast (high / low)\n");
            for(int j=0;j<daily.getJSONArray("time").length();j++)forecast.append(daily.getJSONArray("time").getString(j)).append("   ").append(Math.round(daily.getJSONArray("temperature_2m_max").getDouble(j))).append("° / ").append(Math.round(daily.getJSONArray("temperature_2m_min").getDouble(j))).append("°\n");
            forecast.append("\nUpdated: ").append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",java.util.Locale.US).format(new Date())).append("\nOpen-Meteo");
            prefs(c).edit()
                    .putString("forecast",forecast.toString())
                    .putString("temp", Math.round(now.getDouble("temperature_2m")) + "°")
                    .putString("condition", describe(now.getInt("weather_code")) + " · " + time)
                    .putString("range", "H " + Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0))
                            + "° · L " + Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)) + "°")
                    .apply();
        } catch (Exception e) {
            // Keep the last values; the time next to them shows how old they are.
            if (!prefs(c).contains("temp")) {
                prefs(c).edit().putString("condition", "No data. Check internet or city").apply();
            }
        }
        refresh(c, WeatherWidget.class);
        refresh(c,Extra.DashboardCard.class);refresh(c,LifeWidgets.ComposerCard.class);
    }

    private static JSONObject get(String address) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(address).openConnection();
        con.setConnectTimeout(1800);
        con.setReadTimeout(1800);
        try (InputStream in = con.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            StringBuilder text = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) text.append(line);
            return new JSONObject(text.toString());
        } finally {
            con.disconnect();
        }
    }

    private static String describe(int code) {
        if (code == 0) return "Clear";
        if (code <= 3) return "Cloudy";
        if (code <= 48) return "Fog";
        if (code <= 67) return "Rain";
        if (code <= 77) return "Snow";
        if (code <= 82) return "Showers";
        if (code <= 86) return "Snow";
        return "Thunderstorm";
    }
}
