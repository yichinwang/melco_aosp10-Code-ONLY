/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.TestCase.assertNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        IUpdateStatusService.Stub.class,
})
public class UpdateStatusServiceManagerTest {
    @Mock
    IBinder mockIBinder;

    @Mock
    IUpdateStatusService mockIUpdateStatusService;

    @Mock
    IUpdateStatusListener mockListener;

    UpdateStatusServiceManager mUpdateStatusServiceManager;

    @Before
    public void setUp() throws Exception {
        mockStatic(IUpdateStatusService.Stub.class);
        MockitoAnnotations.initMocks(this);
        Whitebox.setInternalState( UpdateStatusServiceManager.class, "sIBinder", (IBinder) null);
        Whitebox.setInternalState( UpdateStatusServiceManager.class, "sInstance", (UpdateStatusServiceManager) null);
        mUpdateStatusServiceManager = null;
    }

    @Test
    public void testCreateWhenBinderWasNotSet() {
        try {
            mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        } catch (IllegalStateException e) {
            assertEquals("IBinder not set", e.getMessage());
        }
        assertNull(mUpdateStatusServiceManager);
    }

    @Test
    public void testCreateWhenBinderWasSet() {
        when(IUpdateStatusService.Stub.asInterface(mockIBinder)).thenReturn(mockIUpdateStatusService);

        UpdateStatusServiceManager.setBinder(mockIBinder);
        mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();

        assertNotNull(mUpdateStatusServiceManager);
    }

    @Test
    public void testCreateWhenBinderWasSetAndReturnedInterfaceIsNull() {
        PowerMockito.when(IUpdateStatusService.Stub.asInterface(any())).thenReturn(null);

        try {
            UpdateStatusServiceManager.setBinder(mockIBinder);
            mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        } catch (IllegalStateException e) {
            assertEquals("Failed to find UpdateStatusService", e.getMessage());
        }

        assertNull(mUpdateStatusServiceManager);
    }

    @Test
    public void testCreateWhenBinderWasSetWithNull() {
        when(IUpdateStatusService.Stub.asInterface(mockIBinder)).thenReturn(mockIUpdateStatusService);

        try {
            UpdateStatusServiceManager.setBinder(null);
            mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        } catch (IllegalStateException e) {
            assertEquals("IBinder not set", e.getMessage());
        }

        assertNull(mUpdateStatusServiceManager);
    }

    @Test
    public void testSubscribeListenerWithNull() throws RemoteException {
        when(IUpdateStatusService.Stub.asInterface(mockIBinder)).thenReturn(mockIUpdateStatusService);

        UpdateStatusServiceManager.setBinder(mockIBinder);
        mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        mUpdateStatusServiceManager.subscribeListener(null);

        verify(mockIUpdateStatusService,times(1)).subscribeListener(null);
    }

    @Test
    public void testSubscribeListenerWithNotNull() throws RemoteException {
        when(IUpdateStatusService.Stub.asInterface(mockIBinder)).thenReturn(mockIUpdateStatusService);

        UpdateStatusServiceManager.setBinder(mockIBinder);
        mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        mUpdateStatusServiceManager.subscribeListener(mockListener);

        verify(mockIUpdateStatusService,times(1)).subscribeListener(mockListener);
    }

    @Test
    public void testRequestResult() throws Exception {
        when(IUpdateStatusService.Stub.asInterface(mockIBinder)).thenReturn(mockIUpdateStatusService);

        UpdateStatusServiceManager.setBinder(mockIBinder);
        mUpdateStatusServiceManager = UpdateStatusServiceManager.getInstance();
        mUpdateStatusServiceManager.requestResult();

        verify(mockIUpdateStatusService,times(1)).requestResult();
    }

}

