/**
 * @file        MtpInterface.java
 * @brief       This file contains the implementation of MtpInterface.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import android.content.Context;
import android.content.Intent;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Class for Mtp service to Media service Api calls.
 */
public class MtpInterface {

    /**
     * Member variable for keeping the instance of IMtpServiceInterface.
     */
    private IMtpServiceInterface mIMtpServiceInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief MtpInterface constructor.
     */
    public MtpInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize MtpInterface.
     */
    public void initializeMtpInterface(IMtpServiceInterface mtpServiceInterface) {
        mIMtpServiceInterface = mtpServiceInterface;
    }

    /**
     * @brief Method for starting mtp service.
     * @param context : Context
     * @param intent : Intent
     */
    public void startService(Context context, Intent intent) {
        TraceLog.entryLog();
        Context contextInstance = context;
        contextInstance.startService(intent);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext Browse context
     * @returns int: Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int categoryListsize = 0;
        if (mIMtpServiceInterface != null) {
            try {
                categoryListsize = mIMtpServiceInterface.getCategoryListSize(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_SIZE_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCategoryListSize mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return categoryListsize;
    }

    /**
     * @brief Method for starting mtp service.
     * @param browseFilter : Browse Filter
     */
    public void getCategoryListItems(BrowseFilter browseFilter)  {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.getCategoryListItems(browseFilter);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCategoryListItems mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int folderListSize = 0;
        if (mIMtpServiceInterface != null) {
            try {
                folderListSize = mIMtpServiceInterface.getFolderListSize(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getFolderListSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_FOLDER_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getFolderListSize mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return folderListSize;
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : browse Filter
     */
    public void getFolderItems(BrowseFilter browseFilter)  {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.getFolderItems(browseFilter);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getFolderItems RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getFolderItems mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play track selected from browse list
     * @param itemContext : Browse context
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.playUsingContext(itemContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("playUsingContext RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_PLAY_USING_CNTXT_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface playUsingContext mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from MTP
     */
    public void play() {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.play();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("play RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_PLAY_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface play mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    public void pause(boolean isStop) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.pause(isStop);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("pause RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_PAUSE_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpInterface pause mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.skip(skipDirection);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("skip RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_SKIP_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpInterface skip mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.seek(seekInfo);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("seek RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_SEEK_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpInterface seek mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        if (mIMtpServiceInterface != null) {
            try {
                repeatStatus = mIMtpServiceInterface.getRepeatStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getRepeatStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_REPEAT_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getRepeatStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus)  {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.setRepeatStatus(repeatStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setRepeatStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_SET_REPEAT_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface setRepeatStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        if (mIMtpServiceInterface != null) {
            try {
                shuffleStatus = mIMtpServiceInterface.getShuffleStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getShuffleStatus RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getShuffleStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.setShuffleStatus(shuffleStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setShuffleStatus RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface setShuffleStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.jumpToPosition(seekTime);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("jumpToPosition RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpInterface jumpToPosition mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo trackInfo = null;
        if (mIMtpServiceInterface != null) {
            try {
                trackInfo = mIMtpServiceInterface.getCurrentTrackInfo();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackInfo RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CRNT_TRK_INFO_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCurrentTrackInfo mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to get connected mtp details.
     * @return MtpDeviceStatus : Mtp device status.
     */
    public MtpDeviceStatus getMtpDeviceStatus(int sourceType, String portId) {
        TraceLog.entryLog();
        MtpDeviceStatus mtpDeviceStatus = null;
        if (mIMtpServiceInterface != null) {
            try {
                mtpDeviceStatus = mIMtpServiceInterface.getMtpDeviceStatus(sourceType, portId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getMtpDeviceStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_MTP_DEV_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getMtpDeviceStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return mtpDeviceStatus;
    }

    /**
     * @brief Function to get size of search list.
     * @param keyword : Search keyword
     * @return int : Size of search list
     */
    public int searchMedia(String keyword) {
        TraceLog.entryLog();
        int searchListSize = 0;
        if (mIMtpServiceInterface != null) {
            try {
                searchListSize = mIMtpServiceInterface.searchMedia(keyword);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("searchMedia RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_SEARCH_MEDIA_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpInterface searchMedia mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return searchListSize;
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (mIMtpServiceInterface != null) {
            try {
                connectionStatus = mIMtpServiceInterface.getConnectionStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getConnectionStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CONN_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getConnectionStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    public String getCurrentAlbumArt()  {
        TraceLog.entryLog();
        String currentAlbumArt = null;
        if (mIMtpServiceInterface != null) {
            try {
                currentAlbumArt = mIMtpServiceInterface.getCurrentAlbumArt();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentAlbumArt RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CRNT_ALBUM_ART_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCurrentAlbumArt mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return currentAlbumArt;
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        boolean playStatus = false;
        if (mIMtpServiceInterface != null) {
            try {
                playStatus = mIMtpServiceInterface.getPlayStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getPlayStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_PL_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getPlayStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus()  {
        TraceLog.entryLog();
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (mIMtpServiceInterface != null) {
            try {
                errorStatus = mIMtpServiceInterface.getErrorStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getErrorStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_ERR_STATUS_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getErrorStatus mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Function to set mtp device connection status.
     * @param status : connection status.
     */
    public void mtpDeviceConnectionStatus(boolean status) {
        TraceLog.entryLog();
        try {
            mIMtpServiceInterface.mtpDeviceConnectionStatus(status);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("mtpDeviceConnectionStatus RemoteException: ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_DEV_CONN_STATUS_EXCEPTN);
        }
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
        int searchListSize = 0;
        if (mIMtpServiceInterface != null) {
            try {
                searchListSize = mIMtpServiceInterface.getSearchItemSize(searchString, categoryType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchItemSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_SEARCH_ITEM_SIZE_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getSearchItemSize mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return searchListSize;
    }

    /**
     * @brief Method to perform Abc jump
     * @return AbcSectionIndex : Abc jump list
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        List<AbcSectionIndex> abcIndexTable = null;
        if (mIMtpServiceInterface != null) {
            try {
                abcIndexTable = mIMtpServiceInterface.getAbcIndexTable();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAbcIndexTable RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL);
        }
        TraceLog.exitLog();
        return abcIndexTable;
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int categoryListsize = 0;
        if (mIMtpServiceInterface != null) {
            try {
                categoryListsize = mIMtpServiceInterface.getCurrentTrackListSize();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_SIZE_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCurrentTrackListSize mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return categoryListsize;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.getCurrentTrackListItems(startIndex, count);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getCurrentTrackListItems mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**mMtpInterface
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String searchCandidates = Constants.CHARACTERS;
        if (mIMtpServiceInterface != null) {
            try {
                searchCandidates = mIMtpServiceInterface.getSearchCharacterCandidates();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchCharacterCandidates RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_CAT_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getSearchCharacterCandidates mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return searchCandidates;
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        boolean isCurrentPlayList = false;
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                isCurrentPlayList = mIMtpServiceInterface.isCurrentPlayingList(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("isCurrentPlayingList RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_IS_CURR_PLAY_LIST_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface isCurrentPlayingList mIMtpServiceInterface");
        }
        TraceLog.exitLog();
        return isCurrentPlayList;
    }

    /**
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    public void setUsbPortList(List<String> usbPortList, int sourceType) {
        TraceLog.entryLog();
        if (mIMtpServiceInterface != null) {
            try {
                mIMtpServiceInterface.setUsbPortList(usbPortList, sourceType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setUsbPortList RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_INTERFACE_GET_SEARCH_ITEM_SIZE_EXCEPTN);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpInterface getSearchItemSize mIMtpServiceInterface");
        }
        TraceLog.exitLog();
    }
}