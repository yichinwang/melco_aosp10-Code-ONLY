/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.copy.UsbCopyServiceAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.*;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

import static org.mockito.Matchers.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({UAHelper.class})
public class UpdateFileCopyStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private UsbHmINotifier mockUsbHmiNotifier;
    @Mock private UsbCopyServiceAdapter mockUsbCopyServiceAdapter;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private UpdateFileCopyState mupdateFileCopyState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp()
    {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(UAHelper.class);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        when(mockOuterFacade.getUsbCopyServiceAdapter()).thenReturn(mockUsbCopyServiceAdapter);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);

        mupdateFileCopyState = new UpdateFileCopyState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_enter() {
        mupdateFileCopyState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED() {
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED() throws Exception {
        when(mock(Object.class).toString()).thenReturn("result");
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        PowerMockito.when(UAHelper.class, "getPathToTemporaryDwlFile").thenReturn("result");
        when(mockOuterFacade.getUsbCopyServiceAdapter()).thenReturn(mockUsbCopyServiceAdapter);
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED, "result")));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED_FALSE() throws Exception {
        when(mock(Object.class).toString()).thenReturn("result");
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        when(mockUsbCopyServiceAdapter.copy(anyString(),anyString())).thenReturn(0x000001);

        PowerMockito.when(UAHelper.class, "getPathToTemporaryDwlFile").thenReturn("result");
        when(mockOuterFacade.getUsbCopyServiceAdapter()).thenReturn(mockUsbCopyServiceAdapter);
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED, "result")));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED() {
        doNothing().when(mockStateMachine).errorMessageToHMI(anyInt());
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED() throws Exception {
        processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED() throws Exception {
        doNothing().when(mockStateMachine).setPathToUSBUpdateFile(any());
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UPDATE_FILE_COPY_SUCCESS() {
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_UPDATE_FILE_COPY_SUCCESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UPDATE_FILE_COPY_FAILED() {
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_UPDATE_FILE_COPY_FAILED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_MEDIA_IS_MOUNTED() {
        assertTrue(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_MEDIA_IS_MOUNTED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_USB_MEDIA_IS_MOUNTED() throws Exception {
        processMessage_SM_MESSAGE_USB_MEDIA_IS_MOUNTED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mupdateFileCopyState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE)));
    }

    @Test
    public void exit(){
        when(mockOuterFacade.getUsbCopyServiceAdapter()).thenReturn(mockUsbCopyServiceAdapter);
        mupdateFileCopyState.exit();
        verify(mockUsbCopyServiceAdapter).disconnect();
    }

    @Test
    public void enter(){
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        mupdateFileCopyState.enter();
        verify(mockUsbHmiNotifier).startUpdateProgress();
    }
}
