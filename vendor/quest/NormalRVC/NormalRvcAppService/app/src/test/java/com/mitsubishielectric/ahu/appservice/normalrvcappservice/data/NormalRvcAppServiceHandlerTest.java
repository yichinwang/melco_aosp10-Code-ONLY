/**
 * @file      NormalRvcAppServiceHandlerTest.java
 * @brief     This file contains the Junit test cases for NormalRvcAppServiceHandler class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Revathy Surendran
 */
package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_CAMERA_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SERVICE_READY;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for NormalRvcAppServiceHandler class.
 * All the test cases for methods in the NormalRvcAppServiceHandler is included in this class.
 */

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class NormalRvcAppServiceHandlerTest {
    /**
     * variable to store object of NormalRvcAppServiceHandler.
     */
    @InjectMocks
    NormalRvcAppServiceHandler mNormalRvcAppServiceHandler;
    /**
     * mock variable to store object of NormalRvcAppServiceManager.
     */
    @Mock
    NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * mock variable to store object of Message.
     */
    @Mock
    private Message mMessage;
    /**
     * mock variable to store object of RemoteCallbackList<IRvcAppServiceListener>.
     */
    @Mock
    RemoteCallbackList<IRvcAppServiceListener> mRvcAppServiceListenerCallbackList;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test handle mMessage on notify service ready.
     */
    @Test
    public void test_handleMessage_notifyServiceReady() {
        mNormalRvcAppServiceHandler = new NormalRvcAppServiceHandler(mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList()).thenReturn(mRvcAppServiceListenerCallbackList);
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        mMessage.what = NOTIFY_SERVICE_READY;
        mNormalRvcAppServiceHandler.sendMessage(mNormalRvcAppServiceHandler.obtainMessage(
                NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SERVICE_READY,
                2));
    }

    /**
     * @brief Method to test handle mMessage when illegal state exception is thrown.
     */
    @Test
    public void test_handleMessage_illegal_state_exception() {
        mNormalRvcAppServiceHandler = new NormalRvcAppServiceHandler(mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList()).thenReturn(mRvcAppServiceListenerCallbackList);
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        doThrow(IllegalStateException.class).when(mRvcAppServiceListenerCallbackList).getBroadcastItem(0);
        mNormalRvcAppServiceHandler.sendMessage(mNormalRvcAppServiceHandler.obtainMessage(
                NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SERVICE_READY,
                2));
    }

    /**
     * @brief Method to test handle mMessage on notify camera status.
     */
    @Test(expected = Exception.class)
    public void test_handleMessage_notifyStatus() {
        mNormalRvcAppServiceHandler = new NormalRvcAppServiceHandler(mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList()).thenReturn(mRvcAppServiceListenerCallbackList);
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        mMessage.what = NOTIFY_CAMERA_STATUS;
        mNormalRvcAppServiceHandler.handleMessage(mMessage);
        verify(mNormalRvcAppServiceManager, times(1)).getRvcAppServiceListenerCallbackList();
    }

    /**
     * @brief Method to test handle mMessage on notify camera status with default value.
     */
    @Test
    public void test_handleMessage_notifyStatus_default() {
        mNormalRvcAppServiceHandler = new NormalRvcAppServiceHandler(mNormalRvcAppServiceManager);
        when(mNormalRvcAppServiceManager.getRvcAppServiceListenerCallbackList()).thenReturn(mRvcAppServiceListenerCallbackList);
        when(mRvcAppServiceListenerCallbackList.beginBroadcast()).thenReturn(2);
        mMessage.what = 3;
        mNormalRvcAppServiceHandler.handleMessage(mMessage);
        verify(mNormalRvcAppServiceManager, times(1)).getRvcAppServiceListenerCallbackList();
    }
}
