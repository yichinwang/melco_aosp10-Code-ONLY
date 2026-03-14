/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAoapCarlifePerformer.AOAP_CARLIFE_TIMEOUT_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAoapCarlifePerformer.AOAP_CARLIFE_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.STATUS_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceImpl;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

public class UsbAoapCarlifePerformerTest {

    private static final String SERIAL = "123";
    private static final int VENDOR_ID_GOOGLE = 0x18D1;
    private static final int PRODUCT_ID_AOAP = 0x2D00;
    private static final int PORT_NUM = 1;
    private ICmsContext mCmsContext;
    private UsbManager mUsbManager;
    private UsbDevice mUsbDevice;
    private UsbAoapCarlifePerformer usbAoapCarlifePerformer;
    private ICmsdClient mCmsdClient;
    private ICallbackListenerProvider mProvider;
    private BlockingUsbAttachListener mAttachListener;

    @Before
    public void setUp() {
        setupContext();

        usbAoapCarlifePerformer = new UsbAoapCarlifePerformer(mCmsContext, mProvider);
    }

    @Test
    public void testPerform() {
        doReturn(true).when(mCmsdClient).requestAoapCarlifeMode(anyString());
        when(mAttachListener.waitAttach(anyInt())).thenReturn(true);
        when(mUsbDevice.getVendorId()).thenReturn(VENDOR_ID_GOOGLE);
        when(mUsbDevice.getProductId()).thenReturn(PRODUCT_ID_AOAP);

        Result result = usbAoapCarlifePerformer.perform(PORT_NUM);

        assertEquals(SUCCEED, result.getStatus());
        assertEquals(mUsbDevice, result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformNonAoapDevice() {
        doReturn(true).when(mCmsdClient).requestAoapMode(anyString());
        when(mAttachListener.waitAttach(anyInt())).thenReturn(true);
        when(mUsbDevice.getVendorId()).thenReturn(0x0000);
        when(mUsbDevice.getProductId()).thenReturn(0x0000);

        Result result = usbAoapCarlifePerformer.perform(PORT_NUM);

        assertEquals(STATUS_FAILED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformSwitchFailed() {
        doReturn(false).when(mCmsdClient).requestAoapMode(anyString());
        Result result = usbAoapCarlifePerformer.perform(PORT_NUM);
        assertEquals(STATUS_FAILED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    @Test
    public void testPerformAlreadyInAOAP() {
        when(mUsbDevice.getVendorId()).thenReturn(VENDOR_ID_GOOGLE);
        when(mUsbDevice.getProductId()).thenReturn(PRODUCT_ID_AOAP);
        assertTrue(usbAoapCarlifePerformer.isModeActivated(PORT_NUM));
    }

    @Test
    public void testPerformAlreadyInAOAPNoUsbManager() {
        when(mCmsContext.getAndroidService(UsbManager.class)).thenReturn(null);
        assertFalse(usbAoapCarlifePerformer.isModeActivated(PORT_NUM));
    }

    @Test
    public void testPerformAlreadyInAOAPNoUsbDevice() {
        when(mUsbManager.getDeviceList()).thenReturn(new HashMap<>());
        assertFalse(usbAoapCarlifePerformer.isModeActivated(PORT_NUM));
    }

    @Test
    public void testPerformUsbManagerIsNull() {
        when(mCmsContext.getAndroidService(UsbManager.class)).thenReturn(null);

        Result result = usbAoapCarlifePerformer.perform(PORT_NUM);

        assertEquals(STATUS_FAILED, result.getStatus());
        assertNull(result.getDevice());
        assertNull(result.getUsbPath());
    }

    private void setupContext() {
        mCmsContext = mock(ICmsContext.class);
        IConnectionManagementService iService = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> iService)
                .when(mCmsContext)
                .getLocalService(IConnectionManagementService.class);
        mCmsdClient = mock(ICmsdClient.class);
        mUsbManager = mock(UsbManager.class);
        mUsbDevice = mock(UsbDevice.class);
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
        when(sharedPreferences.getInt(AOAP_CARLIFE_TIMEOUT_PREFERENCE_KEY,
                AOAP_CARLIFE_TIMEOUT_DEFAULT_VALUE)).thenReturn(1);

        when(mUsbDevice.getSerialNumber()).thenReturn(SERIAL);
        HashMap<String, UsbDevice> map = new HashMap<>();
        map.put("usbName", mUsbDevice);
        when(mCmsContext.getAndroidService(UsbManager.class)).thenReturn(mUsbManager);
        when(mCmsContext.getLocalService(ICmsdClient.class)).thenReturn(mCmsdClient);
        when(mUsbManager.getDeviceList()).thenReturn(map);


        DeviceInformation device = mock(DeviceInformation.class);
        when(deviceInformationManager.getDevices()).thenReturn(Collections.singletonList(device));
        when(device.getExtraData(eq(USB_ID))).thenReturn(SERIAL);
        when(device.getExtraData(eq(USB_HUBPORTNUM))).thenReturn(String.valueOf(PORT_NUM));
        when(device.getConnected()).thenReturn(new HashSet<>(Collections.singletonList(CONN_USB)));

        when(mProvider.provideAttachListener()).thenReturn(mAttachListener);
    }
}
