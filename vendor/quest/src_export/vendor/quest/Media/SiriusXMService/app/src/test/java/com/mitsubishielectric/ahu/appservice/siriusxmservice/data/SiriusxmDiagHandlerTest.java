/*
 * @file      SiriusxmDiagHandlerTest.java
 * @brief     SiriusxmDiagHandlerTest testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */


package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;


import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.ref.WeakReference;

/**
 * @brief SiriusXM testing class file for SiriusxmDiagHandlerTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        SiriusxmServiceManager.class,
        SiriusxmDiagnosticHandler.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmDiagHandlerTest {

    /**
     * Member variable for keeping the instance of SiriusxmDiagnosticHandler.
     */
    @Mock
    private SiriusxmDiagnosticHandler mSiriusxmDiagHandler;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    private WeakReference<SiriusxmServiceManager> mSiriusxmServiceInstance;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    @Mock
    private RemoteCallbackList<ISiriusxmDiagCallback> mCallBacks;

    @Mock
    private ISiriusxmDiagCallback siriusxmDiagCallback;

    /**
     * Member variable for keeping the instance of Message.
     */
    @Mock
    private Message mMessage;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mSiriusxmDiagHandler = new SiriusxmDiagnosticHandler(mSiriusxmServiceManager);
    }

    /**
     * @brief Method to test handle message on onNotifyIndicationCode.
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testHandleMessageIndicationCode() throws RemoteException {
        mMessage.what =SiriusxmConstants.AIDL_NOTIFY_DIAG_INDICATION_CODE;
        mMessage.obj =1;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastDiag()).thenReturn(1);
        when(mSiriusxmServiceManager.getDiagCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmDiagCallback);
        mSiriusxmDiagHandler.handleMessage(mMessage);
        doThrow(new RemoteException()).when(siriusxmDiagCallback)
        .onNotifyIndicationCode((int)mMessage.obj);
        mSiriusxmDiagHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test handle message on onNotifyPellet.
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testHandleMessagePellet() throws Exception {
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_DIAG_PELLET;
        mMessage.obj = null;
        when(mSiriusxmServiceInstance.get()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.beginBroadcastDiag()).thenReturn(1);
        when(mSiriusxmServiceManager.getDiagCallbackList())
                .thenReturn(mCallBacks);
        when(mCallBacks.getBroadcastItem(anyInt()))
                .thenReturn(siriusxmDiagCallback);
        mSiriusxmDiagHandler.handleMessage(mMessage);
        doThrow(new IllegalStateException()).when(siriusxmDiagCallback)
                .onNotifyPellet((int[])mMessage.obj);
        mSiriusxmDiagHandler.handleMessage(mMessage);
    }
        /*RemoteCallbackList<ISiriusxmDiagCallback> mCallbacks = new RemoteCallbackList<>();
        when(mSiriusxmServiceManager.beginBroadcastDiag()).thenReturn(4);
        when(mSiriusxmServiceManager.getDiagCallbackList()).thenReturn(mCallbacks);
        mMessage.what = SiriusxmConstants.AIDL_NOTIFY_DIAG_PELLET;
        doThrow(new RemoteException()).when(siriusxmDiagCallback)
                .onNotifyPellet((int[])mMessage.obj);
       // mSiriusxmDiagHandler.handleMessage(mMessage);
        try {
            mSiriusxmDiagHandler.handleMessage(mMessage);
        } catch (Exception e) {
            TraceLog.exceptionLog("RemoteException: ", e);
        }    }*/

    /**
     * @brief Method to test handle message on default.
     * @throws RemoteException : Throws exception.
     */
    @Test
    public void testHandleMessage_default() throws RemoteException {
        RemoteCallbackList<ISiriusxmDiagCallback> mCallbacks = new RemoteCallbackList<>();
        when(mSiriusxmServiceManager.beginBroadcastDiag()).thenReturn(4);
        when(mSiriusxmServiceManager.getDiagCallbackList()).thenReturn(mCallbacks);
        mMessage.what = 111;
        mSiriusxmDiagHandler.handleMessage(mMessage);
    }
}