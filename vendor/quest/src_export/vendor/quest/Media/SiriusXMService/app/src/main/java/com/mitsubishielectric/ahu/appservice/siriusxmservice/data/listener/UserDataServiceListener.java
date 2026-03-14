/**
 * @file      UserDataServiceListener.java
 * @brief     This is the stub class for callbacks from Siriusxm Framework UserDataService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.EQUAL;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Controls;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceManagerWatcher;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.BannerUpdateChangeEvent;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ChannelListChangeEvent;
import com.siriusxm.emma.generated.ChannelTableState;
import com.siriusxm.emma.generated.ChannelTableStateChangeEvent;
import com.siriusxm.emma.generated.FreeToAirPeriodChangeEvent;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ListenerProfile;
import com.siriusxm.emma.generated.ListenerProfileChangeData;
import com.siriusxm.emma.generated.ListenerProfileChangeEvent;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.LiveProgressBufferChangeEvent;
import com.siriusxm.emma.generated.LiveProgressNotification;
import com.siriusxm.emma.generated.LogoItemInfo;
import com.siriusxm.emma.generated.LogoNotificationEvent;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SatSubscriptionStatusChangeEvent;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsLiveEventUpdateEvent;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.UserInboxMessagesChangeEvent;
import com.siriusxm.emma.generated.UserMessageEvent;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorUserNotificationType;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Callbacks from Siriusxm Framework UserDataService.
 */
public class UserDataServiceListener extends IServiceListener {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Control class object.
     */
    private Controls mControl;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keeping the service listener pointer.
     */
    private IServiceListenerWeakPtr mWeakPtr;

    /**
     * Member variable for keeping handler.
     */
    private Handler mHandler;

    /**
     * Member variable for keeping runnable.
     */
    private Runnable mRunnable;

    /**
     * @brief This is the default constructor for UserDataServiceListener.
     */
    public UserDataServiceListener(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mControl = new Controls(serviceManager);
        mHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * @brief Callback from emma service to notify service ready status.
     * @param state : Status of service connection.
     */
    @Override
    public void onServiceStateUpdate(ServiceState state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ServiceState" + state.toString());
        String serviceState = state.toString();
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_STATE, serviceState);
        SiriusxmExtendedServiceManager.getInstance()
                .onServiceStateUpdate(ServiceManagerWatcher.USER_DATA_SERVICE_ID, state);
        TraceLog.entryLog();
    }

