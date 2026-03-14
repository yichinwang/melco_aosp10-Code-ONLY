/**
 * @file CameraSettingsManagerTest.java
 * @brief This file contains the Junit test cases for CameraSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Revathy Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * @brief Class contains the JUnit test cases for CameraSettingsManager class.
 * All the test cases for methods in the CameraSettingsManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
public class IpcManagerTest {

    /**
     * mock variable to store object of IipcMangerServiceListener.
     */
    @Mock
    IipcMangerServiceListener.Stub mIpcMangerServiceListener;
    /**
     * variable to store object of IpcInterfaceManager.
     */
    @InjectMocks
    private IpcInterfaceManager mIpcInterfaceManager;
    /**
     * variable to store object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * variable to store object of ComponentName.
     */
    @Mock
    private ComponentName name;
    /**
     * variable to store object of IIpcInterfaceManagerListener.
     */
    @Mock
    private IIpcInterfaceManagerListener listenerr;
    /**
     * variable to store object of TelematicSettingRequest.
     */
    @Mock
    private TelematicSettingRequest telematicSettingRequest;
    /**
     * mock variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * mock variable to store object of INormalRVCService.
     */
    @Mock
    private INormalRVCService mNormalRVCService;
    /**
     * mock variable to store object of IBinder.
     */
    @Mock
    private IBinder iBinder;
    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    @Mock
    private Iipcmanagerserviceinterface mIpcService;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    @Mock
    private IipcManagerTelematicRequestInterface mIpcServiceCallback;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mIpcInterfaceManager = new IpcInterfaceManager();
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test bind method.
     */
    @Test
    public void test_bind() {
        mContext = mock(Context.class);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcInterfaceManager.bindIpcManagerService(mContext);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test service connected method.
     */
    @Test
    public void test_onServiceConnected() throws RemoteException {
        Iipcmanagerserviceinterface mIpcService = mock(Iipcmanagerserviceinterface.class);
        IipcManagerTelematicRequestInterface mIpcServiceCallback = mock(IipcManagerTelematicRequestInterface.class);
        when(Iipcmanagerserviceinterface.Stub.asInterface(iBinder)).thenReturn(mIpcService);
        when(mIpcService.getBinderForTelematicRequest()).thenReturn(mIpcServiceCallback);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcInterfaceManager.onServiceConnected(name, iBinder);
    }

    @Test
    public void test_onServiceConnected_else() throws RemoteException {
        Iipcmanagerserviceinterface mIpcService = mock(Iipcmanagerserviceinterface.class);
        IipcManagerTelematicRequestInterface mIpcServiceCallback = mock(IipcManagerTelematicRequestInterface.class);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcInterfaceManager.onServiceConnected(name, iBinder);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test service connected method.
     */
    @Test
    public void test_onServiceConnected_null() throws RemoteException {
        IpcInterfaceManager ipcManager = new IpcInterfaceManager();
        when(mIpcService.getBinderForTelematicRequest()).thenThrow(new RemoteException());
        ipcManager.onServiceConnected(name, null);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test service disconnected method.
     */
    @Test
    public void test_onServiceDisconnected_if() throws Exception {
        setReflectPrivateField("mIpcServiceCallback").set(mIpcInterfaceManager, mock(IipcManagerTelematicRequestInterface.class));
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcInterfaceManager.onServiceDisconnected(name);
    }

    @Test
    public void test_onServiceDisconnected_else() throws Exception {
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcInterfaceManager.onServiceDisconnected(name);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test service disconnected method.
     */
    @Test
    public void test_subscribeIpcListener() {
        IpcInterfaceManager ipcManager = new IpcInterfaceManager();
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        ipcManager.subscribeIpcListener(listenerr);
    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notify status method.
     */
    @Test
    public void test_notify_status() throws RemoteException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();
        mIpcInterfaceManagerListeners.add(mock(IIpcInterfaceManagerListener.class));
        mIpcInterfaceManagerListeners.add(null);
        setReflectPrivateField("mIpcInterfaceManagerListeners").set(mIpcInterfaceManager, mIpcInterfaceManagerListeners);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        Field field = mIpcInterfaceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        Object object = field.get(mIpcInterfaceManager);
        Method method = object.getClass().getDeclaredMethod("notifyStatus", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, 1, 1);

    }


    @Test
    public void test_notifyAllStatus() throws RemoteException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();
        mIpcInterfaceManagerListeners.add(mock(IIpcInterfaceManagerListener.class));
        mIpcInterfaceManagerListeners.add(null);
        setReflectPrivateField("mIpcInterfaceManagerListeners").set(mIpcInterfaceManager, mIpcInterfaceManagerListeners);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        Field field = mIpcInterfaceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        Object object = field.get(mIpcInterfaceManager);
        Method method = object.getClass().getDeclaredMethod("notifyAllStatus", TelematicSettingRequest.class);
        TelematicSettingRequest telematicSettingRequest = mock(TelematicSettingRequest.class);
        method.setAccessible(true);
        method.invoke(object, telematicSettingRequest);

    }

    @Test
    public void test_notifyStatusWithRequestRes() throws RemoteException, NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();
        mIpcInterfaceManagerListeners.add(mock(IIpcInterfaceManagerListener.class));
        mIpcInterfaceManagerListeners.add(null);
        setReflectPrivateField("mIpcInterfaceManagerListeners").set(mIpcInterfaceManager, mIpcInterfaceManagerListeners);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        Field field = mIpcInterfaceManager.getClass().getDeclaredField("mIpcMangerServiceListener");
        field.setAccessible(true);
        Object object = field.get(mIpcInterfaceManager);
        Method method = object.getClass().getDeclaredMethod("notifyStatusWithRequestRes", int.class, int.class, int.class);
        TelematicSettingRequest telematicSettingRequest = mock(TelematicSettingRequest.class);
        method.setAccessible(true);
        method.invoke(object, 1, 1, 1);

    }

    /**
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @brief Method to test notify status method.
     */
    @Test
    public void test_notify_all_status() throws RemoteException {
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRVCService);
        mIpcMangerServiceListener.notifyAllStatus(telematicSettingRequest);
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        IpcInterfaceManager.getInstance();
    }

    /**
     * @brief Method to test setStatus method.
     */
    @Test
    public void test_setStatus_if() throws Exception {
        setReflectPrivateField("mIpcServiceCallback").set(mIpcInterfaceManager, mock(IipcManagerTelematicRequestInterface.class));
        mIpcInterfaceManager.setStatus(1, 2);
    }

    /**
     * @brief Method to test setStatus method.
     */
    @Test
    public void test_setStatus_else() throws Exception {
        mIpcInterfaceManager.setStatus(1, 2);
    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpcInterfaceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

}