/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.unpack.Unpacker;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.*;

public class UnpackingStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private Unpacker mockUnpacker;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private UnpackProxy mockUnpackProxy;
    @Mock private VersionStore mockVersionStore;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private UnpackingState unpackingState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getUnpacker()).thenReturn(mockUnpacker);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        unpackingState = new UnpackingState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_enter() {
        unpackingState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_PACKAGE_UNPACK_SUCCESS() {
        when(mockOuterFacade.getUnpackProxy()).thenReturn(mockUnpackProxy);
        when(mockUnpackProxy.getPackageVersionInfo()).thenReturn(mock(PackageVersionInfo.class));
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_SUCCESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_PACKAGE_UNPACK_ERROR() {
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        doNothing().when(mockStateMachine).errorMessageToHMI(any(String.class), anyInt());
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_ERROR, "result")));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_PACKAGE_UNPACK_ERROR() throws Exception {
        processMessage_SM_MESSAGE_PACKAGE_UNPACK_ERROR();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED() {
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED() throws Exception {
        processMessage_SM_MESSAGE_USB_SYSTEM_INSTALLATION_NOT_ALLOWED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_MCPU_IS_NOT_UNPACKED() {
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_IS_NOT_UNPACKED)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_MCPU_IS_NOT_UNPACKED() throws Exception {
        processMessage_SM_MESSAGE_MCPU_IS_NOT_UNPACKED();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_MCPU_IS_UNPACKED() {
        when(mockOuterFacade.getArbitrationController()).thenReturn(mock(ArbiterServiceController.class));
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_IS_UNPACKED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_INSTALLATION_GRANTED() {
        assertTrue(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(unpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE)));
    }

    @Test
    public void enter(){
        when(mockOuterFacade.getUnpacker()).thenReturn(mockUnpacker);
        unpackingState.enter();
        verify(mockUnpacker).unpack();
    }
}
