package com.siriusxm.emma.platform.http;
import androidx.annotation.NonNull;

import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.concurrent.TimeUnit;

public final class HttpLoggingInterceptor {
    private static final Charset UTF8 = Charset.forName("UTF-8");

    public enum Level {
        NONE,
        BASIC,
        HEADERS,
        BODY
    }

    public interface Logger {
        int PER_USER_RANGE = 100000;

        int CURRENT_USER_ID = android.os.Process.myUid() / PER_USER_RANGE;
        String ANDROID_LOG_PREFIX = "SXM: U" + CURRENT_USER_ID + ": ";

        void log(String message);

        /** A {@link Logger} defaults output appropriate for the current platform. */
        Logger DEFAULT = new Logger() {
            @Override public void log(String message) {
            }
        };
    }

    public HttpLoggingInterceptor() {
        this(Logger.DEFAULT);
    }

    public HttpLoggingInterceptor(Logger logger) {
        this.logger = logger;
    }

    private final Logger logger;

    private volatile Level level = Level.NONE;

    public HttpLoggingInterceptor setLevel(@NonNull Level level) {
        this.level = level;
        return this;
    }

    public Level getLevel() {
        return level;
    }
}
