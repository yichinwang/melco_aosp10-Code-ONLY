package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;

/**
 * OTA update feature's persistent preferences store
 */
public class PersistentStore implements IPersistentStore {
    private static final String USB_PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.google.USB_UPDATE_PREFS";
    private static final String WIFI_PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.WIFI_UPDATE_PREFS";
    private static final String TBM_WIFI_PREFERENCES_NAME = "com.mitsubishielectric.ahu.appservice.ota.rb.TBM_WIFI_UPDATE_PREFS";
    private SharedPreferences mPreferences;
    private String mPreferencesName;
    private Context mContext;

    public PersistentStore(@NonNull Context context, final UpdateType updateType) {
        mContext = context;
        switch (updateType) {
            case TYPE_WIFI:
                mPreferences = context.getSharedPreferences(WIFI_PREFERENCES_NAME, Context.MODE_PRIVATE);
                mPreferencesName = WIFI_PREFERENCES_NAME;
                break;
            case TYPE_USB:
                mPreferences = context.getSharedPreferences(USB_PREFERENCES_NAME, Context.MODE_PRIVATE);
                mPreferencesName = WIFI_PREFERENCES_NAME;
                break;
            case TYPE_TBM_WIFI:
                mPreferences = context.getSharedPreferences(TBM_WIFI_PREFERENCES_NAME, Context.MODE_PRIVATE);
                mPreferencesName = WIFI_PREFERENCES_NAME;
                break;
            default:
                break;
        }
    }

    public PersistentStore(@NonNull Context context, final String preferencesName, final int mode) {
        mContext = context;
        mPreferencesName = preferencesName;
        mPreferences = context.getSharedPreferences(preferencesName, mode);
    }

    @Override
    public int readInt(final String key, int defValue) {
        int result = preferences().getInt(key, defValue);
        CommonLog.d(LibOtaCommonLog.LogID.PS_READ_KEY_INTEGER_VALUE, key + " value: " + result);
        return result;
    }

    @Override
    public String readString(final String key, String defValue) {
        String result = preferences().getString(key, defValue);
        CommonLog.d(LibOtaCommonLog.LogID.PS_READ_KEY_STRING_VALUE, key + " value: " + result);
        return result;
    }

    @Override
    public long readLong(final String key, long defValue) {
        long result = preferences().getLong(key, defValue);
        CommonLog.d(LibOtaCommonLog.LogID.PS_READ_KEY_LONG_VALUE, key + " value: " + result);
        return result;
    }

    @Override
    public boolean readBoolean(final String key, boolean defValue) {
        boolean result = preferences().getBoolean(key, defValue);
        CommonLog.d(LibOtaCommonLog.LogID.PS_READ_KEY_BOOLEAN_VALUE, key + " value: " + result);
        return result;
    }

    @Override
    public boolean writeInt(final String key, int value) {
        CommonLog.d(LibOtaCommonLog.LogID.PS_WRITE_KEY_INTEGER_VALUE, key + " value: " + value);
        return preferences().edit().putInt(key, value).commit();
    }

    @Override
    public boolean writeString(final String key, final String value) {
        CommonLog.d(LibOtaCommonLog.LogID.PS_WRITE_KEY_STRING_VALUE, key + " value: " + value);
        return preferences().edit().putString(key, value).commit();
    }

    @Override
    public boolean writeLong(final String key, long value) {
        CommonLog.d(LibOtaCommonLog.LogID.PS_WRITE_KEY_LONG_VALUE, key + " value: " + value);
        return preferences().edit().putLong(key, value).commit();
    }

    @Override
    public boolean writeBoolean(final String key, boolean value) {
        CommonLog.d(LibOtaCommonLog.LogID.PS_WRITE_KEY_BOOLEAN_VALUE, key + " value: " + value);
        return preferences().edit().putBoolean(key, value).commit();
    }

    @Override
    public boolean remove(final String key) {
        CommonLog.d(LibOtaCommonLog.LogID.PS_REMOVE_KEY, "key: " + key);
        return preferences().edit().remove(key).commit();
    }

    public boolean delete() {
        CommonLog.d(LibOtaCommonLog.LogID.PS_REMOVE_KEY, "key: " + mPreferencesName);
        return mContext.deleteSharedPreferences(mPreferencesName);
    }

    private SharedPreferences preferences() {
        return mPreferences;
    }
}
