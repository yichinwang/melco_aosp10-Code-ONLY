/**
 * @file        MediaServiceInterface.java
 * @brief       Interface for HMI to Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_TRUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @brief Interface for HMI to Service API calls.
 */
public class MediaServiceInterface extends IMediaServiceInterface.Stub {

    /**
     * Member variable for keeping the instance of MediaServiceManager.
     */
    private final MediaServiceManager mMediaServiceManager =
            MediaServiceManager.getMediaServiceManager();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get context
     */
    MediaServiceInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method for getting media service ready status
     * @return boolean: service ready status
     */
    @Override
    public boolean isMediaServiceReady() throws RemoteException {
        TraceLog.entryLog();
        boolean status = mMediaServiceManager.isMediaServiceReady();
        TraceLog.log(TAG, "isMediaServiceReady : " + status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_READY, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This function is for switching current source to other,
     *        like RADIO_FM, USB, BTA, AUX
     * @param newSource : Required source
     */
    @Override
    public void switchSource(int newSource) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(TAG, "switchSource: " + newSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SWITCH_SOURCE, newSource);
        if (isMediaServiceReady()) {
            mMediaServiceManager.switchSource(newSource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to play song from USB
     */
    @Override
    public void play() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.play();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to pause current song
     */
    @Override
    public void pause() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.pause();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get current source,
     *        like RADIO_FM, USB, BTA, AUX
     * @return int : current source ID
     */
    @Override
    public int getCurrentSource() throws RemoteException {
        TraceLog.entryLog();
        int currentSource = Constants.SourceType.NONE;
        if (isMediaServiceReady()) {
            currentSource = mMediaServiceManager.getCurrentSource();
        }
        TraceLog.log(TAG, "getCurrentSource: " + currentSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_CUR_SOURCE, currentSource);
        TraceLog.exitLog();
        return currentSource;
    }

    /**
     * @brief Function to get current play status
     * @return boolean : Current play status
     */
    @Override
    public boolean getCurrentPlayStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean playStatus = false;
        if (isMediaServiceReady()) {
            playStatus = mMediaServiceManager.getPlayStatus();
        }
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Function to get bt browse list completion status.
     * @return boolean : browse list completion status
     */
    @Override
    public boolean getBtBrowseListCompletionStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean btBrowseListCompletionStatus = false;
        if (isMediaServiceReady()) {
            btBrowseListCompletionStatus = mMediaServiceManager.getBtBrowseListCompletionStatus();
        }
        TraceLog.exitLog();
        return btBrowseListCompletionStatus;
    }

    /**
     * @brief Function to get device connection status
     * @param sourceId : source ID
     * @return int : Current connection status of this device
     */
    @Override
    public int getConnectionStatus(int sourceId) throws RemoteException {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;
        if (isMediaServiceReady()) {
            connectionStatus = mMediaServiceManager.getConnectionStatus(sourceId);
        }
        TraceLog.log(TAG, "connectionStatus " + connectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_CONN_STATUS, connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Function to get device availability status
     * @param sourceId : source ID
     * @return int : Current availability status of this device
     */
    @Override
    public int getAvailabilityStatus(int sourceId) throws RemoteException {
        TraceLog.entryLog();
        int availabilityStatus = Constants.AvailabilityStatus.NOT_AVAILABLE;
        if (isMediaServiceReady()) {
            availabilityStatus = mMediaServiceManager.getAvailabilityStatus(sourceId);
        }
        TraceLog.log(TAG, "availabilityStatus " + availabilityStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_AVAIL_STATUS, availabilityStatus);
        TraceLog.exitLog();
        return availabilityStatus;
    }

    /**
     * @brief Function to get current playing track info.
     * @return TrackInfo : Current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() throws RemoteException {
        TraceLog.entryLog();
        TrackInfo trackInfo = null;
        if (isMediaServiceReady()) {
            trackInfo = mMediaServiceManager.getCurrentTrackInfo();
        }
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to get favorites from database
     * @return int[] : Array of source IDs of favorite sources
     */
    @Override
    public int[] getFavoriteSources() throws RemoteException {
        TraceLog.entryLog();
        int[] favoriteSources = mMediaServiceManager.getFavoriteSources(CONST_TRUE);
        TraceLog.log(Log.INFO, TAG,
                "getFavoriteSources FavList  : " + Arrays.toString(favoriteSources));
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_GET_FAV_SOURCES, Arrays.toString(favoriteSources));
        TraceLog.exitLog();
        return favoriteSources;
    }

    /**
     * @brief Function to set favorites to database
     * @param favorites :  Array of source IDs of favorite sources
     */
    @Override
    public void setFavoriteSources(int[] favorites) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "setFavoriteSources FavList  : " + Arrays.toString(favorites));
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SET_FAV_SOURCES, Arrays.toString(favorites));
        mMediaServiceManager.setFavoriteSources(favorites);
        TraceLog.exitLog();

    }

    /**
     * @brief Function to get sources from database
     * @return int[] : Array of source IDs of home screen sources
     */
    @Override
    public int[] getSourceItems() throws RemoteException {
        TraceLog.entryLog();
        int[] sourceItems = mMediaServiceManager.getSourceItems(CONST_TRUE);
        TraceLog.log(Log.INFO, TAG,
                "getSourceItems sourceItems  : " + Arrays.toString(sourceItems));
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_GET_SOURCE_ITEMS, Arrays.toString(sourceItems));
        TraceLog.exitLog();
        return sourceItems;
    }

