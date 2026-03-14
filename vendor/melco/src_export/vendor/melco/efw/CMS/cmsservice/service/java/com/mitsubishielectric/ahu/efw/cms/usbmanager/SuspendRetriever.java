/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.readfile;
import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.USB_STATE_MATCH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SUSPEND_RETRIEVER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SuspendRetrieverEnum.PERFORM_CHECK;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SuspendRetrieverEnum.START_POLLING;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SuspendRetrieverEnum.STOP_POLLING;

import android.support.annotation.NonNull;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.io.File;
import java.util.Map;
import java.util.Objects;

public class SuspendRetriever {
    public static final String ROLE_SWITCH_STATE = "/sys/devices/virtual/android_usb/android0";
    private static final String CONFIGURED_STATE = "CONFIGURED";
    private static final LogdogCMS mLog = new LogdogCMSImpl(SUSPEND_RETRIEVER.ordinal());

    private final Object mPollingLock = new Object();

    private boolean mPolling = false;

    private final ICmsContext mContext;

    public SuspendRetriever(@NonNull ICmsContext cmsContext) {
        mContext = Objects.requireNonNull(cmsContext);
    }

    /** Force check for USB connection */
    public boolean performCheck() {
        mLog.m(PERFORM_CHECK);
        boolean result;
        synchronized (mPollingLock) {
            String devicePath =
                    mContext.getSharedPreferences().getString(ROLE_SWITCH_STATE, ROLE_SWITCH_STATE);

            result =
                    !new File(devicePath).exists()
                            || !CONFIGURED_STATE.equals(readfile(devicePath + "/state"));

            mLog.i(PERFORM_CHECK, "android0 not present or not configured: " + result);
            if (result) {
                if (mPolling) {
                    mPolling = false;
                }

                // generate
                Map<String, String> detachEvt = new ArrayMap<>();

                detachEvt.put("USB_STATE", "SUSPENDED");
                detachEvt.put("ACTION", "change");
                detachEvt.put("DEVPATH", USB_STATE_MATCH);
                detachEvt.put("SUBSYSTEM", "android_usb");

                mContext.getLocalService(CmsUEventObserver.class).handleUEvent(detachEvt);
            }
        }
        return result;
    }

    public boolean startPolling(int timerInMs) {
        mLog.m(START_POLLING, timerInMs);
        boolean result = false;

        if (!performCheck()) {
            synchronized (mPollingLock) {
                if (!mPolling) {
                    mPolling = true;
                    new Thread(new PollingThread(timerInMs)).start();
                    result = true;
                }
            }
        }
        return result;
    }

    public boolean stopPolling() {
        mLog.m(STOP_POLLING);
        boolean result = false;
        synchronized (mPollingLock) {
            if (mPolling) {
                mPolling = false;
                result = true;
            }
        }
        return result;
    }

    private class PollingThread implements Runnable {

        private final int mTimerInMs;

        private PollingThread(int timerInMs) {
            mTimerInMs = timerInMs;
        }

        @Override
        public void run() {
            mLog.i(SUSPEND_RETRIEVER, "thread starts");
            while (mPolling) {
                try {
                    Thread.sleep(mTimerInMs);
                    mLog.i(SUSPEND_RETRIEVER, "thread runs");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                synchronized (mPollingLock) {
                    if (!mPolling) {
                        break;
                    }
                    if (performCheck()) {
                        break;
                    }
                }
            }

            synchronized (mPollingLock) {
                mPolling = false;
            }
            mLog.i(SUSPEND_RETRIEVER, "thread finished");
        }
    }
}
