/**
 * @file        AppRestoreManagerTest.java
 * Class used to test app restore event.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Nair
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SharedMemory;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.fca.uconnectservice.IRestoreStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * Class used to test app restore event.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class,
        LogdogCyclicData.class, SharedMemory.class,
        ExtSrvManager.class, VehicleConfigManager.class})
public class AppRestoreManagerTest {
    /**
     * Variable to store the instance of IRestoreStatus.
     */
    @Mock
    private IRestoreStatus mRestoreStatus;
    /**
     * Variable to store the instance of RestoreStatusListener.
     */
    @Mock
    private RestoreStatusListener mRestoreStatusListener;
    /**
     * Variable to store the instance of AppRestoreManager.
     */
    private AppRestoreManager mAppRestoreManager;
    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.suppress(methodsDeclaredIn(LogUtility.class));
        PowerMockito.mock(LogUtility.class);
        mAppRestoreManager = AppRestoreManager.getInstance();
/*
        Whitebox.setInternalState(mAppRestoreManager, "mLogUtility",
                logUtility);
*/

        Field  field = AppRestoreManager.class.getDeclaredField("sLoggerInstance");
        field.setAccessible(true);
        LogUtility logUtility = PowerMockito.mock(LogUtility.class);
        field.set(mAppRestoreManager,logUtility );
        MockitoAnnotations.initMocks(this);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", mRestoreStatus);
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatusListener",
                mRestoreStatusListener);
    }
    /**
     * Method to test init.
     */
    @Test
    public void test_init() throws RemoteException {
        AppRestoreManager.IRestoreCallback iRestoreCallback = mock(AppRestoreManager.IRestoreCallback.class);
        Context context = mock(Context.class);
        mAppRestoreManager.init(context, iRestoreCallback);
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }
    /**
     * Method to test init null restore status.
     */
    @Test
    public void test_init_null_restore_status() {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        AppRestoreManager.IRestoreCallback iRestoreCallback = mock(AppRestoreManager.IRestoreCallback.class);
        Context context = mock(Context.class);
        mAppRestoreManager.init(context, iRestoreCallback);
        verify(context).bindService(any(), any(), anyInt());
    }
    /**
     * Method to test get instance.
     */
    @Test
    public void test_get_instance() {
        AppRestoreManager.getInstance();
    }
    /**
     * Method to test register restore callback.
     */
    @Test
    public void test_register_restore_callback() throws RemoteException {
        mAppRestoreManager.registerRestoreCallback();
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }
    /**
     * Method to test un register restore callback.
     */
    @Test
    public void test_un_register_restore_callback() throws RemoteException {
        mAppRestoreManager.unRegisterRestoreCallback();
        verify(mRestoreStatus).unregisterCallback(mRestoreStatusListener);
    }
    /**
     * Method to test restore service connection.
     */
    @Test
    public void test_restore_service_connection() throws RemoteException {
        Whitebox.setInternalState(mAppRestoreManager, "mRestoreStatus", (Object) null);
        ServiceConnection connection = Whitebox.getInternalState(mAppRestoreManager,
                "mRestoreConnection");
        IBinder mock = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        when(IRestoreStatus.Stub.asInterface(mock)).thenReturn(mRestoreStatus);
        connection.onServiceConnected(componentName, mock);
        mRestoreStatus = Whitebox.getInternalState(mAppRestoreManager, "mRestoreStatus");
        assertNotNull(mRestoreStatus);
        verify(mRestoreStatus).registerCallback(mRestoreStatusListener);
    }
    /**
     * Method to test restore service disconnection.
     */
    @Test
    public void test_restore_service_disconnection() throws RemoteException {
        ServiceConnection connection = Whitebox.getInternalState(mAppRestoreManager,
                "mRestoreConnection");
        ComponentName componentName = mock(ComponentName.class);
        connection.onServiceDisconnected(componentName);
        verify(mRestoreStatus).unregisterCallback(mRestoreStatusListener);
        mRestoreStatus = Whitebox.getInternalState(mAppRestoreManager, "mRestoreStatus");
        assertNull(mRestoreStatus);
    }
}