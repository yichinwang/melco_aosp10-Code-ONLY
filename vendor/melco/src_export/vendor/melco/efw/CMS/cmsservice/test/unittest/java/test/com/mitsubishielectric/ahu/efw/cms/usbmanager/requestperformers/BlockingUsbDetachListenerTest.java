package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static org.junit.Assert.*;

import android.hardware.usb.UsbDevice;

import org.junit.Before;
import org.junit.Test;

public class BlockingUsbDetachListenerTest {

    private static final String FAKE_USB_DEVICE_NAME = "fakeName";
    private static final String FAKE_USB_DEVICE_MANUFACTURE = "fakeManufacturer";
    private static final String FAKE_USB_DEVICE_PRODUCT = "fakeProduct";
    private static final String FAKE_USB_DEVICE_VERSION = "01";
    private static final String FAKE_USB_DEVICE_SERIAL = "12345ff35";
    private UsbDevice mUsbDevice;
    private BlockingUsbDetachListener mBlockingUsbAttachListener;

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
        mBlockingUsbAttachListener = new BlockingUsbDetachListener();
    }

    @Test
    public void onUsbDeviceAttachSuccess() {
        mBlockingUsbAttachListener.startListening(usbDevice -> true);
        mBlockingUsbAttachListener.onUsbDeviceDetach(0, mUsbDevice, true, 0);
        assertTrue(mBlockingUsbAttachListener.waitDetach(0));
    }

    @Test
    public void onUsbDeviceAttachFailure() {
        mBlockingUsbAttachListener.startListening(usbDevice -> false);
        mBlockingUsbAttachListener.onUsbDeviceDetach(0, mUsbDevice, true, 0);
        assertFalse(mBlockingUsbAttachListener.waitDetach(0));
    }

    @Test
    public void waitAttachShortTimeout() {
        mBlockingUsbAttachListener.startListening(usbDevice -> true);
        assertFalse(mBlockingUsbAttachListener.waitDetach(15));
    }

    @Test(expected = IllegalArgumentException.class)
    public void waitAttachIllegalValue() {
        mBlockingUsbAttachListener.waitDetach(-2);
    }

}