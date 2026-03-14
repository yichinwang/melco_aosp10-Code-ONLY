/**
 * @file            UsbScannerInterface.java
 * @brief           This class act as interface between media service and custom media scanner
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import static android.content.ContentValues.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DATABASE_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;

import android.content.Context;
import android.text.TextUtils;
import android.util.ArraySet;
import android.util.Log;
import android.util.SparseArray;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MountStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.SectionIndex;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb.MediaListItem;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief This class act as interface between media service and custom media scanner
 */
public class UsbScannerInterface implements IUsbScannerListener {

    /**
     * Member constant for CATEGORY_LIST_ITEM_EMPTY_SIZE
     */
    private static final int CATEGORY_LIST_ITEM_EMPTY_SIZE = 0;

    /**
     * Member constant for DEFAULT_START_INDEX
     */
    private static final int DEFAULT_START_INDEX = 1;

    /**
     * Member constant for CONTENT_UPDATE_INTERVAL
     */
    private static final int CONTENT_UPDATE_INTERVAL = 1000;

    /**
     *  Member variable for storing content manager object
     */
    private ContentManager mContentManager;

    /**
     *  Member variable for storing storage scanner  object
     */
    private StorageScanner mStorageScanner;

    /**
     * Member variable for storing scanner listener object
     */
    private IUsbManagerListener mScannerListener;

    /**
     * Member variable for storing active playing storage volume info object
     */
    private @Nullable StorageVolumeInfo mActivePlayingStorageVolumeInfo;

    /**
     * Member variable for storing active folder browse storage volume info object
     */
    private @Nullable StorageVolumeInfo mActiveFolderBrowseStorageVolumeInfo;

    /**
     * Member variable for storing list of playlist id corresponding to category
     */
    private final SparseArray<CategoryListItem.Id> mCategoryPlaylistMap = new SparseArray<>();

    /**
     * Member variable for storing list of playlist id corresponding to folder
     */
    private final SparseArray<FolderFileListItem.Id> mFolderPlaylistMap = new SparseArray<>();

    /**
     * Member variable for storing list of browse item id
     */
    private final SparseArray<CategoryListItem.Id> mBrowseCategoryListMap = new SparseArray<>();

    /**
     * Member variable for storing list of browse folder item id
     */
    private final SparseArray<FolderFileListItem.Id> mBrowseFolderListMap = new SparseArray<>();

    /**
     * Member variable to store browseContext for playlist
     */
    private BrowseContext mActiveBrowsingContext = new BrowseContext();

    /**
     * Member variable for keeping the playing context
     */
    private BrowseContext mActivePlayingContext = new BrowseContext();

    /**
     * Member variable to store search result
     */
    private List<CategoryListItem> mCategorySearchResult = new ArrayList<>();

    /**
     * Member variable to store folder search result
     */
    private List<FolderFileListItem> mFolderSearchResult = new ArrayList<>();

    /**
     * Member variable to store current folder play list items
     */
    private List<BrowseItem> mBrowseItemList = new ArrayList<>();

    /**
     * Member variable to store Keyword Search Character Candidates result
     */
    private Set<String> mSearchCharacterCandidates = new ArraySet<>();

    /**
     * Member variable to store the instance of UsbScannerListener
     */
    private UsbScannerListener mUsbScannerListener = UsbScannerListener.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaConnectionManager = MediaConnectionManager.getInstance();

    /**
     * Member variable to keep service type
     */
    private int mSourceType;

    /**
     * Member variable to store service type
     */
    private String mServiceType;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping resume playback needed status
     */
    private boolean mResumePlaybackNeeded = false;

    /**
     * Member variable for keeping the instance of DeviceConnectionInfo;
     */
    private DeviceConnectionInfo mDeviceConnectionInfo = null;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the list of content available storage volumes
     */
    private List<StorageVolumeInfo> mAvailableStorageVolumeInfoList = new ArrayList<>();

    /**
     *  Member variable for synchronizing the scan callbacks
     */
    private final Object mScanSyncObject = new Object();

    /**
     *  Member variable for synchronizing the storage volume object usages
     */
    private final Object mVolumeSyncObject = new Object();

    /**
     * Member for keeping the instances of Timer for handling repeated content update
     */
    private Timer mContentUpdateTimer = null;

    /**
     * Member for keeping the list of current playing song Ids
     */
    private List<Integer> mSongIdList = new ArrayList<>();

    /**
     * Member for keeping the Folder File Keyword Search Token
     */
    private FolderFileKeywordSearchToken mFolderFileSearchToken = null;

    /**
     * Member for keeping the Category Keyword Search Token
     */
    private CategoryKeywordSearchToken mKeywordSearchToken = null;

    /**
     * Member for keeping the All File Keyword Search Token
     */
    private FolderFileKeywordSearchToken mAllFileSearchToken = null;

    /**
     * Member variable to store usb port Id
     */
    private String mUsbPortId;

    /**
     * Member variable to store last usb id
     */
    private String mLastDeviceId = null;

