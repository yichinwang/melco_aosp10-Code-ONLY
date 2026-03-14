/**
 * @file        VolumePopupManager.java
 * @brief       VolumePopupManager class is for volume popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitez C
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;

import android.content.Context;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager.EVolumeGroup;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief This class contains implementation for VolumePopupManager
 */
public class VolumePopupManager implements VolumeManager.VolumeManagerListener {

    /**
     * String to store trace tag
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Member variable for keeping the instance of VolumePopupManager
     */
    private static VolumePopupManager sVolumePopupManagerInstance;

    /**
     * Member variable for keeping Group icons
     */
    private final EVolumeGroup[] mVolumeGroupOrder = { EVolumeGroup.VOLUME_GROUP_ENTERTAINMENT,
        EVolumeGroup.VOLUME_GROUP_PHONE,
        EVolumeGroup.VOLUME_GROUP_RINGTONE,
        EVolumeGroup.VOLUME_GROUP_NAVIGATION,
        EVolumeGroup.VOLUME_GROUP_VR, };

    /**
     * Member variable for keeping the instance of VolumeManager
     */
    private VolumeManager mVolumeManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * saving current volume levels
     */
    private int[] mCurrentVolumes;

    /**
     * @brief Private constructor to make class singleton
     */
    private VolumePopupManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mCurrentVolumes = new int[] {ITEM_INVALID, ITEM_INVALID, ITEM_INVALID, ITEM_INVALID, ITEM_INVALID};
    }

    /**
     * @brief Method to notify on attached to service
     */
    @Override
    public void onAttachedToService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_VOL_POPUP_ATTACH_SERVICE);
        setVolumeRange(Constants.DEFAULT_INT_VALUE_ZERO, MediaPopupManager.VOLUME_MAX);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify on detached from service
     */
    @Override
    public void onDetachedFromService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_VOL_POPUP_DETACH_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies on drop down clicked
     */
    @Override
    public void onDropDownClick() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_ON_DROP_DOWN_CLICK);
        if (getServiceInterfaceManager().getMediaHmiData().getApplicationType()
                == MediaConstants.ApplicationType.MEDIA_HMI) {
            MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface
                    = getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
            if (mediaHmiSettingsServiceInterface != null) {
                mediaHmiSettingsServiceInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_VOL_POPUP_GET);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onDropDownClick : "
                        + "mediaHmiSettingsServiceInterface is null");
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_COMMON,
                    "onDropDownClick : Not HMI application");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies group volume change
     * @param volumeGroup : Group for which volume is changed
     * @param volumeLevel : Level of volume changed
     */
    @Override
    public void onGroupChangeVolume(int volumeGroup, int volumeLevel) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_GRP_VOL_CHANGE,
                new Integer[] {volumeGroup, volumeLevel});
        if (getServiceInterfaceManager().getMediaHmiData().getApplicationType()
                == MediaConstants.ApplicationType.MEDIA_HMI) {
            if (volumeGroup
                    == AudioModeManager.VOLUME_GROUP_ENTERTAINMENT
                    && MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                    == Constants.MuteState.ON) {
                hideVolumePopup();
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface
                        = getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
                if (mediaHmiSettingsServiceInterface != null) {
                    mCurrentVolumes[volumeGroup] = volumeLevel;
                    TraceLog.log(Log.INFO, TAG, "onGroupChangeVolume volume array"
                            + mCurrentVolumes.toString());
                    int[] volumes = {
                        MediaConstants.ITEM_INVALID,
                        MediaConstants.ITEM_INVALID,
                        MediaConstants.ITEM_INVALID,
                        MediaConstants.ITEM_INVALID,
                        MediaConstants.ITEM_INVALID,
                    };
                    if (volumeGroup < volumes.length) {
                        volumes[volumeGroup] = volumeLevel;
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_COMMON,
                                "onGroupChangeVolume : corrected volumeGroup :" + volumeGroup);
                        mediaHmiSettingsServiceInterface.setVolumeGroupVolLevel(new VolumeData(volumeGroup,
                                volumes, Constants.VolumeRequest.REQ_VOL_POPUP_SET));
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onGroupChangeVolume:"
                            + " mediaHmiSettingsServiceInterface is null");
                }

            }

        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_COMMON,
                    "onGroupChangeVolume : Not HMI application");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize
     * @param context : context of the application
     */
    public void init(Context context) {
        TraceLog.entryLog();
        MediaHmiData mediaHmiData = getServiceInterfaceManager().getMediaHmiData();
        if (mediaHmiData.getApplicationType() == MediaConstants.ApplicationType.MEDIA_HMI) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_INIT);
            mVolumeManager = new VolumeManager(context.getApplicationContext(), this);
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_NOT_VOL_POPUP_MGR_INIT);

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of VolumePopupManager.
     * @return sVolumePopupManagerInstance : Instance of VolumePopupManager.
     */
    public static synchronized VolumePopupManager getInstance() {
        TraceLog.entryLog();
        if (sVolumePopupManagerInstance == null) {
            TraceLog.log(Log.INFO, TAG, "VolumePopupManager instance created");
            sVolumePopupManagerInstance = new VolumePopupManager();
        }
        TraceLog.exitLog();
        return sVolumePopupManagerInstance;
    }

    /**
     * @brief Method to set volume range
     * @param volumeMinValue : Min volume value
     * @param volumeMaxValue : Max volume value
     */
    private void setVolumeRange(int volumeMinValue, int volumeMaxValue) {
        TraceLog.entryLog();
        if (mVolumeManager != null && mVolumeManager.isAttached()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_SET_VOL_RANGE,
                    new Integer[] {volumeMinValue, volumeMaxValue});
            mVolumeManager.setVolumeRange(volumeMinValue, volumeMaxValue);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_SET_VOLUME_RANGE,
                    "setVolumeRange mVolumeManager not attached or null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show volume popup
     * @param volumeGroup : Group for which volume is changed
     * @param volumeLevel : Level of volume changed
     */
    public void showVolumePopup(int volumeGroup, int volumeLevel) {
        TraceLog.entryLog();
        if (mVolumeManager != null && mVolumeManager.isAttached()) {
            TraceLog.log(Log.INFO, TAG, "groupIcon:" + volumeGroup);
            EVolumeGroup activeEVolumeGroup = getActiveEVolumeGroup(volumeGroup);
            if (activeEVolumeGroup != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_SHOW_VOL_POPUP,
                        new Integer[] {volumeGroup, volumeLevel});
                TraceLog.log(Log.INFO, TAG, "activeEVolumeGroup: " + activeEVolumeGroup);
                TraceLog.log(Log.INFO, TAG, "volumeLevel" + volumeLevel);
                int popupStatus = mVolumeManager.getVolumeBarShowState();
                TraceLog.log(Log.INFO, TAG, "showVolumePopup popupStatus" + popupStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_SHOW_VOL_POPUP_ICON,
                        "activeEVolumeGroup:" + activeEVolumeGroup + "popupStatus:" + popupStatus);
                if (popupStatus != MediaConstants.PopupStatus.EXPANDED_VOLUME_POPUP_ACTIVE) {
                    mVolumeManager.showVolumePopup(activeEVolumeGroup, volumeLevel);
                } else {
                    mCurrentVolumes[volumeGroup] = volumeLevel;
                    Integer[] volArray = Arrays.stream(mCurrentVolumes).boxed().toArray(Integer[]::new);
                    TraceLog.log(Log.INFO, TAG, "showVolumePopup volume array" + volArray.toString());
                    showExpandedVolumePopup(volumeGroup, mCurrentVolumes);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "activeEVolumeGroup is null");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SHOW_VOL_POPUP, "showVolumePopup "
                    + "mVolumeManager not attached or null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide volume popup
     */
    public void hideVolumePopup() {
        TraceLog.entryLog();
        if (mVolumeManager != null && mVolumeManager.isAttached()) {
            int popupStatus = mVolumeManager.getVolumeBarShowState();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_HIDE_VOL_POPUP, popupStatus);
            if (popupStatus == MediaConstants.PopupStatus.EXPANDED_VOLUME_POPUP_ACTIVE
                    || popupStatus == MediaConstants.PopupStatus.VOLUME_POPUP_ACTIVE) {
                mVolumeManager.closeVolumePopup();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "hideVolumePopup mVolumeManager" + mVolumeManager);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show expanded volume popup
     * @param currentVolumeGroup : Active volume group
     * @param volumes : Volume of all volume group
     */
    public void showExpandedVolumePopup(int currentVolumeGroup, int[] volumes) {
        TraceLog.entryLog();
        if (mVolumeManager != null && mVolumeManager.isAttached()) {
            TraceLog.log(Log.INFO, TAG, "currentVolumeGroup:" + currentVolumeGroup);
            EVolumeGroup activeEVolumeGroup = getActiveEVolumeGroup(currentVolumeGroup);
            if (activeEVolumeGroup != null) {
                mCurrentVolumes = Arrays.copyOf(volumes, volumes.length);
                TraceLog.log(Log.INFO, TAG, "volumes" + volumes.toString());
                Integer[] volArray = Arrays.stream(volumes).boxed().toArray(Integer[]::new);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_SHOW_EXP_VOL_POPUP_ICON,
                        "activeEVolumeGroup:" + activeEVolumeGroup);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_SHOW_EXP_VOL_POPUP_GROUP_VOLUME,
                        volArray.toString());
                TraceLog.log(Log.INFO, TAG, "eVolumeGroups" + mVolumeGroupOrder.toString());
                volumes = updateVolumeValues(volumes);
                mVolumeManager.showExpandedVolumePopup(activeEVolumeGroup, volumes, mVolumeGroupOrder);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_SHOW_EXP_VOLUME_POPUP,
                        "showExpandedVolumePopup mVolumeManager not attached or null");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_SHOW_EXP_VOLUME_POPUP,
                    "showExpandedVolumePopup mVolumeManager not attached or null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop volume popup callbacks
     */
    public void onStop() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_ON_STOP_ENTRY);
        if (mVolumeManager != null && mVolumeManager.isAttached()) {
            mVolumeManager.onStop();
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_ON_STOP, "onStop mVolumeManager not attached or null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show expanded volume popup
     * @param volumes : Volume of all volume group
     */
    private int[] updateVolumeValues(int[] volumes) {
        int[] updatedVolumeLevel;
        if (volumes != null && volumes.length > AudioModeManager.VOLUME_GROUP_ENTERTAINMENT) {
            updatedVolumeLevel = new int[] {volumes[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT],
                    volumes[AudioModeManager.VOLUME_GROUP_PHONE],
                    volumes[AudioModeManager.VOLUME_GROUP_RINGTONE],
                    volumes[AudioModeManager.VOLUME_GROUP_NAVIGATION],
                    volumes[AudioModeManager.VOLUME_GROUP_VR]};
        } else {
            updatedVolumeLevel = new int[] {ITEM_INVALID, ITEM_INVALID, ITEM_INVALID, ITEM_INVALID, ITEM_INVALID};
        }
        TraceLog.log(Log.INFO, TAG, "updateVolumeValues" + updatedVolumeLevel.toString());
        return updatedVolumeLevel;
    }

    /**
     * @brief  Method to get the singleton instance of service interface class.
     * @return ServiceInterfaceManager : Service interface manager singleton instance.
     */
    private ServiceInterfaceManager getServiceInterfaceManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return ServiceInterfaceManager.getInstance();
    }

    /**
     * Function to get the active eVolume group
     * @param activeGroup : active group
     * @return EVolumeGroup : Volume manager EVolumeGroup enum
     */
    private EVolumeGroup getActiveEVolumeGroup(int activeGroup) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_GET_ACTIVE_GRP_ICON,
                "activeGroup:" + activeGroup);
        EVolumeGroup volumeGroup = null;
        switch (activeGroup) {
            case AudioModeManager.VOLUME_GROUP_ENTERTAINMENT:
                volumeGroup = EVolumeGroup.VOLUME_GROUP_ENTERTAINMENT;
                break;
            case AudioModeManager.VOLUME_GROUP_NAVIGATION:
                volumeGroup = EVolumeGroup.VOLUME_GROUP_NAVIGATION;
                break;
            case AudioModeManager.VOLUME_GROUP_PHONE:
                volumeGroup = EVolumeGroup.VOLUME_GROUP_PHONE;
                break;
            case AudioModeManager.VOLUME_GROUP_VR:
                volumeGroup = EVolumeGroup.VOLUME_GROUP_VR;
                break;
            case AudioModeManager.VOLUME_GROUP_RINGTONE:
                volumeGroup = EVolumeGroup.VOLUME_GROUP_RINGTONE;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "default not handled");
                break;

        }
        TraceLog.log(Log.INFO, TAG, "getActiveEVolumeGroup volume group" + volumeGroup);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOL_POPUP_MGR_GET_ACTIVE_GRP_ICON,
                "volumeGroup:" + volumeGroup);
        TraceLog.exitLog();
        return volumeGroup;
    }
}
