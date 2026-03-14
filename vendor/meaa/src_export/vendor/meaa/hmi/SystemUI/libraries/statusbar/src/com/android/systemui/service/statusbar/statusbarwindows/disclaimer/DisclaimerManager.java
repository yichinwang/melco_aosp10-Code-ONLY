/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.statusbarwindows.disclaimer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindow;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

/**
 * Created by artur.menchenko@globallogic.com on 1/8/19.
 */
public final class DisclaimerManager implements MeaaStatusBarWindow {

    private static final String LOG_TAG = DisclaimerManager.class.getSimpleName();
    private static final int DISCLAIMER_TIMEOUT = 5000; //ms

    private OnCompleteCallback mOnCompleteCallback;
    private boolean mShouldComplete = false;
    private Handler mH = new Handler(Looper.getMainLooper());
    private Context mContext;
    private int logoResId;

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final DisclaimerManager INSTANCE = new DisclaimerManager();
    }

    public static DisclaimerManager getInstance() {
        return DisclaimerManager.LazyHolder.INSTANCE;
    }

    private DisclaimerManager() {
    }

    private Runnable mCompleteByTimeout = () -> {
        GLog.d(LOG_TAG, "Disclaimer complete by timeout");
        complete();
    };

    public final void init(Context context) {
        mContext = context;
    }

    private void complete() {
        GLog.d(LOG_TAG, "complete() mShouldComplete=" + mShouldComplete);
        if (mShouldComplete) {
            mShouldComplete = false;
            mOnCompleteCallback.complete();
        }
    }

    @Override
    public void onStart(ViewGroup parent, OnCompleteCallback c) {
        GLog.d(LOG_TAG, "onStart()");
        mOnCompleteCallback = c;
        mShouldComplete = true;
        mH.postDelayed(mCompleteByTimeout, DISCLAIMER_TIMEOUT);
        View view = getView(parent);
        parent.addView(view);
        reportStart();
    }

    private void reportStart() {
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService == null) {
            GLog.d(LOG_TAG, "ismService == null");
            return;
        }
        try {
            GLog.d(LOG_TAG, "disclaimerDisplayed()");
            ismService.disclaimerDisplayed();
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "disclaimerDisplayed() failed");
        }
    }

    @Override
    public void onTerminate() {
        mShouldComplete = false;
    }

    public View getView(ViewGroup parent) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.meaa_disclaimer, parent, false);
        if (logoResId != 0) {
            ImageView logoView = view.findViewById(R.id.disclaimer_logo);
            logoView.setImageResource(logoResId);
        }
        Button accept = view.findViewById(R.id.disclaimer_bt_accept);
        accept.setOnClickListener(v -> {
            GLog.d(LOG_TAG, "Accept button clicked");
            mH.removeCallbacks(mCompleteByTimeout);
            complete();
        });
        return view;
    }

    public void setupLogoData(@VCConstants.BrandConfiguration int brand) {
        switch (brand) {
            case VCConstants.BrandConfiguration.FIAT:
                logoResId = hmi.common.resources.R.drawable.system_ic_logo_fiat;
                break;

            default:
                logoResId = hmi.common.resources.R.drawable.system_ic_logo;
                break;
        }
        GLog.i(LOG_TAG, "Disclaimer resource setted. logoResId=" + logoResId);
    }

    public void tearDown() {
    }
}
