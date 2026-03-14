package com.siriusxm.emma.platform.clock;

import android.os.SystemClock;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

public class NullClockServiceImpl implements IClockService {
    private static final String TAG = NullClockServiceImpl.class.getSimpleName();
    private final SimpleDateFormat utcFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.US);
    private final SimpleDateFormat estFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.US);

    public NullClockServiceImpl() {
        utcFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        estFormat.setTimeZone(TimeZone.getTimeZone("America/New_York"));
    }

    @Override
    public long currentUpTimeTickCount() {
        return SystemClock.uptimeMillis();
    }

    @Override
    public long currentWallTimeTickCount() {
        return System.currentTimeMillis();
    }

    @Override
    public long convertESTTimeToUTC(long estTime) {
        try {
            Date parsed = utcFormat.parse(new Date(estTime).toString()); // => Date is in UTC now
            return parsed.getTime();
        } catch (Exception e) {
            Log.e(TAG, "Error converting ESTTimeToUTC", e);
            return -1L;
        }
    }

    @Override
    public long getMidnightEpochEST() {
        try {
            // today in EST
            Calendar now = new GregorianCalendar(TimeZone.getTimeZone("America/New_York"));

            // reset hour, minutes, seconds and millis to midnight
            now.set(Calendar.HOUR_OF_DAY, 0);
            now.set(Calendar.MINUTE, 0);
            now.set(Calendar.SECOND, 0);
            now.set(Calendar.MILLISECOND, 0);

            Date parsed = estFormat.parse(now.getTime().toString()); // => Date is in ET now

            return parsed.getTime();
        } catch (Exception e) {
            Log.e(TAG, "Error getting midnight epoch in EST", e);
            return -1L;
        }
    }
}
