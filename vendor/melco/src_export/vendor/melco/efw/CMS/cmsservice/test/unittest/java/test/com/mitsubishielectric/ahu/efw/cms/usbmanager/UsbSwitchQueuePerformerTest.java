/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.SYS_CONFIGURED;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_PORT_POWER;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_PERIPHERAL;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbAccessoryPerformer.AOA_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbHostPerformer.HOST_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarlifePerformer.ROLE_SWITCH_CARLIFE_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbPeripheralCarplayPerformer.ROLE_SWITCH_CARPLAY_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.UsbVbusResetPerformer.VBUS_RESET_TIMEOUT_PREFERENCE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.hardware.usb.UsbDevice;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.UsbModeCallback;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.BlockingUsbAttachListener;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.BlockingUsbDetachListener;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.ICallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class UsbSwitchQueuePerformerTest extends BaseLogCompareTest {

    private static final int PORT_NUM = 0;
    private static final String USB_SERIAL = "123765396174172";

    private MediaHubDescriptorProvider mMHDescriptorProvider;
    private ICmsContext mCmsContext;
    private UsbModeCallback mCallbackMock;
    private CmsCallback mInternalCallbackMock;
    private UsbDevice mAospUsb;
    private ICallbackListenerProvider mCallbackListenerProvider;
    @Captor
    private ArgumentCaptor<UsbModeResponse> mUsbModeResponseCaptor;

    @Before
    public void setUp() throws Exception {
        super.setUp();
        MockitoAnnotations.initMocks(this);

        mAospUsb = mock(UsbDevice.class);
        mCallbackMock = spy(UsbModeCallback.class);
        mInternalCallbackMock = new CmsCallback();
        mCmsContext = getContext();
        mMHDescriptorProvider = new MediaHubDescriptorProvider(mCmsContext);
        mCallbackListenerProvider = mock(ICallbackListenerProvider.class);

        BlockingUsbAttachListener attachListener = mock(BlockingUsbAttachListener.class);
        BlockingUsbDetachListener detachListener = mock(BlockingUsbDetachListener.class);
        doReturn(attachListener).when(mCallbackListenerProvider).provideAttachListener();
        doReturn(detachListener).when(mCallbackListenerProvider).provideDetachListener();

        doReturn(true).when(attachListener).waitAttach(anyInt());
        doReturn(true).when(detachListener).waitDetach(anyInt());

        DeviceInformationManager deviceInfoManager = getDeviceInformationManager();
        DeviceInformation device = deviceInfoManager.createDevice();
        deviceInfoManager.setExtraData(device.getId(), USB_ID, USB_SERIAL);
        deviceInfoManager.setExtraData(device.getId(), USB_HUBPORTNUM, String.valueOf(PORT_NUM));
        deviceInfoManager.setConnected(device.getId(), CONN_USB, true);
        deviceInfoManager.setExtraData(device.getId(), SYS_CONFIGURED, Boolean.TRUE.toString());

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt("usb.vbusreset.power_disabled", 100)
                .apply();

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt(VBUS_RESET_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt(AOA_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt(ROLE_SWITCH_CARPLAY_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt(HOST_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();

        mCmsContext.getSharedPreferences()
                .edit()
                .putInt(ROLE_SWITCH_CARLIFE_TIMEOUT_PREFERENCE_KEY, 100)
                .apply();
    }

    public void testHostPerform() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.HOST_GENERAL,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);

        assertEquals(String.valueOf(PORT_NUM), mCmsContext.getSystemProperty(SYS_USB_PORT_DEVICE));
        assertEquals("host", mCmsContext.getSystemProperty(SYS_OTG_MODE));
    }

    public void testVbusResetPerform() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.VBUS_RESET,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        verify(mCmsContext).setSystemProperty(SYS_OTG_PORT_POWER, "disable");
    }

    public void testAoapPerformer() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        Mockito.when(getCmsdClientMock().requestAoapCarlifeMode(USB_SERIAL)).thenReturn(true);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.AOAP_SWITCH,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        verify(mCallbackMock).onFinish(mUsbModeResponseCaptor.capture());
    }

    public void testUsbPeripheralCarplayPerformer() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        Mockito.when(getCmsdClientMock().requestCarplayMode(USB_SERIAL)).thenReturn(true);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARPLAY,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        assertEquals(String.valueOf(PORT_NUM), mCmsContext.getSystemProperty(SYS_USB_PORT_DEVICE));
        assertEquals(SYS_OTG_MODE_PERIPHERAL, mCmsContext.getSystemProperty(SYS_OTG_MODE));
    }

    public void testUsbAoapCarlifePerformer() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        Mockito.when(getCmsdClientMock().requestAoapCarlifeMode(USB_SERIAL)).thenReturn(true);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.AOAP_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        verify(mCallbackMock).onFinish(mUsbModeResponseCaptor.capture());
    }

    public void testUsbPeripheralCarlifePerformer() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);
        Mockito.when(getCmsdClientMock().requestPeripheralCarlifeMode(USB_SERIAL)).thenReturn(true);
        UsbModeRequest request = new UsbModeRequest(PORT_NUM, UsbModeRequest.PERIPHERAL_CARLIFE,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        assertEquals(String.valueOf(PORT_NUM), mCmsContext.getSystemProperty(SYS_USB_PORT_DEVICE));
        assertEquals(SYS_OTG_MODE_PERIPHERAL, mCmsContext.getSystemProperty(SYS_OTG_MODE));
    }

    public void testProcessUnknownMode() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);

        UsbModeRequest request = new UsbModeRequest(PORT_NUM, 0,
                UsbModeRequest.FLAG_WAIT_RECONNECTING);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        assertEquals(UsbModeResponse.APP_ERR_BAD_REQUEST,
                mCallbackMock.getUsbModeResponse().getStatus());
    }

    public void testProcessUnknownModeNoResp() {
        when(mAospUsb.getSerialNumber()).thenReturn(USB_SERIAL);

        UsbModeRequest request = new UsbModeRequest(PORT_NUM, 0, 0);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        assertEquals(UsbModeResponse.DEPRECATED,
                mCallbackMock.getUsbModeResponse().getStatus());
    }

    public void testPerformInvalidPortNum() {
        UsbModeRequest request = new UsbModeRequest(-1, 0);
        UsbSwitchQueuePerformer performer = new UsbSwitchQueuePerformer(request,
                mCallbackMock,
                mCmsContext,
                mMHDescriptorProvider,
                mCallbackListenerProvider);
        performer.processRequest(mInternalCallbackMock);
        assertEquals(UsbModeResponse.APP_ERR_BAD_REQUEST,
                mCallbackMock.getUsbModeResponse().getStatus());
    }

}
