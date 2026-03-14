package com.siriusxm.emma.platform.clientstatus;

import androidx.annotation.VisibleForTesting;

import com.siriusxm.emma.platform.log.CclLogger;
import android.util.Log;

public enum ClientStatus implements IClientStatus {
    INSTANCE;

    public static final String TAG = ClientStatus.class.getSimpleName();
    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                clientStatus.getClass().getCanonicalName().getBytes());
    }

    native void initNative();
    native void teardownNative();
    native void statusChangedNative(long ptr);

    private static long INVALID_PTR = -1L;
    private long mListenerPtr = -1L;
    private ClientStatusInfo clientStatus = new ClientStatusInfo();


    public void init() {
        initNative();
    }

    public void teardown() {
        mListenerPtr = INVALID_PTR;
        teardownNative();
    }

    @Override
    public void setListener(long ptr) {
        mListenerPtr = ptr;
    }

    @Override
    public boolean isReady() {
        return clientStatus.isReady;
    }

    @Override
    public boolean isBackground() {
        return clientStatus.isBackground;
    }

    @Override
    public boolean isLowMemory() {
        return clientStatus.isLowMemory;
    }

    @Override
    public boolean isAudioInterruption() {
        return clientStatus.isAudioInterruption;
    }

    @Override
    public boolean isInHibernation() {
        return clientStatus.isHibernation;
    }

    private boolean isListenerValid() {
        return mListenerPtr != INVALID_PTR;
    }

    @VisibleForTesting
    public long getListenerPtr() {
        return mListenerPtr;
    }


    // This setter is called in the onResume() and onPause() callbacks in the main activity.
    public void setIsBackground(boolean newValue) {
        Log.v(TAG, "setIsBackground called");
        if (clientStatus.isBackground != newValue) {
            clientStatus.isBackground = newValue;
            statusChanged();
        }
    }

    // This setter is called in the onTrimMemory() callback in the main activity.
    public void setIsLowMemory() {
        Log.v(TAG, "setIsLowMemory called");
        if (!clientStatus.isLowMemory) {
            clientStatus.isLowMemory = true;
            statusChanged();
            clientStatus.isLowMemory = false; //Set the internal value of isLowMemory back to false. At this point, Android does not notify apps when the system is no longer low on memory, so short of writing a custom memory monitor, this is the only way to prevent EMMA from irreversibly entering the low memory state.
        }
    }

    // This setter is called on SCREEN_OFF/SCREEN_ON events
    public void setIsHibernation(boolean newValue) {
        Log.v(TAG, "setIsHibernation called");
        if (clientStatus.isHibernation != newValue) {
            clientStatus.isHibernation = newValue;
            statusChanged();
        }
    }

    private void statusChanged() {
        Log.v(TAG, "statusChanged called");
        if(isListenerValid()) {
            Log.v(TAG, "listener valid");
            statusChangedNative(mListenerPtr);
        }
    }
}
