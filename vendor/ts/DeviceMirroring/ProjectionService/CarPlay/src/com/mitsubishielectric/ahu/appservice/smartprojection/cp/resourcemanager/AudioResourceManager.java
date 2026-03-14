/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AudioResourceManager.java
/// @brief    AudioResourceManager.
/// @details  AudioResourceManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;

import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
import android.util.Log;
import android.os.SystemProperties;

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;
import com.android.internal.util.IState;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayResourceStateChange;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStackCmdHandler;


/**
 * Audio ResourceManager module of CarPlay.
 */

public class AudioResourceManager {

    private static final String TAG = "CarPlay AudioResourceManager";

    private AudioStateMachine mStateMachine;

    private CarPlayManager mCarPlayManager;

    private static final int AUDIO_TYPE_UNKNOWN             = 0;
    private static final int AUDIO_TYPE_HU_NORMAL_PRIORITY  = 1;
    private static final int AUDIO_TYPE_HU_HIGH_PRIORITY    = 2;
    private static final int AUDIO_TYPE_HU_HIGHEST_PRIORITY = 3;
    private static final int AUDIO_TYPE_CARPLAY             = 4;


    private static final int HU_NORMAL_AUDIO_START     = 1;
    private static final int HU_HIGH_AUDIO_START       = 2;
    private static final int HU_HIGHEST_AUDIO_START    = 3;

    private static final int CP_TELPHONE_8K = 1;
    private static final int CP_TELPHONE = 2;
    private static final int CP_FACETIME = 3;
    private static final int CP_SIRI = 4;

    private static final int MUTE_STATE_OFF = 0;
    private static final int MUTE_STATE_ON  = 1;

    /**
     * case1: CarPlay audio start automatic, triggered by system.
     * like native vr end, then resume carplay audio.
     * case1: CarPlay audio start request, triggered by system.
     * like siri start when FM radio.
     */
    private static final int CARPLAY_AUDIO_START       = 4;
    /**
     * Received ResourceChanged event(to hu) from Apple.
     */
    private static final int AUDIO_CHANGED_TO_HU       = 5;
    /**
     * Received ResourceChanged event(to carplay) from Apple.
     */
    private static final int AUDIO_CHANGED_TO_CARPLAY  = 6;

    private static final int HU_HIGH_AUDIO_STOP       = 12;

    private static final int VEHICLE_POWER_MODE_OFF    = 13;

    public boolean mChangedByCarPlay;

    private boolean mCarPlayConnected;

    private boolean mIsTaStated = false;

    private ResourceConst.MicFocusRequest mCurrentMic
        = ResourceConst.MicFocusRequest.MICFOCUS_REQUEST_DEFAULT;

    private ResourceConst.AudioFocusRequest mCurrentMainAudio
        = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT;
    private ResourceConst.AudioFocusRequest mCurrentAlternateAudio
        = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT;

    public CpAudioFocusManager mAudioFocusManager;

    private CarPlayNaviFocusManager mCarPlayNaviFocusManager;

    private CarPlayNaviVrManager mCarPlayNaviVrManager;

    private int mTransferInStartInfo = CpConst.TRANSFER_TYPE_NONE;

    private CpConst.BorrowType mBorrowType = CpConst.BorrowType.BORROW_TYPE_NONE;

    /**
     * construct of the class.
     */
    public AudioResourceManager(CarPlayManager manager) {

        mCarPlayConnected = false;

        mChangedByCarPlay = false;
        mCarPlayManager = manager;

        mCarPlayNaviFocusManager = new CarPlayNaviFocusManager(this);
        mCarPlayNaviVrManager = new CarPlayNaviVrManager(this);

        mAudioFocusManager =  new CpAudioFocusManager(this);

        HandlerThread resourceManagerThread = new HandlerThread("AudioResourceManager");
        resourceManagerThread.start();
        mStateMachine = new AudioStateMachine(TAG, resourceManagerThread.getLooper());
        mStateMachine.start();

    }

    private class AudioStateMachine extends StateMachine {

        AudioStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mInCarPlay);
            addState(mWaitingAppleRsp);
            addState(mInTake);
            addState(mInBorrowUser);
            addState(mInBorrowNever);