    /**
     * @brief Default Constructor
     */
    public UsbScannerInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Function called when device is mounted
     * @param storageVolumeInfo : Device details
     */
    @Override
    public void onMounted(@NonNull StorageVolumeInfo storageVolumeInfo) {
        TraceLog.entryLog();
        String portNumber = mUsbScannerListener.getCorrectedPortNo(storageVolumeInfo.getPortNo());
        if (mActivePlayingStorageVolumeInfo == null) {
            mActivePlayingStorageVolumeInfo = storageVolumeInfo;
            mActiveFolderBrowseStorageVolumeInfo = storageVolumeInfo;
            mLastDeviceId = storageVolumeInfo.getId().toString();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_ON_MOUNTD_STORAGE_VOL_INFO,
                    mActivePlayingStorageVolumeInfo.getName()
                            + " mResumePlaybackNeeded " + mResumePlaybackNeeded);
            mDeviceConnectionInfo = new DeviceConnectionInfo(mSourceType);
            mDeviceConnectionInfo.setServiceType(mServiceType);
            mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.MSC);
            mDeviceConnectionInfo.setSerialNumber(storageVolumeInfo.getSerialNo());
            mDeviceConnectionInfo.setDeviceName(storageVolumeInfo.getName());
            mDeviceConnectionInfo.setPortId(portNumber);
            checkForPrevConnection(storageVolumeInfo);
            if (!mResumePlaybackNeeded) {
                mDatabaseManager.setShuffleStatus(mSourceType, Constants.ShuffleStatus.SHUFFLE_OFF);
                mDatabaseManager.setRepeatStatus(mSourceType, Constants.RepeatStatus.REPEAT_OFF);
                mActivePlayingContext = new BrowseContext();
                TraceLog.log(Log.INFO, TAG, "mActivePlayingContext = "
                        + mActivePlayingContext.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_ON_MOUNTD_ACT_PLAY_CNTXT,
                        mActivePlayingContext.getCategoryType());
                updateResumePlayInfo(INVALID_VALUE, 0, "");
                mCategoryPlaylistMap.clear();
                mFolderPlaylistMap.clear();
                mBrowseCategoryListMap.clear();
                mBrowseFolderListMap.clear();
            }
            mContentUpdateTimer = null;
            MediaServiceManager.getMediaServiceManager().deviceAttached(mDeviceConnectionInfo);
        } else {
            TraceLog.log(Log.INFO, TAG, "onMounted not handled for : "
                    + storageVolumeInfo.getName());
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mActivePlayingStorageVolumeInfo not null "
                            + "not handled for : " + storageVolumeInfo.getName());
        }
        mScannerListener.updateMountStatus(storageVolumeInfo.getId(), MountStatus.MOUNT);
        TraceLog.exitLog();
    }

    /**
     * check if the device id is previously connected
     * @param storageVolumeInfo : Device details
     */
    private  void checkForPrevConnection(@NonNull StorageVolumeInfo storageVolumeInfo) {
        String prevDeviceId = getLastDeviceId();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CHECK_PREVIOUS_CONNECTION, "prevDeviceId : "
                + prevDeviceId + " storageVolumeInfo.getId() : " + storageVolumeInfo.getId().toString());
        if (prevDeviceId != null && prevDeviceId.equals(storageVolumeInfo.getId().toString())) {
            String lastFilePath;
            int lastPlaylistType = getPlayListType(mActivePlayingContext.getCategoryType());
            if (lastPlaylistType == Constants.PlaylistType.FOLDER) {
                FolderFileListItem.Id lastFolderSongId = getLastFolderSongId();
                lastFilePath = getFolderFilePath(storageVolumeInfo.getId(),
                        lastFolderSongId);
            } else {
                CategoryListItem.Id lastCategorySongId = getLastCategorySongId();
                lastFilePath = getCategoryFilePath(storageVolumeInfo.getId(),
                        lastCategorySongId);
            }
            mResumePlaybackNeeded = false;
            if (lastFilePath != null && !TextUtils.isEmpty(lastFilePath)
                    && lastFilePath.equals(getLastFileName())
                    && validateFilePath(lastFilePath)) {
                mResumePlaybackNeeded = true;
            }
        } else {
            mResumePlaybackNeeded = false;
            //Redmine clarification : 33000
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_CHECK_PLAYBACK_STATUS, "mResumePlaybackNeeded : "
                + mResumePlaybackNeeded);
    }

    /**
     * @brief Function called during update in scan progress
     * @param storageVolumeInfo : Device details
     * @param scanInfo : scanning progress information
     */
    @Override
    public void onScanInfoUpdated(@NonNull StorageVolumeInfo storageVolumeInfo, @NonNull ScanInfo scanInfo) {
        TraceLog.entryLog();
        synchronized (mScanSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null
                    && mActivePlayingStorageVolumeInfo.getId().equals(storageVolumeInfo.getId())) {
                TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated mSourceType: " + mSourceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_SCAN_INFO_UPDATD_SRC_TYPE, mSourceType);
                TraceLog.log(Log.INFO, TAG, "ScanInfo: " + scanInfo.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_SCAN_INFO, scanInfo.getScanStatus());
                mScannerListener.onScanInfoUpdated(scanInfo);
            } else {
                TraceLog.log(Log.INFO, TAG, "onScanInfoUpdated handled to update indexing status : "
                        + storageVolumeInfo.getName());
            }
            mScannerListener.updateIndexingStatus(storageVolumeInfo.getId(), scanInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when content is updated
     * @param storageVolumeInfo : Device details
     * @param contentInfo : Updated info
     */
    @Override
    public void onContentUpdated(@NonNull StorageVolumeInfo storageVolumeInfo, @NonNull ContentInfo contentInfo) {
        TraceLog.entryLog();
        synchronized (mScanSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null
                    && mActivePlayingStorageVolumeInfo.getId().equals(storageVolumeInfo.getId())) {
                TraceLog.log(Log.INFO, TAG, "onContentUpdated mSourceType: " + mSourceType);
                TraceLog.log(Log.INFO, TAG, "contentInfo: " + contentInfo.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CONTENT_UPDATE_SRC_TYPE, mSourceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CONTENT_INFO,
                        contentInfo.isExistScannedContent());
                if (contentInfo.isExistScannedContent()) {
                    if (mContentUpdateTimer == null) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CONTENT_UPDATE_READY);
                        TraceLog.log(Log.INFO, Constants.TAG, "Content update timer started...");
                        mContentUpdateTimer = new Timer();
                        TimerTask contentUpdateTimerTask = new TimerTask() {
                            @Override
                            public void run() {
                                TraceLog.log(Log.INFO, Constants.TAG, "Content update timer timeout...");
                                mContentUpdateTimer = null;
                            }
                        };
                        mContentUpdateTimer.schedule(contentUpdateTimerTask, CONTENT_UPDATE_INTERVAL);
                        mScannerListener.onContentUpdate(contentInfo);
                    } else {
                        TraceLog.log(Log.INFO, Constants.TAG, "Content update timer already started");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onContentUpdated not handled for : "
                        + storageVolumeInfo.getName());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when device unmounted
     * @param storageVolumeInfo : Device details
     */
    @Override
    public void onUnmounted(@NonNull StorageVolumeInfo storageVolumeInfo) {
        TraceLog.entryLog();
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null
                    && mActivePlayingStorageVolumeInfo.getId().equals(storageVolumeInfo.getId())) {
                mActivePlayingStorageVolumeInfo = null;
                mActiveFolderBrowseStorageVolumeInfo = null;
                TraceLog.log(Log.INFO, TAG, "onUnmounted mSourceType: " + mSourceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_ON_UNMOUNTD_SRC_TYPE,  mSourceType);
                MediaServiceManager.getMediaServiceManager().deviceDetached(mDeviceConnectionInfo);
                mDeviceConnectionInfo = null;
            } else {
                TraceLog.log(Log.INFO, TAG, "onUnmounted not handled for : "
                        + storageVolumeInfo.getName());
            }
            mScannerListener.updateMountStatus(storageVolumeInfo.getId(), MountStatus.UNMOUNT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when media scanner init completed
     */
    @Override
    public void onScannerInitialized() {
        TraceLog.entryLog();
        mScannerListener.onScannerInitialized();
        TraceLog.exitLog();
    }

    /**
     * @brief Method that initialize UsbScannerInterface
     * @param context : context need to be passed
     * @param listener : listener object
     * @param sourceType : sourceType
     * @param serviceType : serviceType
     * @param portId : port id
     */
    public void init(Context context, IUsbManagerListener listener, int sourceType,
                     String serviceType, String portId) {
        TraceLog.entryLog();
        mSourceType = sourceType;
        mServiceType = serviceType;
        mUsbPortId = portId;
        mActivePlayingContext = mDatabaseManager.getLastBrowseContext(mSourceType);
        mActiveBrowsingContext = mDatabaseManager.getLastBrowseContext(mSourceType);
        mScannerListener = listener;
        mAvailableStorageVolumeInfoList.clear();
        mUsbScannerListener.init(context, mSourceType, this, mUsbPortId);
        mContentManager = UsbScannerListener.getContentManager();
        mStorageScanner = UsbScannerListener.getStorageScanner();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the connection status of the device
     */
    public int getConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return findMountStatus();
    }

    /**
     * @brief Method that de-initialize UsbScannerInterface
     */
    public void destroy() {
        TraceLog.entryLog();
        mUsbScannerListener.destroy(mSourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    public String getDeviceName() {
        TraceLog.entryLog();
        String deviceName = null;
        if (mDeviceConnectionInfo != null) {
            deviceName = mDeviceConnectionInfo.getDeviceName();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getDeviceName mDeviceConnectionInfo");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_DEVICE_NAME,
                "USB getDeviceName:" + deviceName);
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Method to set scan priority
     */
    public void setScanPriority() {
        TraceLog.entryLog();
        synchronized (mVolumeSyncObject) {
            if (mStorageScanner != null && mActivePlayingStorageVolumeInfo != null
                    && mActivePlayingStorageVolumeInfo.getId() != null) {
                mStorageScanner.setCurrentPlayingStorageVolume(mActivePlayingStorageVolumeInfo.getId());
                TraceLog.log(Log.INFO, TAG, "setScanPriority to: "
                        + mActivePlayingStorageVolumeInfo.getName());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_SET_SCAN_PRIORITY,
                        mActivePlayingStorageVolumeInfo.getName());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface setScanPriority mStorageScanner");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : browse list size
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int categoryListItemNum = CATEGORY_LIST_ITEM_EMPTY_SIZE;
        if (browseContext != null) {
            mActiveBrowsingContext = browseContext;
            int categoryType = browseContext.getCategoryType();
            String itemId = browseContext.getItemId();
            CategoryListItem.Id categoryListItemId = getCategoryListItemId(Integer
                    .parseInt(itemId));
            synchronized (mVolumeSyncObject) {
                if (mActivePlayingStorageVolumeInfo != null && categoryListItemId != null
                    && isValidCategory(categoryType)) {
                    categoryListItemNum = mContentManager.findCategoryListItemNum(
                            mActivePlayingStorageVolumeInfo.getId(), categoryListItemId, categoryType);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "UsbScannerInterface getCategoryListSize StorageVolumeInfo");
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "CategoryList item num : " + categoryListItemNum);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CAT_LIST1_ITEM_NUM, categoryListItemNum);
        TraceLog.exitLog();
        return categoryListItemNum;
    }

    /**
     * @brief Function to get browse list size
     * @param categoryListItemId : categoryListItemId
     * @param categoryType : categoryType
     * @return int : browse list size
     */
    public int getCategoryListSize(CategoryListItem.Id categoryListItemId, int categoryType) {
        TraceLog.entryLog();
        int categoryListItemNum = CATEGORY_LIST_ITEM_EMPTY_SIZE;
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null && categoryListItemId != null
                && isValidCategory(categoryType)) {
                categoryListItemNum = mContentManager.findCategoryListItemNum(
                        mActivePlayingStorageVolumeInfo.getId(), categoryListItemId, categoryType);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getCategoryListSize2 StorageVolumeInfo");
            }
        }
        TraceLog.log(Log.INFO, TAG, "CategoryList item num : " + categoryListItemNum);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CAT_LIST2_ITEM_NUM, categoryListItemNum);
        TraceLog.exitLog();
        return categoryListItemNum;
    }

    /**
     * @brief This function is to get category list items
     * @param browseFilter : Filter for browse list
     * @return BrowseList : Browse list items
     */
    public BrowseList getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        BrowseList browseList = null;
        if (browseFilter != null) {
            BrowseContext browseContext = browseFilter.getBrowseContext();
            if (browseContext != null) {
                int startIndex = browseFilter.getStartIndex();
                int itemCount = browseFilter.getItemCount();
                int listType = browseContext.getListType();
                int categoryType = browseContext.getCategoryType();
                String itemId = browseContext.getItemId();
                List<BrowseItem> browseItemList = new ArrayList<>();

                if (listType == Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED
                        || listType == Constants.BrowseListType.BROWSE_ORDER_SORTED) {
                    CategoryListItem.Id categoryListItemId = getCategoryListItemId(Integer
                            .parseInt(itemId));
                    List<CategoryListItem> categoryListItems = null;
                    synchronized (mVolumeSyncObject) {
                        if (mActivePlayingStorageVolumeInfo != null && categoryListItemId != null
                            && isValidCategory(categoryType)) {
                            startIndex++;
                            categoryListItems = mContentManager.findCategoryListItems(
                                    mActivePlayingStorageVolumeInfo.getId(), categoryListItemId, categoryType,
                                    startIndex, itemCount);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_STORAGE_VOL_INFO,
                                    mActivePlayingStorageVolumeInfo.getName());
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CAT_LIST_ITEM_ID,
                                    categoryListItemId.toString());
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface getCategoryListItems mActivePlayingStorageVolumeInfo");
                        }
                    }
                    if (categoryListItems != null) {
                        for (CategoryListItem categoryListItem : categoryListItems) {
                            browseItemList.add(new BrowseItem(String.valueOf(categoryListItem
                                    .getId().hashCode()),
                                    categoryListItem.getTitle(), categoryType));
                            mBrowseCategoryListMap.put(categoryListItem.getId().hashCode(),
                                    categoryListItem.getId());
                        }
                    } else {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_CAT_LIST_ITEMS_IS_NULL);
                    }
                } else if (listType == Constants.BrowseListType.BROWSE_SEARCH) {
                    for (CategoryListItem categoryListItem : mCategorySearchResult) {
                        browseItemList.add(new BrowseItem(String.valueOf(
                                categoryListItem.getId().hashCode()),
                                categoryListItem.getTitle(), categoryType));
                        mBrowseCategoryListMap.put(categoryListItem.getId().hashCode(),
                                categoryListItem.getId());
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list type ");
                }
                browseList = new BrowseList(listType, categoryType, browseItemList);
            }
        }
        TraceLog.exitLog();
        return browseList;
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int size = mBrowseItemList.size();
        mLogUtility.info(MediaServiceLogIds.MEDIA_USB_SCR_GET_TRK_LST_SIZE, String.valueOf(size));
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief This function is to get category list items
     * @return BrowseList : Browse list items
     */
    public BrowseList getCurrentTrackListItems() {
        TraceLog.entryLog();
        BrowseList browseList = null;
        if (mActivePlayingContext != null) {
            BrowseFilter browseFilter = new BrowseFilter(mActivePlayingContext,
                    Constants.DEFAULT_INT_VALUE_ZERO,
                    Constants.DEFAULT_INT_VALUE_ZERO);
            browseList = getCurrentBrowseList(browseFilter);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getCurrentTrackListItems mActivePlayingContext");
        }
        TraceLog.exitLog();
        return browseList;
    }

    /**
     * @brief This function is to get category play list items
     * @param categoryListItemId : categoryListItemId
     * @param categoryType : categoryType
     * @return BrowseList : Browse list items
     */
    public List<MediaListItem> getCategoryPlaylist(CategoryListItem.Id categoryListItemId,
                                           int categoryType) {
        TraceLog.entryLog();
        List<MediaListItem> playlist = new ArrayList<>();
        List<CategoryListItem> categoryListItems = null;
        int itemCount = getCategoryListSize(categoryListItemId, categoryType);
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null && categoryListItemId != null
                && isValidCategory(categoryType)) {
                int startIndex = DEFAULT_START_INDEX;
                TraceLog.log(Log.INFO, TAG, "itemCount : " + itemCount);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_PLIST_ITEM_COUNT, itemCount);
                categoryListItems = mContentManager.findCategoryListItems(
                        mActivePlayingStorageVolumeInfo.getId(), categoryListItemId, categoryType,
                        startIndex, itemCount);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_PLIST_STORAGE_VOL_INFO,
                        mActivePlayingStorageVolumeInfo.getName());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_PLIST_ITEM_ID,
                        categoryListItemId.toString());
                mBrowseCategoryListMap.put(categoryListItemId.hashCode(), categoryListItemId);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getCategoryListItems mActivePlayingStorageVolumeInfo");
            }
        }
        if (categoryListItems != null) {
            mBrowseItemList.clear();
            mSongIdList.clear();
            for (CategoryListItem categoryListItem : categoryListItems) {
                mCategoryPlaylistMap.put(categoryListItem.getId().hashCode(),
                        categoryListItem.getId());
                playlist.add(new MediaListItem(categoryListItem.getId().hashCode(), null));
                mBrowseItemList.add(new BrowseItem(
                        String.valueOf(categoryListItem.getId()
                                .hashCode()), categoryListItem.getTitle(),
                        categoryType));
                mSongIdList.add(categoryListItem.getId().hashCode());
            }
        }
        TraceLog.log(Log.INFO, TAG, " getCategoryPlaylist: "
                + mBrowseItemList.size());
        return playlist;
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    public int getRootFolderListSize() {
        TraceLog.entryLog();
        mAvailableStorageVolumeInfoList.clear();
        List<StorageVolumeInfo> storageVolumeInfoList = findMountedVolumes();
        for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfoList) {
            if (mContentManager.findFileNum(storageVolumeInfo.getId(),
                    ContentManager.FOLDERFILELIST_ROOT_ID) > Constants.DEFAULT_INT_VALUE_ZERO) {
                mAvailableStorageVolumeInfoList.add(storageVolumeInfo);
            }
        }
        TraceLog.log(Log.INFO, TAG, "Actual mounted volume size : " + storageVolumeInfoList.size());
        TraceLog.log(Log.INFO, TAG, "Filtered mounted volume size : " + mAvailableStorageVolumeInfoList.size());
        TraceLog.exitLog();
        return mAvailableStorageVolumeInfoList.size();
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Root folder size : " + mAvailableStorageVolumeInfoList.size());
        if (index < mAvailableStorageVolumeInfoList.size()) {
            mActiveFolderBrowseStorageVolumeInfo = mAvailableStorageVolumeInfoList.get(index);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Function to handle the selection of song from folder category
     */
    public void onSelectSongFromFolder() {
        TraceLog.entryLog();
        mActivePlayingStorageVolumeInfo = mActiveFolderBrowseStorageVolumeInfo;
        setScanPriority();
        TraceLog.entryLog();
    }

    /**
     * @brief Function to get folder file list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : folder file list size
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int folderListItemNum = CATEGORY_LIST_ITEM_EMPTY_SIZE;
        if (browseContext != null) {
            mActiveBrowsingContext = browseContext;
            String itemId = browseContext.getItemId();
            FolderFileListItem.Id folderFileListItemId = getFolderFileListItemId(Integer
                    .parseInt(itemId));
            synchronized (mVolumeSyncObject) {
                if (mActiveFolderBrowseStorageVolumeInfo != null && folderFileListItemId != null) {
                    if (browseContext.getCategoryType() == Constants.BrowseCategory.BROWSE_FOLDER) {
                        TraceLog.log(Log.INFO, TAG, "getFolderListSize Folders");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE);
                        folderListItemNum = mContentManager.findFolderFileListItemNum(
                                mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId);
                    } else if (browseContext.getCategoryType()
                            == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                        TraceLog.log(Log.INFO, TAG, "getFolderListSize Folder all songs");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_ALL_SONGS);
                        folderListItemNum = mContentManager.findFileNum(mActiveFolderBrowseStorageVolumeInfo.getId(),
                                folderFileListItemId);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "getFolderListSize Wrong browse context for folder browsing");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_WRONG_BROWSE_CNTXT);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "UsbScannerInterface getFolderListSize mActiveFolderBrowseStorageVolumeInfo,"
                                    + "getFolderListSize folderFileListItemId");
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "folderListItemNum : " + folderListItemNum);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE_LIST_ITEM_NO, folderListItemNum);
        TraceLog.exitLog();
        return folderListItemNum;
    }

    /**
     * @brief Function to get folder file list size
     * @param folderFileListItemId : folderFileListItemId
     * @param categoryType : categoryType
     * @return int : folder file list size
     */
    public int getFolderListSize(FolderFileListItem.Id folderFileListItemId, int categoryType) {
        TraceLog.entryLog();
        int folderListItemNum = CATEGORY_LIST_ITEM_EMPTY_SIZE;
        synchronized (mVolumeSyncObject) {
            if (mActiveFolderBrowseStorageVolumeInfo != null && folderFileListItemId != null) {
                if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER) {
                    TraceLog.log(Log.INFO, TAG, "getFolderListSize Folders");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2);
                    folderListItemNum = mContentManager.findFolderFileListItemNum(
                            mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId);
                } else if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                    TraceLog.log(Log.INFO, TAG, "getFolderListSize Folder all songs");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_ALL_SONGS);
                    folderListItemNum = mContentManager.findFileNum(mActiveFolderBrowseStorageVolumeInfo.getId(),
                            folderFileListItemId);
                } else {
                    TraceLog.log(Log.INFO, TAG, "getFolderListSize Wrong browse context for folder browsing");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_WRONG_BRW_CNTXT);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getFolderListSize2 mActiveFolderBrowseStorageVolumeInfo,"
                                + "getFolderListSize folderFileListItemId");
            }
        }
        TraceLog.log(Log.INFO, TAG, "folderListItemNum : " + folderListItemNum);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_SIZE2_LIST_ITEM_NO, folderListItemNum);
        TraceLog.exitLog();
        return folderListItemNum;
    }


    /**
     * @brief This function is to get category list items
     * @param browseFilter : Filter for browse list
     * @return BrowseList : Browse list items
     */
    public BrowseList getFolderListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        BrowseList browseList =  null;
        if (browseFilter != null) {
            BrowseContext browseContext = browseFilter.getBrowseContext();
            if (browseContext != null) {
                int startIndex = browseFilter.getStartIndex();
                int itemCount = browseFilter.getItemCount();
                int listType = browseContext.getListType();
                int categoryType = browseContext.getCategoryType();
                String itemId = browseContext.getItemId();
                List<BrowseItem> browseItemList = new ArrayList<>();
                if (listType == Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED
                        || listType == Constants.BrowseListType.BROWSE_ORDER_SORTED) {
                    FolderFileListItem.Id folderFileListItemId = getFolderFileListItemId(Integer
                            .parseInt(itemId));
                    List<FolderFileListItem> folderFileListItems = null;
                    synchronized (mVolumeSyncObject) {
                        if (mActiveFolderBrowseStorageVolumeInfo != null && folderFileListItemId != null) {
                            startIndex++;
                            if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER) {
                                TraceLog.log(Log.INFO, TAG, "getFolderListItems  Folders");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS);
                                folderFileListItems = mContentManager.findFolderFileListItems(
                                        mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                                        itemCount);
                            } else if (categoryType
                                    == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                                TraceLog.log(Log.INFO, TAG, "getFolderListItems  Folder all songs");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_ALL_SONGS);
                                folderFileListItems = mContentManager.findFileList(
                                        mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                                        itemCount);
                                TraceLog.log(Log.INFO, TAG, "getFolderListItems Folder items size: "
                                        + folderFileListItems.size());
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_SIZE,
                                        folderFileListItems.size());
                            } else {
                                TraceLog.log(Log.INFO, TAG, "getFolderListItems "
                                        + "Wrong browse context for folder browsing");
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_USB_SCR_GET_FLDR_LIST_ITMS_WRONG_BRW_CNTXT);
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface getFolderListItems mActiveFolderBrowseStorageVolumeInfo,"
                                            + "getFolderListItems folderFileListItemId");
                        }
                    }
                    if (folderFileListItems != null) {
                        for (FolderFileListItem folderFileListItem : folderFileListItems) {
                            String title = getFileNameWithoutExtension(folderFileListItem.getFolderFileKind(),
                                    folderFileListItem.getTitle());
                            browseItemList.add(new BrowseItem(
                                    String.valueOf(folderFileListItem.getFolderFileListItemId()
                                            .hashCode()), title,
                                    folderFileListItem.getFolderFileKind()));
                            mBrowseFolderListMap.put(folderFileListItem.getFolderFileListItemId()
                                    .hashCode(), folderFileListItem.getFolderFileListItemId());
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "UsbScannerInterface getFolderListItems folderFileListItems");
                    }
                } else if (listType == Constants.BrowseListType.BROWSE_SEARCH) {
                    for (FolderFileListItem folderListItem : mFolderSearchResult) {
                        String title = getFileNameWithoutExtension(folderListItem.getFolderFileKind(),
                                folderListItem.getTitle());
                        browseItemList.add(new BrowseItem(String.valueOf(
                                folderListItem.getFolderFileListItemId().hashCode()),
                                title, folderListItem.getFolderFileKind()));
                        mBrowseFolderListMap.put(folderListItem.getFolderFileListItemId().hashCode(),
                                folderListItem.getFolderFileListItemId());
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list type ");
                }
                browseList = new BrowseList(listType, categoryType, browseItemList);
            }
        }
        TraceLog.exitLog();
        return browseList;
    }

    /**
     * @brief Function to get file name without extension
     * @param title : title of the assigning file
     * @param folderKind : kind file or folder
     * @return String : file name from title without extension
     */
    public static String getFileNameWithoutExtension(int folderKind, String title) {
        TraceLog.entryLog();
        String fileName = null;
        if (folderKind == FolderFileKind.FILE && title != null) {
            int position = title.lastIndexOf('.');
            if (position > 0 && position < (title.length() - 1)) {
                // there is a '.' and it's not the first, or last character.
                fileName = title.substring(
                        Constants.DEFAULT_INT_VALUE_ZERO, position);
            }
        } else {
            fileName = title;
        }
        TraceLog.log(Log.INFO, TAG, "getFileNameWithoutExtension Folder  title" + fileName);
        TraceLog.exitLog();
        return fileName;
    }


    /**
     * @brief This function is to get current folder file list items
     * @param browseFilter : Filter for browse list
     * @return BrowseList : Browse list items
     */
    public BrowseList getCurrentFolderFileListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        BrowseList browseList =  null;
        if (browseFilter != null) {
            BrowseContext browseContext = browseFilter.getBrowseContext();
            if (browseContext != null) {
                int startIndex = browseFilter.getStartIndex();
                int itemCount = browseFilter.getItemCount();
                int listType = browseContext.getListType();
                int categoryType = browseContext.getCategoryType();
                String itemId = browseContext.getItemId();
                List<BrowseItem> browseItemList = new ArrayList<>();
                if (listType == Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED
                        || listType == Constants.BrowseListType.BROWSE_ORDER_SORTED) {
                    FolderFileListItem.Id folderFileListItemId = getFolderFileListItemId(Integer
                            .parseInt(itemId));
                    List<FolderFileListItem> folderFileListItems = null;
                    synchronized (mVolumeSyncObject) {
                        if (mActiveFolderBrowseStorageVolumeInfo != null && folderFileListItemId != null) {
                            startIndex++;
                            if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER) {
                                TraceLog.log(Log.INFO, TAG, "getCurrentFolderFileListItems Folders");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS);
                                folderFileListItems = mContentManager.findFolderFileListItems(
                                        mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                                        itemCount);
                            } else if (categoryType
                                    == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                                TraceLog.log(Log.INFO, TAG, "getCurrentFolderFileListItems Folder all songs");
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_ALL_SONGS);
                                folderFileListItems = mContentManager.findFileList(
                                        mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                                        itemCount);
                                TraceLog.log(Log.INFO, TAG, "getCurrentFolderFileListItems Folder items size: "
                                        + folderFileListItems.size());
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_SIZE,
                                        folderFileListItems.size());
                            } else {
                                TraceLog.log(Log.INFO, TAG, "getCurrentFolderFileListItems"
                                        + " Wrong browse context for folder browsing");
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_USB_SCR_GET_CUR_FLDR_LIST_ITMS_WRONG_BRW_CNTXT);
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface getCurrentFolderFileListItems"
                                            + " mActiveFolderBrowseStorageVolumeInfo, folderFileListItemId");
                        }
                    }
                    if (folderFileListItems != null) {
                        for (FolderFileListItem folderFileListItem : folderFileListItems) {
                            String title = getFileNameWithoutExtension(folderFileListItem.getFolderFileKind(),
                                    folderFileListItem.getTitle());
                            if (folderFileListItem.getFolderFileKind() == FolderFileKind.FILE) {
                                browseItemList.add(new BrowseItem(
                                        String.valueOf(folderFileListItem.getFolderFileListItemId()
                                                .hashCode()), title,
                                        folderFileListItem.getFolderFileKind()));
                            }
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "UsbScannerInterface getCurrentFolderFileListItems folderFileListItems");
                    }
                }
                browseList = new BrowseList(listType, categoryType, browseItemList);
            }
        }
        TraceLog.exitLog();
        return browseList;
    }

    /**
     * @brief This function is to get current folder file list items
     * @param browseFilter : Filter for browse list
     * @return BrowseList : Browse list items
     */
    private BrowseList getCurrentBrowseList(BrowseFilter browseFilter) {
        BrowseContext browseContext = browseFilter.getBrowseContext();
        TraceLog.log(Log.INFO, TAG, "Current Folder items size: "
                + mBrowseItemList.size());
        return new BrowseList(browseContext.getListType(),
                browseContext.getCategoryType(), mBrowseItemList);
    }

    /**
     * @brief This function is to get all folder playlist list items
     * @param folderFileListItemId : folderFileListItemId
     * @param categoryType : categoryType
     * @return List<MediaListItem/> : media list items
     */
    public List<MediaListItem> getFolderPlaylist(FolderFileListItem.Id folderFileListItemId,
                                         int categoryType) {
        TraceLog.entryLog();
        List<MediaListItem> playlist = new ArrayList<>();
        List<FolderFileListItem> folderFileListItems = null;
        int itemCount = getFolderListSize(folderFileListItemId, categoryType);
        synchronized (mVolumeSyncObject) {
            if (mActiveFolderBrowseStorageVolumeInfo != null && folderFileListItemId != null) {
                int startIndex = DEFAULT_START_INDEX;
                if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER) {
                    TraceLog.log(Log.INFO, TAG, "getFolderPlaylist Folders");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_PLIST);
                    folderFileListItems = mContentManager.findFolderFileListItems(
                            mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                            itemCount);
                } else if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                    TraceLog.log(Log.INFO, TAG, "getFolderPlaylist Folder all songs");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_ALL_SONGS,
                            "Folder all songs ");
                    folderFileListItems = mContentManager.findFileList(
                            mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId, startIndex,
                            itemCount);
                    TraceLog.log(Log.INFO, TAG, "getFolderPlaylist Folder items size: "
                            + folderFileListItems.size());
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_ITEM_SIZE,
                            folderFileListItems.size());
                } else {
                    TraceLog.log(Log.INFO, TAG, "getFolderPlaylist Wrong browse context for folder browsing");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_PLIST_WRONG_BRW_CNTXT);
                }
                mBrowseFolderListMap.put(folderFileListItemId.hashCode(), folderFileListItemId);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getFolderPlaylist mActiveFolderBrowseStorageVolumeInfo"
                                + ", folderFileListItemId");
            }
        }
        if (folderFileListItems != null) {
            mBrowseItemList.clear();
            mSongIdList.clear();
            for (FolderFileListItem folderFileListItem : folderFileListItems) {
                if (folderFileListItem.getFolderFileKind() == FolderFileKind.FILE) {
                    String title = getFileNameWithoutExtension(folderFileListItem.getFolderFileKind(),
                            folderFileListItem.getTitle());
                    mFolderPlaylistMap.put(folderFileListItem.getFolderFileListItemId()
                            .hashCode(), folderFileListItem.getFolderFileListItemId());
                    playlist.add(new MediaListItem(folderFileListItem
                            .getFolderFileListItemId().hashCode(), null));
                    mBrowseItemList.add(new BrowseItem(
                            String.valueOf(folderFileListItem.getFolderFileListItemId()
                                    .hashCode()), title,
                            folderFileListItem.getFolderFileKind()));
                    mSongIdList.add(folderFileListItem.getFolderFileListItemId().hashCode());
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getFolderPlaylist folderFileListItems");
        }
        TraceLog.log(Log.INFO, TAG, "Current Folder items size: "
                + mBrowseItemList.size());
        TraceLog.exitLog();
        return playlist;
    }

    /**
     * @brief This function provides currently playing playlist
     * @return List : MediaList to UsbManager
     */
    public List<MediaListItem> getPlayList() {
        TraceLog.entryLog();
        List<MediaListItem> playlist =  new ArrayList<>();
        int songCount = 0;
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null) {
                songCount = mContentManager.findFileNum(mActivePlayingStorageVolumeInfo.getId(),
                        ContentManager.FOLDERFILELIST_ROOT_ID);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getPlayList mActivePlayingStorageVolumeInfo");
            }
            if (songCount != 0) {
                List<FolderFileListItem> list;
                list = mContentManager.findFileList(
                        mActivePlayingStorageVolumeInfo.getId(), ContentManager.FOLDERFILELIST_ROOT_ID,
                        DEFAULT_START_INDEX, songCount);
                TraceLog.log(Log.INFO, TAG, "Playlist size: " + list.size());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_PLAYLIST_SIZE, list.size());
                mFolderPlaylistMap.clear();
                for (FolderFileListItem folderFileListItem:list) {
                    FolderFileListItem.Id id  = folderFileListItem.getFolderFileListItemId();
                    playlist.add(new MediaListItem(id.hashCode(), null));
                    mFolderPlaylistMap.put(id.hashCode(), id);
                }
            }
        }
        TraceLog.exitLog();
        return playlist;
    }


    /**
     * @brief This function returns the file path for the given index in the browse list
     * @param songId : song Id
     * @param playlistType : playlist type
     * @return String : file path
     */
    public String findFilePath(int songId, int playlistType) {
        TraceLog.entryLog();
        String filePath;
        StorageVolumeInfo.Id volumeId = null;
        if (mActivePlayingStorageVolumeInfo != null) {
            volumeId = mActivePlayingStorageVolumeInfo.getId();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface findFilePath mActivePlayingStorageVolumeInfo");
        }
        if (playlistType == Constants.PlaylistType.CATEGORY) {
            CategoryListItem.Id categorySongId
                    = mCategoryPlaylistMap.get(songId);
            filePath = getCategoryFilePath(volumeId, categorySongId);
        } else {
            FolderFileListItem.Id folderSongId
                    = mFolderPlaylistMap.get(songId);
            filePath = getFolderFilePath(volumeId, folderSongId);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_FIND_FILE_PATH, filePath);
        TraceLog.exitLog();
        return filePath;
    }

    /**
     * @brief This function is to get search items
     * @param searchString : keyword for search
     * @param categoryType : category in which search has to be done
     * @return BrowseList : Browse list items
     */
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        int returnVal = 0;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE_VALUES,
                "category type: " + categoryType + "searchString:" + searchString);
        TraceLog.log(Log.INFO, TAG, "getSearchItemSize category type: "
                + categoryType + "getSearchItemSize searchString:" + searchString);
        if (searchString != null) {
            synchronized (mVolumeSyncObject) {
                switch (categoryType) {
                    case Constants.BrowseCategory.BROWSE_FOLDER:
                    case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                        returnVal = mFolderSearchResult.size();
                        break;
                    default:
                        returnVal = mCategorySearchResult.size();
                        break;
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getSearchItemSize searchString : " + searchString);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_SEARCH_ITEM_SIZE,
                returnVal);
        TraceLog.log(Log.INFO, TAG, "getSearchItemSize: " + returnVal);
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates: "
                + mSearchCharacterCandidates.toString());
        String availableChars = Constants.DEFAULT_SEARCH_CHARACTER_CANDIDATES;
        StringBuilder stringBuilder = new StringBuilder();
        for (String character : mSearchCharacterCandidates) {
            TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates Character: "
                    + character);
            TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates character.charAt(0): "
                    + character.charAt(Constants.DEFAULT_INT_VALUE_ZERO));
            stringBuilder.append(character.charAt(DEFAULT_INT_VALUE_ZERO));
            availableChars = stringBuilder.toString();
        }

        TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates: "
                +  availableChars);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_SEARCH_CHARA_CANDIDATES, availableChars);
        TraceLog.exitLog();
        return availableChars;
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        int currentCategory = mActiveBrowsingContext.getCategoryType();
        TraceLog.log(Log.INFO, TAG, "getAbcIndexTable category type: " + currentCategory);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_ABC_CAT_TYPE, currentCategory);
        List<SectionIndex> sectionIndices
                = null;
        List<AbcSectionIndex> parcelableSectionIndices = null;

        synchronized (mVolumeSyncObject) {
            switch (currentCategory) {
                case Constants.BrowseCategory.BROWSE_FOLDER:
                    if (mActiveFolderBrowseStorageVolumeInfo != null) {
                        FolderFileListItem.Id folderParentId = getFolderFileListItemId(Integer
                                .parseInt(mActiveBrowsingContext.getItemId()));
                        sectionIndices = mContentManager.findFolderFileListSectionIndexes(
                                mActiveFolderBrowseStorageVolumeInfo.getId(), folderParentId);
                    }  else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mActiveFolderBrowseStorageVolumeInfo");
                    }
                    break;
                case Constants.BrowseCategory.BROWSE_ALBUM:
                case Constants.BrowseCategory.BROWSE_ARTIST:
                case Constants.BrowseCategory.BROWSE_GENRE:
                case Constants.BrowseCategory.BROWSE_PLAYLIST:
                case Constants.BrowseCategory.BROWSE_SONGS:
                    if (mActivePlayingStorageVolumeInfo != null) {
                        CategoryListItem.Id categoryParentId = getCategoryListItemId(Integer.parseInt(
                                mActiveBrowsingContext.getItemId()));
                        sectionIndices = mContentManager.findCategoryListSectionIndexes(
                                mActivePlayingStorageVolumeInfo.getId(), categoryParentId, currentCategory);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mActivePlayingStorageVolumeInfo");
                    }
                    break;
                default:
                    break;
            }
        }
        if (sectionIndices != null) {
            for (int i = 0; i < sectionIndices.size(); i++) {
                TraceLog.log(Log.INFO, TAG, "SectionIndex section: "
                        + sectionIndices.get(i).getSection());
                TraceLog.log(Log.INFO, TAG, "SectionIndex index: "
                        + sectionIndices.get(i).getIndex());
            }

            int count =  sectionIndices.size();
            if (count != 0) {
                parcelableSectionIndices =  new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    parcelableSectionIndices.add(i, new AbcSectionIndex(sectionIndices.get(i)
                            .getSection(), sectionIndices.get(i).getIndex()));
                }
            }
        }

        TraceLog.exitLog();
        return parcelableSectionIndices;
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_INTERFACE_EXIT_BROWSE);
        mActiveFolderBrowseStorageVolumeInfo = mActivePlayingStorageVolumeInfo;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get parent id
     * @param itemId : Id of parent category
     * @return CategoryListItem.Id : Id of category list item
     */
    public CategoryListItem.Id getCategoryListItemId(int itemId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " parentCategoryId" + itemId);
        CategoryListItem.Id categoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
        TraceLog.log(Log.INFO, TAG, " mBrowseCategoryListMap size" + mBrowseCategoryListMap.size());
        if (itemId != Constants.INVALID_VALUE) {
            categoryListItemId = mBrowseCategoryListMap.get(itemId);
            if (categoryListItemId == null) {
                categoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
                TraceLog.log(Log.INFO, TAG, "Wrong parentCategoryId");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getCategoryListItemId categoryListItemId");
            } else {
                TraceLog.log(Log.INFO, TAG, "getCategoryListItemId Browse: Id retrieved "
                        + categoryListItemId.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_LIST_ITM_ID,
                        categoryListItemId.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getCategoryListItemId ROOT ID");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_LIST_ITM_ROOT_ID);
        }
        TraceLog.exitLog();
        return categoryListItemId;
    }

    /**
     * @brief Method to get parent id
     * @param itemId : Id of parent category
     * @return FolderFileListItem.Id : Id of category list item
     */
    public FolderFileListItem.Id getFolderFileListItemId(int itemId) {
        TraceLog.entryLog();
        FolderFileListItem.Id folderFileListItemId = ContentManager.FOLDERFILELIST_ROOT_ID;
        TraceLog.log(Log.INFO, TAG, " parentCategoryId" + itemId);
        TraceLog.log(Log.INFO, TAG, " mBrowseFolderListMap size" + mBrowseFolderListMap.size());
        if (itemId != Constants.INVALID_VALUE) {
            folderFileListItemId = mBrowseFolderListMap.get(itemId);
            if (folderFileListItemId == null) {
                folderFileListItemId = ContentManager.FOLDERFILELIST_ROOT_ID;
                TraceLog.log(Log.INFO, TAG, "Wrong parentCategoryId");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getFolderFileListItemId folderFileListItemId");
            } else {
                TraceLog.log(Log.INFO, TAG, "getFolderFileListItemId Browse: Id retrieved "
                        + folderFileListItemId.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_FILE_LIST_ITM_ID,
                        folderFileListItemId.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getFolderFileListItemId ROOT ID");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_FILE_LIST_ITM_ROOT_ID);
        }
        TraceLog.exitLog();
        return folderFileListItemId;
    }

    /**
     * @brief Method to get if resume playback is needed
     * @return boolean : Is resume playback needed
     */
    public boolean isResumePlaybackNeeded() {
        TraceLog.log(Log.INFO, Constants.TAG,
                "mResumePlaybackNeeded: " + mResumePlaybackNeeded);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_RESUME_NEED, mResumePlaybackNeeded);
        return mResumePlaybackNeeded;
    }

    /**
     * @brief Method to get Active playing context
     * @return BrowseContext : Active playing context
     */
    public BrowseContext getActivePlayingContext() {
        return mActivePlayingContext;
    }

    /**
     * @brief Method to get Active browsing context
     * @return BrowseContext : Active browsing context
     */
    public BrowseContext getActiveBrowsingContext() {
        return mActiveBrowsingContext;
    }

    /**
     * @brief Method to get folder parent id
     * @return FolderFileListItem.Id : Id of folder list item
     */
    public FolderFileListItem.Id getLastFolderFileListId() {
        TraceLog.entryLog();
        FolderFileListItem.Id folderFileListItemId = null;
        try {
            folderFileListItemId = mDatabaseManager.getLastFolderFileListItemId(mSourceType);
        } catch (IOException | ClassNotFoundException exception) {
            TraceLog.exceptionLog("getLastFolderFileListId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_FLDR_FILE_LIST_ID_EXCEPTION,
                    exception.getMessage());
        }
        if (folderFileListItemId == null) {
            folderFileListItemId = ContentManager.FOLDERFILELIST_ROOT_ID;
        }
        TraceLog.log(Log.INFO, Constants.TAG, "folderFileListItemId: "
                + folderFileListItemId);
        TraceLog.log(Log.INFO, Constants.TAG, "folderFileListItemId:hashCode "
                + folderFileListItemId.hashCode());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_FLDR_FILE_LIST_ID_HASHCODE,
                folderFileListItemId.hashCode());
        TraceLog.exitLog();
        return folderFileListItemId;
    }

    /**
     * @brief Method to get category parent id
     * @return CategoryListItem.Id : Id of category list item
     */
    public CategoryListItem.Id getLastCategoryFileListId() {
        TraceLog.entryLog();
        CategoryListItem.Id categoryListItemId = null;
        try {
            categoryListItemId = mDatabaseManager.getLastCategoryListItemId(mSourceType);
        } catch (IOException | ClassNotFoundException exception) {
            TraceLog.exceptionLog("getLastCategoryFileListId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_CAT_FILE_LIST_ID_EXCEPTION,
                    exception.getMessage());
        }
        if (categoryListItemId == null) {
            categoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
        }
        TraceLog.log(Log.INFO, Constants.TAG, "categoryListItemId: "
                + categoryListItemId);
        TraceLog.log(Log.INFO, Constants.TAG, "categoryListItemId: hashCode "
                + categoryListItemId.hashCode());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_CAT_FILE_LIST_ITEM_ID_HASHCODE,
                categoryListItemId.hashCode());
        TraceLog.exitLog();
        return categoryListItemId;
    }

    /**
     *  @brief Method to update resume play info
     * @param lastSongId : last song id
     * @param lastPlayPosition : last song position
     * @param lastFilename : last file name
     */
    public void updateResumePlayInfo(int lastSongId, int lastPlayPosition, String lastFilename) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_UPDATE_RESUME_PLAYBK_INFO_LAST_SONG_INFO,
                new Integer[] {lastSongId, lastPlayPosition});
        TraceLog.log(Log.INFO, Constants.TAG, "last song Id: " + lastSongId);
        TraceLog.log(Log.INFO, Constants.TAG, "last time position: " + lastPlayPosition);
        String currentActivePortId = MediaCommonData.getMediaCommonData()
                .getCurrentActiveUsbPortId(mSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_UPDATE_RESUME_PLAYBK_INFO_LAST_FILE_NAME,
                "lastFilename: " + lastFilename + " currentActivePortId: " + currentActivePortId
                        + "mUsbPortId" + mUsbPortId);
        if (mActivePlayingContext != null) {
            setLastDeviceId(mLastDeviceId);
            setLastTimePosition(lastPlayPosition);
            setLastBrowseContext(mActivePlayingContext);
            setLastFileName(lastFilename);
            int lastPlaylistType = getPlayListType(mActivePlayingContext.getCategoryType());
            if (lastPlaylistType == Constants.PlaylistType.FOLDER) {
                FolderFileListItem.Id lastFolderBrowseItemId
                        = getFolderFileListItemId(Integer.parseInt(mActivePlayingContext
                        .getItemId()));
                setLastFolderFileListId(lastFolderBrowseItemId);
                setLastFolderSongId(getFolderSongItemId(lastSongId));
            } else {
                CategoryListItem.Id lastCategoryBrowseItemId
                        = getCategoryListItemId(Integer.parseInt(mActivePlayingContext
                        .getItemId()));
                setLastCategoryFileListId(lastCategoryBrowseItemId);
                setLastCategorySongId(getCategorySongId(lastSongId));
            }
            setLastFileIndex(lastSongId);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface updateResumePlayInfo mActivePlayingContext is null,"
                            + "mSourceType" + mSourceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the playlist type
     * @param categoryType : category type
     * @return int: playlist type
     */
    public int getPlayListType(int categoryType) {
        TraceLog.entryLog();
        int playListType = Constants.PlaylistType.FOLDER;
        if (categoryType != Constants.BrowseCategory.BROWSE_FOLDER_SONG
                && categoryType != Constants.BrowseCategory.BROWSE_FOLDER) {
            playListType = Constants.PlaylistType.CATEGORY;
        }
        TraceLog.log(Log.INFO, Constants.TAG, "playListType = " + playListType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_PLAYLIST_TYPE, playListType);
        TraceLog.exitLog();
        return playListType;
    }

    /**
     * @brief Function to get last file index
     * @return int : last file index
     */
    public int getLastFileIndex() {
        TraceLog.entryLog();
        int lastFileIndex = mDatabaseManager.getLastFileIndex(mSourceType);
        TraceLog.log(Log.INFO, Constants.TAG, "lastFileIndex: " + lastFileIndex);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_INDEX, lastFileIndex);
        TraceLog.exitLog();
        return lastFileIndex;
    }

    /**
     * @brief Function to get last file name
     * @return String : last file name
     */
    public String getLastFileName() {
        TraceLog.entryLog();
        String lastFileName = mDatabaseManager.getLastFileName(mSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_NAME, lastFileName);
        TraceLog.exitLog();
        return lastFileName;
    }

    /**
     * @brief Function to get last time position
     * @return int : last time position
     */
    public int getLastTimePosition() {
        TraceLog.entryLog();
        int lastTimePosition = mDatabaseManager.getLastTimePosition(mSourceType);
        TraceLog.log(Log.INFO, Constants.TAG, "lastTimePosition: " + lastTimePosition);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_TIME_POS, lastTimePosition);
        TraceLog.exitLog();
        return lastTimePosition;
    }

    /**
     * @brief Function to get last browse context
     * @return String : last file name
     */
    public BrowseContext getLastBrowseContext() {
        TraceLog.entryLog();
        BrowseContext browseContext = mDatabaseManager.getLastBrowseContext(mSourceType);
        TraceLog.log(Log.INFO, Constants.TAG, "browseContext: " + browseContext.toString());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_BR_CONTEXT, browseContext.toString());
        TraceLog.exitLog();
        return browseContext;
    }

    /**
     * This method is called to get the connection status from custom scanner of the device and
     * convert to media service connection type
     * @return int : Usb connection status
     */
    private int findMountStatus() {
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        int mountStatus = MountStatus.UNMOUNT;
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null) {
                mountStatus = mContentManager.findMountStatus(mActivePlayingStorageVolumeInfo.getId());
            }
        }
        TraceLog.log(Log.INFO, TAG, "getConnectionStatus " + connectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_FIND_MOUNT_CONN_STATUS, connectionStatus);
        // Converting this status to media service
        if (mountStatus == MountStatus.MOUNT) {
            connectionStatus = Constants.ConnectionStatus.CONNECTED;
        }
        return connectionStatus;
    }

    /**
     * @brief This function returns the file path for the given id in the category list
     * @param id : device id
     * @param categoryItemId : category item id
     * @return String : file path
     */
    private String getCategoryFilePath(StorageVolumeInfo.Id id, CategoryListItem.Id categoryItemId) {
        TraceLog.entryLog();
        String filePath = null;
        if (id != null && categoryItemId != null) {
            if (!categoryItemId.equals(ContentManager.CATEGORYLIST_ROOT_ID)) {
                try {
                    filePath = mContentManager.findFilePath(id, categoryItemId);
                    TraceLog.log(Log.INFO, TAG, "getCategoryFilePath lastCategorySongId hashcode:"
                            + categoryItemId.hashCode());
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH_LAST_SONG_ID_HASH_CODE,
                            categoryItemId.hashCode());
                } catch (IllegalArgumentException e) {
                    TraceLog.exceptionLog("getCategoryFilePath IllegalArgumentException", e);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getFolderFilePath Invalid category song id");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH_CATG_ROOT_ID_HASH_CODE,
                        ContentManager.CATEGORYLIST_ROOT_ID.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Can't find song item");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getCategoryFilePath StorageVolumeInfo, categoryItemId");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_FILE_PATH, filePath);
        TraceLog.exitLog();
        return filePath;
    }

    /**
     * @brief This function returns the file path for the given id in the folder list
     * @param id ; device id
     * @param folderItemId : folder item id
     * @return String: file path
     */
    private String getFolderFilePath(StorageVolumeInfo.Id id, FolderFileListItem.Id folderItemId) {
        TraceLog.entryLog();
        String filePath = null;
        if (id != null && folderItemId != null) {
            if (!folderItemId.equals(ContentManager.FOLDERFILELIST_ROOT_ID)) {
                try {
                    TraceLog.log(Log.INFO, TAG, "getFolderFilePath lastFolderSongId ID:"
                            + folderItemId.getId() + "hashcode" + folderItemId.hashCode());
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH_LAST_SONG_ID_HASH_CODE,
                            "StorageVolumeInfo id :" + id + "folderItemId" + folderItemId.getId()
                                    + "hashcode " + folderItemId.hashCode());
                    filePath = mContentManager.findFilePath(id, folderItemId);
                } catch (IllegalArgumentException e) {
                    TraceLog.exceptionLog("getFolderFilePath IllegalArgumentException", e);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getFolderFilePath Invalid folder song id");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH_FOLDER_ROOT_ID_HASH_CODE,
                        ContentManager.FOLDERFILELIST_ROOT_ID.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Can't find song item");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface getFolderFilePath folderItemId");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_FILE_PATH, filePath);
        TraceLog.exitLog();
        return filePath;
    }

    /**
     * @brief Function to get last device Id
     * @return String : last device id
     */
    private String getLastDeviceId() {
        TraceLog.entryLog();
        String lastDeviceId = mDatabaseManager.getLastDeviceId(mSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_DEV_ID_TO_HMI, lastDeviceId);
        TraceLog.exitLog();
        return lastDeviceId;
    }

    /**
     * @brief Function to set last deviceId to database
     * @param lastDeviceId : device ID
     */
    private void setLastDeviceId(String lastDeviceId) {
        long result = mDatabaseManager.setLastDeviceId(mSourceType, lastDeviceId);
        if (result != DATABASE_UPDATE_FAILED) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_DEV_ID_FROM_HMI, lastDeviceId);
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_DEV_ID_FROM_HMI_DB_SET_FAILED,
                    lastDeviceId);
        }
    }

    /**
     * @brief Function to set last file to database
     * @param lastFileIndex : index of last file
     */
    private void setLastFileIndex(int lastFileIndex) {
        long result = mDatabaseManager.setLastFileIndex(mSourceType, lastFileIndex);
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG, "setLastFileIndex: value set to DB "
                    + lastFileIndex);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_INDEX_FROM_HMI, lastFileIndex);
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_INDEX_FROM_HMI_DB_SET_FAILED,
                    lastFileIndex);
        }
    }

    /**
     * @brief Function to set last browse context to database
     */
    private void setLastBrowseContext(BrowseContext lastBrowseContext) {
        if (lastBrowseContext != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "lastBrowseContext = "
                    + lastBrowseContext.toString());
            long result = mDatabaseManager.setLastBrowseContext(mSourceType, lastBrowseContext);
            if (result != DATABASE_UPDATE_FAILED) {
                TraceLog.log(Log.INFO, Constants.TAG, "setLastBrowseContext: value set to DB ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_BR_CONTEXT_FROM_HMI,
                        lastBrowseContext.getCategoryType());
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_BR_CONTEXT_FROM_HMI,
                        lastBrowseContext.getListType());
            }
        }
    }

    /**
     * @brief Function to set last time position to database
     * @param lastTimePosition : last time position of last file
     */
    private void setLastTimePosition(int lastTimePosition) {
        long result = mDatabaseManager.setLastTimePosition(mSourceType, lastTimePosition);
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG,
                    "setLastTimePosition: value set to DB " + lastTimePosition);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_TIME_POS_FROM_HMI, lastTimePosition);
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_TIME_POS_FROM_HMI_DB_SET_FAILED,
                    lastTimePosition);
        }
    }

    /**
     * @brief Function to set last file name to database
     * @param lastFileName : last file name
     */
    private void setLastFileName(String lastFileName) {
        long result = mDatabaseManager.setLastFileName(mSourceType, lastFileName);
        if (result != DATABASE_UPDATE_FAILED) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_NAME_FROM_HMI, lastFileName);
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FILE_NAME_FROM_HMI_DB_SET_FAILED, lastFileName);
        }
    }

    /**
     * @brief Method to set the last file list id
     * @param folderId : folder Id
     */
    private void setLastFolderFileListId(FolderFileListItem.Id folderId) {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        try {
            result = mDatabaseManager.setLastFolderListItemId(mSourceType, folderId);
        } catch (IOException exception) {
            TraceLog.exceptionLog("setLastFolderFileListId : ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI_EXCEPTN,
                    exception.getMessage());
        }
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG, "setLastFolderFileListId: value set to DB "
                    + folderId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI,
                    folderId.hashCode());
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_FILE_LIST_ID_FROM_HMI_DB_SET_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the last category file list id
     * @param categoryId : category Id
     */
    private void setLastCategoryFileListId(CategoryListItem.Id categoryId) {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        try {
            result = mDatabaseManager.setLastCategoryListItemId(mSourceType, categoryId);
        } catch (IOException exception) {
            TraceLog.exceptionLog("setLastCategoryFileListId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI_EXCEPTN,
                    exception.getMessage());
        }
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG, "setLastCategoryFileListId: value set to DB "
                    + categoryId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI,
                    categoryId.hashCode());
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_FILE_LIST_ID_FROM_HMI_DB_SET_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get category song id
     * @return CategoryListItem.Id : Id of category song
     */
    public CategoryListItem.Id getLastCategorySongId() {
        TraceLog.entryLog();
        CategoryListItem.Id categoryListItemId = null;
        try {
            categoryListItemId = mDatabaseManager.getLastCategorySongId(mSourceType);
        } catch (IOException | ClassNotFoundException exception) {
            TraceLog.exceptionLog("getLastCategorySongId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_CAT_SONG_ID_EXCEPTION,
                    exception.getMessage());
        }
        TraceLog.log(Log.INFO, Constants.TAG, "categoryListItemId: "
                + categoryListItemId);
        if (categoryListItemId != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "categoryListItemId: hashCode "
                    + categoryListItemId.hashCode());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_CAT_SONG_ID_HASHCODE,
                    categoryListItemId.hashCode());
        }
        TraceLog.exitLog();
        return categoryListItemId;
    }

    /**
     * @brief Method to set the last category song id
     * @param categorySongId : category song Id
     */
    private void setLastCategorySongId(CategoryListItem.Id categorySongId) {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        try {
            result = mDatabaseManager.setLastCategorySongId(mSourceType, categorySongId);
        } catch (IOException exception) {
            TraceLog.exceptionLog("setLastCategorySongId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI_EXCEPTN,
                    exception.getMessage());
        }
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG, "setLastCategorySongId: value set to DB "
                    + categorySongId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI,
                    categorySongId.hashCode());
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_CAT_SONG_ID_FROM_HMI_DB_SET_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get folder song id
     * @return FolderFileListItem.Id : Id of folder song
     */
    public FolderFileListItem.Id getLastFolderSongId() {
        TraceLog.entryLog();
        FolderFileListItem.Id folderFileListItemId = null;
        try {
            folderFileListItemId = mDatabaseManager.getLastFolderSongId(mSourceType);
        } catch (IOException | ClassNotFoundException exception) {
            TraceLog.exceptionLog("getLastFolderSongId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_FLDR_SONG_ID_EXCEPTION,
                    exception.getMessage());
        }
        TraceLog.log(Log.INFO, Constants.TAG, "folderFileListItemId: " + folderFileListItemId);
        if (folderFileListItemId != null) {
            TraceLog.log(Log.INFO, Constants.TAG, "folderFileListItemId:hashCode "
                    + folderFileListItemId.hashCode());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_LAST_FLDR_SONG_ID_HASHCODE,
                    folderFileListItemId.hashCode());
        }
        TraceLog.exitLog();
        return folderFileListItemId;
    }

    /**
     * @brief Method to set the last folder song id
     * @param folderSongId : folder Id
     */
    private void setLastFolderSongId(FolderFileListItem.Id folderSongId) {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        try {
            result = mDatabaseManager.setLastFolderSongId(mSourceType, folderSongId);
        } catch (IOException exception) {
            TraceLog.exceptionLog("setLastFolderSongId: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI_EXCEPTN,
                    exception.getMessage());
        }
        if (result != DATABASE_UPDATE_FAILED) {
            TraceLog.log(Log.INFO, Constants.TAG, "setLastFolderSongId: value set to DB "
                    + folderSongId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI,
                    folderSongId.hashCode());
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_LAST_FOLDER_SONG_ID_FROM_HMI_DB_SET_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Or Stop Search
     * @param categoryType : category Type
     * @param searchStatus : search Status
     * @param searchData : search data
     */
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_START_OR_STOP_SEARCH,
                "categoryType:" + categoryType + "searchStatus:"
                        + searchStatus + "searchData:" + searchData);
        TraceLog.log(Log.INFO, TAG, "categoryType:" + categoryType
                + "searchStatus:" + searchStatus + "searchData:" + searchData);
        switch (searchStatus) {
            case Constants.SearchStatus.SEARCH_START:
                setUpSearchTokens(categoryType);
                updateSearchCharacterCandidates(categoryType, searchData);
                break;
            case Constants.SearchStatus.SEARCH_CHAR_SET:
                updateSearchCharacterCandidates(categoryType, searchData);
                break;
            case Constants.SearchStatus.SEARCH_STOP_DONE:
                updateSearchResult(categoryType, searchData);
                tearDownSearchTokens();
                break;
            case Constants.SearchStatus.SEARCH_STOP_CANCEL:
                tearDownSearchTokens();
                break;
            default:
                break;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_START_OR_STOP_SEARCH_END);
        TraceLog.exitLog();
    }

    /**
     * Method to validate a given file path
     * @param lastFilePath : The file path to be validated.
     * @return : returns true if file path exists.
     */
    public boolean validateFilePath(String lastFilePath) {
        TraceLog.entryLog();
        boolean result = false;
        if (lastFilePath != null && new File(lastFilePath).exists()) {
            result = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_IS_VALID_FILE_PATH, result);
        TraceLog.log(Log.INFO, TAG, "validateFilePath : " + result);
        TraceLog.exitLog();
        return  result;
    }

    /**
     * @brief Function to get mounted volumes for specified port.
     * @return List<StorageVolumeInfo/> : list of storage volumes
     */
    public List<StorageVolumeInfo> findMountedVolumes() {
        TraceLog.entryLog();
        List<StorageVolumeInfo> storageVolumeInfoListForPort = new ArrayList<>();
        List<StorageVolumeInfo> storageVolumeInfos = mContentManager.findMountedVolumes();
        if (!storageVolumeInfos.isEmpty()) {
            for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
                if (storageVolumeInfo != null) {
                    int mediaKind = storageVolumeInfo.getMediaKind();
                    if (mediaKind == MediaKind.USB) {
                        String portNo = mUsbScannerListener.getCorrectedPortNo(storageVolumeInfo.getPortNo());
                        int sourceType = mMediaConnectionManager.getSourceType(portNo);
                        if (sourceType == Constants.SourceType.USB2 || sourceType == Constants.SourceType.USB1) {
                            if (TextUtils.equals(portNo, mUsbPortId)) {
                                TraceLog.log(Log.INFO, TAG, " Volume :" + storageVolumeInfo.getName());
                                TraceLog.log(Log.INFO, TAG, " Port :" + mUsbPortId);
                                storageVolumeInfoListForPort.add(storageVolumeInfo);
                            }
                        } else {
                            //For verification purpose using hub
                            TraceLog.log(Log.INFO, TAG, " Volume :" + storageVolumeInfo.getName());
                            TraceLog.log(Log.INFO, TAG, " Port :" + mUsbPortId);
                            storageVolumeInfoListForPort.add(storageVolumeInfo);
                        }
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, " Volume size :" + storageVolumeInfoListForPort.size());
        TraceLog.exitLog();
        return storageVolumeInfoListForPort;
    }

    /**
     * @brief Function to get current playing list status.
     * @param browseContext : browse context
     * @return boolean : active playing list status.
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        TraceLog.entryLog();
        boolean status = false;
        if (browseContext != null && browseContext.equals(mActivePlayingContext)
                && mActivePlayingStorageVolumeInfo != null
                && mActivePlayingStorageVolumeInfo.equals(mActiveFolderBrowseStorageVolumeInfo)) {
            status = true;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface isCurrentPlayingList browseContext");
        }
        TraceLog.log(Log.INFO, TAG, " status :" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Function to set active storage volume
     * @param storageVolumeInfo : storage volume
     */
    public void setActiveStorageVolume(StorageVolumeInfo storageVolumeInfo) {
        TraceLog.entryLog();
        mActivePlayingStorageVolumeInfo = storageVolumeInfo;
        mActiveFolderBrowseStorageVolumeInfo = storageVolumeInfo;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get scan status of storage volumes
     * @param storageVolumeInfo : storage volume
     * @return int : scan status
     */
    public int getScanStatus(StorageVolumeInfo storageVolumeInfo) {
        TraceLog.entryLog();
        int scanStatus = ScanStatus.PENDING;
        if (storageVolumeInfo != null) {
            scanStatus = mContentManager.findScanInfo(storageVolumeInfo.getId()).getScanStatus();
        }
        TraceLog.exitLog();
        return scanStatus;
    }

    /**
     * @brief Function to get scan status of active storage volumes
     * @return int : scan status
     */
    public int getActiveVolumeScanStatus() {
        TraceLog.entryLog();
        int scanStatus = ScanStatus.PENDING;
        synchronized (mVolumeSyncObject) {
            if (mActivePlayingStorageVolumeInfo != null) {
                scanStatus = mContentManager.findScanInfo(mActivePlayingStorageVolumeInfo.getId()).getScanStatus();
            }
        }
        TraceLog.exitLog();
        return scanStatus;
    }

    /**
     * @brief Function to get media content available status
     * @param storageVolumeInfo : storage volume
     * @return boolean : media available status
     */
    public boolean isMediaContentAvailable(StorageVolumeInfo storageVolumeInfo) {
        TraceLog.entryLog();
        boolean isContentAvailable = false;
        if (storageVolumeInfo != null) {
            int songCount = mContentManager.findFileNum(storageVolumeInfo.getId(),
                    ContentManager.FOLDERFILELIST_ROOT_ID);
            isContentAvailable = (songCount > 0);
        }
        TraceLog.log(Log.INFO, TAG, " isContentAvailable :" + isContentAvailable);
        TraceLog.exitLog();
        return isContentAvailable;
    }

    /**
     * @brief Method to get category song id
     * @param itemId : hash code of category song
     * @return CategoryListItem.Id : Id of category song
     */
    public CategoryListItem.Id getCategorySongId(int itemId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " itemId" + itemId);
        CategoryListItem.Id categoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
        TraceLog.log(Log.INFO, TAG, " mCategoryPlaylistMap size" + mCategoryPlaylistMap.size());
        if (itemId != Constants.INVALID_VALUE) {
            categoryListItemId = mCategoryPlaylistMap.get(itemId);
            if (categoryListItemId == null) {
                categoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
                TraceLog.log(Log.INFO, TAG, "Wrong itemId");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getCategorySongId categoryListItemId");
            } else {
                TraceLog.log(Log.INFO, TAG, "Song: Id retrieved "
                        + categoryListItemId.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_SONG_ID,
                        categoryListItemId.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getCategorySongId ROOT ID");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_CAT_SONG_ROOT_ID);
        }
        TraceLog.exitLog();
        return categoryListItemId;
    }

    /**
     * @brief Method to get folder song id
     * @param itemId : hash code of folder song
     * @return FolderFileListItem.Id : Id of category list item
     */
    public FolderFileListItem.Id getFolderSongItemId(int itemId) {
        TraceLog.entryLog();
        FolderFileListItem.Id folderFileListItemId = ContentManager.FOLDERFILELIST_ROOT_ID;
        TraceLog.log(Log.INFO, TAG, " itemId" + itemId);
        TraceLog.log(Log.INFO, TAG, " mFolderPlaylistMap size" + mFolderPlaylistMap.size());
        if (itemId != Constants.INVALID_VALUE) {
            folderFileListItemId = mFolderPlaylistMap.get(itemId);
            if (folderFileListItemId == null) {
                folderFileListItemId = ContentManager.FOLDERFILELIST_ROOT_ID;
                TraceLog.log(Log.INFO, TAG, "Wrong itemId");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbScannerInterface getFolderSongItemId folderFileListItemId");
            } else {
                TraceLog.log(Log.INFO, TAG, "getFolderSongItemId Browse: Id retrieved "
                        + folderFileListItemId.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FOLDER_SONG_ID,
                        folderFileListItemId.hashCode());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getFolderSongItemId ROOT ID");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_GET_FLDR_SONG_ROOT_ID);
        }
        TraceLog.exitLog();
        return folderFileListItemId;
    }

    /**
     * @brief Method to unregister events for USB service.
     */
    public void unRegisterEvents() {
        TraceLog.entryLog();
        if (mActivePlayingStorageVolumeInfo != null) {
            onUnmounted(mActivePlayingStorageVolumeInfo);
        }
        mUsbScannerListener.unRegisterListeners(mSourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get song index of the given song Id
     * @param songId : song Id of song to be searched
     * @return int : Index of song in the media list
     */
    public int getSongIndexFromId(int songId) {
        TraceLog.entryLog();
        int returnVal = mSongIdList.indexOf(songId);
        String songIndexLogMsg = "UsbScannerInterface getSongIndexFromId songIndex: " + returnVal;
        TraceLog.log(Log.INFO, Constants.TAG, songIndexLogMsg);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SONG_INDEX, songIndexLogMsg);
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief Method to setup search tokens
     * @param categoryType : category Type
     */
    private void setUpSearchTokens(int categoryType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_SETUP_SEARCH_TOKEN_START, categoryType);
        TraceLog.log(Log.INFO, TAG, " category type: " + categoryType);
        FolderFileListItem.Id folderFileListItemId;
        CategoryListItem.Id categoryListItemId;
        synchronized (mVolumeSyncObject) {
            switch (categoryType) {
                case Constants.BrowseCategory.BROWSE_FOLDER:
                    if (mActiveFolderBrowseStorageVolumeInfo != null && mActiveBrowsingContext != null) {
                        folderFileListItemId = getFolderFileListItemId(Integer
                                .parseInt(mActiveBrowsingContext.getItemId()));
                        mFolderFileSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                                mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "UsbScannerInterface setUpSearchTokens mActiveFolderBrowseStorageVolumeInfo");
                    }
                    break;
                case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                    if (mActiveFolderBrowseStorageVolumeInfo != null && mActiveBrowsingContext != null) {
                        folderFileListItemId = getFolderFileListItemId(Integer
                                .parseInt(mActiveBrowsingContext.getItemId()));
                        mAllFileSearchToken = mContentManager.setUpAllFileKeywordSearch(
                                mActiveFolderBrowseStorageVolumeInfo.getId(), folderFileListItemId);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "UsbScannerInterface setUpSearchTokens mActiveFolderBrowseStorageVolumeInfo");
                    }
                    break;
                default:
                    if (mActivePlayingStorageVolumeInfo != null && mActiveBrowsingContext != null) {
                        categoryListItemId = getCategoryListItemId(Integer
                                .parseInt(mActiveBrowsingContext.getItemId()));
                        mKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(
                                mActivePlayingStorageVolumeInfo.getId(), categoryListItemId,
                                mActiveBrowsingContext.getCategoryType());
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "UsbScannerInterface setUpSearchTokens mActivePlayingStorageVolumeInfo");
                    }
                    break;
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_SETUP_SEARCH_TOKEN_END);
        TraceLog.log(Log.INFO, TAG, "setUpSearchTokens end ");
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to update search character candidates on keystroke
     * @param categoryType : category in which search has to be done
     * @param searchString : keyword for search
     */
    private void updateSearchCharacterCandidates(int categoryType, String searchString) {
        TraceLog.entryLog();
        if (searchString != null) {
            TraceLog.log(Log.INFO, TAG, "updateSearchCharacterCandidates search string: "
                    + searchString + "updateSearchCharacterCandidates category type:" + categoryType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_UPDT_SRCH_CHAR_CAND_START,
                    "search string: " + searchString + "category type:" + categoryType);
            synchronized (mVolumeSyncObject) {
                switch (categoryType) {
                    case Constants.BrowseCategory.BROWSE_FOLDER:
                        searchFolder(searchString);
                        break;
                    case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                        searchFolderSong(searchString);
                        break;
                    default:
                        if (mKeywordSearchToken != null) {
                            mSearchCharacterCandidates
                                    = mContentManager.findCategoryKeywordSearchCharacterCandidates(
                                    mKeywordSearchToken, searchString);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface updateSearchCharacterCandidates mKeywordSearchToken");
                        }
                        break;
                }
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_UPDT_SRCH_CHAR_CAND_END);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface updateSearchCharacterCandidates searchString : " + searchString);
        }
        TraceLog.exitLog();
    }

    /**
     * This function is to update folder search
     * @param searchString : keyword for search
     */
    private void searchFolder(String searchString) {
        if (mFolderFileSearchToken != null) {
            mSearchCharacterCandidates
                    = mContentManager.findFolderFileKeywordSearchCharacterCandidates(
                    mFolderFileSearchToken, searchString);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface updateSearchCharacterCandidates mFolderFileSearchToken");
        }
    }

    /**
     * This function is to update folder song search
     * @param searchString : keyword for search
     */
    private void searchFolderSong(String searchString) {
        if (mAllFileSearchToken != null) {
            mSearchCharacterCandidates
                    = mContentManager.findAllFileKeywordSearchCharacterCandidates(
                    mAllFileSearchToken, searchString);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface updateSearchCharacterCandidates mAllFileSearchToken");
        }
    }

    /**
     * @brief Method to update search result
     * @param categoryType : category in which search has to be done
     * @param searchString : keyword for search
     */
    private void updateSearchResult(int categoryType, String searchString) {
        TraceLog.entryLog();
        if (searchString != null) {
            mCategorySearchResult.clear();
            mFolderSearchResult.clear();
            TraceLog.log(Log.INFO, TAG, "updateSearchResult search string: "
                    + searchString + "updateSearchResult category type:" + categoryType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_UPDT_SRCH_RESULT_START,
                    "search string : " + searchString + "category type :" + categoryType);
            synchronized (mVolumeSyncObject) {
                switch (categoryType) {
                    case Constants.BrowseCategory.BROWSE_FOLDER:
                        if (mFolderFileSearchToken != null) {
                            if (!searchString.isEmpty()) {
                                mFolderSearchResult =
                                        mContentManager.findFolderFileKeywordSearchList(
                                                mFolderFileSearchToken, searchString);
                            } else {
                                TraceLog.log(Log.WARN, TAG, "BROWSE_FOLDER searchString is empty");
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface updateSearchResult mFolderFileSearchToken");
                        }
                        break;
                    case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                        if (mAllFileSearchToken != null) {
                            if (!searchString.isEmpty()) {
                                mFolderSearchResult =
                                        mContentManager.findAllFileKeywordSearchList(
                                                mAllFileSearchToken, searchString);
                            } else {
                                TraceLog.log(Log.WARN, TAG, "BROWSE_FOLDER_SONG searchString is empty");
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface updateSearchResult mAllFileSearchToken");
                        }
                        break;
                    default:
                        if (mKeywordSearchToken != null) {
                            if (!searchString.isEmpty()) {
                                mCategorySearchResult = mContentManager.findCategoryKeywordSearchList(
                                        mKeywordSearchToken, searchString);
                            } else {
                                TraceLog.log(Log.WARN, TAG, "default searchString is empty");
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "UsbScannerInterface updateSearchResult mKeywordSearchToken");
                        }
                        break;
                }
            }
            TraceLog.log(Log.INFO, TAG, "FolderSearchResult size: " + mFolderSearchResult.size()
                    + "CategorySearchResult size:" + mCategorySearchResult.size());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_UPDT_SRCH_RESULT_END,
                    new Integer[] {mFolderSearchResult.size(), mCategorySearchResult.size()});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbScannerInterface updateSearchResult searchString : " + searchString);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to tear down search tokens
     */
    private void tearDownSearchTokens() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_TEAR_DOWN_SEARCH_TOKEN_START);
        TraceLog.log(Log.INFO, TAG, "tearDownSearchTokens start");
        if (mKeywordSearchToken != null) {
            mContentManager.tearDownCategoryKeywordSearch(mKeywordSearchToken);
            mKeywordSearchToken = null;
        }
        if (mFolderFileSearchToken != null) {
            mContentManager.tearDownFolderFileKeywordSearch(mFolderFileSearchToken);
            mFolderFileSearchToken = null;
        }
        if (mAllFileSearchToken != null) {
            mContentManager.tearDownAllFileKeywordSearch(mAllFileSearchToken);
            mAllFileSearchToken = null;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_TEAR_DOWN_SEARCH_TOKEN_END);
        TraceLog.log(Log.INFO, TAG, "tearDownSearchTokens end");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the requested category is valid.
     * @param category : checks the category of the current item.
     * @return true if the category is valid else returns false.
     */
    private boolean isValidCategory(@Constants.BrowseCategory int category) {
        TraceLog.entryLog();
        boolean isValidCategory = false;
        if (Constants.BrowseCategory.BROWSE_ALBUM == category
                || Constants.BrowseCategory.BROWSE_ARTIST == category
                || Constants.BrowseCategory.BROWSE_GENRE == category
                || Constants.BrowseCategory.BROWSE_PLAYLIST == category
                || Constants.BrowseCategory.BROWSE_SONGS == category) {
            isValidCategory = true;
        }
        TraceLog.log(TAG, "category type : " + category + " isValidCategory : " + isValidCategory);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_SCR_IS_VALID_CATEGORY, isValidCategory);
        TraceLog.entryLog();
        return isValidCategory;
    }
}