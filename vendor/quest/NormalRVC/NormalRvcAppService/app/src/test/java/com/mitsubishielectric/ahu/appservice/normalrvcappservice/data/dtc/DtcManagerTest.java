/**
 * @file        DtcManagerTest.java
 * @brief       This file contains the Junit test cases for DtcManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.dtc;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDtcListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.normalrvc.IDTCListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for DtcManager class.
 * All the test cases for methods in the DtcManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class DtcManagerTest {

    /**
     * Member variable to store IDtcListener.
     */
    @Mock
    private IDtcListener mIDtcListener;
    /**
     * Member variable to store DtcManager.
     */
    @InjectMocks
    private DtcManager dtcManager;
    /**
     * Member variable to store DTC listener.
     */
    @Mock
    private DtcManager.DtcListener mDtcListener;
    /**
     * Member variable to store INormalRVCService.
     */
    @Mock
    private INormalRVCService mNormalRvcService;
    /**
     * Member variable to store LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;
    /**
     * Member variable to store Handler.
     */
    @Mock
    private Handler mHandler;
    /**
     * Member variable to store NormalRvcAppServiceManager object.
     */
    @Mock
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Member variable to store RemoteCallbackList<IDtcListener>.
     */
    @Mock
    private RemoteCallbackList<IDtcListener> mIDtcListenerRemoteCallbackList;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test addDtcListener method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testAddDtcListener() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(dtcManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRvcService);
        dtcManager.addDtcListener();
        Mockito.verify(mNormalRvcService, atLeastOnce()).addDTCListener(mDtcListener);
    }

    /**
     * @brief  Method to test addDtcListener method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testAddDtcListener_null() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(dtcManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(null);
        dtcManager.addDtcListener();
    }

    /**
     * @brief  Method to test addDtcListener method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testAddDtcListenerRemoteException() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcAppServiceManager").set(dtcManager, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRvcService);
        doThrow(RemoteException.class).when(mNormalRvcService).addDTCListener(mDtcListener);
        dtcManager.addDtcListener();
        Mockito.verify(mNormalRvcService, atLeastOnce()).addDTCListener(mDtcListener);
    }

    /**
     * @brief  Method to test removeDtcListener method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testRemoveDtcListener() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcService").set(dtcManager, mNormalRvcService);
        dtcManager.removeDtcListener();
        Mockito.verify(mNormalRvcService, atLeastOnce()).removeDTCListener(mDtcListener);
    }

    /**
     * @brief  Method to test removeDtcListener method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void testRemoveDtcListenerRemoteException() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mNormalRvcService").set(dtcManager, mNormalRvcService);
        doThrow(RemoteException.class).when(mNormalRvcService).removeDTCListener(mDtcListener);
        dtcManager.removeDtcListener();
        Mockito.verify(mNormalRvcService, atLeastOnce()).removeDTCListener(mDtcListener);
    }

    /**
     * @brief  Method to test registerAsyncConnection method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRegisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mNormalRvcService").set(dtcManager, mNormalRvcService);
        setReflectPrivateField("mIDtcListenerRemoteCallbackList").set(dtcManager, mIDtcListenerRemoteCallbackList);
        when(mNormalRvcAppServiceManager.getNormalRvcService()).thenReturn(mNormalRvcService);
        dtcManager.registerAsyncConnection(mIDtcListener);
        Mockito.verify(mIDtcListenerRemoteCallbackList, atLeastOnce()).register(mIDtcListener);
    }

    /**
     * @brief  Method to test unregisterAsyncConnection method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testUnregisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDtcListenerRemoteCallbackList").set(dtcManager, mIDtcListenerRemoteCallbackList);
        dtcManager.unregisterAsyncConnection(mIDtcListener);
        Mockito.verify(mIDtcListenerRemoteCallbackList, atLeastOnce()).unregister(mIDtcListener);
    }

    /**
     * @brief  Method to test onVideoInputMissing method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void onVideoInputStatusChanged_ifif() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateField("mIDtcListenerRemoteCallbackList").set(dtcManager, mIDtcListenerRemoteCallbackList);
        DtcManager.DtcListener dtcListener = dtcManager.new DtcListener();
        when(mIDtcListenerRemoteCallbackList.beginBroadcast()).thenReturn(2);
        dtcListener.onVideoInputStatusChanged(true);
    }
    /**
     * @brief  Method to test onVideoInputMissing method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void onVideoInputStatusChanged_ifelse() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateField("mIDtcListenerRemoteCallbackList").set(dtcManager, mIDtcListenerRemoteCallbackList);
        DtcManager.DtcListener dtcListener = dtcManager.new DtcListener();
        when(mIDtcListenerRemoteCallbackList.beginBroadcast()).thenReturn(2);
        dtcListener.onVideoInputStatusChanged(false);
    }

    /**
     * @brief  Method to test onVideoInputMissing method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void onVideoInputMissing_else() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIDtcListenerRemoteCallbackList").set(dtcManager, mIDtcListenerRemoteCallbackList);
        setReflectPrivateField("mFrontCameraMgr").set(dtcManager, null);
        DtcManager.DtcListener dtcListener = dtcManager.new DtcListener();
        when(mIDtcListenerRemoteCallbackList.beginBroadcast()).thenReturn(2);
        dtcListener.onVideoInputStatusChanged(true);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = dtcManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}