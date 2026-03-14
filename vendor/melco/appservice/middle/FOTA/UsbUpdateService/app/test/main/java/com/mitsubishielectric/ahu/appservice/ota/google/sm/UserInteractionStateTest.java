/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.google.copy.UsbCopyServiceAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.UsbHmINotifier;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class})
public class UserInteractionStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private UsbHmINotifier mockUsbHmiNotifier;
    @Mock private ConditionChecker conditionChecker;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private UserInteractionState userInteractionState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        when(mockOuterFacade.getConditionChecker()).thenReturn(conditionChecker);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        userInteractionState = new UserInteractionState( mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED() {
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_NOT_ENABLED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED(){
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED() {
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockUsbHmiNotifier);
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_COPY_SERVICE_CONNECTED() {
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_COPY_SERVICE_CONNECTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE() throws Exception {
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE() throws Exception {
        processMessage_SM_MESSAGE_NOT_ENOUGH_FREE_SPACE_AVAILABLE();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE() {
        when(mockOuterFacade.getUsbCopyServiceAdapter()).thenReturn(mock(UsbCopyServiceAdapter.class));
        doNothing().when(mock(UsbCopyServiceAdapter.class)).connect();
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_ENOUGH_FREE_SPACE_AVAILABLE)));
    }
    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED() {
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED() throws Exception {
        processMessage_SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_AUTO_UPDATE_IS_ENABLED() {
        when(mock(USBAbstractSM.class).getPathToUSBUpdateFile()).thenReturn("result");
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        doNothing().when(mock(ConditionChecker.class)).isEnoughFreeSpace(any(String.class));
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_IS_ENABLED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_SM_MESSAGE_AUTO_UPDATE_IS_ENABLED() throws Exception {
        processMessage_SM_MESSAGE_AUTO_UPDATE_IS_ENABLED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED() {
        when(mockOuterFacade.getHMINotifier()).thenReturn(mock(UsbHmINotifier.class));
        assertTrue(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(userInteractionState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS)));
    }

    @Test
    public void enter(){
        when(mockOuterFacade.getConditionChecker()).thenReturn(conditionChecker);
        userInteractionState.enter();
        verify(conditionChecker).isAutoUpdateEnabled();
    }
}
