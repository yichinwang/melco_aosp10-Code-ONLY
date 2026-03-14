/*
 * @file      Preset.java
 * @brief     This class is used to categorize the apis used for Preset.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter.getChannelSiriusxmPresetInfo;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.HYPHEN;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INDEX_ONE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INDEX_TWO;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INVALID_INDEX;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INVALID_VALUE;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ZERO_VALUE;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.collection.ArrayMap;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.Favorites;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.PlayableItem;
import com.siriusxm.emma.generated.PresetType;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAiring;
import com.siriusxm.emma.generated.SportsAiringBias;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsEventState;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsAiring;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorStringType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

/**
 * @brief This class is used to categorize the apis used for Preset.
 */
public class Preset extends FwBase {

    /**
     * Constant for keeping key value of preset index.
     */
    private static final String PRESET_DATA_KEY_INDEX = "preset_data_key_index";

    /**
     * Constant for keeping key value of preset item type.
     */
    private static final String PRESET_DATA_KEY_TYPE = "preset_data_key_type";

    /**
     * Constant for keeping the Key value.
     */
    private static final String KEY = "Key : ";

    /**
     * Member variable to store default preset true value.
     */
    private static final String DEFAULT_PRESET_TRUE = "true";

    /**
     * Variable to store object of Handler.
     * For Tracking IDLE STATE
     */
    private Handler mTrackerHandler;

