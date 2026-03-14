/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.statusbarwindows.splashscreen;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindow;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleAudioConfiguration.BEATS_BRAND_WHITE;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleSdarsConfiguration.PRESENT;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.VehicleSdarsConfiguration.PRESENT_X;

/**
 * Created by artur.menchenko@globallogic.com on 1/11/19.
 */
public class SplashScreenManager implements MeaaStatusBarWindow {

    private static final String LOG_TAG = SplashScreenManager.class.getSimpleName();
    private static final int SPLASH_SCREEN_DURATION_MS = 1500;
    private static final int LOGO_SCREENS_QUEUE_DEFAULT_CAPACITY = 4;

    private ImageView mView;
    private OnCompleteCallback mOnCompleteCallback;
    private Handler mHandler;
    private HandlerThread mHT;
    private ArrayList<Runnable> mLogoScreenActionsQueue
            = new ArrayList<>(LOGO_SCREENS_QUEUE_DEFAULT_CAPACITY);
    private final ArrayList<Integer> mLogoResIds = new ArrayList<>(LOGO_SCREENS_QUEUE_DEFAULT_CAPACITY);

    private Runnable mCompleteSplashScreen = () -> {
        mOnCompleteCallback.complete();
        IInfotainmentStateManagerService ismService =
                IsmServiceInstanceProvider.getInstance().getIsmService();
        if (ismService == null) {
            GLog.d(LOG_TAG, "ismService == null");
            return;
        }
        try {
            GLog.d(LOG_TAG, "splashScreenDisplayEnd()");
            ismService.splashScreenDisplayEnd();
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "splashScreenDisplayEnd() failed");
        }
    };

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final SplashScreenManager INSTANCE = new SplashScreenManager();
    }

    public static SplashScreenManager getInstance() {
        return SplashScreenManager.LazyHolder.INSTANCE;
    }

    private SplashScreenManager() {
    }

    public void init(Context context) {
        mView = new ImageView(context);
        mHT = new HandlerThread("Splash thread");
        mHT.start();
        mHandler = new Handler(mHT.getLooper());
    }

    @Override
    public void onStart(ViewGroup parent, OnCompleteCallback c) {
        mOnCompleteCallback = c;
        setupLogoSequence();
        proceedLogoQueue();
        parent.addView(mView);
    }

    @Override
    public void onTerminate() {
        for (Runnable r : mLogoScreenActionsQueue) {
            if (r != null) {
                mHandler.removeCallbacks(r);
            }
        }
    }

    public final void setupLogoData(@VCConstants.BrandConfiguration int brand,
                                       @VCConstants.VehicleAudioConfiguration int audio,
                                       @VCConstants.VehicleSdarsConfiguration int sdars) {
        int logoResId;
        mLogoResIds.clear();
        switch (brand) {
            case VCConstants.BrandConfiguration.FIAT:
                if (sdars == PRESENT || sdars == PRESENT_X) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_fiat_with_siriusxm);
                }
                if (audio == BEATS_BRAND_WHITE) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_fiat_with_audio);
                }
                logoResId = hmi.common.resources.R.drawable.systemui_splash_screen_fiat;
                break;

            case VCConstants.BrandConfiguration.CHRYSLER:
                if (sdars == PRESENT || sdars == PRESENT_X) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_chrysler_with_siriusxm);
                }
                if (audio == BEATS_BRAND_WHITE) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_chrysler_with_audio);
                }
                logoResId = hmi.common.resources.R.drawable.systemui_splash_screen_chrysler;
                break;

            case VCConstants.BrandConfiguration.JEEP:
                if (sdars == PRESENT || sdars == PRESENT_X) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_jeep_with_siriusxm);
                }
                if (audio == BEATS_BRAND_WHITE) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_jeep_with_audio);
                }
                logoResId = hmi.common.resources.R.drawable.systemui_splash_screen_jeep;
                break;

            case VCConstants.BrandConfiguration.RAM:
                if (sdars == PRESENT || sdars == PRESENT_X) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_ram_with_siriusxm);
                }
                if (audio == BEATS_BRAND_WHITE) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_ram_with_audio);
                }
                logoResId = hmi.common.resources.R.drawable.systemui_splash_screen_ram;
                break;

            default:
                if (sdars == PRESENT || sdars == PRESENT_X) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_with_siriusxm);
                }
                if (audio == BEATS_BRAND_WHITE) {
                    addLogoResId(hmi.common.resources.R.drawable.systemui_splash_screen_with_audio);
                }
                logoResId = hmi.common.resources.R.drawable.systemui_splash_screen;
                break;
        }
        if (mLogoResIds.isEmpty()) {
            addLogoResId(logoResId);
        }
        GLog.i(LOG_TAG, "Logo screens resources set");
    }

    private void addLogoResId(int logoResId) {
        mLogoResIds.add(logoResId);
        GLog.i(LOG_TAG, "addLogoResId. logoResId=" + logoResId);
    }

    public void tearDown() {
        mHT.quitSafely();
        mHandler = null;
        mHT = null;
    }

    private void setupLogoSequence() {
        mLogoScreenActionsQueue.clear();
        for (int id : mLogoResIds) {
            mLogoScreenActionsQueue.add(new LogoRunnable(id));
        }
        mLogoScreenActionsQueue.add(mCompleteSplashScreen);
        GLog.i(LOG_TAG, "Logo screens queue set");
    }

    private void proceedLogoQueue() {
        if (mLogoScreenActionsQueue.isEmpty()) {
            GLog.i(LOG_TAG, "proceedLogoQueue mLogoScreenActionsQueue is empty");
            return;
        }
        //extract first record and run it immediately
        final Runnable runnable = mLogoScreenActionsQueue.remove(0);
        runnable.run();

        int delay = SPLASH_SCREEN_DURATION_MS;
        for (Runnable runnableLogoScreenAction : mLogoScreenActionsQueue) {
            if (runnableLogoScreenAction != null) {
                mHandler.postDelayed(runnableLogoScreenAction, delay);
                delay += SPLASH_SCREEN_DURATION_MS;
                GLog.i(LOG_TAG, "Logo screen " + runnableLogoScreenAction.toString() + " enqueued.");
            }
        }
    }

    private class LogoRunnable implements Runnable {
        private final int mLogoResId;

        public LogoRunnable(int resId) {
            mLogoResId = resId;
        }

        @Override
        public void run() {
            if (mView != null) {
                mView.setImageResource(mLogoResId);
            }
            GLog.i(LOG_TAG, "Logo splash displayed. mLogoResId=" + mLogoResId+",mView=" + mView);
        }
    }
}
