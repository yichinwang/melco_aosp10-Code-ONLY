/*
 * @file      FileUtils.java
 * @brief     This class is file utils class can be used to add file operations.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;

/**
 * @brief This class is file utils class can be used to add common file operations.
 */
public class FileUtils {

    /**
     * @brief private constructor method.
     */
    private FileUtils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * @brief Cleans a directory without deleting it.
     * @param directory : Directory to clean.
     */
    public static boolean cleanDirectory(final File directory) {
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_CLEAN_DIRECTORY);
        boolean status = true;
        if (directory.exists()) {
            final File[] files = verifiedListFiles(directory);
            if (files == null) {
                status = false;
            } else {
                for (final File file : files) {
                    forceDelete(file);
                }
            }
        } else {
            status = false;
        }
        return status;
    }

    /**
     * @brief Lists files in a directory, asserting that the supplied directory
     *        satisfies exists and is a directory.
     * @param directory : The directory to list.
     * @return File[] : The files in the directory, never null.
     */
    public static File[] verifiedListFiles(File directory) {
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_VERIFIED_LIST_FILES);
        File[] files = null;
        String message = "verifiedListFiles success";
        if (!directory.exists() && !directory.isDirectory()) {
            message = directory + " does not exist OR not a directory";
        } else {
            files = directory.listFiles();
            if (files == null) {  // null if security restricted
                message = "Failed to list contents of " + directory;
            }
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        return files;
    }

    /**
     * @brief Deletes a file. If file is a directory, delete it and all sub-directories.
     * @param file : The file or directory to delete, must not be null.
     */
    public static boolean forceDelete(final File file)  {
        boolean status = false;
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_FORCE_DELETE);
        String message = null;
        if (file.isDirectory()) {
            deleteDirectory(file);
        } else {
            String filename = file.getPath();
            final boolean filePresent = file.exists();
            boolean fileDeleteStatus = false;
            try {
                if (filePresent) {
                    Files.delete(file.toPath());
                    fileDeleteStatus = true;
                }
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
                String exception = "IOException: " + e.getMessage();
                mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_FORCE_DELETE, exception);
            }
            if (!fileDeleteStatus) {
                if (!filePresent) {
                    message = "File does not exist, ";
                }
                message += "Unable to delete file: " + filename;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_FORCE_DELETE, message);
            } else {
                status = true;
                String successMessage = "Success to delete file " + filename + ".";
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, successMessage);
                mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_FORCE_DELETE, successMessage);
            }
        }
        return status;
    }

    /**
     * @brief Deletes a directory recursively.
     * @param directory : Directory to delete.
     */
    public static void deleteDirectory(final File directory)  {
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "directory to delete" + directory);
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_DELETE_DIRECTORY, "deleteDirectory");
        boolean exists = directory.exists();
        if (exists) {
            cleanDirectory(directory);
        }
        boolean dirDeleteStatus = false;
        try {
            if (exists) {
                Files.delete(directory.toPath());
                dirDeleteStatus = true;
            }
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException", e);
            String exception = "IOException: " + e.getMessage();
            mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_DELETE_DIRECTORY, exception);
        }
        if (!dirDeleteStatus) {
            String message = "Unable to delete directory " + directory + ".";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
            mLogUtility.info(SiriusServiceLogIds.FILE_UTILS_DELETE_DIRECTORY, message);
        } else {
            String message = "Success to delete directory " + directory + ".";
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        }
    }

    /**
     * @brief This method is called to copy a file or directory to another directory.
     * @param srcDir : path of the source directory.
     * @param dstDir : path of the destination directory.
     * @throws IOException : Exception thrown if directory is not available.
     */
    public static void copyFileOrDirectory(String srcDir, String dstDir) throws IOException {
        TraceLog.entryLog();
        File src = new File(srcDir);
        File dst = new File(dstDir, src.getName());
        if (src.isDirectory()) {
            String[] files = src.list();
            int filesLength = files.length;
            for (int i = 0; i < filesLength; i++) {
                String src1 = (new File(src, files[i]).getPath());
                String dst1 = dst.getPath();
                copyFileOrDirectory(src1, dst1);
            }
        } else {
            copyFile(src, dst);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to copy a file or directory to another directory.
     * @param sourceFile :source file .
     * @param destFile : destination file.
     */
    public static void copyFile(File sourceFile, File destFile) throws IOException {
        TraceLog.entryLog();
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }
        if (!destFile.exists()) {
            boolean status = destFile.createNewFile();
            if (!status) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "file already exist");
            }
        }
        FileChannel source = null;
        FileChannel destination = null;
        try (FileOutputStream fileOutputStream = new FileOutputStream(destFile);
             FileInputStream fileInputStream = new FileInputStream(sourceFile)) {
            source = fileInputStream.getChannel();
            destination = fileOutputStream.getChannel();
            destination.transferFrom(source, 0, source.size());
        } finally {
            if (source != null) {
                source.close();
            }
            if (destination != null) {
                destination.close();
            }
        }
        TraceLog.exitLog();
    }
}