/**
 * @file        MediaBtInterface.java
 * @brief       This file contains the implementation of MediaBtInterface.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for BT service to Media service Api calls.
 */
public class MediaBtInterface {

    /**
     * Member variable for keeping the instance of IBtServiceInterface.
     */
    private IBtServiceInterface mIBtServiceInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaBtInterface constructor.
     */
    public MediaBtInterface() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize MediaBtInterface.
     */
    public void initializeBtInterface(IBtServiceInterface btServiceInterface) {
        TraceLog.entryLog();
        mIBtServiceInterface = btServiceInterface;
        TraceLog.exitLog();
    }

    /**
     * @brief Method which is used to init BtService callbacks on App restart/Resume
     */
    public void initBtServiceCallBacks() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.initBtServiceCallBacks();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("initBtServiceCallBacks RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_INIT_BTSERVICE_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface initBtService mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int categoryListsize = 0;
        if (mIBtServiceInterface != null) {
            try {
                categoryListsize = mIBtServiceInterface.getCategoryListSize(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_SIZE_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCategoryListSize mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return categoryListsize;
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : browse Filter
     */
    public void getCategoryListItems(BrowseFilter browseFilter)  {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.getCategoryListItems(browseFilter);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_ITEMS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCategoryListItems mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : item size
     */
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        int searchListsize = 0;
        if (mIBtServiceInterface != null) {
            try {
                searchListsize = mIBtServiceInterface.getSearchItemSize(searchString, categoryType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchItemSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_SIZE_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCategoryListSize mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return searchListsize;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.getCurrentTrackListItems(startIndex, count);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CAT_LIST_ITEMS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCategoryListItems mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play track selected from browse list
     * @param itemContext : Browse context
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.playUsingContext(itemContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("playUsingContext RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_PLAY_USE_CONTEXT_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface playUsingContext mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from BT
     */
    public void play() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.play();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("play RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_PLAY_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface play mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    public void pause() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.pause();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("pause RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_PAUSE_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface pause mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.skip(skipDirection);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("skip RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_SKIP_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface skip mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.seek(seekInfo);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("seek RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_SEEK_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface seek mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : moduleType
     */
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_SHOW_EMERGENCY_CALL_POPUP, moduleType);
                mIBtServiceInterface.showEmergencyCallActivePopup(moduleType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface showEmergencyCallActivePopup mIBtServiceInterface");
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
        if (mIBtServiceInterface != null) {
            try {
                repeatStatus = mIBtServiceInterface.getRepeatStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getRepeatStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            } catch (IllegalStateException illegalStateException) {
                TraceLog.exceptionLog("getRepeatStatus RemoteException: ", illegalStateException);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS_STATE_EXCEPTN,
                        illegalStateException.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getRepeatStatus mIBtServiceInterface");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_REPEAT_STS, repeatStatus);
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus)  {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.setRepeatStatus(repeatStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setRepeatStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_SET_REPEAT_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface setRepeatStatus mIBtServiceInterface");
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
        if (mIBtServiceInterface != null) {
            try {
                shuffleStatus = mIBtServiceInterface.getShuffleStatus();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS, shuffleStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getShuffleStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            } catch (IllegalStateException illegalStateException) {
                TraceLog.exceptionLog("getShuffleStatus IllegalStateException: ", illegalStateException);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS_ILLEGAL_STATE_EXCEPTN,
                        illegalStateException.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getShuffleStatus mIBtServiceInterface");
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
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.setShuffleStatus(shuffleStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setShuffleStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_SET_SHUFFLE_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface setShuffleStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.jumpToPosition(seekTime);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("jumpToPosition RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_JUMP_TO_POS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface jumpToPosition mIBtServiceInterface");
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
        if (mIBtServiceInterface != null) {
            try {
                trackInfo = mIBtServiceInterface.getCurrentTrackInfo();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackInfo RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CURR_TRACK_INFO_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCurrentTrackInfo mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to get connected BT details.
     * @return BtDeviceStatus : BT device status.
     */
    public BtDeviceStatus getBtDeviceStatus() {
        TraceLog.entryLog();
        BtDeviceStatus btDeviceStatus = null;
        if (mIBtServiceInterface != null) {
            try {
                btDeviceStatus = mIBtServiceInterface.getBtDeviceStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getBtDeviceStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_BT_DEVICE_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getBtDeviceStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return btDeviceStatus;
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (mIBtServiceInterface != null) {
            try {
                connectionStatus = mIBtServiceInterface.getConnectionStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getConnectionStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CONN_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getConnectionStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public String getCurrentAlbumArt()  {
        TraceLog.entryLog();
        String currentAlbumArt = null;
        if (mIBtServiceInterface != null) {
            try {
                currentAlbumArt = mIBtServiceInterface.getCurrentAlbumArt();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentAlbumArt RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_CURR_ALBUM_ART_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getCurrentAlbumArt mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return currentAlbumArt;
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Indexing status
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatus = null;
        if (mIBtServiceInterface != null) {
            try {
                indexingStatus = mIBtServiceInterface.getIndexingStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getIndexingStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_INDEX_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getIndexingStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return indexingStatus;
    }

    /**
     * @brief Method to get emergency call status.
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mIBtServiceInterface != null) {
            try {
                emergencyCallStatus = mIBtServiceInterface.getEmergencyCallStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getEmergencyCallStatus:RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_EMGNCY_CALL_STATUS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus mIBtServiceInterface is null");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_EMGNCY_CALL_STATUS, emergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + emergencyCallStatus);
        TraceLog.exitLog();
        return emergencyCallStatus;
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        boolean playStatus = false;
        if (mIBtServiceInterface != null) {
            try {
                playStatus = mIBtServiceInterface.getPlayStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getPlayStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_PLAT_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getPlayStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Method returns the current stop status.
     * @return boolean : Stop status.
     */
    public boolean getPlaybackStopStatus() {
        TraceLog.entryLog();
        boolean stopStatus = false;
        if (mIBtServiceInterface != null) {
            try {
                stopStatus = mIBtServiceInterface.getPlaybackStopStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getPlaybackStopStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_STOP_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getStopStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return stopStatus;
    }

    /**
     * @brief Function to get bt browse list completion status.
     * @return boolean : browse list completion status
     */
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        boolean btBrowseListCompletionStatus = false;
        if (mIBtServiceInterface != null) {
            try {
                btBrowseListCompletionStatus = mIBtServiceInterface.getBtBrowseListCompletionStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getBtBrowseListCompletionStatus:RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_BT_BRW_LT_CMPTN_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getBtBrowseListCompletionStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return btBrowseListCompletionStatus;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     * @exception RemoteException : Handles unhandled RemoteException.
     */
    public int getErrorStatus()  {
        TraceLog.entryLog();
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (mIBtServiceInterface != null) {
            try {
                errorStatus = mIBtServiceInterface.getErrorStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getErrorStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_ERROR_STS_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface getErrorStatus mIBtServiceInterface");
        }
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Function which informs service the list has exited
     */
    public void exitList() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.exitList();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("exitList RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_EXIT_LIST_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface exitList mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.exitBrowse();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("exitBrowse RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_EXIT_BRWSE_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface exitBrowse mIBtServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function to forcestop Sources.
     */
    public void forceStopService() {
        TraceLog.entryLog();
        if (mIBtServiceInterface != null) {
            try {
                mIBtServiceInterface.forceStopService();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("forceStopService RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_FORCE_STOP_RUNTIME_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface forceStopService");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        boolean isBtPairedDeviceAvailable = Constants.CONST_FALSE;
        if (mIBtServiceInterface != null) {
            try {
                isBtPairedDeviceAvailable = mIBtServiceInterface.isBtPairedDeviceAvailable();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE,
                        isBtPairedDeviceAvailable);
                TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable" + isBtPairedDeviceAvailable);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("isBtPairedDeviceAvailable RemoteException: ", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP,
                        e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable BT service interface is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBtInterface isBtPairedDeviceAvailable");
        }
        TraceLog.exitLog();
        return isBtPairedDeviceAvailable;
    }

    /**
     * @brief Method to launch device manager.
     */
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        try {
            if (mIBtServiceInterface != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_LAUNCH_BT,
                        "launchDeviceManager MEDIABTINTERFACE");
                TraceLog.log(Log.INFO, "DeviceControlmanager", "launchDeviceManager()");
                mIBtServiceInterface.launchDeviceManager(packageName);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBtInterface pause mIBtServiceInterface");
                TraceLog.log(Log.INFO, "DeviceControlmanager", "mDeviceManagerService is null ");
            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "NULL_EXCEPTION " + remoteException.getMessage());
        } catch (NullPointerException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "NULL_EXCEPTION " + remoteException.getMessage());
        }
        TraceLog.exitLog();
    }
}
