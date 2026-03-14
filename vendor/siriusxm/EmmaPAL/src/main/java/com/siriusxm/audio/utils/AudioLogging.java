package com.siriusxm.audio.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

public abstract class AudioLogging {

    private static AudioLogging instance;

    public static AudioLogging getInstance() {
        if (instance == null) {
            instance = new AudioLoggingImpl();
        }
        return instance;
    }

    @VisibleForTesting
    public static void setInstance(AudioLogging instance) {
        AudioLogging.instance = instance;
    }

    public abstract void setFineLoggingEnabled(boolean enabled);

    public abstract void logD(@NonNull String tag, @NonNull String msg, @Nullable Object... args);

    public abstract void logV(@NonNull String tag, @NonNull String msg, @Nullable Object... args);

    public abstract void logI(@NonNull String tag, @NonNull String msg, @Nullable Object... args);

    public abstract void logW(@NonNull String tag, @NonNull String msg, @Nullable Object... args);

    public abstract void logE(@NonNull String tag, @NonNull String msg,
            @NonNull Throwable throwable,
            @Nullable Object... args);

    public abstract void logE(@NonNull String tag, @NonNull String msg, @Nullable Object... args);

    public abstract void logSuperFine(@NonNull String tag, @NonNull String msg,
            @Nullable Object... args);
}
