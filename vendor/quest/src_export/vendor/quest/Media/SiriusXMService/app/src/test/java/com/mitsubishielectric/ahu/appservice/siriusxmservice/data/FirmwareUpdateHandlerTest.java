/*
 * @file      FirmwareUpdateHandlerTest.java
 * @brief     SiriusXM testing class file for FirmwareUpdateHandler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import static org.mockito.Mockito.doThrow;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        Message.class,
        Handler.class,
        RemoteCallbackList.class,
        FirmwareUpdateHandler.class,
        ISiriusxmFirmwareUpdateListener.class,
        RemoteException.class,
        SiriusxmServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class FirmwareUpdateHandlerTest {

    /**
     * Member variable for keeping the SiriusxmServiceHandler instance
     */
    @InjectMocks
    private FirmwareUpdateHandler mFirmwareUpdateHandler = new FirmwareUpdateHandler(mock(SiriusxmServiceManager.class));

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    private WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager
     */
    private SiriusxmServiceManager mSiriusxmServiceManager;


    /**
     * Member variable for keeping the instance of Message
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping the instance of ISiriusxmServiceCallback
     */
    @Mock
    private ISiriusxmFirmwareUpdateListener siriusxmFirmwareUpdateCallback;


    /**
     * Member variable for keeping the ISiriusxmServiceCallback instance
     */
    @Mock
    private RemoteCallbackList<ISiriusxmFirmwareUpdateListener> mCallBacks;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(Message.class);
        PowerMockito.mockStatic(Handler.class);
        PowerMockito.mockStatic(RemoteCallbackList.class);
        PowerMockito.mockStatic(ISiriusxmFirmwareUpdateListener.class);
        PowerMockito.mockStatic(FirmwareUpdateHandler.class);
        PowerMockito.mockStatic(RemoteException.class);
        MockitoAnnotations.initMocks(this);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        Object obj = TestUtils.getFieldValue("mSiriusxmServiceInstance", mFirmwareUpdateHandler);
        mSiriusxmServiceManager = ((WeakReference<SiriusxmServiceManager>)obj).get();

    }

    /**
     * @brief Method to test handleMessage.
     */
    @Test
    public void handleMessage() {
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList()).thenReturn(mCallBacks);
        mFirmwareUpdateHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test onNotifyFwUpProgress.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpProgress() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmFirmwareUpdateCallback);
        mFirmwareUpdateHandler.handleMessage(mMessage);
        verify(mSiriusxmServiceManager.getFwUpdateCallbackList().getBroadcastItem(anyInt()), atLeastOnce())
                .onProgressUpdate((int) mMessage.obj);
        verify(mSiriusxmServiceManager, atLeastOnce()).getFwUpdateCallbackList();

    }

    /**
     * @brief Method to test onNotifyFwUpstatus.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpStatus() throws RemoteException {
            mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FW_UP_STATUS;
            mMessage.obj = 1;
            when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
            when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
            when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                    .thenReturn(mCallBacks);
            when(mCallBacks.getBroadcastItem(anyInt()))
                    .thenReturn(siriusxmFirmwareUpdateCallback);
            mFirmwareUpdateHandler.handleMessage(mMessage);
            verify(mSiriusxmServiceManager.getFwUpdateCallbackList().getBroadcastItem(anyInt()), atLeastOnce())
                    .onStatusUpdate((int) mMessage.obj);
        }

    /**
     * @brief Method to test onNotifyFwUpProgress.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpProgress_remote() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmFirmwareUpdateCallback);
        mFirmwareUpdateHandler.handleMessage(mMessage);
        doThrow(new RemoteException()).when(siriusxmFirmwareUpdateCallback)
                .onProgressUpdate((int)mMessage.obj);
    }

    /**
     * @brief Method to test onNotifyFwUpstatus.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpStatus_remote() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FW_UP_STATUS;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmFirmwareUpdateCallback);
        mFirmwareUpdateHandler.handleMessage(mMessage);
        doThrow(new RemoteException()).when(siriusxmFirmwareUpdateCallback)
                .onStatusUpdate((int)mMessage.obj);
        mFirmwareUpdateHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test onNotifyFwUpstatus.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpStatus_IllegalStateException() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_FW_UP_STATUS;
        mMessage.obj = 1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmFirmwareUpdateCallback);
        mFirmwareUpdateHandler.handleMessage(mMessage);
        doThrow(new IllegalStateException()).when(siriusxmFirmwareUpdateCallback)
                .onStatusUpdate((int)mMessage.obj) ;
        mFirmwareUpdateHandler.handleMessage(mMessage);

    }

    /**
     * @brief Method to test onNotifyFwUpProgress.
     */
    @Test
    public void test_handleMessage_onNotifyFwUpStatus_default() {
        mMessage.what = SiriusxmConstants.INVALID_VALUE;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastFwUpdate()).thenReturn(1);
        when(mSiriusxmServiceManager.getFwUpdateCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmFirmwareUpdateCallback);
        mFirmwareUpdateHandler.handleMessage(mMessage);
    }

}