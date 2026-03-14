/**
 * @file       PresetManager.java
 * @brief      This class is for Radio Preset Manager
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.preset;

import android.content.Context;
import android.media.AudioManager;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioUtils;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This is Radio PresetManager class which
 *        interact with Radio framework for preset functions.
 */
public class PresetManager {

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of RadioAudioManager.
     */
    private RadioAudioManager mRadioAudioManager;

    /**
     * Memeber variable to store object of Context.
     */
    private Context mContext;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable for keeping the instance of ProfileManager class.
     */
    private ProfileManager mProfileManager;

    /**
     * Member variable for keeping the instance of market area.
     */
    private int mMarketArea;

    /**
     * @brief This is the default constructor for PresetManager.
     * @param context : Application context.
     * @param sourceNotifications : Instance of SourceNotifications.
     */
    public PresetManager(Context context, SourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mSourceNotifications = sourceNotifications;
        mContext = context;
        mProfileManager = ProfileManager.getProfileManagerInstance();
        mProfileManager.init(context, mSourceNotifications);
        mProfileManager.bindServices();

        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
            if (mAudioManager == null) {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_IS_NULL, "mAudioManager is null");
            }
        }
        // To get the instance of RadioAudiManager.
        mRadioAudioManager = RadioAudioManager.getRadioAudioManagerInstance();
        mMarketArea = RadioServiceManager.getRadioServiceManagerInstance().getMarketArea();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting preset list.
     * @return List : Return preset list.
     */
    public synchronized List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        List<PresetList> newPresetList = mProfileManager.getPresetList();
        List<PresetInfo> presetInfo = new ArrayList<>();
        if (newPresetList != null) {
            for (int presetIndex = 0; presetIndex < newPresetList.size(); presetIndex++) {
                PresetInfo info = new PresetInfo();
                info.setPresetIndex(newPresetList.get(presetIndex).getPresetIndex());
                PresetList presetList = newPresetList.get(presetIndex);
                if (RadioConstants.PRESET_SOURCE_RADIO == presetList.getSourceType()) {
                    info.setStationinfo(presetList.getStationInfo());
                    info.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
                    info.setBand(presetList.getBand());
                    info.setFrequency(presetList.getFrequency());
                    info.setBroadcastId(presetList.getBroadcastId());
                    info.setIcon(presetList.getIcon());
                    info.setStationName(presetList.getStationName());
                    info.setGenreName(presetList.getGenreName());
                    info.setId(presetList.getId());
                    if (presetList.getStationShortName() != null) {
                        info.setStationShortName(presetList.getStationShortName());
                    }
                } else if (RadioConstants.PRESET_SOURCE_SIRIUS == presetList.getSourceType()) {
                    info.setSourceType(RadioConstants.PRESET_SOURCE_SIRIUS);
                    info.setPresetKey(presetList.getPresetKey());
                    info.setPresetIndex(presetList.getPresetIndex());
                    info.setChannelContent(presetList.getChannelContent());
                } else {
                    info.setSourceType(RadioConstants.INVALID_VALUE);
                    info.setBand(newPresetList.get(presetIndex).getBand());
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
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "newPresetList");
        }
        TraceLog.exitLog();
        return presetInfo;
    }

    /**
     * @brief This method is called to store preset.
     * @param index : Current preset index.
     * @param stationInfo : Current band.
     * @param stationIcon : Station icon.
     */
    public synchronized void storePreset(int index, StationInfo stationInfo, String stationIcon) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.GET_DAB_LINK_STATUS, stationInfo.isDabLink());
        mLogUtility.info(RadioServiceDabLogIds.GET_FM_LINK_STATUS, stationInfo.isFmLink());
        mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_STORE_PRESET_STATION_INFO,
                stationInfo.getStationName());
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "stationInfo.isFmLink() : " + stationInfo.isFmLink()
                + ", stationInfo.isDabLink() :" + stationInfo.isDabLink());
        if ((RadioCommonInfo.getInstance().getSourceType() == RadioConstants.Band.BAND_DAB && stationInfo.isFmLink())
                || ((RadioCommonInfo.getInstance().getSourceType() == RadioConstants.Band.BAND_FM)
                && stationInfo.isDabLink())) {
            ProgramInfo programInfo =
                    RadioFrameworkInterface.getInstance().getLinkProgramInformation();
            if (programInfo != null) {
                stationInfo = RadioObjectConverter.getInstance()
                        .convertToStationInfo(programInfo);
            }
        }

        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB && stationInfo.getDabComponentInfo() != null
                && stationInfo.getDabComponentInfo().getSCIdSType()
                != RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY
                && stationInfo.getDabComponentInfo().getSCIdSType()
                != RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY) {
            StationInfo primaryStationInfo
                    = RadioCommonInfo.getInstance().getPrimaryComponentFromSecondaryStation(stationInfo);
            if (primaryStationInfo != null) {
                stationInfo = primaryStationInfo;
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Matching Primary component not found");
            }

        }

        //Preset saving functionality during announcement.
        if (RadioCommonInfo.getInstance().getAnnouncementStatus() && !stationInfo.isServiceLink()) {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Announcement happens");
            StationInfo activeStationInfo = RadioCommonInfo.getInstance()
                    .getActiveStationInfo();
            if (activeStationInfo != null) {
                mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_ACTIVE_STATION_INFO,
                        activeStationInfo.getStationName());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "activeStationInfo"
                        + activeStationInfo.toString());
                stationInfo = activeStationInfo;
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "activeStationInfo");
            }
        }

        List<PresetList> presetArrayList = mProfileManager.getPresetList();
        if (presetArrayList != null) {
            PresetList presetList = new PresetList();
            mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_STORE_PRESET_STATION_INFO,
                    stationInfo.getStationName());
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "frequency : " + stationInfo.getFrequency()
                    + ", index :" + index);
            mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_STORE_PRESET_SHORT_LABEL,
                    stationInfo.getStationShortName());
            TraceLog.log(Log.DEBUG, RadioConstants.TAG, "storePreset() Short Label "
                    + stationInfo.getStationShortName());
            if (stationInfo.getSourceType() == RadioConstants.PRESET_SOURCE_SIRIUS) {
                presetList.setSourceType(RadioConstants.PRESET_SOURCE_SIRIUS);
            } else if (stationInfo.getSourceType() == RadioConstants.PRESET_SOURCE_RADIO) {
                presetList.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case,invalid type");
            }
            ChannelContent channelContent = stationInfo.getSxmChannelContent();
            presetList.setChannelContent(channelContent);
            presetList.setPresetKey(index);
            presetList.setPresetIndex(index);
            presetList.setStationInfo(stationInfo);
            presetList.setBroadcastId(stationInfo.getBroadcastId());
            StationIdInfo stationIdInfo = stationInfo.getId();
            presetArrayList.set(index - 1, presetList);
            if (stationIdInfo != null) {
                presetList.setBand(stationInfo.getBandMode());
                presetList.setFrequency(stationInfo.getFrequency());
                presetList.setStationName(stationInfo.getStationName());
                presetList.setGenreName(stationInfo.getGenreName());
                presetList.setStationShortName(stationInfo.getStationShortName());
                presetList.setId(stationIdInfo);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "BAND : "
                        + stationIdInfo.getBand() + " Logical ID : "
                        + stationIdInfo.getLogicalid() + "Logical ID  Type: "
                        + stationIdInfo.getLogicalidtype() + " Physical ID  : "
                        + stationIdInfo.getPhysicalid() + " Physical ID  Type: "
                        + stationIdInfo.getPhysicalidtype() + "Short Label : "
                        + stationInfo.getStationShortName());
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "stationIdInfo is null");
            }
            // To play confirmation tone when a preset is stored
            mRadioAudioManager.playConfirmationTone(RadioConstants
                    .confirmationTones.CONFIRMATION_TONE_3);
            //Store data to personal account.
            String presetData = mProfileManager.createMixedPresetJsonData(presetArrayList);
            mProfileManager.savePresetData(presetData);
            mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, index, null);
            mProfileManager.initProfileCache();

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the preset item with acquired station name.
     * @param metaInfo : Metadata information.
     */
    public synchronized void updatePresetItem(MetaInfo metaInfo) {
        TraceLog.entryLog();
        if (metaInfo != null) {
            StationInfo stationInfo = metaInfo.getStationInfo();
            int highlightIndex = RadioCommonInfo.getInstance().getPresetHighlightIndex();
            mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_CURRENT_STATION_INDEX, highlightIndex);
            if (stationInfo != null && stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                    && mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE
                    && !RadioUtils.isNullOrEmpty(stationInfo.getStationName())
                    && !stationInfo.isServiceLink()) {
                // fetch list from personal account to update.
                List<PresetList> currentPresetList = mProfileManager.getPresetList();
                if (currentPresetList != null && highlightIndex != RadioConstants.INVALID_VALUE
                        && highlightIndex < currentPresetList.size()
                        && RadioUtils.isNullOrEmpty(currentPresetList.get(highlightIndex).getStationName())) {
                    //update list in personal account.
                    for (int index = RadioConstants.ZERO_VALUE; index < currentPresetList.size(); index++) {
                        PresetList presetList = currentPresetList.get(index);
                        if (presetList.getFrequency() == stationInfo.getFrequency()) {
                            presetList.setStationName(stationInfo.getStationName());
                            currentPresetList.set(index, presetList);
                        }
                    }
                    //Store data to personal account.
                    try {
                        String presetData = mProfileManager.createMixedPresetJsonData(currentPresetList);
                        mProfileManager.savePresetData(presetData);
                    } catch (JSONException e) {
                        mLogUtility.error(RadioServiceLogIds.CREATE_PRESET_EXCEPTION);
                        TraceLog.exceptionLog(RadioConstants.JSON_EXCEPTION, e);
                    }
                    mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, highlightIndex, null);
                    mProfileManager.initProfileCache();
                }
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "metaInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for delete preset.
     * @param  index : Preset index.
     * @return int : Delete preset call status.
     */
    public synchronized int deletePreset(int index) throws JSONException {
        TraceLog.entryLog();
        List<PresetList> presetArrayList = mProfileManager.getPresetList();
        if (presetArrayList != null) {
            mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_DEL_PRESET, index);
            PresetList presetList = new PresetList();
            presetList.setPresetIndex(index);
            presetList.setSourceType(RadioConstants.INVALID_VALUE);
            StationInfo stationInfo = new StationInfo();
            DabServiceInfo dabServiceInfo  = new DabServiceInfo();
            dabServiceInfo.setLabel(RadioConstants.EMPTY_STRING);
            stationInfo.setDabServiceInfo(dabServiceInfo);
            presetList.setStationInfo(stationInfo);
            //Radio
            presetList.setBand(RadioConstants.INVALID_VALUE);
            presetList.setFrequency(RadioConstants.INVALID_VALUE);
            presetList.setStationName(RadioConstants.EMPTY_STRING);
            presetList.setStationShortName(RadioConstants.EMPTY_STRING);
            presetList.setGenreName(RadioConstants.EMPTY_STRING);
            presetList.setBroadcastId(RadioConstants.INVALID_VALUE);
            StationIdInfo stationIdInfo = new StationIdInfo();
            stationIdInfo.setBand(RadioConstants.INVALID_VALUE);
            stationIdInfo.setPhysicalidtype(RadioConstants.INVALID_VALUE);
            stationIdInfo.setPhysicalid(RadioConstants.INVALID_VALUE);
            stationIdInfo.setLogicalidtype(RadioConstants.INVALID_VALUE);
            stationIdInfo.setLogicalid(RadioConstants.INVALID_VALUE);
            presetList.setId(stationIdInfo);
            ChannelContent channelContent = new ChannelContent();
            channelContent.setChannelNum(RadioConstants.INVALID_VALUE);
            channelContent.setChannelName("");
            channelContent.setChannelLogo("");
            channelContent.setContentType(RadioConstants.INVALID_VALUE);
            channelContent.setWSID(RadioConstants.INVALID_VALUE);
            channelContent.setChannelAvailability(false);
            presetList.setChannelContent(channelContent);
            // sirius
            presetList.setPresetKey(RadioConstants.INVALID_VALUE);
            presetArrayList.set(index - 1, presetList);
            //Store data to personal account.
            String presetData = mProfileManager.createMixedPresetJsonData(presetArrayList);
            mProfileManager.savePresetData(presetData);
            mSourceNotifications.onPresetChanged(RadioConstants.Band.BAND_FM, index, null);
            mProfileManager.initProfileCache();
        }
        TraceLog.exitLog();
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief  This method is called for getting preset list based on visible item count.
     * @param  visibleItemsCount : Preset list visible item count.
     * @return List : Return preset list.
     */
    public synchronized List<PresetInfo> getPresetListVisibleItems(int visibleItemsCount) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_GET_PRESET_LIST_VISIBLE_ITEM, visibleItemsCount);

        List<PresetList> newPresetList = mProfileManager.getPresetList();
        mLogUtility.info(RadioServiceLogIds.PRESET_MNGR_PRESET_LIST, newPresetList.size());
        List<PresetInfo> presetInfo = new ArrayList<>();

        for (int presetIndex = RadioConstants.PRESET_START_INDEX; presetIndex < visibleItemsCount; presetIndex++) {
            PresetInfo info = new PresetInfo();
            if (newPresetList != null && !newPresetList.isEmpty() && newPresetList.size() > presetIndex) {
                info.setPresetIndex(newPresetList.get(presetIndex).getPresetIndex());
                PresetList presetList = newPresetList.get(presetIndex);
                if (RadioConstants.PRESET_SOURCE_RADIO == presetList.getSourceType()) {
                    info.setSourceType(RadioConstants.PRESET_SOURCE_RADIO);
                    info.setBand(newPresetList.get(presetIndex).getBand());
                    info.setFrequency(newPresetList.get(presetIndex).getFrequency());
                    info.setBroadcastId(newPresetList.get(presetIndex).getBroadcastId());
                    info.setIcon(newPresetList.get(presetIndex).getIcon());
                    info.setStationName(newPresetList.get(presetIndex).getStationName());
                    info.setGenreName(newPresetList.get(presetIndex).getGenreName());
                    info.setId(newPresetList.get(presetIndex).getId());
                    info.setChannelContent(newPresetList.get(presetIndex).getChannelContent());
                    if (newPresetList.get(presetIndex).getStationShortName() != null) {
                        info.setStationShortName(newPresetList.get(presetIndex).getStationShortName());
                    }
                } else if (RadioConstants.PRESET_SOURCE_SIRIUS == presetList.getSourceType()) {
                    info.setSourceType(RadioConstants.PRESET_SOURCE_SIRIUS);
                    info.setPresetKey(presetList.getPresetKey());
                    info.setPresetIndex(presetList.getPresetIndex());
                    info.setChannelContent(presetList.getChannelContent());
                } else {
                    info.setSourceType(RadioConstants.INVALID_VALUE);
                    info.setBand(newPresetList.get(presetIndex).getBand());
                    info.setFrequency(newPresetList.get(presetIndex).getFrequency());
                    info.setBroadcastId(newPresetList.get(presetIndex).getBroadcastId());
                    info.setIcon(newPresetList.get(presetIndex).getIcon());
                    info.setStationName(newPresetList.get(presetIndex).getStationName());
                    info.setGenreName(newPresetList.get(presetIndex).getGenreName());
                    info.setId(newPresetList.get(presetIndex).getId());
                    info.setChannelContent(newPresetList.get(presetIndex).getChannelContent());
                    if (newPresetList.get(presetIndex).getStationShortName() != null) {
                        info.setStationShortName(newPresetList.get(presetIndex).getStationShortName());
                    }
                }
                presetInfo.add(info);
            }
        }
        TraceLog.exitLog();

        return presetInfo;
    }

    /**
     * @brief  Method to get preset list with specific index.
     * @param  presetIndex : Index to get preset list from db.
     * @return PresetList : Instance of preset list.
     */
    public PresetList tunePresetList(int presetIndex) {
        return mProfileManager.getPresetWithId(presetIndex);
    }

    /**
     * @brief  Method used to get Preset count.
     * @return int: Returns preset count.
     */
    public int getMixedPresetCount() {
        return mProfileManager.getMixedPresetCount();
    }

    /**
     * @brief This method is called to Save preset count.
     * @param mCount : preset Count .
     */
    public synchronized void savePresetCount(int mCount) {
        mProfileManager.savePresetCount(mCount);
    }
}
