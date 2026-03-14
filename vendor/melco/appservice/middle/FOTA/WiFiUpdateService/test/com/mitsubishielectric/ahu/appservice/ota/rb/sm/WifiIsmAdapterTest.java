/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Binder;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate.SystemStateProxy;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"
})
@PrepareForTest({
        MelcoPL.class,
        SystemStateProxy.class,
        FOTAStateMachine.class,
        WifiIsmAdapter.class,
        Handler.class
})
public class WifiIsmAdapterTest {
    @Mock private IInfotainmentStateManagerService mockIsm;
    @Mock private OuterFacade mockOuterFacade;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private SystemStateProxy mockSystemStateProxy;

    private Handler mockHandler = PowerMockito.mock(Handler.class);
    private FOTAStateMachine mockFotaStateMachine = PowerMockito.mock(FOTAStateMachine.class);

    private WifiIsmAdapter mWifiIsmAdapter;

    @Before
    public void setUp() throws Exception {
        when(mockFotaStateMachine.getFacade()).thenReturn(mockOuterFacade);
        PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        whenNew(SystemStateProxy.class).withAnyArguments().thenReturn(mockSystemStateProxy);
        when(mockFotaStateMachine.getFacade().getLogdogAdapter()).thenReturn(mockLogdogAdapter);

        mWifiIsmAdapter = new WifiIsmAdapter(mockFotaStateMachine);
    }

    @Test
    public void fotaUpdateStateChanged_else() {
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(false);
        PowerMockito.when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        when(mockHandler.postDelayed(any(), anyLong())).thenReturn(true);
        mWifiIsmAdapter.fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
    }

    @Test
    public void fotaUpdateStateChanged_true_NOT_AVAILABLE() {
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        PowerMockito.when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        when(mockHandler.postDelayed(any(), anyLong())).thenReturn(true);
        mWifiIsmAdapter.fotaUpdateStateChanged(EFotaUpdateState.NOT_AVAILABLE);
    }

    @Test
    public void fotaUpdateStateChanged_true_FINISHED() {
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        PowerMockito.when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        when(mockHandler.postDelayed(any(), anyLong())).thenReturn(true);
        mWifiIsmAdapter.fotaUpdateStateChanged(EFotaUpdateState.FINISHED);
    }

    @Test
    public void fotaUpdateStateChanged_true_default() {
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        PowerMockito.when(mockFotaStateMachine.getHandler()).thenReturn(mockHandler);
        mWifiIsmAdapter.fotaUpdateStateChanged(EFotaUpdateState.UNKNOWN);
    }

    @Test
    public void onIsmConnectAction() throws RemoteException {
        mWifiIsmAdapter.onIsmConnectAction(mockIsm);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED);
        verify(mockIsm).subscribeSystemStateTransitionFotaUpdate(any(SystemStateTransitionBlockedProxy.class));
    }
}