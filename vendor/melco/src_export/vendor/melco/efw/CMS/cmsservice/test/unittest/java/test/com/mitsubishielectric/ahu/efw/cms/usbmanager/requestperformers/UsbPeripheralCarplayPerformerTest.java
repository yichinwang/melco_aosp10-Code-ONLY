/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.APTIVE_MEDIA_HUB_PATH_NODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.MICROCHIP_MEDIA_HUB_PATH_NODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.DEBUG_DMM_USBROLE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_PORT_POWER;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.DMM_USBROLE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_IAP_NCM;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarplayPerformer.ROLE_SWITCH_CARPLAY_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.STATUS_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;
import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;

public class UsbPeripheralCarplayPerformerTest {
    private static final int PORT_NUM = 1;
    private static final String SERIAL = "123";
    private static final int APTIVE_MEDIAHUB_VID = 0x2996;
    private static final int MICRON_MEDIAHUB_VID = 0x0424;
    private ICmsContext mCmsContext;
    private UsbPeripheralCarplayPerformer mPerformer;
    private MediaHubDescriptorProvider mMHDescriptorProvider;
    private UsbDevice mUsbDevice;
    private ICmsdClient mCmsdClient;
    private ICallbackListenerProvider mProvider;
    private BlockingUsbAttachListener mAttachListener;
    private BlockingUsbDetachListener mDetachListener;

    @Before
    public void setUp() throws Exception {
        setupContext();
        mPerformer = new UsbPeripheralCarplayPerformer(mCmsContext, mMHDescriptorProvider,
                mProvider);
    }

    @Test
    public void testPerformNoMicron() {
        setupCorrectCallbackSequence();
        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
        verify(mCmsContext).setSystemProperty(eq(SYS_USB_PORT_DEVICE),
                eq(String.valueOf(PORT_NUM)));
        verify(mCmsContext).setSystemProperty(eq(SYS_OTG_MODE), eq(SYS_OTG_MODE_PERIPHERAL));
    }

    @Test
    public void testPerformMicron() {
        mMHDescriptorProvider.setMediaHubId(MICRON_MEDIAHUB_VID, 0);
        setupCorrectCallbackSequence();
        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertEquals(MICROCHIP_MEDIA_HUB_PATH_NODE, result.getUsbPath());
        verify(mCmsContext).setSystemProperty(eq(SYS_USB_PORT_DEVICE),
                eq(String.valueOf(PORT_NUM)));
        verify(mCmsContext).setSystemProperty(eq(SYS_OTG_MODE), eq(SYS_OTG_MODE_PERIPHERAL));
        verify(mCmsContext).setSystemProperty(eq(DEBUG_DMM_USBROLE), eq(DMM_USBROLE_PERIPHERAL));
    }

    @Test
    public void testPerformMicronWithoutExistingInterface() {
        mMHDescriptorProvider.setMediaHubId(MICRON_MEDIAHUB_VID, 0);
        setupCorrectCallbackSequence();
        when(mCmsContext.checkFileExists(MICROCHIP_MEDIA_HUB_PATH_NODE)).thenReturn(false);

        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
        verify(mCmsContext).setSystemProperty(eq(SYS_USB_PORT_DEVICE),
                eq(String.valueOf(PORT_NUM)));
        verify(mCmsContext).setSystemProperty(eq(SYS_OTG_MODE), eq(SYS_OTG_MODE_PERIPHERAL));
        verify(mCmsContext).setSystemProperty(eq(DEBUG_DMM_USBROLE), eq(DMM_USBROLE_PERIPHERAL));
    }

    @Test
    public void testPerformAptive() {
        mMHDescriptorProvider.setMediaHubId(APTIVE_MEDIAHUB_VID, 0);
        setupCorrectCallbackSequence();

        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertEquals(APTIVE_MEDIA_HUB_PATH_NODE, result.getUsbPath());

        verify(mCmsContext).setSystemProperty(eq(SYS_USB_PORT_DEVICE),
                eq(String.valueOf(PORT_NUM)));
        verify(mCmsContext).setSystemProperty(eq(SYS_OTG_MODE), eq(SYS_OTG_MODE_PERIPHERAL));
    }

    @Test
    public void testPerformAptiveWithoutExistingInterface() {
        mMHDescriptorProvider.setMediaHubId(APTIVE_MEDIAHUB_VID, 0);
        setupCorrectCallbackSequence();
        when(mCmsContext.checkFileExists(APTIVE_MEDIA_HUB_PATH_NODE)).thenReturn(false);

        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());

