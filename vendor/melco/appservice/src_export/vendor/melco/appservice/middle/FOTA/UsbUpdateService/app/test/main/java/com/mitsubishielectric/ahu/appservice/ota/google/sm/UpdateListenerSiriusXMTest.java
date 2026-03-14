package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
public class UpdateListenerSiriusXMTest {

    @Mock private USBAbstractSM mockUSBAbstractSM;

    private UpdateListenerSiriusXM updateListenerSiriusXM;

    @Before
    public void setUp(){
        updateListenerSiriusXM = new UpdateListenerSiriusXM(mockUSBAbstractSM);
    }

    @Test
    public void onUpdateProgress() {
        updateListenerSiriusXM.onUpdateProgress(EEcuType.SXM,0,0);
        verify(mockUSBAbstractSM).sendSMMessage(any(), anyInt(), anyInt());
    }

    @Test
    public void testOnUpdateProgress() {
        updateListenerSiriusXM.onUpdateProgress(EEcuType.SXM,0);
        verify(mockUSBAbstractSM).sendSMMessage(any(), anyInt(), anyInt());
    }

    @Test
    public void onUpdateCompletion() {
        updateListenerSiriusXM.onUpdateCompletion(EEcuType.SXM,0);
        verify(mockUSBAbstractSM).sendSMMessage(any(), anyInt(), anyInt());
    }

    @Test
    public void onUpdateError() {
        updateListenerSiriusXM.onUpdateError(EEcuType.SXM,"message", 1);
        verify(mockUSBAbstractSM).sendSMMessage(any(), anyInt(), anyInt());
    }
}