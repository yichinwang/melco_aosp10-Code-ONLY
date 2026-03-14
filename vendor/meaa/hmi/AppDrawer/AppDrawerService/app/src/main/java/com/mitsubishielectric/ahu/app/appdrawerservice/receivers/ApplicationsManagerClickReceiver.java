/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder.APP_LABEL;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder.KEY_ERROR_CODE;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;
import com.mitsubishielectric.ahu.app.appdrawerservice.DisabledAppsPopupResources;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by sergii.muzychuk@globallogic.com on 12.11.21.
 */
public class ApplicationsManagerClickReceiver extends BroadcastReceiver {

    private static final String TAG = ApplicationsManagerClickReceiver.class.getSimpleName();
    private int mErrorCode;
    private String mAppLabel;
    private DisabledAppsPopupManager.OnDisablePopupListener mListener;


    @Override
    public void onReceive(Context context, Intent intent) {
        GLog.d(TAG, "onReceive: " + intent);
        showPopup(context, intent.getExtras());
    }

    private void showPopup(Context context, Bundle extras) {
        if (mListener != null) {
            GLog.d(TAG, "showPopup: mListener != null");
            return;
        }
        mErrorCode = extras.getInt(KEY_ERROR_CODE, DisabledAppsPopupManager.AppCode.AVAILABLE.mAppCode);
        mAppLabel = extras.getString(APP_LABEL, "null");
        mListener = new DisabledAppsPopupManager.OnDisablePopupListener() {
            @Override
            public void onReady() {
                GLog.d(TAG, "onReceive: onReady");
                if (mErrorCode == DisabledAppsPopupManager.AppCode.ECALL_ERR.mAppCode ||
                        mErrorCode == DisabledAppsPopupManager.AppCode.ECALL_ACTIVE.mAppCode) {
                    String emergencyAppLabel = AppDrawerApplicationsManager.getInstance()
                            .getEmergencyApplicationLabel();
                    DisabledAppsPopupManager.getInstance()
                            .showPopup(context, mErrorCode, emergencyAppLabel);
                } else {
                    DisabledAppsPopupManager.getInstance()
                            .showPopup(context, mErrorCode, mAppLabel);
                }
            }

            @Override
            public void onClose() {
                GLog.d(TAG, "onReceive: onClose");
                finish(context);
            }

            @Override
            public void onFail() {
                GLog.d(TAG, "onReceive: onFail");
                finish(context);
            }
        };
        DisabledAppsPopupManager.getInstance().setOnDisableAppPopupListener(mListener);
        DisabledAppsPopupManager.getInstance().init(
                context,
                DisabledAppsPopupResources.getLayoutIdToAppCodeMap(),
                DisabledAppsPopupResources.getCloseButtonsIds(),
                DisabledAppsPopupResources.getTextViewPopupBaseMessages()
        );
    }

    private void finish(Context context) {
        int popupCount = DisabledAppsPopupManager.getInstance().getPopupQueueSize();
        GLog.d(TAG, "finish: popupCount = " + popupCount);
        if (popupCount == 0) {
            DisabledAppsPopupManager.getInstance().setOnDisableAppPopupListener(null);
            DisabledAppsPopupManager.getInstance().onDestroy(context);
            mListener = null;
        }
    }
}
