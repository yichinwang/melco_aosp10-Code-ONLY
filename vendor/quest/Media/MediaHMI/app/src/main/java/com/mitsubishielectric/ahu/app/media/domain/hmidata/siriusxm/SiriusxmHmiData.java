/**
 * @file        SiriusxmHmiData.java
 * @brief       This is the HMI data class to update values received from service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abhijith
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import android.graphics.Bitmap;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Implementation for SiriusxmHmiData class.
 *        SiriusxmHmiData contains the data values received from service.
 */
public class SiriusxmHmiData {

    /**
     * Variable to store super category name.
     */
    private String mSuperCategoryName;

    /**
     * Variable to store signal status.
     */
    private boolean mSignalState = true;

    /**
     * Variable to store PopupVisibility status.
     */
    private boolean mPopupVisibility = false;

    /**
     * List to store object of channel lists.
     */
    private List<ChannelInfo> mChannelInfoList = new ArrayList<>();

    /**
     * List to store object of channel lists without block explicit channels.
     */
    private ArrayList<ChannelInfo> mChannelInfoFilteredList = new ArrayList<>();

    /**
     * List to store the object of Super Category list
     */
    private List<CategoryInfo> mSuperCategoryInfoList = new ArrayList<>();

    /**
     * List to store the object of Sports Category list
     */
    private List<MetadataInfo> mSportsLiveCategoryInfoList = new ArrayList<>();

    /**
     * List to store the object of Category list
     */
    private Map<String, List<CategoryInfo>> mCategoryList = new HashMap<>();

    /**
     * List to store the notification guId and notification id.
     */
    private Map<String, Integer> mNotificationList = new HashMap<>();

    /**
     * Member variable to store channel number
     */
    private long mChannelNumber;

    /**
     * Member variable to store current channel info
     */
    private ChannelInfo mCurrentChannelInfo;

    /**
     * Member variable to store channel index
     */
    private int mChannelIndex;

    /**
     * List to store the object of Category list
     */
    private HashMap<String, Parcelable> mRecyclerState = new HashMap<>();

    /**
     * Variable to store the current artust and song notification status.
     */
    private boolean mArtistSongNotificationStatus;

    /**
     * Variable to store tune start status.
     */
    private boolean mTuneStart;

    /**
     * Variable to store block explicit status.
     */
    private boolean mBlockExplicit;

    /**
     * Variable to store channel change event received.
     */
    private boolean mIsChannelUpdated;

    /**
     * Variable to store the subscription or upsell modal popup type.
     */
    private int mPopupModalType;

    /**
     * Variable to store the button press status of playback control.
     */
    private boolean mPlaybackControlPressed;

    /**
     * Variable to store the current sports notification status.
     */
    private boolean mSportsNotification;

    /**
     * Variable to store the parking status.
     */
    private int mParkingStatus;

    /**
     * Variable to store all notification status.
     */
    private boolean mAllNotificationStatus;

    /**
     * Variable to store siriusxm presence.
     */
    private boolean mSirirusxmPresence;

    /**
     * Variable to store siriusxm manage notifications coaching pop up status.
     */
    private boolean mSiriusxmManageNotificationPopupStatus;

    /**
     * Variable to store siriusxm subscription modal popup status.
     */
    private boolean mSiriusxmSubscriptionPopupStatus;

    /**
     * Variable to store siriusxm up sell modal popup.
     */
    private boolean mSiriusxmUpsellModalStatus;

    /**
     * Variable to store siriusxm live sports count status
     */
    private boolean mIsLiveSportsAvailable = false;

    /**
     * Variable to store home logo.
     */
    private String mHomeLogoUri;

    /**
     * Variable to store Visitor logo.
     */
    private String mVisitorLogoUri;

    /**
     * Variable to store siriusxm no data model popup status.
     */
    private boolean mSiriusNoDataModalStatus;

    /**
     * Variable to store home team channel number.
     */
    private long mHomeTeamChannel;

