/**
 * @file FrontCameraMgrTest.java
 * @brief This file contains the Junit test cases for FrontCameraMgr class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anju Das
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.secondpartyapp;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraListenerAidl;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
public class FrontCameraMgrTest {

    /**
     * mock variable to store object of FrontCameraMgr.
     */
    @Mock
    FrontCameraMgr mFrontCameraMgr;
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
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * mock variable to store object of RemoteCallbackList.
     */
    @Mock
    private RemoteCallbackList<IFrontCameraListenerAidl>
            mFrontCameraListenerCallbackList;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        mFrontCameraMgr = new FrontCameraMgr();
        mContext = mock(Context.class);
        mLogUtility = mock(LogUtility.class);
        Field field = mFrontCameraMgr.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(mFrontCameraMgr, mLogUtility);
        mNormalRvcAppServiceManager = mock(NormalRvcAppServiceManager.class);
        when(mNormalRvcAppServiceManager.getCameraType()).thenReturn(4);
        Field field_mNormalRvcAppServiceManager = mFrontCameraMgr.getClass().getDeclaredField("mNormalRvcAppServiceManager");
        field_mNormalRvcAppServiceManager.setAccessible(true);
        field_mNormalRvcAppServiceManager.set(mFrontCameraMgr, mNormalRvcAppServiceManager);
        Field field_mFrontCameraListenerCallbackList = mFrontCameraMgr.getClass().getDeclaredField("mFrontCameraListenerCallbackList");
        field_mFrontCameraListenerCallbackList.setAccessible(true);
        field_mFrontCameraListenerCallbackList.set(mFrontCameraMgr, mFrontCameraListenerCallbackList);
        Whitebox.setInternalState(mFrontCameraMgr, "mFrontCameraListenerCallbackList", mFrontCameraListenerCallbackList);

    }
    /**
     * @brief Method to test ActivateFrontCamera method.
     */
    @Test
    public void test_ActivateFrontCamera() {
        mFrontCameraMgr.activateFrontCamera();
    }
    /**
     * @brief Method to test SubscribeCameraStatus method.
     */
    @Test
    public void test_SubscribeCameraStatus() throws Exception {
        mFrontCameraMgr.subscribeCameraStatus(mock(IFrontCameraListenerAidl.class));
    }
    /**
     * @brief Method to test UnsubscribeCameraStatus method.
     */
    @Test
    public void test_UnsubscribeCameraStatus() {
        mFrontCameraMgr.unsubscribeCameraStatus(mock(IFrontCameraListenerAidl.class));
    }
    /**
     * @brief Method to test NotifyFrontCameraService method.
     */
    @Test
    public void test_NotifyFrontCameraService() throws Exception {

        Field field = mFrontCameraMgr.getClass().getDeclaredField("mFfcStarted");
        field.setAccessible(true);
        field.set(mFrontCameraMgr, true);
        mFrontCameraMgr.notifyFrontCameraService(true);
    }
}