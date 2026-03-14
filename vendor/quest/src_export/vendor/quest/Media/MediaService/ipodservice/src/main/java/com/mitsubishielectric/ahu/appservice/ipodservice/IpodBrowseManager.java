/**
 * @file        IpodBrowseManager.java
 * @brief       This file manages ipod browse related functionalites.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.DEFAULT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_ABC_JUMP_NORMALIZER;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_BROWSE_DECREMENT_VALUE;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_BROWSE_DEFAULT_INDEX;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_BROWSE_DEFAULT_LEVEL;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.IPOD_NUMERIC_JUMP_KEY;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MusicList;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Stack;

/**
 * @brief This class manages ipod browse related functionalites.
 */
public class IpodBrowseManager  {

    /**
     * Constant for ipod callback info type pb update
     */
    private static final int IPOD_CALLBACK_INFO_TYPE_PB_UPDATE = 0x0a;

    /**
     * Constant for ipod callback data1
     */
    private static final int IPOD_CALLBACK_DATA = 1;

    /**
     * Member variable for keeping the instance of IipodServiceNotification
     */
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Member variable for keeping the current ABC jump index.
     */
    private List<IpodJumpIndexInfo> mCurrentAbcIndex = null;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the Browse context level.
     */
    private Stack<BrowseContext> mBrowseContextLevel = new Stack<>();

    /**
     * Member variable to hold the current browse contents.
     */
    private List<MusicList> mMusicListContent = new ArrayList<>();

    /**
     * Member variable to hold the current track list contents.
     */
    private List<MusicList> mCurrentTrackMusicListContent = new ArrayList<>();

    /**
     * Member variable to hold the previous category
     */
    private int mPreviousListType;

    /**
     * Member variable to hold the previous browse list size.
     */
    private int mPreviousListSize;

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable to store Keyword Search Character Candidates result
     */
    private List<String> mSearchCharacterCandidates = new ArrayList<>();

    /**
     * Member variable to check current tracklist availability
     */
    private boolean mIsTrackListAvailable = false;

    /**
     * Member variable to hold tracks count
     */
    private int mTrackCount;

    /**
     * Member variable for keeping current browse context
     */
    private BrowseContext mCurrentPlayingContext = null;

    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<IipodProjectionServiceListener> mProjectionCallbacks =
            new RemoteCallbackList<>();
    /**
     * Member variable to hold tracklist handler
     */
    private Handler mTrackListHandler = new Handler();

    /**
     *  Member variable for synchronizing the usb process
     */
    private final Object mBrowseSyncObject = new Object();

    /**
     * Member variable for keeping the value of indexing progress value.
     */
    private int mIndexingProgress;

    /**
     * Member variable to keep the current metadata
     */
    private MediaMetaData mMediaMetaData = null;

    /**
     *  Member variable for storing indexing status based on port
     */
    private HashMap<String, MediaIndexingStatus> mIndexingStatusMap = new HashMap<>();

