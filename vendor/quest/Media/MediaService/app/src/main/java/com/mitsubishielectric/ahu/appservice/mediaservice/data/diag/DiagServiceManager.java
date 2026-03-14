/**
 * @file        DiagServiceManager.java
 * @brief       Diag Service Manager is which manages Diag related activities for Media
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */


package com.mitsubishielectric.ahu.appservice.mediaservice.data.diag;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Diag Service Manager class contains the implementations for Diag interface
 */
public class DiagServiceManager {

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief constructor to get context
     */
    public DiagServiceManager() {
        //Default constructor for this class
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get total Device Elapsed time.
     * @param sourceType : Source type
     * @return int: total Device Elapsed time.
     */
    public int getDeviceElapsedTime(int sourceType) {
        TraceLog.entryLog();
        float elapsedTime;
        if (sourceType == MediaServiceManager.getMediaServiceManager().getCurrentSource()) {
            elapsedTime = MediaServiceManager.getMediaServiceManager().updateElapsedTime();
            TraceLog.log(Log.INFO, TAG, "current Source type elapsed time : " + elapsedTime);
        } else {
            elapsedTime = mDatabaseManager.getDeviceElapsedTime(sourceType);
            TraceLog.log(Log.INFO, TAG, "NOT current Source type elapsed time : " + elapsedTime);
        }
        int returnElapsedTime = (int) elapsedTime;
        TraceLog.exitLog();
        return returnElapsedTime;
    }

    /**
     * @brief Method to get total number of Memory Insertions.
     * @param sourceType : Source type
     * @return int: Total number of Memory Insertions.
     */
    public int getDeviceMemoryInsertions(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDatabaseManager.getDeviceMemoryInsertions(sourceType);
    }

    /**
     * @brief Method to get total number of Memory Indexing.
     * @param sourceType : Source type
     * @return int: Total number of Memory Indexing.
     */
    public int getDeviceMemoryIndexing(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDatabaseManager.getDeviceMemoryIndexing(sourceType);
    }

    /**
     * @brief Method to switch the audio source to the requested source type.
     * @param sourceType : Source type
     */
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_SRV_MANAGER_SOURCE_SWITCH, sourceType);
        MediaServiceManager.getMediaServiceManager().switchSource(sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the USB device type.
     * @param sourceType : Source type
     * @return int: USB device type.
     */
    public int getUsbDeviceType(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MediaServiceManager.getMediaServiceManager().getUsbDeviceType(sourceType);
    }
}
