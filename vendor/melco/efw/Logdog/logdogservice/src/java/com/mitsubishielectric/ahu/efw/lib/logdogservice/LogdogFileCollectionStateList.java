/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.logdogservice;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.File;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

/**
 * Wrapper class that handles LogdogFileCollectionState
 */
public class LogdogFileCollectionStateList {

    /**
     * Result codes for copy operation
     */
    public static final int COPY_SUCCESS = 0;
    public static final int COPY_FAILED = 1;
    public static final int COPY_CLIENTID_NOT_FOUND = 2;

    /**
     * List of LogdogFileCollectionState
     */
    private ConcurrentHashMap<String, LogdogFileCollectionState> mList = new ConcurrentHashMap<>();

    /**
     * List of LogdogFileCollectionState
     *
     * 1: appDirName
     * 2: LogdogFileCollectionState (clientid, collection state (true: collection finished, false: not yet finished))
     */
    private ConcurrentHashMap<String, LogdogFileCollectionState> mBackupList = new ConcurrentHashMap<>();

    /**
     * Root path of copy source
     */
    private final String mSrcRootPath;

    /**
     * Root path of copy destination
     */
    private final String mDstRootPath;

    /**
     * Constructor
     *
     * @param srcRootPath Root path of copy source
     * @param dstRootPath Root path of copy destination
     */
    public LogdogFileCollectionStateList(String srcRootPath, String dstRootPath) {
        mSrcRootPath = srcRootPath;
        mDstRootPath = dstRootPath;
    }

    /**
     * Create LogdogFileCollectionState shadow copy
     *
     * @return list Size of LogdogFileCollectionState shadow copy
     */
    synchronized public int backup() {
        mFinishedNum = 0;
        mBackupList = new ConcurrentHashMap<>(mList);
        return mBackupList.size();
    }

    /**
     * Size of list
     *
     * @return list Size of LogdogFileCollectionState
     */
    public int size() {
        return mList.size();
    }

    /**
     * Put data in the list
     *
     * @param appDirName Directory name collected by the client
     * @param clientid id of client
     * @param isFinished true: copied, false: could not copy
     */
    synchronized public void put(String appDirName, int clientid, boolean isFinished) {
        mList.put(appDirName, new LogdogFileCollectionState(clientid, isFinished));
    }

    /**
     * Check if client id exists in list
     *
     * @param clientid id of client
     * @return true: exists, false; not exists
     */
    public boolean containsClientid(int clientid) {
        boolean contains = false;
        for (ConcurrentHashMap.Entry<String, LogdogFileCollectionState> entry : mList.entrySet()) {
            if (clientid == entry.getValue().getClientid()) {
                contains = true;
                break;
            }
        }
        return contains;
    }

    /**
     * Remove by client id from list
     *
     * @param clientid id of client
     */
    synchronized public void removeAtClientid(int clientid) {
        List<String> removeAppDirNames = getAppDirNamesAtClientid(clientid);

        for (String removeAppDirName : removeAppDirNames) {
            mList.remove(removeAppDirName);
        }
    }

    /**
     * Copy files at client id
     *
     * The same app directory name exists with different client ids, <br>
     *     but only needs to be copied once, so the search ends when the value is found.
     *
     * entry[ app directory name, [clientid, state] ]
     *
     * @param clientid id of client
     * @return COPY_SUCCESS: copied, COPY_FAILED: could not copy, COPY_CLIENTID_NOT_FOUND: clientid not found
     */
    synchronized public int copyFilesAtClientid(int clientid) {
        int ret = COPY_CLIENTID_NOT_FOUND;

        for (ConcurrentHashMap.Entry<String, LogdogFileCollectionState> entry : mBackupList.entrySet()) {
            LogdogFileCollectionState value = entry.getValue();
            if (clientid == value.getClientid()) {
                ret = COPY_FAILED;
                if (!value.getFinished()) {
                    String appDirName = entry.getKey();
                    if (copyCollectFiles(appDirName)) {
                        value.setFinished(true);
                        ret = COPY_SUCCESS;
                        break;
                    }
                }
            }
        }

        return ret;
    }

