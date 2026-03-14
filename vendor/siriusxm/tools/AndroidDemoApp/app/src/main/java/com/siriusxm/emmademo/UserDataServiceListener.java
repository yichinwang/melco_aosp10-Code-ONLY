package com.siriusxm.emmademo;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import com.siriusxm.emma.generated.AlertsChangeEvent;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.ChannelListChangeEvent;
import com.siriusxm.emma.generated.ChannelListPDTChangeEvent;
import com.siriusxm.emma.generated.FaveUpdateEvent;
import com.siriusxm.emma.generated.Favorites;
import com.siriusxm.emma.generated.FreeToAirPeriodChangeEvent;
import com.siriusxm.emma.generated.IServiceConfiguration;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IvsmAudioPlayCompleteEvent;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NotificationEvent;
import com.siriusxm.emma.generated.PresetsChangeEvent;
import com.siriusxm.emma.generated.RecentChannelsEpisodesUpdateEvent;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SatSubscriptionStatusChangeEvent;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UserAccountChallengeEvent;
import com.siriusxm.emma.generated.UserAccountChangeEvent;
import com.siriusxm.emma.generated.UserAccountLogoutEvent;
import com.siriusxm.emma.generated.UserClientConfigChangeEvent;
import com.siriusxm.emma.generated.UserCredentialsDevice;
import com.siriusxm.emma.generated.UserDataForceUpdateEvent;
import com.siriusxm.emma.generated.UserInboxMessagesChangeEvent;
import com.siriusxm.emma.generated.UserMessageEvent;
import com.siriusxm.emma.generated.UserMessageExpiredEvent;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.UserProfileChangeEvent;
import com.siriusxm.emma.generated.UserSettingChangeEvent;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorSuperCategory;
import com.siriusxm.emma.generated.VectorUserNotificationType;
import com.siriusxm.emma.generated.WelcomeMessageEvent;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;
import com.siriusxm.emma.platform.clientstatus.ClientStatus;

import com.siriusxm.emmademo.notifications.NotificationUtil;

public class UserDataServiceListener extends IServiceListener {


    public static final String TAG = UserDataServiceListener.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private boolean mIsChallengeValidationRequired;

    private IServiceListenerWeakPtr mWeakPtr;
    private Context mContext;

    public UserDataServiceListener(ServiceManager serviceManager, boolean isChallengeValidationRequired, MainViewCallback mainViewCallback, Context context) {
        mServiceManager = serviceManager;
        mMainViewCallback = mainViewCallback;
        mIsChallengeValidationRequired = isChallengeValidationRequired;
        mContext = context;
    }

    @Override
    public void onServiceStateUpdate(ServiceState state) {
        Log.d(TAG, "onServiceStateUpdate: " + state.toString());
    }

    @Override
    public void onServiceConfigurationChange(IServiceConfiguration configuration) {
        Log.d(TAG, "onServiceConfigurationChange: " + configuration.toString());
    }

