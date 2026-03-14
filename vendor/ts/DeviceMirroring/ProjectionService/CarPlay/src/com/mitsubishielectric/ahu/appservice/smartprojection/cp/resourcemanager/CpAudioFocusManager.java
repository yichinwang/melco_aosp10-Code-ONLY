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
import android.os.HandlerThread;

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;


/**
 * Audio Focus Manager module of CarPlay.
 */

public class CpAudioFocusManager {
    private static final String TAG = "CpAudioFocusManager";

    public static final int WAIT_FOCUS = 0x02; // from audio request event.
    public static final int FOCUS_GAINED = 0x03; // from focus gain event.


    private AudioResourceManager mAudioResourceManager = null;

    private CarPlayStack mCarPlayStack = null;

    private FocusManagerStateMachine mFocusStateMachine;

    private CpAppStateManager mCpAppStateManager;

    private CpStackNotifyManager mCpStackNotifyManager;

    // temporary flag
    private boolean mMainAudioFocusHold;

    // For voice mail, audio type is main audio.
    // when voice mail stopped, mode changed to accessory.
    // Then media focus need be released.
    private boolean isReleaseMedia;

    private int mAudioEntity = CpStackConst.STACK_ENTITY_NONE;

    /**
     * Construct of the class.
     */
    public CpAudioFocusManager(AudioResourceManager manager) {

        mAudioResourceManager = manager;

        mCpAppStateManager = new CpAppStateManager(manager, this);

        mCpStackNotifyManager = new CpStackNotifyManager(manager);

        HandlerThread focusManagerThread = new HandlerThread("focusManagerThread");
        focusManagerThread.start();
        mFocusStateMachine = new FocusManagerStateMachine(TAG, focusManagerThread.getLooper());
        mFocusStateMachine.start();
        mCarPlayStack = CarPlayStack.getInstance();

        mMainAudioFocusHold = false;
        isReleaseMedia = false;
    }

    private class FocusManagerStateMachine extends StateMachine {

        public FocusManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mWaitingFocusState);

