package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.google.sync.UpdateSync;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
public class UpdateListenerMCPUTest {

    @Mock private USBAbstractSM mockUSBAbstractSM;
    @Mock private OuterFacade mockOuterFacade;
    @Mock private UpdateSync mockUpdateSync;

    private UpdateListenerMCPU updateListenerMCPU;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
        updateListenerMCPU = new UpdateListenerMCPU(mockUSBAbstractSM);
    }

    @Test
    public void onUpdateProgress() {
        updateListenerMCPU.onUpdateProgress(EEcuType.MCPU,0,0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void testOnUpdateProgress() {
        updateListenerMCPU.onUpdateProgress(EEcuType.MCPU, 0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void onUpdateCompletion() {
        updateListenerMCPU.onUpdateCompletion(EEcuType.MCPU, 0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void onUpdateError() {
        updateListenerMCPU.onUpdateError(EEcuType.MCPU, "message", 0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void onSyncFinished() {
        Mockito.when(mockUSBAbstractSM.getFacade()).thenReturn(mockOuterFacade);
        Mockito.when(mockOuterFacade.getUpdateSync()).thenReturn(mockUpdateSync);
        Mockito.doNothing().when(mockUpdateSync).finish();
        updateListenerMCPU.onSyncFinished(0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }
}