package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.spy;

@RunWith(PowerMockRunner.class)
public class USBListenerProxyTest {
    @Mock private ArbiterAbstractSM mockArbiterAbstractSM;

    private USBListenerProxy usbListenerProxy;

    @Before
    public void init() {
        usbListenerProxy = spy(new USBListenerProxy(mockArbiterAbstractSM));
    }

    @Test
    public void onUSBAttach() {
        usbListenerProxy.onUSBAttach("test");
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_USB_MEDIA_STORAGE_DEVICE_MOUNTED);
    }

    @Test
    public void onUSBDetach() {
        usbListenerProxy.onUSBDetach();
        verify(mockArbiterAbstractSM).sendSMMessage(ASMMessage.SM_USB_MEDIA_STORAGE_DEVICE_UNMOUNTED);
    }
}
