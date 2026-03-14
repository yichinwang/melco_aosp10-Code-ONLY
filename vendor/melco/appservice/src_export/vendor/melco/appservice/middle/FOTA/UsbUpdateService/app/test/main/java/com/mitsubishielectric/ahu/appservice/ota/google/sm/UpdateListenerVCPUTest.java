package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
public class UpdateListenerVCPUTest {

    @Mock private USBAbstractSM mockUSBAbstractSM;
    private UpdateListenerVCPU updateListenerVCPU;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
        updateListenerVCPU = new UpdateListenerVCPU(mockUSBAbstractSM);
    }

    @Test
    public void onUpdateProgress() {
        updateListenerVCPU.onUpdateProgress(EEcuType.VCPU, 0, 0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void testOnUpdateProgress() {
        updateListenerVCPU.onUpdateProgress(EEcuType.VCPU,  0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void onUpdateCompletion() {
        updateListenerVCPU.onUpdateCompletion(EEcuType.VCPU,0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }

    @Test
    public void onUpdateError() {
        updateListenerVCPU.onUpdateError(EEcuType.VCPU, "message", 0);
        Mockito.verify(mockUSBAbstractSM).sendSMMessage(Mockito.any(), Mockito.anyInt(), Mockito.anyInt());
    }
}