    @Override
    public void onUpdate(ServiceEvent event) {
        Log.d(TAG, "onUpdate: " + event.getName());

        if (0 == UserAccountChangeEvent.compare(event)) {

        } else if (0 == UserDataForceUpdateEvent.compare(event)) {

        } else if (0 == UserClientConfigChangeEvent.compare(event)) {

        } else if (0 == UserAccountChallengeEvent.compare(event)) {

            Log.d(TAG, "UserAccountChallenge Event received for DeviceId based auth");

            UserAccountChallengeEvent userAccountChallengeEvent = UserAccountChallengeEvent.typeCast(event);

            UserCredentialsDevice userCredentialsDevice = userAccountChallengeEvent.getData();
            IUserDataService userDataService = ServiceUtil.getUserDataService();
            if(userDataService == null) {
                Log.e(TAG, "userDataService null on UserAccountChallengeEvent");
                return;
            }

            //timing is such that UserCredentialsDevice can not be trusted for
            // isChallengeValidationRequired
            userCredentialsDevice.setUseSimulationChallengeValidation(!mIsChallengeValidationRequired);

            AnalyticsUtil.onUserAccountChallengeEvent(mIsChallengeValidationRequired, mServiceManager, ClientInfo.INSTANCE);

            if (mIsChallengeValidationRequired) {

                Log.d(TAG, "Using DeviceId based auth");

                //get values

                //deviceState
                StringType deviceState = new StringType();
                userDataService.SAT_getDeviceState(deviceState);

                //challengeString
                StringType challengeString = new StringType(userCredentialsDevice.challenge());
                userDataService.SAT_setChallenge(challengeString);

                //validationString
                StringType validationString = new StringType();
                userDataService.SAT_getChallengeResponse(validationString);

                //make other assignments
                userCredentialsDevice.setChallengeValidation(validationString.get());
                userCredentialsDevice.setChallengeDeviceState(deviceState.get());
                userCredentialsDevice.setChallengeDeviceMode(UserCredentialsDevice.DeviceMode.Standard);
            } else {
                Log.d(TAG, "Using Simulated DeviceId based auth");
            }

            userDataService.loginAccount(userCredentialsDevice);
        } else if (0 == UserAccountLogoutEvent.compare(event)) {

        } else if (0 == UserProfileChangeEvent.compare(event)) {
            Log.d(TAG, "UserProfileChangeEvent: " + event.getName());
        } else if (0 == PresetsChangeEvent.compare(event)) {
            Log.d(TAG,"PresetsChangeEvent: " + event.getName());
        } else if (0 == FaveUpdateEvent.compare(event)) {
            Log.d(TAG,"FaveUpdateEvent: " + event.getName());
            FaveUpdateEvent faveUpdateEvent = FaveUpdateEvent.typeCast(event);
            Favorites favorites = new Favorites(faveUpdateEvent.getData());
            FavoritesUtil.getInstance(mServiceManager, mMainViewCallback).updateFavorites(favorites);
        } else if (0 == AlertsChangeEvent.compare(event)) {

        } else if (0 == UserSettingChangeEvent.compare(event)) {
            Log.d(TAG,"UserSettingChangeEvent: " + event.getName());
            UserSettingChangeEvent userSettingChangeEvent = UserSettingChangeEvent.typeCast(event);
            String testStr = userSettingChangeEvent.getData();
            Log.d(TAG,"UserSettingChangeEvent: getData = " + testStr);
        } else if (0 == RecentChannelsEpisodesUpdateEvent.compare(event)) {

        } else if (0 == NotificationEvent.compare(event)) {

        } else if (0 == FreeToAirPeriodChangeEvent.compare(event)) {
            FreeToAirPeriodChangeEvent freeToAirPeriodChangeEvent = FreeToAirPeriodChangeEvent.typeCast(event);
            handleEvent(freeToAirPeriodChangeEvent);
        } else if (0 == ChannelListChangeEvent.compare(event)) {
            ChannelListChangeEvent channelListChangeEvent = ChannelListChangeEvent.typeCast(event);
//            handleEvent(channelListChangeEvent);
        } else if (0 == ChannelListPDTChangeEvent.compare(event)) {

        } else if (0 == SatSubscriptionStatusChangeEvent.compare(event)) {
			SatSubscriptionStatusChangeEvent satSubscriptionStatusChangeEvent = SatSubscriptionStatusChangeEvent.typeCast(event);
            handleEvent(satSubscriptionStatusChangeEvent);
        } else if (0 == WelcomeMessageEvent.compare(event)) {
            WelcomeMessageEvent wmEvent = WelcomeMessageEvent.typeCast(event);
            handleWelcomeMessageEvent(wmEvent);
        } else if (0 == UserMessageEvent.compare(event)) {
            UserMessageEvent userMessageEvent = UserMessageEvent.typeCast(event);
            handleEvent(userMessageEvent);
        } else if (0 == IvsmAudioPlayCompleteEvent.compare(event)) {
            mMainViewCallback.appendInfo("Received IvsmAudioPlayComplete Event");
        } else if (0 == UserInboxMessagesChangeEvent.compare(event)) {
            Log.d(TAG, "UserInboxMessagesChangeEvent received");
            UserInboxMessagesChangeEvent uimcEvent = UserInboxMessagesChangeEvent.typeCast(event);
            handleUserInboxMessagesChangeEvent(uimcEvent);
        } else if (0 == UserMessageExpiredEvent.compare(event)) {
            Log.d(TAG, "UserMessageExpiredEvent Received");
            UserMessageExpiredEvent expireEvent = UserMessageExpiredEvent.typeCast(event);
            handleEvent(expireEvent);
        }
    }

