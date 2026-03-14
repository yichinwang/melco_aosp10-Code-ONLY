/*
 * @file      SiriusxmCommonInfo.java
 * @brief     SiriusxmCommonInfo to save common informations
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.graphics.Bitmap;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.DateTime;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.UserNotification;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorUnsignedChar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @brief SiriusxmCommonInfo to save common informations
 */
public class SiriusxmCommonInfo {

    /**
     * Constant for invalid index usage.
     */
    private static final int INDEX_INVALID = -1;

    /**
     * Member variable for keeping the instance of SiriusxmCommonInfo.
     */
    private static SiriusxmCommonInfo sSiriusxmCommonInfo;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ChannelInfo.
     */
    private ChannelInfo mCurrentChannelInfo;

    /**
     * Member variable for keeping the instance of ChannelInfo.
     */
    private ChannelInfo mChannelInfoForDirectTune;

    /**
     * Member variable for keeping the instance of MetadataInfo.
     */
    private MetadataInfo mMetadataInfo;

    /**
     * Member variable for keeping the List of ChannelInfo.
     */
    private ArrayList<ChannelInfo> mChannelInfoList;

    /**
     * Member variable for keeping the List of ImageSet.
     */
    private ArrayList<ImageSet> mImageSetList;

    /**
     * Member variable for keeping the instance of VectorSportsEvent.
     */
    private VectorSportsEvent mSportsEvents;

    /**
     * Member variable for keeping current channel index.
     */
    private int mCurrentChannelIndex = -1;

    /**
     * Member variable for keeping current channel index.
     */
    private int mCurrentPlayingChannelIndex = -1;

    /**
     * Member variable for keeping current service state.
     */
    private int mCurrentState;

    /**
     * Member variable for keeping flag is diag tune request.
     */
    private boolean mIsDiagTuneRequest;

    /**
     * Member variable for keeping status audio available or not.
     */
    private boolean mAudioAvailable;

    /**
     * Member variable for keeping status of enable volume change.
     */
    private boolean mEnableVolumeChange;

    /**
     * Member variable for keeping status current play state.
     */
    private int mPlayState;

    /**
     * Member variable for keeping state of channel list logo.
     */
    private int mChannelListLogoState;

    /**
     * Member variable for keeping state sxm presence.
     */
    private boolean mSiriusXmPresence;

    /**
     * Member variable for keeping last seek item.
     */
    private int mLastSeekRequest;

    /**
     * Member variable for keeping last message object.
     */
    private UserNotification mCurrentNotificationMessage;

    /**
     * Member variable for keeping the fencing token for apis.
     */
    private AtomicLong mFencingToken;

    /**
     * Member variable for keeping the signal availability, this will updated when getting
     * signal state change event in AudioPlayerServiceLister.onUpdate.
     */
    private boolean mSignalAvailable;

    /**
     * Member variable for keeping the preset index.
     */
    private int mPresetIndex = SiriusxmConstants.INVALID_VALUE;

    /**
     * Member variable for keeping block explicit value.
     */
    private boolean mIsBlockExplicit;

    /**
     * Member variable for keeping the current live progress.
     */
    private LiveProgress mLiveProgress;

    /**
     * Member variable for keeping the current tuned channel number.
     */
    private ChannelData mChannelData;

    /**
     * Member variable for keeping the all channel number.
     */
    private ArrayList<ChannelInfo> mAllChannelList;

    /**
     * Variable to store parking status.
     */
    private boolean mParkingStatus;

    /**
     * Variable to store mute status.
     */
    private int mMuteState;

    /**
     * Variable to store the status of user data reset
     */
    private int mIsUserDataResetStatus;

    /**
     * Variable to store the current channel number in direct tune for live metadata update
     */
    private long mDirectTuneChannelNumber;

    /**
     * Member variable for keeping callActive status.
     */
    private boolean mCallActiveStatus;

    /**
     * Variable to keep preset is default or not.
     */
    private int mPresetIsDefault = SxmConstants.DefaultPreset.INVALID;

    /**
     * Variable to keep the boolean diag is waiting fot uart off status.
     */
    private boolean mShouldNotifyUartOff;

    /**
     * Variable to keep the boolean diag is waiting fot uart on status.
     */
    private boolean mShouldNotifyUartOn;

    /**
     * Variable to keep the boolean uart on status.
     */
    private boolean mUartConnectionStatus;

    /**
     * Variable for keeping siriusxm subscription status.
     */
    private int mSubscriptionStatus;

    /**
     * Variable to keep antenna state availability.
     */
    private boolean mAntennaAvailable = true;

    /**
     * Variable to current source sirius xm or not.
     */
    private boolean mIsCurrentSource;

    /**
     * Variable to store preset tune happened or not.
     * This variable will be set to TRUE when preset tune api called from other sources like AM FM
     * This variable will be set to FALSE when a change source tune method is called.
     * USE of this variable is required due to two conflicting requirement.
     * 1. Tune need to be called on switching source.
     * 2. On tuning from preset/notification, requirement 1 should not happen.
     *  "why 2?" : While tuning from preset/notification no need to called tune api again on source switch.
     */
    private boolean mIsPresetTune;

    /**
     * Variable to know whether channel list is available for fetching.
     */
    private boolean mIsChannelListReady;

    /**
     * Variable to check baseline initialization status.
     */
    private boolean mIsBaselineInitiated;

    /**
     * Variable to store replay button toggle state in MediaHmi.
     */
    private boolean mReplayToggleState;

    /**
     * Variable to store live sports contextual banner list.
     */
    private ArrayList<ChannelInfo> mSportsBannerList;

    /**
     * Variable to store sports pxp category logo list.
     */
    private HashMap<String, String> mPxpCategoryLogoList;

    /**
     * Variable to store sound state.
     */
    private boolean mSoundState = true;

    /**
     * Variable to store account id for current profile.
     */
    private int mAccountId;

    /**
     * Variable to identify the profile switch or creation.
     */
    private boolean mIsProfileCreated;

    /**
     * Variable to store whether neritic link tuning or not.
     */
    private boolean mIsNeriticTuning;

    /**
     * Variable to store previous account id.
     */
    private int mPreviousAccountId;

    /**
     * Variable to store valet mode status.
     */
    private boolean mValetMode;

    /**
     * Variable to store previous preset info details.
     */
    private ArrayList<SiriusxmPresetInfo> mPreviousPresetinfo;

    /**
     * Variable to store channel list download task id.
     */
    private int mChannelListDownloadTaskId;

