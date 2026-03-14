/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeEndNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.SourceChangeStartNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeChangeIgnoringRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Processing Entertainment Sources sequences
 * According to Android PF System Design Appendix (Audio Basic Sequence)
 */
final class SourceChangeSequenceProcessor {

    /**
     * Callback interface for Source change request
     *
     * @see AudioModeConnector#sourceChangeRequest(int, java.util.LinkedList)
     */
    interface Callback {
        void onSourceChangeStart();

        void onPathChangeFinish();
    }

    /**
     * Logdog instance
     */
    private DLog mDLog;

    /**
     * Local instance of CpuComManager
     */
    private CpuComManager mCpuComManager;

    /**
     * {@link SourceChangeStartNotification} synchronous queue for Source change start
     * notifications
     */
    private final ResponseSynchronousQueue<SourceChangeStartNotification>
            mSourceChangeStartNotifications = new ResponseSynchronousQueue<>(true);

    /**
     * True if this sequence processor should interrupt current running sequence (if any)
     */
    private final AtomicBoolean mIsInterrupted = new AtomicBoolean(false);

    /**
     * Last audio source information
     * <p>
     * 6.3.1.3.2.2 Entertainment source change for the same AudioSourceID with current V-CPU audio
     * source
     * <p>
     * 6.3.1.8.4.1 LastAudio sequence (AudioModeManager)
     */
    private int mLastAudioSourceId = AudioSourceIdConstants.AUDIO_SOURCE_OFF;

    /**
     * Whether current mute state should be kept
     * See {@link SourceChangeRequest#mIsKeepMuteState}
     * The variable is set in AudioModeConnector
     */
    private boolean mShouldKeepMuteState;

    /**
     * Receives notifications for received V-CPU responses
     * Called on a background thread
     */
    private final ICpuComServiceListener mCpuComServiceListener =
            new ICpuComServiceListener.Stub() {
                @Override
                public void onReceiveCmd(CpuCommand command) {
                    mDLog.d(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6001,
                            VCpuCommands.toHexString(command));

                    if (command.subCmd
                            == VCpuCommands.SUBCMD_AUDIO_SOURCE_CHANGE_START_NOTIFICATION) {
                        try {
                                /* timeout is needed just in case onSourceChangeStart is finished
                                later than second notification is received from V-CPU */
                            mSourceChangeStartNotifications.offer(
                                    new SourceChangeStartNotification(command), 3,
                                    TimeUnit.SECONDS);
                        } catch (InterruptedException e) {
                            mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6002);
                            // Restore interrupted state...
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            };

    /**
     * SourceChangeSequenceProcessor constructor
     * Initialises logdog, subscribes to cpuComManager
     *
     * @param cpuComManager global cpuComManager instance
     */
    SourceChangeSequenceProcessor(CpuComManager cpuComManager) {
        mDLog = DLog.getInstanceForAudModeSrv();
        mCpuComManager = cpuComManager;
        mCpuComManager.subscribeCB(new SourceChangeStartNotification(), mCpuComServiceListener);
    }

    /**
     * Resubscribe to CpuComManger messages
     * When CpuComService is restarted we should subscribe again
     */
    void resubscribeToCpuComManager() {
        mCpuComManager.subscribeCB(new SourceChangeStartNotification(), mCpuComServiceListener);
    }

    /**
     * Same as {@link #sourceChange(int, int, Callback)} but with dummy callback. Needed for
     * exceptional sequence for TA and SignalSource audioSourceIds.
     * @param sequenceNumber sequenceNumber
     * @param audioSourceId  audioSourceId
     * @return true if sequence went OK, false - if timeout
     */
    boolean sourceChange(int sequenceNumber, int audioSourceId){
        mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6021);
        return sourceChange(sequenceNumber, audioSourceId,
                new SourceChangeSequenceProcessor.Callback() {
                    @Override
                    public void onSourceChangeStart() {

                    }
                    @Override
                    public void onPathChangeFinish() {

                    }
                });
    }

    /**
     * Entertainment change sequence
     * Generates using {@link AudioSourceIdUtil} {@link SourceChangeRequest} and sends to V-CPU
     * {@link AbstractCommand#sendCmd(CpuComManager)}.
     * Creates {@link SourceChangeStartNotification} notifications. Extracts notification, which
     * V-CPU has send from {@link SourceChangeSequenceProcessor#mSourceChangeStartNotifications}
     * Sends {@link Callback#onSourceChangeStart()}.
     * Next, calls {@link SourceChangeSequenceProcessor#volumeChangeIgnoringRequestOff(int)}
     * for turns off Ignoring volume change and checks, that V-CPU sent a response.
     * {@link SourceChangeSequenceProcessor#checkVolumeChangeIgnoringRequestOff()}
     * Sent callback, that source path change finish {@link Callback#onPathChangeFinish()}
     * And send to V-CPU {@link AbstractCommand#sendCmd(CpuComManager)} -
     * {@link SourceChangeEndNotification}
     *
     * @param sequenceNumber sequenceNumber
     * @param audioSourceId  audioSourceId
     * @param callback       called according to V-CPU responses
     * @return true if sequence went OK, false - if timeout
     * @see AudioSourceIdConstants
     * @see AudioModeConnector#sourceChangeRequest(int, java.util.LinkedList)
     */
    boolean sourceChange(int sequenceNumber, int audioSourceId, Callback callback) {
        // set not interrupted
        mIsInterrupted.set(false);

        mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6003,
                sequenceNumber, audioSourceId);
        if (audioSourceId != mLastAudioSourceId) {
            int fadeOutTime = AudioSourceIdUtil.getFadeoutTimeByAudioSourceId(audioSourceId);
            boolean isFadeOutMinimum = fadeOutTime == SourceChangeRequest.FADEOUT_MINIMUM_TIME;

            SourceChangeRequest sourceChangeRequest = new SourceChangeRequest(sequenceNumber,
                    audioSourceId, fadeOutTime,
                    AudioSourceIdUtil.getBackupByAudioSourceId(audioSourceId),
                    (getShouldKeepMuteState()) ? SourceChangeRequest.IS_KEEP_MUTE_STATE_TRUE
                    : SourceChangeRequest.IS_KEEP_MUTE_STATE_FALSE);
            setShouldKeepMuteState(false);

            sourceChangeRequest.sendCmd(mCpuComManager);

            /* Perform the following measures about the case when change performance requirements
             are severe like CarPlay:
             - Do not perform fade-in fade-out.
             - Execute V-CPU change demand and App stop demand in parallel.*/
            if (isFadeOutMinimum) {
                callback.onSourceChangeStart();
            }

            /* wait for NOTIFY_START_SOURCE_CHANGE response with timeout */
            SourceChangeStartNotification notification;
            try {
                notification = mSourceChangeStartNotifications.poll(
                        AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                /* nothing to do here */
                notification = null;
                mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6004);
                // Restore interrupted state...
                Thread.currentThread().interrupt();
            }

            if (mIsInterrupted.getAndSet(false)) {
                mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6019);
                if (!isFadeOutMinimum) {
                    callback.onSourceChangeStart();
                }
                SourceChangeEndNotification sourceChangeEndNotification =
                        new SourceChangeEndNotification(sequenceNumber);
                sourceChangeEndNotification.sendCmd(mCpuComManager);
                return false;
            }

            if (notification == null) {
                mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6005);
                return false;
            }