    /**
     * Runnable application for tracklist
     */
    private Runnable mTrackListRunnable = new Runnable() {
        @Override
        public void run() {
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_TRK_RUNNABLE,
                    "mTrackListRunnable: " + mIsTrackListAvailable);
            TraceLog.log(Log.INFO, TAG, "mTrackListRunnable entry" + mIsTrackListAvailable);
            if (mIipodServiceNotification != null) {
                mIipodServiceNotification.notifyCurrentPlayListChanged();
            } else {
                TraceLog.log(Log.WARN, TAG, "mIipodServiceNotification is null");
            }
            notifyCurrentPlayListChangedToProjection();
        }
    };

    /**
     * @brief Parameterized Constructor of IpodBrowseManager
     * @param ipodServiceNotification : notification class instance
     * @param ipodIapManagerProxy : IpodIapManagerProxy instance
     */
    public IpodBrowseManager(IipodServiceNotification ipodServiceNotification,
                             IpodIapManagerProxy ipodIapManagerProxy) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mIipodServiceNotification = ipodServiceNotification;
        mIpodIapManagerProxy = ipodIapManagerProxy;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of browse list
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int size = IpodServiceConstants.DEFAULT_VALUE_ZERO;
        mCurrentTrackMusicListContent.clear();
        if (mIpodIapManagerProxy != null && browseContext != null) {
            size = checkWhetherBrowseBack(browseContext);
            if (size > IpodServiceConstants.DEFAULT_VALUE_ZERO) {
                TraceLog.log(Log.INFO, TAG, "BreadCrumb jump already carried out ");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_BREADCRUMB_JUMP_ALREADY_CARRIED_OUT);
            } else {
                int itemId = getBrowseContentIndex(browseContext.getItemId());
                if (mBrowseContextLevel.size() == 0) {
                    //Limitation of IAP stack. Index needs to be decremented by 1 before selecting media list.
                    itemId = mapToIpodCategory(browseContext.getCategoryType()) - IPOD_BROWSE_DECREMENT_VALUE;
                }
                size = mIpodIapManagerProxy.selectMediaList(itemId, IPOD_BROWSE_DEFAULT_LEVEL);
                mBrowseContextLevel.add(browseContext);
                TraceLog.log(Log.INFO, TAG, "Browse forward browseIndex:" + itemId + ",size:" + size);
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_FORWARD_BRW_INDEX_AND_SIZE,
                        new Integer[]{itemId, size});
            }

        } else {
            TraceLog.log(Log.ERROR, TAG, "mIpodIapManagerProxy or browseContext is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodBrowseManager getCategoryListSize mIpodIapManagerProxy or browseContext");
        }
        TraceLog.exitLog();
        mPreviousListSize = size;
        return size;
    }

    /**
     * @brief Function to check whether its a backward jump.
     * @param browseContext : browse context
     * @return int : size of the list
     */
    private int checkWhetherBrowseBack(BrowseContext browseContext) {
        TraceLog.entryLog();
        boolean shouldGoBack = false;
        int size = 0;
        int jumpIndex = 0;
        for (BrowseContext ipodBrowseContext : mBrowseContextLevel) {
            jumpIndex++;
            TraceLog.log(Log.INFO, TAG, "Check whether breadcrumb jump:" + ipodBrowseContext.getCategoryType()
                    + ",itemid:" + ipodBrowseContext.getItemId());
            if (ipodBrowseContext.getItemId().equals(browseContext.getItemId())
                    && ipodBrowseContext.getCategoryType() == browseContext.getCategoryType()) {
                shouldGoBack = true;
                TraceLog.log(Log.INFO, TAG, "Breadcrumb Jump identified");
                break;
            }
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP, size);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_ITM_ID, jumpIndex);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP_IDENTIFIED,
                "shouldGoBack:" + shouldGoBack + "contextlevel:" + mBrowseContextLevel.size());
        if (shouldGoBack) {
            if (mPreviousListType == Constants.BrowseListType.BROWSE_SEARCH) {
                size = mPreviousListSize;
            } else {
                while (mBrowseContextLevel.size() > jumpIndex) {
                    mBrowseContextLevel.pop();
                    if (mIpodIapManagerProxy != null) {
                        size = mIpodIapManagerProxy.selectMediaList(IPOD_BROWSE_DEFAULT_INDEX,
                                IPOD_BROWSE_DEFAULT_LEVEL);
                        TraceLog.log("Breadcrumb Jump size:" + size);
                    }
                    mLogUtility.info(IpodServiceLogIds
                            .IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP_SIZE, size);
                }
            }
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CHECK_WHETHER_BRW_BK_BREADCRUMB_JUMP_SIZE, size);
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method notifies the exit of browse
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "reset media");
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_EXIT_BRW_RESET_MEDIA);
        int size = mIpodIapManagerProxy.resetMediaList();
        mIpodIapManagerProxy.getMediaList(DEFAULT_VALUE_ZERO, size);
        mMusicListContent.clear();
        mBrowseContextLevel.clear();
        TraceLog.entryLog();
    }

    /**
     * @brief Get the Abc jump index.
     * @return List<AbcSectionIndex/> : ipod Jump index.
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getAbcIndexTable:" + mCurrentAbcIndex);
        List<AbcSectionIndex> abcJumpList = new ArrayList<>();
        boolean shouldAddNumberSection = false;
        int numberIndex = 0;
        if (mCurrentAbcIndex != null) {
            mLogUtility.info(IpodServiceLogIds
                    .IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_CRNT_ABC_INDEX, mCurrentAbcIndex.toString());
            for (IpodJumpIndexInfo ipodJumpIndex : mCurrentAbcIndex) {
                if (ipodJumpIndex.getJumpSection().matches("\\d+")) {
                    if (!shouldAddNumberSection) {
                        numberIndex = ipodJumpIndex.getJumpIndex();
                    }

                    if (numberIndex > ipodJumpIndex.getJumpIndex()) {
                        numberIndex = ipodJumpIndex.getJumpIndex();
                    }
                    shouldAddNumberSection = true;
                } else {
                    abcJumpList.add(new AbcSectionIndex(ipodJumpIndex.getJumpSection(), ipodJumpIndex.getJumpIndex()
                            + IPOD_ABC_JUMP_NORMALIZER));
                }
            }

            if (shouldAddNumberSection) {
                TraceLog.log(Log.INFO, TAG, "numberIndex:" + numberIndex);
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_NUM_INDEX, numberIndex);
                abcJumpList.add(new AbcSectionIndex(IPOD_NUMERIC_JUMP_KEY, numberIndex + IPOD_ABC_JUMP_NORMALIZER));
            }
        }
        TraceLog.log(Log.INFO, TAG, "abcJumpList:" + abcJumpList.toString());
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_ABC_INDEX_TABLE_ABC_JUMP_LIST, abcJumpList.toString());
        TraceLog.exitLog();
        return abcJumpList;
    }

    /**
     * @brief Sets the ABC jump list for current browse items.
     * @param jumpList : ipod Jump index
     */
    public void onJumpListSuccess(List<IpodJumpIndexInfo> jumpList) {
        TraceLog.entryLog();
        mCurrentAbcIndex =  new ArrayList<>(jumpList);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    public void getCategoryList(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (mIpodIapManagerProxy != null && browseFilter != null) {
            if (browseFilter.getBrowseContext() != null && browseFilter.getBrowseContext()
                    .getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                TraceLog.log(Log.INFO, TAG, "Search browseFilter" + browseFilter.getItemCount());
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_BRW_FILTER_GET_ITM_COUNT,
                        browseFilter.getItemCount());
                //We ignore the get call for search.
            } else {
                IpodMediaInfo ipodMediaInfo;
                TraceLog.log(Log.INFO, TAG, "Browse get list");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_BRW_GET_LIST);
                ipodMediaInfo = mIpodIapManagerProxy.getMediaList(browseFilter.getStartIndex(),
                        browseFilter.getItemCount());
                if (ipodMediaInfo != null && ipodMediaInfo.getSize() > 0) {
                    TraceLog.log(Log.INFO, TAG, "mediaList." + ipodMediaInfo.getMusicList().toString());
                    mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_CTGRY_LIST_MEDIA_LIST,
                            ipodMediaInfo.getMusicList().size());
                    extractBrowseData(ipodMediaInfo, Constants.BrowseListType.BROWSE_ORDER_SORTED);
                    mIpodIapManagerProxy.getIpodJumpList();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to play browse context song
     * @param browseContext : Object containing detail of selected browse item
     */
    public void playCurrentSelection(BrowseContext browseContext) {
        TraceLog.entryLog();
        int index = 0;
        if (browseContext != null) {
            boolean isTrackList = browseContext.getIsTrackList();
            if (!mCurrentTrackMusicListContent.isEmpty() && isTrackList) {
                index = getTrackListItemIndex(browseContext.getItemId());
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_PL_FROM_CRT_LIST,
                        "playSongByTrackIndex index:" + index + ",pid:" + browseContext.getItemId());
                TraceLog.log(Log.INFO, TAG, "playCurrentSelection index:"
                        + index + ",pid:" + browseContext.getItemId());
                if (index != Constants.INVALID_VALUE) {
                    mIpodIapManagerProxy.playSongByTrackIndex(index);
                } else {
                    TraceLog.log(Log.WARN, TAG, "iPod playCurrentSelection index invalid");
                }
            } else {
                index = getBrowseContentIndex(browseContext.getItemId());
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_PL_FROM_BROWSE,
                        "index:" + index + ",pid:" + browseContext.getItemId());
                TraceLog.log(Log.INFO, TAG, "index:" + index
                        + ",pid:" + browseContext.getItemId());
                if (index != Constants.INVALID_VALUE) {
                    mIpodIapManagerProxy.playCurrentSelection(index);
                } else {
                    TraceLog.log(Log.WARN, TAG, "iPod playCurrentSelection index invalid");
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "iPod playCurrentSelection browseContext null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to find the index of selected item.
     * @param pid : pid of item
     * @return int: index of item
     */
    public int getBrowseContentIndex(String pid) {
        TraceLog.entryLog();
        int index = Constants.INVALID_VALUE;
        TraceLog.log(Log.INFO, TAG, "getBrowseContentIndex MusicList:" + mMusicListContent.toString());
        for (MusicList musicItem : mMusicListContent) {
            if (musicItem.getPid().equals(pid)) {
                index = musicItem.getIndex();
                break;
            }
        }
        TraceLog.log(Log.INFO, TAG, "getBrowseContentIndex index:" + index + "pid:" + pid);
        return index;
    }

    /**
     * @brief Method returns the search size.
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search result size
     */
    public int searchDbRecord(String searchString, int categoryType) {
        TraceLog.entryLog();
        mSearchCharacterCandidates = mIpodIapManagerProxy.findCategoryKeywordSearchCharacterCandidates(searchString);
        int status = IpodServiceConstants.DEFAULT_VALUE_ZERO;
        if (!searchString.isEmpty()) {
            status = mIpodIapManagerProxy.searchDbRecord(searchString);
            TraceLog.log(Log.INFO, TAG, "status" + status + ":searchString:" + searchString);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_SEARCH_DB_RECORD_STATUS, status);
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_SEARCH_DB_RECORD_SEARCH_STRING, searchString);
        } else {
            TraceLog.log(Log.INFO, TAG, "Search string is empty");
        }
        //Due to IAP service limitation, implemented search without returning list size
        int size = IpodServiceConstants.IPOD_SEARCH_ERROR;
        if (status == IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal()) {
            size = IpodServiceConstants.DEFAULT_VALUE_ZERO;
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method receives the browse list data.
     * @param ipodMediaInfo : browse list items
     * @param listType : Type of list search/sorted/unsorted
     */
    public void extractBrowseData(IpodMediaInfo ipodMediaInfo, int listType) {
        TraceLog.entryLog();
        TraceLog.entryLog();
        List<BrowseItem> browseItemList = new ArrayList<>();
        mPreviousListType = listType;
        int mediaCategoryType = IpodServiceConstants.DEFAULT_VALUE_ZERO;
        if (ipodMediaInfo != null) {
            mediaCategoryType = mapToMediaCategory(ipodMediaInfo.getCategoryType());
            for (MusicList musicListItem : ipodMediaInfo.getMusicList()) {
                browseItemList.add(new BrowseItem(String.valueOf(musicListItem.getPid().hashCode()),
                        musicListItem.getName(),
                        mediaCategoryType));
                musicListItem.setPid(String.valueOf(musicListItem.getPid().hashCode()));
                mMusicListContent.add(musicListItem);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "ipodMediaInfo is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodBrowseManager extractBrowseData ipodMediaInfo");
        }
        TraceLog.log(Log.INFO, TAG, "browseItemList: " + browseItemList.toString());
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_EXTRACT_BRW_DATA_BRW_ITM_LIST, browseItemList.size());
        BrowseList browseList = new BrowseList(listType, mediaCategoryType, browseItemList);
        mIipodServiceNotification.notifyonGettingListSuccess(browseList);
        notifyCategoryListItemsToProjection(browseList);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to map the ipod category type
     * @param categoryId : browse category type
     * @return int : ipod category type
     */
    public int mapToIpodCategory(int categoryId) {
        TraceLog.entryLog();
        int mediaBrowseCategoryId = Constants.BrowseCategory.BROWSE_DEFAULT;
        switch (categoryId) {
            case Constants.BrowseCategory.BROWSE_ARTIST:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_ARTIST;
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_ALBUM;
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_GENRE;
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_PLAYLIST;
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_PODCAST;
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_AUDIOBOOK;
                break;
            case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_MUSIC_RADIO;
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_TRACK;
                break;
            case Constants.BrowseCategory.BROWSE_DEFAULT:
                mediaBrowseCategoryId = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_DEFAULT;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "mapIpodCategory default not handled");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_MAP_IPOD_CTGRY_DEFAULT_CASE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "mapIpodCategory mapped media browse category" + mediaBrowseCategoryId);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_MAP_IPOD_CTGRY_MAPPED_MEDIA_BRW_CTGRY,
                mediaBrowseCategoryId);
        TraceLog.exitLog();
        return mediaBrowseCategoryId;
    }

    /**
     * @brief Function to map the ipod category type
     * @param categoryId : browse category type
     * @return int : ipod category type
     */
    public int mapToMediaCategory(int categoryId) {
        TraceLog.entryLog();
        int ipodBrowseCategory = IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_DEFAULT;
        switch (categoryId) {
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_ARTIST:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_ARTIST;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_ALBUM:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_ALBUM;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_GENRE:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_GENRE;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_PLAYLIST:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_PLAYLIST;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_PODCAST:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_PODCAST;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_AUDIOBOOK:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_AUDIOBOOK;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_TRACK:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_SONGS;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_DEFAULT:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_DEFAULT;
                break;
            case IpodServiceConstants.BrowseIpodCategory.BROWSE_IPOD_MUSIC_RADIO:
                ipodBrowseCategory = Constants.BrowseCategory.BROWSE_MUSICRADIO;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "mapIpodCategory default not handled");
                mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_MAP_MEDIA_CTGRY_DEFAULT_CASE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "mapIpodCategory mapped iPod browse category" + ipodBrowseCategory);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_MAP_MEDIA_CTGRY_MAPPED_IPOD_BRW_CTGRY,
                ipodBrowseCategory);
        TraceLog.exitLog();
        return ipodBrowseCategory;
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String availableChars = Constants.DEFAULT_SEARCH_CHARACTER_CANDIDATES;
        if (mSearchCharacterCandidates != null) {
            TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates:"
                    + mSearchCharacterCandidates.toString());
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_SEARCH_CANDIDATES_SEARCH_CANDIDATES,
                    mSearchCharacterCandidates.toString());
            StringBuilder stringBuilder = new StringBuilder();
            for (String character : mSearchCharacterCandidates) {
                TraceLog.log(Log.INFO, TAG, " SearchCharacterCandidates Character: "
                        + character);
                TraceLog.log(Log.INFO, TAG, " SearchCharacterCandidates character.charAt(0): "
                        + character.charAt(Constants.DEFAULT_INT_VALUE_ZERO));
                stringBuilder.append(character.charAt(DEFAULT_INT_VALUE_ZERO));
                availableChars = stringBuilder.toString();
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getSearchCharacterCandidates mSearchCharacterCandidates is null ");
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_SEARCH_CANDIDATES_AVAILBLE_CHARS,
                availableChars);
        TraceLog.exitLog();
        return availableChars;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getCurrentTrackListItems entry: " + mIsTrackListAvailable);
        if (mIsTrackListAvailable) {
            IpodMediaInfo ipodMediaInfo = mIpodIapManagerProxy.getCurPlayingList(startIndex, count);
            List<BrowseItem> browseItemList = new ArrayList<>();
            if (ipodMediaInfo != null) {

                for (MusicList musicListItem : ipodMediaInfo.getMusicList()) {
                    browseItemList.add(new BrowseItem(String.valueOf(musicListItem.getPid().hashCode()),
                            musicListItem.getName(),
                            Constants.BrowseCategory.BROWSE_SONGS));

                    musicListItem.setPid(String.valueOf(musicListItem.getPid().hashCode()));
                    mCurrentTrackMusicListContent.add(musicListItem);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "ipodMediaInfo is null");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "IpodBrowseManager extractBrowseData ipodMediaInfo");
            }
            TraceLog.log(Log.INFO, TAG, "currentTrackList: " + browseItemList.size());
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_GET_TRACK_LIST_ITEMS,
                    browseItemList.size());
            mIipodServiceNotification.notifyCurrentTrackListItems(new BrowseList(
                    Constants.BrowseListType.BROWSE_ORDER_SORTED,
                    Constants.BrowseCategory.BROWSE_SONGS,
                    browseItemList));
            notifyCurrentTrackListItemsToProjection(browseItemList);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "IAP info type pb update is false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to update ipod info type pb update
     * @parm type : Callback type
     * @param data1 : Reserved parameter
     */
    public void onIpodEvent(int type, long data1) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " onIpodEvent type" + type);
        TraceLog.log(Log.INFO, TAG, " onIpodEventdata1" + data1);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_IPOD_EVNT_TYPE, type);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_IPOD_EVNT_DATA1, (int) data1);
        if (type == IPOD_CALLBACK_INFO_TYPE_PB_UPDATE) {
            mIsTrackListAvailable = data1 == IPOD_CALLBACK_DATA;
            mTrackListHandler.removeCallbacksAndMessages(null);
            TraceLog.log(Log.INFO, TAG, "onIpodEvent mIsTrackListAvailable" + mIsTrackListAvailable);
            mTrackListHandler.post(mTrackListRunnable);
        } else {
            TraceLog.log(Log.WARN, TAG, "type is not PB update ");
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_TRK_LIST_AVAIL, mIsTrackListAvailable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify tracks number change.
     * @param trackCount : tracks count
     */
    public void onTracksNumChanged(int trackCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onTracksNumChanged:" + trackCount);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CUR_TRACK_NUM_CHANGED, trackCount);
        mTrackCount = trackCount;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int currentTrackListSize = DEFAULT_INT_VALUE_ZERO;
        mCurrentTrackMusicListContent.clear();
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CUR_TRACKLIST_SIZE_STRT,
                "getCurrentTrackListSize Status:" + mIsTrackListAvailable + " count:" + mTrackCount);
        TraceLog.log(Log.INFO, TAG, "getCurrentTrackListSize S:"
                + mIsTrackListAvailable + " :" + mTrackCount);
        if (mTrackCount > Constants.DEFAULT_INT_VALUE_ZERO && mIsTrackListAvailable) {
            currentTrackListSize = (int) mIpodIapManagerProxy.getNumPlayingTracks();
        }
        TraceLog.log(Log.INFO, TAG, " CurrentTracklistSize:" + currentTrackListSize);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_CUR_TRACKLIST_SIZE, currentTrackListSize);
        TraceLog.exitLog();
        return currentTrackListSize;
    }

    /**
     * @brief This function is to find the index of selected item.
     * @param pid : pid of item
     * @return int: index of item
     */
    private int getTrackListItemIndex(String pid) {
        TraceLog.entryLog();
        int index = Constants.INVALID_VALUE;
        TraceLog.log(Log.INFO, TAG, "getTrackListItemIndex MusicList:" + mCurrentTrackMusicListContent.toString());
        for (MusicList musicItem : mCurrentTrackMusicListContent) {
            if (musicItem.getPid().equals(pid)) {
                index = musicItem.getIndex();
                break;
            }
        }
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief API to register a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projection Service.
     */
    public void registerProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        mProjectionCallbacks.register(projectionServiceListener);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_RGSTR_PRO_LISTR);
    }

    /**
     * @brief API to unregister a async connection.
     * @param projectionServiceListener : AIDL interface through which service communicate with
     *                             Media-projeection Service.
     */
    public void unRegisterProjectionListener(IipodProjectionServiceListener projectionServiceListener) {
        if (projectionServiceListener != null) {
            mProjectionCallbacks.unregister(projectionServiceListener);
        } else {
            TraceLog.log(Log.WARN, TAG, "lister unregistered");
            mProjectionCallbacks.kill();
        }
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_UN_RGSTR_PRO_LISTR);

    }

    /**
     * @brief Method used to notify scan progress.
     * @param port : port number
     * @param progress : scan progress
     * @param count  : media files count
     */
    public void onMediaUpdateProgress(int port, int progress, int count) {
        TraceLog.entryLog();
        switch (progress) {
            case IpodServiceConstants.MEDIA_PROGRESS_START:
                mIndexingProgress = Constants.IndexingStatus.STARTED;
                notifyIndexingStatus(port, count);
                break;
            case IpodServiceConstants.MEDIA_PROGRESS_COMPLETE:
                mIndexingProgress = Constants.IndexingStatus.COMPLETED;
                notifyIndexingStatus(port, count);
                break;
            default:
                if (progress > IpodServiceConstants.MEDIA_PROGRESS_START
                        && progress < IpodServiceConstants.MEDIA_PROGRESS_COMPLETE
                        && mIndexingProgress != Constants.IndexingStatus.IN_PROGRESS) {
                    mIndexingProgress = Constants.IndexingStatus.IN_PROGRESS;
                    notifyIndexingStatus(port, count);
                } else if (progress > IpodServiceConstants.MEDIA_PROGRESS_COMPLETE
                        && mIndexingProgress != Constants.IndexingStatus.COMPLETED) {
                    mIndexingProgress = Constants.IndexingStatus.COMPLETED;
                    notifyIndexingStatus(port, count);
                } else {
                    TraceLog.log(Log.DEBUG, TAG, "onMediaUpdateProgress invalid progress status");
                }
                TraceLog.log(Log.INFO, Constants.TAG, "Progress other than 1 or 100");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    protected int beginBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_BEG_BRCST,
                "beginBroadcast" + mBroadCastConnection);
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mProjectionCallbacks.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    protected void finishBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_FNSH_BRCST,
                "finishBroadcast" + mBroadCastConnection);
        if (mBroadCastConnection) {
            mProjectionCallbacks.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function notifies the indexing status.
     */
    public void notifyIndexingStatus(int port, int count) {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(mIndexingProgress, count);
        indexingStatus.setPort(port);
        mIndexingStatusMap.put(String.valueOf(port), indexingStatus);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_RW_MGR_NTFY_INDEX_STS,
                "mIndexingStatusMap put" + mIndexingStatusMap.size());
        notifyIndexingStatusToProjection(indexingStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify indexing status to projection
     * @param indexingStatus media indexing status
     */
    private void notifyIndexingStatusToProjection(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        synchronized (mBrowseSyncObject) {
            int broadCastCount = beginBroadcast();
            for (int i = INDEX_ZERO; i < broadCastCount; i++) {
                try {
                    mProjectionCallbacks.getBroadcastItem(i).notifyIndexingStatus(indexingStatus);
                    TraceLog.log(Log.INFO, Constants.TAG, "notifyIndexingStatus" + i);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    finishBroadcast();
                }
            }
            finishBroadcast();
        }
    }


    /**
     * @brief Function to notify current track list item for projection
     * @param browseItemList : current browse list
     */
    private void notifyCurrentTrackListItemsToProjection(List<BrowseItem> browseItemList) {
        TraceLog.entryLog();
        synchronized (mBrowseSyncObject) {
            int broadCastCount = beginBroadcast();
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_NTFY_CUR_TRK_LIST_PRJ,
                    "notifyCurrentTrackListItemsToProjection" + broadCastCount);
            for (int i = INDEX_ZERO; i < broadCastCount; i++) {
                try {
                    mProjectionCallbacks.getBroadcastItem(i).notifyCurrentTrackListItems(new BrowseList(
                            Constants.BrowseListType.BROWSE_ORDER_SORTED,
                            Constants.BrowseCategory.BROWSE_SONGS,
                            browseItemList));
                    TraceLog.log(Log.INFO, Constants.TAG, "notifyCurrentTrackListItems" + i);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    finishBroadcast();
                }
            }
            finishBroadcast();
        }
    }

    /**
     * @brief Function to notify current track list change status for projection
     */
    private void notifyCurrentPlayListChangedToProjection() {
        TraceLog.entryLog();
        synchronized (mBrowseSyncObject) {
            int broadCastCount = beginBroadcast();
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_NTFY_PL_CHNG_LIST_PRJ,
                    "notifyCurrentTrackListItemsToProjection" + broadCastCount);
            for (int i = INDEX_ZERO; i < broadCastCount; i++) {
                try {
                    mProjectionCallbacks.getBroadcastItem(i).notifyCurrentPlayListChanged();
                    TraceLog.log(Log.INFO, Constants.TAG, "notifyCurrentPlayListChanged" + i);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    finishBroadcast();
                }
            }
            finishBroadcast();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify current browse list item for projection
     * @param browseList : current browse list
     */
    private void notifyCategoryListItemsToProjection(BrowseList browseList) {
        TraceLog.entryLog();
        synchronized (mBrowseSyncObject) {
            int broadCastCount = beginBroadcast();
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_DEV_MGR_NTFY_CUR_CAT_SER_LIST_PRJ,
                    "notifyCurrentTrackListItemsToProjection" + broadCastCount);
            for (int i = INDEX_ZERO; i < broadCastCount; i++) {
                try {
                    mProjectionCallbacks.getBroadcastItem(i).notifyonGettingListSuccess(browseList);
                    TraceLog.log(Log.INFO, Constants.TAG, "notifyCurrentTrackListItems" + i);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    finishBroadcast();
                }
            }
            finishBroadcast();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify the track info change.
     * @param ipodId3Info : iPod track info
     */
    public void onTrackInfoChanged(IpodId3Info ipodId3Info) {
        TraceLog.entryLog();
        extractCpMetadata(ipodId3Info);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify track changes.
     * @param ipodId3Info : iPod track info
     */
    private void extractCpMetadata(IpodId3Info ipodId3Info) {
        TraceLog.entryLog();
        mMediaMetaData = new MediaMetaData();
        mMediaMetaData.setId(ipodId3Info.getPid());
        mMediaMetaData.setAlbumId(ipodId3Info.getPid().hashCode());
        mMediaMetaData.setAlbumName(ipodId3Info.getAlbum());
        mMediaMetaData.setAlbumSongName(ipodId3Info.getTitle());
        mMediaMetaData.setArtist(ipodId3Info.getArtist());
        mMediaMetaData.setComposer(ipodId3Info.getComposer());
        mMediaMetaData.setGenre(ipodId3Info.getGenre());
        mMediaMetaData.setMediatype(ipodId3Info.getMediaType());
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_PL_EXT_TRK_IPOD_INFO,
                "media type:" + mMediaMetaData.toString());
        notifyMetadataChangeToProjection(mMediaMetaData);
        TraceLog.log(Log.INFO, TAG, " extractIpodTrackInfo mediametadata:" + mMediaMetaData.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify track changes.
     * @return  MediaMetaData : metadata value
     */
    public MediaMetaData getCurrentMetadata() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaMetaData;
    }

    /**
     * @brief Function to notify current browse list item for projection
     * @param metadata : current browse list
     */
    private void notifyMetadataChangeToProjection(MediaMetaData metadata) {
        TraceLog.entryLog();
        synchronized (mBrowseSyncObject) {
            int broadCastCount = beginBroadcast();
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_BRW_MGR_NTFY_CUR_META_PRJ,
                    "notifyCurrentTrackListItemsToProjection" + broadCastCount);
            for (int i = INDEX_ZERO; i < broadCastCount; i++) {
                try {
                    mProjectionCallbacks.getBroadcastItem(i).notifyMetadataChange(metadata);
                    TraceLog.log(Log.INFO, Constants.TAG, "notifyCurrentTrackListItems" + i);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                } catch (IllegalStateException e) {
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    finishBroadcast();
                }
            }
            finishBroadcast();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method request indexing status
     * @param portNo : port information
     * @param requestType : indexing get/set requestType
     */
    public void requestIndexingStatus(String portNo, int requestType) {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE,
                Constants.DEFAULT_INT_VALUE_ZERO);
        mLogUtility.info(IpodServiceLogIds.IPOD_SRV_RW_MGR_REQ_INDEX_STS, "requestIndexingStatus:" + portNo
                + "requestType" + requestType + "hashmap" + mIndexingStatusMap.toString());
        if (!TextUtils.isEmpty(portNo) && mIndexingStatusMap.containsKey(portNo)) {
            if (requestType != Constants.IndexingRequest.REQ_INDEX_SET) {
                indexingStatus = mIndexingStatusMap.get(portNo);
            } else {
                mIndexingStatusMap.remove(portNo);
            }
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "requestIndexingStatus key is not exists");
        }
        if (indexingStatus != null) {
            int port = indexingStatus.getPort();
            int progress = indexingStatus.getIndexingProgress();
            int count = indexingStatus.getCount();
            mLogUtility.info(IpodServiceLogIds.IPOD_SRV_RW_MGR_REQ_INDEX_STS,
                    "requestIndexingStatus values:" + port + "progress:" + progress + "count:" + count);
        }
        if (requestType != Constants.IndexingRequest.REQ_INDEX_SET) {
            notifyIndexingStatusToProjection(indexingStatus);
        }
        TraceLog.exitLog();
    }
}