    /**
     * @brief This method triggered for service events from emma for user data service.
     * @param  event : Service event of the updated content.
     */
    @Override
    public void onUpdate(ServiceEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "event name: " + event.getName());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "verify event.isNull " + event.isNull());
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_ON_UPDATE,
                    event.getName());
            if (UserMessageEvent.compare(event) == EQUAL) {
                handleUserMessageEvent(UserMessageEvent.typeCast(event));
            } else if (ChannelListChangeEvent.compare(event) == EQUAL) {
                mLogUtility.info(SiriusServiceLogIds.CHANNEL_CHANGE_UPDATE_EVENT, "ChannelListChangeEvent");
                handleListChangeEvent(SxmConstants.ChannelChange.LIST);
            } else if (ChannelTableStateChangeEvent.compare(event) == EQUAL) {
                boolean isAvailable = handleEvent(ChannelTableStateChangeEvent.typeCast(event));
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "ChannelTableStateChangeEvent availability " + isAvailable);
                mLogUtility.info(SiriusServiceLogIds.CHANNEL_CHANGE_UPDATE_EVENT, "ChannelTableStateChangeEvent");
                handleListChangeEvent(SxmConstants.ChannelChange.TABLE);
            } else if (BannerUpdateChangeEvent.compare(event) == EQUAL) {
                mLogUtility.info(SiriusServiceLogIds.CHANNEL_CHANGE_UPDATE_EVENT, "BannerUpdateChangeEvent");
                handleListChangeEvent(SxmConstants.ChannelChange.BANNER);
            } else if (SatSubscriptionStatusChangeEvent.compare(event) == EQUAL) {
                handleEvent(SatSubscriptionStatusChangeEvent.typeCast(event));
            } else if (LiveProgressBufferChangeEvent.compare(event) == EQUAL) {
                handleEvent(LiveProgressBufferChangeEvent.typeCast(event));
            } else if (FreeToAirPeriodChangeEvent.compare(event) == EQUAL) {
                handleEvent(FreeToAirPeriodChangeEvent.typeCast(event));
            } else if (SportsLiveEventUpdateEvent.compare(event) == EQUAL) {
                handleEvent(SportsLiveEventUpdateEvent.typeCast(event));
            } else if (LogoNotificationEvent.compare(event) == EQUAL) {
                handleEventLogoUpdate(LogoNotificationEvent.typeCast(event));
            } else if (UserInboxMessagesChangeEvent.compare(event) == EQUAL) {
                handleUserInboxMessagesChangeEvent(UserInboxMessagesChangeEvent.typeCast(event));
            } else if (ListenerProfileChangeEvent.compare(event) == EQUAL) {
                handleEvent(ListenerProfileChangeEvent.typeCast(event));
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Event unhandled " + event.getName());
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Event is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be handling the ChannelTableStateChange event.
     * @param event : ChannelTableStateChange event.
     * @return isAvailable : Channel Table state availability.
     */
    private boolean handleEvent(ChannelTableStateChangeEvent event) {
        TraceLog.entryLog();
        boolean isAvailable;
        ChannelTableState status = event.getData();
        String state = status.toString();
        String available = "Available";
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SAT_SUB_UPDATE,
                "status of Tablestate" + state);
        if (available.equalsIgnoreCase(state)) {
            isAvailable = true;
        } else {
            isAvailable = false;
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "handleEvent: Tablestate" + state + isAvailable);
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @brief This method will be handling the listener profile change event.
     * @param listenerProfileChangeEvent : ListenerProfile change event.
     */
    private void handleEvent(ListenerProfileChangeEvent listenerProfileChangeEvent) {
        ListenerProfileChangeData data = listenerProfileChangeEvent.getData();
        ListenerProfile.ProfileChangeType changeType = data.getChangeType();
        String message = "ListenerProfileChangeEvent: " + changeType.toString()
                + " gupId: " + data.getListenerProfile().gupId()
                + " oemId: " + ClientInfo.INSTANCE.oemid();
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_DELETE_PROFILE_SUCCESS, message);
        if (changeType == ListenerProfile.ProfileChangeType.GupIdReAssign) {
            mHandler.post(() -> {
                mHandler.removeCallbacks(mRunnable);
                mRunnable = () -> SiriusxmServiceManager.getInstance().onAccountLoaded();
                mHandler.postDelayed(mRunnable, 2500);
            });
        } else if (changeType == ListenerProfile.ProfileChangeType.Active) {
            // Fix for refreshing preset list in HMI when account is changed after IGN.
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .onPresetChanged(SiriusxmConstants.INDEX, null);
        } else {
            mLogUtility.info(SiriusServiceLogIds.ACCOUNT_DELETE_PROFILE_SUCCESS, "Unhandled type");
        }
    }

    /**
     * @brief This method is used to handle service event for live sports events.
     * @param sportsLiveEventUpdateEvent :  Sports Event emma object.
     */
    private void handleEvent(SportsLiveEventUpdateEvent sportsLiveEventUpdateEvent) {
        TraceLog.entryLog();
        if (sportsLiveEventUpdateEvent != null && sportsLiveEventUpdateEvent.getData() != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SportsLiveEventUpdateEvent onUpdate received");
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_LIVE_SPORTS_DATA_EVENT, "notify");
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyLiveSportsUpdate();
            SiriusxmServiceManager.getInstance().updatePresetSportsTeamAvailability();

            // For updating sports contextual banners in channel list.
            SiriusxmObjectConverter.getInstance().getLiveSportsChannelList();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SportsLiveEventUpdateEvent is null ");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "sportsLiveEventUpdateEvent");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the free to air period change even.
     * @param event : Free to air period change event from emma.
     */
    private void handleEvent(FreeToAirPeriodChangeEvent event) {
        TraceLog.entryLog();
        if (event != null) {
            String message = "Free-to-air Period " + (event.getData() ? "Started" : "Ended");
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "FreeToAir getData(" + event.getData() + ") message : " + message);
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_ON_UPDATE_FTA_PERIOD,
                    "FreeToAir getData(" + event.getData() + ") message : " + message);

            // CACDF-115115 issue fix.
            // tuneToDefaultChannel() is called only when FTA is over and sxm is unsubscribed.
            int subscriptionStatus = SiriusxmCommonInfo.getInstance().getSubscriptionStatus();
            mLogUtility.info(SiriusServiceLogIds.ACCOUNT_SUBSCRIPTION_STATUS, "FTA :" + subscriptionStatus);
            if ((!event.getData()) && (SiriusxmConstants.SubscriptionStatus.SUBSCRIBED != subscriptionStatus)) {
                mControl.tuneToDefaultChannel();
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Object is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the subscription status change event.
     * @param event : Subscription status change event from emma.
     */
    private void handleEvent(SatSubscriptionStatusChangeEvent event) {
        TraceLog.entryLog();
        SATSubscriptionStatus status = event.getData();
        int result = SiriusxmObjectConverter.getInstance().getSubscriptionStatus(status);
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SAT_SUB_UPDATE,
                "SatSubscriptionStatus" + result);
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifySubscriptionStatus(result);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle the live progress update for now playing screen.
     * @param liveProgressBufferChangeEvent : Emma object for live progress now playing update.
     */
    private void handleEvent(LiveProgressBufferChangeEvent liveProgressBufferChangeEvent) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_LIVE_PROGRESS_CHANGE,
                "handleEventLiveProgressBufferChangeEvent");
        LiveProgressNotification notification = liveProgressBufferChangeEvent.getData();
        if (notification != null) {
            LiveProgress liveProgress = new LiveProgress();
            liveProgress.setTimeToLive(notification.timeToLive().get());
            liveProgress.setPlayPercentOfTotalBuffer(notification.playPercentOfTotalBuffer());
            liveProgress.setPlayPercentOfFilledBuffer(notification.playPercentOfFilledBuffer());
            liveProgress.setBufferFillPercentOfTotalBuffer(notification
                    .bufferFillPercentOfTotalBuffer());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "LiveProgressNotification " + liveProgress.toString());
            SiriusxmCommonInfo.getInstance().setLiveProgress(liveProgress);
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyLiveProgressChange(liveProgress);
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "LiveProgressNotification is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the channel list change event.
     * @param type : Channel list event type.
     */
    private void handleListChangeEvent(int type) {
        TraceLog.entryLog();
        if (!shouldUpdateChannelList(type)) {
            return;
        }
        // channel list and category list update.
        SiriusxmServiceManager.getInstance()
                .getSiriusxmNotifications().notifyChannelListChangeEvent();
        if (SiriusxmCommonInfo.getInstance().getCurrentState() == SiriusxmConstants.ServiceState.READY) {
            updateChannelInfo();
        } else {
            mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_EMMA_NOT_READY);
        }
        // Clearing channel list logo moved to getImage method itself.
        // Clearing the category tile background directory.
        FwImages.clearDirectory(SxmConstants.CATEGORY_BG_TILE_PATH);
        // Clearing the category logo directory.
        FwImages.clearDirectory(SxmConstants.CATEGORY_LOGO_DIR_PATH);
        // Clearing the super category logo directory.
        FwImages.clearDirectory(SxmConstants.SUPER_CATEGORY_LOGO_DIR_PATH);
        SiriusxmServiceManager.getInstance().callGetChannelListApi(true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to check the channel list need to be handled or not.
     *        ChannelListChangeEvent, ChannelTableStateChangeEvent & BannerUpdateChangeEvent
     *        If the above three comes in the same time only the first will be processed.
     *        If the processing event comes again the new one will be handled.
     *        On AsyncTask completion the processing event reference will be cleared.
     * @param eventId : Event if for ChannelListChangeEvent, ChannelTableStateChangeEvent
     *                  & BannerUpdateChangeEvent. check SxmConstants.ChannelChange
     * @return boolean : channel list should be updated or not.
     */
    private boolean shouldUpdateChannelList(int eventId) {
        boolean status;
        int currentEventId = SiriusxmCommonInfo.getInstance().getCurrentListUpdateEvent();
        if (currentEventId == SxmConstants.ChannelChange.NONE || currentEventId == eventId) {
            SiriusxmCommonInfo.getInstance().setCurrentListUpdateEvent(eventId);
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief This method is used to update the current channel info in service.
     */
    private void updateChannelInfo() {
        TraceLog.entryLog();
        ChannelInfo info = SiriusxmCommonInfo.getInstance().getCurrentChannelInfo();
        LiveChannel live = new LiveChannel();
        if (info != null) {
            Status status = new UserData().getChannelByChannelNumber(live, new UInt(info.getChannelNumber()));
            if (status == Status.OK) {
                ChannelInfo channelInfo = SiriusxmObjectConverter.getInstance().getChannelInfo(live);
                channelInfo.setChannelIndex(info.getChannelIndex());
                channelInfo.setChannelType(info.getChannelType());
                channelInfo.setCategoryBackground(info.getCategoryBackground());
                SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(channelInfo);
                SiriusxmCommonInfo.getInstance().setCurrentChannelIndex(info.getChannelIndex());
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "saving channel info index : "
                        + info.getChannelIndex());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle user message notification event.
     * @param event : The user message event.
     */
    public void handleUserMessageEvent(UserMessageEvent event) {
        TraceLog.entryLog();
        if (event != null && !event.isNull()
                && !event.getData().isNull()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "UserMessageEvent : "
                    + " name : " + event.getName()
                    + " description : " + event.getDescription()
                    + " event id : " + event.getEventId()
                    + " service id : " + event.getServiceId());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleUserMessageEvent is null");
        }

        UserNotification message = new UserNotification();
        String userMessage = message.toString();
        IUserDataService service = ServiceUtil.getUserDataService(mServiceManager);
        if (service.getFirstMessage(message).isSuccessful() && !message.isNull()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "addAndShowMessage" + message.toString());
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_USER_MESSAGE, userMessage);
            NotificationQueueManger.getInstance().addAndShowMessage(message);
        } else {
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_USER_MESSAGE, "getFirstMessage failed.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle user inbox message change event.
     * @param event : The user message event.
     */
    private void handleUserInboxMessagesChangeEvent(UserInboxMessagesChangeEvent event) {
        TraceLog.entryLog();
        if (!event.isNull()
                && !event.getData().isNull()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "UserInboxMessagesChangeEvent : "
                    + " name : " + event.getName()
                    + " description : " + event.getDescription()
                    + " event id : " + event.getEventId()
                    + " service id : " + event.getServiceId());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "UserInboxMessagesChangeEvent is null.");
        }
        List<String> prevInboxMessageList = NotificationQueueManger.getInstance().getInboxMessageList();
        ArrayList<String> inboxMessageList = new ArrayList<>();
        IUserDataService service = ServiceUtil.getUserDataService(mServiceManager);
        VectorUserNotificationType messages = NotificationQueueManger.getInstance().getInboxMessages(service);
        for (int i = 0; i < messages.size(); i++) {
            inboxMessageList.add(messages.at(i).getGuid());
            if (prevInboxMessageList.contains(messages.at(i).getGuid())) {
                prevInboxMessageList.remove(messages.at(i).getGuid());
                mLogUtility.info(SiriusServiceLogIds.REMOVED_GUID_INBOX_CHANGE_EVENT,
                        messages.at(i).getGuid());
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "no change in inbox messages");
            }
        }
        NotificationQueueManger.getInstance().setInboxMessageList(inboxMessageList);
        if (prevInboxMessageList != null) {
            SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                    .notifyUserInboxMessageChangeEvent(prevInboxMessageList);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "prevInboxMessageList");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method registering UserDataService listener.
     */
    public void registerListener() {
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!userDataService.addServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in registerListener";
        } else {
            message = "Successful registerListener";
        }
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_REGISTER_LISTENER, message);
    }

    /**
     * @brief This method removes UserDataService listener.
     */
    public void removeListener() {
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        mWeakPtr = new IServiceListenerWeakPtr(this);
        String message;
        if (!userDataService.removeServiceListener(mWeakPtr).isSuccessful()) {
            message = "Error in removeListener";
        } else {
            message = "Successful removeListener";
        }
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_REMOVE_LISTENER, message);
    }

    /**
     * @brief This method is used to handle the logo update event.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private void handleEventLogoUpdate(LogoNotificationEvent logoNotificationEvent) {
        TraceLog.entryLog();
        String message;
        if (logoNotificationEvent != null
                && logoNotificationEvent.getData() != null
                && logoNotificationEvent.getData().getLogoItemType() != null) {
            LogoItemInfo.LogoItem logoItemType = logoNotificationEvent.getData().getLogoItemType();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "LogoNotificationEvent type: " + logoItemType.toString());
            mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_LOGO_UPDATE,
                    logoItemType.toString());
            final int item = logoItemType.swigValue();
            AsyncResult<String> callback = getSaveImageSuccessCallback(item);
            if (LogoItemInfo.LogoItem.LiveChannel.toString().equals(logoItemType.toString())) {
                message = getLiveChannelLogoUpdateStatus(logoNotificationEvent, callback);
            } else if (LogoItemInfo.LogoItem.SportsTeam.toString().equals(logoItemType.toString())) {
                message = getSportsTeamLogoUpdateStatus(logoNotificationEvent, callback);
            } else if (LogoItemInfo.LogoItem.SportsLeague.toString().equals(logoItemType.toString())) {
                message = getSportsLeagueLogoUpdateStatus(logoNotificationEvent, callback);
            } else if (LogoItemInfo.LogoItem.Category.toString().equals(logoItemType.toString())) {
                message = getCategoryLogoUpdateStatus(logoNotificationEvent, callback);
            } else if (LogoItemInfo.LogoItem.SuperCategory.toString().equals(logoItemType.toString())) {
                message = getSuperCategoryLogoUpdateStatus(logoNotificationEvent, callback);
            } else {
                message = "LogoNotificationEvent type not handled for " + logoItemType.toString();
            }
        } else {
            message = "LogoNotificationEvent is null";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_LOGO_UPDATE, message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle the logo update event for LiveChannel.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private String getLiveChannelLogoUpdateStatus(LogoNotificationEvent logoNotificationEvent,
                                                  AsyncResult<String> callback) {
        String message;
        LiveChannel liveChannel = new LiveChannel();
        if (logoNotificationEvent.getData().getLiveChannel(liveChannel) == Status.OK) {
            int modeTheme;
            int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
            if (modeValue == SiriusxmConstants.ONE_VALUE) {
                modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_LIGHT;
            } else {
                modeTheme = SiriusxmConstants.ImageSelector.CHANNEL_COLOR_CHANNEL_LOGO_ON_DARK;
            }
            message = FwImages.logoUpdateEvent(liveChannel, callback, modeTheme);
            mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE,
                    "getLiveChannelLogoUpdateStatus theme" + modeTheme);
        } else {
            message = "getLiveChannel status: Error";
        }
        return message;
    }

    /**
     * @brief This method is used to handle the logo update event for SportsTeam.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private String getSportsTeamLogoUpdateStatus(LogoNotificationEvent logoNotificationEvent,
                                                  AsyncResult<String> callback) {
        String message;
        SportsTeam sportsTeam = new SportsTeam();
        if (logoNotificationEvent.getData().getSportsTeam(sportsTeam) == Status.OK) {
            int modeTheme;
            int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
            if (modeValue == SiriusxmConstants.ONE_VALUE) {
                modeTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_LIGHT;
            } else {
                modeTheme = SiriusxmConstants.ImageSelector.TEAM_LOGO_ON_DARK;
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE, "getSportsTeamLogoUpdateStatus theme"
                    + modeTheme);
            message =  FwImages.logoUpdateEvent(sportsTeam, callback, modeTheme);
        } else {
            message = "getSportsTeam status: Error";
        }
        return message;
    }

    /**
     * @brief This method is used to handle the logo update event for SportsLeague.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private String getSportsLeagueLogoUpdateStatus(LogoNotificationEvent logoNotificationEvent,
                                                  AsyncResult<String> callback) {
        String message;
        SportsLeague sportsLeague = new SportsLeague();
        if (logoNotificationEvent.getData().getSportsLeague(sportsLeague) == Status.OK) {
            int modeTheme;
            int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
            if (modeValue == SiriusxmConstants.ONE_VALUE) {
                modeTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_LIGHT_MEDIUM;
            } else {
                modeTheme = SiriusxmConstants.ImageSelector.LEAGUE_LOGO_ON_DARK_MEDIUM;
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE, "getSportsLeagueLogoUpdateStatus theme"
                    + modeTheme);
            message = FwImages.logoUpdateEvent(sportsLeague, callback, modeTheme);
        } else {
            message = "getSportsLeague status: Error";
        }
        return message;
    }

    /**
     * @brief This method is used to handle the logo update event for Category.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private String getCategoryLogoUpdateStatus(LogoNotificationEvent logoNotificationEvent,
                                                  AsyncResult<String> callback) {
        String message;
        Category sportsLeague = new Category();
        if (logoNotificationEvent.getData().getCategory(sportsLeague) == Status.OK) {
            int modeTheme;
            int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
            if (modeValue == SiriusxmConstants.ONE_VALUE) {
                modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT;
            } else {
                modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK;
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE, "getCategoryLogoUpdateStatus theme"
                    + modeTheme);
            message = FwImages.logoUpdateEvent(sportsLeague, callback, modeTheme);
        } else {
            message = "getCategory status: Error";
        }
        return message;
    }

    /**
     * @brief This method is used to handle the logo update event for SuperCategory.
     * @param logoNotificationEvent : Emma object for logo update event.
     */
    private String getSuperCategoryLogoUpdateStatus(LogoNotificationEvent logoNotificationEvent,
                                                  AsyncResult<String> callback) {
        String message;
        SuperCategory superCategory = new SuperCategory();
        if (logoNotificationEvent.getData().getSuperCategory(superCategory) == Status.OK) {
            int modeTheme;
            int modeValue = SiriusxmCommonInfo.getInstance().getThemeModeValue();
            if (modeValue == SiriusxmConstants.ONE_VALUE) {
                modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_LIGHT_MEDIUM;
            } else {
                modeTheme = SiriusxmConstants.ImageSelector.CATEGORY_ICON_ON_DARK_MEDIUM;
            }
            mLogUtility.info(SiriusServiceLogIds.SXM_LOGO_THEME_MODE, "getSuperCategoryLogoUpdateStatus theme"
                    + modeTheme);
            message =  FwImages.logoUpdateEvent(superCategory, callback, modeTheme);
        } else {
            message = "getSuperCategory status: Error";
        }
        return message;
    }

    /**
     * @brief This method is used to get callback object for save image functionality.
     * @param item : Type of logo item.
     * @return AsyncResult : Async callback object.
     */
    private AsyncResult<String> getSaveImageSuccessCallback(int item) {
        return new AsyncResult<String>() {
            @Override
            public void success(String value) {
                int updatedContent = 0;

                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "Logo update event notify hmi calling for " + value);
                if (item == LogoItemInfo.LogoItem.LiveChannel.swigValue()) {
                    updatedContent = SiriusxmConstants.LogoItem.LIVE_CHANNEL;
                } else if (item == LogoItemInfo.LogoItem.SuperCategory.swigValue()) {
                    updatedContent = SiriusxmConstants.LogoItem.SUPER_CATEGORY;
                } else if (item == LogoItemInfo.LogoItem.Category.swigValue()) {
                    updatedContent = SiriusxmConstants.LogoItem.CATEGORY;
                } else if (item == LogoItemInfo.LogoItem.SportsLeague.swigValue()) {
                    updatedContent = SiriusxmConstants.LogoItem.SPORTS_LEAGUE;
                } else if (item == LogoItemInfo.LogoItem.SportsTeam.swigValue()) {
                    updatedContent = SiriusxmConstants.LogoItem.SPORTS_TEAM;
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "Error LogoItem value unidentified");
                }
                if (updatedContent != 0) {
                    SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                            .onNotifyLogoUpdateEvent(updatedContent);
                }

                mLogUtility.info(SiriusServiceLogIds.USER_DATA_SERVICE_LISTENER_SERVICE_LOGO_UPDATE,
                        "callback:" + updatedContent + "val:" + value);
            }
        };
    }
}
