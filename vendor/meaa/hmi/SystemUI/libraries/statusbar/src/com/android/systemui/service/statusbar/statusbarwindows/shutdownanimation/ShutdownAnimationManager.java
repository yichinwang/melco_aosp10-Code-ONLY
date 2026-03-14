/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.statusbarwindows.shutdownanimation;

import android.annotation.SuppressLint;
import android.content.res.AssetFileDescriptor;
import android.os.RemoteException;

import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarVideoWindow;
import com.android.systemui.service.statusbar.utils.IsmServiceInstanceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

/**
 * Created by artur.menchenko@globallogic.com on 1/9/19.
 */
public final class ShutdownAnimationManager extends MeaaStatusBarVideoWindow {

    private static final String LOG_TAG = ShutdownAnimationManager.class.getSimpleName();

    private int mAnimationResId;

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShutdownAnimationManager INSTANCE = new ShutdownAnimationManager();
    }

    public static ShutdownAnimationManager getInstance() {
        return ShutdownAnimationManager.LazyHolder.INSTANCE;
    }

    private ShutdownAnimationManager() {
    }

    @Override
    protected void complete() {
        if (!mShouldComplete) {
            GLog.d(LOG_TAG, "mShouldComplete == false, ignoring complete report to ISM");
            return;
        }
        try {
            IInfotainmentStateManagerService ismService =
                    IsmServiceInstanceProvider.getInstance().getIsmService();
            if (ismService != null) {
                ismService.shutdownScreenDisplayEnd();
                GLog.d(LOG_TAG, "shutdownScreenDisplayEnd()");
            } else {
                GLog.w(LOG_TAG, "ismService == null");
            }
        } catch (RemoteException e) {
            GLog.w(LOG_TAG, "Request to ISM failed");
        }
        super.complete();
    }

    @Override
    protected String getTag() {
        return LOG_TAG;
    }

    @Override
    protected AssetFileDescriptor getVideoFileAssetFileDescriptor() {
        GLog.i(LOG_TAG, "ShutdownAnimationManager.getVideoFileAssetFileDescriptor() mAnimationResId=" + mAnimationResId);
        if (mAnimationResId != 0) {
            return mContext.getResources().openRawResourceFd(mAnimationResId);
        } else {
            return mContext.getResources().openRawResourceFd(hmi.common.resources.R.raw.r1_shutdown_animation);
        }
    }

    public void tearDown() {
    }

    public final void setupPNetAnimation(@VCConstants.BrandConfiguration int brand,
                                         @VCConstants.VehicleAudioConfiguration int audio) {

        /* TODO: Uncomment me after adding animation for Beats

        if (audio == VCConstants.VehicleAudioConfiguration.BEATS_BRAND_WHITE) {
            mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation_beats;
            invalidateAssets();
        } else { */
        setupAtlAnimation(brand);
        /* TODO: And me too
        }
         */
    }

    public final void setupAtlAnimation(@VCConstants.BrandConfiguration int brand) {
        switch (brand) {
            case VCConstants.BrandConfiguration.FIAT:
                mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation_fiat;
                break;

            case VCConstants.BrandConfiguration.CHRYSLER:
                mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation_chrysler;
                break;

            case VCConstants.BrandConfiguration.JEEP:
                mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation_jeep;
                break;

            case VCConstants.BrandConfiguration.RAM:
                mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation_ram;
                break;

            default:
                mAnimationResId = hmi.common.resources.R.raw.r1_shutdown_animation;
                break;
        }
        invalidateAssets();
    }
}
