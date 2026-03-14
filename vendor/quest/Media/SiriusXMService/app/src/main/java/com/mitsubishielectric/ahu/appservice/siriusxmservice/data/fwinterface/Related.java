/*
 * @file      Related.java
 * @brief     This class is used to categorize the apis used for Related.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.ApiResult.RESULT_FAIL;

import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.Recommendations;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSportsEvent;

import java.util.ArrayList;

/**
 * @brief This class is used to categorize the apis used for Related.
 */
public class Related extends FwBase implements ILogBase {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Related(ServiceManager serviceManager) {
        super(serviceManager);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method will call the api to get the related channel list.
     * @return int : Api call status success or fail.
     */
    public int getRelatedChannelList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_CHANNEL_LIST_ENTRY);
        int apiStatus = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(getServiceManager());
        NowPlayingInformationType type = new NowPlayingInformationType();
        if (audioPlayerService.nowPlayingInformationType(type).isSuccessful()) {
            if (type.get() == MediaController.NowPlayingInformation.LiveChannel) {
                apiStatus = handleLiveChannelRecommendations(audioPlayerService);
            } else if (type.get() == MediaController.NowPlayingInformation.SportsChannel) {
                apiStatus = handleLiveSportsRecommendations(audioPlayerService);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Unhandled channel type");
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getRelatedChannelList() api result : "
                + (apiStatus == RESULT_FAIL ? "FAIL" : "SUCCESS"));
        mLogUtility.info(SiriusServiceLogIds.RELATED_GET_CHANNEL_LIST,
                (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? "FAILED" : "SUCCESS"));
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method will call the api to get sports channel recommendations.
     * @return status : Api call status success or fail.
     */
    private int handleLiveSportsRecommendations(IAudioPlayerService audioPlayerService) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_LIVE_SPORT_RECOMMENDATION_ENTRY);
        boolean status;
        NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation
                = new NowPlayingSportsChannelInformation();
        status = audioPlayerService
                .getNowPlayingSportsChannelInformation(nowPlayingSportsChannelInformation)
                .isSuccessful();
        if (status) {
            Recommendations recommendations = new Recommendations() {
                @Override
                public void onResult() {
                    super.onResult();
                    VectorSportsEvent sportsEvents = new VectorSportsEvent();
                    if (!isNull()
                            && getSports(sportsEvents) == Status.OK) {
                        addSportChannelAndNotify(sportsEvents);
                    } else {
                        notifyRelatedListError(AsyncStatus.Error);
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "VectorSportsEvent.getSports() failed.");
                    }
                }
            };
            AsyncStatus asyncStatus = nowPlayingSportsChannelInformation
                    .getRelatedRecommendationAsync(recommendations);
            status = (asyncStatus != AsyncStatus.Error);
            notifyRelatedListError(asyncStatus);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "handleLiveSportsRecommendations status." + asyncStatus.toString());
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "handleLiveSportsRecommendations status.");
        }
        TraceLog.exitLog();
        return status ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will create a list of related sports channels.
     * @param  sportsEvents : livechannel object.
     */
    private void addSportChannelAndNotify(VectorSportsEvent sportsEvents) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_SPORT_CHANNEL_NOTIFY_ENTRY);
        if (sportsEvents.isNull()) {
            String eventNull = "RelatedChannelsEvent:VectorSportsEvent is null.";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, eventNull);
        } else {
            long size = sportsEvents.size();
            mLogUtility.info(SiriusServiceLogIds
                    .RELATED_ADD_LIVE_CHANNEL_NOTIFY_SPORTS_EVENT_SIZE, (int) size);
            final Counter counter = new Counter(size);
            final ArrayList<ChannelInfo> list = new ArrayList<>();
            AsyncResult<String> sportsChannelAsyncResult = new AsyncResult<String>() {
                @Override
                public void success(String value, Object data) {
                    int position = ((Bundle) data).getInt(SxmConstants.LIST_INDEX_KEY);
                    log("RelatedSportBg[" + position + "]: " + value,
                            SiriusServiceLogIds.RELATED_SPORTS_BG_TILE_STATUS);
                    list.get(position).setCategoryBackground(value);
                    counter.incrementCount();
                    if (counter.isLimitReached()) {
                        mLogUtility.info(SiriusServiceLogIds
                                        .RELATED_ADD_LIVE_CHANNEL_NOTIFY_SPORTS_EVENT_SIZE_IS_LIMIT_REACHED,
                                list.size());
                        SiriusxmServiceManager.getInstance()
                                .getSiriusxmNotifications()
                                .notifyRelatedChannelList(list);
                    }
                }
            };
            for (int index = SiriusxmConstants.ZERO_VALUE; index < size; index++) {
                SportsEvent sportsEvent = sportsEvents.at(index);
                LiveChannel liveChannel = new LiveChannel();
                if (sportsEvent.getChannel(liveChannel) == Status.OK) {
                    ChannelInfo channelInfo = SiriusxmObjectConverter.getInstance().getChannelInfo(liveChannel);
                    list.add(channelInfo);
                    int listIndex = list.size() - SiriusxmConstants.ONE_VALUE;
                    channelInfo.setChannelIndex(listIndex);
                    getTileBackground(liveChannel, listIndex, sportsChannelAsyncResult);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "SportsEvent.getChannel() failed.");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will call the api get live channel recommendations.
     * @return int : Api call status success or fail.
     */
    private int handleLiveChannelRecommendations(IAudioPlayerService audioPlayerService) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_LIVE_CHANNEL_RECOMMENDATION_ENTRY);
        boolean status;
        NowPlayingLiveChannelInformation info = new NowPlayingLiveChannelInformation();
        status = audioPlayerService.getNowPlayingLiveChannelInformation(info).isSuccessful();
        if (status) {
            Recommendations recommendations = new Recommendations() {
                @Override
                public void onResult() {
                    super.onResult();
                    VectorLiveChannel liveChannels = new VectorLiveChannel();
                    if (getChannels(liveChannels) == Status.OK) {
                        addLiveChannelAndNotify(liveChannels);
                    } else {
                        notifyRelatedListError(AsyncStatus.Error);
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "Recommendations.getChannels() failed.");
                    }
                }
            };
            AsyncStatus stat = info.getRelatedRecommendationAsync(recommendations);
            status = (stat != AsyncStatus.Error);
            notifyRelatedListError(stat);
            if (stat == AsyncStatus.RequestInProgress) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "handleLiveChannelRecommendations InProgress.");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "handleLiveChannelRecommendations InProgress.");
            }
        }
        TraceLog.exitLog();
        return status ? SiriusxmConstants.ApiResult.RESULT_SUCCESS : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will create and notify the list of related live channels.
     * @param liveChannels : The list of live channels.
     */
    private void addLiveChannelAndNotify(VectorLiveChannel liveChannels) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_ADD_LIVE_CHANNEL_NOTIFY_ENTRY);
        if (liveChannels.isNull()) {
            String nullMessage = "related live channels : VectorSportsEvent is null.";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    nullMessage);
        } else {
            long size = liveChannels.size();
            mLogUtility.info(SiriusServiceLogIds
                    .RELATED_ADD_LIVE_CHANNEL_NOTIFY_LIVE_CHANNEL_SIZE, (int) size);
            Counter counter = new Counter(size);
            ArrayList<ChannelInfo> list = new ArrayList<>();
            AsyncResult<String> liveChannelBgCallBack = new AsyncResult<String>() {
                @Override
                public void success(String uriString, Object data) {
                    int position = ((Bundle) data).getInt(SxmConstants.LIST_INDEX_KEY);
                    log("Related_liveChannelBg[" + position + "]: " + uriString,
                            SiriusServiceLogIds.RELATED_ADD_LIV_CHANNEL);
                    list.get(position).setCategoryBackground(uriString);
                    counter.incrementCount();
                    if (counter.isLimitReached()) {
                        mLogUtility.info(SiriusServiceLogIds
                                        .RELATED_ADD_LIVE_CHANNEL_NOTIFY_LIVE_CHANNEL_SIZE_IS_LIMIT_REACHED,
                                        list.size());
                        SiriusxmServiceManager.getInstance()
                                .getSiriusxmNotifications()
                                .notifyRelatedChannelList(list);
                    }
                }
            };
            for (int index = SiriusxmConstants.ZERO_VALUE; index < size; index++) {
                LiveChannel liveChannel = liveChannels.at(index);
                ChannelInfo channelInfo = SiriusxmObjectConverter.getInstance().getChannelInfo(liveChannel);
                list.add(channelInfo);
                int listIndex = list.size() - SiriusxmConstants.ONE_VALUE;
                channelInfo.setChannelIndex(listIndex);
                getTileBackground(liveChannel, listIndex, liveChannelBgCallBack);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the tile background for live channels.
     *       Background is the live channel primary category background.
     * @param liveChannel : Emma object live channel.
     * @param index       : Index of list
     * @param callback    : The call back for the user.
     */
    private void getTileBackground(LiveChannel liveChannel, int index, AsyncResult<String> callback) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.RELATED_GET_TILE_BG_ENTRY);
        Category category = new Category();
        Bundle bundle = new Bundle();
        bundle.putInt(SxmConstants.LIST_INDEX_KEY, index);
        if (liveChannel.getPrimaryCategory(category) == Status.OK) {
            FwImages.getCategoryBackground(category, bundle, callback);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getTileBackground failure.");
            callback.success("", bundle);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify when getRelatedRecommendationAsync fails.
     * @param asyncStatus : Object of AsyncStatus.
     */
    private void notifyRelatedListError(AsyncStatus asyncStatus) {
        mLogUtility.info(SiriusServiceLogIds.RELATED_ASYNC_API_STATUS,
                "Val: OK, Error, ReqInProgress- " + asyncStatus.swigValue());
        if (asyncStatus == AsyncStatus.Error) {
            SiriusxmServiceManager.getInstance()
                    .getSiriusxmNotifications()
                    .notifyRelatedListError();
        }
    }
}
