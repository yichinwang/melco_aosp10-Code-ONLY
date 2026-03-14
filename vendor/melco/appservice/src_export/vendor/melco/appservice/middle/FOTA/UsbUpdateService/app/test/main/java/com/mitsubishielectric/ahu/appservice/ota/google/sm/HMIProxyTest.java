package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
public class HMIProxyTest {

    @Mock USBAbstractSM mockUSBAbstractSM;
    private HMIProxy hmiProxy;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
        hmiProxy = new HMIProxy(mockUSBAbstractSM);
    }

    @Test
    public void onHMIEvent_USB_EVENT_INSTALLATION_ACCEPTED() {
        hmiProxy.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_ACCEPTED);
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_ACCEPTED);
    }

    @Test
    public void onHMIEvent_USB_EVENT_INSTALLATION_CANCEL() {
        hmiProxy.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_CANCELED);
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_INSTALLATION_CANCELED);
    }

    @Test
    public void onHMIEvent_USB_EVENT_REBOOT_RESPONSE() {
        hmiProxy.onHMIEvent(HMIEvent.USB_EVENT_REBOOT_RESPONSE);
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_REBOOT_RESPONSE);
    }

    @Test
    public void onHMIEvent_USB_EVENT_UPDATE_NOW_ACCEPTED() {
        hmiProxy.onHMIEvent(HMIEvent.USB_EVENT_UPDATE_NOW_ACCEPTED);
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_USB_UPDATE_NOW_ACCEPTED);
    }

    @Test
    public void onHMIEvent_EVENT_UPDATE_COMPLETE_RESPONSE() {
        hmiProxy.onHMIEvent(HMIEvent.EVENT_UPDATE_COMPLETE_RESPONSE);
        verify(mockUSBAbstractSM).sendSMMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE);
    }

    @Test
    public void onHMIEvent_default() {
        try {
            hmiProxy.onHMIEvent(HMIEvent.USB_EVENT_INSTALLATION_RESCHEDULED);
        } catch (Exception e){
            assertNotNull(e);
        }
    }
}