            if (notification.getNotifyType()
                    != SourceChangeStartNotification.NOTIFY_START_SOURCE_CHANGE) {
                mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6006,
                        notification.getNotifyType());
                return false;
            }

            mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6007);

            if (!isFadeOutMinimum) {
                callback.onSourceChangeStart();
            }

            while (true) {
                /* wait for NOTIFY_END_PATH_CHANGE response with timeout */
                try {
                    notification = mSourceChangeStartNotifications.poll(
                            AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    /* nothing to do here */
                    notification = null;
                    mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6008);
                    // Restore interrupted state...
                    Thread.currentThread().interrupt();
                }

                if (mIsInterrupted.getAndSet(false)) {
                    mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6019);
                    return false;
                }

                if (notification == null) {
                    mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6009);
                    return false;
                }

                if (notification.getNotifyType()
                        == SourceChangeStartNotification.NOTIFY_END_PATH_CHANGE) {
                    break;
                } else {
                    mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6010,
                            notification.getNotifyType());
                }
            }

            volumeChangeIgnoringRequestOff(audioSourceId);

            mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6011);
            setLastAudioSourceId(audioSourceId);
            callback.onPathChangeFinish();

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                mDLog.w(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6020);
                // Restore interrupted state...
                Thread.currentThread().interrupt();
            }
            SourceChangeEndNotification sourceChangeEndNotification =
                    new SourceChangeEndNotification(sequenceNumber);
            sourceChangeEndNotification.sendCmd(mCpuComManager);
        } else {
            callback.onPathChangeFinish();
        }
        return true;
    }

    /**
     * Request to turn off ignoring volume change
     * Ignoring volume changes should be turned off after each change of source.
     * Sends {@link VolumeChangeIgnoringRequest} to V-CPU
     *
     * @param audioSourceId audioSourceId
     * @see AudioSourceIdConstants
     */
    private void volumeChangeIgnoringRequestOff(int audioSourceId) {
        mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6012);

        VolumeChangeIgnoringRequest request =
                new VolumeChangeIgnoringRequest(VolumeChangeIgnoringRequest.IGNORE_STATE_OFF,
                        AudioSourceIdUtil.getVolumeGroupByAudioSourceId(audioSourceId));
        request.sendCmd(mCpuComManager);
    }

    /**
     * Set last audio source information
     *
     * @param audioSourceId audioSourceId of last audio source
     */
    public void setLastAudioSourceId(int audioSourceId) {
        mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6017, audioSourceId);
        mLastAudioSourceId = audioSourceId;
    }

    /**
     * Interrupt sequence processing
     */
    public void interrupt() {
        mDLog.i(DLog.LOG_ID_SOURCECHANGESEQUENCEPROCESSOR_6018);

        mIsInterrupted.set(true);

        // unblock possible wait for a response from V-CPU
        mSourceChangeStartNotifications.offer(new SourceChangeStartNotification());
    }

    /**
     * Get whether current mute state should be kept
     */
    boolean getShouldKeepMuteState() { return mShouldKeepMuteState; }

    /**
     * Set whether current mute state should be kept
     */
    void setShouldKeepMuteState(boolean state) { mShouldKeepMuteState = state; }
}
