/**
 * @file      NormalRvcServiceInterfaceTest.java
 * @brief     This file contains the Junit test cases for NormalRvcServiceInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Zubair
 */
package com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface
        .NormalRvcServiceInterface.TAG_RVC_APP_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface
        .NormalRvcServiceInterface.TAG_RVC_APP_SERVICE_PACKAGE_NAME;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for NormalRvcServiceInterface class.
 * All the test cases for methods in the NormalRvcServiceInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
public class NormalRvcServiceInterfaceTest {

    /**
     * variable to store object of Application.
     */
    private Application mApplication;
    /**
     * variable to store object of Context.
     */
    @Mock
    private Context mContext;
    /**
     * variable to store object of NormalRvcServiceInterface.
     */
    private NormalRvcServiceInterface mNormalRvcServiceInterface;
    /**
     * mock variable to store object of IRvcAppServiceCameraInterface.
     */
    @Mock
    private IRvcAppServiceCameraInterface mSyncConnection;
    /**
     * mock variable to store object of NormalRvcServiceInterface.IServiceConnectionCallback.
     */
    @Mock
    private NormalRvcServiceInterface.IServiceConnectionCallback mServiceConnectionCallback;
    /**
     * mock variable to store object of IRvcAppServiceListener.
     */
    @Mock
    private IRvcAppServiceListener mIRvcAppServiceListener;
    /**
     * mock variable to store object of IRvcAppServiceBaseAidl.
     */
    @Mock
    private IRvcAppServiceBaseAidl mRvcAppServiceBaseAidl;
    /**
     * mock variable to store object of ICameraSettingsNotificationAidl.
     */
    @Mock
    private ICameraSettingsNotificationAidl mCameraSettingsAidl;
    /**
     * mock variable to store object of ServiceConnection.
     */
    @Mock
    ServiceConnection mRvcAppServiceConnection;
    /**
     * mock variable to store object of ICameraSettingsAidl.
     */
    @Mock
    ICameraSettingsAidl mICameraSettingsAidl;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        mApplication = RuntimeEnvironment.application;
        mNormalRvcServiceInterface = new NormalRvcServiceInterface
                (mApplication.getApplicationContext());
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief  Method to test startService method.
     */
    @Test
    public void test_startService() throws NoSuchFieldException, IllegalAccessException {
        mNormalRvcServiceInterface = Mockito.mock(NormalRvcServiceInterface.class);
        mNormalRvcServiceInterface.startService();
        verify(mNormalRvcServiceInterface, times(1)).startService();
    }

