package com.mitsubishielectric.ahu.appservice.ota.google.ism;

import android.os.RemoteException;

import static org.mockito.Mockito.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.google.sm.USBAbstractSM;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ISMAdapterProxyTest {

    private ISMAdapterProxy ismAdapterProxy;

    @Mock private USBAbstractSM mockUSBAbstractSM;
    @Mock private IInfotainmentStateManagerService mockIInfotainmentStateManagerService;

    @Before
    public void setUp(){
        ismAdapterProxy = new ISMAdapterProxy(mockUSBAbstractSM);
    }

    @Test
    public void onIsmConnectAction() throws RemoteException {
        ismAdapterProxy.onIsmConnectAction(mockIInfotainmentStateManagerService);
        verify(mockUSBAbstractSM).sendSMMessage(Mockito.any());
    }
}