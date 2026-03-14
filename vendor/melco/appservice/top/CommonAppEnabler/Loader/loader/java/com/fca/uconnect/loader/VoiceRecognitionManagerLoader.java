/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.loader;

import com.fca.ahu.lib.voicerecognitionmanagerlib.VoiceRecognitionManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.IBinder;

/**
 * The class implements procedures of binding
 * to FcaVoiceRecognitionService and creating an instance of
 * VoiceRecognitionManager.
 */
public class VoiceRecognitionManagerLoader extends BaseLoader {
    /**
     * Constructor
     *
     * @param managerName Strings name of a manager
     * @param pkgService  String package name of a service
     * @param clsService  String full name of a service
     */
    VoiceRecognitionManagerLoader(String managerName, String pkgService,
            String clsService) {
        super(new String[]{managerName}, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID,
                ManagerLoaderLog.LOG_ID_VOICE_RECOGNITION_MANAGER_LOADER_CREATED);
    }

    /**
     * The creation process of VoiceRecognitionManager instance.
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        MLog.i(ManagerLoaderLog.FUNC_ID,
                ManagerLoaderLog.LOG_ID_VOICE_RECOGNITION_MANAGER_CREATED);
        return new VoiceRecognitionManager((IVoiceRecognitionService)mAidlInterface);
    }

    /**
     * Implementation with IVoiceRecognitionService aidl interface.
     *
     * @return ServiceConnection to FcaVoiceRecognitionService.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection voiceRecognitionManagerConnection =
                new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name,
                    IBinder service) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_VOICE_RECOGNITION_MANAGER_CONNECTED);
                mAidlInterface =
                        IVoiceRecognitionService.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID,
                        ManagerLoaderLog.LOG_ID_VOICE_RECOGNITION_MANAGER_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return voiceRecognitionManagerConnection;
    }
}