    /**
     * @brief  Method to test bindRvcAppService method.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_bindRvcAppService() {
        try {
            setReflectPrivateField("mContext").set(mNormalRvcServiceInterface, mContext);
            setReflectPrivateField("mRvcAppServiceConnection").set(mNormalRvcServiceInterface, mRvcAppServiceConnection);
            setReflectPrivateField("mServiceConnectionCallback").set(mNormalRvcServiceInterface,
                    mServiceConnectionCallback);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        Intent intent = new Intent(TAG_RVC_APP_SERVICE_PACKAGE_NAME);
        intent.setClassName(TAG_RVC_APP_SERVICE_PACKAGE_NAME, TAG_RVC_APP_SERVICE_CLASS_NAME);
        mNormalRvcServiceInterface = Mockito.mock(NormalRvcServiceInterface.class);
        mNormalRvcServiceInterface.bindRvcAppService();
        verify(mNormalRvcServiceInterface, times(1)).bindRvcAppService();
    }

    /**
     * @brief  Method to test bindRvcAppService method when remote exception is thrown.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_bindRvcAppService_remote_exception() throws RemoteException {
        try {
            setReflectPrivateField("mServiceConnectionCallback").set(mNormalRvcServiceInterface,
                    mServiceConnectionCallback);
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface, mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+ e);
        }
        Intent intent = new Intent(TAG_RVC_APP_SERVICE_PACKAGE_NAME);
        intent.setClassName(TAG_RVC_APP_SERVICE_PACKAGE_NAME, TAG_RVC_APP_SERVICE_CLASS_NAME);
        mNormalRvcServiceInterface = Mockito.mock(NormalRvcServiceInterface.class);
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).getSyncConnection();
        mNormalRvcServiceInterface.bindRvcAppService();
        verify(mNormalRvcServiceInterface, times(1)).bindRvcAppService();
    }

    /**
     * @brief  Method to test unbindRvcAppService method.
     */
    @Test
    public void test_unbindRvcAppService() {
        try {
            setReflectPrivateField("mServiceConnectionCallback").set(mNormalRvcServiceInterface,
                    mServiceConnectionCallback);
            setReflectPrivateField("mContext").set(mNormalRvcServiceInterface, mContext);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        Intent intent = new Intent(TAG_RVC_APP_SERVICE_PACKAGE_NAME);
        intent.setClassName(TAG_RVC_APP_SERVICE_PACKAGE_NAME, TAG_RVC_APP_SERVICE_CLASS_NAME);
        mNormalRvcServiceInterface = Mockito.mock(NormalRvcServiceInterface.class);
        mNormalRvcServiceInterface.unbindRvcAppService();
        verify(mNormalRvcServiceInterface, times(1)).unbindRvcAppService();
    }

    /**
     * @brief  Method to test setServiceConnectionCallback method.
     */
    @Test
    public void test_setServiceConnectionCallback() {
        mNormalRvcServiceInterface = Mockito.mock(NormalRvcServiceInterface.class);
        mNormalRvcServiceInterface.setServiceConnectionCallback(mServiceConnectionCallback);
        verify(mNormalRvcServiceInterface, times(1)).setServiceConnectionCallback(mServiceConnectionCallback);
    }

    /**
     * @brief  Method to test getCameraInterface method.
     */
    @Test
    public void test_getCameraInterface() {
        try {
            setReflectPrivateField("mSyncConnection").set(mNormalRvcServiceInterface,
                    mSyncConnection);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        IRvcAppServiceCameraInterface cameraInterface =
                mNormalRvcServiceInterface.getCameraInterface();
        Assert.assertEquals(mSyncConnection, cameraInterface);
    }

    /**
     * @brief  Method to test registerAsyncConnection method.
     */
    @Test
    public void test_registerAsyncConnection() {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        mNormalRvcServiceInterface.registerAsyncConnection(mIRvcAppServiceListener);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mRvcAppServiceBaseAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).registerAsyncConnection(mIRvcAppServiceListener);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test registerAsyncConnection method when remote exception is thrown.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_registerAsyncConnection_remoteexception() throws RemoteException {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).registerAsyncConnection(mIRvcAppServiceListener);
        mNormalRvcServiceInterface.registerAsyncConnection(mIRvcAppServiceListener);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mRvcAppServiceBaseAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).registerAsyncConnection(mIRvcAppServiceListener);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test unregisterAsyncConnection method.
     */
    @Test
    public void test_unregisterAsyncConnection() {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        mNormalRvcServiceInterface.unregisterAsyncConnection(mIRvcAppServiceListener);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mRvcAppServiceBaseAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).unregisterAsyncConnection(mIRvcAppServiceListener);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test unregisterAsyncConnection method when remote exception is thrown.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_unregisterAsyncConnection_remoteexception() throws RemoteException {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).unregisterAsyncConnection(mIRvcAppServiceListener);
        mNormalRvcServiceInterface.unregisterAsyncConnection(mIRvcAppServiceListener);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mRvcAppServiceBaseAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).unregisterAsyncConnection(mIRvcAppServiceListener);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test getSettingsInterface method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getSettingsInterface() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface, mRvcAppServiceBaseAidl);
        when(mNormalRvcServiceInterface.getSettingsInterface()).thenReturn(mICameraSettingsAidl);
        mNormalRvcServiceInterface.getSettingsInterface();
        assertEquals(mICameraSettingsAidl, mNormalRvcServiceInterface.getSettingsInterface());
    }

    /**
     * @brief  Method to test getSettingsInterface method when remote exception is thrown.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getSettingsInterface_remote_exception() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface, mRvcAppServiceBaseAidl);
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).getSettingsSyncConnection();
        mNormalRvcServiceInterface.getSettingsInterface();
        verify(mRvcAppServiceBaseAidl, times(1)).getSettingsSyncConnection();
    }

    /**
     * @brief  Method to test registerSettingsAsyncConnection method.
     */
    @Test
    public void test_registerSettingsAsyncConnection() {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        mNormalRvcServiceInterface.registerSettingsAsyncConnection(mCameraSettingsAidl);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mCameraSettingsAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).registerSettingsAsyncConnection(mCameraSettingsAidl);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test registerSettingsAsyncConnection method when remote exception is thrown.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_registerSettingsAsyncConnection_remoteexception() throws RemoteException {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).registerSettingsAsyncConnection(mCameraSettingsAidl);
        mNormalRvcServiceInterface.registerSettingsAsyncConnection(mCameraSettingsAidl);
        verify(mRvcAppServiceBaseAidl, atLeastOnce()).registerSettingsAsyncConnection(mCameraSettingsAidl);
    }

    /**
     * @brief  Method to test unregisterSettingsAsyncConnection method when remote exception is thrown.
     * @throws RemoteException: Handles unhandled RemoteException
     */
    @Test
    public void test_unregisterSettingsAsyncConnection_remote_exception() throws RemoteException {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        doThrow(RemoteException.class).when(mRvcAppServiceBaseAidl).unregisterSettingsAsyncConnection
                (mCameraSettingsAidl);
        mNormalRvcServiceInterface.unregisterSettingsAsyncConnection(mCameraSettingsAidl);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mCameraSettingsAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).unregisterSettingsAsyncConnection(mCameraSettingsAidl);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief  Method to test unregisterSettingsAsyncConnection.
     */
    @Test
    public void test_unregisterSettingsAsyncConnection() {
        try {
            setReflectPrivateField("mRvcAppServiceBaseAidl").set(mNormalRvcServiceInterface,
                    mRvcAppServiceBaseAidl);
        } catch (IllegalAccessException | NoSuchFieldException e) {
            System.out.println("exception "+e);
        }
        mNormalRvcServiceInterface.unregisterSettingsAsyncConnection(mCameraSettingsAidl);
        try {
            System.out.println("mRvcAppServiceBaseAidl " + mCameraSettingsAidl);
            verify(mRvcAppServiceBaseAidl, atLeastOnce()).unregisterSettingsAsyncConnection(mCameraSettingsAidl);
        } catch (RemoteException e) {
            System.out.println("RemoteException "+e);
        }
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mNormalRvcServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}