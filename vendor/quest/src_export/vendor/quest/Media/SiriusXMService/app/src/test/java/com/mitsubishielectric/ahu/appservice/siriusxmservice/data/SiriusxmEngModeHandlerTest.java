/*
 * @file      SiriusxmEngModeHandlerTest.java
 * @brief     SiriusxmEngModeHandlerTest testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.lang.ref.WeakReference;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit Test class for SiriusxmEngModeHandler.
 */
public class SiriusxmEngModeHandlerTest {

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;
    /**
     * Member variable for keeping the instance of SiriusxmEngModeHandler.
     */
    @InjectMocks
    private SiriusxmEngModeHandler mSiriusxmEngModeHandler;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    @Mock
    private SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of ISiriusxmServiceCallback
     */
    @Mock
    ISiriusxmDiagnosticCallback siriusxmServiceCallback;

    /**
     * Member variable for keeping the instance of Message.
     */
    @Mock
    private Message mMessage;

    /**
     * Member variable for keeping the ISiriusxmServiceCallback instance
     */
    @Mock
    RemoteCallbackList<ISiriusxmDiagnosticCallback> mCallBacks;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test handle message on onNotifyEngModeParamsUpdate.
     */
    @Test
    public void testHandleMessageOnEngModeParamsUpdate() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ENGINEERING_MODE;
        Mockito.when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(mSiriusxmServiceManager.beginBroadcastEngMode()).thenReturn(1);
        Mockito.when(mSiriusxmServiceManager.getEngModeCallbackList())
                .thenReturn(mCallBacks);
        Mockito.when(mCallBacks.getBroadcastItem(0))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on onBaselineResetComplete.
     */
    @Test
    public void testHandleMessageOnBaselineResetComplete() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_BASELINE_RESET_COMPLETE;
        mMessage.obj =true;
        Mockito.when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(mSiriusxmServiceManager.beginBroadcastEngMode()).thenReturn(1);
        Mockito.when(mSiriusxmServiceManager.getEngModeCallbackList())
                .thenReturn(mCallBacks);
        Mockito.when(mCallBacks.getBroadcastItem(0))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmEngModeHandler.handleMessage((mMessage));
        doThrow(new IllegalStateException()).when(siriusxmServiceCallback)
                .onNotifyBaselineResetComplete((boolean)mMessage.obj);
        mSiriusxmEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on Default.
     */
    @Test
    public void testDefault() throws RemoteException {
        mMessage.what = 666;
        mMessage.obj =true;
        Mockito.when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(mSiriusxmServiceManager.beginBroadcastEngMode()).thenReturn(1);
        Mockito.when(mSiriusxmServiceManager.getEngModeCallbackList())
                .thenReturn(mCallBacks);
        Mockito.when(mCallBacks.getBroadcastItem(0))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmEngModeHandler.handleMessage((mMessage));
    }

    /**
     * @brief Method to test handle message on onBaselineResetComplete.
     */
    @Test
    public void testHandleMessageOnNotifyResetIvmsStatus() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_RESET_IVSM_STATUS;
        mMessage.obj =true;
        Mockito.when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(mSiriusxmServiceManager.beginBroadcastEngMode()).thenReturn(1);
        Mockito.when(mSiriusxmServiceManager.getEngModeCallbackList())
                .thenReturn(mCallBacks);
        Mockito.when(mCallBacks.getBroadcastItem(0))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmEngModeHandler.handleMessage((mMessage));
        doThrow(new RemoteException()).when(siriusxmServiceCallback)
                .onNotifyResetIvsm(true);
        mSiriusxmEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on onBaselineResetComplete.
     */
    @Test
    public void testHandleMessageOnNotifyUartConnection() throws RemoteException {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_UART_CONNECTION;
        mMessage.obj =true;
        Mockito.when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(mSiriusxmServiceManager.beginBroadcastEngMode()).thenReturn(1);
        Mockito.when(mSiriusxmServiceManager.getEngModeCallbackList())
                .thenReturn(mCallBacks);
        Mockito.when(mCallBacks.getBroadcastItem(0))
                .thenReturn(siriusxmServiceCallback);
        mSiriusxmEngModeHandler.handleMessage((mMessage));
    }

    /**
     * @brief Method to test handle message on default condition.
     */
    @Test
    public void testHandleMessageDefault() {
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALBUM_ART_CHANGE;
        mSiriusxmEngModeHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on default condition.
     */
    @Test
    public void testHandleMessageDefault_null() {
        when(mSiriusxmServiceManager.beginBroadcast()).thenReturn(1);
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_ALBUM_ART_CHANGE;
        mSiriusxmEngModeHandler.handleMessage(null);
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void testReleaseObj() {
        mSiriusxmEngModeHandler = null;
    }
}