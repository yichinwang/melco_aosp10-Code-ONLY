package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static org.junit.Assert.*;

import android.hardware.usb.UsbDevice;

import org.junit.Before;
import org.junit.Test;

public class BlockingUsbAttachListenerTest {

    private static final String FAKE_USB_DEVICE_NAME = "fakeName";
    private static final String FAKE_USB_DEVICE_MANUFACTURE = "fakeManufacturer";
    private static final String FAKE_USB_DEVICE_PRODUCT = "fakeProduct";
    private static final String FAKE_USB_DEVICE_VERSION = "01";
    private static final String FAKE_USB_DEVICE_SERIAL = "12345ff35";
    private UsbDevice mUsbDevice;
    private BlockingUsbAttachListener mBlockingUsbAttachListener;

    @Before
    public void setUp() throws Exception {
        mUsbDevice = new UsbDevice(
                FAKE_USB_DEVICE_NAME,
                22,
                33,
                1,
                1,
                1,
                FAKE_USB_DEVICE_MANUFACTURE,
                FAKE_USB_DEVICE_PRODUCT,
                FAKE_USB_DEVICE_VERSION,
                FAKE_USB_DEVICE_SERIAL);
        mBlockingUsbAttachListener = new BlockingUsbAttachListener();
    }

    @Test
    public void onUsbDeviceAttachSuccess() {
        mBlockingUsbAttachListener.startListening(usbDevice -> true);
        mBlockingUsbAttachListener.onUsbDeviceAttach(0, mUsbDevice, true, 0);
        assertTrue(mBlockingUsbAttachListener.waitAttach(0));
    }

    @Test
    public void onUsbDeviceAttachFailure() {
        mBlockingUsbAttachListener.startListening(usbDevice -> false);
        mBlockingUsbAttachListener.onUsbDeviceAttach(0, mUsbDevice, true, 0);
        assertFalse(mBlockingUsbAttachListener.waitAttach(0));
    }

    @Test
    public void waitAttachShortTimeout() {
        mBlockingUsbAttachListener.startListening(usbDevice -> true);
        assertFalse(mBlockingUsbAttachListener.waitAttach(15));
    }

    @Test(expected = IllegalArgumentException.class)
    public void waitAttachIllegalValue() {
        mBlockingUsbAttachListener.waitAttach(-2);
    }
}