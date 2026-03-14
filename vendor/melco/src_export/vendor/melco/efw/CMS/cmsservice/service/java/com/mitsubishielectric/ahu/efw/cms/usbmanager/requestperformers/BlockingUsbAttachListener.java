/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbAttachListenerEnum.ON_USB_DEVICE_ATTACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbAttachListenerEnum.START_LISTENING;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BlockingUsbAttachListenerEnum.WAIT_ATTACH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BLOCKING_USB_ATTACH_LISTENER;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public class BlockingUsbAttachListener extends CmsListenerAdapter
        implements IBlockingUsbAttachListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BLOCKING_USB_ATTACH_LISTENER);
    private final Semaphore mSemaphore = new Semaphore(1);
    private Predicate<UsbDevice> mDeviceFilter = usbDevice -> false;
    private boolean mResult = false;

    @Override
    public void onUsbDeviceAttach(
            int id, @NonNull UsbDevice usbDevice, boolean roleSwitch, int port) {
        if (mDeviceFilter.test(Objects.requireNonNull(usbDevice))) {
            mLog.i(ON_USB_DEVICE_ATTACH, "correct device attached");
            mResult = true;
            mSemaphore.release();
        }
    }

    @Override
    public final void startListening(@NonNull Predicate<UsbDevice> deviceFilter) {
        mLog.m(START_LISTENING);
        mDeviceFilter = Objects.requireNonNull(deviceFilter);
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mLog.w(START_LISTENING, e);
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public final boolean waitAttach(int timeout) {
        mLog.m(WAIT_ATTACH);
        try {
            if (timeout == 0) {
                mLog.i(WAIT_ATTACH, "Skip timeout starting");
            } else if (timeout > 0) {
                if (!mSemaphore.tryAcquire(timeout, TimeUnit.MILLISECONDS)) {
                    mLog.i(WAIT_ATTACH, "Timeout occurred");
                }
            } else {
                throw new IllegalArgumentException("Invalid timeout value");
            }
        } catch (InterruptedException e) {
            mLog.w(WAIT_ATTACH, e);
            Thread.currentThread().interrupt();
        }
        mLog.i(WAIT_ATTACH, mResult);
        return mResult;
    }
}
