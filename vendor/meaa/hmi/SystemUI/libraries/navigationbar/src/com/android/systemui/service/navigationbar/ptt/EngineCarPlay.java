/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.ptt;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.SystemProperties;

import com.android.systemui.service.statusbar.Starter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * CarPlay engine related stuff
 *
 * Created by ashuba on 12/16/16.
 */

public class EngineCarPlay extends BroadcastReceiver implements IVREngine {
    private final String TAG = getClass().getSimpleName();

    public static final String CARPLAY_ACTION             = "com.allgo.carplay";
    public static final String CARPLAY_EXTRAS_STRING      = "carplay";
    public static final String CARPLAY_SESSION_ACTIVE     = "CARPLAY_SESSION_ACTIVE";
    public static final String CARPLAY_SESSION_NOT_ACTIVE = "CARPLAY_SESSION_NOT_ACTIVE";
    public static final String SIRI_SESSION_ACTIVE        = "SIRI_SESSION_ACTIVE";
    public static final String SIRI_SESSION_NOT_ACTIVE    = "SIRI_SESSION_NOT_ACTIVE";
    public static final String SIRI_LAUNCH                = "SIRI_LAUNCH";

    private boolean mCarplaySessionActive = false;
    private boolean mSiriSessionActive = false;

    private String CARPLAY_STATUS_PROPERTY = "com.allgo.carplay.active";
    private String SIRI_STATUS_PROPERTY    = "com.allgo.siri.active";

    private Context mContext;

    public EngineCarPlay(Context context) {
        mContext = context;
        // Init current CarPlay statuses using private properties
        mCarplaySessionActive = SystemProperties.getBoolean(CARPLAY_STATUS_PROPERTY, false);
        mSiriSessionActive = SystemProperties.getBoolean(SIRI_STATUS_PROPERTY, false);
        IntentFilter intentFilter= new IntentFilter();
        intentFilter.addAction(EngineCarPlay.CARPLAY_ACTION);
        mContext.registerReceiver(this, intentFilter);
        GLog.w(TAG, "EngineCarPlay has been initialized");
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (CARPLAY_ACTION.equals(action)) {
            String extras = intent.getStringExtra(CARPLAY_EXTRAS_STRING);
            GLog.w(TAG, "Carplay activity received - " + extras);
            if (CARPLAY_SESSION_ACTIVE.equals(extras)) {
                mCarplaySessionActive = true;
                SystemProperties.set(CARPLAY_STATUS_PROPERTY, "true");
                wakeUpWWEngine();
            } else if (CARPLAY_SESSION_NOT_ACTIVE.equals(extras)) {
                mCarplaySessionActive = false;
                SystemProperties.set(CARPLAY_STATUS_PROPERTY, "false");
                wakeUpWWEngine();
            } else if (SIRI_SESSION_NOT_ACTIVE.equals(extras)) {
                mSiriSessionActive = false;
                SystemProperties.set(SIRI_STATUS_PROPERTY, "true");
                wakeUpWWEngine();
            } else if (SIRI_SESSION_ACTIVE.equals(extras)) {
                mSiriSessionActive = true;
                SystemProperties.set(SIRI_STATUS_PROPERTY, "false");
                stopWWEngine();
            }
        }
    }

    @Override
    public boolean canStart() {
        // Siri session could start if CarPlay session available
        return mCarplaySessionActive;
    }

    @Override
    public void startEngine() {
        if (!mSiriSessionActive) {
            if (canStart()) {
                Intent intent = new Intent();
                intent.setAction(CARPLAY_ACTION);
                intent.putExtra(CARPLAY_EXTRAS_STRING, SIRI_LAUNCH);
                Starter.getInstance().sendBroadCast(mContext, intent);
                GLog.w(TAG, "Siri launch requested");
            } else {
                GLog.w(TAG, "CarPlay session not available, cant start Siri");
            }
        } else {
            // Siri session already available
            // Do nothing
            GLog.w(TAG, "Siri session already available, do nothing");
        }
    }

    @Override
    public void stopEngine() {
    }

    /**
     * Wake up WakeUpWord VR engine
     */
    private void wakeUpWWEngine() {
        Intent i = new Intent();
        i.setAction(EngineWW.WW_WAKE_UP_ACTION);
        i.putExtra(EngineWW.WW_EXTRAS_NAME_STRING, EngineWW.WW_EXTRAS_VALUE_WAKEUP);
        Starter.getInstance().sendBroadCast(mContext, i);
        GLog.w(TAG, "Wakeup WW engine request sent");
    }

    /**
     * Stop WakeUpWord VR engine
     */
    private void stopWWEngine() {
        Intent i = new Intent();
        i.setAction(EngineWW.WW_WAKE_UP_ACTION);
        i.putExtra(EngineWW.WW_EXTRAS_NAME_STRING, EngineWW.WW_EXTRAS_VALUE_SLEEP);
        Starter.getInstance().sendBroadCast(mContext, i);
        GLog.w(TAG, "Sleep WW engine request sent");
    }
}
