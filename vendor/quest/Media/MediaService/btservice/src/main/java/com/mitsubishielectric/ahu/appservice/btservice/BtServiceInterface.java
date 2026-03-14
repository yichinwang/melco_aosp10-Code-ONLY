/**
 * @file        BtServiceInterface.java
 * @brief       Interface for Media Service to BT Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  Interface for Media Service to BT Service API calls.
 */
public class BtServiceInterface extends IBtServiceInterface.Stub {

    /**
     * Member variable for holding instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager = BtServiceManager.getBtServiceManager();


    /**
     * @brief Method which is used to init BtService callbacks on App restart/Resume
     */
    @Override
    public void initBtServiceCallBacks() {
        TraceLog.entryLog();
        mBtServiceManager.initBtServiceCallBacks();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : moduleType
     */
    @Override
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        mBtServiceManager.showEmergencyCallActivePopup(moduleType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get emergency call status.
     * @exception RemoteException : Handles RemoteException.
     */
    @Override
    public int getEmergencyCallStatus() throws RemoteException {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mBtServiceManager != null) {
            emergencyCallStatus = mBtServiceManager.getEmergencyCallStatus();
        }
        TraceLog.exitLog();
        return emergencyCallStatus;
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @returns int: Number of songs.
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mBtServiceManager.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        mBtServiceManager.getCurrentTrackListItems(startIndex, count);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : item size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Function to play track selected from browse list
     * @param itemContext : Browse context
     */
    @Override
    public void playUsingContext(BrowseContext itemContext)  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mBtServiceManager.playUsingContext(itemContext);
    }

    /**
     * @brief Function to get BT device status.
     * @return BtDeviceStatus : BT device status.
     */
    @Override
    public BtDeviceStatus getBtDeviceStatus()  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getBtDeviceStatus();
    }

    /**
     * @brief Function to play media files from BT
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        mBtServiceManager.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        mBtServiceManager.pause();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    @Override
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        mBtServiceManager.skip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo)  {
        TraceLog.entryLog();
        mBtServiceManager.seek(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mBtServiceManager.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getRepeatStatus();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus)  {
        TraceLog.entryLog();
        mBtServiceManager.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getShuffleStatus();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mBtServiceManager.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getCurrentTrackData();
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     */
    @Override
    public int getConnectionStatus() throws RemoteException {
        TraceLog.entryLog();
        int connectionStatus = mBtServiceManager.getConnectionStatus();
        if (connectionStatus == Constants.INVALID_VALUE) {
            connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path.
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getCurrentAlbumArt();
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getIndexingStatus();
    }

    /**
     * @brief Function to get current play status.
     * @return boolean : Current play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getPlayStatus();
    }

    /**
     * @brief Method returns the current playback stop status.
     * @return boolean : playback stop status.
     */
    @Override
    public boolean getPlaybackStopStatus() {
        return mBtServiceManager.getPlaybackStopStatus();
    }

    /**
     * @brief Function to get bt browse list completion status.
     * @return boolean : browse list completion status
     */
    @Override
    public boolean getBtBrowseListCompletionStatus() {
        return mBtServiceManager.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.getErrorStatus();
    }

    /**
     * @brief Function which informs service the list has exited
     * @throws RemoteException : remote exception
     */
    @Override
    public void exitList() throws RemoteException {
        TraceLog.entryLog();
        mBtServiceManager.exitList();
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    @Override
    public void exitBrowse() {
        mBtServiceManager.exitBrowse();
    }

    /**
     * @breif Function which informs service that bt service ready.
     * @return boolean : service ready status.
     */
    @Override
    public boolean isBtServiceReady() {
        return mBtServiceManager.isBtServiceReady();
    }

    /**
     * @brief function to forcestop Sources.
     */
    @Override
    public void forceStopService() {
        TraceLog.entryLog();
        mBtServiceManager.forceStopService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    @Override
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceManager.isBtPairedDeviceAvailable();
    }

    /**
     * @brief function to launch devicemanager.
     */
    @Override
    public void launchDeviceManager(String packagename) throws RemoteException {
        TraceLog.entryLog();
        mBtServiceManager.launchDeviceManager(packagename);
        TraceLog.exitLog();
    }

}
