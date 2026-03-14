/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpAudioFocusManager.java
/// @brief    CpAudioFocusManager.
/// @details  CpAudioFocusManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-10-20
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-10-20               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;


import android.os.Bundle;
import android.os.Message;
import android.os.Looper;
import android.os.Handler;
import android.os.HandlerThread;

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;


/**
 * Audio Focus Manager module of CarPlay.
 */

public class CpMicFocusManager {
    private static final String TAG = "CpMicFocusManager";

    private AudioResourceManager mAudioResourceManager = null;

    public static final int REQUEST_SIRI_MIC_FOCUS =  1;
    public static final int RELEASE_SIRI_MIC_FOCUS =  6;
    public static final int REQUEST_PHONE_8K_MIC_FOCUS =  2;
    public static final int RELEASE_PHONE_8K_MIC_FOCUS = 12;
    public static final int REQUEST_PHONE_16K_MIC_FOCUS =  3;
    public static final int RELEASE_PHONE_16K_MIC_FOCUS = 13;
    public static final int REQUEST_PHONE_FACETIME_MIC_FOCUS =  4;
    public static final int RELEASE_PHONE_FACETIME_MIC_FOCUS = 14;

    private static final int CP_FACETIME = 1;
    private static final int CP_TELPHONE = 2;
    private static final int CP_TELPHONE_8K = 3;

    private boolean mMicFocusHold;

    private Handler mRequestMicFocusHandler = null;
    private Object mLock = new Object();

    /**
     * Construct of the class.
     */
    public CpMicFocusManager(AudioResourceManager manager) {

        mAudioResourceManager = manager;
        mMicFocusHold = false;

        startRequestMicFocusThread();
    }

    private void startRequestMicFocusThread() {
        new Thread() {
            public void run() {
                Looper.myLooper().prepare();
                mRequestMicFocusHandler = new Handler() {
                    @Override
                    public void handleMessage(Message msg) {
                        super.handleMessage(msg);
                            int type = msg.arg1;
                            LogUtil.info(TAG, "startRequestMicFocusThread d action:" + msg.what);
                            switch (msg.what) {
                                case REQUEST_SIRI_MIC_FOCUS:
                                    mAudioResourceManager.requestMicFocus(ResourceConst
                                        .MicFocusRequest
                                            .MICFOCUS_REQUEST_CARPLAY_SPEECHRECOGNITION);
                                    break;
                                case REQUEST_PHONE_8K_MIC_FOCUS:
                                    mAudioResourceManager.requestMicFocus(ResourceConst
                                        .MicFocusRequest
                                            .MICFOCUS_REQUEST_CARPLAY_TELEPHONY, CP_TELPHONE);
                                    break;
                                case REQUEST_PHONE_16K_MIC_FOCUS:
                                    mAudioResourceManager.requestMicFocus(ResourceConst
                                        .MicFocusRequest
                                            .MICFOCUS_REQUEST_CARPLAY_TELEPHONY, CP_TELPHONE_8K);
                                    break;
                                case REQUEST_PHONE_FACETIME_MIC_FOCUS:
                                    mAudioResourceManager.requestMicFocus(ResourceConst
                                        .MicFocusRequest
                                            .MICFOCUS_REQUEST_CARPLAY_TELEPHONY, CP_FACETIME);
                                    break;
                                default:
                                    break;
                            }
                    }
                };
                Looper.myLooper().loop();
            }
        }.start();
    }


    /**
     * This method is used to request Mic Focus when carplay app stop.
     */
    public void  requestMicFocus(int micReqType) {
        LogUtil.info(TAG, "requestMicFocus micReqType " + micReqType);

        mRequestMicFocusHandler.sendEmptyMessage(micReqType);

        LogUtil.info(TAG, "requestMicFocus audioType req end");
    }


    /**
     * This method is used to release Mic Focus when carplay app stop.
     */
    public void  releaseMicFocus(int micReleaseType) {
        LogUtil.info(TAG, "releaseMicFocus micReleaseType " + micReleaseType);

        if (micReleaseType == RELEASE_SIRI_MIC_FOCUS) {
            mAudioResourceManager.requestMicFocus(ResourceConst
                .MicFocusRequest.MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION);
        } else if (micReleaseType == RELEASE_PHONE_8K_MIC_FOCUS) {
            mAudioResourceManager.requestMicFocus(ResourceConst
                .MicFocusRequest.MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION);
        } else if (micReleaseType == RELEASE_PHONE_16K_MIC_FOCUS) {
            mAudioResourceManager.requestMicFocus(ResourceConst
                .MicFocusRequest.MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION);
        } else if (micReleaseType == RELEASE_PHONE_FACETIME_MIC_FOCUS) {
            mAudioResourceManager.requestMicFocus(ResourceConst
                .MicFocusRequest.MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION);
        }
    }

}
