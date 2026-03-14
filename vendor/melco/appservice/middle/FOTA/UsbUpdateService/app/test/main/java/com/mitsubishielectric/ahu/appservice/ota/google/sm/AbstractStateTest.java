package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import static junit.framework.TestCase.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.PrevMCPUUpdateResolver;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.UsbHmINotifier;
import com.mitsubishielectric.ahu.appservice.ota.google.ism.ISMAdapterProxy;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.sync.UpdateSync;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class AbstractStateTest {
    @Mock OuterFacade mockOuterFacade;
    @Mock USBAbstractSM mockUsbAbstractSM;
    @Mock ISMAdapterProxy mockIsmAdapter;
    @Mock UpdateSync mockUpdateSync;
    @Mock UpdateSyncLock mockUpdateSyncLock;
    @Mock UpdateSyncRetryCounter mockUpdateSyncRetryCounter;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;
    @Mock private PrevMCPUUpdateResolver mockPrevMCPUUpdateResolver;

    private AbstractState abstractState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp(){
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);
        when(mockOuterFacade.getPrevMCPUUpdateResolver()).thenReturn(mockPrevMCPUUpdateResolver);
        when(mockOuterFacade.getUpdateSyncRetryCounter()).thenReturn(mockUpdateSyncRetryCounter);
        when(mockOuterFacade.getUpdateSyncLock()).thenReturn(mockUpdateSyncLock);
        when(mockOuterFacade.getUpdateSync()).thenReturn(mockUpdateSync);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockIsmAdapter);

        abstractState = new AbstractState(mockUsbAbstractSM, mockOuterFacade){};
    }

    @Test
    public void constructorTesting(){
    }

    @Test
    public void getFacade() {
        abstractState.getFacade();
    }

    @Test
    public void getStateMachine() {
        abstractState.getStateMachine();
    }

    @Test
    public void enter() {
        abstractState.enter();
    }

    @Test
    public void test_setABSyncStatusTrue_on_SM_MESSAGE_ISM_CONNECTED() throws Exception {
        boolean startABSync = true;
        when(mockPrevMCPUUpdateResolver.isPrevMCPUUpdatedByUSB()).thenReturn(true);
        AbstractState spyAbstractState = PowerMockito.spy(abstractState);
        PowerMockito.when(spyAbstractState, "isUpdateSyncIfRequired").thenReturn(startABSync);

        assertFalse(abstractState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
        verify(mockIUpdateStatusSetter).setABSyncStatus(startABSync);
    }

    @Test
    public void test_setABSyncStatusFalse_on_SM_MESSAGE_ISM_CONNECTED() throws Exception {
        boolean startABSync = false;
        when(mockPrevMCPUUpdateResolver.isPrevMCPUUpdatedByUSB()).thenReturn(true);
        AbstractState spyAbstractState = PowerMockito.spy(abstractState);
        PowerMockito.when(spyAbstractState, "isUpdateSyncIfRequired").thenReturn(startABSync);

        assertFalse(abstractState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
        verify(mockIUpdateStatusSetter).setABSyncStatus(startABSync);
    }

    @Test
    public void test_setABSyncStatusTrue_on_SM_MESSAGE_SYSTEM_STATE_FULL_ENTER() throws Exception {
        boolean startABSync = true;
        when(mockPrevMCPUUpdateResolver.isPrevMCPUUpdatedByFOTA()).thenReturn(true);
        AbstractState spyAbstractState = PowerMockito.spy(abstractState);
        PowerMockito.when(spyAbstractState, "isUpdateSyncIfRequired").thenReturn(startABSync);

        assertFalse(abstractState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_FULL_ENTER)));
        verify(mockIUpdateStatusSetter).setABSyncStatus(startABSync);
    }

    @Test
    public void test_setABSyncStatusFalse_on_SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_SUCESS() throws Exception {
        assertTrue(abstractState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_SUCESS)));
        verify(mockIUpdateStatusSetter).setABSyncStatus(false);
    }

    @Test
    public void test_setABSyncStatusFalse_setStatus_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_FAILED() throws Exception {
        assertTrue(abstractState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_HASH_VERIFY_FAILED)));
        verify(mockIUpdateStatusSetter).setABSyncStatus(false);
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void exit() {
        abstractState.exit();
    }

    @Test
    public void processMessage() {
        Message message = new Message();
        message.what = 1;
        abstractState.processMessage(message);
    }

    @Test
    public void logState() {
        abstractState.logState("message");
    }

    @Test
    public void getName() {
        abstractState.getName();
    }

    @Test
    public void getName_nameNull() {
        Whitebox.setInternalState(abstractState, "mStateName", null);
        abstractState.getName();
    }

    @Test
    public void getStateName() {
        abstractState.getStateName();
    }

}