        verify(mCmsContext).setSystemProperty(eq(SYS_USB_PORT_DEVICE),
                eq(String.valueOf(PORT_NUM)));
        verify(mCmsContext).setSystemProperty(eq(SYS_OTG_MODE), eq(SYS_OTG_MODE_PERIPHERAL));
    }

    @Test
    public void testPerformAlreadyInPeripheralCarlife() {
        assertFalse(mPerformer.isModeActivated(PORT_NUM));
    }

    @Test
    public void testSwitchFailed() {
        when(mCmsdClient.requestCarplayMode(anyString())).thenReturn(false);
        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(STATUS_FAILED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformFirstTimeout() {
        setupCorrectCallbackSequence();
        when(mDetachListener.waitDetach(anyInt())).thenReturn(false);
        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(CMS_TIMEOUT, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformSecondTimeout() {
        setupCorrectCallbackSequence();
        when(mAttachListener.waitAttach(anyInt())).thenReturn(false);
        Result result = mPerformer.perform(PORT_NUM);
        assertEquals(CMS_TIMEOUT, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    private void setupCorrectCallbackSequence() {
        when(mCmsdClient.requestCarplayMode(anyString())).thenReturn(true);
        when(mAttachListener.waitAttach(anyInt())).thenReturn(true);
        when(mDetachListener.waitDetach(anyInt())).thenReturn(true);
    }

    private void setupContext() {
        mCmsContext = mock(ICmsContext.class);
        IConnectionManagementService iService = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> iService)
                .when(mCmsContext)
                .getLocalService(IConnectionManagementService.class);
        mUsbDevice = mock(UsbDevice.class);
        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);

        IDeviceInfoManager deviceInformationManager = mock(IDeviceInfoManager.class);
        when(mCmsContext.getLocalService(IDeviceInfoManager.class)).thenReturn(
                deviceInformationManager);

        DeviceInformation device = mock(DeviceInformation.class);
        when(deviceInformationManager.getDevices()).thenReturn(Collections.singletonList(device));
        when(device.getExtraData(eq(USB_ID))).thenReturn(SERIAL);
        when(device.getExtraData(eq(USB_HUBPORTNUM))).thenReturn(String.valueOf(PORT_NUM));
        when(device.getConnected()).thenReturn(new HashSet<>(Collections.singletonList(CONN_USB)));

        mCmsdClient = mock(ICmsdClient.class);
        when(mCmsContext.getLocalService(ICmsdClient.class)).thenReturn(mCmsdClient);

        ICallbackManager callbackManager = spy(new MockCallbackManager());
        when(mCmsContext.getLocalService(ICallbackManager.class)).thenReturn(callbackManager);

        IUsbManager usbManager = mock(IUsbManager.class);
        when(usbManager.getUsbDeviceById(anyInt())).thenReturn(mUsbDevice);
        when(usbManager.getCachedUsbDeviceById(anyInt())).thenReturn(mUsbDevice);
        when(mCmsContext.getLocalService(IUsbManager.class)).thenReturn(usbManager);

        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mCmsContext.getSharedPreferences()).thenReturn(sharedPreferences);
        when(sharedPreferences.getInt(eq(ROLE_SWITCH_CARPLAY_TIMEOUT_PREFERENCE_KEY),
                anyInt())).thenReturn(10);
        when(sharedPreferences.getInt(eq(UsbVbusResetPerformer.VBUS_DELAY_PREFERENCE_KEY),
                anyInt())).thenReturn(10);

        mMHDescriptorProvider = new MediaHubDescriptorProvider(mCmsContext);

        mProvider = mock(ICallbackListenerProvider.class);
        mAttachListener = mock(BlockingUsbAttachListener.class);
        mDetachListener = mock(BlockingUsbDetachListener.class);
        when(mProvider.provideAttachListener()).thenReturn(mAttachListener);
        when(mProvider.provideDetachListener()).thenReturn(mDetachListener);
        when(mCmsContext.checkFileExists(MICROCHIP_MEDIA_HUB_PATH_NODE)).thenReturn(true);
        when(mCmsContext.checkFileExists(APTIVE_MEDIA_HUB_PATH_NODE)).thenReturn(true);
    }
}
