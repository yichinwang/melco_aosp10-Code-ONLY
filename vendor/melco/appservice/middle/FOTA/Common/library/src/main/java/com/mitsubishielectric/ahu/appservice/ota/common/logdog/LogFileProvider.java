/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.logdog;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Provides Redbend logs to Logdog file collection directory
 */
public class LogFileProvider {
    private Path mLogdogFolderPath;
    private OnLogsWriteSuccessListener mListener;
    private List<Path> mLogsToCopy = new ArrayList<>();

    public LogFileProvider(String logdogFolderPath, OnLogsWriteSuccessListener listener) {
        mLogdogFolderPath = Paths.get(logdogFolderPath);
        mListener = listener;
    }

    /**
     * Copies Redbend vdm and user defined log files to Logdog collection directory
     *
     * @param backupId backup Id used to pass further for logging completion notification
     */
    public void copyLogs(int backupId) {
        try {
            Files.createDirectories(mLogdogFolderPath);

            for (Path fileToCopy : mLogsToCopy) {
                Path destPath = Paths.get(mLogdogFolderPath + File.separator +
                        fileToCopy.getFileName());
                try {
                    Files.copy(fileToCopy, destPath, StandardCopyOption.REPLACE_EXISTING);
                    extendFilePermissions(destPath.toFile());
                } catch (NoSuchFileException e) {
                } catch (IOException e) {
                    CommonLog.d(LibOtaCommonLog.LogID.LD_COPY_CUSTOM_LOG_FILE_EXCEPTION, e.toString());
                }
            }

            mListener.onWriteSuccess(backupId);
        } catch (IOException e) {
            CommonLog.d(LibOtaCommonLog.LogID.LD_VDM_LOG_FILE_ACCESS_EXCEPTION, e.toString());
        }
    }

    /**
     * Extend file permissions in order to allow 'other' processes to read it
     */
    private void extendFilePermissions(File file) {
        file.setReadable(true, false);
        file.setWritable(true, false);
    }

    /**
     * Add one file to a list of files to copy
     *
     * @param filePath absolute path to desired file
     */
    public void addFileToBackup(String filePath) {
        mLogsToCopy.add(Paths.get(filePath));
    }

    /**
     * Add a set of files to a list of files to copy
     *
     * @param baseDir absolute path to folder to look into
     * @param pattern regex for search
     */
    public void addFilesToBackup(String baseDir, Pattern pattern) {
        Path dir = Paths.get(baseDir);
        try (Stream<Path> pathStream = Files.walk(dir, 1)) {
            pathStream.filter(path -> Files.isRegularFile(path)
                    && pattern.matcher(path.getFileName().toString()).matches())
                    .forEach(vdmFilePath -> {
                        mLogsToCopy.add(vdmFilePath);
                    });
        } catch (IOException | UncheckedIOException e) {
            CommonLog.d(LibOtaCommonLog.LogID.LD_VDM_LOG_FILE_ACCESS_EXCEPTION, e.toString());
        }
    }
}
