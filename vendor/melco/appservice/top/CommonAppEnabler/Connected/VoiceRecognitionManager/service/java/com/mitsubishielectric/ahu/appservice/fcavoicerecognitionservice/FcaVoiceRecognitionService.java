/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice;

import com.fca.uconnect.managers.IVoiceRecognitionManager.Category;
import com.fca.uconnect.managers.IVoiceRecognitionManager.VRSessionStatus;


import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice.FcaVoiceRecognitionServiceLog.MLog;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IFCAIVoiceRecognitionCallback;

import android.app.Service;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteCallbackList;

import java.util.Map;
import java.util.HashMap;


public final class FcaVoiceRecognitionService extends Service {

    private final RemoteCallbackList<IFCAIVoiceRecognitionCallback> mFcaVoiceRecognitionCallbacks
            = new RemoteCallbackList<>();

    private IVoiceRecognitionService.Stub mBinder = new IVoiceRecognitionService.Stub() {

        @Override
        public long getNumTTSMessageReceived() {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_GET_NUM_TTS_MESSAGE_RECEIVED);
            return 0;
        }

        @Override
        public long getTTSMessageInitiated() {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_GET_TTS_MESSAGE_INITIATED);
            return 0;
        }

        @Override
        public boolean getVRStatus() {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_GET_VR_STATUS);
            return false;
        }

        @Override
        public Map getExtDeviceVRStatus() {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_GET_EXT_DEVICE_VR_STATUS);
            return new HashMap<String, Integer>();
        }

        @Override
        public int getOnBoardVRStatus() {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_GET_ON_BOARD_VR_STATUS);
            return VRSessionStatus.values()[0].ordinal();
        }

        @Override
        public boolean registerVoiceRecognitionCallback(IFCAIVoiceRecognitionCallback callback) {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_REGISTER_VOICE_RECOGNITION_CALLBACK);

            if (callback == null ) {
                return false;
            }

            return mFcaVoiceRecognitionCallbacks.register(callback);
        }

        @Override
        public boolean unregisterVoiceRecognitionCallback(IFCAIVoiceRecognitionCallback callback) {
            MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                    FcaVoiceRecognitionServiceLog.LOG_ID_UNREGISTER_VOICE_RECOGNITION_CALLBACK);

            if (callback == null ) {
                return false;
            }

            return mFcaVoiceRecognitionCallbacks.unregister(callback);
        }
    };

    @Override
    public IBinder onBind(Intent mIntent) {
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_BIND);
        return mBinder;
    }

    @Override
    public int onStartCommand(Intent mIntent, int flags, int startId) {
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_START_COMMAND,
                flags);
        super.onStartCommand(mIntent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        MLog.initialize(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.logMessageFormats);
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID,
                FcaVoiceRecognitionServiceLog.LOG_ID_ON_CREATE);
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        MLog.i(FcaVoiceRecognitionServiceLog.FUNC_ID, FcaVoiceRecognitionServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaVoiceRecognitionServiceLog.FUNC_ID);
        super.onDestroy();
    }

}
