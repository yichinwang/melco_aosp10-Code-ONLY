/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.sam;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ISamService.class})
public final class SecurityNotificationReceiverUnitTests {
    SecurityNotificationReceiver mSecurityNotificationReceiver;
    @Mock IBinder mIBinder;
    @Mock ISamService mISamService;

    @Before
    public void init() {
        mockStatic(ISamService.class);
        mockStatic(ISamService.Stub.class);
        when(ISamService.Stub.asInterface(any(android.os.IBinder.class))).thenReturn(mISamService);
        SecurityNotificationReceiver.setBinder(mIBinder);
        Whitebox.setInternalState(SecurityNotificationReceiver.class, "mInstance", (Object[]) null);
        Whitebox.setInternalState(SecurityNotificationReceiver.class, "mStarted", false);
    }

    @Test(expected = IllegalStateException.class)
    public void getInstanceExceptionServiceNull() {
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(null);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
    }

    @Test
    public void getInstanceExceptionServiceNotNull() {
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
    }

    @Test
    public void getInstanceDouble() {
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void getInstanceExceptionIBinderNull() {
        Whitebox.setInternalState(SecurityNotificationReceiver.class, "mBinder", (Object[]) null);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
    }

    @Test
    public void startSecurityNotificationReceiver() throws RemoteException {
        ISecurityNotificationCallback mISecurityNotificationCallback =
                mock(ISecurityNotificationCallback.class);
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        when(mISamService.start(mISecurityNotificationCallback)).thenReturn(true);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
        assertTrue(mSecurityNotificationReceiver.start(mISecurityNotificationCallback));
    }

    @Test(expected = IllegalStateException.class)
    public void doubleStartSecurityNotificationReceiver() throws RemoteException {
        ISecurityNotificationCallback mISecurityNotificationCallback =
                mock(ISecurityNotificationCallback.class);
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        when(mISamService.start(mISecurityNotificationCallback)).thenReturn(true);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
        assertTrue(mSecurityNotificationReceiver.start(mISecurityNotificationCallback));
        assertFalse(mSecurityNotificationReceiver.start(mISecurityNotificationCallback));
    }

    @Test
    public void startStopSecurityNotificationReceiver() throws RemoteException {
        ISecurityNotificationCallback mISecurityNotificationCallback =
                mock(ISecurityNotificationCallback.class);
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        when(mISamService.start(mISecurityNotificationCallback)).thenReturn(true);
        when(mISamService.stop()).thenReturn(true);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
        assertTrue(mSecurityNotificationReceiver.start(mISecurityNotificationCallback));
        assertTrue(mSecurityNotificationReceiver.stop());
    }

    @Test(expected = IllegalStateException.class)
    public void stopNoStartSecurityNotificationReceiver() throws RemoteException {
        SecurityNotificationReceiver.setBinder(mIBinder);
        when(ISamService.Stub.asInterface(mIBinder)).thenReturn(mISamService);
        mSecurityNotificationReceiver = SecurityNotificationReceiver.getInstance();
        assertFalse(mSecurityNotificationReceiver.stop());
    }
}
