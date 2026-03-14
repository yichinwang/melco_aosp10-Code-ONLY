package com.siriusxm.emma.platform.log.utils;

import android.util.Log;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Files;
import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;

public class LogFileManager {
    private static final String TAG = "LogFileManager";
    private long mMaxLogSize;
    private File mLogFile;

    public LogFileManager(File logFile, long maxLogSize) {
        mLogFile = logFile;
        mMaxLogSize = maxLogSize;
    }

    public boolean init() {
        boolean result = false;

        if (mLogFile.canWrite()) {
            result = true;
        }

        return result;
    }

    public void write(String logStrings) {
        boolean appendToFile = true;
        int newLogSize = logStrings.length();

        while (newLogSize > mMaxLogSize) {
            int endOfFirstString = logStrings.indexOf("\n");
            logStrings = logStrings.substring(endOfFirstString + 1);
            newLogSize = logStrings.length();
        }

        long fileSize = mLogFile.length();
        long newFileSize = fileSize + newLogSize;
        List<String> lines = new ArrayList<>();

        if (newFileSize > mMaxLogSize) {
            try {
                lines = Files.readAllLines(mLogFile.toPath());
                while ((newFileSize > mMaxLogSize) && !lines.isEmpty()) {
                    String tmp = lines.remove(0);
                    newFileSize -= tmp.length();
                }
                appendToFile = false;
            } catch (IOException e) {
                Log.e(TAG, "IOException while reading log file");
            }
        }

        try {
            FileOutputStream stream = new FileOutputStream(mLogFile, appendToFile);
            try {
                for (String line : lines) {
                    stream.write(line.getBytes());
                    stream.write("\n".getBytes());
                }
                stream.write(logStrings.getBytes());
            } catch (IOException e) {
                Log.e(TAG, "IOException while writing to log file");
            } finally {
                stream.close();
            }
        } catch (IOException e) {
            Log.e(TAG, "IOException while working with FileOutputStream");
        }
    }
}
