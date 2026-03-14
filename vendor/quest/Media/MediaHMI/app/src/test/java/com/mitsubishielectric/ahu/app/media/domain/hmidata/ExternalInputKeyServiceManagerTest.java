/**
 * @file      ExternalInputKeyServiceManagerTest.java
 * @brief     This class contains the Junit test case for ExternalInputKeyServiceManagerTest.
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Remyamol.V
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.google.android.apps.common.testing.accessibility.framework.proto.FrameworkProtos;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Junit Test class for ExternalInputKeyServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExternalInputKeyManager.class, ExtSrvManager.class,
        ExternalInputKeyServiceManager.class,KeyPriorityPair.class, LogUtility.class,
        MediaUtils.class})


public class ExternalInputKeyServiceManagerTest  {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of IExternalInputKeyCallback.
     */
    @Mock
    private IExternalInputKeyCallback mExternalInputKeyCallback;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mImsConnection;

    /**
     * Member variable for keeping the instance of ExternalInputKeyManager.
     */
    @Mock
    private ExternalInputKeyManager mExternalInputKeyManager;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */

    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of IBinder
     */
    @Mock
    private ExtSrvManager mExtSrvManager;

    /**
     * Member variable for keeping the instance of AmFmManager.
     */
    @Mock
    private ServiceEventHandler mServiceEventHandler;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private final RemoteCallbackList<IExternalInputKeyCallback> mCallbackList
            = new RemoteCallbackList<>();

    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaUtils.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExternalInputKeyManager);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(mExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        mExternalInputKeyServiceManager= ExternalInputKeyServiceManager.getInstance();
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager", mExternalInputKeyManager);
    }

    /**
     * @brief Method to test ExternalInputServiceManager private constructor.
     */
    @Test
    public void test_createExternalInputServiceManagerInstance() {
        try {
            ExternalInputKeyServiceManager.class.newInstance();
        } catch (InstantiationException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        } catch (IllegalAccessException exception) {
            TraceLog.exceptionLog("IllegalAccessException: ", exception);
        }
    }

    /**
     * Method to test Service Connected in ExternalInputKeyServiceManager
     * @throws RemoteException
     */
    @Test
    public void test_setServiceEventHandler() throws RemoteException {
        mExternalInputKeyServiceManager.setServiceEventHandler(mServiceEventHandler);
    }

    /**
     * Method to test  setEikServiceBinder
     * @throws RemoteException
     */
    @Test
    public void test_setEikServiceBinder() throws RemoteException {
        mExternalInputKeyServiceManager.setEikServiceBinder(null);
        mExternalInputKeyServiceManager.setEikServiceBinder(mIBinder);
    }

    /**
     * Method to test  onExtendedServiceConnected
     * @throws RemoteException
     */
    @Test
    public void test_onExtendedServiceConnected() throws RemoteException {
        mExternalInputKeyServiceManager.onExtendedServiceConnected();

    }

    /**
     * Method to test  CheckExternalInputKeyBinderAction
     * @throws RemoteException
     */
    @Test
    public void test_CheckExternalInputKeyBinderAction() throws Exception {
        Field mCheckExternalInputKeyBinderAction=mExternalInputKeyServiceManager.getClass().getDeclaredField("mCheckExternalInputKeyBinderAction");
        mCheckExternalInputKeyBinderAction.setAccessible(true);
        Object obj= mCheckExternalInputKeyBinderAction.get(mExternalInputKeyServiceManager);
        Method method=obj.getClass().getDeclaredMethod("run");
        method.invoke(obj);

    }

    /**
     * Method to test Service Connected in ExternalInputKeyServiceManager
     * @throws RemoteException
     */
    @Test
    public void test_serviceConnected() throws RemoteException {
        mImsConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * Method to test Service Disconnected in ExternalInputKeyServiceManager
     * @throws RemoteException
     */
    @Test
    public void test_serviceDisconnected() throws RemoteException {
        mImsConnection.onServiceDisconnected(mComponentName);
    }

    /**
     * Method to test Service Disconnected in onExtendedServiceDisConnected
     * @throws RemoteException
     */
    @Test
    public void test_onExtendedServiceDisConnected() throws RemoteException {
        mExternalInputKeyServiceManager.onExtendedServiceDisConnected();
    }

    /**
     * @brief Method to test onScreenOnEvent().
     */
    @Test
    public void test_registerHmiExtKeyInputService() throws Exception{
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mKeyHandler", handler);
        KeyPriorityPair keyPriorityPair=mock(KeyPriorityPair.class);
        whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        mExternalInputKeyServiceManager.registerHmiExtKeyInputService();
        ArgumentCaptor<Runnable> argumentCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(handler, times(2)).post(argumentCaptor.capture());
        Runnable runnable = argumentCaptor.getValue();
        runnable.run();
        when(mExternalInputKeyManager.subscribeKeyPress(any(), any())).thenReturn(-1);
        runnable.run();
        Whitebox.setInternalState(runnable, "mRetryCount", 0);
        runnable.run();
    }

    /**
     * @brief Method to test onScreenOnEvent().
     */
    @Test
    public void test_registerHmiExtKeyInputService_else() throws Exception{
        mExternalInputKeyServiceManager.registerHmiExtKeyInputService();

    }

    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_unregisterHmiExtKeyInputService() throws Exception {
        ExternalInputKeyManager mExtKeyManager=mock(ExternalInputKeyManager.class);
        setPrivateField(mExtKeyManager,"mExtKeyManager");
        mExternalInputKeyServiceManager.unRegisterHmiExtKeyInputService();

    }

    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_registerSiriusXmSeekKeys() throws Exception {
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager", (Object[]) null);
        mExternalInputKeyServiceManager.registerSiriusXmSeekKeys();
    }

    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_registerSiriusXmSeekKeys_else() throws Exception {
        KeyPriorityPair keyPriorityPair=mock(KeyPriorityPair.class);
        when(mExtSrvManager.getInstance()).thenReturn(null);
        whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        when(mExternalInputKeyManager.getInstance()).thenReturn(null);
        ExternalInputKeyManager mExtKeyManager=mock(ExternalInputKeyManager.class);
        setPrivateField(mExtKeyManager,"mExtKeyManager");
        mExternalInputKeyServiceManager.registerSiriusXmSeekKeys();
    }

    /**
     * Method to test registerHmiBackButton.
     **/
    @Test
    public void test_registerHmiBackButton() throws Exception {
        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(true);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager",
                mock(ExternalInputKeyManager.class));
        mExternalInputKeyServiceManager.registerHmiBackButton();

        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(true);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager",
                (Object[]) null);
        mExternalInputKeyServiceManager.registerHmiBackButton();

        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(false);
        mExternalInputKeyServiceManager.registerHmiBackButton();
    }

    /**
     * Method to test unRegisterHmiBackButton.
     **/
    @Test
    public void test_unRegisterHmiBackButton() throws Exception {
        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(true);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager",
                mock(ExternalInputKeyManager.class));
        mExternalInputKeyServiceManager.unRegisterHmiBackButton();

        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(true);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager",
                (Object[]) null);
        mExternalInputKeyServiceManager.unRegisterHmiBackButton();

        when(MediaUtils.isBackBtnSupportedVehicle()).thenReturn(false);
        mExternalInputKeyServiceManager.unRegisterHmiBackButton();

    }

    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_unRegisterSiriusXmSeekKeys() throws Exception {
        mExternalInputKeyServiceManager.unRegisterSiriusXmSeekKeys();
    }

    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_unRegisterSiriusXmSeekKeys_else() throws Exception {
        KeyPriorityPair keyPriorityPair=mock(KeyPriorityPair.class);
        when(mExternalInputKeyManager.getInstance()).thenReturn(null);
        when(mExtSrvManager.getInstance()).thenReturn(null);
        whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        ExternalInputKeyManager mExtKeyManager=mock(ExternalInputKeyManager.class);
        setPrivateField(mExtKeyManager,"mExtKeyManager");
        mExternalInputKeyServiceManager.unRegisterSiriusXmSeekKeys();
    }


    /**
     * Method to test removeSxmRetry.
     **/
    @Test
    public void test_removeSxmRetry_run() throws Exception {
        Whitebox.invokeMethod(mExternalInputKeyServiceManager, "removeSxmRetry", 1);
    }

    /**
     * Method to test setSxmRunnable.
     **/
    @Test
    public void test_setSxmRunnable() throws Exception {
        Runnable runnable = mock(Runnable.class);
        Whitebox.invokeMethod(mExternalInputKeyServiceManager, "setSxmRunnable", 1, runnable);

        Whitebox.invokeMethod(mExternalInputKeyServiceManager, "setSxmRunnable", 1, null);
    }

    /**
     * Method to test setMediaExtRunnable.
     **/
    @Test
    public void test_setMediaExtRunnable() throws Exception {
        Runnable runnable = mock(Runnable.class);
        Whitebox.invokeMethod(mExternalInputKeyServiceManager, "setMediaExtRunnable", 1, runnable);

        Whitebox.invokeMethod(mExternalInputKeyServiceManager, "setMediaExtRunnable", 1, null);
    }


    /**
     * @brief Method to test unregisterHmiExtKeyInputService().
     */
    @Test
    public void test_unregisterHmiExtKeyInputService_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        ExternalInputKeyManager mExtKeyManager=mock(ExternalInputKeyManager.class);
        setPrivateField(mExtKeyManager,"mExtKeyManager");
        mExternalInputKeyServiceManager.unRegisterHmiExtKeyInputService();

    }


    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=mExternalInputKeyServiceManager.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mExternalInputKeyServiceManager,field);
    }

    /**
     /**
     * @brief Method called when releasing an object.
     */
    @After
    public void test_releaseObj() {
        mExternalInputKeyServiceManager = null;
    }


}