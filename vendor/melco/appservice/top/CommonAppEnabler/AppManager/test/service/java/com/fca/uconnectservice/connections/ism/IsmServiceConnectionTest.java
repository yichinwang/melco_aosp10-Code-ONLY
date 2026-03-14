/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.ism;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@PrepareForTest({
        IInfotainmentStateManagerService.class,
        InfortaimentStateManager.class,
        MLog.class,
        ComponentName.class,
        ServiceConnection.class,
        IBinder.class,
        IsmServiceConnection.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.ism.InfortaimentStateManager"})
@RunWith(PowerMockRunner.class)
public class IsmServiceConnectionTest {

    private IsmServiceConnection mConnection;

    private IInfotainmentStateManagerService mServiceMock;

    private InfortaimentStateManager mManagerMock;

    private ComponentName mNameMock;

    private IBinder mIBinderMock;

    private void resetInstance() {
        Whitebox.setInternalState(mConnection, "sConnection", (IsmServiceConnection) null,
                IsmServiceConnection.class);
    }

    @Before
    public void createInstance() throws Exception {
        mManagerMock = mock(InfortaimentStateManager.class);
        mServiceMock = mock(IInfotainmentStateManagerService.class);
        mNameMock = mock(ComponentName.class);
        mIBinderMock = mock(IBinder.class);
        mockStatic(MLog.class);
        mockStatic(IInfotainmentStateManagerService.Stub.class);

        whenNew(InfortaimentStateManager.class).withNoArguments().thenReturn(mManagerMock);

        mConnection = IsmServiceConnection.getInstance();
        resetInstance();
    }

    @Test
    public void REF_30792_UT_001_getInstance_first_call() {
        // drop static field holding instance to simulate the first call
        // and neglect the effect of the instance creation in the @Before annotated method
        resetInstance();
        assertNotNull(IsmServiceConnection.getInstance());
    }

    @Test
    public void REF_30792_UT_002_getInstance_while_instance_already_created() {
        // drop static field holding instance to simulate the first call
        // and neglect the effect of the instance creation in the @Before annotated method
        resetInstance();
        assertNotNull(IsmServiceConnection.getInstance());
        assertNotNull(IsmServiceConnection.getInstance());
    }

    @Test
    public void REF_30792_UT_003_onServiceConnected_nulled_name_nulled_service() {
        mConnection.onServiceConnected(null, null);

        verify(mManagerMock, never()).setService(any());
        verify(mManagerMock, never()).subscribeECallStatus();
        verify(mManagerMock, never()).subscribeSystemStatusChange();
    }

    @Test
    public void REF_30792_UT_004_onServiceConnected_nulled_service() {
        mConnection.onServiceConnected(mNameMock, null);

        verify(mManagerMock, never()).setService(any());
        verify(mManagerMock, never()).subscribeECallStatus();
        verify(mManagerMock, never()).subscribeSystemStatusChange();
    }

    @Test
    public void REF_30792_UT_005_onServiceConnected_nulled_name() {
        when(IInfotainmentStateManagerService.Stub.asInterface(any())).then(invocation -> {
            assertEquals(mIBinderMock, invocation.getArgument(0));
            return mServiceMock;
        });

        mConnection.onServiceConnected(null, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).subscribeECallStatus();
        verify(mManagerMock).subscribeSystemStatusChange();
    }

    @Test
    public void REF_30792_UT_006_onServiceConnected() {
        when(IInfotainmentStateManagerService.Stub.asInterface(any())).then(invocation -> {
            assertEquals(mIBinderMock, invocation.getArgument(0));
            return mServiceMock;
        });

        mConnection.onServiceConnected(mNameMock, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).subscribeECallStatus();
        verify(mManagerMock).subscribeSystemStatusChange();
    }

    @Test
    public void REF_30792_UT_007_onServiceDisconnected() {
        mConnection.onServiceDisconnected(mNameMock);

        verify(mManagerMock).unsubscribeECallStatus();
        verify(mManagerMock).setService(null);
    }

    @Test
    public void REF_30792_UT_008_onServiceDisconnected_nulled_name() {
        mConnection.onServiceDisconnected(mNameMock);

        verify(mManagerMock).unsubscribeECallStatus();
        verify(mManagerMock).setService(null);
    }

}
