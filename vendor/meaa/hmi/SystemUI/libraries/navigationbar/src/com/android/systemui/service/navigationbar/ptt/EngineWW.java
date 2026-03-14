/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.ptt;

import android.content.Context;
import android.content.Intent;

import com.android.systemui.service.statusbar.Starter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Wake-Up-Word engine related stuff.
 * <p>
 * Wake-Up-Word engine provided by Quest team. It listens for user'a wake up words "Hi Siri" and "Hello FlexConnect".
 * <p>
 * Created by ashuba on 12/16/16.
 */

public class EngineWW implements IVREngine {
    private final String TAG = getClass().getSimpleName();

    public static final String WW_LAUNCH_APP_ACTION = "com.mitsubishielectric.ahu.launchapp";
    public static final String WW_WAKE_UP_ACTION = "com.mitsubishielectric.ahu.start_word_wake_up";
    public static final String WW_EXTRAS_NAME_STRING = "value";
    public static final String WW_EXTRAS_VALUE_VOX = "vox";
    public static final String WW_EXTRAS_VALUE_SIRI = "siri";
    public static final String WW_EXTRAS_VALUE_AA = "androidauto"; //Reserved. Not implemented
    public static final String WW_EXTRAS_VALUE_WAKEUP = "wakeup";
    public static final String WW_EXTRAS_VALUE_SLEEP = "sleep";

    private Context mContext;

    public EngineWW(Context context) {
        mContext = context;
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void startEngine() {
        startListen();
    }

    @Override
    public void stopEngine() {
        stopListen();
    }

    /**
     * Start listen for wake up word
     */
    private void startListen() {
        Intent intent = new Intent();
        intent.setAction(WW_WAKE_UP_ACTION);
        intent.putExtra(WW_EXTRAS_NAME_STRING, WW_EXTRAS_VALUE_WAKEUP);
        Starter.getInstance().sendBroadCast(mContext, intent);
        GLog.w(TAG, "Start WW engine request sent");
    }

    /**
     * Stop listen for wake up word. Some other VR engine activated.
     */
    private void stopListen() {
        Intent intent = new Intent();
        intent.setAction(WW_WAKE_UP_ACTION);
        intent.putExtra(WW_EXTRAS_NAME_STRING, WW_EXTRAS_VALUE_SLEEP);
        Starter.getInstance().sendBroadCast(mContext, intent);
        GLog.w(TAG, "Stop WW engine request sent");
    }
}