    /**
     * @brief Function to set home screen sources to database
     * @param sourceItems :  Array of source IDs of home screen sources
     */
    @Override
    public void setSourceItems(int[] sourceItems) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "setSourceItems sourceItems  : " + Arrays.toString(sourceItems));
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SET_SOURCE_ITEMS, Arrays.toString(sourceItems));
        mMediaServiceManager.setSourceItems(sourceItems);
        TraceLog.exitLog();


    }

    /**
     * @brief Function to get shuffle status
     * @return int : Shuffle status
     */
    @Override
    public int getShuffleStatus() throws RemoteException {
        TraceLog.entryLog();
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        if (isMediaServiceReady()) {
            shuffleStatus = mMediaServiceManager.getShuffleStatus();
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.setShuffleStatus(shuffleStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() throws RemoteException {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        if (isMediaServiceReady()) {
            repeatStatus = mMediaServiceManager.getRepeatStatus();
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.setRepeatStatus(repeatStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : indexing status object
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() throws RemoteException {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatus = null;
        if (isMediaServiceReady()) {
            indexingStatus = mMediaServiceManager.getIndexingStatus();
        }
        TraceLog.exitLog();
        return indexingStatus;
    }

    /**
     * @brief This function is to get initialization data for HMI
     * @return MediaInitData : media initialization data
     */
    @Override
    public MediaInitData getMediaInitData() throws RemoteException {
        TraceLog.entryLog();
        MediaInitData mediaInitData = null;
        if (isMediaServiceReady()) {
            mediaInitData = mMediaServiceManager.getMediaInitData();
        }
        TraceLog.exitLog();
        return mediaInitData;
    }

    /**
     * @brief Function to get category list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of the category list
     * @throws RemoteException : remote exception
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) throws RemoteException {
        TraceLog.entryLog();
        int size = DEFAULT_INT_VALUE_ZERO;
        if (isMediaServiceReady()) {
            size = mMediaServiceManager.getCategoryListSize(browseContext);
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief This function is to get the folder list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of the folder list
     * @throws RemoteException : remote exception
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) throws RemoteException {
        TraceLog.entryLog();
        int size = DEFAULT_INT_VALUE_ZERO;
        if (isMediaServiceReady()) {
            size = mMediaServiceManager.getFolderListSize(browseContext);
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief This function is to get the current track list size
     * @return int : Size of the current track list
     * @throws RemoteException : remote exception
     */
    @Override
    public int getCurrentTrackListSize() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceManager.getCurrentTrackListSize();
    }

    /**
     * @brief Function is to get category list item
     * @param browseFilter : Filter for browse list
     * @throws RemoteException : remote exception
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.getCategoryListItems(browseFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function gets folder list to HMI
     * @param browseFilter : Filter for browse list
     * @throws RemoteException : remote exception
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.getFolderItems(browseFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function gets current track list to HMI
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     * @throws RemoteException : remote exception
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) throws RemoteException {
        TraceLog.entryLog();
        try {
            mMediaServiceManager.getCurrentTrackListItems(startIndex, count);
        } catch (IllegalArgumentException e) {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_INTERFACE_GET_CURR_TRACK_ILLEGAL_EXC,
                    "IllegalArgumentException Exception" + e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is to play browse context song
     * @param browseContext : Object containing detail of selected browse item
     * @throws RemoteException : remote exception
     */
    @Override
    public void playUsingContext(BrowseContext browseContext) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.playUsingContext(browseContext);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to start Or Stop Search
     * @param categoryType : category Type
     * @param searchStatus : search Status
     * @param searchData : search data
     * @throws RemoteException : remote exception
     */
    @Override
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.startOrStopSearch(categoryType, searchStatus, searchData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get searched list items
     * @param searchString : Keyword for search
     * @param categoryType : category type value
     * @return int : item size
     * @throws RemoteException : remote exception
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) throws RemoteException {
        TraceLog.entryLog();
        int size = DEFAULT_INT_VALUE_ZERO;
        if (isMediaServiceReady()) {
            size = mMediaServiceManager.getSearchItemSize(searchString, categoryType);
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Function to get Search Character Candidates
     * @return String : Search Character Candidates
     * @throws RemoteException : remote exception
     */
    @Override
    public String getSearchCharacterCandidates() throws RemoteException {
        TraceLog.entryLog();
        String value = null;
        if (isMediaServiceReady()) {
            value = mMediaServiceManager.getSearchCharacterCandidates();
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     * @throws RemoteException : remote exception
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() throws RemoteException {
        TraceLog.entryLog();
        List<AbcSectionIndex> value = null;
        if (isMediaServiceReady()) {
            value = mMediaServiceManager.getAbcIndexTable();
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Function which informs service the browse has exited
     * @throws RemoteException : remote exception
     */
    @Override
    public void exitBrowse() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.exitBrowse();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the list has exited
     * @throws RemoteException : remote exception
     */
    @Override
    public void exitList() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.exitList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method request to play confirmation tone based on the tone type.
     * @param toneType : Type of confirmation tone to be played(0,1 or 2).
     * @exception  RemoteException : remote exception
     */
    @Override
    public void playConfirmationTone(int toneType) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.playConfirmationTone(toneType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which provides seek info from HMI
     * @param seekInfo : Seek info from HMI
     */
    @Override
    public void seekMedia(SeekInfo seekInfo) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.seek(seekInfo);
        }
    }

    /**
     * @brief Function to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() throws RemoteException {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = null;
        if (isMediaServiceReady()) {
            sourceStateInfo = mMediaServiceManager.getSourceStateInfo();
        }
        if (sourceStateInfo == null) {
            sourceStateInfo = new SourceStateInfo(Constants.SourceType.RADIO_FM);
        }
        TraceLog.exitLog();
        return sourceStateInfo;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() throws RemoteException {
        TraceLog.entryLog();
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (isMediaServiceReady()) {
            errorStatus = mMediaServiceManager.getErrorStatus();
        }
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Function to skip current song to next or previous.
     * @param direction : skip direction
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.skip(direction, skipCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : required seek time
     */
    @Override
    public void jumpToPosition(int seekTime) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(TAG, "jumpToPosition: " + seekTime);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_JUMP_TO_POS, seekTime);
        if (isMediaServiceReady()) {
            mMediaServiceManager.jumpToPosition(seekTime);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    @Override
    public String getCurrentAlbumArt() throws RemoteException {
        TraceLog.entryLog();
        String albumArt = null;
        if (isMediaServiceReady()) {
            albumArt = mMediaServiceManager.getCurrentAlbumArt();
        }
        TraceLog.exitLog();
        return albumArt;
    }

    /**
     * @brief Function to get msp logo path
     * @return String : Msp logo path
     */
    @Override
    public String getCurrentMspLogo() throws RemoteException {
        TraceLog.entryLog();
        String mspLogo = null;
        if (isMediaServiceReady()) {
            mspLogo = mMediaServiceManager.getCurrentMspLogo();
        }
        TraceLog.exitLog();
        return mspLogo;
    }

    /**
     * @brief This method returns the current state of Driver Distraction.
     * @param judgementType : Driver distraction judgement type.
     * @return int : judgement state
     */
    @Override
    public int getJudgementState(int judgementType) throws RemoteException {
        TraceLog.entryLog();
        int state = Constants.JudgmentState.NOT_RESTRICTED;
        if (isMediaServiceReady()) {
            state = mMediaServiceManager.getJudgementState(judgementType);
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief This method returns the vehicle configurations
     * @return VehicleConfig : vehicle configuration
     */
    @Override
    public VehicleConfig getVehicleConfiguration() throws RemoteException {
        TraceLog.entryLog();
        VehicleConfig config = null;
        if (isMediaServiceReady()) {
            config = mMediaServiceManager.getVehicleConfiguration();
        }
        if (config == null) {
            config = new VehicleConfig();
        }
        TraceLog.exitLog();
        return config;
    }

    /**
     * @brief Method to get available shortcuts from table.
     * @return added shortcuts from the table.
     */
    @Override
    public List<ShortcutData> getShortcuts() throws RemoteException {
        TraceLog.entryLog();
        List<ShortcutData> shortcutDataList = null;
        shortcutDataList = mMediaServiceManager.getShortcuts();
        if (shortcutDataList == null) {
            shortcutDataList = new ArrayList<>();
        }
        TraceLog.exitLog();
        return shortcutDataList;
    }

    /**
     * @brief Method to add new shortcut to the table.
     * @param shortcutId : shortcutId.
     * @param shortcutType : shortcut type.
     * @param widgetSize : widgetSize.
     */
    @Override
    public void addShortcutId(String shortcutId, int shortcutType, String widgetSize) throws RemoteException {
        TraceLog.entryLog();
        mMediaServiceManager.addShortcutId(shortcutId, shortcutType, widgetSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove shortcut from shortcut data table.
     * @param shortcutId : shortcut id.
     */
    @Override
    public void removeShortcut(String shortcutId) throws RemoteException {
        TraceLog.entryLog();
        mMediaServiceManager.removeShortcut(shortcutId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    @Override
    public int getRootFolderListSize() {
        return mMediaServiceManager.getRootFolderListSize();
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        mMediaServiceManager.selectRootFolderItem(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) throws RemoteException {
        return mMediaServiceManager.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief Method to get the status of last projection source
     * @param sourceType : source type
     * @return boolean : projection source status
     */
    @Override
    public boolean isProjectionSource(int sourceType) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceManager.isProjectionSource(sourceType);
    }

    /**
     * @brief Function to get projection active status
     * @return boolean : projection active status
     */
    @Override
    public boolean isProjectionSourceActive() throws RemoteException {
        return mMediaServiceManager.isProjectionSourceActive();
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    @Override
    public int getA2dpConnectionStatus(int sourceType) throws RemoteException {
        return MediaCommonData.getMediaCommonData().getIpodA2dpConnectionStatus(sourceType);
    }

    /**
     * @brief Method to show projection for device mirroring screen.
     */
    @Override
    public void showProjection()throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SHOW_PROJECTION);
        if (isMediaServiceReady()) {
            mMediaServiceManager.showProjection();
            int projectionType = mMediaServiceManager.getActiveProjectionDeviceType();
            int activeAudioSource = MediaCommonData.getMediaCommonData().getCurrentActiveAudioSourceId();
            TraceLog.log(Log.INFO, TAG, "AudioSourceType : " + activeAudioSource
                    + " ProjectionType = " + projectionType);

            if ((projectionType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || projectionType == Constants.DeviceType.PROJECTION_WIRED_CP)
                    && (activeAudioSource != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA)) {
                TraceLog.log(Log.INFO, TAG, "Invoking hidPlay()");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SHOW_PROJECTION_HIDPLAY);
                mMediaServiceManager.hidPlay();
            } else if ((projectionType == Constants.DeviceType.PROJECTION_WIRELESS_AA
                    || projectionType == Constants.DeviceType.PROJECTION_WIRED_AA)
                    && (activeAudioSource != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA)) {
                TraceLog.log(Log.INFO, TAG, "Invoking play()");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SHOW_PROJECTION_PLAY);
                mMediaServiceManager.playAndroidAudio();
            } else {
                TraceLog.log(Log.INFO, TAG, "projection type is Other than AA" + projectionType);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mediaService is not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the top activityName.
     */
    @Override
    public int getTopActivityName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceManager.getTopActivityName();
    }

    /**
     * @brief Method to get the recent source list
     * @return integer array of sources
     * @throws RemoteException remote exception
     */
    @Override
    public int[] getRecentSourceList(int screenSize) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceManager.getRecentSourceList(screenSize);
    }

    /**
     * @brief Method to check if phone call is active or not.
     * @return true if phone call is active else false.
     */
    @Override
    public boolean isPhoneCallActive() {
        TraceLog.entryLog();
        boolean isPhoneCallActive =  MediaAudioManager.getInstance().isPhoneCallActive();
        TraceLog.exitLog();
        return isPhoneCallActive;
    }

    /**
     * @brief Method to get emergency call status.
     * @exception RemoteException : Handles RemoteException.
     */
    @Override
    public int getEmergencyCallStatus() throws RemoteException {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mMediaServiceManager != null) {
            emergencyCallStatus = mMediaServiceManager.getEmergencyCallStatus();
        } else {
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus mMediaServiceManager is null");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_GET_EMGNCY_CALL_STATUS, emergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + emergencyCallStatus);
        TraceLog.exitLog();
        return emergencyCallStatus;
    }

    /**
     * @brief Method to call play action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void playPressAction(int pressStatus) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.play(pressStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call pause action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void pausePressAction(int pressStatus) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.pause(pressStatus);
        }
    }

    /**
     * @brief Method to call next skip action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void nextPressAction(int pressStatus) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.next(pressStatus);
        }
    }

    /**
     * @brief Method to call previous skip action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void previousPressAction(int pressStatus) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.previous(pressStatus);
        }
    }

    /**
     * @brief Method to call shuffle action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void shufflePressAction(int shuffleStatus, int pressStatus) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.setShuffleStatus(shuffleStatus, pressStatus);
        }
    }

    /**
     * @brief Method to call repeat action for iPod / Projection
     * @param pressStatus status of key press/release
     */
    @Override
    public void repeatPressAction(int repeatStatus, int pressStatus) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.setRepeatStatus(repeatStatus, pressStatus);
        }
    }

    /**
     * @brief method to get the last attached devicetype in specified Source.
     * @param sourceType : Source Type.
     * @return : connected deviceType.
     */
    @Override
    public int getLastAttachedDeviceType(int sourceType) throws RemoteException {
        int deviceType = Constants.DeviceType.NONE;
        if (isMediaServiceReady()) {
            deviceType = mMediaServiceManager.getLastAttachedDeviceType(sourceType);
        }
        return deviceType;
    }

    /**
     * @brief Method to change to projection source.
     * @param sourceType : source type.
     */
    @Override
    public void changeAudioSource(int sourceType) throws RemoteException {
        if (isMediaServiceReady()) {
            mMediaServiceManager.changeAudioSource(sourceType);
        }
    }

    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : moduleType.
     * @exception RemoteException : Handles remote exception
     */
    @Override
    public void showEmergencyCallActivePopup(int moduleType) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_SHOW_EMERGENCY_CALL_POPUP, moduleType);
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
        if (isMediaServiceReady()) {
            mMediaServiceManager.showEmergencyCallActivePopup(moduleType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     * @exception RemoteException : Handles remote exception
     */
    @Override
    public void forwardRewindSkip(int skipDirection) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_FRW_REW_SKIP);
        if (isMediaServiceReady()) {
            mMediaServiceManager.forwardRewindSkip(skipDirection);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set MediaHmi ready
     */
    @Override
    public void setMediaHmiReady() throws RemoteException {
        TraceLog.entryLog();
        mMediaServiceManager.setMediaHmiReady();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Media hmi live status
     */
    @Override
    public void setMediaHmiAlive() throws RemoteException {
        TraceLog.entryLog();
        mMediaServiceManager.setMediaHmiAlive();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    @Override
    public boolean isBtPairedDeviceAvailable() throws RemoteException {
        TraceLog.entryLog();
        boolean isBtPairedDeviceAvailable = Constants.CONST_FALSE;
        if (mMediaServiceManager != null) {
            isBtPairedDeviceAvailable = mMediaServiceManager.isBtPairedDeviceAvailable();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE,
                    isBtPairedDeviceAvailable);
            TraceLog.log(Log.INFO, TAG, " MedSrvIntf: isBtPairedDeviceAvailable : " + isBtPairedDeviceAvailable);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedSrvIntf: isBtPairedDeviceAvailable mMediaServiceManager is null");
            TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable mMediaServiceManager is null");
        }
        TraceLog.exitLog();
        return isBtPairedDeviceAvailable;
    }

    /**
     * @brief Method to shoe popup
     */
    @Override
    public void showKeysensePopup() throws RemoteException {
        TraceLog.entryLog();
        mMediaServiceManager.showKeysensePopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get keysense mute status
     * @return : keysense mute status
     */
    @Override
    public int getKeySenseMuteStatus() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaServiceManager.getKeySenseMuteStatus();
    }

    /**
     * @brief Method to notify the Alexa getStarted button click
     */
    @Override
    public void getStartedButtonActivated() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.getStartedButtonActivated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the Alexa alexaButtonActivated button click
     */
    @Override
    public void alexaButtonActivated() throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.alexaButtonActivated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check current Alexa auth state
     * @return boolean : isAlexaLinked
     */
    @Override
    public boolean isAlexaLinked() throws RemoteException {
        TraceLog.entryLog();
        boolean isAlexaLinked = Constants.CONST_FALSE;
        if (isMediaServiceReady()) {
            isAlexaLinked = mMediaServiceManager.isAlexaLinked();
        }
        TraceLog.exitLog();
        return isAlexaLinked;
    }

    /**
     * @brief Method to get thumb down state
     * @return boolean : Thumb down state
     */
    @Override
    public boolean getThumbDownState() throws RemoteException {
        TraceLog.entryLog();
        boolean state = false;
        if (isMediaServiceReady()) {
            state = mMediaServiceManager.getThumbDownState();
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method to get thumb up state
     * @return boolean : Thumb up state
     */
    @Override
    public boolean getThumbUpState() throws RemoteException {
        TraceLog.entryLog();
        boolean state = false;
        if (isMediaServiceReady()) {
            state = mMediaServiceManager.getThumbUpState();
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method to get controller list
     * @return ControllerList : Controller list
     */
    @Override
    public ControllerList getControllerList() throws RemoteException {
        TraceLog.entryLog();
        ControllerList controllerList = new ControllerList(new ArrayList<>());
        if (isMediaServiceReady()) {
            controllerList = mMediaServiceManager.getControllerList();
        }
        TraceLog.exitLog();
        return controllerList;
    }

    /**
     * @brief Method for set Alexa thumb down state.
     * @param thumbDownState : thumb down state
     */
    @Override
    public void setThumbDownState(boolean thumbDownState) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.setThumbDownState(thumbDownState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Alexa thumb up state.
     * @param thumbUpState : thumb up state
     */
    @Override
    public void setThumbUpState(boolean thumbUpState) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mMediaServiceManager.setThumbUpState(thumbUpState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to launch device manager
     */
    @Override
    public void launchDeviceManager(String packageName) throws RemoteException {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_LAUNCH_BT,
                    "launchDeviceManager Mediaserviceinterface");
            mMediaServiceManager.launchDeviceManager(packageName);
        }
        TraceLog.exitLog();
    }

}