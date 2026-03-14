/**
 * @file        MtpServiceManager.java
 * @brief       Media Service manager is common gateway between all
 *              mtp sources and Mtp Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief MTP Service Manager class contains the implementations for the mtp media functionalities
 */
public class MtpServiceManager {

    /**
     * Member variable for keeping the instance of MtpServiceManager
     */
    private static final MtpServiceManager MTP_SERVICE_MANAGER = new MtpServiceManager();

    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<IMtpServiceListener> mMtpServiceCallback =
            new RemoteCallbackList<>();

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the instance of IMtpServiceNotification
     */
    private IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping the instance of MtpServiceHandler
     */
    private MtpServiceHandler mMtpServiceHandler;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the instance of MtpPlayer
     */
    private MtpPlayer mMtpPlayer;

    /**
     * Member variable for keeping the instance of MtpBrowse
     */
    private MtpBrowse mMtpBrowse;

    /**
     * Member variable for keeping the instance of MtpDeviceManager
     */
    private MtpDeviceManager mMtpDeviceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient = MtpServiceClient.getInstance();

    /**
     * @brief private constructor for initialization.
     */
    private MtpServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mMtpServiceHandler = new MtpServiceHandler(this);
        mMtpServiceNotification = new MtpServiceNotification(mMtpServiceHandler);
        mMtpPlayer = new MtpPlayer(mMtpServiceNotification);
        mMtpBrowse = new MtpBrowse(mMtpServiceNotification);
        mMtpDeviceManager = new MtpDeviceManager(mMtpServiceNotification);
        mMtpServiceClient.initMtpServiceNotification(mMtpServiceNotification);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for singleton class
     * @return MtpServiceManager : Class object
     */
    public static MtpServiceManager getMtpServiceManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MTP_SERVICE_MANAGER;
    }

    /**
     * @brief Method for initialization.
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mMtpServiceClient.connectToMtpMediaBrowserService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Register the client objects to notify mtp  related events from player
     * @param mtpServiceListener : HMI AIDL object
     */
    public void registerAsyncConnection(IMtpServiceListener mtpServiceListener) {
        TraceLog.entryLog();
        mMtpServiceCallback.register(mtpServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Unregister the registered client objects to notify mtp related events from player
     * @param mtpServiceListener : HMI AIDL object
     */
    public void unRegisterAsyncConnection(IMtpServiceListener mtpServiceListener) {
        TraceLog.entryLog();
        if (mtpServiceListener != null) {
            mMtpServiceCallback.unregister(mtpServiceListener);
        } else {
            mMtpServiceCallback.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    protected int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mMtpServiceCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    protected void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mMtpServiceCallback.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns Media Service callback list
     * @return RemoteCallbackList : RemoteCallbackList callback list of AIDL subscribers
     */
    protected RemoteCallbackList<IMtpServiceListener> getCallbackList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceCallback;
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext Browse context
     * @returns int Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpBrowse.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter Browse filter
     */
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMtpBrowse.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext Browse context
     * @returns int Number of songs.
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpBrowse.getFolderListSize(browseContext);
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter Browse filter
     */
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMtpBrowse.getFolderItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play browse item.
     * @param itemContext : Browse context.
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mMtpPlayer.playUsingContext(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief This Function is Called when a connection to the Service has been established.
     */
    public void connected() {
        TraceLog.entryLog();
        boolean isInitPlayer = mMtpPlayer.initPlayer();
        TraceLog.log(Log.INFO, TAG, "MtpService connected:isInitPlayer" + isInitPlayer);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from MTP
     */
    public void play() {
        TraceLog.entryLog();
        mMtpPlayer.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     * @param isStop : status of stop or normal pause
     */
    public void pause(boolean isStop) {
        TraceLog.entryLog();
        mMtpPlayer.pause(isStop);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        mMtpPlayer.skip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        mMtpPlayer.seek(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mMtpPlayer.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.getRepeatStatus();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mMtpPlayer.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.getShuffleStatus();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mMtpPlayer.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.getCurrentTrackData();
    }

    /**
     * @brief API to get Mtp device status.
     * @return MtpDeviceStatus : Mtp device status.
     */
    public MtpDeviceStatus getMtpDeviceStatus(int sourceType, String portId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpDeviceManager.getMtpDeviceStatus(sourceType, portId);
    }

    /**
     * @brief API to get size of search list.
     * @param keyword : Search keyword
     * @return int : Size of search list
     */
    public int searchMedia(String keyword) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpBrowse.searchMedia(keyword);
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.getPlayStatus();
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpDeviceManager.getConnectionStatus();
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.readAlbumArt();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpPlayer.getErrorStatus();
    }

    /**
     * @brief This method will invoked when the service is being stopped or killed.
     */
    public void onDestroy() {
        TraceLog.entryLog();
        mMtpBrowse.deInitBrowserService();
        mMtpDeviceManager.deInitDeviceService();
        mMtpServiceClient.unRegisterMediaService();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set mtp device connection status.
     * @param status : connection status
     */
    public void mtpDeviceConnectionStatus(boolean status) {
        TraceLog.entryLog();
        mMtpDeviceManager.mtpDeviceConnectionStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get search list items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search list size
     */
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpBrowse.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Function to notify source type changed status.
     * @param newSource : new source
     */
    public void usbSourceChanged(int newSource, String  portId) {
        mMtpDeviceManager.usbSourceChanged(newSource, portId);
        TraceLog.log(Log.INFO, TAG, "usbSourceChanged" + newSource + "portId" + portId);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MGR_USB_SRC_CHNGD, newSource);
        mLogUtility.info(MtpServiceLogIds.MTP_SRV_MGR_USB_SRC_CHNGD_PORT_ID, portId);
    }

    /**
     * @brief Function to get AbcSectionIndex table.
     * @return AbcSectionIndex : AbcSectionIndex table
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        return mMtpBrowse.getAbcIndexTable();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        return mMtpBrowse.getCurrentTrackListSize();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        mMtpBrowse.getCurrentTrackListItems(startIndex, count);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        return mMtpBrowse.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        return mMtpBrowse.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    public void setUsbPortList(List<String> usbPortList, int sourceType) {
        mMtpDeviceManager.setUsbPortList(usbPortList, sourceType);
    }

    /**
     * @brief Method for init MediaConnectionManager.
     */
    public void initMediaCmsConnectionManager() {
        TraceLog.entryLog();
        mMtpServiceClient.initMediaCmsConnectionManager();
        TraceLog.exitLog();
    }
}
