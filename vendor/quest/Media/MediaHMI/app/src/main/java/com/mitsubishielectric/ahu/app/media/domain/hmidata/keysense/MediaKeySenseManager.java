/**
 * @file      MediaKeySenseManager.java
 * @brief     Class to handle Keysense events.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class MediaKeySenseManager {
    /**
     * Member variable for keeping the instance of MediaKeySenseManager
     */
    private static MediaKeySenseManager sInstance;

    /**
     * Media HMI trace log tag.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Variable to store KeySense volume limit status.
     */
    private int mKeySenseVolumeLimitStatus = Constants.KeySenseVolumeLimit.NO_LIMIT;

    /**
     * Variable to store KeySense Entertainment mute status.
     */
    private int mKeySenseEntertainmentMuteStatus = MediaConstants.KeySenseMuteStatus.MUTE_OFF;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Context of application to update shortcut.
     */
    private Context mContext;


    /**
     * Constructor for MediaKeySenseManager
     */
    public MediaKeySenseManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  Method to get static instance of MediaStatusBarManager.
     * @return MediaStatusBarManager : Instance of MediaStatusBarManager.
     */
    public static synchronized MediaKeySenseManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaKeySenseManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialise MediaKeySenseManager.
     * @param context : Context
     */
    public void init(Context context) {
        mContext = context;
    }

    /**
     * @brief to show KeySense Volume Limit Popup.
     */
    public void showKeySenseVolumeLimitPopup() {
        TraceLog.entryLog();
        String title = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_settings_keysense);
        String subTitle = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.vf_text_max_volume_limit_reached);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTON_LESS_WITH_IMG_POPUP);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(title);
        mediaPopupInfo.setPopupMessage(subTitle);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.THREE_SEC_TIMEOUT);
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_VOL_LIMIT_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @param popupId : popup Id
             * @brief Notify popup timeout
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_VOL_LIMIT_POPUP_ID,
                        popupId);
                TraceLog.exitLog();
            }

            /**
             * @param popupId  : popup Id.
             * @param buttonId : button Id.
             * @brief Notify popup button selected
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief to show KeySense Entertainment Mute Popup.
     */
    public void showKeySenseEntertainmentMutePopup() {
        TraceLog.entryLog();
        if (mKeySenseEntertainmentMuteStatus == MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            String title = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_settings_keysense);
            String subTitle = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.vf_text_bucket_seat_belt_unmute);
            MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
            mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.KEY_SENSE_ENT_MUTE);
            mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTON_LESS_WITH_IMG_POPUP);
            mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
            mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
            mediaPopupInfo.setPopupTitle(title);
            mediaPopupInfo.setPopupMessage(subTitle);
            mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT);
            TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                    + "getPopupType : " + mediaPopupInfo.getPopupType());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_MUTE_STATE_POPUP,
                    new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
            MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

                /**
                 * @param popupId : popup Id
                 * @brief Notify popup timeout
                 */
                @Override
                public void onPopupTimeout(int popupId) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MEDIA_LIVE_SHOW_MUTE_POPUP_ID,
                            popupId);
                    TraceLog.exitLog();
                }

                /**
                 * @param popupId  : popup Id.
                 * @param buttonId : button Id.
                 * @brief Notify popup button selected
                 */
                @Override
                public void onButtonSelected(int popupId, int buttonId) {
                }
            });
        } else {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.KEY_SENSE_ENT_MUTE);
            TraceLog.log(Log.WARN, TAG, "Key Sense Entertainment mute off");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get KeySense volume limit status.
     * @return int: KeySenseVolumeLimitStatus.
     */
    public int getKeySenseVolumeLimitStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mKeySenseVolumeLimitStatus;
    }

    /**
     * @brief Method to set KeySense volume limit status.
     * @param keySenseVolumeLimitStatus : status.
     */
    public void setKeySenseVolumeLimitStatus(int keySenseVolumeLimitStatus) {
        TraceLog.entryLog();
        mKeySenseVolumeLimitStatus = keySenseVolumeLimitStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get KeySense entertainment mute status.
     * @return int: KeySenseEntertainmentMuteStatus.
     */
    public int getKeySenseEntertainmentMuteStatus() {
        TraceLog.entryLog();
        int keysenseStatus = RadioConstants.KeySenseMuteStatus.MUTE_OFF;
        if (MediaUtils.isSeven(mContext)) {
            keysenseStatus = mKeySenseEntertainmentMuteStatus;
        }
        mLogUtility.info(DabHmiLogIds.RADIO_KEYSENSE_STATUS, keysenseStatus);
        TraceLog.exitLog();
        return keysenseStatus;
    }

    /**
     * @brief Method to set KeySense entertainment mute status.
     * @param keySenseEntertainmentMuteStatus : status.
     */
    public void setKeySenseEntertainmentMuteStatus(int keySenseEntertainmentMuteStatus) {
        TraceLog.entryLog();
        mKeySenseEntertainmentMuteStatus = keySenseEntertainmentMuteStatus;
        TraceLog.exitLog();
    }
}
