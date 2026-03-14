package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModePropertyKindType;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceInterface;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.IEngModeServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({IEngModeServiceInterface.Stub.class, EngModeInterfaceManager.class})
public class EngModeInterfaceManagerTest {

    /**
     * variable to store object of EngModeInterfaceManager
     */
    @Mock
    EngModeInterfaceManager mEngModeInterfaceManager;

    /**
     * variable to store object of IEngModeServiceInterface
     */
    @Mock
    IEngModeServiceInterface mEngModeServiceInterface;
    @Mock
    IEngModeServiceListener listener;
    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;
    /**
     * Instance of EngModePropertyPool.
     */
    @Mock
    EngModePropertyPool mEngModePropertyPool;
    /**
     * Instance of ComponentName.
     */
    @Mock
    ComponentName mComponentName;
    /**
     * Instance of IBinder.
     */
    @Mock
    IBinder mIBinder;
    /**
     * Instance of EngModePropertyKindType.
     */
    @Mock
    EngModePropertyKindType mEngModePropertyKindType;
    /**
     * Instance of EngModeMainModel.
     */
    private EngModeDetailModel mEngModeDetailModel;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mEngModeInterfaceManager = null;
        mEngModeServiceInterface = null;
        mContext = null;
    }

    /**
     * @brief Test case to check getInstance() method
     */
    @Test
    public void test_getInstance() {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        Assert.assertNotNull(mEngModeInterfaceManager.getInstance());
    }

    /**
     * @brief Test case to check bindService() method
     */
    @Test
    public void test_bindService_else() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        mEngModeInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Test case to check setStatus() method
     */
    @Test
    public void test_setStatus() throws Exception {
        int propertyId = EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT;
        int value = 0;
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.setStatus(propertyId, value);
        try {
            verify(mEngModeServiceInterface, times(1)).setStatus(propertyId,
                    value);
        } catch (RemoteException remoteException) {
            TraceLog.log("RemoteException" + remoteException);
        }
        mEngModeInterfaceManager.setStatus(1, 1);
        Mockito.doThrow(RemoteException.class).when(mEngModeServiceInterface).setStatus(1, 1);
        mEngModeInterfaceManager.setStatus(1, 1);
    }

    /**
     * @brief Test case to check notifyStatus()
     */
    @Test
    public void test_notifyStatus_dtc_data_recieve() throws RemoteException {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeDetailModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, mEngModeDetailModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.notifyStatus(EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_LOG, "0");
    }

    /**
     * @brief Test case to check notifyStatus()
     */
    @Test
    public void test_notifyStatus_dtc_end_data() throws RemoteException {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeMainModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, Mockito.mock(EngModeMainModel.class));
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.notifyStatus(EngModeServiceInterfaceConstants.EngModeKindId.IGNITION_STATUS_OFF, "0");
    }

    /**
     * @brief Test case to check addMainModelNotifyListener()
     */
    @Test
    public void test_addMainModelNotifyListener() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeDetailModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, mEngModeDetailModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.addMainModelNotifyListener(null);
    }

    /**
     * @brief Test case to check addMainDetailNotifyListener()
     */
    @Test
    public void test_addMainDetailNotifyListener() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeDetailModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, mEngModeDetailModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.addMainDetailNotifyListener(null);
    }

    /**
     * @brief Test case to check getStatus()
     */
    @Test
    public void test_getStatus() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeDetailModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, mEngModeDetailModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        when(mEngModeServiceInterface.getStatus(anyInt())).thenReturn("getStatusResponse");
        String result = mEngModeInterfaceManager.getStatus(0);
        Assert.assertEquals("getStatusResponse", result);
        mEngModeInterfaceManager.getStatus(1);
        Mockito.doThrow(RemoteException.class).when(mEngModeServiceInterface).getStatus(1);
        mEngModeInterfaceManager.getStatus(1);
    }

    /**
     * @brief Test case to check setByteArray()
     */
    @Test
    public void test_setByteArray() {
        mEngModeInterfaceManager.setByteArray("vehicleDataDownloadProxy", new byte[]{(byte) 0});
    }

    /**
     * @brief Test case to check unbindService()
     */
    @Test
    public void test_unbindService() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        try {
            Field field = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeServiceInterface");
            field.setAccessible(true);
            field.set(mEngModeInterfaceManager, mEngModeServiceInterface);

            Field field1 = mEngModeInterfaceManager.getClass().getDeclaredField("mEngModeDetailModel");
            field1.setAccessible(true);
            field1.set(mEngModeInterfaceManager, mEngModeDetailModel);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mEngModeInterfaceManager.unbindService(Mockito.mock(Context.class));
    }

    /**
     * @brief Test case to check unbindService()
     */
    @Test
    public void test_unbindservice_catch() throws Exception {
        mEngModeInterfaceManager.unbindService(Mockito.mock(Context.class));
        Mockito.doThrow(RemoteException.class).when(mEngModeServiceInterface).unsubscribe(any(IEngModeServiceListener.class));
        mEngModeInterfaceManager.unbindService(Mockito.mock(Context.class));
    }

    /**
     * @brief Test case to check onServiceConnected()
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        mEngModeInterfaceManager.onServiceConnected(null, null);
    }

    /**
     * @brief Test case to check onServiceConnected()
     */
    @Test
    public void test_onServiceConnected_catch() throws Exception {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        when(IEngModeServiceInterface.Stub.asInterface(mIBinder)).thenReturn(mEngModeServiceInterface);
        mEngModeInterfaceManager.onServiceConnected(mComponentName, mIBinder);
        Mockito.doThrow(RemoteException.class).when(mEngModeServiceInterface).subscribe(any(IEngModeServiceListener.class));
        mEngModeInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Test case to check onServiceDisconnected()
     */
    @Test
    public void test_onServiceDisconnected() {
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        mEngModeInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief Test case to check updatePropertyValue()
     */
    @Test
    public void test_updatePropertyValue() throws Exception {
        Whitebox.setInternalState(mEngModeInterfaceManager, "mEngModePropertyPool", mEngModePropertyPool);
        Whitebox.setInternalState(mEngModeInterfaceManager, "mEngModePropertyKindType", mEngModePropertyKindType);
        Whitebox.invokeMethod(mEngModeInterfaceManager, "updatePropertyValue",
                EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER, " ");
        PowerMockito.verifyPrivate(mEngModeInterfaceManager, Mockito.times(1))
                .invoke("updatePropertyValue",
                        EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER, " ");
    }
}