            setInitialState(mIdleState);
        }

        private IdleState             mIdleState = new IdleState();
        private InCarPlay             mInCarPlay = new InCarPlay();
        private WaitingAppleRsp       mWaitingAppleRsp = new WaitingAppleRsp();
        private InTake                mInTake = new InTake();
        private InBorrowUser          mInBorrowUser = new InBorrowUser();
        private InBorrowNever         mInBorrowNever = new InBorrowNever();

        private IState mPreState;
        private Message mPreMessage;

        public CpConst.CarPlayEntity mAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;
        public int mPerAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE.ordinal();

        public int mAudioRequestType;

        private boolean mLastUserModeIsCarPlay = false;

        private IState mCurState = mIdleState;

        class IdleState extends State {
            private boolean isFirstChange = false;

            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
                isFirstChange = true;
            }

            @Override
            public boolean processMessage(Message message) {
                if (isFirstChange && (message.what == HU_NORMAL_AUDIO_START)) {
                    isFirstChange = false;
                    LogUtil.info(TAG, "Ignore the resumed change");
                    return HANDLED;
                }

                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when hu normal audio start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_NORMAL_AUDIO_START: {

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when hu high audio start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_HIGH_AUDIO_START: {

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when hu highest audio start.
                     * this is entry of the stateMachine, carplay may not connected now.
                     */
                    case HU_HIGHEST_AUDIO_START: {

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when carplay audio started, request by Apple.
                     * Entertainment(music) or Information(siri or phonecall).
                     */
                    case AUDIO_CHANGED_TO_CARPLAY: {
                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
            }
        }

        class InCarPlay extends State {
            @Override
            public void enter() {
                mCurState = mInCarPlay;
                LogUtil.info(TAG, "InCarPlay enter");

                // set CarPlay last user mode flag.
                mLastUserModeIsCarPlay = true;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when audio focus from carplay to hu normal by UserInitiated.
                     */
                    case HU_NORMAL_AUDIO_START: {

                        // take
                        // send take to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        // wait for modeChanged.
                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from carplay to hu high.
                     */
                    case HU_HIGH_AUDIO_START: {

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        // wait for modeChanged.
                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from carplay to hu highest.
                     */
                    case HU_HIGHEST_AUDIO_START: {

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        // wait for modeChanged.
                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from carplay back to hu.
                     * like information (siri or incall) end.
                     */
                    case AUDIO_CHANGED_TO_HU: {
                        // CACDF-35442, ignore for default mode changed(Accessory) after connected.
                        // find in 1215: if preState is borrow user,
                        // after cp connected, it will transfer to borrow user.
                        boolean isDefaultNotify = (boolean)message.obj;
                        if (isDefaultNotify) {
                            LogUtil.info(TAG, "InCarPlay AUDIO_CHANGED_TO_HU ignore default notify");
                            retVal = HANDLED;
                            break;
                        }

                        // back to last state.
                        transitionTo(mPreState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
            }
        }

        // unused.
        class WaitingAppleRsp extends State {
            @Override
            public void enter() {
                mCurState = mWaitingAppleRsp;
                LogUtil.info(TAG, "WaitingAppleRsp enter");

                // start a timer for fail safe.
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when audio focus from carplay to hu normal/high/highest.
                     */
                    case AUDIO_CHANGED_TO_HU: {

                        // reply onStopRequest rsp

                        if (mPreMessage.what == HU_NORMAL_AUDIO_START) {
                            transitionTo(mInTake);
                        } else if (mPreMessage.what == HU_HIGH_AUDIO_START) {
                            transitionTo(mInBorrowUser);
                        } else if (mPreMessage.what == HU_HIGHEST_AUDIO_START) {
                            transitionTo(mInBorrowNever);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu high/highest to carplay.
                     */
                    case AUDIO_CHANGED_TO_CARPLAY: {

                        // reply onStartRequest rsp

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreState = getCurState();
            }
        }

        class InTake extends State {
            @Override
            public void enter() {
                mCurState = mInTake;
                LogUtil.info(TAG, "InTake enter");

                // clear CarPlay last user mode flag.
                mLastUserModeIsCarPlay = false;

                CarPlayLastUserMode.getInstance()
                    .clearLastUserMode(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when audio focus from hu normal to hu high.
                     */
                    case HU_HIGH_AUDIO_START: {

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu normal to hu highest.
                     */
                    case HU_HIGHEST_AUDIO_START: {

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu normal to carplay triggered by Apple.
                     * carplay music, siri or incall coming.
                     */
                    case AUDIO_CHANGED_TO_CARPLAY: {

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
            }
        }

        class InBorrowUser extends State {
            private boolean isFirstChange = false;
            private boolean isCarPlayConnected = false;

            @Override
            public void enter() {
                mCurState = mInBorrowUser;
                LogUtil.info(TAG, "InBorrowUser enter");
                isFirstChange = true;
                isCarPlayConnected = mCarPlayConnected;
            }

            @Override
            public boolean processMessage(Message message) {
                if (isFirstChange && (message.what == HU_NORMAL_AUDIO_START)) {
                    isFirstChange = false;
                    LogUtil.info(TAG, "Ignore the resumed change");
                    return HANDLED;
                }
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when audio focus from hu high to hu normal.
                     */
                    case HU_NORMAL_AUDIO_START: {

                        // borrow user -> unborrow
                        // send unborrow to apple
                        if (mStateMachine.getPreState() == mStateMachine.mInTake) {
                            // unborrow
                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        } else {
                            acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);
                        }
                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu high to hu highest.
                     */
                    case HU_HIGHEST_AUDIO_START: {

                        // borrow never
                        // send borrow never to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER);

                        transitionTo(mInBorrowNever);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when screen focus from hu highest stop.
                     */
                    case HU_HIGH_AUDIO_STOP: {
                        LogUtil.info(TAG, "PreState:" + getPreState().getName());
                        int lastUserModeState = CarPlayLastUserMode.getInstance()
                            .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);
                        boolean isFirstConnCp = CarPlayLastUserMode.getInstance()
                            .checkIsFirstConnCp();

                        // For TomTom Vr special case.
                        // FM Playing -> TomTom Vr Started -> Cp Connect -> TomTom Vr Stopped.
                        // Exclude first connect.
                        // Send Take.
                        if ((lastUserModeState
                            != CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED)
                            && !isFirstConnCp && !isCarPlayConnected) {
                            LogUtil.info(TAG, "Last Mode not Cp And not first cp"
                                + " and connected in the state");

                            acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                            transitionTo(mPreState);
                            retVal = HANDLED;
                            break;
                        }

                        // borrow never -> unborrow
                        // send unborrow to apple
                        if (mStateMachine.mAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                            releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        } else {
                            retVal = HANDLED;
                            break;
                        }

                        // CACDF-35419 incorretly set audio last user mode for first connect cp.
                        // cp connect during HU borrow user state.
                        // Play cmd may need send after HU borrow user state ended.
                        if (((lastUserModeState
                            == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED) || isFirstConnCp)
                            && !isCarPlayConnected) {
                            LogUtil.info(TAG, "Last User Mode is CarPlay Or It is first connect cp"
                                + " and be connected in InBorrowUser, issue play");
                            audioPlay();
                        }

                        transitionTo(mPreState);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu high to carplay.
                     * case1: apple request audio focus actively.
                     * case2: hu system resume carplay playback.
                     */
                    case AUDIO_CHANGED_TO_CARPLAY: {

                        // transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when vehicle power mode change to ign off.
                     */
                    case VEHICLE_POWER_MODE_OFF: {
                        LogUtil.info(TAG, "InBorrowUser VEHICLE_POWER_MODE_OFF");
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu high to carplay.
                     * focus changed by system, resume carplay playback.
                     */
                    case CARPLAY_AUDIO_START: {

                        // For case1: borrow user -> unborrow.
                        // send unborrow to apple.
                        // releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreMessage = getCurrentMessage();
                mPreState = getCurState();
                mIsTaStated = false;
            }
        }

        class InBorrowNever extends State {
            @Override
            public void enter() {
                mCurState = mInBorrowNever;
                LogUtil.info(TAG, "InBorrowNever enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    /**
                     * The case is when audio focus from hu highest to hu normal.
                     */
                    case HU_NORMAL_AUDIO_START: {

                        // borrow never -> unborrow
                        // send unborrow to apple
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                        transitionTo(mInTake);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu highest to hu high.
                     */
                    case HU_HIGH_AUDIO_START: {

                        // borrow never -> unborrow
                        // send unborrow to apple
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

                        // borrow user
                        // send borrow user to apple
                        acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_BORROW,
                            CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                        transitionTo(mInBorrowUser);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu highest to carplay.
                     * case1: apple request audio focus actively.
                     * case2: hu system resume carplay playback.
                     */
                    case AUDIO_CHANGED_TO_CARPLAY: {

                        transitionTo(mInCarPlay);
                        retVal = HANDLED;
                        break;
                    }
                    /**
                     * The case is when audio focus from hu highest to carplay.
                     * focus changed by system, resume carplay playback.
                     */
                    case CARPLAY_AUDIO_START: {

                        // borrow never -> unborrow
                        // send unborrow to apple
                        releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }

            @Override
            public void exit() {
                mPreState = getCurState();
            }
        }

        public void acquireResource(CpConst.CarPlayTransfer transfer,
            CpConst.CarPlayConstraint constraint) {

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "acquireResource carplay not connected");
                return;
            }

            LogUtil.info(TAG, "acquireResource transfer:" + transfer.ordinal()
                + " constraint:" + constraint.ordinal());

            CarPlayResourceStateChange stateChange = new CarPlayResourceStateChange();
            stateChange.transferPriority = CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER;

            if (transfer == CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE) {
                // HU request audio focus from CarPlay to HU normal audio, like fm.
                stateChange.takeConstraint = constraint;
                stateChange.borrowOrUnborrowConstraint =
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME;
                stateChange.borrowType = CpConst.BorrowType.BORROW_TYPE_NONE;
            } else {
                // HU request audio focus from CarPlay to HU high/highest audio, like vr/backcamera.
                stateChange.takeConstraint = CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID;
                stateChange.borrowOrUnborrowConstraint = constraint;
                stateChange.borrowType = mBorrowType;
            }

            CarPlayStackCmdHandler.getInstance().acquireResource(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO.ordinal(),
                transfer, stateChange);
        }

        public void releaseResource(CpConst.CarPlayTransfer transfer) {

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "releaseResource carplay not connected");
                return;
            }

            LogUtil.info(TAG, "releaseResource transfer:" + transfer.ordinal());

            CarPlayStackCmdHandler.getInstance().releaseResource(
                CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO.ordinal(),
                transfer.ordinal(), mBorrowType.ordinal());
        }

        public void audioPlay() {
            LogUtil.info(TAG, "audioPlay");

            if (!mCarPlayConnected) {
                LogUtil.info(TAG, "releaseResource carplay not connected");
                return;
            }

            CarPlayStackCmdHandler.getInstance()
                .audioPlayControl(CpStackConst.STACK_HARDKEY_PLAY, true);
            CarPlayStackCmdHandler.getInstance()
                .audioPlayControl(CpStackConst.STACK_HARDKEY_PLAY, false);
        }

        public IState getPreState() {
            return mPreState;
        }

        public boolean getLastUserModeIsCarPlay() {
            return mLastUserModeIsCarPlay;
        }

        public IState getCurState() {
            return mCurState;
        }

    }

    private void normalAudioChanged() {

        LogUtil.info(TAG, "normalAudioChanged curState:"
            + mStateMachine.getCurState().getName());

        /**
        * take.
        */
        if (mStateMachine.mInTake != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(HU_NORMAL_AUDIO_START);
        }

        mAudioFocusManager.clearMainAudioFocus();
    }

    private void highAudioChanged() {

        LogUtil.info(TAG, "highAudioChanged cur:" + mStateMachine.getCurState());

        /**
        * borrow user.
        */
        if (mStateMachine.mInBorrowUser != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(HU_HIGH_AUDIO_START);
        }
    }

    private void borrowIdChanged(int audioId) {
        LogUtil.info(TAG, "borrowIdChanged audioId=" + audioId);
        if (audioId == ResourceConst.AudioId.PROJECTION_ALEXA_INCOMING_RINGTONE.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_ALEXA_CALL.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_ALEXA_OUTGOING_TONE.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_3RD_TEL_GAIN.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_3RD_TEL_TRANSIENT.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_3RD_TEL_MAYDUCK.ordinal()
                || audioId == ResourceConst.AudioId.PROJECTION_ALEXA_VR.ordinal()) {
            mBorrowType = CpConst.BorrowType.BORROW_TYPE_3RD_APP;
        } else {
            mBorrowType = CpConst.BorrowType.BORROW_TYPE_NONE;
        }
    }

    private void highestAudioChanged() {

        LogUtil.info(TAG, "highestAudioChanged cur:" + mStateMachine.getCurState());

        /**
         * borrow never.
         */
        if (mStateMachine.mInBorrowNever != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(HU_HIGHEST_AUDIO_START);
        }
    }

    /**
     * the func will be called when play music.
     */
    public void carplayAudioChanged() {
        if (mStateMachine.mInCarPlay != mStateMachine.getCurState()) {
            mStateMachine.sendMessage(CARPLAY_AUDIO_START);
        }
    }

    public void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        mAudioFocusManager.cpAudioFocusGained(causeAudioId);
    }

    /**
     * When audio focus change in AudioModeManager, this api need be called.
     * The focus change need get permission from Apple.
     * the api will be called by Common Resource Manager.
     *
     * @param audioId is audio type
     */
    public void audioFocusChangedTo(ResourceConst.AudioId causeAudioId,
        ResourceConst.AudioFocusNotify focusChange) {

        LogUtil.info(TAG,"audioFocusChangedTo causeAudioId = " + causeAudioId
            + " focusChange =" + focusChange + "causeAudioId.ordinal()=" + causeAudioId.ordinal());

        // CACAQ-9810.
        // HU audio focus may changed to AAP/CL media during cp music playing in new design.
        // So, add process for aap/cl media.
        if ((causeAudioId == ResourceConst.AudioId.NATIVE_MEDIA)
            || (causeAudioId == ResourceConst.AudioId.PROJECTION_AAP_MEDIA)
            || (causeAudioId == ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA)) {
            normalAudioChanged();
            LogUtil.info(TAG,"media send take: causeAudioId =" + causeAudioId);
        } else if (causeAudioId.ordinal() >= ResourceConst.AudioId.PROJECTION_3RD_ENT_TRANSIENT.ordinal()
                && causeAudioId.ordinal() <= ResourceConst.AudioId.PROJECTION_ALEXA_OUTGOING_TONE.ordinal()) {
            LogUtil.info(TAG,"audioFocusChangedTo causeAudioId.ordinal() = " + causeAudioId.ordinal());
            if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN) {
                LogUtil.info(TAG,"audioFocusChangedTo send borrow when high priority");
                // temp media gain, send borrow/user to iPhone.
                // TODO: the borrowid may be changed later, it will not influence the features.
                borrowIdChanged(causeAudioId.ordinal());
                highAudioChanged();
            } else {
                LogUtil.info(TAG,"audioFocusChangedTo send unborrow when high priority");
                // temp media lost, send unborrow to iPhone.
                mStateMachine.sendMessage(HU_HIGH_AUDIO_STOP);
            }
        } else if (causeAudioId == ResourceConst.AudioId.NATIVE_INFO_AUDIO) {
            mBorrowType = CpConst.BorrowType.BORROW_TYPE_AUDIO_OFF;
            if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN) {
                mIsTaStated = true;
                highAudioChanged();
            } else {
                mIsTaStated = false;
                mStateMachine.sendMessage(HU_HIGH_AUDIO_STOP);
            }

        } else if (causeAudioId == ResourceConst.AudioId.NATIVE_INTERRUPT) {

            // highestAudioChanged();

        } else if (causeAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {

            // CACDF-28395.
            if ((focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS)
                || (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS_TRANSIENT)) {
                LogUtil.info(TAG, "do not process loss event");
                return;
            }

            // CACDF-82836
            // avoid carplay media audio change to let audio statemachine enter incarplay before ta end.
            // then process ta audio change request, we will send unborrow when ta end.
            if (mIsTaStated) {
                LogUtil.info(TAG, "do not process carplay media when Ta started.");
                return;
            }
            carplayAudioChanged();
        } else if ((causeAudioId == ResourceConst.AudioId.NATIVE_TOMTOM_VR
            || causeAudioId == ResourceConst.AudioId.NATIVE_ALEXA_VR)
            && (mCarPlayNaviVrManager.checkIsHasNativeVr())) {
            if (causeAudioId == ResourceConst.AudioId.NATIVE_ALEXA_VR) {
                mBorrowType = CpConst.BorrowType.BORROW_TYPE_3RD_APP;
            } else {
                mBorrowType = CpConst.BorrowType.BORROW_TYPE_NATIVE_VR;
            }
            if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN) {
                mCarPlayNaviVrManager.notifyNativeVrStatus(true, causeAudioId);
                highAudioChanged();
            } else if (focusChange == ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS) {
                mStateMachine.sendMessage(HU_HIGH_AUDIO_STOP);
                mCarPlayNaviVrManager.notifyNativeVrStatus(false, causeAudioId);
            }
        } else {
            LogUtil.info(TAG, "do nothing now!");
        }
    }

    /**
     * CACDF-35442, ignore for first(default) mode changed(Accessory) after connected.
     * clear local status when cp connection starting.
     */
    public void clearLocalStatus() {
        LogUtil.info(TAG, "clearLocalStatus");

        mStateMachine.mAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE;
    }

    /**
     * CACDF-34754, last audio source is in CarPlay, clear local record.
     */
    public void initLocalLastAudioSource(ResourceConst.AudioId audioId, boolean isForConnect) {
        LogUtil.info(TAG, "initLocalLastAudioSource audioId = " + audioId
            + " isForConnect = " + isForConnect);
        if ((audioId == ResourceConst.AudioId.NATIVE_MEDIA) && isForConnect) {
            mAudioFocusManager.clearMainAudioFocus();
        }
    }

    /**
     * When received modeChanged event from Apple device.
     * the api will be called by CarPlayStack.
     */
    public void audioResourceChanged(int audioEntity, int perAudioEntity) {

        LogUtil.info(TAG, "audioResourceChanged"
            + " entity:" + audioEntity
            + " curState:" + mStateMachine.getCurState().getName()
            + " curEntity:" + mStateMachine.mAudioEntity.ordinal());

        LogUtil.info(TAG, "audioResourceChanged"
            + " perAudioEntity:" + perAudioEntity
            + " mStateMachine.mPerAudioEntity:" + mStateMachine.mPerAudioEntity);
        mStateMachine.mPerAudioEntity = perAudioEntity;
        if (audioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY.ordinal()) {

            CpPowerOffManager.getInstance().carPlayAudioResourceChanged(
                CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY);

            if (mStateMachine.mAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY) {
                LogUtil.info(TAG, "ignore overlap");
                return;
            }

            mAudioFocusManager.audioResourceChanged(audioEntity);

            // CACDF-35442, ignore for first(default) mode changed(Accessory) after connected.
            boolean isDefaultNotify = false;
            if (mStateMachine.mAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_NONE) {
                isDefaultNotify = true;
            } else if (mStateMachine.mAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER
                && perAudioEntity != CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()
                && mCurrentMainAudio == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT) {
                mAudioFocusManager.alertAudioStop();
            }
            mStateMachine.sendMessage(AUDIO_CHANGED_TO_HU, isDefaultNotify);

            mStateMachine.mAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY;

        } else if (audioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER.ordinal()) {

            if (mStateMachine.mAudioEntity == CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER) {
                LogUtil.info(TAG, "ignore overlap");
                return;
            }

            mAudioFocusManager.audioResourceChanged(audioEntity);

            mStateMachine.sendMessage(AUDIO_CHANGED_TO_CARPLAY);

            mStateMachine.mAudioEntity = CpConst.CarPlayEntity.CARPLAY_ENTITY_CONTROLLER;
        } else {
            mAudioFocusManager.audioResourceChanged(audioEntity);
        }
        LogUtil.info(TAG, "mStateMachine.mAudioEntity: " + mStateMachine.mAudioEntity);
    }

    /**
     * The power status event is received from IMS.
     */
    public void powerStatusChangedTo(ResourceConst.PowerStatus powerStatus) {
        LogUtil.info(TAG, "powerStatusChangedTo powerStatus = " + powerStatus);

        mBorrowType = CpConst.BorrowType.BORROW_TYPE_STANDBY;

        if (powerStatus == ResourceConst.PowerStatus.STATUS_OFF) {
            mStateMachine.sendMessage(HU_HIGH_AUDIO_START);
        } else if (powerStatus == ResourceConst.PowerStatus.STATUS_ON) {
            mStateMachine.sendMessage(HU_HIGH_AUDIO_STOP);
        }
    }

    /**
     * The Mute status event is received.
     */
    public void entertainmentMuteStateChangedTo(int state) {
        LogUtil.info(TAG, "entertainmentMuteStateChangedTo state = " + state
                + ",Power state:" + CpPowerOffManager.getInstance().isRealPowerOff());
        if (!CpPowerOffManager.getInstance().isRealPowerOff()) {
            mBorrowType = CpConst.BorrowType.BORROW_TYPE_STANDBY;
            if (state == MUTE_STATE_OFF) {
                mStateMachine.sendMessage(HU_HIGH_AUDIO_STOP);
            }
        }
    }

    /**
     * Notify vehicle power mode to cp module.
     * @param ignoff current is ignoff or not.
     */
    public void vehiclePowerModeChangedTo(boolean ignoff) {
        LogUtil.info(TAG, "vehiclePowerModeChangedTo powerMode = " + ignoff);

        if (ignoff) {
            mIsTaStated = false;
            mStateMachine.sendMessage(VEHICLE_POWER_MODE_OFF);
        }
    }

    public void requestMicFocus(ResourceConst.MicFocusRequest micId) {
        mCurrentMic = micId;
        mCarPlayManager.requestMicFocus(micId);
    }

    public void requestMicFocus(ResourceConst.MicFocusRequest micId , int phoneType) {
        mCurrentMic = micId;
        mCarPlayManager.requestMicFocus(micId , phoneType);
        LogUtil.info(TAG,"requestMicFocus phoneType : " + phoneType);
    }

    /**
     * The event received from CarPlayResourceManager when disconnect cp.
     * Using for audio resource manager.
     */
    public void releaseCurrentMic() {
        LogUtil.info(TAG,"releaseCurrentMic mCurrentMic : " + mCurrentMic);
        if (mCurrentMic == ResourceConst.MicFocusRequest
            .MICFOCUS_REQUEST_CARPLAY_SPEECHRECOGNITION) {

            requestMicFocus(ResourceConst.MicFocusRequest
                .MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION);

        } else if (mCurrentMic == ResourceConst.MicFocusRequest
            .MICFOCUS_REQUEST_CARPLAY_TELEPHONY) {

            // when release telephony, the second parameter not used.
            // so set to 0;
            requestMicFocus(ResourceConst.MicFocusRequest
                .MICFOCUS_RELEASE_CARPLAY_TELEPHONY, 0);

        } else if (mCurrentMic == ResourceConst.MicFocusRequest
            .MICFOCUS_REQUEST_CARPLAY_FACETIME) {

            requestMicFocus(ResourceConst.MicFocusRequest
                .MICFOCUS_RELEASE_CARPLAY_FACETIME);

        }
        mCurrentMic = ResourceConst.MicFocusRequest.MICFOCUS_REQUEST_DEFAULT;
    }

    /**
     * The event received from CarPlayResourceManager when disconnect cp.
     * Using for audio resource manager.
     */
    public void releaseCurrentAudio() {
        LogUtil.info(TAG,"releaseCurrentAudio mCurrentMainAudio : "
            + mCurrentMainAudio + " ,mCurrentAlternateAudio: " + mCurrentAlternateAudio);

        // CACDF-31011.
        // Modify for degrade, audio type should be transfer to relesase type before judge.
        ResourceConst.AudioFocusRequest audioRelease =
            carPlayReleaseCurrentAudioTypeTransfer(mCurrentMainAudio);

        if (audioRelease != ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT) {
            mCarPlayManager.releaseAudioFocus(audioRelease);
        }
        ResourceConst.AudioFocusRequest alternateAudioRelease =
            carPlayReleaseCurrentAudioTypeTransfer(mCurrentAlternateAudio);
        if (alternateAudioRelease != ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT) {
            mCarPlayManager.releaseAudioFocus(alternateAudioRelease);
        }
        mCurrentAlternateAudio = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT;
        mCurrentMainAudio = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT;
    }

    private ResourceConst.AudioFocusRequest
            carPlayReleaseCurrentAudioTypeTransfer(ResourceConst.AudioFocusRequest audioRelease) {
        if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_NB) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_NB_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_FACETIME) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_FACETIME_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK_RELEASE;
        } else if (audioRelease == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK_RELEASE;
        }
        return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT;
    }

    /**
     * app state change notification.
     */
    public void appStateChanged(int phoneEntity,
            int tbtEntity, int speechEntity, int speechMode) {
        mAudioFocusManager.appStateChanged(phoneEntity, tbtEntity, speechEntity, speechMode);
    }

    /**
     * request current phone type audio focus.
     */
    public int requestTelAudioFocus(ResourceConst.AudioFocusRequest audioRequest) {
        int result = mCarPlayManager.requestAudioFocus(audioRequest);
        mCurrentMainAudio = audioRequest;
        return result;
    }

    /**
     * request current phone type audio focus.
     */
    public int requestAudioFocusDirectly(int audioRequest) {
        ResourceConst.AudioFocusRequest audioType =
            carPlayAudioTypeTransfer(audioRequest);
        mCurrentMainAudio = audioType;
        LogUtil.info(TAG, "requestAudioFocusDirectly"
            + " audio type = " + audioType);

        int result = mCarPlayManager.requestAudioFocus(audioType);
        return result;
    }

    /**
     * request current phone type audio focus.
     */
    public int requestAudioFocusDirectly(ResourceConst.AudioFocusRequest audioRequest) {
        int result = mCarPlayManager.requestAudioFocus(audioRequest);
        if (audioRequest != ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA) {
            mCurrentAlternateAudio = audioRequest;
        }
        if (audioRequest == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA) {
            CarPlayLastUserMode.getInstance().carPlayMainAudioPlayed();
        }
        return result;
    }

    /**
     * request current siri type audio focus.
     */
    public int requestSiriAudioFocusDirectly() {
        mCarPlayManager.requestAudioFocus(
            ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION);
        mCurrentMainAudio = ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION;
        return 0;
    }

    /**
     * general notification.
     */
    public void notification(int notify, int param1, int param2, int param3) {
        mAudioFocusManager.notification(notify, param1,
            param2, param3);
        LogUtil.info(TAG, "notification: notify:" + notify
            + " param1:" + param1
            + " param2:" + param2
            + " param3:" + param3);
        if (notify == CpStackConst.STACK_EVENT_NOTIFIY_AUDIO_ALT_STARTED) {
            // requestAudioFocus(CpStackConst.STACK_AUDIO_MAIN_DUCK);
        } else if (notify == CpStackConst.STACK_EVENT_NOTIFIY_AUDIO_ALT_STOPPED) {
            releaseAudioFocus(CpStackConst.STACK_AUDIO_MAIN_DUCK);
        } else if (notify == CpStackConst.STACK_EVENT_NOTIFIY_AUDIO_MAIN_STOPPED) {
            //CACDF-135218.
            //release audio focus when voicemail ends.
            if (param1 == CpStackConst.STACK_AUDIO_MAIN_MEDIA) {
                mAudioFocusManager.releaseAudioFocusFromStack();
            }
            LogUtil.info(TAG, "notification: mCurrentMainAudio:" + mCurrentMainAudio
                + " mStateMachine.mPerAudioEntity:" + mStateMachine.mPerAudioEntity);
            if (mCurrentMainAudio == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT
                && mStateMachine.mPerAudioEntity != CpConst.CarPlayEntity.CARPLAY_ENTITY_ACCESSORY.ordinal()) {
                mAudioFocusManager.alertAudioStop();
            }
        }
    }

    private ResourceConst.AudioFocusRequest carPlayAudioTypeTransfer(int audioType) {
        if (audioType == CpStackConst.STACK_AUDIO_MAIN_MEDIA) {
            CarPlayLastUserMode.getInstance().carPlayMainAudioPlayed();

            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA;
        } else if ((audioType == CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING)
            || (audioType == CpStackConst.STACK_AUDIO_MAIN_SIRI_RECOGNIZING)) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_ALERT) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_DUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_UNDUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK;
        }

        return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA;
    }

    private ResourceConst.AudioFocusRequest carPlayReleaseAudioTypeTransfer(int audioType) {
        if ((audioType == CpStackConst.STACK_AUDIO_MAIN_SIRI_SPEAKING)
            || (audioType == CpStackConst.STACK_AUDIO_MAIN_SIRI_RECOGNIZING)) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION_RELEASE;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_ALERT) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT_RELEASE;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_DUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK_RELEASE;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_UNDUCK) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK_RELEASE;
        } else if (audioType == CpStackConst.STACK_AUDIO_MAIN_MEDIA) {
            return ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA_RELEASE;
        }

        return ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_RELEASE;
    }


    /**
     * When received requesting resource from Apple device.
     * the api will be called by AudioFocusManager.
     */
    public int requestAudioFocus(int audioType) {
        try {
            new Thread(new Runnable() {
                    @Override
                    public void run() {
                        if (audioType != CpStackConst.STACK_AUDIO_MAIN_PHONE) {
                            ResourceConst.AudioFocusRequest audioRequest =
                                carPlayAudioTypeTransfer(audioType);
                            LogUtil.info(TAG, "requestAudioFocus"
                                + " iphone audio type = " + audioType
                                + " conversion to  audio type = " + audioRequest);
                            int res = mCarPlayManager.requestAudioFocus(audioRequest);
                            if (audioRequest == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK
                                || audioRequest == ResourceConst
                                .AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK) {
                                mCurrentAlternateAudio = audioRequest;
                            } else {
                                mCurrentMainAudio = audioRequest;
                            }
                            if (res == ResourceConst.AudioFocusReqResult
                                .AUDIOFOCUS_REQUEST_GRANTED.ordinal()) {
                            LogUtil.info(TAG, "request audio focus successfully");
                            } else {
                                LogUtil.info(TAG, "request audio focus failed");
                            }
                            mAudioFocusManager.audioFocusGained(res);
                        } else {
                            mAudioFocusManager.audioFocusGained(0);
                        }
                    }
                }).start();
        } catch (Exception ex) {
            LogUtil.info(TAG, "requestAudioFocus Exception");
        }
        LogUtil.info(TAG,"requestAudioFocus----------------------");
        return 0;
    }

    /**
     * When received resource release event from Apple device.
     * the api will be called by AudioFocusManager.
     */
    public int releaseAudioFocus(int audioType) {
        if (audioType != CpStackConst.STACK_AUDIO_MAIN_PHONE) {
            try {
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        ResourceConst.AudioFocusRequest audioRelease =
                            carPlayReleaseAudioTypeTransfer(audioType);
                        if (audioRelease == ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK_RELEASE
                            || audioRelease == ResourceConst.AudioFocusRequest
                            .AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK_RELEASE) {
                            mCurrentAlternateAudio = audioRelease;
                        } else if (audioRelease == ResourceConst
                            .AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT) {
                            LogUtil.info(TAG, "releaseAudioFocus AUDIOFOCUS_CARPLAY_DEFAULT");
                        } else {
                            mCurrentMainAudio = audioRelease;
                        }
                        LogUtil.info(TAG, "releaseAudioFocus"
                            + " iphone audio type = " + audioType
                            + " conversion to release audio type = " + audioRelease);
                            mCarPlayManager.releaseAudioFocus(audioRelease);
                        }
                    }).start();
            } catch (Exception ex) {
                LogUtil.info(TAG, "releaseAudioFocus Exception");
            }
        }
        LogUtil.info(TAG,"releaseAudioFocus----------------------");
        return 0;
    }

    /**
     * When received requesting resource from Apple device.
     * the api will be called by CarPlayStack.
     */
    public int audioResourceRequest(int requestType, int sampleRate, int vocoderSampleRate) {

        mStateMachine.mAudioRequestType = requestType;

        return mAudioFocusManager.audioResourceRequest(requestType, sampleRate, vocoderSampleRate);
    }

    public void playAudio() {
        mCarPlayManager.play();
    }

    /**
     * Navi guida video start.
     * the api will be called by CarPlayStack.
     */
    public void duckAudio(int durationMsec, int volumedB) {
        mAudioFocusManager.duckAudio(durationMsec, volumedB);
    }

    /**
     * Navi guida video stop.
     * the api will be called by CarPlayStack.
     */
    public void unduckAudio(int durationMsec) {
        mAudioFocusManager.unduckAudio(durationMsec);
    }

    /**
     * Record transfer type of startInfo.
     *
     * @param transfer int transfer type.
     */
    public void recordStartInfo(int transfer) {
        LogUtil.info(TAG, "audio: recordStartInfo transfer = " + transfer);
        mTransferInStartInfo = transfer;
    }

    /**
     * Get current resource state when ending carplay session connect.
     */
    public CpConst.ResourceStatus getCurResourceState() {
        LogUtil.info(TAG, "audio: getCurResourceState");
        if (mStateMachine.getCurState() != null) {
            LogUtil.info(TAG, " curState:" + mStateMachine.getCurrentState().getName());
        }

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {
            return CpConst.ResourceStatus.RESOURCE_IN_BORROW_USER;
        } else {

            // CACDF-35419 incorretly set audio last user mode for first connect cp.
            // the api is used to bt phone -> cp phone switching case.
            // the api is called before starting cp session to get current state.
            // after phone ended, deciding to send play according to the current state.
            boolean isFirstConnCp = CarPlayLastUserMode.getInstance().checkIsFirstConnCp();

            int lastUserModeState = CarPlayLastUserMode.getInstance()
                .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);
            if ((lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED)
                || isFirstConnCp) {
                LogUtil.info(TAG, "Last User Mode is CarPlay Or is first connect cp");
                return CpConst.ResourceStatus.RESOURCE_IN_NICE_TO_HAVE;
            }
        }

        return CpConst.ResourceStatus.RESOURCE_IN_TAKE;
    }

    /**
     * When bt phone -> carplay phone, play cmd need be sent if audio last mode is carplay.
     *
     */
    public void setPlayReSendFlag() {
        mAudioFocusManager.setPlayReSendFlag();
    }

    /**
     * Get last resource state when starting carplay session connect.
     * or anytime during one carplay session.
     */
    public CarPlayStartInfo getLastResourceState() {

        LogUtil.info(TAG, "audio: getLastResourceState");
        if (mStateMachine.getCurState() != null) {
            LogUtil.info(TAG, " curState:" + mStateMachine.getCurState().getName());
        }
        if (mStateMachine.getPreState() != null) {
            LogUtil.info(TAG, " PreState:" + mStateMachine.getPreState().getName());
        }

        CarPlayStartInfo outStartInfo = new CarPlayStartInfo();

        int lastUserModeState = CarPlayLastUserMode.getInstance()
            .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {

            // Apple can borrow reasource.
            outStartInfo.mainAudioTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_BORROW.ordinal();
            outStartInfo.mainAudioTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
            outStartInfo.mainAudioTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID.ordinal();
            outStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_BORROW_USER);

            return outStartInfo;
        } else if (mStateMachine.getCurState() == mStateMachine.mInBorrowNever) {

            // Apple can borrow reasource never.
            outStartInfo.mainAudioTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_BORROW.ordinal();
            outStartInfo.mainAudioTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
            outStartInfo.mainAudioTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_INVALID.ordinal();
            outStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_NEVER.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_BORROW_NEVER);

            return outStartInfo;
        }

        if (CarPlayLastUserMode.LAST_USER_MODE_STATE_DISABLED
            == lastUserModeState) {
            LogUtil.info(TAG, " decide to donot launch carplay audio.");
            outStartInfo.mainAudioTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal();

            outStartInfo.mainAudioTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
            outStartInfo.mainAudioTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal();

            // Apple can borrow reasource anytime.
            outStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_TAKE);

            return outStartInfo;
        }

        if (mStateMachine.getCurState() == mStateMachine.mInTake) {
            outStartInfo.mainAudioTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal();

            outStartInfo.mainAudioTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_USER.ordinal();
            outStartInfo.mainAudioTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER.ordinal();

            // Apple can borrow reasource anytime.
            outStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_TAKE);
        }

        if (CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED
            == lastUserModeState) {
            LogUtil.info(TAG, " decide to launch carplay audio.");
            outStartInfo.mainAudioTransfer = CpConst.CarPlayTransfer
                .CARPLAY_TRANSFER_TAKE.ordinal();

            outStartInfo.mainAudioTransferInfo.transferPriorityValue =
                CpConst.CarPlayPriority.CARPLAY_PRIORITY_NICETOHAVE.ordinal();
            outStartInfo.mainAudioTransferInfo.takeConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();
            outStartInfo.mainAudioTransferInfo.borrowOrUnborrowConstraintValue =
                CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_ANYTIME.ordinal();

            recordStartInfo(CpConst.TRANSFER_TYPE_NICE_TO_HAVE);
        }

        return outStartInfo;

    }

    /**
     * Get current Borrow Type.
     */
    public int getCurrrentBorrowType() {
        return mBorrowType.ordinal();
    }

    private int audioTypeToPriority(int audioId) {
        return AUDIO_TYPE_HU_NORMAL_PRIORITY;
    }

    public void onSessionEstablished(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionEstablished, mTransferInStartInfo = " + mTransferInStartInfo
            + " currentState = " + mStateMachine.getCurState().getName());

        mCarPlayConnected = true;

        if ((mTransferInStartInfo == CpConst.TRANSFER_TYPE_BORROW_USER)
            && (mStateMachine.getCurState() != mStateMachine.mInBorrowUser)) {
            boolean isFirstConnCp = CarPlayLastUserMode.getInstance().checkIsFirstConnCp();

            int lastUserModeState = CarPlayLastUserMode.getInstance()
                .getLastUserModeState(CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO);

            // For TomTom Vr special case.
            // FM Playing -> TomTom Vr Started -> Cp Connect Started -> TomTom Vr Stopped -> Cp Connected.
            // Exclude first connect.
            // Send Take After Cp Connected.
            if ((lastUserModeState != CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED)
                && !isFirstConnCp) {
                LogUtil.info(TAG, "Last Mode not Cp And not first, send TAKE");

                mStateMachine.acquireResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_TAKE,
                    CpConst.CarPlayConstraint.CARPLAY_CONSTRAINT_USER);

                return;
            }

            mStateMachine.releaseResource(CpConst.CarPlayTransfer.CARPLAY_TRANSFER_UNBORROW);

            // CACDF-35419 incorretly set audio last user mode for first connect cp.
            // HU audio state may changed between cp connect starting and cp connected.
            // Play cmd may need send if current state is not borrow user
            // (is borrow user when connect starting).
            if ((lastUserModeState == CarPlayLastUserMode.LAST_USER_MODE_STATE_ENABLED)
                || isFirstConnCp) {
                LogUtil.info(TAG, "Last User Mode is CarPlay Or Is first connect cp, issue play");
                mStateMachine.audioPlay();
            }
        }
    }

    /**
     * When received requesting resource from Apple device.
     * the api will be called.
     */
    public void onSessionDestoryed(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "onSessionDestoryed");
        mCarPlayConnected = false;
        mAudioFocusManager.onSessionDestoryed();
    }

    public CpAudioFocusManager getAudioFocusManager() {
        return mAudioFocusManager;
    }

    /**
     * Check if in CarPlay audio state.
     */
    public boolean isInCarPlayState() {
        LogUtil.info(TAG, "isInCarPlayState,"
            + " curState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mInCarPlay) {
            return true;
        }
        return false;
    }

    /**
     * Check if in BorrowUser audio state.
     */
    public boolean isInBorrowUserState() {
        LogUtil.info(TAG, "isInBorrowUserState,"
            + " curState=" + mStateMachine.getCurState().getName());

        if (mStateMachine.getCurState() == mStateMachine.mInBorrowUser) {
            return true;
        }
        return false;
    }

    /**
     * clear local ipc media information and update media infor.
     *
     */
    public void clearAndUpdateLocalIpcMediaInfor() {
        if (mCarPlayManager != null) {
            mCarPlayManager.clearAndUpdateLocalIpcMediaInfor();
        }
    }

    /**
     * get main audio focus hold.
     *
     */
    public boolean getMainAudioFocusHold() {
        if (mAudioFocusManager != null) {
            return mAudioFocusManager.getMainAudioFocusHold();
        }
        return false;
    }

    /**
     * Check if Mic ready.
     *
     */
    public boolean checkMicReady() {
        if (mCarPlayManager != null) {
            boolean ret = mCarPlayManager.checkMicReady();
            return true;
        }
        return false;
    }

    /**
     * Mute on/off.
     */
    public void requestChangeEntertainmentMute(int muteState) {
        if (mCarPlayManager != null) {
            mCarPlayManager.requestChangeEntertainmentMute(muteState);
        }
    }

    /**
     * isBTphoneCalling.
     */
    public void disableBluetooth() {
        mAudioFocusManager.disableBluetooth();
    }

    /**
     * check support native vr or not.
     */
    public boolean checkIsHasNativeVr() {
        return mCarPlayNaviVrManager.checkIsHasNativeVr();
    }

    /**
     * subscribe carplay vr key.
     */
    public void subscribeCarPlayVrKey() {
        mCarPlayManager.subscribeCarPlayVrKey();
    }

    /**
     * unsubscribe carplay vr key.
     */
    public void unsubscribeCarPlayVrKey() {
        mCarPlayManager.unsubscribeCarPlayVrKey();
    }

    /**
     * subscribe HDCC/DT absent key.
     */
    public void subscribeVoiceKey() {
        mCarPlayManager.subscribeVoiceKey();
    }

    /**
     * unsubscribe HDCC/DT absent key.
     */
    public void unsubscribeVoiceKey() {
        mCarPlayManager.unsubscribeVoiceKey();
    }

    /**
     * subscribe HDCC/DT parent key.
     */
    public void subscribePhoneAnswerKey() {
        mCarPlayManager.subscribePhoneAnswerKey();
    }

    /**
     * unsubscribe HDCC/DT parent key.
     */
    public void unsubscribePhoneAnswerKey() {
        mCarPlayManager.unsubscribePhoneAnswerKey();
    }

    /**
     * subscribe carplay ok key.
     */
    public void subscribeCarPlayOkKey() {
        mCarPlayManager.subscribeCarPlayOkKey();
    }

    /**
     * unsubscribe carplay ok key.
     */
    public void unsubscribeCarPlayOkKey() {
        mCarPlayManager.unsubscribeCarPlayOkKey();
    }
}
