package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.SYS_CONFIGURED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyMap;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;

import java.util.HashMap;
import java.util.Map;

public class UsbObserverTest extends BaseLogCompareTest {
    private UsbObserver mObserver;
    private ConnectionManagementServiceImpl mServiceImpl;

    public void testOnUEventSuspend() {
        DeviceInformation info = mServiceImpl.createDevice();
        info.setExtraData(Constants.DeviceInfoKey.USB_ID, "0123456789");
        info.setConnected(Constants.ConnectionMethodKey.CONN_USB);
        info.setExtraData(SYS_CONFIGURED, Boolean.TRUE.toString());

        UsbTestEvent event = new UsbTestEvent();
        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", "change");
        event.put("DEVPATH", UsbObserver.USB_STATE_MATCH);
        event.put("SUBSYSTEM", "android_usb");

        getContext().getLocalService(IUsbManager.class)
                .handleUsbAttach(info.getId(), getDefaultMockedUsbDevice());

        getContext().getLocalService(IUsbManager.class).setSwitchModeFlag(info.getId());

        mObserver.onUEvent(event);

        assertFalse("Connection by USB is not expected",
                info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));
    }

    public void testOnUEEventIfUsbDeviceIsNull() {
        DeviceInformation info = mServiceImpl.createDevice();
        info.setConnected(Constants.ConnectionMethodKey.CONN_USB);
        info.setExtraData(SYS_CONFIGURED, Boolean.TRUE.toString());

        UsbTestEvent event = new UsbTestEvent();
        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", "change");
        event.put("DEVPATH", UsbObserver.USB_STATE_MATCH);
        event.put("SUBSYSTEM","android_usb");

        getContext().getLocalService(IUsbManager.class).handleUsbAttach(info.getId(), null);
        getContext().getLocalService(IUsbManager.class).setSwitchModeFlag(info.getId());

        mObserver.onUEvent(event);

        assertFalse("Connection by USB is not expected",
                info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));
    }

    public void testOnUEventIsUsbStateWithInvalidActions() {
        DeviceInformation info = mServiceImpl.createDevice();
        info.setConnected(Constants.ConnectionMethodKey.CONN_USB);

        final String invalid = "Invalid";
        UsbTestEvent event = new UsbTestEvent();
        event.put("USB_STATE", invalid);
        event.put("ACTION", invalid);
        event.put("DEVPATH", invalid);
        event.put("SUBSYSTEM", invalid);

        IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);

        usbManager.handleUsbAttach(info.getId(), null);
        usbManager.setSwitchModeFlag(info.getId());

        mObserver.onUEvent(event);
        Runnable assertion = () -> {
            assertNull(usbManager.getLastFrontPortDevice().getUsbDevice());
            assertTrue("Expected connection by USB", info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));
        };

        mObserver.onUEvent(event);
        assertion.run();

        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", "change");
        event.put("DEVPATH", invalid);

        mObserver.onUEvent(event);
        assertion.run();

        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", invalid);
        event.put("DEVPATH", UsbObserver.USB_STATE_MATCH);

        mObserver.onUEvent(event);
        assertion.run();

        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", "change");
        event.put("DEVPATH", UsbObserver.USB_STATE_MATCH);
        event.put("SUBSYSTEM", invalid);

        mObserver.onUEvent(event);
        assertion.run();

    }

    public void testOnUEventIsUsbStateWithInvalidUsbDeviceSerialNumber() {
        UsbDevice device = getDefaultMockedUsbDevice();
        when(device.getSerialNumber()).thenReturn(null);
        UsbTestEvent event = new UsbTestEvent();
        event.put("USB_STATE", "SUSPENDED");
        event.put("ACTION", "change");
        event.put("DEVPATH", UsbObserver.USB_STATE_MATCH);
        event.put("SUBSYSTEM","android_usb");

        // generate usb attach to update device information
        Intent usbAttach = new Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        usbAttach.putExtra(UsbManager.EXTRA_DEVICE, device);
        getCmsBroadcastReceiver().handle(getContext(), usbAttach);

        assertTrue(getService().getDevices().isEmpty());

        mObserver.onUEvent(event);
        verify(getCallbackManager(), times(0))
                .onUsbDeviceAttach(anyInt(), eq(device), anyBoolean(), anyInt());
    }

    private UsbDevice getDefaultMockedUsbDevice() {
        UsbDevice device = mock(UsbDevice.class);
        when(device.getSerialNumber()).thenReturn("0123456789");
        when(device.getDeviceName()).thenReturn("TestUsbDevice");
        return device;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mServiceImpl = getService();

        mObserver = new UsbObserver(getContext(),
                mServiceImpl,
                getDeviceInformationManager(),
                getCallbackManager());
    }

    private class UsbTestEvent extends HashMap<String, String> {
    }
}
