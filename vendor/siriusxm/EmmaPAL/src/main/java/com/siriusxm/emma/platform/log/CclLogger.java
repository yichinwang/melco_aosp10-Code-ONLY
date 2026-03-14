package com.siriusxm.emma.platform.log;

import android.util.Log;
import android.content.Context;

import java.util.Locale;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import com.siriusxm.emma.platform.log.utils.LogWriter;
import com.siriusxm.emma.platform.log.utils.LogMessageCollector;
import com.siriusxm.emma.platform.log.utils.LogFileManager;

public enum CclLogger {
    INSTANCE;
    private Context mContext;
    public void printImpl(String tag) {
        log(PRIORITY_INFO, "PAL".getBytes(), tag.getBytes(), "printImpl".getBytes(), -1, loggerCallback.getClass().getCanonicalName().getBytes());
    }

    private native void initNative();
    private native void teardownNative();

    public interface LoggerCallback {

        void e(String tag, String message, Throwable throwable);

        void w(String tag, String message, Throwable throwable);

        void i(String tag, String message, Throwable throwable);

        void d(String tag, String message, Throwable throwable);

        void v(String tag, String message, Throwable throwable);
    }
    // CACDF-41904 fix, this interface is only needed for initialize/teardown of logger in R1L HU
    public interface LoggerControl {

        void init();

        void teardown();
    }

    public class DefaultLoggerCallback implements LoggerCallback {
        @Override
        public void e(String tag, String message, Throwable throwable) {
            Log.e(tag, message, throwable);
        }

        @Override
        public void w(String tag, String message, Throwable throwable) {
            Log.w(tag, message, throwable);
        }

        @Override
        public void i(String tag, String message, Throwable throwable) {
            Log.i(tag, message, throwable);
        }

        @Override
        public void d(String tag, String message, Throwable throwable) {
            Log.d(tag, message, throwable);
        }

        @Override
        public void v(String tag, String message, Throwable throwable) {
            Log.v(tag, message, throwable);
        }
    }

    private LoggerCallback loggerCallback = new DefaultLoggerCallback();
    public void setLoggerCallback(LoggerCallback loggerCallback) {
        this.loggerCallback = loggerCallback;
    }

    // CACDF-41904 fix, we need to store reference to LoggerControl to properly teardown it. 
    private LoggerControl loggerController;

    // Priority
    public static final int PRIORITY_ERROR = 1 << 0;

    public static final int PRIORITY_WARNING = 1 << 1;

    public static final int PRIORITY_INFO = 1 << 2;

    public static final int PRIORITY_DEBUG = 1 << 3;

    public static final int PRIORITY_VERBOSE = 1 << 4;

    public static final String CCL_TAG = "NATIVE";

    public void log(int priority, byte[] flags, byte[] tag, byte[] function, int lineNumber, byte[] message) {

        // Build our list of tags
        switch (priority) {
            case PRIORITY_ERROR:
                e(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_WARNING:
                w(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_INFO:
                i(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_DEBUG:
                d(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_VERBOSE:
                v(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
        }
    }

    public void log(int priority, byte[] flags, byte[] tag, byte[] function, int lineNumber, byte[] message, Throwable throwable) {

        // Build our list of tags
        switch (priority) {
            case PRIORITY_ERROR:
                e(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)), throwable);
                break;
            case PRIORITY_WARNING:
                w(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_INFO:
                i(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_DEBUG:
                d(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
            case PRIORITY_VERBOSE:
                v(CCL_TAG, String.format(Locale.getDefault(), "%s:%s %s %d %s", new String(tag), new String(flags), new String(function), lineNumber, new String(message)));
                break;
        }
    }

    private void e(String tag, String message) {
        if (loggerCallback != null) {
            loggerCallback.e(tag, message, null);
        } else {
            Log.e(tag, message);
        }
    }

    private void e(String tag, String message, Throwable throwable) {
        if (loggerCallback != null) {
            loggerCallback.e(tag, message, throwable);
        } else {
            Log.e(tag, message, throwable);
        }
    }

    private void w(String tag, String message) {
        if (loggerCallback != null) {
            loggerCallback.w(tag, message, null);
        } else {
            Log.w(tag, message);
        }
    }

    private void i(String tag, String message) {
        if (loggerCallback != null) {
            loggerCallback.i(tag, message, null);
        } else {
            Log.i(tag, message);
        }
    }

    private void d(String tag, String message) {
        if (loggerCallback != null) {
            loggerCallback.d(tag, message, null);
        } else {
            Log.d(tag, message);
        }
    }

    private void v(String tag, String message) {
        if (loggerCallback != null) {
            loggerCallback.v(tag, message, null);
        } else {
            Log.v(tag, message);
        }
    }
    public void setContext(Context context) {
        mContext = context;
    }

    public void init() {
        initNative();

        final int PERIOD_SECONDS_WRITE_FILE = 20;
        final long MAX_BYTES_SIZE_OF_LOGS = 1024 * 1024 * 3;
        final String ABSOLUTE_LOG_FILE_NAME = "/dev/vendor/logdogcollect/emmalogger/logs.txt";
        final String LOG_DIR_NAME = "emmalogger";

        File file = new File(ABSOLUTE_LOG_FILE_NAME);
        try {
            file.createNewFile();
        } catch (IOException e) {
            Log.e("CclLogger.java", "IOException in init function. Try to create log file: " + ABSOLUTE_LOG_FILE_NAME + ". return.");
            return;
        }
        file.setReadable(true, false);
        file.setWritable(true, false);
        file.setExecutable(true, false);

        LogMessageCollector collector = new LogMessageCollector();
        LogFileManager manager = new LogFileManager(
                file,
                MAX_BYTES_SIZE_OF_LOGS);
        if (manager.init()) {
            LogWriter writer = new LogWriter(collector, manager);
            ScheduledLogger logger = new ScheduledLogger(collector, writer, LOG_DIR_NAME, PERIOD_SECONDS_WRITE_FILE, mContext);
            loggerController = logger;
            setLoggerCallback(logger);
        }
    }

    public void teardown() {
        if (loggerController != null) {  // CACDF-46273 fix
            loggerController.teardown(); // CACDF-41904 fix
        }
        teardownNative();
    }
}
