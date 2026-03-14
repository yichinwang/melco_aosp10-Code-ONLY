package com.siriusxm.audio.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;

public class AudioLoggingImpl extends AudioLogging {

    AudioLoggingImpl() {
    }

    private boolean fineLoggingEnabled = false;

    @Override
    public void setFineLoggingEnabled(boolean enabled) {
        fineLoggingEnabled = enabled;
    }

    @Override
    public void logD(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        Log.d(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args));
    }

    @Override
    public void logV(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        Log.v(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args));
    }

    @Override
    public void logI(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        Log.i(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args));
    }

    @Override
    public void logW(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        Log.w(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args));
    }

    @Override
    public void logE(@NonNull String tag, @NonNull String msg, @NonNull Throwable throwable,
            @Nullable Object... args) {
        Log.e(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args), throwable);
    }

    @Override
    public void logE(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        Log.e(tag, "[AUD] " + "Thread -- " + Thread.currentThread().getName() + " " + String.format(
                msg, args));
    }

    @Override
    public void logSuperFine(@NonNull String tag, @NonNull String msg, @Nullable Object... args) {
        if (fineLoggingEnabled) {
            Log.d(tag, "[AUD][DBG] "
                    + "Thread -- "
                    + Thread.currentThread().getName()
                    + " "
                    + String.format(msg, args));
        }
    }
}
