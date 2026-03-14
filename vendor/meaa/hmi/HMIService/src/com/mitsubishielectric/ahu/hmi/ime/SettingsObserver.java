/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ime;

import android.annotation.NonNull;
import android.annotation.UserIdInt;
import android.content.ContentResolver;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Arrays;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
final class SettingsObserver extends ContentObserver {
    private static final String TAG = ImeHMI.class.getSimpleName();

    private final ImeHMI imeHMI;
    private int mUserId;
    private boolean mRegistered = false;
    @NonNull
    private String mLastEnabled = "";

    SettingsObserver(ImeHMI imeHMI) {
        super(new Handler(Looper.getMainLooper()));
        this.imeHMI = imeHMI;
    }

    public void registerContentObserverLocked(@UserIdInt int userId) {
        if (mRegistered && mUserId == userId) {
            return;
        }
        ContentResolver resolver = imeHMI.mContext.getContentResolver();
        if (mRegistered) {
            imeHMI.mContext.getContentResolver().unregisterContentObserver(this);
            mRegistered = false;
        }
        if (mUserId != userId) {
            mLastEnabled = "";
            mUserId = userId;
        }
        GLog.i(TAG, "registerContentObserverLocked " + ", userId=" + userId);
        resolver.registerContentObserver(Settings.Secure.getUriFor(
                Settings.Secure.DEFAULT_INPUT_METHOD), false, this, userId);
        resolver.registerContentObserver(Settings.Secure.getUriFor(
                Settings.Secure.ENABLED_INPUT_METHODS), false, this, userId);
        resolver.registerContentObserver(Settings.Secure.getUriFor(
                Settings.Secure.SELECTED_INPUT_METHOD_SUBTYPE), false, this, userId);
        mRegistered = true;
    }

    @Override
    public void onChange(boolean selfChange, Uri uri) {
        GLog.i(TAG, "onChange " + selfChange + ", uri=" + uri + ", muser=" + mUserId);
        String current = Settings.Secure.getString(imeHMI.mContext.getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        String enabledImeIds = Settings.Secure.getString(imeHMI.mContext.getContentResolver(), Settings.Secure.ENABLED_INPUT_METHODS);
        GLog.i(TAG, "onChange requested IME to = " + current);
        GLog.i(TAG, "onChange enabledImeIds = " + enabledImeIds);
        if (!current.equals(imeHMI.getImeId())) {
            GLog.i(TAG, "onChange set back to = " + imeHMI.getImeId());
            imeHMI.setIme(imeHMI.getImeId());
        }
    }

    @Override
    public String toString() {
        return "SettingsObserver{mUserId=" + mUserId + " mRegistered=" + mRegistered
                + " mLastEnabled=" + mLastEnabled + "}";
    }
}