            setInitialState(mIdleState);
        }

        private IdleState          mIdleState = new IdleState();
        private WaitingFocusState  mWaitingFocusState = new WaitingFocusState();

        private int mAudioTypeByApple = CpStackConst.STACK_AUDIO_MAIN_UNKNOWN;

        class IdleState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "FocusManagerStated IdleState enter");
                mAudioTypeByApple = CpStackConst.STACK_AUDIO_MAIN_UNKNOWN;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case WAIT_FOCUS: {
                        // do nothing;

                        transitionTo(mWaitingFocusState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitingFocusState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitingFocusState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case FOCUS_GAINED: {
                        // do nothing;

                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

    }


    public void onSessionEstablished() {
    }

    public void onSessionDestoryed() {
        LogUtil.info(TAG, "onSessionDestoryed isReleaseMedia = " + isReleaseMedia);
        isReleaseMedia = false;

        mCpAppStateManager.onSessionDestoryed();

        mCpStackNotifyManager.mainAudioStop();
    }

    public void alertAudioStop(){
        mCpStackNotifyManager.mainAudioStop();
    }

    /**
     *  This method is used to indicate audio focus gained.
     *
     */
    public void audioFocusGained(int res) {
        LogUtil.info(TAG, "receive audioFocusGained result = " + res);
        mFocusStateMachine.sendMessage(FOCUS_GAINED, res);
    }

    /**
     *  This method is used to indicate audio mode changed.
     *
     */
    public void audioResourceChanged(int audioEntity) {
        LogUtil.info(TAG, "receive audioResourceChanged audioEntity " + audioEntity);
        mAudioEntity = audioEntity;

        if (audioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY.ordinal()) {
            LogUtil.info(TAG, "clear mMainAudioFocusHold isReleaseMedia = " + isReleaseMedia);
            LogUtil.info(TAG, "current mMainAudioFocusHold = " + mMainAudioFocusHold);
            if (isReleaseMedia && mMainAudioFocusHold) {
                mAudioResourceManager.releaseAudioFocus(CpStackConst
                    .STACK_AUDIO_MAIN_MEDIA);
                mAudioEntity = CpStackConst.STACK_ENTITY_NONE;
                mMainAudioFocusHold = false;
            }
            isReleaseMedia = false;
        }
    }

    /**
     *  Clear mMainAudioFocusHold when audio focus changed to native media.
     *
     */
    public void clearMainAudioFocus() {
        LogUtil.info(TAG,"clearMainAudioFocus");
        // change to native media, the flag can be clear.
        mMainAudioFocusHold = false;
    }

    /**
     * Notify audio focus gained.
     *
     */
    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        LogUtil.info(TAG,"cpAudioFocusGained causeAudioId = " + causeAudioId);
        if (causeAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {

            // media audio focus may be not release.
            mMainAudioFocusHold = true;

            // used to siri -> play music case.
            mCpAppStateManager.musicFocusGained();

            return;
        }
    }

    /**
     * Notify mic focus gained.
     */
    public void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId) {
        if ((event == ResourceConst.MicChangeEvent.EVENT_GRANTED)
            && (micId == ResourceConst.MicFocusRequest.MICFOCUS_REQUEST_CARPLAY_TELEPHONY)) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        mAudioResourceManager.checkMicReady();
                    }
                }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "checkMicReady Exception");
            }
            CarPlayStackCmdHandler.getInstance().callAudioFocusReqAfterBusy(
                    CpStackConst.STACK_AUDIO_MAIN_PHONE);
        }
    }

    /**
     *  This method is used to indicate audio request.
     *
     */
    public int audioResourceRequest(int audioType, int sampleRate, int vocoderSampleRate) {
        LogUtil.info(TAG, "receive audioResourceRequest audioType : " + audioType);

        if (audioType == CpStackConst.STACK_AUDIO_MAIN_MEDIA) {
            requestAudioFocusFromStack(CpStackConst.STACK_AUDIO_MAIN_MEDIA);
            LogUtil.info(TAG, "return available after media audio focus started");
        }

        if (audioType == CpStackConst.STACK_AUDIO_MAIN_ALERT) {
            requestAudioFocusFromStack(CpStackConst.STACK_AUDIO_MAIN_ALERT);
            LogUtil.info(TAG, "return available after alert audio focus started");
        }

        if (audioType == CpStackConst.STACK_AUDIO_MAIN_PHONE) {
            LogUtil.info(TAG, "retrun setup response to Stack busy");
            mCpAppStateManager.phoneAudioResourceRequest(sampleRate, vocoderSampleRate);
            //CACDF-64645 call available() for tel and facetime
            CarPlayStackCmdHandler.getInstance().callAvailableAfterBusy();
            return CpConst.CarPlayResourceStatus.CARPLAY_RESOURCE_STATUS_BUSY.ordinal();
        }

        if (audioType == CpStackConst.STACK_AUDIO_MAIN_SPEECHRECOG) {
            LogUtil.info(TAG, "receive siri audioResourceRequest return available directly");
            mCarPlayStack.rspAudioFocusReq(audioType, true);
        }
        if (audioType == CpStackConst.STACK_AUDIO_MAIN_DUCK || audioType == CpStackConst.STACK_AUDIO_MAIN_DEFAULT) {
            requestAudioFocusFromStack(CpStackConst.STACK_AUDIO_MAIN_DUCK);
            LogUtil.info(TAG, "receive duck audioResourceRequest return available directly");
        }

        if (audioType == CpStackConst.STACK_AUDIO_MAIN_DUCK) {
            requestAudioFocusFromStack(CpStackConst.STACK_AUDIO_MAIN_DUCK);
            LogUtil.info(TAG, "receive duck audioResourceRequest return available directly");
        }

        return CpConst.CarPlayResourceStatus.CARPLAY_RESOURCE_STATUS_AVAILABLE.ordinal();
    }

    /**
     * app state change notification.
     */
    public void appStateChanged(int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {
        mCpAppStateManager.appStateChanged(phoneEntity, tbtEntity, speechEntity, speechMode);
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        mCpStackNotifyManager.notification(notify, param1,
            param2, param3);
        mCpAppStateManager.notification(notify, param1,
                param2, param3);
    }

    /**
     * Navi guida video start.
     * the api will be called by CarPlayStack.
     */
    public void duckAudio(int durationMsec, int volumedB) {
        LogUtil.info(TAG, "duckAudio durationMsec = " + durationMsec
            + " volumedB = " + volumedB);
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    mAudioResourceManager.requestAudioFocus(CpStackConst.STACK_AUDIO_MAIN_DUCK);
                }
            }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "requestAudioFocus Exception");
        }

    }

    /**
     * Navi guida video stop.
     * the api will be called by CarPlayStack.
     */
    public void unduckAudio(int durationMsec) {
        LogUtil.info(TAG, "unduckAudio durationMsec = " + durationMsec);
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    mAudioResourceManager.releaseAudioFocus(CpStackConst.STACK_AUDIO_MAIN_DUCK);
                }
            }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "requestAudioFocus Exception");
        }
    }


    /**
     * This method is used to request Mic Focus when carplay app stop.
     */
    public void  requestMicFocus(int audioType) {
        mCpAppStateManager.requestMicFocus(audioType);
    }


    /**
     * This method is used to release Mic Focus when carplay app stop.
     */
    public void  releaseMicFocus(int audioType) {
        mCpAppStateManager.releaseMicFocus(audioType);
    }

    /**
     * When bt phone -> carplay phone, play cmd need be sent if audio last mode is carplay.
     *
     */
    public void setPlayReSendFlag() {
        mCpAppStateManager.setPlayReSendFlag();
    }

    /**
     * Check if Phone audio focus gained.
     */
    public void checkPhoneAudioFocusGained() {
        mCpAppStateManager.checkPhoneAudioFocusGained();
    }

    /**
     * request audio audio focus, this require from native audio layer.
     */
    public void requestAudioFocusFromStack(int type) {
        LogUtil.info(TAG, "requestAudioFocusFromStack DEBUG_FOR_TEST type: " + type);
        isReleaseMedia = false;
        int result = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();
        if (type == CpStackConst.STACK_AUDIO_MAIN_MEDIA) {
            if (mMainAudioFocusHold) {

                // Used for power off -> siri -> ask play music case.
                CpPowerOffManager.getInstance().siriPlayMusic();

                // used to audio state machine transfer.
                mAudioResourceManager.carplayAudioChanged();

                LogUtil.info(TAG, "requestAudioFocusFromStack main audio focus still hold");

                // CACDF-35442, need record last user mode.
                // for cp music playing -> cp disconnect -> cp connect -> cp music playing case.
                CarPlayLastUserMode.getInstance().carPlayMainAudioPlayed();

                mCpAppStateManager.musicFocusGained();
                result = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal();
            }
            // CACDF-29724 stop request media focus between two calls.
            else if (mCpAppStateManager.getPhoneCallActive()) {
                //do nothing
            } else  {
                result = mAudioResourceManager.requestAudioFocusDirectly(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA);

                if (result == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                    mMainAudioFocusHold = true;
                }

                // Used for power off -> siri -> ask play music case.
                CpPowerOffManager.getInstance().siriPlayMusic();

                // used to audio state machine transfer.
                mAudioResourceManager.carplayAudioChanged();
            }

        } else if (type == CpStackConst.STACK_AUDIO_MAIN_ALERT) {
            // notify alert started, for release audio focus when alert stop.
            if (mCpStackNotifyManager.alertAudioStart()) {
                // CACDF-29755 modify carplay tel no sound between two calls.
                if (mCpAppStateManager.getPhoneCallActive()) {
                    LogUtil.info(TAG, "The current state id tel ,so don't request alert audio focus");
                    //do nothing
                } else {
                    result = mAudioResourceManager.requestAudioFocusDirectly(CpStackConst.STACK_AUDIO_MAIN_ALERT);
                }
            } else {
            }

        } else if (type == CpStackConst.STACK_AUDIO_MAIN_DUCK) {
            mAudioResourceManager.requestAudioFocusDirectly(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK);
                result = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        } else if (type == CpStackConst.STACK_AUDIO_MAIN_DUCK || type == CpStackConst.STACK_AUDIO_MAIN_DEFAULT) {
            result = mAudioResourceManager.requestAudioFocusDirectly(
                ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK);
        }

        if (result == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal() && null != mCarPlayStack) {
            mCarPlayStack.rspAudioFocusReq(type, false);
        } else if (null != mCarPlayStack) {
            LogUtil.info(TAG, "requestAudioFocusFromStack DEBUG_FOR_TEST get focus type :" + type);
            if (type == CpStackConst.STACK_AUDIO_MAIN_DUCK) {
                mCarPlayStack.rspAudioFocusReq(CpStackConst.STACK_AUDIO_MAIN_DEFAULT, true);
            } else {
                mCarPlayStack.rspAudioFocusReq(type, true);
            }
        }
    }

    /**
     * //CACDF-135218.
     * release audio audio focus, this require from stack layer.
     */
    public void releaseAudioFocusFromStack() {
        // iPhone has tear down the cp media.
        isReleaseMedia = true;
        LogUtil.info(TAG, "CP_RELEASE_MUSIC  mMainAudioFocusHold : " + mMainAudioFocusHold);
        if ((mAudioEntity == CpStackConst.STACK_ENTITY_ACCESSORY) && mMainAudioFocusHold
                && (!mAudioResourceManager.isInBorrowUserState())) {
            LogUtil.info(TAG, "ResourceChanged before audio stop : mAudioEntity : " + mAudioEntity);
            mAudioResourceManager.releaseAudioFocus(CpStackConst
                .STACK_AUDIO_MAIN_MEDIA);
            mAudioEntity = CpStackConst.STACK_ENTITY_NONE;
            isReleaseMedia = false;
            LogUtil.info(TAG, "clean mAudioEntity and release media focus");
            mMainAudioFocusHold = false;
        }
    }

    /**
     * get main audio focus hold.
     */
    public boolean getMainAudioFocusHold() {
        LogUtil.info(TAG, "getMainAudioFocusHold " + mMainAudioFocusHold);
        return mMainAudioFocusHold;
    }

    /**
     * get CpAppStateManager instance.
     */
    public CpAppStateManager getCpAppStateManager() {
        return mCpAppStateManager;
    }

    /**
     * Called by CpAppStateManager when phone call start.
     */
    public void phoneCallStart() {
        mCpStackNotifyManager.phoneCallStart();
    }

    /**
     * isBTphoneCalling.
     */
    public void disableBluetooth() {
        mCpAppStateManager.disableBluetooth();
    }

    // CACDF-113248 Clear flage of isReleaseMedia in case did not receive mode
    // change when last connection disconnected
    public void clearFlageofReleaseMedia() {
        LogUtil.info(TAG, "clearFlageofReleaseMedia isReleaseMedia = " + isReleaseMedia);
        isReleaseMedia = false;
    }

}