    private void handleEvent(UserMessageEvent event) {
        Log.d(TAG,"UserMessageEvent received");

        if (ClientStatus.INSTANCE.isBackground()){
            Log.d(TAG,"notification, client is in background");
            ((Activity)mContext).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    UserMessageUtil.showBackgroundNotification(mContext);
                }
            });

        } else {
            Log.d(TAG,"notification, client is NOT in background");
            ((Activity)mContext).runOnUiThread(new Runnable() {
                @Override
                public void run() {
                   UserMessageUtil.showUserMessage(mMainViewCallback);
                }
            });
        }
    }

    private void handleEvent(UserMessageExpiredEvent event) {
        Log.d(TAG,"UserMessageExpiredEvent received");
        UserNotification notification = event.getData();
        String guid = notification.getGuid();
        Log.d(TAG,"notification, client background status is " + ClientStatus.INSTANCE.isBackground() + " with guid: " + guid);
        ((Activity)mContext).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                NotificationUtil.INSTANCE.notificationExpired((Activity)mContext, notification);
            }
        });
    }

    private void handleEvent(SatSubscriptionStatusChangeEvent event) {
        Log.d(TAG,"SatSubscriptionStatusChangeEvent received");
        SATSubscriptionStatus satSubscriptionStatus = event.getData();
        Log.d(TAG,"SatSubscription status changed:" + satSubscriptionStatus);
    }

    private void handleEvent(FreeToAirPeriodChangeEvent event) {
        Log.d(TAG,"FreeToAirPeriodChangeEvent received");
        if(event == null || event.isNull()) {
            Log.d(TAG,"FreeToAirPeriodChangeEvent null");
        } else if (event.getData()) {
            Log.d(TAG,"Free-to-air Period Started");
        } else {
            Log.d(TAG,"Free-to-air Period Ended");
        }
    }

    private void handleEvent(ChannelListChangeEvent event) {
        Log.d(TAG,"onChannelListChange received");
        try {
            VectorSuperCategory superCategories = BrowseUtil.getSuperCategories(mServiceManager);
            VectorCategory categories = new VectorCategory();
            for(int i = 0; i < superCategories.size(); i++) {
                SuperCategory superCategory = superCategories.at(i);
                Log.d(TAG,"SuperCategory Name: " + superCategory.name() + ", shortName: " + superCategory.shortName());
                superCategory.getCategories(categories);
                for(int j = 0; j < categories.size(); j++) {
                    Category category = categories.at(j);
                    Log.d(TAG,"categoryName: " + category.name() + ", shortName: " + category.shortName() + ", onDemandShowCount: " + category.onDemandShowCount());
                    VectorLiveChannel channels = new VectorLiveChannel();
                    if (category.getChannels(channels) == Status.OK) {
                        for(int k = 0; k < channels.size(); k++) {
                            LiveChannel channel = channels.at(k);
                            Log.d(TAG,"ChannelName: " + channel.name() + ", shortName: " + channel.shortName() + ", shortDescp: " + channel.shortDescription());
                        }
                    }
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void handleWelcomeMessageEvent(WelcomeMessageEvent event) {
        Log.i(TAG, "Received WelcomeMessagEvent");
        mMainViewCallback.receivedWelcomeMessage();
    }

    private void handleUserInboxMessagesChangeEvent(UserInboxMessagesChangeEvent uimcEvent) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if (userDataService == null) {
            throw new IllegalStateException("Received a UserInboxMessagesChangeEvent while userDataService is unavailable");
        }
        VectorUserNotificationType messages = new VectorUserNotificationType();
        if (!userDataService.getInboxMsgs(messages).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "Received UserInboxMessagesChangeEvent: but could not getInboxMsgs!");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Received UserInboxMessagesChangeEvent:\n\n");
        for (int i = 0; i < messages.size(); i++) {
            builder.append("Inbox message ").append(i + 1).append(": ");
            UserNotification message = messages.at(i);
            builder.append("  Title Text: '").append(message.getTitleText()).append("',");
            builder.append("  Body Text: '").append(message.getBodyText()).append('\'');
            builder.append('\n');
        }
        String text = builder.toString();
        Log.i(TAG, text);
        mMainViewCallback.displayGeneralInfo(text);
    }

    void registerListener() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            throw new IllegalStateException("Could not register listener to null service");
        }

        mWeakPtr = new IServiceListenerWeakPtr(this);
        if(!userDataService.addServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in registerListener");
        }
    }

     void unregisterListener() {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            throw new IllegalStateException("Could not unregister listener to null service");
        }

        mWeakPtr = new IServiceListenerWeakPtr(this);
        if (!userDataService.removeServiceListener(mWeakPtr).isSuccessful()) {
            Log.e(TAG, "Error in unregisterListener");
        }
    }
}
