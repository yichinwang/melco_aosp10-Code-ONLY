/**
 * @file        IpodServiceInterface.java
 * @brief       Interface for Media Service to Ipod Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Interface for Media Service to Ipod Service API calls.
 */
public class IpodServiceInterface extends IipodServiceInterface.Stub {

    /**
     * Member variable for keeping the instance of IpodServiceManager.
     */
    private final IpodServiceManager mIpodServiceManager =
            IpodServiceManager.getIpodServiceManager();

    /**
     * @brief This method is used to register iapservice with ipod service
     * @param context : Context
     */
    public void registerIpodIapService(Context context) {
        TraceLog.entryLog();
        mIpodServiceManager.registerIpodIapService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to unregister iapservice with ipod service
     */
    public void unregisterIpodIapService() {
        TraceLog.entryLog();
        mIpodServiceManager.unregisterIpodIapService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play API.
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        mIpodServiceManager.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play API.
     */
    @Override
    public void playAction(int pressState) {
        TraceLog.entryLog();
        mIpodServiceManager.play(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod pause API.
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        mIpodServiceManager.pause();
        TraceLog.exitLog();
    }

    @Override
    public void pauseAction(int pressState) throws RemoteException {
        TraceLog.entryLog();
        mIpodServiceManager.pause(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method returns total playable media count.
     * @return int : Size
     */
    @Override
    public int getMediaCount() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getMediaCount();
    }

    /**
     * @brief Method for calling ipod skip API.
     * @param direction : next/previous
     */
    @Override
    public void skip(int direction) {
        TraceLog.entryLog();
        mIpodServiceManager.skip(direction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod jump To Position API.
     * @param seekTime : seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mIpodServiceManager.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod get Shuffle Status API.
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getShuffleStatus();
    }

    /**
     * @brief Method for calling ipod set Shuffle Status API.
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mIpodServiceManager.shuffle(shuffleStatus);
        TraceLog.exitLog();
    }

    @Override
    public void shuffleAction(int shuffleStatus, int pressState) throws RemoteException {
        TraceLog.entryLog();
        mIpodServiceManager.shuffle(shuffleStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod get Repeat Status API.
     * @return int : repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getRepeatStatus();
    }

    /**
     * @brief Gets the ipod play status
     * @return boolean : Play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getPlayStatus();
    }

    /**
     * @brief Method for calling ipod get Current IpodTrackInfo API.
     * @return TrackInfo : Track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getCurrentTrackInfo();
    }

    /**
     * @brief Method to get connection status.
     * @return int : connection status
     */
    @Override
    public int getConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getConnectionStatus();
    }

    /**
     * @brief Method to get the current cover art.
     * @return String : path to album art file
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to get the connected ipod device list
     * @return List<MediaIpodDevice/> : List of ipod device.
     */
    @Override
    public List<MediaIpodDevice> getIpodDeviceList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getIpodDeviceList();
    }

    /**
     * @brief Method for calling ipod set Repeat Status API.
     * @param repeatStatus : repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mIpodServiceManager.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    @Override
    public void repeatAction(int repeatStatus, int pressState) throws RemoteException {
        TraceLog.entryLog();
        mIpodServiceManager.setRepeatStatus(repeatStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the indexing status.
     * @return MediaIndexingStatus : Indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getIndexingStatus();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of browse list
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        return  mIpodServiceManager.getCategoryListSize(browseContext);
    }

    /**
     * @brief Returns the error status
     * @return int : error code
     */
    @Override
    public int getErrorStatus() {
        return mIpodServiceManager.getErrorStatus();
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryList(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mIpodServiceManager.getCategoryList(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek media.
     * @param ipodSeekInfo : seek info
     */
    @Override
    public void seekMedia(SeekInfo ipodSeekInfo) {
        TraceLog.entryLog();
        mIpodServiceManager.seekMedia(ipodSeekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    @Override
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        mIpodServiceManager.forwardRewindSkip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to play browse context song
     * @param browseContext : Object containing detail of selected browse item
     */
    @Override
    public void playCurrentSelection(BrowseContext browseContext) {
        TraceLog.entryLog();
        mIpodServiceManager.playCurrentSelection(browseContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod search Db Record API.
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : count of list.
     */
    @Override
    public int searchDbRecord(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.searchDbRecord(searchString, categoryType);
    }

    /**
     * @brief Method for calling ipod executeStartPlaySequence API.
     * @param ipodDeviceId : ipod device id
     */
    @Override
    public void executeStartPlaySequence(int ipodDeviceId) {
        TraceLog.entryLog();
        mIpodServiceManager.executeStartPlaySequence(ipodDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod executeStopPlaySequence API.
     */
    @Override
    public void executeStopPlaySequence() {
        TraceLog.entryLog();
        mIpodServiceManager.executeStopPlaySequence();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is for selecting an ipodDevice.
     * @param ipodDeviceId : device id
     * @return boolean : status of select call.
     */
    @Override
    public boolean selectIpodSource(int ipodDeviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.selectIpodSource(ipodDeviceId);
    }

    /**
     * @brief Method notifies the exit of browse
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mIpodServiceManager.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the ABC index table.
     * @return List<AbcSectionIndex/> : Abc index table.
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        return mIpodServiceManager.getAbcIndexTable();
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getCurrentTrackListSize();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mIpodServiceManager.getCurrentTrackListItems(startIndex, count);
    }

    /**
     * @brief Method used to notify track changes.
     * @return  MediaMetaData : metadata value
     */
    @Override
    public MediaMetaData getCurrentMetadata() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIpodServiceManager.getCurrentMetadata();
    }

    /**
     * @brief Method request indexing status
     * @param portNo : port information
     * @param requestType : indexing get/set requestType
     */
    @Override
    public void requestIndexingStatus(String portNo, int requestType) throws RemoteException {
        TraceLog.entryLog();
        mIpodServiceManager.requestIndexingStatus(portNo, requestType);
        TraceLog.exitLog();
    }
}