/**
 * @file ShortcutBroadcastReceiver.java
 * @brief This class is used for switching source via shortcut
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Keerthy
 */

package com.mitsubishielectric.ahu.appservice.mediaservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PopupStatus.SHOW;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaScreenManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ShortcutBroadcastReceiver used for switching source via shortcut
 */
public class ShortcutBroadcastReceiver extends BroadcastReceiver {

    /**
     * Constants to get shortcut data from intent
     */
    private static final String EXTRA = "source";

    /**
     * Constants to get shortcut data status from intent
     */
    private static final String SHORTCUT_STATUS = "shortcut_status";

    /**
     * Member variable to keep instance of MediaServiceManager.
     */
    private final MediaServiceManager mMediaServiceManager =
            MediaServiceManager.getMediaServiceManager();

    /**
     * @brief This function is called when source switch broadcast is received.
     * @param intent  : The Intent supplied to switch source
     * @param context : Context
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        if (intent != null) {
            final PendingResult result = goAsync();
            Thread thread = new Thread(() -> {
                synchronized (this) {
                    if (intent.getAction().equals(Constants.SHORTCUT_SWITCH_SOURCE_ACTION)) {
                        boolean status = intent.getBooleanExtra(SHORTCUT_STATUS, false);
                        if (status) {
                            mMediaServiceManager.playConfirmationTone(Constants
                                    .ConfirmationToneTypes.CONFIRMATION_TONE_1);
                        } else {
                            mMediaServiceManager.playConfirmationTone(Constants
                                    .ConfirmationToneTypes.CONFIRMATION_TONE_2);
                        }
                    }
                    if (intent.getAction().equals(Constants.SHORTCUT_ACTION_SWITCH_SOURCE)
                            || intent.getAction().equals(Constants.SHORTCUT_SWITCH_SOURCE_ACTION)) {
                        if (!mMediaServiceManager.isKeySenseEntertainmentMuted()) {
                            String shortcutData = intent.getStringExtra(EXTRA);
                            if (!TextUtils.isEmpty(shortcutData) && TextUtils.isDigitsOnly(shortcutData)) {
                                int source = Integer.parseInt(shortcutData);
                                logUtility.info(MediaServiceLogIds.MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE,
                                        "selected Source : " + source);
                                if (mMediaServiceManager.isMediaServiceReady()) {
                                    if (source == Constants.SourceType.BTA
                                            && mMediaServiceManager.getEmergencyCallInstantStatus()
                                            == Constants.EPhoneCallStatus.STARTED) {
                                        mMediaServiceManager.showEmergencyCallActivePopup(
                                                Constants.ECallModuleType.MEDIA);
                                    } else {
                                        mMediaServiceManager.notifyShortcutSourceSwitch(source);
                                        int currentSource = mMediaServiceManager.getCurrentSource();
                                        String serviceType
                                                = mMediaServiceManager.convertSourceTypeToServiceType(source);
                                        if ((serviceType.equals(Constants.ServiceType.USB_PROJECTION1)
                                                || serviceType.equals(Constants.ServiceType.USB_PROJECTION2))
                                                && mMediaServiceManager.getDeviceConnectionStatus(serviceType)
                                                == Constants.ConnectionStatus.CONNECTED) {
                                            Bundle bundle = new Bundle();
                                            bundle.putInt(Constants.BUNDLE_WIDGET_SOURCE, source);
                                            MediaUtils.sendBroadcastToHmi(context, bundle);
                                            logUtility.info(MediaServiceLogIds
                                                    .MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_NOT_HANDLED);
                                        } else if (source != currentSource) {
                                            mMediaServiceManager.switchSource(source);
                                        } else if (source == Constants.SourceType.CP_PROJECTION
                                                || source == Constants.SourceType.AA_PROJECTION
                                                || source == Constants.SourceType.CL_PROJECTION
                                                || source == Constants.SourceType.BTA) {
                                            Bundle bundle = new Bundle();
                                            bundle.putInt(EXTRA, source);
                                            if (MediaScreenManager.getInstance().getTopActivity()
                                                    != Constants.ScreenName.PHONE) {
                                                MediaUtils.sendBroadcastToHmi(context, bundle);
                                            }
                                        } else {
                                            TraceLog.log(Log.INFO, Constants.TAG, "Invalid source");
                                        }
                                    }
                                } else {
                                    logUtility.info(MediaServiceLogIds.MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_ERROR,
                                            "Media service not ready");
                                }
                            }

                        } else {
                            //Show seatbelt popup
                            mMediaServiceManager.notifyKeySenseMuteStatus(Constants.MuteState.ON, SHOW);
                        }
                    }
                    result.finish();
                }
            });
            thread.start();
        } else {
            logUtility.warn(MediaServiceLogIds.MEDIA_SHORTCUT_SELECTION_SWITCH_SOURCE_NULL);
        }
        TraceLog.exitLog();
    }
}
