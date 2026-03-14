package com.mitsubishielectric.ahu.appservice.ota.arbiter.ism;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ASMMessage;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.ArbiterAbstractSM;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.sm.OuterFacade;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        OuterFacade.class,
        ISMController.class
})
public class ISMControllerTest {
    @Mock private ArbiterAbstractSM mockSM;
    @Mock private IInfotainmentStateManagerService mockStateManagerService;

    private ISMController ismController;

    @Before
    public void init(){
        ismController = spy(new ISMController(mockSM));
    }

    @Test
    public void onIsmConnectAction() throws RemoteException {
        ismController.onIsmConnectAction(mockStateManagerService);
        verify(mockSM).sendSMMessage(ASMMessage.SM_MESSAGE_ISM_CONNECTED);
    }

    @Test
    public void notifyFotaUpdateStateChanged_IsmConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", true);
        EFotaUpdateState testState = EFotaUpdateState.UNKNOWN;

        ismController.notifyFotaUpdateStateChanged(testState);

        verify(mockSM).sendSMMessage(any(ASMMessage.class));
        verify(ismController).fotaUpdateStateChanged(testState);
    }

    @Test
    public void notifyFotaUpdateStateChanged_IsmNOTConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", false);
        EFotaUpdateState testState = EFotaUpdateState.UNKNOWN;

        ismController.notifyFotaUpdateStateChanged(testState);

        verify(mockSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
    }

    @Test
    public void notifyMotaUpdateStateChanged_IsmConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", true);
        EMotaUpdateStatus testState = EMotaUpdateStatus.AVAILABLE;

        ismController.notifyMotaUpdateStateChanged(testState);

        verify(mockSM).sendSMMessage(any(ASMMessage.class));
        verify(ismController).motaUpdateStateChanged(testState);
    }

    @Test
    public void notifyMotaUpdateStateChanged_IsmNOTConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", false);
        EMotaUpdateStatus testState = EMotaUpdateStatus.AVAILABLE;

        ismController.notifyMotaUpdateStateChanged(testState);

        verify(mockSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
    }

    @Test
    public void notifyTBMFotaUpdateStateChanged_IsmConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", true);
        ETbmFotaUpdateStatus testState = ETbmFotaUpdateStatus.AVAILABLE;
        ismController.notifyTBMFotaUpdateStateChanged(testState);
        verify(mockSM).sendSMMessage(any(ASMMessage.class));
        verify(ismController).tbmFotaUpdateStateChanged(testState);
    }

    @Test
    public void notifyTBMFotaUpdateStateChanged_IsmNOTConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", false);
        ETbmFotaUpdateStatus testState = ETbmFotaUpdateStatus.AVAILABLE;
        ismController.notifyTBMFotaUpdateStateChanged(testState);
        verify(mockSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
    }

    @Test
    public void notifyROVFotaUpdateStateChanged_IsmConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", true);
        ETbmFotaUpdateStatus testState = ETbmFotaUpdateStatus.AVAILABLE;
        ismController.notifyROVFotaUpdateStateChanged(testState);
        verify(mockSM).sendSMMessage(any(ASMMessage.class));
        verify(ismController).tbmFotaUpdateStateChanged(testState);
    }

    @Test
    public void notifyROVFotaUpdateStateChanged_IsmNOTConnected() throws Exception {
        Whitebox.setInternalState(ismController, "mIsmConnected", false);
        ETbmFotaUpdateStatus testState = ETbmFotaUpdateStatus.AVAILABLE;
        ismController.notifyROVFotaUpdateStateChanged(testState);
        verify(mockSM).sendSMMessage(ASMMessage.SM_CANNOT_NOTIFY_ISM_IT_IS_NOT_CONNECTED);
    }

    @Test
    public void getFotaNotifyMessage_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_FOTA_UPDATE_STATE_AVAILABLE, Whitebox.invokeMethod(ismController, "getFotaNotifyMessage", EFotaUpdateState.AVAILABLE));
    }

    @Test
    public void getFotaNotifyMessage_NOT_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_FOTA_UPDATE_STATE_NOT_AVAILABLE, Whitebox.invokeMethod(ismController, "getFotaNotifyMessage", EFotaUpdateState.NOT_AVAILABLE));
    }

    @Test
    public void getFotaNotifyMessage_UNKNOWN() throws Exception {
        assertEquals(ASMMessage.SM_NO_MESSAGE_FOUND, Whitebox.invokeMethod(ismController, "getFotaNotifyMessage", EFotaUpdateState.UNKNOWN));
    }

    @Test
    public void getMotaNotifyMessage_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_MOTA_UPDATE_STATE_AVAILABLE, Whitebox.invokeMethod(ismController, "getMotaNotifyMessage", EMotaUpdateStatus.AVAILABLE));
    }

    @Test
    public void getMotaNotifyMessage_NOT_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_MOTA_UPDATE_STATE_NOT_AVAILABLE, Whitebox.invokeMethod(ismController, "getMotaNotifyMessage", EMotaUpdateStatus.NOT_AVAILABLE));
    }


    @Test
    public void getTBMNotifyMessage_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_TBM_UPDATE_STATE_AVAILABLE, Whitebox.invokeMethod(ismController, "getTBMNotifyMessage", ETbmFotaUpdateStatus.AVAILABLE));
    }

    @Test
    public void getTBMNotifyMessage_NOT_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_TBM_UPDATE_STATE_NOT_AVAILABLE, Whitebox.invokeMethod(ismController, "getTBMNotifyMessage", ETbmFotaUpdateStatus.NOT_AVAILABLE));
    }

    @Test
    public void getROVNotifyMessage_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_ROV_UPDATE_STATE_AVAILABLE, Whitebox.invokeMethod(ismController, "getROVNotifyMessage", ETbmFotaUpdateStatus.AVAILABLE));
    }

    @Test
    public void getROVNotifyMessage_NOT_AVAILABLE() throws Exception {
        assertEquals(ASMMessage.SM_NOTIFY_ROV_UPDATE_STATE_NOT_AVAILABLE, Whitebox.invokeMethod(ismController, "getROVNotifyMessage", ETbmFotaUpdateStatus.NOT_AVAILABLE));
    }

}