    /**
     * Variable to store away team channel number.
     */
    private long mAwayTeamChannel;

    /**
     * Variable to store the mixed preset status as disabled.
     */
    private boolean mPresetFallbackStatus;

    /**
     * Variable to store antenna status.
     */
    private boolean mAntennaState = true;

    /**
     * Variable to store antenna status.
     */
    private boolean mAudioState = true;

    /**
     * Variable to store sports alert list size.
     */
    private int mSportAlertListSize;

    /**
     * Variable to store block explicit modal status.
     */
    private boolean mBlockExplicitModalStatus;

    /**
     * Variable to store service state.
     */
    private int mServiceState;

    /**
     * Variable to store subscription status.
     */
    private int mSubscriptionStatus;

    /**
     * Variable to store  previous media source.
     */
    private int mPreviousMediaSource;

    /**
     * Variable to store currently playing channel availability.
     */
    private boolean mIsCurrentChannelAvailable;

    /**
     * Variable to store old channel number.
     */
    private long mOldChnNum = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store Siriusxm background.
     */
    private Bitmap mSxmBackGround = null;

    /**
     * Variable to store counter for popup.
     */
    private int mPopUpCounter = MediaConstants.CONST_ZERO;

    /**
     * Variable to store settingsList Selected index
     */
    private int mIsSelectedIndex = MediaConstants.INVALID_POSITION;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of SiriusxmHmiData.
     */
    public SiriusxmHmiData() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set channel list.
     * @param channelInfoList : ChannelInfo list.
     */
    public void setChannelList(List<ChannelInfo> channelInfoList) {
        TraceLog.entryLog();
        if (channelInfoList != null) {
            mChannelInfoList.clear();
            mChannelInfoList.addAll(channelInfoList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get channel list.
     * @return ChannelInfo : Returns ChannelInfo list.
     */
    public List<ChannelInfo> getChannelList() {
        return ((List) ((ArrayList) mChannelInfoList).clone());
    }

    /**
     * @brief Method to get live sports availability status.
     * @return Boolean : Status of live sports.
     */
    public boolean getIsLiveSportsAvailable() {
        return mIsLiveSportsAvailable;
    }

    /**
     * @brief Method to set live sports availability status.
     * @param liveSportsAvailable : Status of live sports.
     */
    public void setIsLiveSportsAvailable(boolean liveSportsAvailable) {
        mIsLiveSportsAvailable = liveSportsAvailable;
    }

    /**
     * @brief Method to get Selected index in SettingsList.
     * @return int : Index in SettingsList.
     */
    public int getIsSelectedIndex() {
        return mIsSelectedIndex;
    }

    /**
     * @brief Method to set Selected index in SettingsList.
     * @param selectedIndex : Index in SettingsList.
     */
    public void setIsSelectedIndex(int selectedIndex) {
        mIsSelectedIndex = selectedIndex;
    }

    /**
     * @brief Method to set channel list with out explicit channels.
     * @param channelInfoList : ChannelInfo list.
     */
    public void setFilteredChannelList(List<ChannelInfo> channelInfoList) {
        if (channelInfoList != null) {
            // For keeping channel list without explicit channels
            mChannelInfoFilteredList.clear();
            mChannelInfoFilteredList.addAll(channelInfoList);
        }
    }

    /**
     * @brief Method to get channel list without explicit channels.
     * @return ChannelInfo : Returns ChannelInfo list.
     */
    public List<ChannelInfo> getFilteredChannelList() {
        List<ChannelInfo> filteredChannelList = null;
        int size = 0;
        if (mChannelInfoFilteredList != null) {
            size = mChannelInfoFilteredList.size();
            filteredChannelList = (List<ChannelInfo>) mChannelInfoFilteredList.clone();
        } else {
            filteredChannelList = new ArrayList<>();
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, "FilteredChannelList size: " + size);
        return filteredChannelList;
    }

    /**
     * @brief Method to set super category list.
     * @param superCategoryInfoList : SuperCategoryInfo list.
     */
    public void setSuperCategoryInfoList(List<CategoryInfo> superCategoryInfoList) {
        TraceLog.entryLog();
        mSuperCategoryInfoList.clear();
        if (superCategoryInfoList != null) {
            mSuperCategoryInfoList.addAll(superCategoryInfoList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get superCategoryInfo list.
     * @return List<CategoryInfo /> : SuperCategoryInfo.
     */
    public List<CategoryInfo> getSuperCategoryInfoList() {
        return ((List) ((ArrayList) mSuperCategoryInfoList).clone());
    }

    /**
     * @brief Method to set sports live category list.
     * @param sportsCategoryInfoList : SportsLiveCategoryInfo list.
     */
    public void setSportsLiveCategoryInfoList(List<MetadataInfo> sportsCategoryInfoList) {
        TraceLog.entryLog();
        mSportsLiveCategoryInfoList.clear();
        if (sportsCategoryInfoList != null) {
            mSportsLiveCategoryInfoList.addAll(sportsCategoryInfoList);
            if (!mSportsLiveCategoryInfoList.isEmpty()) {
                mIsLiveSportsAvailable = true;
            } else {
                mIsLiveSportsAvailable = false;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear live sports list.
     */
    public void clearSportsLiveCategoryInfoList() {
        mSportsLiveCategoryInfoList.clear();
    }

    /**
     * @brief Method to get sportsLiveCategoryInfo list size.
     * @return int: SportsLiveCategoryInfoList.size().
     */
    public int getSportsLiveCategoryInfoList() {
        return mSportsLiveCategoryInfoList.size();
    }

    /**
     * @brief Method to get CategoryInfo list.
     * @param superCategoryName : SuperCategoryName to be passed to get the category list.
     * @return ArrayList<CategoryInfo /> : CategoryInfoList
     */
    public List<CategoryInfo> getCategoryList(String superCategoryName) {
        List<CategoryInfo> categoryInfoList;

        if (mCategoryList != null) {
            categoryInfoList = mCategoryList.get(superCategoryName);
        } else {
            categoryInfoList = null;
        }
        return categoryInfoList;
    }

    /**
     * @brief Method to set channel number.
     * @param channelNumber : Channel number to be stored.
     */
    public void setChannelNumber(long channelNumber) {
        mChannelNumber = channelNumber;
    }

    /**
     * @brief Method to get channel number.
     * @return mChannelNumber : Channel number to be returned.
     */
    public long getChannelNumber() {
        // Fix for CACDF-105494.
        ChannelData channelData = ServiceInterfaceManager.getInstance()
                .getSiriusxmHmiServiceInterface().getLoadingStateInfo();
        if (channelData != null) {
            mChannelNumber = channelData.getChannelNumber();
        } else {
            // Removed default value set as part of CACDF-107017.
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getChannelNumber : Channel data is null");
        }
        return mChannelNumber;
    }

    /**
     * @brief Method to set current channel info.
     * @param channelInfo : Current Channel info to be stored.
     */
    public void setCurrentChannelInfo(ChannelInfo channelInfo) {
        mCurrentChannelInfo = channelInfo;
    }

    /**
     * @brief Method to get channel number.
     * @return mCurrentChannelInfo : current Channel info to be returned.
     */
    public ChannelInfo getCurrentChannelInfo() {
        return mCurrentChannelInfo;
    }

    /**
     * @brief Method to set CategoryInfo list.
     * @param superCategory : Category name to be passed to get category list.
     */
    public void setCategoryList(Map<String, List<CategoryInfo>> superCategory) {
        this.mCategoryList = superCategory;
    }

    /**
     * @brief Method to get is ChannelUpdated.
     * @return mIsChannelUpdated : Boolean value for channelUpdated.
     */
    public boolean getIsChannelUpdated() {
        return mIsChannelUpdated;
    }

    /**
     * @brief Method to set is ChannelUpdated.
     * @param isChannelUpdated : Boolean value for channelUpdated.
     */
    public void setIsChannelUpdated(boolean isChannelUpdated) {
        mIsChannelUpdated = isChannelUpdated;
    }

    /**
     * @brief Method to get artist and song notification enable status.
     * @return boolean : Enable or disable.
     */
    public boolean getArtistSongNotificationStatus() {
        return mArtistSongNotificationStatus;
    }

    /**
     * @brief Method to set artist/song notification.
     * @param artistSongNotificationStatus : Disable or enable status.
     */
    public void setArtistSongNotificationStatus(boolean artistSongNotificationStatus) {
        mArtistSongNotificationStatus = artistSongNotificationStatus;
    }

    /**
     * @brief Method to get sports notification enable status.
     * @return boolean : Enable or disable.
     */
    public boolean getSportsNotificationStatus() {
        return mSportsNotification;
    }

    /**
     * @brief Method to set sports notification status.
     * @param status : Disable or enable status.
     */
    public void setSportsNotificationStatus(boolean status) {
        mSportsNotification = status;
    }

    /**
     * @brief Method to get CategoryInfo Hash map.
     * @return Map<CategoryInfo /> : CategoryInfoList
     */
    public Map<String, List<CategoryInfo>> getCategoryHashMap() {
        return mCategoryList;
    }

    /**
     * @brief Method to retrieve recycler view state based on type.
     * @param type : Parameter to distinguish distinguish different recycler state.
     */
    public Parcelable getRecyclerState(String type) {
        return mRecyclerState.get(type);
    }

    /**
     * @brief Method to save recycler view state based on type.
     * @param type : Parameter to distinguish distinguish different recycler state.
     * @param state Last state of recycler view.
     */
    public void setRecyclerState(String type, Parcelable state) {
        this.mRecyclerState.put(type, state);
    }

    /**
     * @brief Method to get the tune start status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getTuneStartStatus() {
        return mTuneStart;
    }

    /**
     * @brief Method to set the tune start status.
     * @param tuneStartStatus : True if enabled , false if disabled.
     */
    public void setTuneStartStatus(boolean tuneStartStatus) {
        mTuneStart = tuneStartStatus;
    }

    /**
     * @brief Method to get the block explicit status.
     * @return boolean : True if enabled, false if disabled.
     */
    public boolean getBlockExplicitStatus() {
        return mBlockExplicit;
    }

    /**
     * @brief Method to set the block explicit status.
     * @param blockExplicitStatus : True if enabled , false if disabled.
     */
    public void setBlockExplicitStatus(boolean blockExplicitStatus) {
        mBlockExplicit = blockExplicitStatus;
    }

    /**
     * @brief Method to get the type of popup to display.
     * @return int : Type of the popup.
     */
    public int getPopupModalType() {
        return mPopupModalType;
    }

    /**
     * @brief Method to set the type of popup to display.
     * @param popupModalType : Upsell or subscribe modal popup
     */
    public void setPopupModalType(int popupModalType) {
        mPopupModalType = popupModalType;
    }

    /**
     * @brief Method to set the playback controls pressed status to true or false.
     * @param pressedStatus : True or false.
     */
    public void setPlaybackPressed(boolean pressedStatus) {
        mPlaybackControlPressed = pressedStatus;
    }

    /**
     * @brief Method to get the playback control button press status.
     * @return boolean : True if pressed else false.
     */
    public boolean getPlaybackPressed() {
        return mPlaybackControlPressed;
    }

    /**
     * @brief Method to get super category name
     * @return : mSuperCategoryName is returned.
     */
    public String getSuperCategoryName() {
        return mSuperCategoryName;
    }

    /**
     * @brief Method to set super category name.
     * @param superCategoryName : Super category name.
     */
    public void setSuperCategoryName(String superCategoryName) {
        mSuperCategoryName = superCategoryName;
    }

    /**
     * @brief Method to get the all notification status.
     * @return boolean : All notification status.
     */
    public boolean getAllNotificationStatus() {
        return mAllNotificationStatus;
    }

    /**
     * @brief Method to set the notification status.
     * @param allNotificationStatus : All notification status.
     */
    public void setAllNotificationStatus(boolean allNotificationStatus) {
        mAllNotificationStatus = allNotificationStatus;
    }

    /**
     * @brief Method to set parking status.
     * @param judgementType : judgement type.
     * @param parkingStatus : parking status.
     */
    public void setParkingStatus(int judgementType, int parkingStatus) {
        mParkingStatus = parkingStatus;
    }

    /**
     * @brief Method to get parking status
     * @return int parkingStatus : parking status
     */
    public int getParkingStatus() {
        return mParkingStatus;
    }

    /**
     * @brief Method to set signal status.
     * @param  signalState : Signal status-ie:true or false.
     */
    public void setSignalState(boolean signalState) {
        mSignalState = signalState;
    }

    /**
     * @brief Method to get signal status.
     * @return boolean : Signal status-ie:true or false.
     */
    public boolean getSignalState() {
        return mSignalState;
    }

    /**
     * @brief Method to set DistractionPopupVisibleStatus.
     * @param  popupVisibility : Set true if DistractionPopup is visible.
     */
    public void setDistractionPopupVisibleStatus(boolean popupVisibility) {
        mPopupVisibility = popupVisibility;
    }

    /**
     * @brief Method to get DistractionPopupVisibleStatus..
     * @return boolean : Returns true if DistractionPopup is visible.
     */
    public boolean getDistractionPopupVisibleStatus() {
        return mPopupVisibility;
    }

    /**
     * @brief Method to get the siriusxm presence status.
     * @return boolean : Returns true if siriusxm is present.
     */
    public boolean getSirirusxmPresence() {
        return mSirirusxmPresence;
    }

    /**
     * @brief Method to set the siriusxm presence.
     * @param sirirusxmPresence : Status of siriusxm presence.
     */
    public void setSirirusxmPresence(boolean sirirusxmPresence) {
        mSirirusxmPresence = sirirusxmPresence;
    }

    /**
     * @brief Method to set the siriusxm manage notification coaching popup status.
     * @param status : Value to be set when pop up is visible or not.
     */
    public void setManageNotificationPopupStatus(boolean status) {
        mSiriusxmManageNotificationPopupStatus = status;
    }

    /**
     * @brief  Method to set the siriusxm manage notification coaching popup status.
     * @return  boolean : Manage notification pop up status.
     */
    public boolean getManageNotificationPopupStatus() {
        return mSiriusxmManageNotificationPopupStatus;
    }

    /**
     * @brief Method to set siriusxm subscription popup status.
     * @param status : Status of siriusxm subscription popup.
     */
    public void setSubscriptionPopupStatus(boolean status) {
        mSiriusxmSubscriptionPopupStatus = status;
    }

    /**
     * @brief Method to get siriusxm subscription popup status.
     * @return boolean : Status of siriusxm subscription popup.
     */
    public boolean getSubscriptionPopupStatus() {
        return mSiriusxmSubscriptionPopupStatus;
    }

    /**
     * @brief Method to set siriusxm up sell popup status.
     * @param status : Status of siriusxm up sell popup.
     */
    public void setUpsellPopupStatus(boolean status) {
        mSiriusxmUpsellModalStatus = status;
    }

    /**
     * @brief Method to get siriusxm up sell popup status.
     * @return boolean : Status of siriusxm up sell popup.
     */
    public boolean getUpsellPopupStatus() {
        return mSiriusxmUpsellModalStatus;
    }

    /**
     * @brief Method to set siriusxm block explicit popup status.
     * @param status : Status of siriusxm block explicit popup.
     */
    public void setBlockExplicitPopupStatus(boolean status) {
        mBlockExplicitModalStatus = status;
    }

    /**
     * @brief Method to get siriusxm block explicit popup status.
     * @return boolean : Status of siriusxm block explicit popup.
     */
    public boolean getBlockExplicitPopupStatus() {
        return mBlockExplicitModalStatus;
    }

    /**
     * @brief Method to set the home team logo.
     * @param homeLogoUri : Home team logo uri string
     */
    public void setHomeLogoUri(String homeLogoUri) {
        mHomeLogoUri = homeLogoUri;
    }

    /**
     * @brief  Method to get the home logo.
     * @return String : Home team logo uri string.
     */
    public String getHomeLogoUri() {
        return mHomeLogoUri;
    }

    /**
     * @brief Method to set the visitor team logo.
     * @param visitorLogoUri : Visitor team logo uri string
     */
    public void setVisitorLogoUri(String visitorLogoUri) {
        mVisitorLogoUri = visitorLogoUri;
    }

    /**
     * @brief  Method to get the visitor logo.
     * @return String : Visitor team logo uri string.
     */
    public String getVisitorLogoUri() {
        return mVisitorLogoUri;
    }

    /**
     * @brief Method to set siriusxm no data popup status.
     * @param status : Status of siriusxm no data modal popup.
     */
    public void setNoDataModalStatus(boolean status) {
        mSiriusNoDataModalStatus = status;
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    public boolean getNoDataModalStatus() {
        return mSiriusNoDataModalStatus;
    }

    /**
     * @brief Method to set home team channel number.
     * @param homeAudioFeedChannel  : Channel number.
     */
    public void setHomeTeamChannel(long homeAudioFeedChannel) {
        mHomeTeamChannel = homeAudioFeedChannel;
    }

    /**
     * @brief Method to set away team channel number.
     * @param awayAudioFeedChannel  : Channel number.
     */
    public void setAwayTeamChannel(long awayAudioFeedChannel) {
        mAwayTeamChannel = awayAudioFeedChannel;
    }

    /**
     * @brief  Method to get home team channel number.
     * @return long : Channel number.
     */
    public long getHomeTeamChannel() {
        return mHomeTeamChannel;
    }

    /**
     * @brief  Method to get away team channel number.
     * @return long : Channel number.
     */
    public long getAwayTeamChannel() {
        return mAwayTeamChannel;
    }

    /**
     * @brief Method to set the preset fallback status.
     * @param presetFallbackStatus : Status of the preset fallback.
     */
    public void setPresetFallbackStatus(boolean presetFallbackStatus) {
        mPresetFallbackStatus = presetFallbackStatus;
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        return mPresetFallbackStatus;
    }

    /**
     * @brief Method to set antenna status.
     * @param  antennaState : Antenna status-ie:true or false.
     */
    public void setAntennaState(boolean antennaState) {
        mAntennaState = antennaState;
    }

    /**
     * @brief Method to get antenna status.
     * @return boolean : Antenna status-ie:true or false.
     */
    public boolean getAntennaState() {
        return mAntennaState;
    }

    /**
     * @brief Method to set audio status.
     * @param  audioState : Audio status-ie:true or false.
     */
    public void setAudioState(boolean audioState) {
        mAudioState = audioState;
    }

    /**
     * @brief Method to get audio status.
     * @return boolean : Audio status-ie:true or false.
     */
    public boolean getAudioState() {
        return mAudioState;
    }


    /**
     * @brief Method to set sports alert list size.
     * @param size : Size of alert list.
     */
    public void setCurrentSportsAlertListSize(int size) {
        mSportAlertListSize = size;
    }

    /**
     * @brief Method to get current sports alert list size.
     * @return int : Size of alert list.
     */
    public int getCurrentSportsAlertListSize() {
        return mSportAlertListSize;
    }

    /**
     * @brief  Method to set the service state.
     * @return int : Service state ie,connected or discconnected.
     */
    public int getServiceState() {
        return mServiceState;
    }

    /**
     * @brief Method to set the service state.
     * @param serviceState : State of the service.
     */
    public void setServiceState(int serviceState) {
        mServiceState = serviceState;
    }

    /**
     * @brief Method to set the subscription status.
     * @param subscriptionStatus : Subscribed status.
     */
    public void setSubscriptionStatus(int subscriptionStatus) {
        mSubscriptionStatus = subscriptionStatus;
    }

    /**
     * @brief  Method to get the subscription status.
     * @return Subscription status of the user.
     */
    public int getSubscriptionStatus() {
        return mSubscriptionStatus;
    }

    /**
     * @brief Method to set current playing channel index.
     * @param channelIndex : Channel index of current playing channel.
     */
    public void setCurrentChannelIndex(int channelIndex) {
        mChannelIndex = channelIndex;
    }

    /**
     * @brief  Method to get current playing channel index.
     * @return int : Channel index to be returned.
     */
    public int getCurrentChannelIndex() {
        return mChannelIndex;
    }

    /**
     * @brief  Method to get notification id from guid.
     * @param  guId : Sxm notification guid.
     * @return int  : Notification center notification id.
     */
    public int getNotificationId(String guId) {
        return mNotificationList.getOrDefault(guId, SiriusxmConstants.INVALID_VALUE);
    }

    /**
     * @brief  Method to get all notification id list.
     * @return List  : List of notification id.
     */
    public Map<String, Integer> getAllNotificationIdList() {
        return mNotificationList;
    }

    /**
     * @brief Method to get add notification id and guid to list.
     * @param guId : Sxm notification guid.
     * @param notificationId  : Notification center notification id.
     */
    public void addNotificationListItem(String guId, int notificationId) {
        mNotificationList.put(guId, notificationId);
    }

    /**
     * @brief Method to remove item from the notification id list.
     * @param guId : Sxm notification guid.
     */
    public void removeNotificationItem(String guId) {
        mNotificationList.remove(guId);
    }

    /**
     * @brief Method to remove all items from the notification id list.
     */
    public void removeAllNotification() {
        mNotificationList.clear();
    }

    /**
     * @brief  Method to get previous media source.
     * @return int : current source.
     */
    public int getPreviousMediaSource() {
        return mPreviousMediaSource;
    }

    /**
     * @brief Method to set previous media source.
     * @param source : previous source.
     */
    public void setPreviousMediaSource(int source) {
        mPreviousMediaSource = source;
    }

    /**
     * @brief  Method to get currently playing channel availability.
     * @return boolean : Channel availability status.
     */
    public boolean getCurrentChannelAvailability() {
        return mIsCurrentChannelAvailable;
    }

    /**
     * @brief Method to set currently playing channel availability.
     * @param availability : Channel availability status.
     */
    public void setCurrentChannelAvailability(boolean availability) {
        mIsCurrentChannelAvailable = availability;
    }

    /**
     * @brief Method to clear browse HMI data.
     */
    public void clearBrowseHmiData() {
        mSuperCategoryName = null;
        mSuperCategoryInfoList.clear();
        mSportsLiveCategoryInfoList.clear();
        mCategoryList.clear();
    }

    /**
     * @brief Method to get sxm background.
     * @param sxmBackGround : Bitmap image of sxm category background.
     */
    public void setSxmBackGround(Bitmap sxmBackGround) {
        mSxmBackGround = sxmBackGround;
    }

    /**
     * @brief  Method to set sxm background.
     * @return Bitmap : Bitmap image.
     */
    public Bitmap getSxmBackGround() {
        return mSxmBackGround;
    }

    /**
     * @brief :Method to increment counter.
     */
    public void incrementCounter() {
        if (mPopUpCounter == Integer.MAX_VALUE) {
            mPopUpCounter = MediaConstants.CONST_ZERO;
        } else {
            mPopUpCounter++;
        }
    }

    /**
     * @brief Method to get the counter.
     * @return int : Counter length.
     */
    public int getCounter() {
        return mPopUpCounter;
    }
}