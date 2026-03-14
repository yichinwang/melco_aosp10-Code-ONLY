/**
 * @file       PresetManager.java
 * @brief      This class is for Radio Preset Manager
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This is Radio PresetManager class which
 *        interact with Radio framework for preset functions.
 */
public class PresetManager {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of PresetProfileManager class.
     */
    private ProfileManager mProfileManager;

    /**
     * @brief This is the default constructor for PresetManager.
     * @param sourceNotifications : Instance of SourceNotifications.
     */
    public PresetManager(SiriusxmNotifications sourceNotifications,
                         ProfileManager profileManager) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mProfileManager = profileManager;
        mProfileManager.bindServices();
        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting preset list.
     * @return List : Return preset list.
     */
    public List<SiriusxmPresetInfo> getPresetList() {
        TraceLog.entryLog();
        List<PresetList> newPresetList = mProfileManager.getPresetList();
        List<SiriusxmPresetInfo> presetInfo = new ArrayList<>();
        if (newPresetList != null) {
            presetInfo = addPresetInfo(newPresetList, newPresetList.size());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "newPresetList");
        }
        TraceLog.exitLog();
        return presetInfo;
    }

    /**
     * @brief  This method is called for adding preset information.
     * @return List : Return preset list.
     */
    private List<SiriusxmPresetInfo> addPresetInfo(List<PresetList> newPresetList, int size) {
        List<SiriusxmPresetInfo> presetInfo = new ArrayList<>();
        for (int presetIndex = 0; presetIndex < size; presetIndex++) {
            SiriusxmPresetInfo info = new SiriusxmPresetInfo();
            info.setPresetIndex(newPresetList.get(presetIndex).getPresetIndex());
            PresetList presetList = newPresetList.get(presetIndex);
            if (SiriusxmConstants.PRESET_SOURCE_RADIO == presetList.getSourceType()) {
                info.setSourceType(SiriusxmConstants.PRESET_SOURCE_RADIO);
                info.setBand(newPresetList.get(presetIndex).getBand());
                info.setFrequency(newPresetList.get(presetIndex).getFrequency());
                info.setBroadcastId(newPresetList.get(presetIndex).getBroadcastId());
                info.setIcon(newPresetList.get(presetIndex).getIcon());
                info.setStationName(newPresetList.get(presetIndex).getStationName());
                info.setGenreName(newPresetList.get(presetIndex).getGenreName());
                info.setId(newPresetList.get(presetIndex).getId());
            } else if (SiriusxmConstants.PRESET_SOURCE_SIRIUS == presetList.getSourceType()) {
                info.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
                info.setPresetKey(presetList.getPresetKey());
                info.setPresetIndex(presetList.getPresetIndex());
            } else {
                info.setSourceType(SiriusxmConstants.INVALID_VALUE);
                info.setBand(newPresetList.get(presetIndex).getBand());
                info.setBroadcastId(newPresetList.get(presetIndex).getBroadcastId());
                info.setFrequency(newPresetList.get(presetIndex).getFrequency());
                info.setBroadcastId(newPresetList.get(presetIndex).getBroadcastId());
                info.setIcon(newPresetList.get(presetIndex).getIcon());
                info.setStationName(newPresetList.get(presetIndex).getStationName());
                info.setGenreName(newPresetList.get(presetIndex).getGenreName());
                info.setId(newPresetList.get(presetIndex).getId());
                info.setChannelContent(info.getChannelContent());
            }
            presetInfo.add(info);
        }
        return presetInfo;
    }

    /**
     * @brief  This method is called to store the current channel as preset.
     * @param index : preset number to which the frequency is stored.
     * @param presetType : Type of preset Channel,Away/Home team.
     */
    public int storePreset(int index, int presetType)  {
        TraceLog.entryLog();
        int storeResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (SiriusxmServiceManager.getInstance().storePresetInEmma(index, presetType)
                == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            storeResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "storePresetInEmma failed for index : "
                    + index);
        }
        mLogUtility.info(SiriusServiceLogIds.PRESET_MANAGER_STORE_PRESET, storeResult);
        TraceLog.exitLog();
        return storeResult;
    }

    /**
     * @brief  This method is called for delete preset.
     * @param  index : Preset index.
     * @return int : Delete preset call status.
     */
    public int deletePreset(int index) {
        int apiResult = SiriusxmConstants.ApiResult.RESULT_FAIL;
        TraceLog.entryLog();
        if (SiriusxmServiceManager.getInstance().deletePresetInEmma(index) == SiriusxmConstants
                .ApiResult.RESULT_SUCCESS) {
            apiResult = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "deletePresetInEmma failed for index "
                    + index);
        }
        mLogUtility.info(SiriusServiceLogIds.PRESET_MANAGER_DELETE_PRESET, apiResult);
        TraceLog.exitLog();
        return apiResult;
    }

    /**
     * @brief  This method is called for getting preset list based on visible item count.
     * @param  visibleItemsCount : Preset list visible item count.
     * @return List : Return preset list.
     */
    public synchronized List<SiriusxmPresetInfo> getPresetListVisibleItems(int visibleItemsCount) {
        TraceLog.entryLog();
        List<PresetList> newPresetList = mProfileManager.getPresetList();
        List<SiriusxmPresetInfo> presetInfo = new ArrayList<>();
        if (newPresetList != null) {
            presetInfo = addPresetInfo(newPresetList, visibleItemsCount);
        }
        TraceLog.exitLog();
        return presetInfo;
    }

    /**
     * @brief This method is used to load current profile.
     */
    public void loadCurrentProfile() {
        mProfileManager.loadCurrentProfile();
    }
}
