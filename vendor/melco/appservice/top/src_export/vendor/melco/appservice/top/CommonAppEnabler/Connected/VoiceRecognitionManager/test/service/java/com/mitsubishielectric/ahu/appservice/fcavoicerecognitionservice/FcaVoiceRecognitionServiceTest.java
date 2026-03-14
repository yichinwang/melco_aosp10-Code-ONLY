/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.RemoteCallbackList;

import com.fca.uconnect.managers.IVoiceRecognitionManager;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice.FcaVoiceRecognitionServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice.FcaVoiceRecognitionService;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IFCAIVoiceRecognitionCallback;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, FcaVoiceRecognitionService.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaVoiceRecognitionServiceTest {

    @Mock private Intent mIntentMock;
    @Mock private IFCAIVoiceRecognitionCallback mIFCAIVoiceRecognitionCallbackMock;
    @Mock private RemoteCallbackList mRemoteCallbackListMock;

    private FcaVoiceRecognitionService mFcaVoiceRecognitionService;
    private IVoiceRecognitionService.Stub mBinder;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);

        whenNew(RemoteCallbackList.class).withNoArguments().thenReturn(mRemoteCallbackListMock);

        mFcaVoiceRecognitionService = new FcaVoiceRecognitionService();
    }

    @Test
    public void REF_19470_UT_001_onBind() {
        assertNotNull(mFcaVoiceRecognitionService.onBind(mIntentMock));

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID, FcaVoiceRecognitionServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_19470_UT_002_onStartCommand() {
        assertEquals(mFcaVoiceRecognitionService.onStartCommand(mIntentMock,
                Service.START_FLAG_RETRY, 0), Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_19470_UT_003_onCreate() {
        mFcaVoiceRecognitionService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_19470_UT_004_onDestroy() {
        mFcaVoiceRecognitionService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_DESTROY);
    }

    @Test
    public void REF_19470_UT_005_getNumTTSMessageReceived() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertEquals(mBinder.getNumTTSMessageReceived(), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_GET_NUM_TTS_MESSAGE_RECEIVED);
    }

    @Test
    public void REF_19470_UT_006_getTTSMessageInitiated() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertEquals(mBinder.getTTSMessageInitiated(), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_GET_TTS_MESSAGE_INITIATED);
    }

    @Test
    public void REF_19470_UT_007_getVRStatus() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertFalse(mBinder.getVRStatus());

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_GET_VR_STATUS);
    }

    @Test
    public void REF_19470_UT_008_getExtDeviceVRStatus() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertTrue(mBinder.getExtDeviceVRStatus().isEmpty());

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_GET_EXT_DEVICE_VR_STATUS);
    }

    @Test
    public void REF_19470_UT_009_getOnBoardVRStatus() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertEquals(mBinder.getOnBoardVRStatus(),
                IVoiceRecognitionManager.VRSessionStatus.STARTED.ordinal());

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_GET_ON_BOARD_VR_STATUS);
    }

    @Test
    public void REF_19470_UT_010_registerVoiceRecognitionCallback_callbackNull() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertFalse(mBinder.registerVoiceRecognitionCallback(null));

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_REGISTER_VOICE_RECOGNITION_CALLBACK);
    }

    @Test
    public void REF_19470_UT_011_unregisterVoiceRecognitionCallback_callbackNull()
            throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        assertFalse(mBinder.unregisterVoiceRecognitionCallback(null));

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_UNREGISTER_VOICE_RECOGNITION_CALLBACK);
    }

    @Test
    public void REF_19470_UT_012_registerVoiceRecognitionCallback() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        when(mRemoteCallbackListMock.register(mIFCAIVoiceRecognitionCallbackMock)).thenReturn(true);

        assertTrue(mBinder.registerVoiceRecognitionCallback(mIFCAIVoiceRecognitionCallbackMock));

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_REGISTER_VOICE_RECOGNITION_CALLBACK);
    }

    @Test
    public void REF_19470_UT_013_unregisterVoiceRecognitionCallback() throws Exception {
        mBinder = (IVoiceRecognitionService.Stub)mFcaVoiceRecognitionService.onBind(mIntentMock);
        when(mRemoteCallbackListMock.unregister(mIFCAIVoiceRecognitionCallbackMock)).
                thenReturn(true);

        assertTrue(mBinder.unregisterVoiceRecognitionCallback(mIFCAIVoiceRecognitionCallbackMock));

        verifyStatic(MLog.class);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_UNREGISTER_VOICE_RECOGNITION_CALLBACK);
    }
}
