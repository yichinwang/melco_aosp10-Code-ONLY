/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.blackscreen;

import android.content.Context;
import android.icu.text.MessageFormat;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.os.RemoteException;
import android.preference.PreferenceManager;
import androidx.annotation.StringRes;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;

/**
 * Created by artur.menchenko@globallogic.com on 10/08/20.
 */
final class ScreenOffTimeDateHandler {
    private static final String LOG_TAG = ScreenOffTimeDateHandler.class.getSimpleName();

    private static final String SHOW_DATE_KEY = "show_date_screenoff";
    private static final String AM_MARKER_STRING = "AM";
    private static final String ARABIC_LANGUAGE = "ar";
    private static final String DAY_OF_MONTH_PATTERN = "dd";
    private static final String MESSAGE_FORMAT_PATTERN = "'{0,ordinal}'";

    private final Context mContext;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceCallback;

    ScreenOffTimeDateHandler(Context c) {
        mContext = c;
        mPlatformServicesManager =
                SysUiServiceProvider.getComponent(c, PlatformServicesManager.class);
        if (mPlatformServicesManager == null) {
            GLog.d(LOG_TAG, "platformServicesManager == null)");
            return;
        }
        mPlatformServicesManager.subscribeSystemSettingsService(mServiceCallback = binder -> {
            GLog.d(LOG_TAG, "Attempt to subscribe to SystemSettingsService " + binder);
            if (binder != null) {
                ISystemSettingServiceInterface systemSettingServiceInterface =
                        ISystemSettingServiceInterface.Stub.asInterface(binder);
                boolean status = readShowDateInitialValue(systemSettingServiceInterface);
                GLog.d(LOG_TAG, "readShowDateInitialValue=" + status);
                setShowDate(status);
                GLog.d(LOG_TAG, "isShowDate() = " + isShowTimeDate());
                subscribeShowDateUpdates(systemSettingServiceInterface);
            }
        });
    }

    public void onDestroy() {
        if (mPlatformServicesManager == null) {
            GLog.d(LOG_TAG, "platformServicesManager == null)");
            return;
        }
        mPlatformServicesManager.unsubscribe(mServiceCallback);
    }

