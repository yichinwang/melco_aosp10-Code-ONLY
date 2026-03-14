/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/** Tests for ExtSrvManager class */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({ExtSrvManagerTest.class, IExtSrvMngService.Stub.class})
public class ExtSrvManagerTest {
    @Mock private IBinder mBinderMock;

    @Mock private IExtSrvMngService mInterfaceMock;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.mockStatic(IExtSrvMngService.Stub.class);
        when(IExtSrvMngService.Stub.asInterface(mBinderMock)).thenReturn(mInterfaceMock);
    }

    @Test
    public void addService() throws RemoteException {
        ExtSrvManager.setBinder(mBinderMock);
        String serviceName = Const.FW_SERVICE_PREFIX + "Service";
        ExtSrvManager.getInstance().addService(serviceName, mBinderMock);

        verify(mInterfaceMock, times(1)).addService(serviceName, mBinderMock);
    }

    @Test
    public void getService() throws RemoteException {
        ExtSrvManager.setBinder(mBinderMock);
        String serviceName = Const.FW_SERVICE_PREFIX + "Service";
        ExtSrvManager.getInstance().getService(serviceName);

        verify(mInterfaceMock, times(1)).getService(serviceName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addServiceWithNullName() {
        ExtSrvManager.setBinder(mBinderMock);
        String serviceName = null;

        ExtSrvManager.getInstance().addService(serviceName, mBinderMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getServiceWithNullName() {
        ExtSrvManager.setBinder(mBinderMock);
        String serviceName = null;

        ExtSrvManager.getInstance().getService(serviceName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addServiceWithWrongName() {
        ExtSrvManager.setBinder(mBinderMock);
        String serviceName = "WrongNameWithNoPrefix";

        ExtSrvManager.getInstance().addService(serviceName, mBinderMock);
    }

    @Test
    public void getInstanceForSameBinderTwice() {
        ExtSrvManager.setBinder(mBinderMock);
        ExtSrvManager instance = ExtSrvManager.getInstance();

        assertNotNull(instance);
        assertEquals(instance, ExtSrvManager.getInstance());
    }

    @Test(expected = IllegalStateException.class)
    public void getInstanceWithNullBinder() {
        Whitebox.setInternalState(ExtSrvManager.class, "sBinder", (IBinder) null);
        Whitebox.setInternalState(ExtSrvManager.class, "sInstance", (IBinder) null);
        ExtSrvManager.getInstance();
    }

    @Test
    public void getInstanceWithNullService() {
        when(IExtSrvMngService.Stub.asInterface(mBinderMock)).thenReturn(null);

        ExtSrvManager.setBinder(mBinderMock);
        assertNotNull(ExtSrvManager.getInstance());
    }

    @Test
    public void addServiceWhenRemoteExceptionCheckMLog() throws RemoteException {
        ExtSrvManager.setBinder(mBinderMock);

        String name = Const.FW_SERVICE_PREFIX + "Service";
        IBinder binder = null;
        Mockito.doThrow(new RemoteException()).when(mInterfaceMock).addService(name, binder);

        ExtSrvManager.getInstance().addService(name, binder);

        PowerMockito.verifyStatic(MLog.class);
        MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_ADD_SERVICE_REMOTE_EXCEPTION);
    }

    @Test
    public void getServiceWhenRemoteExceptionCheckMLog() throws RemoteException {
        ExtSrvManager.setBinder(mBinderMock);

        String name = Const.FW_SERVICE_PREFIX + "Service";
        Mockito.doThrow(new RemoteException()).when(mInterfaceMock).getService(name);

        IBinder res = ExtSrvManager.getInstance().getService(name);

        assertEquals(res, null);

        PowerMockito.verifyStatic(MLog.class);
        MLog.e(ExtSrvManagerLog.FUNC_ID, ExtSrvManagerLog.LOG_ID_GET_SERVICE_REMOTE_EXCEPTION);
    }
}
