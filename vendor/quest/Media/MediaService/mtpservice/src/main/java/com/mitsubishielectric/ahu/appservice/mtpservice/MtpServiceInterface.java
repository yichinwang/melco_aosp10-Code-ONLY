/**
 * @file        MtpServiceInterface.java
 * @brief       Interface for Media Service to Mtp Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief  Interface for Media Service to Mtp Service API calls.
 */
public class MtpServiceInterface extends IMtpServiceInterface.Stub {

    /**
     * Member variable for holding instance of MtpServiceManager.
     */
    private final MtpServiceManager mMtpServiceManager = MtpServiceManager.getMtpServiceManager();

    /**
     * @brief Function to get category list size.
     * @param browseContext Browse context
     * @returns int: Number of songs
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext)  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter Browse filter
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMtpServiceManager.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext Browse context
     * @returns int Number of songs.
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getFolderListSize(browseContext);
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter Browse filter
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMtpServiceManager.getFolderItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play track selected from browse list
     * @param itemContext  Browse context
     */
    @Override
    public void playUsingContext(BrowseContext itemContext)  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mMtpServiceManager.playUsingContext(itemContext);
    }

    /**
     * @brief Function to get mtp device status.
     * @return MtpDeviceStatus  Mtp device status.
     */
    @Override
    public MtpDeviceStatus getMtpDeviceStatus(int sourceType, String portId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getMtpDeviceStatus(sourceType, portId);
    }


    /**
     * @brief Function to play track selected from browse list
     * @param keyword  keyword to search.
     * @return int  Size of the search list
     */
    @Override
    public int searchMedia(String keyword) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.searchMedia(keyword);
    }

    /**
     * @brief Function to play media files from MTP
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        mMtpServiceManager.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     * @param isStop : status of stop or normal pause
     */
    @Override
    public void pause(boolean isStop) {
        TraceLog.entryLog();
        mMtpServiceManager.pause(isStop);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    @Override
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        mMtpServiceManager.skip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo)  {
        TraceLog.entryLog();
        mMtpServiceManager.seek(seekInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mMtpServiceManager.setShuffleStatus(shuffleStatus);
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
        return mMtpServiceManager.getRepeatStatus();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus)  {
        TraceLog.entryLog();
        mMtpServiceManager.setRepeatStatus(repeatStatus);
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
        return mMtpServiceManager.getShuffleStatus();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mMtpServiceManager.jumpToPosition(seekTime);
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
        return mMtpServiceManager.getCurrentTrackData();
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     */
    @Override
    public int getConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getConnectionStatus();
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path.
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getCurrentAlbumArt();
    }

    /**
     * @brief Function to get current play status.
     * @return boolean : Current play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getPlayStatus();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getErrorStatus();
    }

    /**
     * @brief Function to notify mtp device connection status.
     * @param status : connection status.
     */
    @Override
    public void mtpDeviceConnectionStatus(boolean status) {
        TraceLog.entryLog();
        mMtpServiceManager.mtpDeviceConnectionStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get search list items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search list size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMtpServiceManager.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief Function to notify source type changed status.
     * @param newSource : new source
     */
    @Override
    public void usbSourceChanged(int newSource, String portId) throws RemoteException {
        mMtpServiceManager.usbSourceChanged(newSource, portId);
        TraceLog.log(Log.INFO, TAG, "usbSourceChanged" + newSource + " portId : " + portId);
    }

    /**
     * @brief Function to get AbcSectionIndex table.
     * @return AbcSectionIndex : AbcSectionIndex table
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() throws RemoteException {
        return mMtpServiceManager.getAbcIndexTable();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() throws RemoteException {
        return mMtpServiceManager.getCurrentTrackListSize();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) throws RemoteException {
        mMtpServiceManager.getCurrentTrackListItems(startIndex, count);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() throws RemoteException {
        return mMtpServiceManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) throws RemoteException {
        return mMtpServiceManager.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    @Override
    public void setUsbPortList(List<String> usbPortList, int sourceType) throws RemoteException {
        mMtpServiceManager.setUsbPortList(usbPortList, sourceType);
    }
}
