/**
 * @file        DatabaseManager.java
 * @brief       DatabaseManager contains methods which carryout basic
 *              requirement of database.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DATABASE_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_FILE_NAME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.List;

/**
 * @brief DatabaseManager contains methods which carryout basic
 *        requirement of database.
 */
public class DatabaseManager {

    /**
     * Member variable to store static instance of DatabaseManager
     */
    private static DatabaseManager sDatabaseManager = new DatabaseManager();

    /**
     * Member variable to store instance of SourceStateTable
     */
    private SourceStateTable mSourceStateTable;

    /**
     * Member variable to store instance of DiagDataTable
     */
    private DiagDataTable mDiagDataTable;

    /**
     * Member variable to store result of database operation
     */
    private long mResult = DATABASE_UPDATE_FAILED;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default Constructor
     */
    private DatabaseManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Static instance getter function
     * @return DatabaseManager: Instance of database manager
     */
    public static DatabaseManager getDatabaseManager() {
        return sDatabaseManager;
    }

    /**
     * @brief Initializer function to initialize Database
     * @param context : Application context
     * @param profileId : Current profile ID
     */
    public void initDb(Context context, int profileId) {
        TraceLog.entryLog();
        //For getting the MediaServiceDatabase reference
        MediaServiceDatabase mediaServiceDatabase = new MediaServiceDatabase(context);
        mSourceStateTable = mediaServiceDatabase.getSourceStateTable();
        mDiagDataTable = mediaServiceDatabase.getDiagDataTable();
        List<SourceState> allSourceState = mSourceStateTable.getAll();
        createSourceState(allSourceState.size());
        List<DiagData> allDiagData = mDiagDataTable.getAll();
        createDiagData(allDiagData.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get last deviceID from database
     * @param source : Source Id
     * @return int : Last deviceID from DB
     */
    public String getLastDeviceId(int source) {
        TraceLog.entryLog();
        String lastDeviceId = DEFAULT_FILE_NAME;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            lastDeviceId = mSourceStateTable.getLastDeviceId(source);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastDeviceId mSourceStateTable");
        }
        TraceLog.exitLog();
        return lastDeviceId;
    }

    /**
     * @brief Function to set last deviceID to database
     * @param source : Source
     * @param lastDeviceId : Last deviceID to be set
     * @return long : Row number in which entry inserted in DB
     */
    public long setLastDeviceId(int source, String lastDeviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setLastDeviceId source : " + source);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_DEV_ID_SRC, source);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_DEV_ID, lastDeviceId);
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            if (sourceState != null) {
                sourceState.setLastDeviceId(lastDeviceId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_STATE_RESET_DATA_COMPLETED,
                        "DatabaseManager setLastDeviceId SourceState resetData completed", sourceState.toString());
                result = mSourceStateTable.insertEntry(sourceState);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager setLastDeviceId sourceState");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastDeviceId mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get last file from database
     * @param source : Source
     * @return int : Last file from DB
     */
    public int getLastFileIndex(int source) {
        TraceLog.entryLog();
        int lastFileIndex = INVALID_VALUE;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            lastFileIndex = mSourceStateTable.getLastFileIndex(source);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastFileIndex mSourceStateTable");
        }
        TraceLog.exitLog();
        return lastFileIndex;
    }

    /**
     * @brief Function to set last file to database
     * @param source : Source
     * @param lastFileIndex : Last file to be set
     * @return long : Row number in which entry inserted in DB
     */
    public long setLastFileIndex(int source, int lastFileIndex) {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            TraceLog.log(Log.INFO, TAG,
                    "setLastFileIndex source : " + source + "lastFile:" + lastFileIndex);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_LAST_FILE_INDEX, new Integer[]{source, lastFileIndex});
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mLastFileIndex = lastFileIndex;
            result = mSourceStateTable.insertEntry(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastFileIndex mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get last time position from database
     * @param source : source
     * @return int : Last time position from DB
     */
    public int getLastTimePosition(int source) {
        TraceLog.entryLog();
        int lastTimePosition = INVALID_VALUE;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            lastTimePosition = mSourceStateTable.getLastTimePosition(source);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastTimePosition mSourceStateTable");
        }
        TraceLog.exitLog();
        return lastTimePosition;
    }

    /**
     * @brief Function to set last time position to database
     * @param source : Source
     * @param lastTimePosition : Last time position to be set
     * @return long : Row number in which entry inserted in DB
     */
    public long setLastTimePosition(int source, int lastTimePosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "setLastTimePosition source : " + source + "lastTimePosition:" + lastTimePosition);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_TIME_POS,
                new Integer[]{source, lastTimePosition});
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mLastTimePosition = lastTimePosition;
            result = mSourceStateTable.insertEntry(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastTimePosition mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get last file name from database
     * @param source : Source Id
     * @return int : Last file name from DB
     */
    public String getLastFileName(int source) {
        TraceLog.entryLog();
        String lastFileName = DEFAULT_FILE_NAME;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            lastFileName = mSourceStateTable.getLastFileName(source);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastFileName mSourceStateTable");
        }
        TraceLog.exitLog();
        return lastFileName;
    }

    /**
     * @brief Function to set last file name to database
     * @param source : Source
     * @param lastFileName : Last file name to be set
     * @return long : Row number in which entry inserted in DB
     */
    public long setLastFileName(int source, String lastFileName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setLastFileName source : " + source);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_FILE_NAME_SRC, source);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_FILE_NAME, lastFileName);
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mLastFileName = lastFileName;
            result = mSourceStateTable.insertEntry(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastFileName mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get shuffle status of source from database
     * @param source : Source
     * @return int : shuffle status
     */
    public int getShuffleStatus(int source) {
        TraceLog.entryLog();
        int shuffleStatus = INVALID_VALUE;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            shuffleStatus = mSourceStateTable.getShuffleStatus(source);
            TraceLog.log(Log.INFO, TAG, "Db shuffle status : " + shuffleStatus + "source:" + source);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_SHUFFLE_STATUS,
                    new Integer[]{source, shuffleStatus});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getShuffleStatus mSourceStateTable");
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to set shuffle status to database
     * @param source : source
     * @param shuffleStatus : repeat status
     * @return long : row number
     */
    public Long setShuffleStatus(int source, int shuffleStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_SHUFFLE_STATUS,
                new Integer[]{source, shuffleStatus});
        TraceLog.log(Log.INFO, TAG, " DB shuffle status:" + shuffleStatus + "source" + source);
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mShuffleStatus = shuffleStatus;
            result = mSourceStateTable.insertEntry(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setShuffleStatus mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get repeat status of source from database
     * @param source : Source
     */
    public int getRepeatStatus(int source) {
        TraceLog.entryLog();
        int repeatStatus = INVALID_VALUE;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            repeatStatus = mSourceStateTable.getRepeatStatus(source);
            TraceLog.log(Log.INFO, TAG, "Db repeat status : " + repeatStatus + "source:" + source);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_REPEAT_STATUS,
                    new Integer[]{source, repeatStatus});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getRepeatStatus mSourceStateTable");
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set shuffle status to database
     * @param source : source
     * @param repeatStatus : repeat status
     * @return long : row number
     */
    public long setRepeatStatus(int source, int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " DB repeat status updated: " + repeatStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_REPEAT_STATUS, repeatStatus);
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mRepeatStatus = repeatStatus;
            result = mSourceStateTable.insertEntry(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setRepeatStatus mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Last Browse Context of source from database
     * @param source : Source
     * @return BrowseContext: last browse context
     */
    public BrowseContext getLastBrowseContext(int source) {
        TraceLog.entryLog();
        BrowseContext browseContext = new BrowseContext();
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            int categoryType = mSourceStateTable.getCategoryType(source);
            TraceLog.log(Log.INFO, TAG, "Db category type: " + categoryType + "source: "
                    + source);
            String itemId = mSourceStateTable.getItemId(source);
            TraceLog.log(Log.INFO, TAG, "Db item id: " + itemId);
            int listType = mSourceStateTable.getListType(source);
            if (listType == INVALID_VALUE) {
                listType = Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED;
            }
            TraceLog.log(Log.INFO, TAG, "Db list type: " + listType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_LAST_BRW_CNTXT_ITM_ID, itemId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_LAST_BRW_CNTXT_DTLS,
                    new Integer[]{source, categoryType, listType});
            browseContext = new BrowseContext(categoryType, itemId, listType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastBrowseContext mSourceStateTable");
        }
        TraceLog.exitLog();
        return browseContext;
    }

    /**
     * @brief Function to set shuffle status to database
     * @param source : source
     * @param browseContext : browse context
     * @return long: row number
     */
    public long setLastBrowseContext(int source, BrowseContext browseContext) {
        TraceLog.entryLog();
        mResult = DATABASE_UPDATE_FAILED;
        if (browseContext != null) {
            TraceLog.log(Log.INFO, TAG, "browseContext: " + browseContext.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_BRW_CNTXT, browseContext.getListType());
            if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
                SourceState sourceState = mSourceStateTable.getSourceState(source);
                sourceState.mCategoryType = browseContext.getCategoryType();
                sourceState.mItemId = browseContext.getItemId();
                sourceState.mListType = browseContext.getListType();
                mResult = mSourceStateTable.insertEntry(sourceState);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager setLastBrowseContext mSourceStateTable");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastBrowseContext browseContext");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_BRW_CNTXT,
                "setLastBrowseContext result: " + mResult);
        TraceLog.exitLog();
        return mResult;
    }

    /**
     * @brief Function to set last CategoryListItemId to database
     * @param source : source
     * @param categoryId : CategoryListItemId
     * @return long: row number
     */
    public long setLastCategoryListItemId(int source, CategoryListItem.Id categoryId)
            throws IOException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "categoryId: " + categoryId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_CAT_LIST_ID, categoryId.hashCode());
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mCategoryListItemId = null;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                 ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
                objectOutputStream.writeObject(categoryId);
                sourceState.mCategoryListItemId = byteArrayOutputStream.toByteArray();
                objectOutputStream.flush();
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_CAT_LIST_ID_LEN,
                    sourceState.mCategoryListItemId.length);
            result = mSourceStateTable.insertEntry(sourceState);
            TraceLog.log(Log.INFO, TAG, "setLastCategoryListItemId lastContext:"
                    + Arrays.toString(sourceState.mCategoryListItemId));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastCategoryListItemId mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Last CategoryListItemId of source from database
     * @param source : Source
     * @return CategoryListItem.Id: last CategoryListItemId
     */
    public CategoryListItem.Id getLastCategoryListItemId(int source)
            throws IOException, ClassNotFoundException {
        TraceLog.entryLog();
        CategoryListItem.Id categoryId = null;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            byte[] lastCategoryListItemId = mSourceStateTable.getLastCategoryListItemId(source);
            if (lastCategoryListItemId != null) {
                try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(lastCategoryListItemId);
                     ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream)) {
                    categoryId = (CategoryListItem.Id) objectInputStream.readObject();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DBManager last cat Item Id null");
            }

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastCategoryListItemId mSourceStateTable");
        }
        TraceLog.exitLog();
        return categoryId;
    }

