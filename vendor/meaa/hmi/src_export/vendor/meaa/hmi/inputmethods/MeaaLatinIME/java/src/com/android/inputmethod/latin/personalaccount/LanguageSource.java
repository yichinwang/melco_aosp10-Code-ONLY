/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.personalaccount;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class LanguageSource {
    private static final String TAG = LanguageSource.class.getSimpleName();


    private static final String KEY_LANGUAGE_LOCALE_FAVORITE = "language_locale_favorite";
    private static final String KEY_LANGUAGE_LOCALE_CURRENT = "language_locale_current";
    private static final String KEY_JSON_LOCALE = "json_locale";

    private static final Uri ACCOUNT_PA_URI = Uri.parse("content://" +
            PersonalAccountListenerConstants.PA_PROVIDER_NAME + "/" +
            PersonalAccountListenerConstants.PATH_NAVIGATION);

    private final Context mContext;

    public LanguageSource(Context context) {
        mContext = context.getApplicationContext();
    }

    public void saveLocales(List<String> localeList) {
        String logString = String.format(Locale.US, "saveLocales(%s)",
                String.join(",", localeList));
        GLog.d(TAG, logString);

        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_LANGUAGE_LOCALE_FAVORITE);
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, toJson(localeList));
            int saveOperationStatus = mContext.getContentResolver().update(
                    ACCOUNT_PA_URI, contentValues, null, null);
            GLog.d(TAG, "Save operation status:" + saveOperationStatus);
        } catch (JSONException e) {
            GLog.d(TAG, "saveLocales() FAILED: " + e.getMessage());
        }
    }

    public List<String> loadLocales() {
        GLog.d(TAG, "loadLocales()");
        List<String> result = new ArrayList<>();

        try (Cursor cursor = mContext.getContentResolver().query(ACCOUNT_PA_URI, null,
                null, new String[]{KEY_LANGUAGE_LOCALE_FAVORITE}, null)) {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    GLog.d(TAG, "loadLocales(); cursor is present");

                    try {
                        String locales = cursor.getString(cursor.getColumnIndex
                                (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        result = fromJson(locales);
                        GLog.d(TAG, "Loaded data: " + result);
                        return result;
                    } catch (JSONException | IllegalStateException e) {
                        GLog.d(TAG, "loadLocales() FAILED: " + e.getMessage());
                    }
                }
            }
        }
        return result;
    }

    private String toJson(List<String> localeList) throws JSONException {
        GLog.d(TAG, "toJson localeList="+localeList.size());
        JSONArray result = new JSONArray();
        for (String locale : localeList) {
            JSONObject json = new JSONObject();
            json.put(KEY_JSON_LOCALE, locale);
            result.put(json);
        }
        String resultJson = result.toString();
        GLog.d(TAG, "toJson resultJson="+resultJson);

        String logString = String.format(Locale.US, "toJson(%s) => %s",
                String.join(",", localeList), resultJson);
        GLog.d(TAG, logString);
        return resultJson;
    }

    private List<String> fromJson(String jsonString) throws JSONException {
        JSONArray jsonArray = new JSONArray(jsonString);
        List<String> result = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObj = jsonArray.getJSONObject(i);
            String locale = jsonObj.getString(KEY_JSON_LOCALE);
            result.add(locale);
        }

        String logString = String.format(Locale.US, "fromJson(%s) => %s",
                jsonString, String.join(",", result));
        GLog.d(TAG, logString);
        return result;
    }

    public void saveCurrentLocale(String locale) {
        GLog.d(TAG, "saveCurrentLocale() locale: " + locale);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY, KEY_LANGUAGE_LOCALE_CURRENT);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, locale);
        int saveOperationStatus = mContext.getContentResolver().update(
                ACCOUNT_PA_URI, contentValues, null, null);
        GLog.d(TAG, "Save operation status:" + saveOperationStatus);
    }

    public String loadCurrentLocale() {
        GLog.d(TAG, "loadCurrentLocale()");
        String result = null;
        try (Cursor cursor = mContext.getContentResolver().query(ACCOUNT_PA_URI, null,
                null, new String[]{KEY_LANGUAGE_LOCALE_CURRENT}, null)) {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    GLog.d(TAG, "loadCurrentLocale(); cursor is present");
                    try {
                        result = cursor.getString(cursor.getColumnIndex
                                (PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        GLog.d(TAG, "Loaded data: " + result);
                    } catch (IllegalStateException e) {
                        GLog.d(TAG, "loadCurrentLocale() FAILED: " + e.getMessage());
                    }
                }
            }
        }
        return result;
    }
}
