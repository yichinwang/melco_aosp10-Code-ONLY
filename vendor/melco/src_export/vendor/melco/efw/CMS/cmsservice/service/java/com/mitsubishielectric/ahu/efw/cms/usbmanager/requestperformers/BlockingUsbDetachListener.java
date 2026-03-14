/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbDetachListenerEnum.ON_USB_DEVICE_DETACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbDetachListenerEnum.START_LISTENING;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbDetachListenerEnum.WAIT_DETACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BLOCKING_USB_DETACH_LISTENER;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class BlockingUsbDetachListener extends CmsListenerAdapter
        implements IBlockingUsbDetachListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BLOCKING_USB_DETACH_LISTENER);
    private final Semaphore mSemaphore = new Semaphore(1);
    private Predicate<UsbDevice> mDeviceFilter = usbDevice -> false;
    private boolean mResult = false;

    @Override
    public void onUsbDeviceDetach(
            int id, @NonNull UsbDevice usbDevice, boolean roleSwitch, int port) {
        if (mDeviceFilter.test(Objects.requireNonNull(usbDevice))) {
            mLog.i(ON_USB_DEVICE_DETACH, "correct device detached");
            mResult = true;
            mSemaphore.release();
        }
    }

    public final void startListening(@NonNull Predicate<UsbDevice> deviceFilter) {
        mLog.w(START_LISTENING, deviceFilter);
        mDeviceFilter = Objects.requireNonNull(deviceFilter);
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mLog.w(START_LISTENING, e);
            Thread.currentThread().interrupt();
        }
    }

    public final boolean waitDetach(int timeout) {
        mLog.m(WAIT_DETACH);
        try {
            if (timeout == 0) {
                mLog.i(WAIT_DETACH, "Skip timeout starting");
            } else if (timeout > 0) {
                if (!mSemaphore.tryAcquire(timeout, TimeUnit.MILLISECONDS)) {
                    mLog.i(WAIT_DETACH, "Timeout occurred");
                }
            } else {
                throw new IllegalArgumentException("Invalid timeout value");
            }
        } catch (InterruptedException e) {
            mLog.w(WAIT_DETACH, e);
            Thread.currentThread().interrupt();
        }
        mLog.i(WAIT_DETACH, mResult);
        return mResult;
    }
}
