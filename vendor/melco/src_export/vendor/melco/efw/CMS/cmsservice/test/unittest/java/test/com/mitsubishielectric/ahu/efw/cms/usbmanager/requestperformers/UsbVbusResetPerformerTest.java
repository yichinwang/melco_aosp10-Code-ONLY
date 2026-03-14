/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.DEBUG_DMM_USBROLE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_PORT_POWER;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.DMM_USBROLE_HOST;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_NONE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer.VBUS_DELAY_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer.VBUS_RESET_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;

public class UsbVbusResetPerformerTest extends BaseLogCompareTest {

    private static final int PORT_NUM = 1;
    private static final String SERIAL = "123";
    private static final int MICRON_MEDIAHUB_VID = 0x0424;
    private ICmsContext mCmsContext;
    private UsbDevice mUsbDevice;
    private UsbVbusResetPerformer mUsbVbusResetPerformer;
    private MediaHubDescriptorProvider mMHDescriptorProvider;
    private BlockingUsbAttachListener mAttachListener;
    private IDeviceInfoManager mDeviceInformationManager;

    @Before
    public void setUp() throws Exception {
        super.setUp();

        mCmsContext = getContext();
        mUsbDevice = mock(UsbDevice.class);
        ICallbackListenerProvider provider = mock(ICallbackListenerProvider.class);

        mDeviceInformationManager = mock(IDeviceInfoManager.class);
        when(mCmsContext.getLocalService(IDeviceInfoManager.class)).thenReturn(
                mDeviceInformationManager);
        DeviceInformation device = mock(DeviceInformation.class);
        when(mDeviceInformationManager.getDevices()).thenReturn(Collections.singletonList(device));
        when(device.getExtraData(eq(USB_ID))).thenReturn(SERIAL);
        when(device.getExtraData(eq(USB_HUBPORTNUM))).thenReturn(String.valueOf(PORT_NUM));
        when(device.getConnected()).thenReturn(new HashSet<>(Collections.singletonList(CONN_USB)));
        IUsbManager usbManager = mCmsContext.getLocalService(IUsbManager.class);
        doReturn(mUsbDevice).when(usbManager).getUsbDeviceById(anyInt());
        doReturn(mUsbDevice).when(usbManager).getCachedUsbDeviceById(anyInt());

        mAttachListener = mock(BlockingUsbAttachListener.class);
        when(provider.provideAttachListener()).thenReturn(mAttachListener);
        when(mAttachListener.waitAttach(anyInt())).thenReturn(true);

        mMHDescriptorProvider = new MediaHubDescriptorProvider(mCmsContext);
        mUsbVbusResetPerformer = new UsbVbusResetPerformer(mCmsContext, mMHDescriptorProvider,
                provider);
        getContext().getSharedPreferences().edit().putInt(VBUS_DELAY_PREFERENCE_KEY, 1).apply();
        getContext().getSharedPreferences().edit().putInt(VBUS_RESET_TIMEOUT_PREFERENCE_KEY,
                1).apply();
    }

    @Test
    public void testPerformNoMicron() {
        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);

        Result result = mUsbVbusResetPerformer.perform(PORT_NUM);
        verify(mCmsContext, timeout(1000).times(2))
                .setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_PORT_POWER, "disable");
        verify(mCmsContext).setSystemProperty(SYS_USB_CONFIG, SYS_USB_CONFIG_NONE);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformMicron() {
        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);
        mMHDescriptorProvider.setMediaHubId(MICRON_MEDIAHUB_VID, 0);
        Result result = mUsbVbusResetPerformer.perform(PORT_NUM);
        verify(mCmsContext, timeout(1000).times(2))
                .setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_PORT_POWER, "disable");
        verify(mCmsContext).setSystemProperty(DEBUG_DMM_USBROLE, DMM_USBROLE_HOST);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformAnotherDevice() {
        when(mUsbDevice.getSerialNumber()).thenReturn("0");
        when(mAttachListener.waitAttach(anyInt())).thenReturn(false);

        Result result = mUsbVbusResetPerformer.perform(PORT_NUM);
        verify(mCmsContext, timeout(1000).times(2))
                .setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_PORT_POWER, "disable");

        assertEquals(CMS_TIMEOUT, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformNoDevice() {
        when(mDeviceInformationManager.getDevices()).thenReturn(Collections.EMPTY_LIST);

        Result result = mUsbVbusResetPerformer.perform(PORT_NUM);
        verify(mCmsContext, timeout(1000).times(2))
                .setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(PORT_NUM));
        verify(mCmsContext).setSystemProperty(SYS_OTG_PORT_POWER, "disable");

        assertEquals(SUCCEED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }
}
