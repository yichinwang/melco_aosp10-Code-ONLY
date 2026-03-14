/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.blackscreen;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindow;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

/**
 * Created by Pavlo Markin (pavlo.markin@globallogic.com)
 */
public class BlackScreenWindow implements MeaaStatusBarWindow {
    private static final String LOG_TAG = BlackScreenWindow.class.getSimpleName();

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final BlackScreenWindow INSTANCE = new BlackScreenWindow();
    }
        public static BlackScreenWindow getInstance() {
        return LazyHolder.INSTANCE;
    }

    private Context mContext;

    private BlackScreenWindow() {
    }

    public void init(Context context) {
        mContext = context;
        GLog.d(LOG_TAG, "init");
    }

    @Override
    public void onStart(ViewGroup parent, OnCompleteCallback c) {
        GLog.d(LOG_TAG, "onStart()");
        View view = getView(parent);
        parent.addView(view);
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService == null) {
            GLog.d(LOG_TAG, "mIsmService == null");
            return;
        }
        try {
            ismService.blackScreenDisplayed();
            GLog.d(LOG_TAG, "blackScreenDisplayed()");
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "ismService.blackScreenDisplayed() failed");
        }
    }

    protected View getView(ViewGroup parent) {
        return LayoutInflater.from(mContext).inflate(R.layout.black_screen_layout,
                parent, false);
    }

    @Override
    public void onTerminate() {
    }

    public void tearDown() {
    }
}