    /**
     * Variable to store audio timeout status.
     */
    private boolean mAudioTimeOut;

    /**
     * Variable to store connected device call status.
     */
    private boolean mIsDeviceCallConnected;

    /**
     * Variable to store ignition lock status.
     */
    private boolean mSetIgnitionLockStatus;

    /**
     * Variable to store last tune status.
     */
    private boolean mLastChannelTuneStatus;

    /**
     * Variable to store the system state.
     */
    private ESystemState mSystemState;

    /**
     * Member variable for keeping the Vehicle model availability.
     */
    private boolean mIsVehicleModelAvailable = false;

    /**
     * Member variable for keeping the Vehicle model year.
     */
    private int mVehicleModelyear;

    /**
     * Member variable for keeping the Vehicle model string.
     */
    private String mVehicleModelString;

    /**
     * Variable to store the current channel availability.
     */
    private boolean mCurrentChannelAvail = true;

    /**
     * Variable to store the boot up status.
     */
    private boolean mStartUpStatus = true;

    /**
     * Variable to store signal during start up.
     */
    private boolean mSigOnStartup = false;

    /**
     * Member variable for keeping the proxi audio repetition.
     */
    private int mAudioRepetition = SiriusxmConstants.INVALID_VALUE;

    /**
     * Variable to store channel list updating current event info.
     */
    private int mCurrentListUpdateEvent = SxmConstants.ChannelChange.NONE;

    /**
     * Member variable for keep current EMMA fault event type.
     */
    private int mFaultEventType;

    /**
     * Member variable to store onAppStart() status.
     */
    private boolean mAppStartStatus;

    /**
     * Member variable to store oemId.
     */
    private String mOemId;

    /**
     * Member variable to store theme mode.
     */
    private int mThemeMode;

    /**
     * Member variable to store onAppStop variable.
     */
    private boolean mOnAppStop = false;

    /**
     * Variable to store the channel tuned status.
     */
    private boolean mIsChannelTuned = false;

    /**
     * Member variable for Dlconnection lost flag.
     */
    private boolean mDisableStopCompleteFlag = false;

    /**
     * Member variable to store channel number.
     */
    private long mCurrentChannelNumber = SiriusxmConstants.ZERO_VALUE;

    /**
     * Member variable to store Seek tuning status.
     */
    private boolean mIsSeekUpTuning = false;

    /**
     * Member variable to store tune knobtuning status.
     */
    private boolean mTuneKnobTuning = false;

    /**
     * Member variable to store seeking status.
     */
    private boolean mIsSeeking = false;