    /**
     * Variable to store object of Runnable.
     */
    private Runnable mTrackerRunnable;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Preset(ServiceManager serviceManager) {
        super(serviceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method used to store the preset to EMMA.
     * @param presetIndex : The key index preset item to be stored.
     * @param type : The type of preset item.
     */
    public int storePreset(int presetIndex, @SiriusxmConstants.PresetItemType int type) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_STORE_ENTRY);
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        StringType key = new StringType(convertIndexToKey(presetIndex));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetIndex + " storePreset:convertIndexToKey:" + key.get());
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        Presets preset = new Presets();
        if (userDataService.getPresets(preset).isSuccessful()) {
            long channelNum = getChannelNumFromList(preset, presetIndex);
            String logMsg = "Channel : " + channelNum + "to be removed from : " + presetIndex;
            TraceLog.log(Log.INFO, TAG, logMsg);
            mLogUtility.info(SiriusServiceLogIds.SXM_CHANNEL_NUM_TO_REMOVE_FROM_SMART_FAVORITES, logMsg);
            if (storePresetForType(type, key)) {
                if (channelNum != SiriusxmConstants.INVALID_VALUE) {
                    removeItemFromFavorite(channelNum);
                }
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
                IpcSiriusxmServiceManager.getInstance().setCurrentStationPresetIndex(presetIndex);
                IpcSiriusxmServiceManager.getInstance().notifyChannelInfoStatus(
                        SiriusxmCommonInfo.getInstance().getCurrentChannelInfo());
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "storePresetForType status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? "StorePreset:FAILED" : "StorePreset:SUCCESS"));
        mLogUtility.info(SiriusServiceLogIds.PRESET_STORE_PRESET,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? "STORE_PRESET_FAILED" : "STORE_PRESET_SUCCESS"));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to fetch updated preset list from EMMA.
     * @param  presetIndex : Index of the item to be fetched from the preset list.
     * @return long : Channel number
     */
    private long getChannelNumFromList(int presetIndex) {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        Presets presets = new Presets();
        long channelNum = SiriusxmConstants.INVALID_VALUE;
        if (userDataService.getPresets(presets).isSuccessful()) {
            channelNum = getChannelNumFromList(presets, presetIndex);
        } else {
            TraceLog.log(Log.INFO, TAG, "Preset list failed to fetch");
        }
        TraceLog.exitLog();
        return channelNum;
    }

    /**
     * @brief  Method to fetch the preset item from the list.
     * @param  presets : Object of Presets.
     * @param  presetIndex : Index of the preset to be deleted from favorites.
     * @return long : Channel number of the item.
     */
    private long getChannelNumFromList(Presets presets, int presetIndex) {
        TraceLog.entryLog();
        VectorStringType keys = presets.getKeys();
        StringType key;
        Presets.Preset preset = null;
        long channelNum = SiriusxmConstants.INVALID_VALUE;
        int size = (int) keys.size();
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_LIST_SIZE, size);
        TraceLog.log(Log.INFO, TAG, "Size : " + size + " PresetIndex : " + presetIndex);
        key = new StringType(convertIndexToKey(presetIndex));
        PresetType presetType = presets.getType(key);
        if (presetType != null) {
            preset = presetType.get();
        }
        if (preset == Presets.Preset.LiveChannel && keyInBank(key)) {
            LiveChannel channel = new LiveChannel();
            if (presets.getLiveChannel(key, channel) == Status.OK) {
                channelNum = channel.channelNumber();
                int channelNumber = (int) channelNum;
                mLogUtility.info(SiriusServiceLogIds.SXM_CHANNEL_NUMBER_IN_PRESET, channelNumber);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Preset type is not Live Channel");
        }

        int counter = getcounterValue(presets, channelNum, keys, size);
        TraceLog.log(Log.INFO, TAG, "Counter values is : " + counter);
        mLogUtility.info(SiriusServiceLogIds.SXM_CHANNEL_COUNT_PRESNT_IN_PRESET, counter);
        if (counter != SiriusxmConstants.ONE_VALUE) {
            channelNum = SiriusxmConstants.INVALID_VALUE;
        }
        TraceLog.exitLog();
        return channelNum;
    }

    /**
     * @brief  This method is used to check whether current bank is equal to profile id.
     * @param  key : Key received from preset.
     * @return boolean : True if bank and id is same, else false.
     */
    private boolean keyInBank(StringType key) {
        TraceLog.entryLog();
        int bank = SiriusxmCommonInfo.getInstance().getAccountId();
        int bankFromKey = getBankFromKey(key.get());
        TraceLog.log(Log.INFO, TAG, "bank : " + bank + " bankFromKey " + bankFromKey);
        TraceLog.exitLog();
        return bank == bankFromKey;
    }

    /**
     * @brief Method to remove item from favorites.
     * @param channelNum : Channel number.
     */
    private void removeItemFromFavorite(long channelNum) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_REMOVE_FAVORITE_ENTRY);
        LiveChannel channel = getLiveChannel(channelNum);
        Favorites favoriteChannels = SiriusxmObjectConverter.getInstance().getFavoritesObject();
        FavoriteItem favItem = new FavoriteItem(channel);
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        StatusCode statusCode = userDataService.removeFavoriteItemAsync(favItem, favoriteChannels);
        if (statusCode.isSuccessful()) {
            TraceLog.log(Log.INFO, TAG, "Item succesfully removed from smartFavorites");
            mLogUtility.info(SiriusServiceLogIds.SXM_SMART_FAVORITES_REMOVAL_SUCCESS, statusCode.isSuccessful());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "userDataService");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to get siriusxm preset info.
     * @return int : Status of the api call will be returned.
     */
    public int getSiriusxmPreset() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_SXMPRESET_ENTRY);
        boolean isSaved = false;
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (SiriusxmCommonInfo.getInstance().getCurrentState()
                == SiriusxmConstants.ServiceState.READY && !SiriusxmCommonInfo.getInstance().getValetMode()
                && SiriusxmCommonInfo.getInstance().getChannelListReady()) {
            isSaved = getDefaultPresetSavedStatus();
            ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos = new ArrayList<>();
            IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
            ArrayList<PlayableItem> playableItems = new ArrayList<>();
            Presets presets = new Presets();
            if (userDataService.getPresets(presets).isSuccessful()) {
                VectorStringType keys = presets.getKeys();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "keys : " + keys.size());
                mLogUtility.info(SiriusServiceLogIds.PRESET_KEY_SIZE, (int) keys.size());
                Preset.initPreset(keys);
                boolean finalIsSaved = isSaved;
                int acntId = SiriusxmCommonInfo.getInstance().getAccountId();
                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "Current account id : " + acntId);
                getActiveSportsTeamsIds(new AsyncResult<ArraySet>() {
                    @Override
                    public void success(ArraySet activeTeamKeys) {
                        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "Current : "
                                + SiriusxmCommonInfo.getInstance().getAccountId() + " acntid : " + acntId);
                        for (int i = SiriusxmConstants.ZERO_VALUE; i < keys.size(); i++) {
                            int currentAccountId = SiriusxmCommonInfo.getInstance().getAccountId();
                            if (acntId != currentAccountId) {
                                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "Current : "
                                        + currentAccountId + " acntid : " + acntId);
                                break;
                            }
                            StringType key = keys.at(i);
                            String presetType = "Presets type at["
                                    + i + "], key:" + keys.at(i).get() + presets.getType(keys.at(i)).get().toString();
                            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetType);
                            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, presetType);
                            handleChannelsAndTeams(key, presets, playableItems, siriusxmPresetInfos, activeTeamKeys);
                        }

                        if (acntId == SiriusxmCommonInfo.getInstance().getAccountId()) {
                            updateListWithImageData(playableItems, siriusxmPresetInfos, acntId);
                            notifyPreset(finalIsSaved);
                        } else {
                            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "Account id is different");
                        }
                    }
                });
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getPresets failed.");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getPresets failed.");
            }
            String result = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL :
                    SiriusxmConstants.API_RESULT_SUCCESS);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSiriusxmPreset status" + result);
            mLogUtility.info(SiriusServiceLogIds.PRESET_GET_PRESETS_STATUS, result);
        } else if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_VALET_MODE);
            isSaved = getDefaultPresetSavedStatus();
            notifyPreset(isSaved);
        } else {
            TraceLog.log(Log.INFO, TAG, "Emma is not ready to get list");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method will get all sports live event and will fetch the active sports team.
     *        This shall return async set with all active sports team keys.
     * @param arraySetAsyncResult : Callback object.
     */
    private void getActiveSportsTeamsIds(AsyncResult<ArraySet> arraySetAsyncResult) {
        TraceLog.entryLog();
        ISportsService sportsService = ServiceUtil.getSportsService(getServiceManager());
        ArraySet<String> set = new ArraySet<>();
        VectorSportsEvent vectorSportsEvents = new VectorSportsEvent();
        StatusCode statusCode = sportsService.getSportsLiveEventListAsync(vectorSportsEvents);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO,
                "getSportsLiveEventListAsync : Status :" + statusCode.getMStatusCode());
        if (statusCode.isSuccessful()) {
            int vectorSportsEventsSize = (int) vectorSportsEvents.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getActiveSportsTeamsIds : SportsEvent count : " + vectorSportsEventsSize);
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO,
                    "getActiveSportsTeamsIds : SportsEvent count" + vectorSportsEventsSize);
            if (vectorSportsEventsSize > 0) {
                AsyncResult<String> callBack =
                        getActiveSportsTeamsIdsCallBack(vectorSportsEventsSize * INDEX_TWO,
                                set, arraySetAsyncResult);
                for (int i = 0; i < vectorSportsEventsSize; i++) {
                    boolean isTunable = canTuneSportsEvent(vectorSportsEvents.at(i));
                    getSportsTeamIds(vectorSportsEvents.at(i), true, callBack, isTunable);
                    getSportsTeamIds(vectorSportsEvents.at(i), false, callBack, isTunable);
                }
            } else {
                arraySetAsyncResult.success(set);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getActiveSportsTeamsIds : getSportsLiveEventListAsync status : failed");
            arraySetAsyncResult.success(set);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get active sports team from each sports event.
     * @param sportsEvent : EMMA object for sports event.
     * @param awayTeam    : Boolean which point away team or not.
     * @param callBack    : Callback object.
     * @param isTunable   : varibale to identify sports team is tunable or not.
     */
    private void getSportsTeamIds(SportsEvent sportsEvent, boolean awayTeam,
                                  AsyncResult<String> callBack, boolean isTunable) {
        TraceLog.entryLog();
        SportsEventState sportsEventState = sportsEvent.state().get();
        String apiName;
        if (awayTeam) {
            apiName = "getAwayTeamAsync: ";
        } else {
            apiName = "getHomeTeamAsync: ";
        }
        boolean canTuneSportsTeam = isTunable && (sportsEventState == SportsEventState.InProgress
                || sportsEventState == SportsEventState.Pregame
                || sportsEventState == SportsEventState.Final);
        apiName += " game state: " + sportsEventState.toString() + " canTuneSportsTeam:" + canTuneSportsTeam + " ";
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "getSportsTeamIds()" + apiName);
        if (canTuneSportsTeam) {
            String finalApiName = apiName;
            SportsTeam sportsTeam = new SportsTeam() {
                @Override
                public void onResult() {
                    super.onResult();
                    if (!isNull()) {
                        TraceLog.log(Log.INFO, TAG, finalApiName + status().toString() + teamKey());
                        if (status() == AsyncStatus.OK) {
                            callBack.success(teamKey());
                        } else {
                            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "getSportsTeamIds : team key is null");
                            callBack.success(null);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Sports Team object is null");
                    }
                }
            };
            if (awayTeam) {
                sportsEvent.getAwayTeamAsync(sportsTeam);
            } else {
                sportsEvent.getHomeTeamAsync(sportsTeam);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "inactive since team not tunable");
            callBack.success(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the callback for sports teams.
     * @param totalCount : Total async callback count for sports teams.
     * @param set        : Set object to update the sports team key.
     * @param arraySetAsyncResult : Callback object.
     * @return AsyncResult : Callback object.
     */
    private AsyncResult<String> getActiveSportsTeamsIdsCallBack(long totalCount, ArraySet<String> set,
                                                                AsyncResult<ArraySet> arraySetAsyncResult) {
        Counter counter = new Counter(totalCount);
        return new AsyncResult<String>() {
            @Override
            public void success(String value) {
                if (value != null) {
                    set.add(value);
                }
                counter.incrementCount();
                if (counter.isLimitReached()) {
                    TraceLog.log(Log.INFO, TAG, set.toString());
                    arraySetAsyncResult.success(set);
                }
            }
        };
    }

    /**
     * @brief This method is used to handle the team snd channel contents.
     * @param key                 : Key of the item.
     * @param presets             : Presets object.
     * @param playableItems       : Playable items object.
     * @param siriusxmPresetInfos : List of SiriusxmPresetInfo.
     * @param activeTeamKeys      : Active team key set.
     */
    private void handleChannelsAndTeams(StringType key, Presets presets, ArrayList<PlayableItem>
            playableItems, ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos, ArraySet activeTeamKeys) {
        boolean keyInBankStatus = keyInBank(key);
        TraceLog.log(Log.INFO, TAG, "handleChannelsAndTeams" + keyInBankStatus);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_HANDLE_CHANNEL_AND_TEAM, keyInBankStatus);
        if (keyInBankStatus) {
            handleChannelTypes(key, presets, playableItems, siriusxmPresetInfos, activeTeamKeys);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleChannelsAndTeams : Key Not found");
        }
    }

    /**
     * @brief  This method is used to get siriusxm preset info.
     * @return int : Status of the api call will be returned.
     */
    public int getValetPreset() {
        boolean isSaved;
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (SiriusxmCommonInfo.getInstance().getCurrentState()
                == SiriusxmConstants.ServiceState.READY && SiriusxmCommonInfo.getInstance()
                .getPresetIsDefault() == SxmConstants.DefaultPreset.TRUE) {
            isSaved = getDefaultPresetSavedStatus();
            notifyPreset(isSaved);
            TraceLog.log(Log.INFO, TAG, "Get valet Preset invoked");
        } else {
            updateValetPresetWithImage(getSiriusPresetData());
        }
        return status;
    }

    /**
     * @brief  This method is used to get the original preset list.
     * @return ArrayList : List of type SiriusxmPresetInfo.
     */
    private ArrayList<SiriusxmPresetInfo> getSiriusPresetData() {
        ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
        List<PresetList> presetList = profileManager.getOriginalPresetData();
        ArrayList<SiriusxmPresetInfo> siriusxmPresetInfo = new ArrayList<>();
        for (int index = SiriusxmConstants.ZERO_VALUE; index < presetList.size(); index++) {
            if (presetList.get(index).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                siriusxmPresetInfo.add(convertToPreset(presetList.get(index)));
            }
        }
        return siriusxmPresetInfo;
    }

    /**
     * @brief  This method is used to convert Siriusxm preset info object to radio preset info.
     * @return PresetInfo : Radio preset info.
     */
    private SiriusxmPresetInfo convertToPreset(PresetList list) {
        TraceLog.entryLog();
        SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
        SiriusxmPresetInfo presetInfo = new SiriusxmPresetInfo();
        if (list != null) {
            presetInfo.setPresetIndex(list.getPresetIndex());
            presetInfo.setBand(list.getBand());
            presetInfo.setFrequency(list.getFrequency());
            presetInfo.setBroadcastId(list.getBroadcastId());
            presetInfo.setGenreName(list.getGenreName());
            presetInfo.setIcon(list.getIcon());
            presetInfo.setStationName(list.getStationName());
            presetInfo.setPresetKey(list.getPresetKey());
            StationIdInfo stationIdInfo = new StationIdInfo();
            stationIdInfo.setBand(list.getBand());
            if (list.getId() != null) {
                stationIdInfo.setPhysicalidtype(list.getId().getPhysicalidtype());
                stationIdInfo.setLogicalid(list.getId().getLogicalid());
                stationIdInfo.setBand(list.getId().getBand());
                stationIdInfo.setLogicalidtype(list.getId().getLogicalidtype());
                stationIdInfo.setPhysicalidtype(list.getId().getLogicalidtype());
            }
            presetInfo.setId(stationIdInfo);
            SiriusxmChannelContent sxmChannelContent = list.getChannelContent();
            if (sxmChannelContent != null) {
                if (sxmChannelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                    channelContent.setChannelName(sxmChannelContent.getHomeTeamAbvn());
                    channelContent.setChannelLogo(sxmChannelContent.getHomeTeamLogo());
                    channelContent.setHomeTeamId(sxmChannelContent.getHomeTeamId());
                    channelContent.setHomeTeamLeague(sxmChannelContent.getHomeTeamLeague());
                    channelContent.setHomeTeamKey(sxmChannelContent.getHomeTeamKey());
                } else {
                    channelContent.setChannelLogo(sxmChannelContent.getChannelLogo());
                    channelContent.setChannelName(sxmChannelContent.getChannelName());
                }
                channelContent.setWSID(sxmChannelContent.getWSID());
                channelContent.setChannelAvailability(sxmChannelContent.getChannelAvailability());
                channelContent.setContentType(sxmChannelContent.getContentType());
                channelContent.setChannelNum(sxmChannelContent.getChannelNum());
                channelContent.setIsMature(sxmChannelContent.isMature());
                presetInfo.setChannelContent(channelContent);
            }
            presetInfo.setSourceType(list.getSourceType());
        }
        TraceLog.exitLog();
        return presetInfo;
    }

    /**
     * @brief Method to notify the preset when preset is stored.
     * @param isSaved : Store status.
     */
    private void notifyPreset(boolean isSaved) {
        // Fix for CACDF-26985.
        TraceLog.log(Log.INFO, TAG, "notifyPreset" + isSaved);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_NOTIFY_PRESET_IS_SAVED, isSaved);
        if (isSaved) {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifySiriusxmPresetList(new ArrayList<>());
        } else {
            TraceLog.log(Log.INFO, TAG, "Save status is not sucess");
        }
    }

    /**
     * @brief This method is to add sports team to EMMA.
     * @param key : Key of type string.
     * @param stringAsyncResult : Callback object.
     * @param dataToBeReturned : Combined object of key.
     */
    private void getSportsTeam(@NonNull String key,
                               @NonNull AsyncResult<SportsTeam> stringAsyncResult,
                               Object dataToBeReturned) {
        ISportsService service = ServiceUtil.getSportsService(getServiceManager());
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                if (status() == AsyncStatus.OK) {
                    stringAsyncResult.notifySuccess(this, dataToBeReturned);
                } else {
                    stringAsyncResult.notifySuccess(null, dataToBeReturned);
                }
            }
        };
        service.getTeamByKeyAsync(sportsTeam, new StringType(key)).isSuccessful();
    }

    /**
     * @brief This method is used to handle the channel types.
     * @param key : Info key
     * @param presets : Object of Presets class.
     * @param playableItems : List of playable items.
     * @param siriusxmPresetInfos : List of preset information.
     * @param activeTeamKeys : Active sports team key list.
     */
    private void handleChannelTypes(StringType key, Presets presets, ArrayList<PlayableItem> playableItems,
                                    ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos, ArraySet activeTeamKeys) {
        Presets.Preset preset = presets.getType(key).get();
        String presetItem = "";
        if (preset == Presets.Preset.LiveChannel) {
            LiveChannel channel = new LiveChannel();
            if (presets.getLiveChannel(key, channel) == Status.OK) {
                SiriusxmPresetInfo siriusxmPresetInfo = getChannelSiriusxmPresetInfo(key, channel);
                if (siriusxmPresetInfo.getChannelContent() != null) {
                    presetItem = KEY + key.get() + "CN : " + channel.channelNumber() + "Sid : "
                            + channel.channelSid() + "Signal : " + checkSignalAvailability() + "xL : "
                            + siriusxmPresetInfo.getChannelContent().isMature();
                    boolean availability = checkAvailability(siriusxmPresetInfo.getChannelContent());
                    TraceLog.log(Log.INFO, TAG, "checkAvailability availability" + availability);
                    if (channel.channelNumber() == ZERO_VALUE) {
                        TraceLog.log(Log.INFO, TAG, "channel number is zero");
                        ArrayList<SiriusxmPresetInfo> previousPresetInfo = getSiriusPresetData();
                        for (SiriusxmPresetInfo prevListdata : previousPresetInfo) {
                            if (prevListdata.getPresetKey() == siriusxmPresetInfo.getPresetKey()) {
                                TraceLog.log(Log.INFO, TAG,
                                        "prev presetinfo key and new preset info key same");
                                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_HANDLE_CHANNEL_TYPE_SAME_KEY);
                                SiriusxmChannelContent content = siriusxmPresetInfo.getChannelContent();
                                content.setChannelName(prevListdata.getChannelContent().getChannelName());
                                content.setChannelAvailability(availability);
                                content.setChannelAvailable(siriusxmPresetInfo.getChannelContent()
                                        .getChannelAvailable());
                                content.setChannelNum(prevListdata.getChannelContent().getChannelNum());
                                siriusxmPresetInfo.setChannelContent(content);
                            }
                        }
                    }
                    if (siriusxmPresetInfo.getChannelContent().getChannelNum() != ZERO_VALUE) {
                        siriusxmPresetInfos.add(siriusxmPresetInfo);
                        playableItems.add(channel);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Empty string passed");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Preset info channel content is null");
                }
            }
        } else if (preset == Presets.Preset.SportsTeam) {
            SportsTeam team = new SportsTeam();
            if (presets.getSportsTeam(key, team) == Status.OK) {
                presetItem = KEY + key.get() + "ST : " + team.name();
                // 15/11/19 Delete SportsTeam logic should be implemented after QA answer.
                SiriusxmPresetInfo siriusxmPresetInfo = getSportsSiriusxmPresetInfo(key, team, activeTeamKeys);
                siriusxmPresetInfos.add(siriusxmPresetInfo);
                playableItems.add(team);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Unhandled channel type");
        }
        TraceLog.log(Log.INFO, TAG, presetItem);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "handleChannelTypes()" +  presetItem);
    }

    /**
     * @brief  This method is used to get status of the Default Preset
     * @return boolean : Status of default preset
     */
    private boolean getDefaultPresetSavedStatus() {
        boolean isSaved = false;
        setDefaultStatus();
        if (SiriusxmCommonInfo.getInstance().getPresetIsDefault() == SxmConstants.DefaultPreset.TRUE) {
            ArrayMap<Long, Long> defaultList = new ArrayMap<>();
            // start - Default preset list.
            defaultList.put(3L, 13L);
            defaultList.put(7L, 46L);
            defaultList.put(11L, 16L);
            defaultList.put(15L, 140L);
            defaultList.put(18L, 132L);
            // end - Default preset list.
            isSaved = saveDefaultPreset(defaultList);
            ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
            TraceLog.log(Log.INFO, TAG, "Default preset saved and status is " + isSaved);
            // Fix for CACDF-26985.
            if (isSaved && profileManager != null) {
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.FALSE);
                profileManager.setIsPresetDefault(false);
            } else {
                if (profileManager != null) {
                    profileManager.setIsPresetDefault(true);
                }
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.TRUE);
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_DEFAULT_PRESET_STORE_STATUS, isSaved);
        } else if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_VALET_MODE);
            updateValetPresetWithImage(getSiriusPresetData());
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid getDefault");
        }
        return isSaved;
    }

    /**
     * @brief Method to set default preset status.
     */
    private void setDefaultStatus() {
        ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
        if (profileManager != null) {
            String isPresetDefault = profileManager.getIsPresetDefault();
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_SIRIUSXM_PRESET,
                    "getIsPresetDefault status: " + isPresetDefault);
            if (isPresetDefault != null && DEFAULT_PRESET_TRUE.equalsIgnoreCase(isPresetDefault)) {
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.TRUE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ProfileManager is null");
        }
    }

    /**
     * @brief  This method is used to check the availability of channels.
     * @param  channelContent : Object of SiriusxmChannelContent.
     * @return boolean : True if channel available, else false.
     */
    private boolean checkAvailability(SiriusxmChannelContent channelContent) {
        boolean availability = false;
        if (!channelContent.getChannelAvailability() && !channelContent
                .isSubscribed() && channelContent.getChannelAvailable()) {
            availability = true;
        } else if (!channelContent.isSubscribed() && channelContent
                .isFreeToAir() && channelContent.getChannelAvailable()) {
            availability = true;
        } else if (!channelContent.getChannelAvailable()) {
            availability = false;
        } else if (channelContent.getChannelAvailability() || channelContent.getChannelAvailable()) {
            availability = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "Channel is unavailable");
        }
        String message = "Channel availability for channel : "
                + channelContent.getChannelNum()
                + channelContent.getChannelAvailability() + "Available : "
                + channelContent.getChannelAvailable();
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, message);
        return availability;
    }

    /**
     * @brief  This method is used to get sports preset info.
     * @param  key  : The preset key.
     * @param  team : The sports team.
     * @param activeTeamKeys : Active sports team keys.
     * @return SiriusxmPresetInfo : The siriusxm preset info item.
     */
    private SiriusxmPresetInfo getSportsSiriusxmPresetInfo(StringType key, SportsTeam team,
                                                           @NonNull ArraySet activeTeamKeys) {
        SiriusxmPresetInfo siriusxmPresetInfo = new SiriusxmPresetInfo();
        siriusxmPresetInfo.setPresetIndex(getIndexFromKey(key.get()));
        siriusxmPresetInfo.setPresetKey(getIndexFromKey(key.get()));
        siriusxmPresetInfo.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        SiriusxmChannelContent content = new SiriusxmChannelContent();
        content.setContentType(SiriusxmConstants.ChannelType.SPORTS);
        LiveChannel channel = new LiveChannel();
        String teamKey = team.teamKey();
        Status channelStatus = team.getChannel(channel);
        boolean channelIsNull = channel.isNull();
        boolean getChannelSuccess = channelStatus == Status.OK;
        boolean isActive = false;
        boolean deviceSubscribed = SiriusxmCommonInfo.getInstance().getSubscriptionStatus()
                == SiriusxmConstants.SubscriptionStatus.SUBSCRIBED;
        if (getChannelSuccess && !channelIsNull) {
            content.setWSID((int) channel.channelSid());
            content.setChannelNum(channel.channelNumber());
            SiriusxmObjectConverter.getChannelAvailabilityUpsellStatus(channel, content);
            content.setChannelAvailable(channel.isInLineup());
            content.setArtist(SiriusxmObjectConverter.getArtistFromLiveChannel(channel));
            content.setChannelName(channel.shortName());
            content.setChannelDescription(channel.shortDescription());
            content.setIsMature(channel.isMature() && SiriusxmCommonInfo.getInstance().isBlockExplicit());
            content.isSubscribed(channel.isSubscribed());
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Team.getChannel failed" + channelStatus.toString());
            mLogUtility.warn(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT,
                    "Team.getChannel failed" + channelStatus.toString());
        }
        if (deviceSubscribed) {
            if (getChannelSuccess) {
                if (content.getChannelAvailability()) {
                    isActive = activeTeamKeys.contains(teamKey);
                }
            } else {
                isActive = activeTeamKeys.contains(teamKey);
            }
        }
        String abbreviation = team.abbreviation();
        String message = "Abv:" + abbreviation
                + " DevSub:" + deviceSubscribed
                + " GetCh:" + getChannelSuccess
                + " ChStatus:" + channelStatus.toString()
                + " ChIsNul:" + channelIsNull
                + " ChSub:" + channel.isSubscribed()
                + " ChAvail:" + channel.isChannelAvailable()
                + " Active:" + isActive;
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, message);
        content.setHomeTeamAbvn(abbreviation);
        content.setHomeTeamId(team.teamId());
        content.setHomeTeamLeague(team.leagueId());
        content.setHomeTeamName(team.name());
        content.setHomeTeamKey(teamKey);
        content.setChannelAvailability(isActive);
        siriusxmPresetInfo.setChannelContent(content);
        return siriusxmPresetInfo;
    }

    /**
     * @brief This method is used to update the list with image data.
     * @param playableItems       : The emma object to be called for image data.
     * @param siriusxmPresetInfos :  The list of preset.
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    private void updateListWithImageData(ArrayList<PlayableItem> playableItems,
                                         final ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos, int acntId) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_UPDATE_LIST_WITH_IMAGEDATA_ENTRY);
        int size = siriusxmPresetInfos.size();
        final Counter counter = new Counter(size);
        AsyncResult<String> result = new AsyncResult<String>() {
            @Override
            public void success(String value, Object data) {
                Bundle bundle = (Bundle) data;
                if (bundle != null) {
                    int indexSaved = bundle.getInt(PRESET_DATA_KEY_INDEX, INVALID_INDEX);
                    int savedType = bundle.getInt(PRESET_DATA_KEY_TYPE, INVALID_VALUE);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "PRESET_DATA_KEY_TYPE " + savedType
                                    + "PRESET_DATA_KEY_INDEX" + indexSaved
                                    + ", Uri: " + value);
                    updateChannelLogo(savedType, indexSaved, value, siriusxmPresetInfos);
                    counter.incrementCount();
                    if (counter.isLimitReached()) {
                        storePresetInfo(siriusxmPresetInfos, acntId);
                    }
                }
            }

        };
        if (size == SiriusxmConstants.INDEX) {
            result.success(null, getPresetLogoBundle(INVALID_INDEX, INVALID_VALUE));
        } else {
            setPresetItem(playableItems, size, result);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  The method used to save the channelllogo in sxm preset infos.
     * @param  savedType : Preset data key type
     * @param  indexSaved : Preset data key index
     * @param  value : String value
     * @param siriusxmPresetInfos : Preset Info
     */
    private void updateChannelLogo(int savedType, int indexSaved,
                                   String value, ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos) {
        if (siriusxmPresetInfos != null
                && (!siriusxmPresetInfos.isEmpty())
                && siriusxmPresetInfos.get(indexSaved).getChannelContent() != null) {
            if (savedType == SxmConstants.PresetContentType.CHANNEL) {
                siriusxmPresetInfos.get(indexSaved).getChannelContent().setChannelLogo(value);
            } else if (savedType == SxmConstants.PresetContentType.SPORTS_TEAM) {
                siriusxmPresetInfos.get(indexSaved).getChannelContent().setHomeTeamLogo(value);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "PRESET_DATA_KEY_TYPE undefined");
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO,
                    "updateChannelLogo(): siriusxmPresetInfos is null");
        }
    }

    /**
     * @brief The method to set items in preset list.
     * @param playableItems : Arraylist of playable items
     * @param size : Preset info size
     * @param result : Asyncresult Object
     */
    private void setPresetItem(ArrayList<PlayableItem> playableItems, int size,
                               AsyncResult<String> result) {
        for (int index = 0; index < size; index++) {
            if (playableItems.get(index) instanceof LiveChannel) {
                saveChannelLogoTo((LiveChannel) playableItems.get(index), result, index);
            } else if (playableItems.get(index) instanceof SportsTeam) {
                saveSportsTeamLogoTo((SportsTeam) playableItems.get(index), result, index);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Preset item undefined");
            }
        }

    }

    /**
     * @bried The method to set sxm preset infos.
     * @param siriusxmPresetInfos : List of type SiriusxmPresetInfos
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    private void storePresetInfo(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos, int acntId) {
        ArrayList<SiriusxmPresetInfo> previousPresetInfo = getSiriusPresetData();
        for (SiriusxmPresetInfo info : siriusxmPresetInfos) {
            TraceLog.log(Log.INFO, TAG, "Notifying preset list " + info);
        }
        if (compareLists(previousPresetInfo, siriusxmPresetInfos)) {
            storeDefaultPreset(siriusxmPresetInfos, acntId);
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "preset content same as previous");
            TraceLog.log(Log.INFO, TAG, "preset content same as previous");
        }
    }

    /**
     * @brief  This method is used to compare the preset lists.
     * @param  prevList : Previous list saved in common info.
     * @param  newList : New list fetched from EMMA/
     * @return boolean : Return value.
     */
    public boolean compareLists(List<SiriusxmPresetInfo> prevList, List<SiriusxmPresetInfo> newList) {
        boolean status = false;
        if (prevList.size() == newList.size()) {
            for (SiriusxmPresetInfo newListdata : newList) {
                for (SiriusxmPresetInfo prevListdata : prevList) {
                    status = compareItemContent(prevListdata, newListdata);
                    if (status) {
                        break;
                    }
                }
                if (status) {
                    break;
                }
            }
        } else {
            status = true;
        }
        return status;
    }

    /**
     * @brief  This method is used to compare the contents
     * @param  oldContent : Old SiriusxmChannelContent.
     * @param  newContent : New SiriusxmChannelContent
     * @return boolean : Return status.
     */
    private boolean compareItemContent(SiriusxmPresetInfo oldContent, SiriusxmPresetInfo
            newContent) {
        boolean status = false;
        if (newContent.getChannelContent().getContentType() == SiriusxmConstants.ChannelType.SPORTS && oldContent
                .getChannelContent().getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
            if (newContent.getChannelContent().getHomeTeamKey()
                    .equals(oldContent.getChannelContent().getHomeTeamKey())) {
                if (newContent.getChannelContent().getChannelAvailability()
                        != oldContent.getChannelContent().getChannelAvailability()) {
                    status = true;
                } else {
                    status = false;
                }
            }
        } else if (newContent.getChannelContent().getContentType() == SiriusxmConstants.ChannelType.LIVE && oldContent
                .getChannelContent().getContentType() == SiriusxmConstants.ChannelType.LIVE) {
            status = compareChannelContent(newContent, oldContent);
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid content");
        }
        return status;
    }

    /**
     * @brief  This method is used to compare the contents
     * @param  oldContent : Old SiriusxmChannelContent.
     * @param  newContent : New SiriusxmChannelContent
     * @return boolean : Return status.
     */
    private boolean compareChannelContent(SiriusxmPresetInfo newContent, SiriusxmPresetInfo
            oldContent) {
        boolean status = false;
        if (newContent.getChannelContent().getChannelNum() == oldContent.getChannelContent().getChannelNum()
                || newContent.getPresetKey() == oldContent.getPresetKey()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_COMPARE_CHANNEL_CONTENT_CHANNEL_NUMBER_SAME);
            if (newContent.getChannelContent().isMature() != oldContent.getChannelContent().isMature()
                    || newContent.getChannelContent().getChannelAvailability()
                    != oldContent.getChannelContent().getChannelAvailability()) {
                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_COMPARE_CHANNEL_CONTENT_CHANNEL_CONTENT_DIFFERENT);
                status = true;
            } else {
                status = false;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Channel num not equals");
        }
        return status;
    }

    /**
     * @brief This method is called to set the default siriusxm preset info to the list.
     * @param siriusxmPresetInfos : List of type SiriusxmPresetInfo.
     * @param acntId : Account id received while fetching preset from EMMA.
     */
    private void storeDefaultPreset(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos, int acntId) {
        Context context = SiriusxmServiceManager.getInstance().getContext();
        if (context != null) {
            mLogUtility.info(SiriusServiceLogIds.PRESET_STORE_DEFAULT_PRESET_CALLED);
            ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
            profileManager.setDefaultPresetList(siriusxmPresetInfos, acntId);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "storeDefaultPreset context null");
        }
    }

    /**
     * @brief This method is called to save the channel logo.
     * @param liveChannel : The live channel object from emma.
     * @param result      : The callback object for result.
     * @param index       : The index of preset item.
     */
    private void saveChannelLogoTo(LiveChannel liveChannel,
                                   final AsyncResult<String> result,
                                   int index) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_SAVE_CHANNEL_LOGO_ENTRY);
        Bundle bundle = getPresetLogoBundle(index, SxmConstants.PresetContentType.CHANNEL);
        LiveChannel channelObject = new LiveChannel();
        new UserData().getChannelByChannelSid(channelObject, new UInt(liveChannel.channelSid()));
        FwImages.getChannelLogo(channelObject, result, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to save the sports team logo.
     * @param sportsTeam  : The sports team emma object.
     * @param result      : The callback object for result.
     * @param index       : The index of preset item.
     */
    private void saveSportsTeamLogoTo(SportsTeam sportsTeam,
                                      final AsyncResult<String> result,
                                      int index) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_SAVE_SPORTSTEAM_LOGO_ENTRY);
        AsyncResult<SportsTeam> sportsTeamAsyncResult = new AsyncResult<SportsTeam>() {
            @Override
            public void success(SportsTeam value) {
                String presetType = "Preset team new object for ";
                Bundle bundle = getPresetLogoBundle(index, SxmConstants.PresetContentType.SPORTS_TEAM);
                if (value != null) {
                    presetType += value.name();
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetType);
                    mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, "saveSportsTeamLogoTo()" + presetType);
                    FwImages.getSportsTeamLogo(value, result, bundle);
                } else {
                    presetType = "Preset new team new object is null never expected";
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetType);
                    mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, presetType);
                    result.notifySuccess("", bundle);
                }
            }
        };
        String sportsTeamKey = sportsTeam.teamKey();
        String message = "Fetching sports team for " + sportsTeam.name() + ", key: " + sportsTeamKey;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, message);
        getSportsTeam(sportsTeamKey, sportsTeamAsyncResult, null);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get bundle with index and type.
     * @param index   : The index of preset item.
     * @param type    : The type of preset item.
     * @return Bundle : Data with index an type.
     */
    @NonNull
    private Bundle getPresetLogoBundle(int index, int type) {
        Bundle bundle = new Bundle();
        bundle.putInt(PRESET_DATA_KEY_INDEX, index);
        bundle.putInt(PRESET_DATA_KEY_TYPE, type);
        return bundle;
    }

    /**
     * @brief  This method is used to store preset.
     * @param  type       : The type of the preset item.
     * @param  key        : The key of the preset.
     * @return boolean    : The status of the method.
     */
    private boolean storePresetForType(@SiriusxmConstants.PresetItemType int type,
                                       StringType key) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_STORE_PRESET_TYPE_ENTRY);
        boolean status = false;
        switch (type) {
            case SiriusxmConstants.PresetItemType.CHANNEL:
                status = setLiveChannel(key);
                break;
            case SiriusxmConstants.PresetItemType.AWAY_TEAM:
                status = setSportsTeam(key, false);
                break;
            case SiriusxmConstants.PresetItemType.HOME_TEAM:
                status = setSportsTeam(key, true);
                break;
            default:
                break;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to store live channel in preset.
     * @param  key        : The key of the preset.
     * @return boolean    : The status of the Api.
     */
    private boolean setLiveChannel(StringType key) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_SET_LIVE_CHANNEL_ENTRY);
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(getServiceManager());
        boolean status = false;
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()) {
            LiveChannel currentChannel = new LiveChannel();
            if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
                status = handleNowPlayLiveChannel(userDataService, audioPlayerService, currentChannel, key);
            } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
                status = handleNowPlaySportsChannel(userDataService, audioPlayerService, currentChannel, key);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "NowPlayingInformation not a Live Channel");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "NowPlayingInformation not a Live Channel");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "get nowPlayingInformationType failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "get nowPlayingInformationType failed");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setLiveChannel status"
                + (status ? "LiveChannel status:SUCCESS" : "LiveChannel Status:FAILED"));
        mLogUtility.info(SiriusServiceLogIds.PRESET_LIVE_CHANNEL_STATUS,
                (status ? "LIVE_CHANNEL_STATUS_SUCCESS" : "LIVE_CHANNEL_STATUS_FAILED"));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to handle the now play sports channel information.
     * @param  userDataService    : Object of IUserDataService.
     * @param  audioPlayerService : Object of IAudioPlayerService.
     * @param  currentChannel     : Object of LiveChannel
     * @param  key                : Key of type StringType.
     * @return boolean            : Return status is success or not.
     */
    private boolean handleNowPlaySportsChannel(IUserDataService userDataService, IAudioPlayerService audioPlayerService,
                                               LiveChannel currentChannel, StringType key) {
        TraceLog.entryLog();
        boolean status = false;
        NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation
                = new NowPlayingSportsChannelInformation();
        String messageSportChanel;
        if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsChannelInformation)
                .isSuccessful()
                && nowPlayingSportsChannelInformation.getChannel(currentChannel) == Status.OK) {
            status = userDataService.setPreset(key, currentChannel).isSuccessful();
            Preset.setPreset(key);
            messageSportChanel = "Obtaining Live channel object success";
        } else {
            messageSportChanel = "NowPlayingInformation not a SportsChannel Channel";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, messageSportChanel);
        mLogUtility.info(SiriusServiceLogIds.SET_PRESET_SPORTS_CHANNEL, messageSportChanel);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is used to set the LiveChannel info for NowPlay Live.
     * @param  userDataService    : Object if IUserDataService.
     * @param  audioPlayerService : Object of IAudioPlayerService.
     * @param  currentChannel     : Object of LivaChannel.
     * @param  key                : Key of StringType.
     * @return boolean            : Return status is success or not.
     */
    private boolean handleNowPlayLiveChannel(IUserDataService userDataService,
                                             IAudioPlayerService audioPlayerService, LiveChannel currentChannel,
                                             StringType key) {
        TraceLog.entryLog();
        boolean status = false;
        NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation
                = new NowPlayingLiveChannelInformation();
        if (audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation)
                .isSuccessful()
                && nowPlayingLiveChannelInformation.getChannel(currentChannel) == Status.OK
                && !currentChannel.isNull()) {
            LiveChannel channel = getLiveChannel(currentChannel.channelNumber());
            status = getChannelNumberAndChannelName(channel, userDataService, currentChannel, key);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Obtaining Live channel object failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Obtaining Live channel object failed");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method to get channel number and channel name.
     * @param  channel         : The live channel.
     * @param  userDataService : Object of userdatainterface.
     * @param  currentChannel  : The livechannel.
     * @param  key             : The preset key.
     * @return boolean        : status.
     */
    private boolean getChannelNumberAndChannelName(LiveChannel channel, IUserDataService userDataService,
                                                   LiveChannel currentChannel, StringType key) {
        String channelName;
        int channelNumber;
        boolean status;
        if (channel != null) {
            channelNumber = (int) channel.channelNumber();
            channelName = channel.name();
            status = userDataService.setPreset(key, channel).isSuccessful();
            Preset.setPreset(key);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Obtaining Live channel object success using getChannelByChannelSid");
        } else {
            channelNumber = (int) currentChannel.channelNumber();
            channelName = currentChannel.name();
            status = userDataService.setPreset(key, currentChannel).isSuccessful();
            Preset.setPreset(key);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Obtaining Live channel object success using nowPlayingLiveChannelInformation");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "CHNO: " + channelNumber + ", SID: " + channelNumber);
        mLogUtility.info(SiriusServiceLogIds.PRESET_LIVE_CHANNEL_NUMBER, channelNumber);
        mLogUtility.info(SiriusServiceLogIds.PRESET_LIVE_CHANNEL_NAME, channelName);
        return status;
    }

    /**
     * @brief This method is used to get current live channel object to save in presets.
     * @param channelNumber : Channel number.
     * @return LiveChannel  : Emma live channel object.
     */
    private LiveChannel getLiveChannel(long channelNumber) {
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_LIVE_CHANNEL_ENTRY);
        LiveChannel channel = null;
        VectorLiveChannel channels = new VectorLiveChannel();
        if (ServiceUtil.getUserDataService(getServiceManager()).getChannels(channels).isSuccessful()) {
            for (int i = 0; i < channels.size(); i++) {
                LiveChannel liveChannel = channels.at(i);
                if ((!liveChannel.isNull()) && (channelNumber == liveChannel.channelNumber())) {
                    channel = liveChannel;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "LiveChannel:getChannels failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "GET_CHANNELS_FAILED");
        }
        return channel;
    }

    /**
     * @brief  This method is used to save the sports team to preset.
     * @param  key        : The key of the preset.
     * @param  isHome     : The current selected team is home or away.
     * @return boolean    : The status of the Api.
     */
    private boolean setSportsTeam(final StringType key, boolean isHome) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_SET_SPORTS_TEAM_ENTRY);
        boolean status = false;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(getServiceManager());
        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(nowPlayingInformationType).isSuccessful()
                && nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
            NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation
                    = new NowPlayingSportsChannelInformation();
            SportsEvent sportsEvent = new SportsEvent();
            if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsChannelInformation)
                    .isSuccessful()
                    && nowPlayingSportsChannelInformation.getSportsEvent(sportsEvent) == Status.OK) {
                if (isHome) {
                    status = sportsEvent.getHomeTeamAsync(getSportTeam(key))
                            != AsyncStatus.Error;
                } else {
                    status = sportsEvent.getAwayTeamAsync(getSportTeam(key))
                            != AsyncStatus.Error;
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "get NowPlayingSportsChannelInformation failed");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "get NowPlayingSportsChannelInformation failed");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "NowPlayingInformation not a Sports Channel");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "NowPlayingInformation not a Sports Channel");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  this method is called to get the sports team.
     * @param  key        : The key of the preset.
     * @return SportsTeam : The sports team object.
     */
    private SportsTeam getSportTeam(final StringType key) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_SPORTS_TEAM_ENTRY);
        SportsTeam sportsTeam = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                if (status() == AsyncStatus.OK) {
                    IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
                    boolean status = userDataService.setPreset(key, this).isSuccessful();
                    Preset.setPreset(key);
                    if (userDataService.setPreset(key, this).isSuccessful()) {
                        Preset.setPreset(key);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Sports team store status success.");
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Sports team store status failed.");
                    }
                    mLogUtility.info(SiriusServiceLogIds.PRESET_SPORTS_TEAM_STATUS,
                            (status ? "SPORTS_TEAM_STATUS : SUCCESS" : "SPORTS_TEAM_STATUS : FAILED"));
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "Inside getSportTeam Async status failed.");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "Inside getSportTeam Async status failed.");
                }
            }
        };
        TraceLog.exitLog();
        return sportsTeam;
    }

    /**
     * @brief This method is used to delete preset item.
     * @param presetKey : The preset key to be deleted.
     * @param presets : Object of Presets.
     */
    public int deletePreset(int presetKey, Presets presets) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_DELETE_PRESET_ENTRY);
        StringType key = new StringType(convertIndexToKey(presetKey));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetKey + " deletepreset:convertIndexToKey:" + key.get());
        long channelNum;
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (presets == null) {
            channelNum = getChannelNumFromList(presetKey);
        } else {
            channelNum = getChannelNumFromList(presets, presetKey);
        }
        String logMsg = "Channel Number : " + channelNum + " in preset index : " + presetKey;
        TraceLog.log(Log.INFO, TAG, logMsg);
        mLogUtility.info(SiriusServiceLogIds.SXM_CHANNEL_NUM_TO_REMOVE_IN_DELETE_PRESET, logMsg);
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        if (keyInBank(key) && userDataService.removePreset(key).isSuccessful()) {
            Preset.removePreset(key);
            if (channelNum != SiriusxmConstants.INVALID_VALUE) {
                removeItemFromFavorite(channelNum);
            }
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "deletePreset status"
                + (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? "deletePreset:FAILED" : "deletePreset:SUCCESS"));
        mLogUtility.info(SiriusServiceLogIds.PRESET_DELETE_STATUS,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? "DELETE_STATUS:FAILED" : "DELETE_STATUS:SUCCESS"));
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to delete preset item.
     * @param presetKey : The preset key to be deleted.
     */
    public int deletePreset(int presetKey) {
        return deletePreset(presetKey, null);
    }

    /**
     * @brief  This method is used for tune preset.
     * @param  presetKey : The preset index.
     * @param  tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int       : Status of the api call will be returned.
     */
    public int tunePreset(int presetKey, boolean tuneReqFromHmi) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_PRESET_ENTRY);
        SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        StringType key = new StringType(convertIndexToKey(presetKey));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, presetKey + "tunepreset :convertIndexToKey:" + key.get());
        Presets presets = new Presets();
        if (userDataService.getPresets(presets).isSuccessful()) {
            AsyncResult<Boolean> asyncResult = new AsyncResult<Boolean>() {
                @Override
                public void success(Boolean value) {
                    if (value) {
                        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(getServiceManager());
                        boolean status = audioPlayerService.tunePreset(key).isSuccessful();
                        if (status) {
                            if (tuneReqFromHmi) {
                                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                            } else {
                                mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, "unmute request not from hmi");
                            }
                            saveTunedChannelData(presets, key);
                        }
                        String message = "tunePreset [" + presetKey + ", " + key.get() + "] status "
                                + (status ? "tunePreset:SUCCESS" : "tunePreset:FAILED") + " isPresetTune value: "
                                + SiriusxmCommonInfo.getInstance().isPresetTune();
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, message);
                    }
                }
            };
            canTunePreset(presets, key, asyncResult);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "tunepreset:getPresets failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "TUNE_PRESET:getPresets failed.");
        }
        TraceLog.exitLog();
        return SiriusxmConstants.ApiResult.RESULT_SUCCESS;
    }

    /**
     * @brief This method is used to find sports team tune is possible or not by checking sports
     *        event state. If its inProgress tune is made otherwise sports event detail is notified.
     * @param presets : Emma presets list.
     * @param key : Preset key.
     * @param asyncResult : Call back object to notify tune required or not.
     */
    private void canTunePreset(Presets presets, StringType key,
                               @NonNull AsyncResult<Boolean> asyncResult) {
        TraceLog.entryLog();
        Presets.Preset preset = presets.getType(key).get();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Preset count: " + presets.count());
        VectorStringType keys = presets.getKeys();
        for (int i = 0; i < keys.size(); i++) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "Presets type at[" + i
                            + "], key:" + keys.at(i).get()
                            + "type" + presets.getType(keys.at(i)).get().toString());
        }
        String messageCanTune;
        if (preset == Presets.Preset.LiveChannel) {
            messageCanTune = "Preset.LiveChannel";
            asyncResult.success(true);
        } else if (preset == Presets.Preset.SportsTeam) {
            messageCanTune = "Preset.SportsTeam";
            SportsTeam sportsTeam = new SportsTeam();
            if (presets.getSportsTeam(key, sportsTeam) == Status.OK) {
                getSportsEventStatus(sportsTeam, asyncResult);
            } else {
                messageCanTune = "getSportsTeam failed";
            }
        } else {
            messageCanTune = "Unexpected preset type";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, messageCanTune);
        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, messageCanTune);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get sports event status for tune preset.
     * @param sportsTeam : Emma sports team object for a sports team.
     * @param tuneAsyncResult : Call back object to notify tune required or not.
     */
    private void getSportsEventStatus(SportsTeam sportsTeam, AsyncResult<Boolean> tuneAsyncResult) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCurrentSportsEventAsync call");
        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, "getCurrentSportsEventAsync called");
        final SportsEvent event = new SportsEvent() {
            @Override
            public void onResult() {
                super.onResult();
                String message = "getCurrentSportsEventAsync result: " + status().toString();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, message);
                if (status() == AsyncStatus.OK) {
                    boolean tunable = canTuneSportsEvent(this);
                    if (tunable) {
                        int currentState = SiriusxmObjectConverter.getInstance()
                                .getSportsEventState(state().get().toString());
                        SiriusxmPresetInfo siriusxmPresetInfo = new SiriusxmPresetInfo();
                        SiriusxmChannelContent content = new SiriusxmChannelContent();
                        siriusxmPresetInfo.setChannelContent(content);
                        content.setGameState(currentState);
                        content.setCurrentDivisionString(getCurrentDivisionDisplayString());
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "isCurrentlyPlaying " + isCurrentlyPlaying()
                                        + "\ngetCurrentDivisionDisplayString " + getCurrentDivisionDisplayString()
                                        + "\ntitle " + title() + "\ngameState" + currentState);
                        String sportState = state().get().toString();
                        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS,
                                "Game Status" + currentState + "-" + sportState);
                        if (currentState == SiriusxmConstants.GameState.IN_PROGRESS || currentState == SiriusxmConstants
                                .GameState.FINAL || currentState == SiriusxmConstants.GameState.PREGAME) {
                            getLoadingStateInfoAndTune(this, sportsTeam, siriusxmPresetInfo, tuneAsyncResult);
                        } else if (currentState == SiriusxmConstants.GameState.UNKNOWN) {
                            showNoGameModal(sportsTeam);
                        } else {
                            AsyncResult<Boolean> sportsEventAsyncResult =
                                    getNotifySportsEventCallBack(this, sportsTeam, siriusxmPresetInfo);
                            getAwayTeamInfoWithLogo(siriusxmPresetInfo, this, sportsEventAsyncResult);
                            getHomeTeamInfoWithLogo(siriusxmPresetInfo, this, sportsEventAsyncResult);
                        }
                    } else {
                        String logMessage = "SportsEvent with no subscribed channels";
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
                        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, logMessage);
                    }
                } else {
                    showNoGameModal(sportsTeam);
                }
            }
        };
        if (sportsTeam.getCurrentSportsEventAsync(event) == AsyncStatus.RequestInProgress) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCurrentSportsEventAsync RequestInProgress.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to show no game modal.
     *        When game state of sports event : UNKNOWN
     *        When the sports event for sports team is on error.
     * @param sportsTeam : Sports team tuned from preset.
     */
    private void showNoGameModal(@NonNull SportsTeam sportsTeam) {
        TraceLog.entryLog();
        AsyncResult<SportsTeam> sportsTeamAsyncResult = new AsyncResult<SportsTeam>() {
            @Override
            public void success(SportsTeam value) {
                if (value != null) {
                    SiriusxmPresetInfo siriusxmPresetInfo = new SiriusxmPresetInfo();
                    SiriusxmChannelContent content = new SiriusxmChannelContent();
                    siriusxmPresetInfo.setChannelContent(content);
                    content.setGameState(SiriusxmConstants.GameState.UNKNOWN);
                    siriusxmPresetInfo.getChannelContent().setHomeTeamName(
                            TextUtils.isEmpty(value.name()) ? "" : value.name());
                    siriusxmPresetInfo.getChannelContent().setHomeTeamAbvn(
                            TextUtils.isEmpty(value.abbreviation()) ? "" : value.abbreviation());
                    siriusxmPresetInfo.getChannelContent().setHomeTeamId(value.teamId());
                    siriusxmPresetInfo.getChannelContent().setHomeTeamLeague(value.leagueId());
                    AsyncResult<String> sportsTeamLogo = new AsyncResult<String>() {
                        @Override
                        public void success(String value) {
                            String logMessage = "showNoGameModal setHomeTeamLogo getSportsTeamLogo";
                            TraceLog.log(Log.INFO, TAG, logMessage);
                            mLogUtility.info(SiriusServiceLogIds.PRESET_GET_HOME_TEAM_INFO, logMessage);
                            siriusxmPresetInfo.getChannelContent().setHomeDataReady(true);
                            siriusxmPresetInfo.getChannelContent().setHomeTeamLogo(value);
                            notifyPresetInfo(siriusxmPresetInfo);
                        }
                    };
                    FwImages.getSportsTeamLogo(value, sportsTeamLogo, null);
                } else {
                    String message = "Preset new team new object is null never expected";
                    mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, message);
                }
            }
        };
        getSportsTeam(sportsTeam.teamKey(), sportsTeamAsyncResult, null);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to save loading state info before preset tune.
     * @param sportsEvent : Emma object for sports event.
     * @param sportsTeam : Emma object for sports team.
     * @param siriusxmPresetInfo : sirius preset info object.
     * @param tuneAsyncResult : Async result for tune preset.
     */
    private void getLoadingStateInfoAndTune(SportsEvent sportsEvent, SportsTeam sportsTeam,
                                            SiriusxmPresetInfo siriusxmPresetInfo,
                                            AsyncResult<Boolean> tuneAsyncResult) {
        TraceLog.entryLog();
        AsyncResult<Boolean> sportsEventAsyncResult = new AsyncResult<Boolean>() {
            @Override
            public void success(Boolean value) {
                if (siriusxmPresetInfo.getChannelContent().isHomeDataReady()
                        && siriusxmPresetInfo.getChannelContent().isAwayDataReady()) {
                    String type = getTeamType(sportsTeam, siriusxmPresetInfo);
                    String teamType =  "Loading State Info : Sports team type identified is "  + type;
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            teamType);
                    mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS,
                            teamType);
                    // Based on CACAQ-9030 we are not saving the tuned channel info.
                    tuneAsyncResult.success(true);
                }
            }
        };
        getAwayTeamInfoWithOutLogo(siriusxmPresetInfo, sportsEvent, sportsEventAsyncResult);
        getHomeTeamInfoWithOutLogo(siriusxmPresetInfo, sportsEvent, sportsEventAsyncResult);
        TraceLog.entryLog();
    }

    /**
     * @brief This method is used to set live channel for sports team
     *        Indented for tune preset method only.
     * @param type : Team type HomeTeamChannel or AwayTeamChannel.
     * @param sportsEvent : Emma object for sports event.
     * @return LiveChannel : Emma live channel object.
     */
    private LiveChannel getSportsTeamLiveChannel(@NonNull String type, SportsEvent sportsEvent) {
        VectorSportsAiring vector = new VectorSportsAiring();
        LiveChannel channel = null;
        String logMessage = "failed";
        if (sportsEvent.getAirings(vector) == Status.OK && !vector.isNull()) {
            long size = vector.size();
            StringBuilder bld = new StringBuilder(logMessage);
            bld.append("VectorSportsAiring size : ").append(size);
            logMessage = bld.toString();
            for (int i = 0; i < size; i++) {
                SportsAiring sportsAiring = vector.at(i);
                SportsAiringBias bias = sportsAiring.bias().get();
                TraceLog.log(Log.INFO, TAG,
                        "SportsAiringBias:" + bias.toString() + " ,type : " + type);
                LiveChannel liveChannel = new LiveChannel();
                if (sportsAiring.getChannel(liveChannel) == Status.OK) {
                    channel = liveChannel;
                    bld.append(" Channel found CH_NO: ").append(liveChannel.channelNumber());
                    logMessage = bld.toString();
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_SPORTS_CHANNEL, logMessage);
        return channel;
    }

    /**
     * @brief This method is used for identify team type for current sports team.
     * @param sportsTeam : Emma object for sports team.
     * @param siriusxmPresetInfo : Preset data object.
     * @return String : Team type HomeTeamChannel or AwayTeamChannel.
     */
    private String getTeamType(@NonNull SportsTeam sportsTeam,
                               @NonNull SiriusxmPresetInfo siriusxmPresetInfo) {
        String type = "";
        if (sportsTeam.leagueId() == siriusxmPresetInfo.getChannelContent().getHomeTeamLeague()
                && sportsTeam.teamId() == siriusxmPresetInfo.getChannelContent().getHomeTeamId()) {
            type = SportsAiringBias.HomeTeamChannel.toString();
        } else if (sportsTeam.leagueId() == siriusxmPresetInfo.getChannelContent().getAwayTeamLeague()
                && sportsTeam.teamId() == siriusxmPresetInfo.getChannelContent().getAwayTeamId()) {
            type = SportsAiringBias.AwayTeamChannel.toString();
        } else {
            TraceLog.log(Log.INFO, TAG, "Unhandled team type");
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, type);
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_TEAM_TYPE, type);
        return type;
    }

    /**
     * @brief This method is used to get the async callback object for sports event to be
     *        notified on sports team preset tune is not required.
     * @param sportsEvent : Emma sports event object.
     * @param sportsTeam : Emma sports team object.
     * @param siriusxmPresetInfo : Siriusxm preset data object containing the sports event details.
     * @return AsyncResult :  Callback object for sports event data to be notified to HMI.
     */
    private AsyncResult<Boolean> getNotifySportsEventCallBack(SportsEvent sportsEvent, SportsTeam sportsTeam,
                                                              SiriusxmPresetInfo siriusxmPresetInfo) {
        return new AsyncResult<Boolean>() {
            @Override
            public void success(Boolean value) {
                if (siriusxmPresetInfo.getChannelContent().isHomeDataReady()
                        && siriusxmPresetInfo.getChannelContent().isAwayDataReady()) {
                    String type = getTeamType(sportsTeam, siriusxmPresetInfo);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "AsyncResult : Sports team type identified is " + type);
                    LiveChannel liveChannel = getSportsTeamLiveChannel(type, sportsEvent);
                    MetaData metaData = SiriusxmObjectConverter.getInstance().getMetaData(liveChannel);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getMetaData " + metaData);
                    siriusxmPresetInfo.getChannelContent().setScore(
                            sportsEvent.awayTeamScore() + " - " + sportsEvent.homeTeamScore());
                    if (siriusxmPresetInfo.getChannelContent().getGameState()
                            == SiriusxmConstants.GameState.FINAL
                            || siriusxmPresetInfo.getChannelContent().getGameState()
                            == SiriusxmConstants.GameState.PREGAME) {
                        siriusxmPresetInfo.getChannelContent().setArtist(
                                sportsEvent.awayTeamScore() + " - " + sportsEvent.homeTeamScore());
                    } else {
                        siriusxmPresetInfo.getChannelContent().setArtist(metaData.getArtistName());
                    }
                    siriusxmPresetInfo.getChannelContent().setCurrentDivisionString(metaData.getTrackName());

                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyPresetInfo");
                    mLogUtility.info(SiriusServiceLogIds.PRESET_NOTIFY_SPORTS_EVENT_CALLBACK);
                    notifyPresetInfo(siriusxmPresetInfo);
                }
            }
        };
    }

    /**
     * @brief This method is used to save tuned channel info for fallback cases.
     *        Intended for fallback use only.
     * @param presets : Current preset list.
     * @param key     : Current tuned preset key.
     */
    private void saveTunedChannelData(Presets presets, StringType key) {
        Presets.Preset presetType = presets.getType(key).get();
        if (presetType == Presets.Preset.LiveChannel) {
            LiveChannel channel = new LiveChannel();
            if (presets.getLiveChannel(key, channel) == Status.OK) {
                saveTunedChannelData(channel);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "getLiveChannel failed");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getLiveChannel failed.");
            }
        } // else case: channel for sports team tune will be done previously
    }

    /**
     * @brief This method is used to save tuned channel from EMMA live channel object.
     * @param channel : Emma object for live channel.
     */
    private void saveTunedChannelData(LiveChannel channel) {
        TraceLog.entryLog();
        ChannelData channelData = null;
        if (channel != null) {
            channelData = new ChannelData(
                    channel.channelNumber(),
                    channel.name(),
                    FwImages.getChannelLogoUri(channel.channelNumber()).toString(), channel.shortName());
        }
        SiriusxmCommonInfo.getInstance().setLoadingStateInfo(channelData);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "saveTunedChannelData " + channelData);
        mLogUtility.info(SiriusServiceLogIds.TUNED_CHANNEL_INFO, "preset class : " + channelData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the home team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     * @param needLogo : Boolean used to specify logo need or not.
     */
    private void getHomeTeamInfo(final SiriusxmPresetInfo siriusxmPresetInfo,
                                 SportsEvent sportsEvent, AsyncResult<Boolean> result, boolean needLogo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_HOME_TEAM_INFO_ENTRY);
        SportsTeam home = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getHomeTeamAsync "
                        + (status() == AsyncStatus.OK ? " OK " : " FAILED "));
                String stateStatus = status().toString();
                mLogUtility.info(SiriusServiceLogIds.PRESET_GET_HOME_TEAM_INFO,
                        needLogo + "info)status: " + stateStatus);
                if (!isNull()) {
                    if (status() == AsyncStatus.OK) {
                        siriusxmPresetInfo.getChannelContent().setHomeTeamName(
                                TextUtils.isEmpty(name()) ? "" : name());
                        siriusxmPresetInfo.getChannelContent().setHomeTeamAbvn(
                                TextUtils.isEmpty(abbreviation()) ? "" : abbreviation());
                        siriusxmPresetInfo.getChannelContent().setHomeTeamId(teamId());
                        siriusxmPresetInfo.getChannelContent().setHomeTeamLeague(leagueId());
                        if (needLogo) {
                            AsyncResult<String> sportsCalback = new AsyncResult<String>() {
                                @Override
                                public void success(String value) {
                                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "setHomeTeamLogo getSportsTeamLogo");
                                    mLogUtility.info(SiriusServiceLogIds.PRESET_GET_HOME_TEAM_INFO, "setHomeTeamLogo");
                                    siriusxmPresetInfo.getChannelContent().setHomeDataReady(true);
                                    siriusxmPresetInfo.getChannelContent().setHomeTeamLogo(value);
                                    result.success(true);
                                }
                            };
                            FwImages.getSportsTeamLogo(this, sportsCalback, null);
                        } else {
                            siriusxmPresetInfo.getChannelContent().setHomeDataReady(true);
                            result.success(true);
                        }
                    }
                }
            }
        };
        sportsEvent.getHomeTeamAsync(home);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the away team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     */
    private void getAwayTeamInfoWithOutLogo(SiriusxmPresetInfo siriusxmPresetInfo,
                                            SportsEvent sportsEvent, AsyncResult<Boolean> result) {
        TraceLog.entryLog();
        getAwayTeamInfo(siriusxmPresetInfo, sportsEvent, result, false);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the away team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     */
    private void getHomeTeamInfoWithOutLogo(SiriusxmPresetInfo siriusxmPresetInfo,
                                            SportsEvent sportsEvent, AsyncResult<Boolean> result) {
        TraceLog.entryLog();
        getHomeTeamInfo(siriusxmPresetInfo, sportsEvent, result, false);
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called to set the away team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     */
    private void getAwayTeamInfoWithLogo(SiriusxmPresetInfo siriusxmPresetInfo,
                                         SportsEvent sportsEvent, AsyncResult<Boolean> result) {
        TraceLog.entryLog();
        getAwayTeamInfo(siriusxmPresetInfo, sportsEvent, result, true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the away team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     */
    private void getHomeTeamInfoWithLogo(SiriusxmPresetInfo siriusxmPresetInfo,
                                         SportsEvent sportsEvent, AsyncResult<Boolean> result) {
        TraceLog.entryLog();
        getHomeTeamInfo(siriusxmPresetInfo, sportsEvent, result, true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the away team info.
     * @param siriusxmPresetInfo : The preset info object.
     * @param sportsEvent : The sports event object.
     * @param result : Async result to notify full sports event.
     * @param needLogo : Boolean used to specify logo need or not.
     * */
    private void getAwayTeamInfo(final SiriusxmPresetInfo siriusxmPresetInfo,
                                 SportsEvent sportsEvent, AsyncResult<Boolean> result,
                                 boolean needLogo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_AWAY_TEAM_INFO_ENTRY);
        SportsTeam away = new SportsTeam() {
            @Override
            public void onResult() {
                super.onResult();
                String statusMessage = "getAwayTeamAsync(" + needLogo + "awayTeamInfo : status" + status().toString();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        statusMessage);
                mLogUtility.info(SiriusServiceLogIds.PRESET_GET_AWAY_TEAM_INFO, statusMessage);
                if (status() == AsyncStatus.OK) {
                    siriusxmPresetInfo.getChannelContent().setAwayTeamName(
                            TextUtils.isEmpty(name()) ? "" : name());
                    siriusxmPresetInfo.getChannelContent().setAwayTeamAbvn(
                            TextUtils.isEmpty(abbreviation()) ? "" : abbreviation());
                    siriusxmPresetInfo.getChannelContent().setAwayTeamId(teamId());
                    siriusxmPresetInfo.getChannelContent().setAwayTeamLeague(leagueId());
                    if (needLogo) {
                        AsyncResult<String> sportsTeamLogo = new AsyncResult<String>() {
                            @Override
                            public void success(String value) {
                                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                        "setAwayTeamLogo getSportsTeamLogo");
                                mLogUtility.info(SiriusServiceLogIds.PRESET_GET_AWAY_TEAM_INFO,
                                        "setSportsTeamLogo");
                                siriusxmPresetInfo.getChannelContent().setAwayDataReady(true);
                                siriusxmPresetInfo.getChannelContent().setAwayTeamLogo(value);
                                result.success(true);
                            }
                        };
                        FwImages.getSportsTeamLogo(this, sportsTeamLogo, null);
                    } else {
                        siriusxmPresetInfo.getChannelContent().setAwayDataReady(true);
                        result.success(true);
                    }
                }
            }
        };
        AsyncStatus asyncStatus = sportsEvent.getAwayTeamAsync(away);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getAwayTeamAsync" + asyncStatus.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to check and notify the game event object.
     * @param siriusxmPresetInfo : This siriusxm preset object.
     */
    private void notifyPresetInfo(SiriusxmPresetInfo siriusxmPresetInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_CHECK_NOTIFY_ENTRY);
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifyPresetGameEventInfo(siriusxmPresetInfo);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifying: " + siriusxmPresetInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is save default siriusxm preset.
     * @param defaultList : Default sirisuxm preset list.
     */
    private boolean saveDefaultPreset(ArrayMap<Long, Long> defaultList) {
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "saveDefaultPreset Entry");
        //Current preset list fetched
        List<PresetList> currentPresetList = SiriusxmServiceManager.getInstance()
                .getProfileManager().getOriginalPresetData();
        //New preset list created
        List<Long> newPresetList = new ArrayList();
        //Saving presets with valid data to newPresetList
        if (currentPresetList != null && !currentPresetList.isEmpty()) {
            for (int i = 0; i < currentPresetList.size(); i++) {
                if (currentPresetList.get(i).getSourceType() != INVALID_VALUE) {
                    newPresetList.add((long) currentPresetList.get(i).getPresetIndex());
                    mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT,
                            "saveDefaultPreset: default item saved " + (i + 1));
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Preset list is null");
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "newPresetList size " + newPresetList.size());
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        int size = defaultList.size();
        boolean status = false;
        ArrayList<SiriusxmPresetInfo> siriusxmPresetInfo = new ArrayList<>();
        int acntId = SiriusxmServiceManager.getInstance().getProfileManager().getAccountId();
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "Account id : " + acntId);
        for (int i = 0; i < size; i++) {
            long sid = defaultList.valueAt(i);
            long keyIndex = defaultList.keyAt(i);
            StringType key = new StringType(convertIndexToKey((int) keyIndex, acntId));
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, keyIndex + " DefaultPreset:convertIndexToKey:" + key.get());
            LiveChannel channel = getLiveChannelBySid(sid);
            //Condition to check if same preset index is present
            if (!newPresetList.contains(keyIndex)) {
                if (SiriusxmCommonInfo.getInstance().getValetMode()) {
                    siriusxmPresetInfo.add(setPresetChannelInfo(channel, keyIndex));
                } else {
                    status = userDataService.setPreset(key, channel).isSuccessful();
                    Preset.setPreset(key);
                }
                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "Valet mode"
                        + SiriusxmCommonInfo.getInstance().getValetMode());
            } else {
                mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, "preset item exists"
                        + defaultList.keyAt(i));
            }
            String message =  "setDefaultPreset "
                    + "key: " + keyIndex + " channel sid: " + sid
                    + " status:" + (status ? " Success" : " Failed");
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, message);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
            mLogUtility.info(SiriusServiceLogIds.PRESET_SAVE_DEFAULT_PRESET,
                    new Integer[]{(int) keyIndex, (int) sid});
        }
        if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_VALET_MODE);
            updateValetPresetWithImage(siriusxmPresetInfo);
            status = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "Not valet mode");
        }
        return status;
    }

    /**
     * @brief Method to update the preset with image data.
     * @param siriusxmPresetInfo : ArrayList of SiriusxmPresetinfo.
     */
    private void updateValetPresetWithImage(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfo) {
        ArrayList<PlayableItem> playableItems = new ArrayList<>();
        ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos = new ArrayList<>();
        HashMap<String, String> sportsTeamIdList = new HashMap<>();
        for (int index = SiriusxmConstants.ZERO_VALUE; index < siriusxmPresetInfo.size(); index++) {
            handleChannelForValetMode(siriusxmPresetInfo, playableItems, index, siriusxmPresetInfos, sportsTeamIdList);
        }
        getActiveSportsTeamsIds(new AsyncResult<ArraySet>() {
            @Override
            public void success(ArraySet activeTeamKeys) {
                updateSportsTeamData(sportsTeamIdList,
                        playableItems, siriusxmPresetInfos, activeTeamKeys, new AsyncResult<Boolean>() {
                            @Override
                            public void success(Boolean value) {
                                // will be triggered after adding playable item and sports team info.
                                if (value) {
                                    updateListWithImageData(playableItems, siriusxmPresetInfos,
                                            SiriusxmConstants.VALET_MODE);
                                }
                            }
                        });
            }
        });
    }

    /**
     * @brief Method to update the sports team data to the list.
     * @param sportsTeamIdList    : Team id list.
     * @param playableItems       : Playable items list.
     * @param siriusxmPresetInfos : SiriusxmPresetInfo list.
     * @param activeTeamKeys      : Active Sports team key set.
     * @param booleanAsyncResult  : Async result object.
     */
    private void updateSportsTeamData(HashMap<String, String> sportsTeamIdList, ArrayList<PlayableItem> playableItems,
                                      ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos,
                                      @NonNull ArraySet activeTeamKeys, AsyncResult<Boolean> booleanAsyncResult) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateSportsTeamData() called with: sportsTeamIdList = ["
                + sportsTeamIdList);
        if (!sportsTeamIdList.isEmpty()) {
            int count = sportsTeamIdList.size();
            Counter counter = new Counter(count);
            AsyncResult<SportsTeam> result = new AsyncResult<SportsTeam>() {
                @Override
                public void notifySuccess(SportsTeam value, Object data) {
                    Bundle bundle = (Bundle) data;
                    String indexKey = bundle.getString(PRESET_DATA_KEY_INDEX);
                    String[] parsedKey = TextUtils.split(indexKey, HYPHEN);
                    int index = Integer.parseInt(parsedKey[ZERO_VALUE]);
                    int presetIndex = Integer.parseInt(parsedKey[ONE_VALUE]);
                    String key = bundle.getString(PRESET_DATA_KEY_TYPE);
                    if (value != null) {
                        SiriusxmPresetInfo siriusxmPresetInfo = getSportsSiriusxmPresetInfo(
                                new StringType(convertIndexToKey(presetIndex)), value, activeTeamKeys);
                        siriusxmPresetInfos.add(siriusxmPresetInfo); // sett preset info in sxm list
                        playableItems.set(index, value); // set playable item in playable item list
                    } else {
                        mLogUtility.info(SiriusServiceLogIds.GET_SPORTS_TEAM_WITH_KEY_FAIL, key);
                    }
                    counter.incrementCount();
                    if (counter.isLimitReached()) {
                        booleanAsyncResult.success(true);
                    }
                }
            };
            sportsTeamIdList.forEach((indexKey, sportsTeamKey) -> {
                Bundle bundle = new Bundle();
                bundle.putString(PRESET_DATA_KEY_INDEX, indexKey);
                bundle.putString(PRESET_DATA_KEY_TYPE, sportsTeamKey);
                getSportsTeam(sportsTeamKey, result, bundle);
            });
        } else {
            booleanAsyncResult.success(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle channel for valet mode.
     * @param siriusxmPresetInfos : Object of SiriusxmPresetInfo.
     * @param playableItems       : Object of PlayableItem.
     * @param index               : Index of item.
     * @param presetInfos         : Empty presetInfo.
     * @param sportsTeamIdList    : Team id list.
     */
    private void handleChannelForValetMode(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos,
                                           ArrayList<PlayableItem> playableItems, int index,
                                           ArrayList<SiriusxmPresetInfo> presetInfos,
                                           HashMap<String, String> sportsTeamIdList) {
        String presetItem = "";
        if (siriusxmPresetInfos.get(index).getChannelContent() != null) {
            SiriusxmPresetInfo obj = siriusxmPresetInfos.get(index);
            SiriusxmChannelContent channelContent = siriusxmPresetInfos.get(index).getChannelContent();
            if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE) {
                LiveChannel channel;
                channel = getLiveChannelBySid(channelContent.getWSID());
                SiriusxmPresetInfo siriusxmPresetInfo = getChannelSiriusxmPresetInfo(new StringType(
                        convertIndexToKey(siriusxmPresetInfos.get(index).getPresetIndex())), channel);
                presetItem = KEY + siriusxmPresetInfos.get(index).getPresetIndex() + "CN : "
                        + channel.channelNumber() + "Sid : " + channel.channelSid();
                // CACDF-26986 & CACDF-27792 : Removal of Inactive Preset.
                if (siriusxmPresetInfo.getChannelContent() != null && !siriusxmPresetInfo
                        .getChannelContent().getChannelAvailability() && !siriusxmPresetInfo
                        .getChannelContent().isMature() && checkSignalAvailability()) {
                    TraceLog.log(Log.INFO, TAG, "Removal of Inactive Preset not required in valet mode");
                } else {
                    presetInfos.add(siriusxmPresetInfo);
                    playableItems.add(channel);
                }
            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                playableItems.add(null);
                int playableItemIndex = playableItems.size() - ONE_VALUE;
                sportsTeamIdList.put(getCombinedIndexKey(playableItemIndex, obj.getPresetIndex()),
                        channelContent.getHomeTeamKey());
            } else {
                TraceLog.log(Log.INFO, TAG, "Channel type is invalid");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Unhandled channel type");
        }
        TraceLog.log(Log.INFO, TAG, presetItem);
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_ITEM_CONTENT, presetItem);
    }

    /**
     * @brief  Method to fetch the combined key of sports item.
     * @param  playableItemIndex : Index of the playable object.
     * @param  actualListIndex : Original index list.
     * @return String : Combined key.
     */
    private String getCombinedIndexKey(int playableItemIndex,  long actualListIndex) {
        return playableItemIndex + HYPHEN + actualListIndex;
    }


    /**
     * @brief  Method to set the channel contents.
     * @param  channel  : Object of LiveChannel.
     * @param  keyIndex : Index of the preset item.
     * @return SiriusxmPresetInfo : Preset info of siriusxm.
     */
    private SiriusxmPresetInfo setPresetChannelInfo(LiveChannel channel, long keyIndex) {
        SiriusxmPresetInfo presetInfo = new SiriusxmPresetInfo();
        presetInfo.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        presetInfo.setPresetIndex((int) keyIndex);
        presetInfo.setPresetKey((int) keyIndex);
        SiriusxmChannelContent channelContent = new SiriusxmChannelContent();
        channelContent.setWSID((int) channel.channelSid());
        channelContent.setIsMature(channel.isMature());
        channelContent.setChannelNum(channel.channelNumber());
        channelContent.setContentType(SiriusxmConstants.ChannelType.LIVE);
        channelContent.setChannelName(channel.shortName());
        SiriusxmObjectConverter.getChannelAvailabilityUpsellStatus(channel, channelContent);
        StationIdInfo stationIdInfo = new StationIdInfo();
        presetInfo.setId(stationIdInfo);
        presetInfo.setChannelContent(channelContent);
        return presetInfo;
    }

    /**
     * @brief  This method is used to get current live channel object to save in presets.
     * @param  wsid : WSID of the coresponding channel.
     * @return LiveChannel : Emma live channel object.
     */
    private LiveChannel getLiveChannelBySid(long wsid) {
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_LIVE_CHANNEL_BY_SID_ENTRY);
        LiveChannel channel = new LiveChannel();
        if (ServiceUtil.getUserDataService(getServiceManager())
                .getChannelByChannelSid(new UInt(wsid), channel).isSuccessful()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getChannelByChannelSid("
                            + wsid + ") success" + channel.channelNumber());
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getChannelByChannelSid(" + wsid + ")failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getChannels failed");
        }
        return channel;
    }

    /**
     * @brief This method is used to convert index to key.
     * @param presetIndex :Integer key,
     * @return String : Key of preset.
     */
    private static String convertIndexToKey(int presetIndex) {
        int accountId = SiriusxmCommonInfo.getInstance().getAccountId();
        return String.valueOf(accountId + "-" + presetIndex);
    }

    /**
     * @brief This method is used to convert index to key.
     * @param presetIndex :Integer key,
     * @param acntId  : Updated account id from PAService.
     * @return String : Key of preset.
     */
    private static String convertIndexToKey(int presetIndex, int acntId) {
        return String.valueOf(acntId + "-" + presetIndex);
    }

    /**
     * @brief  Method to check the availability of antenna and signal.
     * @return boolean : True or false.
     */
    private boolean checkSignalAvailability() {
        TraceLog.entryLog();
        boolean availability;
        if (SiriusxmCommonInfo.getInstance().isAntennaAvailable() && SiriusxmCommonInfo
                .getInstance().isSignalAvailable()) {
            availability = true;
        } else {
            availability = false;
        }
        TraceLog.exitLog();
        return availability;
    }

    /**
     * @brief This method is used to convert key to index.
     * @param key : Key from Emma.
     * @return int:  integer key.
     */
    public static int getIndexFromKey(String key) {
        int keyIndex = INVALID_INDEX;
        if (key != null) {
            String[] parsedKey = TextUtils.split(key, "-");
            if (parsedKey.length >= INDEX_TWO) {
                keyIndex = Integer.parseInt(parsedKey[INDEX_ONE]);
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, key + " :getIndexFromKey:" + keyIndex);
        return keyIndex;
    }

    /**
     * @brief This method is used to convert key to index.
     * @param key : Key from Emma.
     * @return int:  Integer key.
     */
    public static int getBankFromKey(String key) {
        int bank = INVALID_INDEX;
        if (key != null) {
            String[] parsedKey = TextUtils.split(key, "-");
            if (parsedKey.length >= INDEX_TWO) {
                bank = Integer.parseInt(parsedKey[0]);
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, key + " :getBankFromKey:" + bank);
        return bank;
    }

    /**
     * @brief This method is used to delete the preset item corresponding to the profile.
     * @param accountId : Account Id of the user.
     */
    public void deletePresetsWithAccount(int accountId) {
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        String message = "deletePresets Account: " + accountId;
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(SiriusServiceLogIds.DELETE_PRESET_WITH_ACCOUNT_ID, message);
        Presets presets = new Presets();
        if (userDataService.getPresets(presets).isSuccessful()) {
            VectorStringType keys = presets.getKeys();
            int keySize = (int) keys.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "keys : " + keySize);
            mLogUtility.info(SiriusServiceLogIds.PRESET_KEY_SIZE, keySize);
            for (int i = 0; i < keySize; i++) {
                StringType key = keys.at(i);
                if (keyInBank(key)) {
                    deletePreset(getIndexFromKey(key.get()), presets);
                    TraceLog.log(Log.INFO, TAG, "Item sucessfully removed from : "
                            + key.get());
                } else {
                    TraceLog.log(Log.INFO, TAG, "Item not in current bank");
                }
            }
        }
    }

    /**
     * This method is used to delete all the preset items while deleting all profiles.
     */
    public void deleteAllPresets() {
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        boolean clearPreset = userDataService.clearPresets().isSuccessful();
        Preset.clearPreset();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Clear preset status" + clearPreset);
        mLogUtility.info(SiriusServiceLogIds.SXM_CLEAR_ALL_PRESETS_STATUS, clearPreset);
    }

    /**
     * @brief  Method to get the counter value.
     * @param  presets : Object of Presets.
     * @param  channelNum : Channel number to be checked.
     * @param  keys : Object of type VectorStringType.
     * @param  size : Size of the keys.
     * @return int : Counter value.
     */
    public int getcounterValue(Presets presets, long channelNum, VectorStringType keys, int size) {
        int counterValue = SiriusxmConstants.ZERO_VALUE;
        StringType key;
        if (channelNum != SiriusxmConstants.INVALID_VALUE) {
            for (int i = 0; i < size; i++) {
                key = keys.at(i);
                Presets.Preset presetItem = presets.getType(key).get();
                if (presetItem == Presets.Preset.LiveChannel) {
                    LiveChannel channel = new LiveChannel();
                    if ((presets.getLiveChannel(key, channel) == Status.OK)
                            && (channel.channelNumber() == channelNum)) {
                        counterValue++;
                    }
                }
            }
        }
        return counterValue;
    }

    /**
     * @brief  Method to tune the preset during valet mode.
     * @param  presetKey : Key of the preset to be tuned
     * @param  tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int : Status of the tune.
     */
    public int tuneValetpreset(int presetKey, boolean tuneReqFromHmi) {
        ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
        int status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        if (profileManager != null) {
            PresetList presetItem = profileManager.getPresetWithId(presetKey - 1);
            if (presetItem != null && presetItem.getChannelContent() != null) {
                SiriusxmChannelContent channelContent = presetItem.getChannelContent();
                if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE) {
                    SiriusxmServiceManager.getInstance().tuneChannel(channelContent.getChannelNum(), tuneReqFromHmi);
                } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                    AsyncResult<SportsTeam> result = new AsyncResult<SportsTeam>() {
                        @Override
                        public void notifySuccess(SportsTeam value, Object data) {
                            getSportsEventForValet(value, tuneReqFromHmi);
                        }
                    };
                    Bundle bundle = new Bundle();
                    bundle.putString(PRESET_DATA_KEY_TYPE, channelContent.getHomeTeamKey());
                    getSportsTeam(channelContent.getHomeTeamKey(), result, bundle);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid type");
                }
            }
        }
        return status;
    }

    /**
     * @brief  Method to delete preset from account service.
     * @param  index : Index of the preset.
     * @return int : Status of the delete api.
     */
    public int deleteValetPreset(int index) {
        return SiriusxmConstants.ApiResult.RESULT_SUCCESS;
    }

    /**
     * @brief This method is used to get sports event status for tune preset.
     * @param sportsTeam : Emma sports team object for a sports team.
     * @param tuneReqFromHmi : Variable to identify Tune request from hmi.
     */
    private void getSportsEventForValet(SportsTeam sportsTeam, boolean tuneReqFromHmi) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.PRESET_GET_SPORTS_EVENT_FOR_TEAM_ENTRY);
        final SportsEvent sportsEvent = new SportsEvent() {
            @Override
            public void onResult() {
                super.onResult();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "getSportsEventStatus result is : " + status().toString());
                String sportStatus = status().toString();
                mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, "getSportsEventForValet()" + sportStatus);
                if (status() == AsyncStatus.OK) {
                    int currentState = SiriusxmObjectConverter.getInstance()
                            .getSportsEventState(state().get().toString());
                    SiriusxmPresetInfo sxmPresetInfo = new SiriusxmPresetInfo();
                    SiriusxmChannelContent content = new SiriusxmChannelContent();
                    sxmPresetInfo.setChannelContent(content);
                    content.setGameState(currentState);
                    content.setCurrentDivisionString(getCurrentDivisionDisplayString());
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "isCurrentlyPlaying " + isCurrentlyPlaying()
                                    + "\ngetCurrentDivisionDisplayString " + getCurrentDivisionDisplayString()
                                    + "\ntitle " + title() + "\ngameState " + currentState);
                    String sportState = state().get().toString();
                    mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS,
                            currentState + "-" + sportState);
                    if (currentState == SiriusxmConstants.GameState.IN_PROGRESS || currentState == SiriusxmConstants
                            .GameState.FINAL || currentState == SiriusxmConstants.GameState.PREGAME) {
                        LiveChannel channel = new LiveChannel();
                        if (this.getChannel(channel) == Status.OK) {
                            SiriusxmServiceManager.getInstance().tuneChannel(channel.channelNumber(),
                                    tuneReqFromHmi);
                        } else {
                            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "getSportsEventForValet : onResult failed");
                        }
                    } else if (currentState == SiriusxmConstants.GameState.UNKNOWN) {
                        showNoGameModal(sportsTeam);
                    } else {
                        AsyncResult<Boolean> sportsEventAsyncResult =
                                getNotifySportsEventCallBack(this, sportsTeam, sxmPresetInfo);
                        getAwayTeamInfoWithLogo(sxmPresetInfo, this, sportsEventAsyncResult);
                        getHomeTeamInfoWithLogo(sxmPresetInfo, this, sportsEventAsyncResult);
                    }
                } else {
                    showNoGameModal(sportsTeam);
                }
            }
        };
        if (sportsTeam.getCurrentSportsEventAsync(sportsEvent) == AsyncStatus.RequestInProgress) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getCurrentSportsEventAsync RequestInProgress.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to fetch presets with for team availability changes.
     */
    public void updatePresetSportsTeamAvailability() {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        Presets presets = new Presets();
        boolean isPresetSportTeamFound = false;
        if (userDataService.getPresets(presets).isSuccessful()) {
            VectorStringType keys = presets.getKeys();
            int keySize = (int) keys.size();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getPresets:" + keySize);
            for (int i = 0; i < keySize; i++) {
                StringType key = keys.at(i);
                Presets.Preset preset = presets.getType(key).get();
                if (keyInBank(key) && preset == Presets.Preset.SportsTeam) {
                    isPresetSportTeamFound = true;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "isPresetSportTeamFound:" + isPresetSportTeamFound);
        if (isPresetSportTeamFound) {
            getSiriusxmPreset();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to init preset keys in Emma pal.
     * @param keys : Preset keys from Emma.
     */
    private static void initPreset(VectorStringType keys) {
        Vector<IVehicleInfo.PresetInfo> presetsVector = new Vector<>();
        StringBuilder keyString = new StringBuilder("keys:[ ");
        StringBuilder allKeys = new StringBuilder("keys:[ ");
        int bank = SiriusxmCommonInfo.getInstance().getAccountId();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "AccountId: " + bank);
        for (int i = 0, size = (int) keys.size(); i < size; i++) {
            String key = keys.at(i).get();
            String[] parsedKey = TextUtils.split(key, HYPHEN);
            int bankFromKey = Integer.parseInt(parsedKey[ZERO_VALUE]);
            int index = Integer.parseInt(parsedKey[ONE_VALUE]);
            allKeys.append(key);
            if (i < size - ONE_VALUE) {
                allKeys.append(",");
            }
            if (bank == bankFromKey) {
                keyString.append(key);
                if (i < size - ONE_VALUE) {
                    keyString.append(",");
                }
                IVehicleInfo.PresetInfo presetInfo = new IVehicleInfo.PresetInfo();
                presetInfo.setOrigin(IVehicleInfo.PresetOrigin.User);
                presetInfo.setContentId(key);
                presetInfo.setBankNumber(bankFromKey);
                presetInfo.setIndex(index);
                presetsVector.add(presetInfo);
            }
        }
        allKeys.append("]");
        keyString.append("]");
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo all " + allKeys);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo initPreset " + keyString);
        int size = presetsVector.size();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo presetsVector size " + size);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo all " + allKeys);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo initPreset " + keyString);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo presetsVector size " + size);
        PalProvider.INSTANCE.getVehicleInfo().initPresets(presetsVector);
    }

    /**
     * @brief This method is called to set preset key to Emma pal.
     * @param key : Preset key saved.
     */
    public static void setPreset(StringType key) {
        IVehicleInfo.PresetInfo presetInfo = new IVehicleInfo.PresetInfo();
        String keyString = key.get();
        presetInfo.setContentId(keyString);
        presetInfo.setOrigin(IVehicleInfo.PresetOrigin.User);
        String[] parsedKey = TextUtils.split(keyString, HYPHEN);
        presetInfo.setBankNumber(Integer.parseInt(parsedKey[ZERO_VALUE]));
        presetInfo.setIndex(Integer.parseInt(parsedKey[ONE_VALUE]));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo setPreset: " + keyString);
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo setPreset: " + keyString);
        PalProvider.INSTANCE.getVehicleInfo().setPreset(presetInfo);
    }

    /**
     * @brief This method is called to remove preset key from Emma pal.
     * @param key : Preset key removed.
     */
    private static void removePreset(StringType key) {

        IVehicleInfo.PresetInfo presetInfo = new IVehicleInfo.PresetInfo();
        String keyString = key.get();
        presetInfo.setContentId(keyString);
        presetInfo.setOrigin(IVehicleInfo.PresetOrigin.User);
        String[] parsedKey = TextUtils.split(keyString, HYPHEN);
        presetInfo.setBankNumber(Integer.parseInt(parsedKey[ZERO_VALUE]));
        presetInfo.setIndex(Integer.parseInt(parsedKey[ONE_VALUE]));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo removePreset: " + keyString);
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo removePreset: " + keyString);
        PalProvider.INSTANCE.getVehicleInfo().removePreset(presetInfo);
    }

    /**
     * @brief This method is used to clear preset keys from EMMA PAL.
     */
    public static void clearPreset() {
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        DemoVehicleInfoImpl vehicleInfo = PalProvider.INSTANCE.getVehicleInfo();
        boolean notNull = vehicleInfo != null;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "VehicleInfo clearPreset " + notNull);
        logUtility.info(SiriusServiceLogIds.VEHICLE_PAL_API_INFO, "VehicleInfo clearPreset " + notNull);
        if (notNull) {
            vehicleInfo.clearPresets();
        }
    }

    /**
     * @brief  This method is used to tune the preset.
     * @param  presetKey : The preset index.
     * @param  tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int      : Status of the api call will be returned.
     */
    public int tune(int presetKey, boolean tuneReqFromHmi) {
        TraceLog.log(Log.INFO, TAG, "tunePreset: called");
        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, "tunePreset: Entry");
        if (mTrackerHandler == null) {
            mTrackerHandler = new Handler(Looper.getMainLooper());
        } else {
            TraceLog.log(Log.INFO, TAG, "tunePreset: Handler already created");
        }
        if (mTrackerRunnable != null) {
            mTrackerHandler.removeCallbacksAndMessages(null);
        } else {
            TraceLog.log(Log.INFO, TAG, "tunePreset: not removed callbacks");
        }

        mTrackerRunnable = (() -> {
            TraceLog.log(Log.INFO, TAG, "tunePreset: executing runnable");
            if (SiriusxmCommonInfo.getInstance().getValetMode()) {
                tuneValetpreset(presetKey, tuneReqFromHmi);
            } else {
                tunePreset(presetKey, tuneReqFromHmi);
            }
        });
        boolean isCurrentSource = SiriusxmCommonInfo.getInstance().getIsCurrentSource();
        mLogUtility.info(SiriusServiceLogIds.PRESET_TUNE_STATUS, "tunePreset: is source sxm"
                + isCurrentSource);
        TraceLog.log(Log.INFO, TAG, "tunePreset: is source sxm" + isCurrentSource);
        if (isCurrentSource) {
            mTrackerHandler.postDelayed(mTrackerRunnable, SiriusxmConstants.TUNE_PRESET_DELAY);
        } else {
            mTrackerHandler.post(mTrackerRunnable);
        }
        return SiriusxmConstants.ApiResult.RESULT_SUCCESS;
    }

    /**
     * @brief  This method is to cancel the tune timer.
     */
    public void cancelTimerTracker() {
        if (mTrackerHandler != null) {
            mTrackerHandler.removeCallbacks(mTrackerRunnable);
            mTrackerHandler.removeCallbacksAndMessages(null);
            mTrackerHandler = null;
            mTrackerRunnable = null;
        }
    }

    /**
     * @brief  This method is to delete preset.
     * @param  index : Preset index.
     * @return int   : Delete preset call status.
     */
    public int delete(int index) {
        int status;
        if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            status = deleteValetPreset(index);
        } else  {
            status = deletePreset(index);
        }
        return status;
    }

    /**
     * @brief This method can be used to check if the sports event channel is subscribed or not.
     * @param sportsEvent : Emma sports event object, which used to get the event channels and
     *                      will check its subscription.
     * @return boolean    : If there is a tunable channel available for sports event.
     */
    private boolean canTuneSportsEvent(SportsEvent sportsEvent) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("canTuneSportsEvent");
        VectorSportsAiring airings = new VectorSportsAiring();
        Status airingStatus = sportsEvent.getAirings(airings);
        stringBuilder.append(" VAiring[").append(airingStatus.toString())
                .append(",").append(airings.size()).append("]");
        boolean isTunable = false;
        if (airingStatus == Status.OK) {
            for (int i = 0; i < airings.size(); i++) {
                LiveChannel liveChannel = new LiveChannel();
                Status channelStatus = airings.at(i).getChannel(liveChannel);
                stringBuilder.append(" getCH[stat:").append(channelStatus.toString());
                if (channelStatus == Status.OK) {
                    stringBuilder.append(",no:")
                            .append(liveChannel.channelNumber()).append(",ChAvail:")
                            .append(liveChannel.isChannelAvailable()).append(",ChSub:")
                            .append(liveChannel.isSubscribed()).append("]");
                    // Channel availability is taken is defined in below method.
                    if (SiriusxmObjectConverter.getChannelAvailabilityStatus(liveChannel)) {
                        isTunable = true;
                        break;
                    }
                } else {
                    stringBuilder.append("]");
                }
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, stringBuilder.toString());
        mLogUtility.info(SiriusServiceLogIds.SXM_PRESET_INFO, stringBuilder.toString());
        return isTunable;
    }

    /**
     * @brief Method used to update the preset fetched from cloud and save to EMMA.
     */
    public void updateCloudPreset() {
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        Presets presets = new Presets();
        String msg = "";
        // Remove the currently saved presets from EMMA for saving the new presets.
        // Initially fetches the complete presets from EMMA. Then loop through the preset items and
        // removes them.
        if (userDataService.getPresets(presets).isSuccessful()) {
            VectorStringType keys = presets.getKeys();
            for (int index = SiriusxmConstants.ZERO_VALUE; index < keys.size(); index++) {
                StringType key = keys.at(index);
                // Deleting the presets from EMMA.
                deletePreset(getIndexFromKey(key.get()), presets);
                msg = "Preset deleted in index : " + index;
                mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, msg);
            }
        }
        // Fetch presets from PA and update to EMMA.
        // presetData contains the cloud preset information. Loop through te entire list
        // and save the siriusxm presets to EMMA.
        ArrayList<SiriusxmPresetInfo> presetData = getSiriusPresetData();
        for (int index = ZERO_VALUE; index < presetData.size(); index++) {
            SiriusxmPresetInfo siriusxmPresetInfo = presetData.get(index);
            SiriusxmChannelContent channelContent = siriusxmPresetInfo.getChannelContent();
            StringType key = new StringType(convertIndexToKey(siriusxmPresetInfo.getPresetIndex()));
            if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                String teamKey = channelContent.getHomeTeamKey();
                // Fetching the sports team object, using the team key for saving to EMMA.
                AsyncResult<SportsTeam> sportsTeamAsyncResult = new AsyncResult<SportsTeam>() {
                    @Override
                    public void notifySuccess(SportsTeam value, Object data) {
                        boolean status = userDataService.setPreset(key, value).isSuccessful();
                        Preset.setPreset(key);
                        mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, "Saved sports team"
                                + status);
                    }
                };
                getSportsTeam(teamKey, sportsTeamAsyncResult, null);
            } else {
                int wsid = channelContent.getWSID();
                LiveChannel channel = getLiveChannelBySid(wsid);
                boolean status = userDataService.setPreset(key, channel).isSuccessful();
                Preset.setPreset(key);
                mLogUtility.info(SiriusServiceLogIds.CONNECTED_PROFILE_CLOUD_DATA, "Saved channel" + status);
            }
        }
        // Fetching and updating the current presets and store to PA.
        getSiriusxmPreset();
    }
}