    @SuppressWarnings("UnusedReturnValue")
    boolean readShowDateInitialValue(ISystemSettingServiceInterface systemSettingServiceInterface) {
        boolean result;
        try {
            result = systemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF) == 1;
        } catch (RemoteException e) {
            GLog.w(LOG_TAG, "Failed to communicate with SystemSettingService" +
                    e.getLocalizedMessage());
            result = false;
        }
        return result;
    }

    @SuppressWarnings("UnusedReturnValue")
    boolean subscribeShowDateUpdates(ISystemSettingServiceInterface systemSettingServiceInterface) {
        boolean result;
        try {
            systemSettingServiceInterface.subscribeSystemSettingsListener(
                    SysInterfaceConstant.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,
                    new ISystemSettingServiceListener.Stub() {
                        @Override
                        public void notifyStatus(int kind, int value) {
                            setShowDate(value == 1);
                            GLog.d(LOG_TAG, "mIsShowDate=" + (value == 1) +
                                    ", for kind=" + kind);
                        }
                    });
            result = true;
        } catch (RemoteException e) {
            GLog.w(LOG_TAG, "Failed to communicate with SystemSettingService" +
                    e.getLocalizedMessage());
            result = false;
        }
        return result;
    }

    void configureDateTimeAppearance(View v) {
        TextView time = v.findViewById(R.id.time_screenoff);
        TextView time_reflect = v.findViewById(R.id.time_reflect_screenoff);
        TextView marker = v.findViewById(R.id.am_pm_marker_screenoff);
        TextView marker_reflect = v.findViewById(R.id.am_pm_marker_reflect_screenoff);
        TextView date = v.findViewById(R.id.date_screenoff);
        ImageView separator = v.findViewById(R.id.date_time_separator);

        Context context = v.getContext();
        Locale locale = getLocale(context);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());

        final boolean isShowTimeDate = isShowTimeDate();
        if (time != null) {
            time.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);
            time_reflect.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);
            marker.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);
            marker_reflect.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);

            int startColor = time.getCurrentTextColor();
            int endColor = Color.TRANSPARENT;
            time_reflect.getPaint().setShader(new LinearGradient(0, time_reflect.getLineHeight(), 0,
                    time_reflect.getLineHeight()/2, startColor, endColor, Shader.TileMode.CLAMP));
            marker_reflect.getPaint().setShader(new LinearGradient(0, marker_reflect.getLineHeight(),
                    0, marker_reflect.getLineHeight()/2, startColor, endColor, Shader.TileMode.CLAMP));

            if (DateFormat.is24HourFormat(context)) {
                time.setText(getTimeString(context, locale, calendar, R.string.screenoff_time_format_24));
                time_reflect.setText(getTimeString(context, locale, calendar, R.string.screenoff_time_format_24));
                marker.setVisibility(View.GONE);
                marker_reflect.setVisibility(View.GONE);
            } else {
                String timeString =
                        getTimeString(context, locale, calendar, R.string.screenoff_time_format_12);
                String markerString = getMarkerString(context, locale, calendar);

                time.setText(timeString);
                marker.setText(markerString);
                time_reflect.setText(timeString);
                marker_reflect.setText(markerString);
            }
        }
        if (date != null) {
            date.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);
            date.setText(getDateString(context, locale, calendar));
        }

        separator.setVisibility(isShowTimeDate ? View.VISIBLE : View.INVISIBLE);
    }

    private String getTimeString(Context context, Locale locale, Calendar calendar,
                                 @StringRes int patternId) {
        String timePattern = context.getString(patternId);
        SimpleDateFormat timeFormatter = new SimpleDateFormat(timePattern, locale);
        String result = timeFormatter.format(calendar.getTime());
        if (locale.getLanguage().equals(ARABIC_LANGUAGE)) {
            result = Utils.replaceArabicNumbers(result);
        }
        return result;
    }

    private String getMarkerString(Context context, Locale locale, Calendar calendar) {
        String markerPattern = context.getString(R.string.screenoff_time_format_12_am_pm_marker);
        SimpleDateFormat markerFormatter = new SimpleDateFormat(markerPattern, locale);
        DateFormatSymbols dateFormatSymbols = markerFormatter.getDateFormatSymbols();
        String[] amPmStrings = dateFormatSymbols.getAmPmStrings();
        if (AM_MARKER_STRING.equals(amPmStrings[0])) {
            dateFormatSymbols.setAmPmStrings(
                    context.getResources().getStringArray(R.array.screenoff_am_pm_strings));
            markerFormatter.setDateFormatSymbols(dateFormatSymbols);
        }
        return markerFormatter.format(calendar.getTime()).replaceAll(" ", "").
                toLowerCase(locale);
    }

    private String getDateString(Context context, Locale locale, Calendar calendar) {
        String pattern = DateFormat.getBestDateTimePattern(locale,
                context.getString(R.string.screenoff_date_format));
        if (!locale.getLanguage().equals(ARABIC_LANGUAGE)) {
            pattern = pattern.replace(DAY_OF_MONTH_PATTERN, MESSAGE_FORMAT_PATTERN);
        }

        SimpleDateFormat dateFormatter = new SimpleDateFormat(pattern, locale);
        dateFormatter.setTimeZone(calendar.getTimeZone());
        String dateFormatted = dateFormatter.format(calendar.getTime());

        MessageFormat messageFormat = new MessageFormat(dateFormatted, locale);
        Integer[] dayOfMonth = {calendar.get(Calendar.DAY_OF_MONTH)};
        String result = messageFormat.format(dayOfMonth);
        if (locale.getLanguage().equals(ARABIC_LANGUAGE)) {
            result = Utils.replaceArabicNumbers(result);
        }
        return result;
    }

    private Locale getLocale(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        if (locale.equals(Locale.ROOT)) {
            locale = Locale.ENGLISH;
        }
        GLog.d(LOG_TAG, "Locale: " + locale.getDisplayLanguage());
        return locale;
    }


    void setShowDate(boolean show) {
        PreferenceManager.getDefaultSharedPreferences(mContext)
                .edit().putBoolean(SHOW_DATE_KEY, show).apply();
    }

    boolean isShowTimeDate() {
        return PreferenceManager.getDefaultSharedPreferences(mContext)
                .getBoolean(SHOW_DATE_KEY, false);
    }
}
