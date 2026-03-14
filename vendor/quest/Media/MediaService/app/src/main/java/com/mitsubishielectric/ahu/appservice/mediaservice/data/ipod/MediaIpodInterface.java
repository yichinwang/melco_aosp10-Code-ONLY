/**
 * @file        MediaIpodInterface.java
 * @brief       Interface for Media service to Ipod Service API calls.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief  Interface for Media service to Ipod Service API calls.
 */
public class MediaIpodInterface {

    /**
     * Member variable for keeping the instance of IipodServiceInterface.
     */
    private IipodServiceInterface mIipodServiceInterface;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaIpodInterface constructor.
     */
    public MediaIpodInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize MtpInterface.
     * @param ipodServiceInterface : IipodServiceInterface object
     */
    public void initializeIpodInterface(IipodServiceInterface ipodServiceInterface) {
        mIipodServiceInterface = ipodServiceInterface;
    }

    /**
     * @brief Method for calling iPod play API.
     */
    public void play() {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.play();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PLAY);

            } catch (RemoteException e) {
                TraceLog.exceptionLog("play RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PL_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface play mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod play with key press/release.
     * @param pressState : key press/ release status
     */
    public void play(int pressState) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.playAction(pressState);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PLAY);

            } catch (RemoteException e) {
                TraceLog.exceptionLog("play: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PL_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface play mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod pause API.
     */
    public void pause() {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.pause();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PAUSE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("pause: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PAUSE_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface pause mIipodServiceInterface");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod pause with key press/release.
     * @param pressState : key press/ release status
     */
    public void pause(int pressState) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.pauseAction(pressState);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PAUSE);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("pause RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PAUSE_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface pause mIipodServiceInterface");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod skip API.
     * @param direction : next/previous direction
     */
    public void skip(int direction) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.skip(direction);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("skip RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SKIP_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface skip mIipodServiceInterface");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod jump To Position API.
     * @param seekTime : seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.jumpToPosition(seekTime);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("jumpToPosition RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_JUMP_TO_POS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface jumpToPosition mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod get Shuffle Status API.
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        if (mIipodServiceInterface != null) {
            try {
                shuffleStatus = mIipodServiceInterface.getShuffleStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getShuffleStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_SHUFFLE_STATUS_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getShuffleStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Method for getting the current play status.
     * @return boolean : Play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        boolean playStatus = false;
        if (mIipodServiceInterface != null) {
            try {
                playStatus = mIipodServiceInterface.getPlayStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getPlayStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_PL_STATUS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getPlayStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Method for calling iPod set Shuffle Status API.
     * @param shuffleStatus : shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.setShuffleStatus(shuffleStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setShuffleStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SET_SHUFFLE_STATUS_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface setShuffleStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod set Shuffle Status with key press/release..
     * @param shuffleStatus : repeat status
     * @param pressState : key press/ release status
     */
    public void setShuffleStatus(int shuffleStatus, int pressState) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.shuffleAction(shuffleStatus, pressState);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setShuffleStatus: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SET_SHUFFLE_STATUS_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface setShuffleStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod get Repeat Status API.
     * @return int : repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        if (mIipodServiceInterface != null) {
            try {
                repeatStatus = mIipodServiceInterface.getRepeatStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getRepeatStatus: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_REPEAT_STATUS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getRepeatStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Method for calling iPod get Current iPod TrackInfo API.
     * @return TrackInfo : track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo trackInfo = null;
        if (mIipodServiceInterface != null) {
            try {
                trackInfo = mIipodServiceInterface.getCurrentTrackInfo();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackInfo RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_CRNT_TRK_INFO_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getCurrentTrackInfo mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Method for calling iPod set Repeat Status API.
     * @param repeatStatus : repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.setRepeatStatus(repeatStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setRepeatStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SET_REPEAT_STATUS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface setRepeatStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod set Repeat Status with key press/release..
     * @param repeatStatus : repeat status
     * @param pressState : key press/ release status
     */
    public void setRepeatStatus(int repeatStatus, int pressState) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.repeatAction(repeatStatus, pressState);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setRepeatStatus: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SET_REPEAT_STATUS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface setRepeatStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the error status
     * @return int : error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (mIipodServiceInterface != null) {
            try {
                errorStatus = mIipodServiceInterface.getErrorStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getErrorStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_ERR_STATUS_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getErrorStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of browse list
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int size = 0;
        if (mIipodServiceInterface != null) {
            try {
                size = mIipodServiceInterface.getCategoryListSize(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListSize RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_CAT_LIST_SIZE_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getCategoryListSize mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Function to get connected ipod device list.
     * @return List<MediaIpodDevice/> : List of ipod device.
     */
    public List<MediaIpodDevice> getIpodDeviceList() {
        TraceLog.entryLog();
        List<MediaIpodDevice> ipodDeviceList = new ArrayList<>();
        if (mIipodServiceInterface != null) {
            try {
                ipodDeviceList = mIipodServiceInterface.getIpodDeviceList();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getIpodDeviceList RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getIpodDeviceList mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return ipodDeviceList;
    }

    /**
     * @brief Method to get the indexing status.
     * @return MediaIndexingStatus : Indexing status
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.NOT_AVAILABLE,
                Constants.USB_INDEX_DEFAULT_VALUE);
        if (mIipodServiceInterface != null) {
            try {
                indexingStatus = mIipodServiceInterface.getIndexingStatus();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getIndexingStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_INDEXING_STATUS_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getIndexingStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return indexingStatus;
    }

    /**
     * @brief Method for getting current playing media count
     * @return int : Size
     */
    public int getMediaCount() {
        int count = 0;
        if (mIipodServiceInterface != null) {
            try {
                count = mIipodServiceInterface.getMediaCount();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getMediaCount RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_MEDIA_COUNT_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getMediaCount mIipodServiceInterface");
        }
        return count;
    }

    /**
     * @brief Method for getting album art
     * @return String : path to album art file
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        String coverArtPath = null;
        if (mIipodServiceInterface != null) {
            try {
                coverArtPath = mIipodServiceInterface.getCurrentAlbumArt();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentAlbumArt RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_CRNT_ALBUM_ART_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getCurrentAlbumArt mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return coverArtPath;
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    public void getCategoryList(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.getCategoryList(browseFilter);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryList: RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_CAT_LIST_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getCategoryList mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek media.
     * @param ipodSeekInfo : seek info
     */
    public void seekMedia(SeekInfo ipodSeekInfo) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.seekMedia(ipodSeekInfo);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("seekMedia RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SEEK_MEDIA_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface seekMedia mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.forwardRewindSkip(skipDirection);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("forwardRewindSkip RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SEEK_MEDIA_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface forwardRewindSkip mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to play browse context song
     * @param browseContext : Object containing detail of selected browse item
     */
    public void playCurrentSelection(BrowseContext browseContext) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.playCurrentSelection(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("playCurrentSelection RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PL_CRNT_SELECTION_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface playCurrentSelection mIipodServiceInterface");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod search Db Record API.
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search items size
     */
    public int searchDbRecord(String searchString, int categoryType) {
        TraceLog.entryLog();
        int size = 0;
        if (mIipodServiceInterface != null) {
            try {
                size = mIipodServiceInterface.searchDbRecord(searchString, categoryType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("searchDbRecord RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SEARCH_DB_RECORD_EXCEPTN, e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface searchDbRecord mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Get the ABC jump index table
     * @return List<AbcSectionIndex/> : index table
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        List<AbcSectionIndex> abcIndexList = null;
        if (mIipodServiceInterface != null) {
            try {
                abcIndexList = mIipodServiceInterface.getAbcIndexTable();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAbcIndexTable RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_ABC_INDEX_TABLE_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getAbcIndexTable mIipodServiceInterface");
        }
        TraceLog.exitLog();
        return abcIndexList;
    }

    /**
     * @brief Method notifies the exit of browse
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        try {
            mIipodServiceInterface.exitBrowse();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("exitBrowse RemoteException: ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXIT_BROWSE_EXCEPTN,
                    e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod executeStartPlaySequence API.
     * @param ipodDeviceId : iPod id
     */
    public void executeStartPlaySequence(int ipodDeviceId) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.executeStartPlaySequence(ipodDeviceId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("executeStartPlaySequence RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXCE_START_PL_SEQ_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface executeStartPlaySequence mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is for selecting an ipodDevice.
     * @param ipodDeviceId : device id
     * @return boolean : status of select call.
     */
    public boolean selectIpodSource(int ipodDeviceId) {
        TraceLog.entryLog();
        boolean ipodSelectionStatus = false;
        if (mIipodServiceInterface != null) {
            try {
                ipodSelectionStatus = mIipodServiceInterface.selectIpodSource(ipodDeviceId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("selectIpodSource RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SLT_IPOD_SRC_EXCP,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface selectIpodSource mIipodServiceInterface");
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_SLT_IPOD_SRC, ipodSelectionStatus);
        return ipodSelectionStatus;
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String searchCharacterCandidates = null;
        if (mIipodServiceInterface != null) {
            try {
                searchCharacterCandidates = mIipodServiceInterface.getSearchCharacterCandidates();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_SEARCH_CHAR_CANDIDATES_VALUE,
                        searchCharacterCandidates);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchCharacterCandidates RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_GET_SEARCH_CHAR_CANDIDATES_EXCEPTN,
                        e.getMessage());
            }
        }
        TraceLog.exitLog();
        return searchCharacterCandidates;
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int trackListSize = 0;
        if (mIipodServiceInterface != null) {
            try {
                trackListSize = mIipodServiceInterface.getCurrentTrackListSize();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListSize RemoteException: ", e);

            }
        }
        TraceLog.log(Log.INFO, Constants.TAG, "getCurrentTrackListSize " + trackListSize);
        TraceLog.exitLog();
        return trackListSize;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.getCurrentTrackListItems(startIndex, count);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXCE_STOP_PL_SEQ_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface getCurrentTrackListItems mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling iPod executeStopPlaySequence API.
     */
    public void executeStopPlaySequence() {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.executeStopPlaySequence();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("executeStopPlaySequence RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXCE_STOP_PL_SEQ_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface executeStopPlaySequence mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method request indexing status
     * @param portNo : port information
     * @param requestType : get or set indexing status
     */
    public void requestIndexingStatus(String portNo, int requestType) {
        TraceLog.entryLog();
        if (mIipodServiceInterface != null) {
            try {
                mIipodServiceInterface.requestIndexingStatus(portNo, requestType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("requestIndexingStatus RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_REQ_INDX_STS_EXCEPTION,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaIpodInterface requestIndexingStatus mIipodServiceInterface");
        }
        TraceLog.exitLog();
    }

}