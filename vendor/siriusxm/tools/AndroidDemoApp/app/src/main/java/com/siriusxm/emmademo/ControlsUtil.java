package com.siriusxm.emmademo;

import android.content.Context;
import androidx.annotation.NonNull;
import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.AsyncUInt;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.Char;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.LiveChannelAttribute;
import com.siriusxm.emma.generated.LiveChannelFilter;
import com.siriusxm.emma.generated.Milliseconds;
import com.siriusxm.emma.generated.PlayableItem;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SATSubscriptionStatusType;
import com.siriusxm.emma.generated.SatDiagnostics;
import com.siriusxm.emma.generated.SatIpIndicator;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.SeekItem;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.ServiceStateScalar;
import com.siriusxm.emma.generated.StdVectorNativeChar;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.UserSettingTuneStart;
import com.siriusxm.emma.generated.UserSettings;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorLiveChannelAttribute;
import com.siriusxm.emma.generated.VectorSuperCategory;
import com.siriusxm.emma.generated.VectorSportsAiring;
import com.siriusxm.emma.generated.VectorUInt;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.PlayStateType;

import com.siriusxm.emma.generated.VectorUserNotificationType;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ControlsUtil {

    private static final String TAG = ControlsUtil.class.getSimpleName();

    private static long m_currentChannelNumber = -1;
    private static final long DEFAULT_CHANNEL_NUMBER = 2;

    public static StatusCode tune(ServiceManager serviceManager, PlayableItem playableItem) {
        Log.d(TAG, "tune called for " + playableItem.getItemType());
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        return audioPlayerService.tune(playableItem);
    }

    static StatusCode tuneToNextChannel(ServiceManager serviceManager) {
        Log.d(TAG, "tuneToNextChannel");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }

        if (m_currentChannelNumber == -1) {
            m_currentChannelNumber = getChannelNumber(serviceManager);
        }

        LiveChannel nowPlayingChannel = new LiveChannel();
        userDataService.getChannelByChannelNumber(new UInt(m_currentChannelNumber), nowPlayingChannel);
        if(!nowPlayingChannel.isNull()) {
            LiveChannel nextChannel = new LiveChannel();
            nowPlayingChannel.getNextChannelByNumber(nextChannel);
            if(!nextChannel.isNull()) {
                return audioPlayerService.tune(nextChannel);
            }
        }

        Log.e(TAG,"Couldn't find the next channel and returning error");
        return new StatusCode(StatusCode.SXM_E_ERROR);
    }

    static StatusCode tuneToChannel(ServiceManager serviceManager, final int number) {
        Log.d(TAG, "tuneToChannel");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        LiveChannel liveChannel = new LiveChannel();
        userDataService.getChannelByChannelNumber(new UInt(number), liveChannel);
        if (!liveChannel.isNull()) {
            return audioPlayerService.tune(liveChannel);
        }
        return new StatusCode(StatusCode.SXM_E_ERROR);
    }

    static StatusCode tuneToPreviousChannel(ServiceManager serviceManager) {
        Log.d(TAG, "tuneToPreviousChannel");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }

        if (m_currentChannelNumber == -1) {
            m_currentChannelNumber = getChannelNumber(serviceManager);
        }

        LiveChannel nowPlayingChannel = new LiveChannel();
        userDataService.getChannelByChannelNumber(new UInt(m_currentChannelNumber), nowPlayingChannel);
	if(!nowPlayingChannel.isNull()) {
	    LiveChannel prevChannel = new LiveChannel();
	    nowPlayingChannel.getPreviousChannelByNumber(prevChannel);
	    if(!prevChannel.isNull()) {
	        return audioPlayerService.tune(prevChannel);
	    }
	}
        Log.e(TAG,"Couldn't find the previous channel number and returning error");
        return new StatusCode(StatusCode.SXM_E_ERROR);
    }

    static StatusCode tuneToChannelBySid(ServiceManager serviceManager, final String sid) {
        Log.d(TAG, "tuneToChannelBySid");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        LiveChannel liveChannel = new LiveChannel();
        userDataService.getChannelByChannelSid(new StringType(sid), liveChannel);
        if (!liveChannel.isNull()) {
            return audioPlayerService.tune(liveChannel);
        }
        return new StatusCode(StatusCode.SXM_E_ERROR);
    }

    static StatusCode tuneToEpisode(ServiceManager serviceManager, final Episode episode) {
        Log.d(TAG, "tuneToEpisode");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        audioPlayerService.setAutoPlayEnabled(true);
        return audioPlayerService.tune(episode);
    }

    static StatusCode tuneToSportsEvent(ServiceManager serviceManager, final SportsEvent sportsEvent, boolean disableIpTuningWhenSatUnavailable) {
        Log.d(TAG, "tuneToSportsEvent");
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }
        SatIpIndicator satIpIndicator = SatIpIndicator.SAT;
        LiveChannel liveChannel = new LiveChannel();
        sportsEvent.getChannelTune(liveChannel);
        if (!liveChannel.isNull()) {
            satIpIndicator = getTuneSource(liveChannel, disableIpTuningWhenSatUnavailable);
            audioPlayerService.setAutoPlayEnabled(true);
            Log.d(TAG,"Tuning to SportsEvent:Title-> " + sportsEvent.title() + ", SatIpIndicator: " + satIpIndicator);
            StatusCode statusCode = audioPlayerService.tuneUsingAudioSource(sportsEvent, new SatIpIndicatorType(satIpIndicator));
            if (statusCode.getMStatusCode() == StatusCode.SXM_E_OK) {
                return statusCode;
            }
        }
        return new StatusCode(StatusCode.SXM_E_ERROR);
    }

    private static SatIpIndicator getTuneSource(LiveChannel liveChannel, boolean disableIpTuningWhenSatUnavailable) {
        SatIpIndicator satIpIndicator = SatIpIndicator.SAT;
        Log.d(TAG,"liveChannel isIpOnly: " + liveChannel.isIPOnly() + ", isSatOnly: " + liveChannel.isSatOnly() + ",disableIpTuning: " + disableIpTuningWhenSatUnavailable);
        if (liveChannel.isIPOnly()) {
            satIpIndicator = SatIpIndicator.IP;
        } else {
            if (!liveChannel.isSatOnly() && !disableIpTuningWhenSatUnavailable) {
                Log.d(TAG,"returning IP indicator");
                satIpIndicator = SatIpIndicator.IP;
            }
        }
        return satIpIndicator;
    }

    static boolean isTunedToLiveEvent(final ServiceManager serviceManager, SportsEvent sportsEvent){
        //Check if we're already on one of live event channel or not
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return false;
        }
        LiveChannel nowPlayingChannel = new LiveChannel();
        userDataService.getChannelByChannelNumber(new UInt(m_currentChannelNumber), nowPlayingChannel);
        if(!nowPlayingChannel.isNull()) {
            VectorSportsAiring airings = new VectorSportsAiring();
            sportsEvent.getAirings(airings);
            for (int i = 0; i < airings.size(); i++) {
                LiveChannel channel = new LiveChannel();
                airings.at(i).getChannel(channel);
                if(channel.channelNumber() == nowPlayingChannel.channelNumber()){
                    return true;
                }
            }
        }
        return false;
    }

    static void tuneToSportsTeam(final ServiceManager serviceManager, SportsEvent sportsEvent, boolean isHomeTeam) {
        tuneToSportsTeam(serviceManager, sportsEvent, isHomeTeam, null);
    }

    static void tuneToSportsTeam(final ServiceManager serviceManager, SportsEvent sportsEvent, boolean isHomeTeam, final EmmaBiConsumer<Boolean, StatusCode> cb) {
        Log.d(TAG, "tuneToSportsTeam");
        SportsTeam team = new SportsTeam() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Couldn't retrieve the sports team");

                    if (cb != null) {
                        cb.accept(false, null);
                    }
                    return;
                }

                IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
                if(audioPlayerService == null) {
                    return;
                }
                StatusCode status = audioPlayerService.tune(this);
                if (cb != null) {
                    cb.accept(true, status);
                }

            }
        };
        team.swigReleaseOwnership();
        if (isHomeTeam) {
            sportsEvent.getHomeTeamAsync(team);
        } else {
            sportsEvent.getAwayTeamAsync(team);
        }
    }


    static void play(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        audioPlayerService.resume();
    }

    static void pause(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        setAutoPlay(serviceManager, false);
        audioPlayerService.pause();
    }

    static void goLive(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        SeekItem seekItem = new SeekItem(SeekItem.RelativeItem.Live);
        audioPlayerService.seek(seekItem);
    }

    static void next(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        if (!isSeekInProgress(audioPlayerService)) {
            Log.d(TAG, "Seek is not in progress currently so serving current next-seek request");
            SeekItem seekItem = new SeekItem(SeekItem.RelativeItem.NextCut);
            audioPlayerService.setAutoPlayEnabled(true);
            audioPlayerService.seek(seekItem);
        } else {
            Log.w(TAG,"Seek is in progress so dropping current seekRequest");
            return;
       }
    }

    static void previous(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        if (!isSeekInProgress(audioPlayerService)) {
            Log.d(TAG, "Seek is not in progress currently so serving current prev-seek request");
            SeekItem seekItem = new SeekItem(SeekItem.RelativeItem.PreviousCut);
            audioPlayerService.setAutoPlayEnabled(true);
            audioPlayerService.seek(seekItem);
        } else {
            Log.w(TAG,"Seek is in progress so dropping current seekRequest");
            return;
       }
    }

    static void restart(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        SeekItem seekItem = new SeekItem(SeekItem.RelativeItem.StartOver);
        audioPlayerService.seek(seekItem);
        Log.d(TAG, "Calling seek on startover");
    }

	private static boolean isSeekInProgress(IAudioPlayerService audioPlayerService) {
        PlayStateType playStateType = new PlayStateType();
        audioPlayerService.playState(playStateType);
        MediaController.PlayState playState = playStateType.get();
        return playState == MediaController.PlayState.Next ||
               playState == MediaController.PlayState.Previous ||
               playState == MediaController.PlayState.Seek ||
               playState == MediaController.PlayState.Replay;
    }

    static StatusCode switchSource(ServiceManager serviceManager, boolean shouldTuneIp) {
        Log.d(TAG, "switchSource, shouldTuneIp: " + shouldTuneIp);
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }

        Bool canSwitch = new Bool(false);
        if(shouldTuneIp) {
            if(!audioPlayerService.isSwitchToIPAvailable(canSwitch).isSuccessful()) {
                Log.e(TAG, "switchSource: Error determining if Switch to IP is available.");
            }
        } else if(!audioPlayerService.isSwitchToSATAvailable(canSwitch).isSuccessful()) {
            Log.e(TAG, "switchSource: Error determining if Switch to SAT is available.");
        }

        if(!canSwitch.get()) {
            Log.d(TAG, "switchSource, canSwitch is false");
            return new StatusCode(StatusCode.SXM_E_ERROR);
        }

        SatIpIndicator satIpIndicator = shouldTuneIp? SatIpIndicator.IP : SatIpIndicator.SAT;
        SatIpIndicatorType satIpIndicatorType = new SatIpIndicatorType(satIpIndicator);
        return audioPlayerService.setAudioSource(satIpIndicatorType);
    }

    public static String getSatSubscriptionStatus(ServiceManager serviceManager) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return "Failed to get the Satellite Subscription Status";
        }


        StringType firmwareVersion = new StringType();
        String firmware = "Update Firmware version is ";
        if (userDataService.SAT_getModuleFirmwareVersion(firmwareVersion).isSuccessful()) {
           firmware += firmwareVersion.get();
            Log.d(TAG, firmware);
        }

        final StringBuilder subscriptionStatus = new StringBuilder();
        SatDiagnostics diagnostics = new SatDiagnostics();
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService();

        if(diagnosticsService == null) {
            return "Failed to get Diagnostics Service";
        }

        if (!diagnosticsService.getSatDiagnostics(diagnostics).isSuccessful()) {
            Log.e(TAG,"Failed to get SatDiagnostics");
            return subscriptionStatus.append("Failed to get SatDiagnostics").toString();
        }

        SATSubscriptionStatusType satSubscriptionStatusType = diagnostics.getSubscriptionStatus();
        SATSubscriptionStatus satSubscriptionStatus = satSubscriptionStatusType.get();
        if ((satSubscriptionStatus == SATSubscriptionStatus.NotSubscribed) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SubscribedDataServicesWithNoAudio) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SuspendAlertDataServicesWithNoAudio) ||
                (satSubscriptionStatus == SATSubscriptionStatus.Suspended)) {
            subscriptionStatus.append("Satellite Subscription Status:").append("NOT SUBSCRIBED");
        }
        else if ((satSubscriptionStatus == SATSubscriptionStatus.Subscribed) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SuspendAlert)) {
                subscriptionStatus.append("Satellite Subscription Status:").append("SUBSCRIBED");
        } else if (satSubscriptionStatus == SATSubscriptionStatus.Error) {
            subscriptionStatus.append("Satellite Subscription Status").append("ERROR");
        }
        subscriptionStatus.append("\n").append(firmware);
        Log.d(TAG,"satSubscriptionStatus: " + satSubscriptionStatus.toString());