    /**
     * @brief Function to set last FolderFile ListItemId to database
     * @param source : source
     * @param folderFileId : FolderFileListItemId
     * @return long: row number
     */
    public long setLastFolderListItemId(int source, FolderFileListItem.Id folderFileId)
            throws IOException {
        TraceLog.entryLog();
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mFolderFileListItemId = null;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                 ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
                objectOutputStream.writeObject(folderFileId);
                sourceState.mFolderFileListItemId = byteArrayOutputStream.toByteArray();
                objectOutputStream.flush();
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_FLDR_LIST_ID_LEN,
                    sourceState.mFolderFileListItemId.length);
            result = mSourceStateTable.insertEntry(sourceState);
            TraceLog.log(Log.INFO, TAG, "setLastFolderListItemId lastContext:"
                    + Arrays.toString(sourceState.mFolderFileListItemId));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastFolderListItemId mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Last FolderFileListItemId of source from database
     * @param source : Source
     * @return CategoryListItem.Id: last FolderFileListItemId
     */
    public FolderFileListItem.Id getLastFolderFileListItemId(int source)
            throws IOException, ClassNotFoundException {
        TraceLog.entryLog();
        FolderFileListItem.Id folderFileId = null;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            byte[] lastFolderFileListItemId = mSourceStateTable.getFolderFileListItemId(source);
            if (lastFolderFileListItemId != null) {
                try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(lastFolderFileListItemId);
                     ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream)) {
                    folderFileId = (FolderFileListItem.Id) objectInputStream.readObject();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DBManager last folder file list Item Id null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastFolderFileListItemId mSourceStateTable");
        }
        TraceLog.exitLog();
        return folderFileId;
    }

    /**
     * @brief Function to get Device Elapsed Time from database
     * @param sourceType : source type
     */
    public float getDeviceElapsedTime(int sourceType) {
        TraceLog.entryLog();
        float elapsedTime = INVALID_VALUE;
        if (mDiagDataTable != null && sourceType != INVALID_VALUE) {
            elapsedTime = mDiagDataTable.getDeviceElapsedTime(sourceType);
            TraceLog.log(Log.INFO, TAG, "Db Elapsed Time : "
                    + elapsedTime + "getDeviceElapsedTime Source Type:" + sourceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_DEV_ELAPSED_TIME_AND_SRC_TYPE,
                    new Integer[]{(int) elapsedTime, sourceType});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getDeviceElapsedTime mDiagDataTable");
        }
        TraceLog.exitLog();
        return elapsedTime;
    }

    /**
     * @brief Function to set Device Elapsed Time to database
     * @param sourceType : source type
     * @param elapsedTime : elapsed time
     * @return long : row number
     */
    public long setDeviceElapsedTime(int sourceType, float elapsedTime) {
        TraceLog.entryLog();
        DiagData diagData = getDiagData(sourceType);
        diagData.setElapsedTime(elapsedTime);
        TraceLog.log(Log.INFO, TAG, " DB elapsed time updated: " + elapsedTime);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_DEV_ELAPSED_TIME, (int) elapsedTime);
        long result = DATABASE_UPDATE_FAILED;
        if (mDiagDataTable != null) {
            result = mDiagDataTable.insertEntry(diagData);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setDeviceElapsedTime mDiagDataTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Device Memory Insertions from database
     * @param sourceType : source type
     */
    public int getDeviceMemoryInsertions(int sourceType) {
        TraceLog.entryLog();
        int memoryInsertions = INVALID_VALUE;
        if (mDiagDataTable != null && sourceType != INVALID_VALUE) {
            memoryInsertions = mDiagDataTable.getDeviceMemoryInsertions(sourceType);
            TraceLog.log(Log.INFO, TAG, "Db Memory Insertions : "
                    + memoryInsertions + "getDeviceMemoryInsertions Source Type:" + sourceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_DEV_MEM_INSERTION_AND_SRC_TYPE,
                    new Integer[]{memoryInsertions, sourceType});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getDeviceMemoryInsertions mDiagDataTable");
        }
        TraceLog.exitLog();
        return memoryInsertions;
    }

    /**
     * @brief Function to get DiagData instance
     * @param sourceType : source type
     */
    public DiagData getDiagData(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getDiagData sourceType: " + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_DIAG_DATA_SRC_TYPE, sourceType);
        DiagData diagData = new DiagData(sourceType);
        if (mDiagDataTable != null && sourceType != INVALID_VALUE) {
            diagData = mDiagDataTable.getDiagData(sourceType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getDiagData mDiagDataTable");
        }
        TraceLog.exitLog();
        return diagData;
    }

    /**
     * @brief Function to set Device Memory Insertions to database
     * @param sourceType : source type
     * @param memoryInsertions : memory insertions
     * @return long : row number
     */
    public long setDeviceMemoryInsertions(int sourceType, int memoryInsertions) {
        TraceLog.entryLog();
        DiagData diagData = getDiagData(sourceType);
        diagData.setMemoryInsertion(memoryInsertions);
        TraceLog.log(Log.INFO, TAG, " DB memory insertions updated: " + memoryInsertions);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_DEV_MEM_INSERTION, memoryInsertions);
        long result = DATABASE_UPDATE_FAILED;
        if (mDiagDataTable != null) {
            result = mDiagDataTable.insertEntry(diagData);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setDeviceMemoryInsertions mDiagDataTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Device Memory Indexing from database
     * @param sourceType : source type
     */
    public int getDeviceMemoryIndexing(int sourceType) {
        TraceLog.entryLog();
        int memoryIndexing = INVALID_VALUE;
        if (mDiagDataTable != null && sourceType != INVALID_VALUE) {
            memoryIndexing = mDiagDataTable.getDeviceMemoryIndexing(sourceType);
            TraceLog.log(Log.INFO, TAG, "Db Memory Indexing : "
                    + memoryIndexing + "getDeviceMemoryIndexing Source Type:" + sourceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_GET_DEV_MEM_INDEXING_AND_SRC_TYPE,
                    new Integer[]{memoryIndexing, sourceType});
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getDeviceMemoryIndexing mDiagDataTable");
        }
        TraceLog.exitLog();
        return memoryIndexing;
    }

    /**
     * @brief Function to set Device Memory Indexing to database
     * @param sourceType : source type
     * @param memoryIndexing : memory indexing
     * @return long : row number
     */
    public long setDeviceMemoryIndexing(int sourceType, int memoryIndexing) {
        TraceLog.entryLog();
        DiagData diagData = getDiagData(sourceType);
        diagData.setIndexingCount(memoryIndexing);
        TraceLog.log(Log.INFO, TAG, " DB memory indexing updated: " + memoryIndexing);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_DEV_MEM_INDEXING, memoryIndexing);
        long result = DATABASE_UPDATE_FAILED;
        if (mDiagDataTable != null) {
            result = mDiagDataTable.insertEntry(diagData);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setDeviceMemoryIndexing mDiagDataTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function create the default entry for Source
     * @param count : count of entries in the SourceState table.
     */
    private void createSourceState(int count) {
        TraceLog.entryLog();
        if (count == 0) {
            if (mSourceStateTable != null) {
                SourceState usbSourceState = new SourceState(Constants.SourceType.USB1);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_STATE_RESET_DATA_COMPLETED,
                        "DatabaseManager createSourceState resetData completed");
                mSourceStateTable.insertEntry(usbSourceState);
                TraceLog.log(Log.INFO, TAG, "DB updated");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_CREATE_SRC_UPDATE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager createSourceState mDiagDataTable");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Entry exists, count: " + count);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_CREATE_SRC_ENTRY_EXIST, count);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function create the default entry for Source
     * @param count : count of entries in the SourceState table.
     */
    private void createDiagData(int count) {
        TraceLog.entryLog();
        if (count == 0) {
            if (mDiagDataTable != null) {
                DiagData diagDataUsb1 = new DiagData(Constants.SourceType.USB1);
                mDiagDataTable.insertEntry(diagDataUsb1);
                DiagData diagDataUsb2 = new DiagData(Constants.SourceType.USB2);
                mDiagDataTable.insertEntry(diagDataUsb2);
                DiagData diagDataAux = new DiagData(Constants.SourceType.AUX);
                mDiagDataTable.insertEntry(diagDataAux);
                DiagData diagDataBta = new DiagData(Constants.SourceType.BTA);
                mDiagDataTable.insertEntry(diagDataBta);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager createDiagData mDiagDataTable");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Entry exists, count: " + count);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_CREATE_DIAG_ENTRY_EXIST, count);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get last user pause state from database
     * @param source : source
     * @return int : Last user pause state
     */
    public int getLastUserPauseState(int source) {
        TraceLog.entryLog();
        int lastUserPauseState = INVALID_VALUE;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            lastUserPauseState = mSourceStateTable.getLastUserPausedState(source);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastUserPauseState mSourceStateTable");
        }
        TraceLog.exitLog();
        return lastUserPauseState;
    }

    /**
     * @brief Function to set last user pause state to database
     * @param source : Source
     * @param lastUserPauseState : Last user pause state
     * @return long : Row number in which entry inserted in DB
     */
    public long setLastUserPauseState(int source, int lastUserPauseState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "setLastUserPauseState source : " + source + "lastUserPauseState:" + lastUserPauseState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_LAST_USER_PAUSE_STATE,
                new Integer[]{source, lastUserPauseState});
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            if (sourceState != null) {
                sourceState.mLastUserPauseState = lastUserPauseState;
                result = mSourceStateTable.insertEntry(sourceState);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager setLastUserPauseState sourceState");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastUserPauseState mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to set last song id to database
     * @param source : source
     * @param lastCategorySongId : last category song id
     * @return long: row number
     */
    public long setLastCategorySongId(int source, CategoryListItem.Id lastCategorySongId)
            throws IOException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "lastCategorySongId: " + lastCategorySongId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_CAT_SONG_ID, lastCategorySongId.hashCode());
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            sourceState.mLastCategorySongId = null;
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                 ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
                objectOutputStream.writeObject(lastCategorySongId);
                sourceState.mLastCategorySongId = byteArrayOutputStream.toByteArray();
                objectOutputStream.flush();
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_CAT_SONG_ID_LEN,
                    sourceState.mLastCategorySongId.length);
            result = mSourceStateTable.insertEntry(sourceState);
            TraceLog.log(Log.INFO, TAG, "setLastCategorySongId lastContext:"
                    + Arrays.toString(sourceState.mLastCategorySongId));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastCategorySongId mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Last Category Song Id of source from database
     * @param source : Source
     * @return CategoryListItem.Id: last Category Song Id
     */
    public CategoryListItem.Id getLastCategorySongId(int source)
            throws IOException, ClassNotFoundException {
        TraceLog.entryLog();
        CategoryListItem.Id categoryId = null;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            byte[] lastCategorySongId = mSourceStateTable.getLastCategorySongId(source);
            if (lastCategorySongId != null) {
                try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(lastCategorySongId);
                     ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream)) {
                    categoryId = (CategoryListItem.Id) objectInputStream.readObject();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DBManager last category song Id null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastCategorySongId mSourceStateTable");
        }
        TraceLog.exitLog();
        return categoryId;
    }

    /**
     * @brief Function to set last song id to database
     * @param source : source
     * @param lastFolderSongId : last folder song id
     * @return long: row number
     */
    public long setLastFolderSongId(int source, FolderFileListItem.Id lastFolderSongId)
            throws IOException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "lastFolderSongId: " + lastFolderSongId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_FLDR_SONG_ID, lastFolderSongId.hashCode());
        long result = DATABASE_UPDATE_FAILED;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            SourceState sourceState = mSourceStateTable.getSourceState(source);
            if (sourceState != null) {
                sourceState.mLastFolderSongId = null;
                try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                     ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream)) {
                    objectOutputStream.writeObject(lastFolderSongId);
                    sourceState.mLastFolderSongId = byteArrayOutputStream.toByteArray();
                    objectOutputStream.flush();
                }
                if (sourceState.mLastCategorySongId != null) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_MGR_SET_LAST_FLDR_SONG_ID_LEN,
                            sourceState.mLastFolderSongId.length);
                    TraceLog.log(Log.INFO, TAG, "setLastFolderSongId lastContext:"
                            + Arrays.toString(sourceState.mLastFolderSongId));
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "DatabaseManager setLastFolderSongId sourceState.mLastCategorySongId");
                }
                result = mSourceStateTable.insertEntry(sourceState);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DatabaseManager setLastFolderSongId sourceState");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager setLastFolderSongId mSourceStateTable");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function to get Last Category Song Id of source from database
     * @param source : Source
     * @return CategoryListItem.Id: last Category Song Id
     */
    public FolderFileListItem.Id getLastFolderSongId(int source)
            throws IOException, ClassNotFoundException {
        TraceLog.entryLog();
        FolderFileListItem.Id folderId = null;
        if (mSourceStateTable != null && source != Constants.SourceType.NONE) {
            byte[] lastFolderSongId = mSourceStateTable.getLastFolderSongId(source);
            if (lastFolderSongId != null) {
                try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(lastFolderSongId);
                     ObjectInputStream objectInputStream = new ObjectInputStream(byteArrayInputStream)) {
                    folderId = (FolderFileListItem.Id) objectInputStream.readObject();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "DBManager last folder song Id null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DatabaseManager getLastFolderSongId mSourceStateTable");
        }
        TraceLog.exitLog();
        return folderId;
    }
}
