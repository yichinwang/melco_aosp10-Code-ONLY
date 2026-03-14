/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import android.os.Build;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LogToFilesystem implements ILogger {
    private Map<Integer, String> mLogFormats = new HashMap<>();
    private static boolean mIsInitialized = false;
    private static String LOG_FILE_ID_KEY = "log_id";
    private static String mLogFilePath;
    private static int MAX_FILE_INDEX = 100;

    public static void init() {
        if (mIsInitialized) {
            return;
        }
        IPersistentStore sharedPersistentStore = SharedPersistentStore.getInstance();
        String logFileKey = LOG_FILE_ID_KEY + "_" + UAHelper.getUAType();
        long fileId = (sharedPersistentStore.readLong(logFileKey, 0)) % MAX_FILE_INDEX;
        mLogFilePath = UAHelper.getUpdateDir() + File.separator + fileId
                + "_" + getTimeForFileName() + "_" + UAHelper.getUAType()  + ".txt";

        sharedPersistentStore.writeLong(logFileKey, fileId+1);
        removeOldFile(fileId);
        mIsInitialized = true;
        write("FINGERPRINT: " + Build.FINGERPRINT + "\n");
    }

    public static void deInit() {
        mIsInitialized = false;
    }

    private String getTag(int functionId) {
        return String.valueOf(functionId);
    }

    private String getFormatedMessage(int logID, Object... args) {
        String foramt = mLogFormats.get(logID);
        if (foramt != null) {
            return MelcoPL.format(foramt, args);
        } else {
            return "NO FORMAT for logId: " + logID;
        }
    }

    @Override
    public void initialize(int functionID, List<MLog.LogFormat> logMessageFormats) {
        mLogFormats = logMessageFormats
                .stream()
                .collect(Collectors.toMap(MLog.LogFormat::getLogId, MLog.LogFormat::getLogMessage));
    }

    @Override
    public void terminate(int functionID) {}

    @Override
    public void e(int functionID, int logID, Object... args) {
        write(getTimeForLog() + " E " + getTag(functionID) + " : " +getFormatedMessage(logID, args) + "\n");
    }

    @Override
    public void w(int functionID, int logID, Object... args) {
        write(getTimeForLog() + " W " + getTag(functionID) + " : " +getFormatedMessage(logID, args) + "\n");
    }

    @Override
    public void i(int functionID, int logID, Object... args) {
        write(getTimeForLog() + " I " + getTag(functionID) + " : " +getFormatedMessage(logID, args) + "\n");
    }

    @Override
    public void d(int functionID, int logID, Object... args) {
        write(getTimeForLog() + " D " + getTag(functionID) + " : " +getFormatedMessage(logID, args) + "\n");
    }

    @Override
    public void v(int functionID, int logID, Object... args) {
        write(getTimeForLog() + " V " + getTag(functionID) + " : " +getFormatedMessage(logID, args) + "\n");
    }

    public static synchronized void write(String data) {
        if (mIsInitialized) {
            writeData(mLogFilePath, data);
        }
    }

    private static synchronized void writeData(String path, String data) {
        try (FileOutputStream os = new FileOutputStream(path, true)) {
            os.write(data.getBytes());
            os.getFD().sync();
        } catch (IOException e) {
            // Ignore Exception
        }
    }

    private static void removeOldFile(long currentFileId) {
        long removeId = currentFileId - 10;
        if (removeId < 0) {
            removeId += 100;
        }
        for (String filePath: findFileToRemove(removeId)) {
            MelcoPL.deleteTempFile(filePath);
        }
    }

    private static String[] findFileToRemove(long fileId) {
        String[] filePaths = new String[]{};
        String regExpr = fileId + "_[0-9]+_" + UAHelper.getUAType() +  ".txt";
        Pattern updateFilePattern = Pattern.compile(regExpr, Pattern.CASE_INSENSITIVE);
        try (Stream<Path> paths = Files.walk(Paths.get(UAHelper.getUpdateDir()), 1)) {
            filePaths = paths.filter(path -> Files.isRegularFile(path) && updateFilePattern.matcher(path.getFileName().toString()).matches())
                    .map(Path::toString)
                    .toArray(String[]::new);
        } catch (IOException | UncheckedIOException e) {
            // Ignore Exception
        }

        return filePaths;
    }

    private static String getTimeForLog() {
        GregorianCalendar calendar = (GregorianCalendar) GregorianCalendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("MM-dd HH:mm:ss");
        format.setCalendar(calendar);
        return format.format(calendar.getTime());
    }

    private static String getTimeForFileName() {
        GregorianCalendar calendar = (GregorianCalendar) GregorianCalendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("yyMMddHHmms");
        format.setCalendar(calendar);
        return format.format(calendar.getTime());
    }
}