    /**
     * @brief  Default constructor.
     */
    private SiriusxmCommonInfo() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mFencingToken = new AtomicLong(0);
        mDirectTuneChannelNumber =  SiriusxmConstants.INVALID_VALUE;
    }

    /**
     * @brief  This method is called to get the SiriusxmCommonInfo instance.
     * @return SiriusxmCommonInfo : Returns the SiriusxmCommonInfo instance.
     */
    public static synchronized SiriusxmCommonInfo getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmCommonInfo == null) {
            synchronized (SiriusxmCommonInfo.class) {
                if (sSiriusxmCommonInfo == null) {
                    sSiriusxmCommonInfo = new SiriusxmCommonInfo();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "SiriusxmCommonInfo instance is not null");
        }
        TraceLog.exitLog();
        return sSiriusxmCommonInfo;
    }

    /**
     * @brief   This method is called to set the current channel details.
     * @param   mChannelInfo : Return the current channel info.
     */
    public void setCurrentChannelInfo(ChannelInfo mChannelInfo) {
        TraceLog.entryLog();
        this.mCurrentChannelInfo = mChannelInfo;
        TraceLog.entryLog();

    }

    /**
     * @brief   This method is called to set the current channel details.
     * @return  ChannelInfo : Return the current channel info.
     */
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.entryLog();
        return mCurrentChannelInfo;
    }

    /**
     * @brief  This method is return the channel list information.
     * @return mChannelInfoList : The commonly saved channel list information.
     */
    public ArrayList<ChannelInfo> getChannelInfoList() {
        ArrayList<ChannelInfo> channelInfos;
        if (mChannelInfoList != null) {
            channelInfos = new ArrayList<>(mChannelInfoList);
        } else {
            channelInfos = new ArrayList<>();
        }
        return channelInfos;
    }

    /**
     * @brief This method will set the channel list information.
     * @param channelInfoList : The common object for saving the channel list information.
     */
    public void setChannelInfoList(ArrayList<ChannelInfo> channelInfoList) {
        mChannelInfoList = new ArrayList<>();
        if (channelInfoList != null) {
            mChannelInfoList.addAll(channelInfoList);
        }
    }

    /**
     * @brief This method will get device call connected status.
     * @return : Returns the status of device connected.
     */
    public boolean getIsDeviceCallConnected() {
        return mIsDeviceCallConnected;
    }

    /**
     * @brief This method will set Ignition lock status.
     * @param ignitionLockStatus : Boolean value of ignition lock status.
     */
    public boolean setIgnitionLockStatus(boolean ignitionLockStatus) {
        mSetIgnitionLockStatus = ignitionLockStatus;
        return mSetIgnitionLockStatus;
    }

    /**
     * @brief This method will get Ignition lock status.
     * @return : Returns Ignition lock status
     */
    public boolean getIgnitionLockStatus() {
        return mSetIgnitionLockStatus;
    }

    /**
     * @brief This method will set device call connected status.
     * @param deviceCallConnected : Boolean value of device call connected.
     */
    public void setIsDeviceCallConnected(boolean deviceCallConnected) {
        mIsDeviceCallConnected = deviceCallConnected;
    }

    /**
     * @brief  This method is will return the arrayList that keeps the image set object instance
     * @return mImageSetList : The common object for saving the image set
     */
    public ArrayList<ImageSet> getImageSetList() {
        ArrayList<ImageSet> imageSets;
        if (mImageSetList != null) {
            imageSets = new ArrayList<>(mImageSetList);
        } else {
            imageSets = new ArrayList<>();
        }
        return imageSets;
    }

    /**
     * @brief  This method is will set the arrayList for keeping the image set object instance
     */
    public void setImageSetList(ArrayList<ImageSet> imageSetList) {
        mImageSetList = new ArrayList<>();
        if (imageSetList != null) {
            mImageSetList.addAll(imageSetList);
        }
    }

    /**
     * @brief This method is called for get metadata info.
     * @return mMetadataInfo : The object holds the current meta data info.
     */
    public MetadataInfo getMetadataInfo() {
        return mMetadataInfo;
    }

    /**
     * @brief This method is called for set metadata info.
     * @param metadataInfo : The metadata object to be set into mMetadataInfo.
     */
    public void setMetadataInfo(MetadataInfo metadataInfo) {
        this.mMetadataInfo = metadataInfo;
    }

    /**
     * @brief This method will set the sports event instance.
     * @param sportsEvents : The object for saving VectorSportsEvent.
     */
    public void setSportsEvents(VectorSportsEvent sportsEvents) {
        this.mSportsEvents = sportsEvents;
    }

    /**
     * @brief  This method will get the sports event instance.
     * @return sportsEvents : The object for saving VectorSportsEvent.
     */
    public VectorSportsEvent getSportsEvents() {
        return mSportsEvents;
    }

    /**
     * @brief This method will save channel index.
     * @param mCurrentChannelIndex : To save channel index.
     */
    public void setCurrentChannelIndex(int mCurrentChannelIndex) {
        this.mCurrentChannelIndex = mCurrentChannelIndex;
    }

    /**
     * @brief  This method will return channel index.
     * @return Integer : Current channel index.
     */
    public int getCurrentChannelIndex() {
        return mCurrentChannelIndex;
    }

    /**
     * @brief  This method will return current service state.
     * @return Integer : Current service state.
     */
    public int getCurrentState() {
        return mCurrentState;
    }

    /**
     * @brief This method will set current service state.
     * @param currentState : Current service state.
     */
    public void setCurrentState(@SiriusxmConstants.ServiceState int currentState) {
        mCurrentState = currentState;

    }

    /**
     * @brief  This method will return SiriusXm presence.
     * @return Boolean : SiriusXm presence.
     */
    public boolean getSiriusXmPresence() {
        return mSiriusXmPresence;
    }

    /**
     * @brief This method will set siriusXm presence.
     * @param siriusXmPresence : SiriusXm presence.
     */
    public void setSiriusXmPresence(boolean siriusXmPresence) {
        mSiriusXmPresence = siriusXmPresence;
    }

    /**
     * @brief  This method will return is diag tune request.
     * @return boolean : Current boolean value is diag tune request.
     */
    public boolean isDiagTuneRequest() {
        return mIsDiagTuneRequest;
    }

    /**
     * @brief This method is called to set value of audio available boolean.
     * @param audioAvailable : Boolean status audio available or not.
     */
    public void setAudioAvailable(boolean audioAvailable) {
        mAudioAvailable = audioAvailable;
    }

    /**
     * @brief This method is called to get value of audio available boolean.
     * @return audioAvailable : Boolean status audio available or not.
     */
    public boolean isAudioAvailable() {
        return mAudioAvailable;
    }

    /**
     * @brief This method is called to set the boolean status of enable volume change.
     * @param enableVolumeChange : Boolean status to check if enable volume change is true or not.
     */
    public void setEnableVolumeChange(boolean enableVolumeChange) {
        mEnableVolumeChange = enableVolumeChange;
    }

    /**
     * @brief This method is called to get value of enable volume change boolean.
     * @return enableVolumeChange : Boolean status to check if enable volume change is true or not.
     */
    public boolean isEnableVolumeChange() {
        return mEnableVolumeChange;
    }

    /**
     * @brief This method is used to get the current play state saved.
     * @return mPlayState :  The current play state saved.
     */
    public int getPlayState() {
        return mPlayState;
    }

    /**
     * @brief This method is used to set the current play state saved.
     * @param currentPlayState : Value to set the current play state.
     */
    public void setPlayState(int currentPlayState) {
        mPlayState = currentPlayState;
    }

    /**
     * @brief This method is called to get the super category list logos state.
     * @param channelListLogoState : The state of the channel list logos.
     */
    public void setChannelListLogoState(int channelListLogoState) {
        mChannelListLogoState = channelListLogoState;
    }

    /**
     * @brief  This method is called to get the super category list logos state.
     * @return mChannelListLogoState : The state of the channel list logos.
     */
    public int getChannelListLogoState() {
        return mChannelListLogoState;
    }

    /**
     * @brief  This method is called to get the last seek request.
     * @return mLastSeekRequest : The last seek request saved.
     */
    public int getLastSeekRequest() {
        return mLastSeekRequest;
    }

    /**
     * @brief This method is called to get the last seek request.
     * @param lastSeekRequest : The last seek request item.
     */
    public void setLastSeekRequest(int lastSeekRequest) {
        this.mLastSeekRequest = lastSeekRequest;
    }

    /**
     * @brief Method to get call active status
     * @return mCallActiveStatus : call active status
     */
    public boolean getCallStatus() {
        return mCallActiveStatus;
    }

    /**
     * @brief Method to set call active status
     * @param mCallActiveStatus : call status
     */
    public void setCallStatus(boolean mCallActiveStatus) {
        this.mCallActiveStatus = mCallActiveStatus;
    }

    /**
     * @brief  To get banner text for LiveChannel.
     * @param  liveChannel : Instance of LiveChannel.
     * @return String      : Banner name for LiveChannel.
     */
    public String getBannerForLiveChannel(LiveChannel liveChannel) {
        TraceLog.entryLog();
        String bannerText = "";
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
                bannerText = banner.text().fallbackText();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getBanner failed for LiveChannel");
                mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_BANNER_LIVE_CHANNEL,
                        "getBanner failed for LiveChannel");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ServiceManager in is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "ServiceManager object is null");
        }
        TraceLog.exitLog();
        return bannerText;
    }

    /**
     * @brief  This method is used to check the channel comes under upsell category.
     * @param  liveChannel : Emma LiveChannel object.
     * @return boolean : Upsell status of the given channel.
     */
    public boolean getUpsellStatusForLiveChannel(LiveChannel liveChannel) {
        boolean isUpsell = false;
        String logMessage = "getUpsellStatusForLiveChannel: ";
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
                String resourceId = banner.text().resourceId();
                if (resourceId != null) {
                    logMessage += "resourceId:" + resourceId;
                    if (resourceId.equalsIgnoreCase(Banner.ResourceId.getUpgradeToListen())) {
                        isUpsell = true;
                    } else {
                        logMessage += " resourceId: not UpgradeToListen";
                    }
                } else {
                    logMessage += "resourceId is null";
                }
            } else {
                logMessage += "getBanner failed for LiveChannel";
            }
        } else {
            logMessage += "ServiceManager in is null";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logMessage);
        }
        logMessage += "Upsell status" + isUpsell;
        TraceLog.log(Log.INFO, TAG, logMessage);
        return isUpsell;
    }

    /**
     * @brief  To get banner text for SportsEvent.
     * @param  sportsEvent : Instance of SportsEvent.
     * @return String      : Banner name for SportsEvent.
     */
    public String getBannerForSportsEvent(SportsEvent sportsEvent) {
        TraceLog.entryLog();
        String bannerText = "";
        ServiceManager mServiceManager = SiriusxmServiceManager.getInstance().getServiceManager();
        if (mServiceManager != null) {
            IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
            Banner banner = new Banner();
            if (userDataService.getBanner(sportsEvent, banner).isSuccessful()) {
                bannerText = banner.text().fallbackText();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getBanner failed for SportsEvent");
                mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_BANNER_SPORTS_EVENT,
                        "getBanner failed for SportsEvent");
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "ServiceManager in is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "ServiceManager object is null");
        }
        TraceLog.exitLog();
        return bannerText;
    }

    /**
     * @brief  This function is used to save the image and send the corresponding uri string.
     * @param  imageData : Instance of VectorUnsignedChar.
     * @param  imageName : Name of the image file.
     * @param  directoryName : Directory which contains the saved image..
     * @return String : Uri of the saved image.
     */
    public String saveImageAndGetUri(VectorUnsignedChar imageData, String imageName, String directoryName) {
        TraceLog.entryLog();
        Bitmap bitMapImg = SiriusxmObjectConverter.convertToBitmap(imageData);
        SiriusxmObjectConverter.saveImage(bitMapImg, imageName, directoryName);
        String uriString = SiriusxmObjectConverter.getUriFromFile(imageName, directoryName).toString();
        TraceLog.exitLog();
        return uriString;
    }

    /**
     * @brief  This function is used to get the Album PDT from live channel
     * @param  liveChannel : Instance of LiveChannel.
     * @return String : PDt with album info.
     */
    public String getAlbumFromLiveChannel(LiveChannel liveChannel) {
        String albumName = "";
        Cut cut = new Cut();
        if (liveChannel.getLiveCut(cut) == Status.OK) {
            Album album = new Album();
            if (cut.getAlbum(album) == Status.OK) {
                albumName = album.title(); // 19/5/19 Delete after clarified
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getAlbum Error");
                mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ALBUM_LIVE_CHANNEL, "getAlbum");
            }
            if (TextUtils.isEmpty(albumName)) {
                albumName = cut.title();
            }
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getLiveCut Error");
        }
        return albumName;
    }

    /**
     * @brief  This function is used to get the artist PDT from live channel
     * @param  liveChannel : Instance of LiveChannel.
     * @return String : PDT with artist info.
     */
    public String getArtistFromLiveChannel(LiveChannel liveChannel) {
        String artistName = "";
        Cut cut = new Cut();
        if (liveChannel.getLiveCut(cut) == Status.OK) {
            VectorArtist artists = new VectorArtist();
            if (cut.getArtists(artists) == Status.OK && !artists.empty()
                    && !artists.front().isNull()) {
                artistName = artists.front().name();
            } else {
                TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getArtists Error");
                mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ARTIST_LIVE_CHANNEL,
                        "getArtists Error");
            }
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getLiveCut Error");
        }
        return artistName;
    }

    /**
     * @brief  This function is used to get the start time of sports event.
     * @param  sportsEvent : Instance of SportsEvent.
     * @return String : String containing start time.
     */
    public String getGameStartTime(SportsEvent sportsEvent) {
        String timeValue = "";
        DateTime time = new DateTime();
        if (sportsEvent.getStartTime(time) == Status.OK) {
            timeValue =  time.iso8601StringWithMilliseconds();
        } else {
            TraceLog.log(Log.DEBUG, SiriusxmConstants.TAG, "getStartTime Error");
            mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_ARTIST_LIVE_CHANNEL,
                    "getStartTime Error");
        }
        return timeValue;
    }

    /**
     * @brief  This method is called to increment and return value of fencing token.
     * @return Long : The incremented value of fencing token.
     */
    public long incrementAndGetFencingToken() {
        return mFencingToken.addAndGet(1);
    }

    /**
     * @brief  This method is called to get value of fencing token.
     * @return Long : The current value of fencing token.
     */
    public long getFencingToken() {
        return mFencingToken.get();
    }

    /**
     * @brief This method will return the current message object.
     * @return UserNotification : Notification message object.
     */
    public UserNotification getCurrentNotificationMessage() {
        return mCurrentNotificationMessage;
    }

    /**
     * @brief This method is used to set the current notification object.
     * @param currentNotificationMessage : The User notification object.
     */
    public void setCurrentNotificationMessage(UserNotification currentNotificationMessage) {
        mCurrentNotificationMessage = currentNotificationMessage;
    }

    /**
     * @brief  This method is called to set the value signal available or not.
     * @param  signalAvailable : The value for signal available or not.
     */
    public void setSignalAvailable(boolean signalAvailable) {
        this.mSignalAvailable = signalAvailable;
    }

    /**
     * @brief  This method is called to get value of signal available or not.
     * @return signalAvailable : The current value signal available or not.
     */
    public boolean isSignalAvailable() {
        return mSignalAvailable;
    }

    /**
     * @brief This method is called to set the current playing preset index.
     * @param presetIndex : Current playing preset index.
     */
    public void setPresetIndex(int presetIndex) {
        mPresetIndex = presetIndex;
    }

    /**
     * @brief  This method is called to get the current playing preset index.
     * @return int : Return the current playing preset index.
     */
    public int getPresetIndex() {
        return mPresetIndex;
    }

    /**
     * @brief  This method is used to set is block explicit enabled or not.
     * @param  isBlockExplicit : Set the block explicit or not flag.
     */
    public void setIsBlockExplicit(boolean isBlockExplicit) {
        mIsBlockExplicit = isBlockExplicit;
    }

    /**
     * @brief  This method is called to is block explicit enabled or not.
     * @return int : Return the is block explicit or not.
     */
    public boolean isBlockExplicit() {
        return mIsBlockExplicit;
    }

    /**
     * @brief  This method is called to set the current live progress.
     * @param liveProgress : The current live progress
     */
    public void setLiveProgress(LiveProgress liveProgress) {
        mLiveProgress = liveProgress;
    }

    /**
     * @brief  This method is called to get the current live progress.
     * @return mLiveProgress : The saved current live progress
     */
    public LiveProgress getLiveProgress() {
        return mLiveProgress;
    }

    /**
     * @brief This method is used to save tuned channel info for fallback cases.
     *        Intended for fallback use only.
     * @param channelData : Current tuned channel data.
     */
    public void setLoadingStateInfo(ChannelData channelData) {
        mChannelData = channelData;
    }

    /**
     * @brief This method is used to clear tuned channel info for fallback cases.
     *        Intended for fallback use only.
     */
    public void clearLoadingStateInfo() {
        mChannelData = null;
    }

    /**
     * @brief  This method is used to get channel name and number for now playing
     *         loading screen.
     * @return ChannelData : Pojo class which contains name and number of channel.
     */
    public ChannelData getLoadingStateInfo() {
        return mChannelData;
    }

    /**
     * @brief  This method is return the channel list information.
     * @return mAllChannelList : The commonly saved channel list information.
     */
    public ArrayList<ChannelInfo> getAllChannelList() {
        return mAllChannelList != null
                ? new ArrayList<>(mAllChannelList) : null;
    }

    /**
     * @brief This method will set the channel list information.
     * @param allChannelList : The common object for saving the channel list information.
     */
    public void setAllChannelList(ArrayList<ChannelInfo> allChannelList) {
        mAllChannelList = (allChannelList != null ? new ArrayList<>(allChannelList) : null);
    }

    /**
     * @brief This method is used to set parking status.
     * @param parkingStatus : Param to store parking status.
     */
    public void setParkingStatus(boolean parkingStatus) {
        mParkingStatus = parkingStatus;
    }

    /**
     * @brief This method is used to get parking status.
     * @return boolean: Value to store parking status.
     */
    public boolean getParkingStatus() {
        return mParkingStatus;
    }

    /**
     * @brief This method is used to get mute status.
     * @return int: Value to store mute status.
     */
    public int getMuteStatus() {
        return mMuteState;
    }

    /**
     * @brief This method is used to set mute status.
     * @param muteState : Param to store mute status.
     */
    public void setMuteState(int muteState) {
        this.mMuteState = muteState;
    }

    /**
     * @brief This method is used to get user data reset status.
     * @return int: Value to store user reset status.
     */
    public int getUserDataResetStatus() {
        return mIsUserDataResetStatus;
    }

    /**
     * @brief This method is used to set user data reset status.
     * @param userDataResetStatus : Value to store user reset status.
     */
    public void setUserDataResetStatus(int userDataResetStatus) {
        mIsUserDataResetStatus = userDataResetStatus;
    }

    /**
     * @brief This method is called to set the channel number currently displayed in direct tuner.
     * @param channelNumber : Channel number which should be notified.
     */
    public void startMetadataUpdate(long channelNumber) {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "DirectTuneMetaDataLiveUpdate "
                + "started for channel number : " + channelNumber);
        mDirectTuneChannelNumber = channelNumber;
    }

    /**
     * @brief This method is called to get the direct tune channel number.
     * @return long : Channel number saved.
     */
    public long getDirectTuneChannel() {
        return mDirectTuneChannelNumber;
    }

    /**
     * @brief This method is called to stop meta data update for direct tuner.
     */
    public void stopMetadataUpdate() {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "DirectTuneMetaDataLiveUpdate "
                + "stopped for channel number : " + mDirectTuneChannelNumber);
        mDirectTuneChannelNumber = SiriusxmConstants.INVALID_VALUE;
    }

    /**
     * @brief Method to Call API to get current tuned channel index.
     * @return int : Return channel index.
     */
    public int getCurrentUpdatedChannelIndex() {
        TraceLog.entryLog();
        int channelIndex = INDEX_INVALID;
        if (getLoadingStateInfo() != null) {
            final ChannelInfo channelInfo = getCurrentChannelInfo();
            long number = getLoadingStateInfo().getChannelNumber();
            TraceLog.log(Log.INFO, TAG, "Live channel index:" + INDEX_INVALID);
            channelIndex = SiriusxmObjectConverter.getInstance()
                    .getChannelIndex(number, false);
            mLogUtility.info(SiriusServiceLogIds.SXM_COMMON_INFO_GET_CURRENT_UPDATED_CHANNEL_INDEX,
                    channelIndex);
            TraceLog.log(Log.INFO, TAG, "Updated Live channel index:" + channelIndex);
            if (channelInfo != null) {
                channelInfo.setChannelIndex(channelIndex);
                SiriusxmCommonInfo.getInstance().setCurrentChannelInfo(channelInfo);
            } else {
                TraceLog.log(Log.INFO, TAG, "ChannelInfo is null");
            }
            setCurrentChannelIndex(channelIndex);
        }
        TraceLog.log(Log.INFO, TAG, "getCurrentUpdatedChannelIndex : " + channelIndex);
        TraceLog.exitLog();
        return channelIndex;
    }

    /**
     * @brief Method to get status preset is default or not.
     * @return int : Preset is default or not
     */
    public int getPresetIsDefault() {
        return mPresetIsDefault;
    }

    /**
     * @brief Method to set status preset is default or not.
     * @param presetIsDefault : Preset is default or not
     */
    public void setPresetIsDefault(int presetIsDefault) {
        mPresetIsDefault = presetIsDefault;
    }

    /**
     * @brief  This method is used to check notify uart connect off status.
     * @return mShouldNotifyUartOff : Status should notify uart off status.
     */
    public boolean shouldNotifyUartOff() {
        return mShouldNotifyUartOff;
    }

    /**
     * @brief  This method is used to set should uart connection off status.
     * @param  shouldNotifyUartOff : Status should notify uart off status.
     */
    public void setShouldNotifyUartOff(boolean shouldNotifyUartOff) {
        mShouldNotifyUartOff = shouldNotifyUartOff;
    }

    /**
     * @brief  This method is used to check notify uart connect on status.
     * @return mShouldNotifyUartOff : Status should notify uart on status.
     */
    public boolean shouldNotifyUartOn() {
        return mShouldNotifyUartOn;
    }

    /**
     * @brief  This method is used to set should uart connection on status.
     * @param  shouldNotifyUartOn : Status should notify uart on status.
     */
    public void setShouldNotifyUartOn(boolean shouldNotifyUartOn) {
        mShouldNotifyUartOn = shouldNotifyUartOn;
    }

    /**
     * @brief  This method is used to get uart connection status.
     */
    public boolean getUartConnectionStatus() {
        return mUartConnectionStatus;
    }

    /**
     * @brief  This method is used to get uart connection status.
     * @param  uartConnectionStatus : Status uart connection status.
     */
    public void setUartConnectionStatus(boolean uartConnectionStatus) {
        mUartConnectionStatus = uartConnectionStatus;
    }

    /**
     * @brief   This method is called to set the current subscription status.
     * @param   subscriptionStatus : Return the current subscription status.
     */
    public void setSubscriptionStatus(int subscriptionStatus) {
        TraceLog.entryLog();
        mSubscriptionStatus = subscriptionStatus;
        TraceLog.entryLog();
    }

    /**
     * @brief   This method is called to set the current subscription status.
     * @return  int : Return the current subscription status.
     */
    public int getSubscriptionStatus() {
        TraceLog.entryLog();
        return mSubscriptionStatus;
    }

    /**
     * @brief This method is called to set value of antenna available boolean.
     * @param antennaAvailable : Boolean status antenna available or not.
     */
    public void setAntennaAvailable(boolean antennaAvailable) {
        mAntennaAvailable = antennaAvailable;
    }

    /**
     * @brief This method is called to get value of antenna available boolean.
     * @return boolean : Boolean status antenna available or not.
     */
    public boolean isAntennaAvailable() {
        return mAntennaAvailable;
    }

    /**
     * @brief This method is called to set current source sirius xm or not.
     * @param isCurrentSource : Boolean current source sirius xm or not
     */
    public void setIsCurrentSource(Boolean isCurrentSource) {
        mIsCurrentSource = isCurrentSource;
    }

    /**
     * @brief This method is called to get current source sirius xm or not.
     * @return Boolean : Return flag true/false based on current source sirius xm or not
     */
    public boolean getIsCurrentSource() {
        return mIsCurrentSource;
    }

    /**
     * @brief This method is called to know preset tune happened or not.
     * @return boolean : To know preset tune happened or not
     */
    public Boolean isPresetTune() {
        return mIsPresetTune;
    }

    /**
     * @brief This method is called to set is preset tune happened or not in case
     *        of media in other source only.
     */
    public void setIsPresetTune() {
        if (!mIsCurrentSource) {
            mIsPresetTune = true;
        }
    }

    /**
     * @brief This method is called to get baseline initiated status.
     * @return boolean : Boolean status of baseline initialized.
     */
    public boolean getBaselineInitiated() {
        return mIsBaselineInitiated;
    }

    /**
     * @brief   This method is called to set baseline initiated status.
     * @param   isBaselineInitiated : Boolean status of baseline initialized.
     */
    public void setIsBaselineInitiated(boolean isBaselineInitiated) {
        mIsBaselineInitiated = isBaselineInitiated;
    }

    /**
     * @brief This method is called to clear is preset tune happened or not.
     */
    public void clearIsPresetTune() {
        mIsPresetTune = false;
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    public void setReplayToggleState(boolean state) {
        mReplayToggleState = state;
    }

    /**
     * @brief This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    public boolean getReplayToggleState() {
        return mReplayToggleState;
    }

    /**
     * @brief  Method to get channel list ready status.
     * @return boolean : Status is true or not.
     */
    public boolean getChannelListReady() {
        return mIsChannelListReady;
    }

    /**
     * @brief Method to set the channel list ready status.
     * @param status : Status is ready or not.
     */
    public void setChannelListReady(boolean status) {
        mIsChannelListReady = status;
    }

    /**
     * @brief This method is used to set live sports contextual banner list.
     * @param channelInfoArrayList : Sports contextual banner list.
     */
    public void setSportsBannnerList(List<ChannelInfo> channelInfoArrayList) {
        mSportsBannerList = (channelInfoArrayList != null ? new ArrayList<>(channelInfoArrayList) : null);
    }

    /**
     * @brief  This method is used to get live sports contextual banner list.
     * @return List : Sports contextual banner list.
     */
    public List<ChannelInfo> getSportsBannerList() {
        return mSportsBannerList != null
                ? new ArrayList<>(mSportsBannerList) : null;
    }

    /**
     * @brief Method to set the skip availability in metadatainfo.
     * @param isSkipForward : Status of skip forward received.
     * @param isSkipBackward : Status of skip backward received.
     */
    public void setSkipAllowedStatus(boolean isSkipForward, boolean isSkipBackward) {
        if (mMetadataInfo != null) {
            mMetadataInfo.setForwardSkipAllowed(isSkipForward);
            mMetadataInfo.setBackwardSkipAllowed(isSkipBackward);
        }
    }

    /**
     * @brief  This method is used to get sports pxp category logo uri string.
     * @return String : Category logo uri string.
     */
    public String getPxpCategoryLogo(String sportType) {
        return mPxpCategoryLogoList != null ? mPxpCategoryLogoList.get(sportType) : null;
    }

    /**
     * @brief  This method is used to set sports pxp category logo list.
     * @param  pxpCategoryLogoList : Category logo list.
     */
    public void setPxpCategoryLogoList(Map<String, String> pxpCategoryLogoList) {
        mPxpCategoryLogoList = pxpCategoryLogoList != null
                ? new HashMap<>(pxpCategoryLogoList) : null;
    }

    /**
     * @brief This method is used to set the sound state.
     * @param state : State of the sound is true or false.
     */
    public void setSoundState(boolean state) {
        mSoundState = state;
    }

    /**
     * @brief  This method is used to get the sound state.
     * @return boolean : SoundState is true or false.
     */
    public boolean getSoundState() {
        return mSoundState;
    }

    /**
     * @brief This method will return the log utility instance.
     * @return LogUtility : LogUtility instance.
     */
    LogUtility getLogUtility() {
        return mLogUtility;
    }

    /**
     * @brief Setter method for account id.
     * @param accountId : Account id from PA.
     */
    public void setAccountId(int accountId) {
        mAccountId = accountId;
    }

    /**
     * @brief Getter method for profile created status.
     * @return boolean : Profile created status.
     */
    public boolean isProfileCreated() {
        return mIsProfileCreated;
    }

    /**
     * @brief Setter method for identifying profile created or not.
     * @param isProfileCreated : Profile created or not.
     */
    public void setProfileCreated(boolean isProfileCreated) {
        mIsProfileCreated = isProfileCreated;
    }

    /**
     * @brief Getter method for account id.
     * @return int : Integer account id.
     */
    public int getAccountId() {
        return mAccountId;
    }

    /**
     * @brief  This method is used to set Neritic link tuning status.
     * @param  isNeriticTuning : Status of Neritic link tuning.
     */
    public void setIsNeriticTuning(boolean isNeriticTuning) {
        mIsNeriticTuning = isNeriticTuning;
    }

    /**
     * @brief   This method is used to get Neritic link tuning status.
     * @return  boolean : Status of Neritic link tuning.
     */
    public boolean getIsNeriticTuning() {
        return mIsNeriticTuning;
    }

    /**
     * @brief Setter method for previous account id.
     * @param accountId : Previous account id from PA.
     */
    public void setPreviousAccountId(int accountId) {
        mPreviousAccountId = accountId;
    }

    /**
     * @brief  Getter method for previous account id.
     * @return int : Integer account id.
     */
    public int getPreviousAccountId() {
        return mPreviousAccountId;
    }

    /**
     * @brief This method is used to set valet mode status.
     * @param valetMode : Status of Neritic link tuning.
     */
    public void setValetMode(boolean valetMode) {
        mValetMode = valetMode;
    }

    /**
     * @brief  This method is used to get valet mode status.
     * @return boolean : Status of valet mode.
     */
    public boolean getValetMode() {
        return mValetMode;
    }

    /**
     * @brief This method is used to fetch the contents of previous preset data.
     * @param siriusxmPresetInfos : Object of SiriusxmPresetInfos array list.
     */
    public void setPreviousPresetInfo(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos) {
        mPreviousPresetinfo = (siriusxmPresetInfos != null ? new ArrayList<>(siriusxmPresetInfos) : null);
    }

    /**
     * @brief  This method is used to get the previous siriusxm preset contents.
     * @return SiriusxmPresetInfo : ArrayList of type SiriusxmPresetInfo.
     */
    public ArrayList<SiriusxmPresetInfo> getPreviousPresetInfo() {
        return mPreviousPresetinfo != null
                ? new ArrayList<>(mPreviousPresetinfo) : null;
    }

    /**
     * @brief This method is called to get channel list download task id.
     * @return mChannelListDownloadTaskId : Int channel list download task id.
     */
    int getChannelListCountId() {
        return mChannelListDownloadTaskId++;
    }

    /**
     * @brief  This method is called to get value of audio available boolean.
     * @return audioTimeout : Boolean status audio due to timeout.
     */
    public boolean isAudioTimeOut() {
        return mAudioTimeOut;
    }

    /**
     * @brief This method will set the audio timeout status.
     * @param audioTimeOut : Audio timeout status.
     */
    public void setAudioTimeOut(boolean audioTimeOut) {
        mAudioTimeOut = audioTimeOut;
    }

    /**
     * @brief This method is used to set the lat tune success status.
     * @param lastChannelTuneStatus : Last channel tuned status.
     */
    public void setLastChannelTuneStatus(boolean lastChannelTuneStatus) {
        mLastChannelTuneStatus = lastChannelTuneStatus;
    }

    /**
     * @brief  This method is used to get the channel status.
     * @return boolean : Status of last tune.
     */
    public boolean isLastChannelTuneSuccess() {
        return mLastChannelTuneStatus;
    }

    /**
     * @brief Method to set the system state.
     * @param systemState : Object of system State.
     */
    public void setSystemState(ESystemState systemState) {
        mSystemState = systemState;
    }

    /**
     * @brief  Method to get the system state.
     * @return ESystemState : Object of system state.
     */
    public ESystemState getSystemState() {
        return mSystemState;
    }

    /**
     * @brief This method is used to fetch the availability of current channel.
     * @param available : Availability of channel.
     */
    public void setCurrentChannelAvailability(boolean available) {
        mCurrentChannelAvail = available;
    }

    /**
     * @brief  This method is used to get the channel availability status.
     * @return boolean : Availability of channel.
     */
    public boolean isCurrentChannelAvailable() {
        return mCurrentChannelAvail;
    }

    /**
     * @brief  This method is used to get signal during start up status.
     * @return boolean : Start up status.
     */
    public boolean getStartUpStatus() {
        return mStartUpStatus;
    }

    /**
     * @brief This method is used to set start up status.
     * @param startUpStatus : Start up status.
     */
    public void setStartUpStatus(boolean startUpStatus) {
        mStartUpStatus = startUpStatus;
    }

    /**
     * @brief  This method is used to get the signal state during start up.
     * @return boolean : Returns false if IGN_LOCK.
     */
    public boolean getSignalOnStartup() {
        return mSigOnStartup;
    }

    /**
     * @brief This method is used to set signal state during start up.
     * @param signalOnStartup : It is set to false during IGN_LOCK.
     */
    public void setSignalOnStartup(boolean signalOnStartup) {
        mSigOnStartup = signalOnStartup;
    }

    /**
     * @brief  Method to get Vehicle model is available.
     * @return boolean : Return true if Vehicle model is available; otherwise return false.
     */
    public boolean getIsVehicleModelAvailable() {
        return mIsVehicleModelAvailable;
    }

    /**
     * @brief Method to set flag if Vehicle model is available.
     * @param isVehicleModelAvailable : Vehicle model String.
     */
    public void setIsVehicleModelAvailable(boolean isVehicleModelAvailable) {
        mIsVehicleModelAvailable = isVehicleModelAvailable;
    }

    /**
     * @brief Method to set flag for Vehicle model year .
     * @param vehicleModelYear : Vehicle model Year.
     */
    public void setVehicleModelYear(int vehicleModelYear) {
        mVehicleModelyear = vehicleModelYear;
    }

    /**
     * @brief Method to get flag for Vehicle model year .
     * @return  int : Vehicle model Year.
     */
    public int getVehicleModelYear() {
        return mVehicleModelyear;
    }

    /**
     * @brief   This method is called to set the current playing channel details.
     *          This info is taken from channel list including mature channels. Used for DirectTune.
     * @param   mChannelInfo : Return the current channel info.
     */
    public void setChannelInfoForDirectTune(ChannelInfo mChannelInfo) {
        TraceLog.entryLog();
        this.mChannelInfoForDirectTune = mChannelInfo;
        TraceLog.entryLog();
    }

    /**
     * @brief   This method is called to get the current channel details.
     *          This info is taken from channel list including mature channels. Used for DirectTune.
     * @return  ChannelInfo : Return the current channel info.
     */
    public ChannelInfo getChannelInfoForDirectTune() {
        TraceLog.entryLog();
        return mChannelInfoForDirectTune;
    }

    /**
     * @brief This method will save channel index taken from channel list including mature channels.
     * @param mCurrentChannelIndex : To save channel index.
     */
    public void setChannelIndexFromAllChList(int mCurrentChannelIndex) {
        this.mCurrentPlayingChannelIndex = mCurrentChannelIndex;
    }

    /**
     * @brief  This method will return channel index taken from channel list including mature channels.
     * @return Integer : Current channel index.
     */
    public int getChannelIndexFromAllChList() {
        return mCurrentPlayingChannelIndex;
    }

    /**
     * @brief  Method to get Vehicle model string.
     * @return String : Return Vehicle model string.
     */
    public String getVehicleModelString() {
        return mVehicleModelString;
    }

    /**
     * @brief Method to set Vehicle model string.
     * @param vehicleModelString : Vehicle model String.
     */
    public void setVehicleModelString(String vehicleModelString) {
        mVehicleModelString = vehicleModelString;
    }

    /**
     * @brief  Method to get Audio Repetition value.
     * @return int : Returns AudioRepetition present/absent.
     */
    public int getAudioRepetition() {
        return mAudioRepetition;
    }

    /**
     * @brief Method to set Audio Repetition value.
     * @param audioRepetition : AudioRepetition present/absent.
     */
    public void setAudioRepetition(int audioRepetition) {
        mAudioRepetition = audioRepetition;
    }

    /**
     * @brief This method get current processing channel list event id.
     * @return mCurrentListUpdateEvent : Current processing channel list event id.
     */
    public synchronized int getCurrentListUpdateEvent() {
        return mCurrentListUpdateEvent;
    }

    /**
     * @brief This method to set current processing channel list update task id.
     * @param currentListUpdateEvent : Channel list update event type.
     */
    public synchronized void setCurrentListUpdateEvent(int currentListUpdateEvent) {
        mCurrentListUpdateEvent = currentListUpdateEvent;
    }

    /**
     * @brief This method to set is current EMMA fault event type.
     * @param faultEventType : Fault Event Type.
     */
    public void setFaultEvent(int faultEventType) {
        mFaultEventType = faultEventType;
    }

    /**
     * @brief  This method to get current EMMA fault event type.
     * @return int : Fault Event Type.
     */
    public int getFaultEvent() {
        return mFaultEventType;
    }

    /**
     * @brief This method is used to set the onAppStart() status.
     * @param appStartStatus : Set as true when onAppStart() is received.
     */
    public void setAppStartStatus(boolean appStartStatus) {
        mAppStartStatus = appStartStatus;
    }

    /**
     * @brief  This method is used to get the onAppStart status,
     * @return boolean : onAppStart status is returned.
     */
    public boolean getAppStartStatus() {
        return mAppStartStatus;
    }

    /**
     * @brief  This method is used to get the oemid.
     * @return String : OemId is returned.
     */
    public String getOemId() {
        return mOemId;
    }

    /**
     * @brief This method is used to set the oemId.
     * @param oemId : OemId from EMMA.
     */
    public void setOemId(String oemId) {
        mOemId = oemId;
    }

    /**
     * @brief  This method is used to get the theme mode.
     * @return int : themeMode is returned.
     */
    public int getThemeModeValue() {
        return mThemeMode;
    }

    /**
     * @brief This method is used to set the theme mode.
     * @param themeMode : themeMode from system.
     */
    public void setThemeModeValue(int themeMode) {
        mThemeMode = themeMode;
    }

    /**
     * @brief  This method is used to the onAppStop status.
     * @return boolean : True if onAppStop recieved.
     */
    public boolean isOnAppStop() {
        return mOnAppStop;
    }

    /**
     * @brief This method is used to set onAppStop status.
     * @param onAppStop : Status of onAppStop.
     */
    public void setOnAppStop(boolean onAppStop) {
        mOnAppStop = onAppStop;
    }

    /**
     * @brief This method is called for getting the channel tuned status.
     * @return boolean : The channel tuned status.
     */
    public boolean getChannelTunedStatus() {
        return mIsChannelTuned;
    }

    /**
     * @brief This method is called for setting the channel tuned status.
     * @param isChannelTuned : The channel tuned status.
     */
    public void setChannelTunedStatus(boolean isChannelTuned) {
        mIsChannelTuned = isChannelTuned;
    }

    /**
     * @brief  This method is used to get the DlConnectionLost received status.
     * @return boolean : True if DlConnection lost is recieved.
     */
    public boolean getDlConnectionLostFlag() {
        return mDisableStopCompleteFlag;
    }

    /**
     * @brief This method is used to set DlConnectionLost received status.
     * @param disableStopCompleteFlag : Status of DlConnectionlost flag.
     */
    public void setDlConnectionLostFlag(boolean disableStopCompleteFlag) {
        mDisableStopCompleteFlag = disableStopCompleteFlag;
    }

    /**
     * @brief  This method is used for fetching the current channel number.
     * @return long : Current playing channel number.
     */
    public long getCurrentChannelNumber() {
        return mCurrentChannelNumber;
    }

    /**
     * @brief This method is used for storing current channel number.
     * @param currentChannelNumber : Channel number.
     */
    public void setCurrentChannelNumber(long currentChannelNumber) {
        mCurrentChannelNumber = currentChannelNumber;
    }

    /**
     * @brief This method is used to check the seek up tuning status.
     * @return boolean : False if seek is rotated, true if tuning is triggered.
     */
    public boolean isSeekUpTuning() {
        return mIsSeekUpTuning;
    }

    /**
     * @brief This method is used to set seek tunig status.
     * @param iSeekUpTuning : False if seek is rotated, true if tuning is triggered.
     */
    public void setSeekUpTuning(boolean iSeekUpTuning) {
        mIsSeekUpTuning = iSeekUpTuning;
    }

    /**
     * @brief  This method is used to check the tuning status using tuneknob.
     * @return boolean : False if tune knob is rotated, true if tuning is triggered.
     */
    public boolean isTuneKnobTuning() {
        return mTuneKnobTuning;
    }

    /**
     * @brief This method is used to set tune knob tune status.
     * @param tuneKnobTuning : Tune knob tuning status.
     */
    public void setTuneKnobTuning(boolean tuneKnobTuning) {
        mTuneKnobTuning = tuneKnobTuning;
    }

    /**
     * @brief This method is used to set the seek status.
     * @param isSeeking : Seeking status.
     */
    public void setSeekEnabled(boolean isSeeking) {
        mIsSeeking = isSeeking;
    }

    /**
     * @brief  This method is called to check whether seek enabled or not
     */
    public boolean isSeekEnabled() {
        return mIsSeeking;
    }
}