//        return satSubscriptionStatus.toString();
        return subscriptionStatus.toString();

    }

    static String getRadioId(ServiceManager serviceManager) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            Log.e(TAG,"Failed to get the Radio Id");
            return "";
        }
        StringType radioId = new StringType();

        if (userDataService.SAT_getRadioID(radioId).isSuccessful()) {
            Log.d(TAG,"Retreived Radio Id successfully");
        } else {
            Log.e(TAG,"Failed to get the Radio Id");
            return "";
        }
        return radioId.get();
    }

    static void getChannelByChannelNumber(ServiceManager serviceManager, final int number) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            Log.e(TAG, "LiveChannel is NULL");
            return;
        }

        LiveChannel liveChannel = new LiveChannel();
        userDataService.getChannelByChannelNumber(new UInt(number), liveChannel);
        if (!liveChannel.isNull()) {
            Log.i(TAG, "getChannelByChannelNumber LiveChannel Name: " + liveChannel.name() +
                       ", shortName: " + liveChannel.shortName() +
                       ", shorDSescription: " + liveChannel.shortDescription() +
                       ", channelNumber: " + liveChannel.channelNumber() +
                       ", ChannelId: " + liveChannel.channelId() +
                       ", channelSid: " + liveChannel.channelSid());
        } else {
            Log.e(TAG, "LiveChannel is NULL");
        }
    }

    static void getChannelByChannelSid(ServiceManager serviceManager, final String number) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            Log.e(TAG, "LiveChannel is NULL");
            return;
        }

        LiveChannel liveChannel = new LiveChannel();
        userDataService.getChannelByChannelSid(new StringType(number), liveChannel);
        if (!liveChannel.isNull()) {
            Log.i(TAG, "getChannelByChannelSid: LiveChannel Name: " + liveChannel.name() +
                       ", shortName: " + liveChannel.shortName() +
                       ", shorDSescription: " + liveChannel.shortDescription() +
                       ", channelNumber: " + liveChannel.channelNumber() +
                       ", ChannelId: " + liveChannel.channelId() + ", channelSid: " + liveChannel.channelSid());
        } else {
            Log.e(TAG, "LiveChannel is NULL");
        }
    }

    static void getKeypadValidKeys(ServiceManager serviceManager, final String number) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            Log.e(TAG, "Error in getting the enabledKeys");
            return;
        }

        VectorUInt enabledKeys = new VectorUInt();
        String val = "";
        if (Integer.parseInt(number) != 0) {
            val = number;
        }

        if (userDataService.getKeypadValidKeys(new StringType(val), enabledKeys).isSuccessful()) {
            Log.i(TAG, "enabledKeysSize: " + enabledKeys.size());
            for (int i = 0; i < enabledKeys.size(); i++) {
                Log.i(TAG, "enabled: " + enabledKeys.at(i).get());
            }
        } else {
            Log.e(TAG, "Error in getting the enabledKeys");
        }
    }

    static void updateFirmware(Context context, ServiceManager serviceManager, MainViewCallback cb) throws IOException {
        Runnable runnable = new FirmwareUpdate(context, serviceManager, cb);
        new Thread(runnable).start();
    }

    static boolean getAutoPlay(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return true;
        }

        Bool isEnabled = new Bool(true);
        StatusCode status = audioPlayerService.isAutoPlayEnabled(isEnabled);
        if (status.isSuccessful()) {
            return isEnabled.get();
        }
        //default to true
        return true;
    }

    static void setAutoPlay(ServiceManager serviceManager, boolean autoPlay) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return;
        }
        audioPlayerService.setAutoPlayEnabled(autoPlay);
    }

    static void appendChannels(StringBuilder builder, String indent, VectorLiveChannel channels) {
        for (int i = 0; i < channels.size(); i++) {
            LiveChannel channel = channels.at(i);
//            Log.d(TAG, "Channel No: " + channel.channelNumber() + ", isMature: " + channel.isMature());
            builder.append(indent).append('[').append(channel.channelNumber()).append("] [")
                    .append(channel.name()).append("] [").append(channel.shortName()).append("] Sid=")
                    .append(channel.channelSid())
                    .append('\n');
        }

    }

    static void channelList(ServiceManager serviceManager, MainViewCallback cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        VectorLiveChannel channelList = new VectorLiveChannel();
        if (!userDataService.getChannels(channelList).isSuccessful()) {
            cb.displayError(TAG, "getChannels failed");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Channels:\n");
        appendChannels(builder, "", channelList);
        cb.displayGeneralInfo(builder.toString());
    }

    static Future<String> channelListForSuperCategory(SuperCategory superCategory) {
        return new Future<String>() {

            String data = null;
            CountDownLatch latch = new CountDownLatch(1);

            void fillData() {
                final StringBuilder builder = new StringBuilder();

                VectorCategory categories = new VectorCategory();
                if(superCategory.getCategories(categories) != Status.OK) {
                    builder.append("  (could not get categories)\n");
                }
                else {
                    for(int i = 0; i < categories.size(); i++) {
                        Category category = new Category(categories.at(i));

                        try {
                            builder.append(channelListForCategory(category).get());
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        } catch (ExecutionException e) {
                            e.printStackTrace();
                        }
                    }
                }

                this.data = builder.toString();
                latch.countDown();
            }

            @Override
            public boolean cancel(boolean b) {
                return false;
            }

            @Override
            public boolean isCancelled() {
                return false;
            }

            @Override
            public boolean isDone() {
                return this.latch.getCount() <= 0;
            }

            @Override
            public String get() throws InterruptedException, ExecutionException {
                fillData();
                this.latch.await();
                return this.data;
            }

            @Override
            public String get(long l, @NonNull TimeUnit timeUnit) throws InterruptedException, ExecutionException, TimeoutException {
                fillData();
                this.latch.await(l, timeUnit);
                return this.data;
            }
        };
    }


    static Future<String> channelListForCategory(Category category) {

        return new Future<String>() {

            String data = null;
            CountDownLatch latch = new CountDownLatch(1);

            void fillData() {
                final StringBuilder builder = new StringBuilder();
                final Callable<Boolean> getChannels = () -> {
                    VectorLiveChannel channels = new VectorLiveChannel();
                    if (category.getChannels(channels) != Status.OK) {
                        builder.append("    (could not get channels)\n");
                        return false;
                    }
                    appendChannels(builder, "    - ", channels);

                    this.data = builder.toString();
                    this.latch.countDown();
                    return true;
                };

                AtomicBoolean ret1 = new AtomicBoolean(false);
                AsyncUInt asyncUInt = new AsyncUInt() {
                    @Override
                    public void onResult() {
                        swigTakeOwnership();

                        long showCount = get();
                        builder.append("  - ").append(category.name())
                                .append("[short name: ").append(category.shortName()).append("] (")
                                .append(showCount).append(showCount == 1 ? " show" : " shows")
                                .append(")\n");

                        try {
                            if(ret1.compareAndSet(false, true)) {
                                getChannels.call();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                };
                // Always release (onResult should regain, error case for immediate error is handled below -- nothing is added to output in that case)
                asyncUInt.swigReleaseOwnership();
                if(category.onDemandShowCountAsync(asyncUInt) == AsyncStatus.Error) {
                    asyncUInt.swigTakeOwnership();

                    if(ret1.compareAndSet(false, true)) {
                        try {
                            getChannels.call();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }

            // Cancel not supported currently
            @Override
            public boolean cancel(boolean b) {
                return false;
            }

            @Override
            public boolean isCancelled() {
                return false;
            }

            @Override
            public boolean isDone() {
                return this.latch.getCount() <= 0;
            }

            @Override
            public String get() throws InterruptedException, ExecutionException {
                fillData();
                this.latch.await();
                return this.data;
            }

            @Override
            public String get(long l, @NonNull TimeUnit timeUnit) throws InterruptedException, ExecutionException, TimeoutException {
                fillData();
                this.latch.await(l, timeUnit);
                return this.data;
            }
        };
    }

    static void channelListByCategories(ServiceManager serviceManager, MainViewCallback cb) {
        cb.displayGeneralInfo("Building channel list display...");

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        VectorSuperCategory superCategories = new VectorSuperCategory();
        if (!userDataService.getSuperCategories(superCategories).isSuccessful()) {
            cb.displayError(TAG, "getSuperCategories not successful");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Channels (by super categories and categories):\n");

        new Thread() {
            @Override
            public void run() {
                for (int i = 0; i < superCategories.size(); i++) {
                    SuperCategory superCategory = new SuperCategory(superCategories.at(i));
                    builder.append("* ").append(superCategory.name()).append(" shortName: ").append(superCategory.shortName()).append('\n');
                    try {
                        builder.append(channelListForSuperCategory(superCategory).get());
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    }
                }

                cb.displayGeneralInfo(builder.toString());
            }
        }.start();
    }

    static void channelListByMatureFilter(ServiceManager serviceManager, MainViewCallback cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        VectorLiveChannel channels = new VectorLiveChannel();

        LiveChannelAttribute liveChannelAttribute = new LiveChannelAttribute();
        liveChannelAttribute.setM_attribute(LiveChannel.FilterAttributes.Mature);
        liveChannelAttribute.setM_value(new Bool(false));

        VectorLiveChannelAttribute vectorLiveChannelAttribute = new VectorLiveChannelAttribute();
        vectorLiveChannelAttribute.push_back(liveChannelAttribute);
        LiveChannelFilter liveChannelFilter = new LiveChannelFilter(vectorLiveChannelAttribute);

        StringBuilder builder = new StringBuilder();
        builder.append("Channels (by MatureFilter False):\n");

        if (!userDataService.getChannels(channels, liveChannelFilter).isSuccessful()) {
            cb.displayError(TAG, "getChannelsByMatureFilter not successful");
            return;
        }
        appendChannels(builder, "    - ", channels);
        cb.displayGeneralInfo(builder.toString());
    }

    static void setChannelNumber(final long chNum) {
        Log.d(TAG,"Setting currentChannelNumber as " + chNum);
        m_currentChannelNumber = chNum;
    }

    static long getChannelNumber(ServiceManager serviceManager) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return DEFAULT_CHANNEL_NUMBER;
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return DEFAULT_CHANNEL_NUMBER;
        }
        // getChannelNumber from getTuneRequest
        PlayableItemInfo itemInfo = new PlayableItemInfo();
        if (audioPlayerService.getTuneRequest(itemInfo).isSuccessful()) {
            if(itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel) {
                LiveChannel liveChannel = new LiveChannel();
                if (itemInfo.getLiveChannel(liveChannel) == Status.OK) {
                    if (!liveChannel.isNull()) {
                        Log.d(TAG,"Returning currentChannel Number from getTuneRequest " + liveChannel.channelNumber());
                        return liveChannel.channelNumber();
                    }
                }
            }
        }
        // getLastChannel from IUserDataService
        if (userDataService.getLastChannel(itemInfo).isSuccessful()) {
            if(itemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel) {
                LiveChannel liveChannel = new LiveChannel();
                if (itemInfo.getLiveChannel(liveChannel) == Status.OK) {
                    if (!liveChannel.isNull()) {
                        Log.d(TAG,"Returning currentChannelNumber from LastChannel Information " + liveChannel.channelNumber());
                        return liveChannel.channelNumber();
                    }
                }
            }
       }
       Log.d(TAG,"Returning DEFAULT_CHANNEL_NUMBER 1 as currentChannelNumber");
       return DEFAULT_CHANNEL_NUMBER;
    }

    static String inboxMessgesToPrint() {
        StringBuilder messages = new StringBuilder();
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService != null) {
            VectorUserNotificationType notifications = new VectorUserNotificationType();
            userDataService.getInboxMsgs(notifications);
            for(int i = 0; i < notifications.size(); i++) {
                UserNotification notification = notifications.at(i);
                messages.append(notification.getTitleText());
                messages.append(": ");
                messages.append(notification.getBodyText());
                messages.append("\n");

                notifications.status();
            }
        }

        return messages.toString();
    }

    public static class FirmwareUpdate implements Runnable {
        private Context mContext;
        private ServiceManager mServiceManager;
        private MainViewCallback mainViewCallback;

        public FirmwareUpdate(Context context, ServiceManager serviceManager, MainViewCallback cb) {
            mContext = context;
            mServiceManager = serviceManager;
            mainViewCallback = cb;
        }

        public void run()
        {
            StringBuilder msg = new StringBuilder("Firmware Update\n");

            ISMCUService smcuService = ServiceUtil.getSmcuService();
            if(smcuService == null) {
                msg.append("Error updating");
                mainViewCallback.displayError(TAG, msg.toString());
                return;
            }

            // check file exists or not
            try {
                InputStream fwBin = mContext.getAssets().open(mContext.getString(R.string.sxe_dl_x40ha_firmware_file_name));

                try {
                    int fileSize = fwBin.available();
                    byte[] firwareData = new byte[fileSize];
                    int readBytes = fwBin.read(firwareData);
                    Log.d(TAG,"Read Byte Size: " + readBytes);
                    StdVectorNativeChar firmware = new StdVectorNativeChar();
                    for(byte b: firwareData) {
                        firmware.add((char) b);
                    }
                    Log.d(TAG, "firmware items char size: " + firmware.size());
                    msg.append("Firmware size is ")
                            .append(readBytes)
                            .append(" bytes\n");

                    StatusCode statusCode = smcuService.startFirmwareUpdateService();
                    if (statusCode.getMStatusCode() == StatusCode.SXM_E_OK) {
                        Log.d(TAG,"Starting Firmware Update Service success" + statusCode.getMStatusCode());
                        msg.append("Starting Firmware Update Service success\n");
                        statusCode = smcuService.uploadCOP(firmware);
                        if (statusCode.getMStatusCode() == StatusCode.SXM_E_OK) {
                            Log.d(TAG, "Firmware file uploaded successfully" + statusCode.getMStatusCode());
                            msg.append("Firmware file uploaded successfully\n");
                        } else {
                            msg.append("Failed to uploadSatFirmware\n");
                            mainViewCallback.displayError(TAG, msg.toString());
                            return;
                        }
                        Log.d(TAG, "Firmware file uploaded starting update");
                        StatusCode status = smcuService.startFirmwareUpdate();
                        if (status.getMStatusCode() == StatusCode.SXM_E_OK) {
                            Log.d(TAG,"called Firmware Update successfully" + status.getMStatusCode());
                            msg.append("called Firmware Update successfully\n");
                        } else {
                            msg.append("Failed to startFirmwareUpdate\n");
                            mainViewCallback.displayError(TAG, msg.toString());
                            return;
                        }

                        Log.d(TAG, "Status of firmware update: " + status.isSuccessful());
                        if( status.getMStatusCode() == StatusCode.SXM_E_OK) {
                            Log.d(TAG,"Update success");
                            msg.append("Update success\n");
                        } else if (status.getMStatusCode() == StatusCode.SXM_E_UPDATING) {
                            Log.d(TAG,"Still updating");
                            msg.append("Still updating\n");
                        } else if (status.getMStatusCode() == StatusCode.SXM_E_ERROR) {
                            Log.d(TAG,"Error");
                            msg.append("Error updating");
                            mainViewCallback.displayError(TAG, msg.toString());
                            return;
                        } else {
                            Log.d(TAG, "Status : "+ status.getMStatusCode());
                            msg.append("Status :")
                                    .append(status.getMStatusCode());
                            mainViewCallback.displayError(TAG, msg.toString());
                            return;
                        }
                        mainViewCallback.displaySuccess(msg.toString());
                    } else {
                        msg.append("Failed to startFirmwareUpdateService\n");
                        mainViewCallback.displayError(TAG, msg.toString());
                    }
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                    msg.append("FileNotFoundException occurred when trying to firmware update\n");
                    mainViewCallback.displayError(TAG, msg.toString());
                } catch (IOException e) {
                    e.printStackTrace();
                    msg.append("IOException occurred after inputstream when trying to firmware update\n");
                    mainViewCallback.displayError(TAG, msg.toString());
                } finally {
                    fwBin.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
                msg.append("IOException occurred when trying to firmware update\n");
                mainViewCallback.displayError(TAG, msg.toString());
            }
        }
    }

    static Milliseconds getAudioTime(){
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();

        if(audioPlayerService == null) {
            return null;
        }

        Milliseconds msecs = new Milliseconds();
        if (audioPlayerService.audioTime(msecs).getMStatusCode() == StatusCode.SXM_E_OK){
            return msecs;
        } else {
            return null;
        }
    }
}
