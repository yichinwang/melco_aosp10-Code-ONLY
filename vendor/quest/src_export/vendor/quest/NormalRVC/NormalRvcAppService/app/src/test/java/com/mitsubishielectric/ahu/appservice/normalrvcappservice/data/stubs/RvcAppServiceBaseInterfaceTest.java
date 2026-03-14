/**
 * @file        RvcAppServiceBaseInterfaceTest.java
 * @brief       This file contains the Junit test cases for RvcAppServiceBaseInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;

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

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for RvcAppServiceBaseInterface class.
 * All the test cases for methods in the RvcAppServiceBaseInterface is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest= Config.NONE)
public class RvcAppServiceBaseInterfaceTest {

    /**
     * Member variable to store NormalRvcAppServiceManager object.
     */
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Member variable to store CameraSettingsManager object.
     */
    CameraSettingsManager mCameraSettingsManager;
    /**
     * Member variable to store RvcAppServiceInterface object.
     */
    @Mock
    RvcAppServiceInterface mRvcAppServiceInterface;
    /**
     * Member variable to store RvcAppServiceBaseInterface object.
     */
    @InjectMocks
    RvcAppServiceBaseInterface mRvcAppServiceBaseInterface;
    /**
     * Member variable to store IRvcAppServiceListener object.
     */
    @Mock
    IRvcAppServiceListener mRvcAppServiceListener;
    /**
     * Member variable to store ICameraSettingsNotificationAidl object.
     */
    @Mock
    ICameraSettingsNotificationAidl mCameraSettingsNotificationAidl;
    /**
     * Member variable to store RemoteCallbackList<IRvcAppServiceListener> object.
     */
    @Mock
    private RemoteCallbackList<IRvcAppServiceListener> mRvcAppServiceListenerCallbackList;
    /**
     * Member variable to store RemoteCallbackList<ICameraSettingsNotificationAidl> object.
     */
    @Mock
    private RemoteCallbackList<ICameraSettingsNotificationAidl> mCameraSettingsNotificationCallbackList;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mRvcAppServiceInterface = new RvcAppServiceInterface();
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mCameraSettingsManager = new CameraSettingsManager();
    }

    /**
     * @brief  Method to test getSyncConnection method.
     */
    @Test
    public void testGetSyncConnection() {
        mRvcAppServiceBaseInterface.getSyncConnection();
        assertNotNull(mRvcAppServiceBaseInterface.getSyncConnection());
    }

    /**
     * @brief  Method to test registerAsyncConnection method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testRegisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        mRvcAppServiceBaseInterface.registerAsyncConnection(mRvcAppServiceListener);
        verify(mRvcAppServiceListenerCallbackList, atLeastOnce()).register(mRvcAppServiceListener);
    }

    /**
     * @brief  Method to test unregisterAsyncConnection method.
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void testUnregisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mRvcAppServiceListenerCallbackList").set(mNormalRvcAppServiceManager, mRvcAppServiceListenerCallbackList);
        mRvcAppServiceBaseInterface.unregisterAsyncConnection(mRvcAppServiceListener);
        verify(mRvcAppServiceListenerCallbackList, atLeastOnce()).unregister(mRvcAppServiceListener);
    }

    /**
     * @brief  Method to test getSettingsSyncConnection method.
     */
    @Test
    public void testGetSettingsSyncConnection() {
        mRvcAppServiceBaseInterface.getSettingsSyncConnection();
        assertNotNull(mRvcAppServiceBaseInterface.getSettingsSyncConnection());
    }

    /**
     * @brief  Method to test registerSettingsAsyncConnection method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testRegisterSettingsAsyncConnection() throws Exception {
        mNormalRvcAppServiceManager = Mockito.mock(NormalRvcAppServiceManager.class);
        setReflectPrivateFieldOfCameraSettingsManager("mCameraSettingsNotificationCallbackList").set(
                mCameraSettingsManager, mCameraSettingsNotificationCallbackList);
        setReflectPrivateFieldOfRvcAppServiceBaseInterface("mNormalRvcAppServiceManager").set(
                mRvcAppServiceBaseInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getCameraSettingsManager()).thenReturn(mCameraSettingsManager);
        mRvcAppServiceBaseInterface.registerSettingsAsyncConnection(mCameraSettingsNotificationAidl);
        verify(mCameraSettingsNotificationCallbackList, times(1)).register(mCameraSettingsNotificationAidl);
    }

    /**
     * @brief  Method to test unregisterSettingsAsyncConnection method.
     * @throws Exception: Handles unhandled Exception
     */
    @Test
    public void testUnregisterSettingsAsyncConnection() throws Exception {
        mNormalRvcAppServiceManager = Mockito.mock(NormalRvcAppServiceManager.class);
        setReflectPrivateFieldOfCameraSettingsManager("mCameraSettingsNotificationCallbackList").set(
                mCameraSettingsManager, mCameraSettingsNotificationCallbackList);
        setReflectPrivateFieldOfRvcAppServiceBaseInterface("mNormalRvcAppServiceManager").set(
                mRvcAppServiceBaseInterface, mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getCameraSettingsManager()).thenReturn(mCameraSettingsManager);
        mRvcAppServiceBaseInterface.unregisterSettingsAsyncConnection(mCameraSettingsNotificationAidl);
        verify(mCameraSettingsNotificationCallbackList, atLeastOnce()).unregister(mCameraSettingsNotificationAidl);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mNormalRvcAppServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateFieldOfRvcAppServiceBaseInterface(String declarable)
            throws NoSuchFieldException {
        Field field = mRvcAppServiceBaseInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateFieldOfCameraSettingsManager(String declarable)
            throws NoSuchFieldException {
        Field field = mCameraSettingsManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }
}