    /**
     * Copies to backup area
     *
     * @param appDirName file collection directory name of client
     * @return true: success, false: failure
     */
    private boolean copyCollectFiles(String appDirName) {
        if (mInfoDirName.isEmpty()) {
            return false;
        }

        boolean result = false;

        Path srcPath = Paths.get(mSrcRootPath, appDirName);
        Path dstPath = Paths.get(mDstRootPath, mInfoDirName, LogdogFileCollectionManager.LOG_COLLECTION_DIR_NAME);
        String strSrcPath = srcPath.toString();
        String strDstPath = dstPath.toString();

        try {
            File p = dstPath.toFile();
            if (!p.exists()) {
                // Fail if directory cannot be created
                boolean ret = p.mkdir();
                if (!ret) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_COPY_COLLECT_FILES_MKDIR_ERROR)
                                    .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strSrcPath)
                                    .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strDstPath)
                                    .make(), LogConstants.LOG_LEVEL_WARN);
                    return false;
                }
            }

            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_COPY_COLLECT_FILES)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strSrcPath)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strDstPath)
                            .make(), LogConstants.LOG_LEVEL_INFO);

            result = copyFile(strSrcPath, strDstPath);
            if (!result) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COPY_COLLECT_FILES_ERROR)
                                .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strSrcPath)
                                .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strDstPath)
                                .make(), LogConstants.LOG_LEVEL_WARN);
            }

        } catch (IOException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_COPY_COLLECT_FILES_EXCEPTION)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strSrcPath)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, strDstPath)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }

        return result;
    }

    /**
     * Copies file or directory
     *
     * @param srcPath Copy source absolute path
     * @param dstPath Copy destination absolute path
     * @return true: copy success, false: failure
     * @throws IOException
     */
    private boolean copyFile(String srcPath, String dstPath) throws IOException {
        boolean result = false;

        File srcfile = new File(srcPath);
        File dstfile = new File(dstPath);
        if (!srcfile.exists() || !dstfile.exists()) {
            // error
            return false;
        }
        ProcessBuilder processBuilder = new ProcessBuilder();
        // Run a shell command
        processBuilder.command("/system/bin/cp", "-prf", srcPath, dstPath);

        try {
            Process process = processBuilder.start();
            StringBuilder output = new StringBuilder();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line + "\n");
            }

            int exitVal = process.waitFor();
            if (exitVal == 0) {
                result = true;
            } else {
                // abnormal...
                result = false;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return result;
        }

        return result;
    }

    /**
     * Get app directory names list with specified client id and status as key
     *
     * @param clientid id of client
     * @param isFinished true: copied, false: could not copy
     * @return List of app directory names that have been collected
     */
    public List<String> getAppDirNames(int clientid, boolean isFinished) {
        List<String> appDirNames = new ArrayList<>();

        for (ConcurrentHashMap.Entry<String, LogdogFileCollectionState> entry : mBackupList.entrySet()) {
            LogdogFileCollectionState value = entry.getValue();
            if (clientid == value.getClientid() && isFinished == value.getFinished()) {
                appDirNames.add(entry.getKey());
            }
        }
        return appDirNames;
    }

    /**
     * Get a list of app directory names at process id
     *
     * @param clientid id of client
     * @return List of app directory names related to process id
     */
    public List<String> getAppDirNamesAtClientid(int clientid) {
        List<String> appDirNames = new ArrayList<>();
        for (ConcurrentHashMap.Entry<String, LogdogFileCollectionState> entry : mList.entrySet()) {
            if (clientid == entry.getValue().getClientid()) {
                appDirNames.add(entry.getKey());
            }
        }
        return appDirNames;
    }

    /**
     * Get a list of app directory names depending on whether it is finished
     *
     * @param isFinished true: copied, false: could not copy
     * @return List of app directory names in the specified state
     */
    public List<String> getAppDirNameAtState(boolean isFinished) {
        List<String> appDirNames = new ArrayList<>();
        for (ConcurrentHashMap.Entry<String, LogdogFileCollectionState> entry : mBackupList.entrySet()) {
            LogdogFileCollectionState value = entry.getValue();
            if (isFinished == value.getFinished()) {
                appDirNames.add(entry.getKey());
            }
        }
        return appDirNames;
    }

    /**
     * Copy all incomplete app directory names
     *
     * @return true: copied, false: could not copy
     */
    public boolean copyFilesAll() {
        boolean isSuccess = false;

        // Copy what hasn't been copied yet
        List<String> appDirNames = getAppDirNameAtState(false);
        for (String appDirName : appDirNames) {
            isSuccess |= copyCollectFiles(appDirName);
        }

        return isSuccess;
    }

    /**
     * hold infoDirName
     */
    private String mInfoDirName = "";

    /**
     * Setter of infoDirName
     *
     * @param infoDirName
     */
    public void setInfoDirName(String infoDirName) {
        mInfoDirName = infoDirName;
    }

    /**
     * Reset 'finished' flags to default state (false)
     */
    synchronized public void reset() {
        mFinishedNum = 0;
        for (LogdogFileCollectionState fileCollectionState : mList.values()) {
            fileCollectionState.setFinished(false);
        }
        mBackupList.clear();
    }

    /**
     * Whether referencing
     */
    private boolean isTaking = false;

    /**
     * Set whether referencing
     *
     * @param isTaking true: Reference state, false: Not in a reference state
     */
    public void setTaking(boolean isTaking) {
        this.isTaking = isTaking;
    }

    /**
     * Get whether referencing
     *
     * @return true: Reference state, false: Not in a reference state
     */
    public boolean getTaking() {
        return this.isTaking;
    }

    /**
     * Whether updating
     */
    private boolean isUpdating = false;

    /**
     * Set whether updating
     *
     * @param isUpdating whether updating
     */
    public void setUpdatting(boolean isUpdating) {
        this.isUpdating = isUpdating;
    }

    /**
     * Get whether updating
     *
     * @return true: updating, false not updating
     */
    public boolean getUpdating() {
        return this.isUpdating;
    }

    /**
     * Number of collection completed
     */
    private int mFinishedNum = 0;

    /**
     * Increase the number of finished
     */
    synchronized public void incrementFinishedNum() {
        mFinishedNum ++;
    }

    /**
     * Getting the number of finished
     *
     * @return Number of collection completed
     */
    public int getFinishedNum() {
        return mFinishedNum;
    }

    /**
     * Data class indicating whether file collection is finished
     */
    class LogdogFileCollectionState {
        /**
         * Client of id
         */
        private int mClientid;

        /**
         * Collection state
         *
         * true: collection finished, false: not yet finished
         */
        private boolean mFinished = false;

        /**
         * Constructor
         *
         * @param clientid client of process id
         * @param isFinished true: collection finished, false: not yet finished
         */
        public LogdogFileCollectionState(int clientid, boolean isFinished) {
            this.mClientid = clientid;
            this.mFinished = isFinished;
        }

        /**
         * Getter of client id
         *
         * @return client of process id
         */
        public int getClientid() {
            return this.mClientid;
        }

        /**
         * Getter of finished
         *
         * @return true: finished, false: Not finished
         */
        public boolean getFinished() {
            return this.mFinished;
        }

        /**
         * Setter of finished
         *
         * @param isFinished
         */
        public void setFinished(boolean isFinished) {
            this.mFinished = isFinished;
        }
    }
}
