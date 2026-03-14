/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.SYS_CONFIGURED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_HOST;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_NONE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer.HOST_TIMEOUT_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer.HOST_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.REQUESTED_DEVICE_IS_NULL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;
import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;

public class UsbHostPerformerTest {

    private static final int PORT_NUM = 1;
    private static final String SERIAL = "123";
    private static final int DEFAULT_PID = 0x0000;
    private static final int MICRON_VID = 0x0424;
    private static final int APTIVE_VID = 0x2996;

    private ICmsContext mCmsContext;
    private UsbDevice mUsbDevice;
    private MediaHubDescriptorProvider mMHDescriptorProvider;
    private ICallbackListenerProvider mProvider;
    private BlockingUsbAttachListener mAttachListener;

    @Before
    public void setUp() {
        setupContext();
        mMHDescriptorProvider = new MediaHubDescriptorProvider(mCmsContext);
    }

    @Test
    public void testPerformMicron() {
        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);
        mMHDescriptorProvider.setMediaHubId(MICRON_VID, DEFAULT_PID);

        UsbHostPerformer performer =
                new UsbHostPerformer(mCmsContext, mMHDescriptorProvider, mProvider);
        Result result = performer.perform(PORT_NUM);
        verify(mCmsContext).setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_HOST);
        verify(mCmsContext, times(0)).setSystemProperty(SYS_USB_CONFIG,
                SYS_USB_CONFIG_NONE);

        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformAptive() {
        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);
        mMHDescriptorProvider.setMediaHubId(APTIVE_VID, DEFAULT_PID);

        UsbHostPerformer performer =
                new UsbHostPerformer(mCmsContext, mMHDescriptorProvider, mProvider);
        Result result = performer.perform(PORT_NUM);
        verify(mCmsContext).setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_HOST);
        verify(mCmsContext).setSystemProperty(SYS_USB_CONFIG, SYS_USB_CONFIG_NONE);

        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformAnotherDevice() {
        when(mUsbDevice.getSerialNumber()).thenReturn("0");
        mMHDescriptorProvider.setMediaHubId(APTIVE_VID, DEFAULT_PID);
        when(mAttachListener.waitAttach(anyInt())).thenReturn(false);

        UsbHostPerformer performer =
                new UsbHostPerformer(mCmsContext, mMHDescriptorProvider, mProvider);
        Result result = performer.perform(PORT_NUM);
        verify(mCmsContext).setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_HOST);

        assertEquals(CMS_TIMEOUT, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformNoDevice() {
        IDeviceInfoManager deviceInformationManager = mock(IDeviceInfoManager.class);
        when(mCmsContext.getLocalService(IDeviceInfoManager.class)).thenReturn(
                deviceInformationManager);
        DeviceInformation device = mock(DeviceInformation.class);
        when(deviceInformationManager.getDevices()).thenReturn(Collections.singletonList(device));
        when(device.getExtraData(eq(USB_ID))).thenReturn(SERIAL);
        when(device.getExtraData(eq(USB_HUBPORTNUM))).thenReturn(String.valueOf(PORT_NUM));
        when(device.getExtraData(eq(SYS_CONFIGURED))).thenReturn(null);

        UsbHostPerformer performer =
                new UsbHostPerformer(mCmsContext, mMHDescriptorProvider, mProvider);
        Result result = performer.perform(PORT_NUM);

        assertEquals(SUCCEED, result.getStatus());
    }

    private void setupContext() {
        mUsbDevice = mock(UsbDevice.class);
        mCmsContext = mock(ICmsContext.class);
        mProvider = mock(ICallbackListenerProvider.class);
        mAttachListener = mock(BlockingUsbAttachListener.class);

        IUsbManager usbManager = mock(IUsbManager.class);
        when(usbManager.getUsbDeviceById(anyInt())).thenReturn(mUsbDevice);
        when(usbManager.getCachedUsbDeviceById(anyInt())).thenReturn(mUsbDevice);
        when(mCmsContext.getLocalService(IUsbManager.class)).thenReturn(usbManager);

        ICallbackManager callbackManager = spy(new MockCallbackManager());
        when(mCmsContext.getLocalService(ICallbackManager.class)).thenReturn(callbackManager);

        IDeviceInfoManager deviceInformationManager = mock(IDeviceInfoManager.class);
        when(mCmsContext.getLocalService(IDeviceInfoManager.class)).thenReturn(
                deviceInformationManager);

        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mCmsContext.getSharedPreferences()).thenReturn(sharedPreferences);
        when(sharedPreferences.getInt(HOST_TIMEOUT_PREFERENCE_KEY,
                HOST_TIMEOUT_DEFAULT_VALUE)).thenReturn(1);

        DeviceInformation device = mock(DeviceInformation.class);
        when(deviceInformationManager.getDevices()).thenReturn(Collections.singletonList(device));
        when(device.getExtraData(eq(USB_ID))).thenReturn(SERIAL);
        when(device.getExtraData(eq(USB_HUBPORTNUM))).thenReturn(String.valueOf(PORT_NUM));
        when(device.getExtraData(eq(SYS_CONFIGURED))).thenReturn(Boolean.TRUE.toString());
        when(device.getConnected()).thenReturn(new HashSet<>(Collections.singletonList(CONN_USB)));

        when(mProvider.provideAttachListener()).thenReturn(mAttachListener);
        when(mAttachListener.waitAttach(anyInt())).thenReturn(true);
    }
}
