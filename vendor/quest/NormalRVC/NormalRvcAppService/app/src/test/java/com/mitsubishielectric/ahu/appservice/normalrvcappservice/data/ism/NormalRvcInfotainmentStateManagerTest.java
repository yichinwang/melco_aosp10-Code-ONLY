/**
 * @file NormalRvcInfotainmentStateManagerTest.java
 * @brief This file contains the Junit test cases for NormalRvcInfotainmentStateManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anju Das
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ism;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
public class NormalRvcInfotainmentStateManagerTest {

    /**
     * mock variable to store object of NormalRvcInfotainmentStateManager.
     */
    @Mock
    NormalRvcInfotainmentStateManager mNormalRvcInfotainmentStateManager;
    /**
     * mock variable to store object of Context.
     */
    @Mock
    Context mContext;
    /**
     * mock variable to store object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * mock variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    NormalRvcAppServiceManager mNormalRvcServiceManager = mock(NormalRvcAppServiceManager.class);
    /**
     * mock variable to store object of IInfotainmentStateManagerService.
     */
    @Mock
    IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        mNormalRvcInfotainmentStateManager = NormalRvcInfotainmentStateManager.getInstance();
        mContext = mock(Context.class);
        mLogUtility = mock(LogUtility.class);
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(mNormalRvcInfotainmentStateManager, mLogUtility);

    }

    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test(expected = NullPointerException.class)
    public void test_onServiceConnected() throws Exception {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(object, "onServiceConnected", mock(ComponentName.class), mock(IBinder.class));
    }
    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test(expected = NullPointerException.class)
    public void test_onServiceConnected_exception() throws Exception {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        IBinder service = mock(IBinder.class);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).subscribeIsmServiceAvailability(any());
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", IInfotainmentStateManagerService.Stub.asInterface(service));
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(object, "onServiceConnected", mock(ComponentName.class), service);
    }
    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected_if() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mContext", mContext);
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(object, "onServiceDisconnected", mock(ComponentName.class));
    }
    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected_else() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mContext", mContext);
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(object, "onServiceDisconnected", mock(ComponentName.class));
    }
    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected_exception() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mContext", mContext);
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mServiceConnection");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).unsubscribeIsmServiceAvailability(any());
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(object, "onServiceDisconnected", mock(ComponentName.class));
    }
    /**
     * @brief Method to test activateRvcStatusListener method.
     */
    @Test
    public void test_activateRvcStatusListener() {
        when(mNormalRvcServiceManager.getNormalRvcService()).thenReturn(mock(INormalRVCService.class));
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mNormalRvcServiceManager", mNormalRvcServiceManager);
        mNormalRvcInfotainmentStateManager.activateRvcStatusListener();
    }
    /**
     * @brief Method to test activateRvcStatusListener method.
     */
    @Test
    public void test_activateRvcStatusListener_exception() throws RemoteException {
        INormalRVCService iNormalRVCService = mock(INormalRVCService.class);
        when(mNormalRvcServiceManager.getNormalRvcService()).thenReturn(iNormalRVCService);
        Mockito.doThrow(RemoteException.class).when(iNormalRVCService).activate(any());
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mNormalRvcServiceManager", mNormalRvcServiceManager);
        mNormalRvcInfotainmentStateManager.activateRvcStatusListener();
    }
    /**
     * @brief Method to test setCameraDisplayStatus method.
     */
    @Test
    public void test_setCameraDisplayStatus_if() throws Exception {
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setCameraDisplayStatus");
    }
    /**
     * @brief Method to test setCameraDisplayStatus method.
     */
    @Test
    public void test_setCameraDisplayStatus_else() throws Exception {
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setCameraDisplayStatus");
    }
    /**
     * @brief Method to test setCameraDisplayStatus method.
     */
    @Test
    public void test_setCameraDisplayStatus_exception() throws Exception {
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).getRearCameraDisplayState();
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setCameraDisplayStatus");
    }
    /**
     * @brief Method to test setRearCamDisplayStsToIsm method.
     */
    @Test
    public void test_setRearCamDisplayStsToIsm_if() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", mock(IInfotainmentStateManagerService.class));
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", true);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setRearCamDisplayStsToIsm");
    }
    /**
     * @brief Method to test setRearCamDisplayStsToIsm method.
     */
    @Test
    public void test_setRearCamDisplayStsToIsm_else() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", mock(IInfotainmentStateManagerService.class));
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setRearCamDisplayStsToIsm");
    }
    /**
     * @brief Method to test setRearCamDisplayStsToIsm method.
     */
    @Test
    public void test_setRearCamDisplayStsToIsm_catch() throws Exception {
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).rearCameraDisplayStateChanged(any());
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mRvcStatus", false);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "setRearCamDisplayStsToIsm");
    }
    /**
     * @brief Method to test bindService method.
     */
    @Test
    public void test_bindService_if() throws Exception {
        when(mContext.bindService(any(), any(), anyInt())).thenReturn(true);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mContext", mContext);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "bindService");
    }
    /**
     * @brief Method to test bindService method.
     */
    @Test
    public void test_bindService_else() throws Exception {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mContext", mContext);
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "bindService");
    }
    /**
     * @brief Method to test unbindService method.
     */
    @Test
    public void test_unBindService() throws Exception {
        Whitebox.invokeMethod(mNormalRvcInfotainmentStateManager, "unBindService");

    }
    /**
     * @brief Method to test init method.
     */
    @Test
    public void test_init() {
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", (Object[]) null);
        mNormalRvcInfotainmentStateManager.init(mContext);
    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private variable.
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
    /**
     * @brief Method to test onIsmServiceAvailabilityChanged method.
     */
    @Test
    public void test_onIsmServiceAvailabilityChanged_if() throws Exception {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mIsmServiceAvailabilityListener");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.invokeMethod(object, "onIsmServiceAvailabilityChanged", true);
    }
    /**
     * @brief Method to test onIsmServiceAvailabilityChanged method.
     */
    @Test
    public void test_onIsmServiceAvailabilityChanged_else() throws Exception {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mIsmServiceAvailabilityListener");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.invokeMethod(object, "onIsmServiceAvailabilityChanged", false);
    }
    /**
     * @brief Method to test onRvcstatus method.
     */
    @Test
    public void test_onRVCStatus() throws Exception {
        Field field = mNormalRvcInfotainmentStateManager.getClass().getDeclaredField("mRvcStatusListener");
        field.setAccessible(true);
        Object object = field.get(mNormalRvcInfotainmentStateManager);
        when(iInfotainmentStateManagerService.getRearCameraDisplayState()).thenReturn(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        Whitebox.setInternalState(mNormalRvcInfotainmentStateManager, "mInfotainmentStateManagerService", iInfotainmentStateManagerService);
        Whitebox.invokeMethod(object, "onRVCStatus", false);
    }

}