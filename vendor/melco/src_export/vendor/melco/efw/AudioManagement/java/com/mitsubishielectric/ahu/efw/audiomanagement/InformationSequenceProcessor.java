/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.audiomanagement.internal.ResponseSynchronousQueue;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InfoControl;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.InformationInterruptResponse;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Processing Information Sources sequences
 * According to Android PF System Design Appendix (Audio Basic Sequence)
 */
final class InformationSequenceProcessor {

    /**
     * LogDog instance
     */
    private DLog mDLog;

    /**
     * Local instance of CpuComManager
     */
    private CpuComManager mCpuComManager;

    /**
     * Information message for notifying completion of Information interrupt request
     * synchronous queue
     */
    private final ResponseSynchronousQueue<InformationInterruptResponse>
            mInformationInterruptResponses = new ResponseSynchronousQueue<>(true);

    /**
     * True if this sequence processor should interrupt current running sequence (if any)
     */
    private final AtomicBoolean mIsInterrupted = new AtomicBoolean(false);

    /**
     * Receives notifications for received V-CPU responses
     * Called on a background thread
     */
    private final ICpuComServiceListener mCpuComServiceListener =
            new ICpuComServiceListener.Stub() {
                @Override
                public void onReceiveCmd(CpuCommand command) {
                    if (VCpuCommands.SUBCMD_AUDIO_INFORMATION_INTERRUPT_RESPONSE
                            == command.subCmd) {
                        mInformationInterruptResponses.offer(
                                new InformationInterruptResponse(command));
                    }
                }
            };

    /**
     * InformationSequenceProcessor constructor
     * LogDog init. Subscribes to cpuComManager notifications.
     *
     * @param cpuComManager global cpuComManager instance
     */
    InformationSequenceProcessor(CpuComManager cpuComManager) {
        mDLog = DLog.getInstanceForAudModeSrv();
        mDLog.d(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5001);
        mCpuComManager = cpuComManager;
        mCpuComManager.subscribeCB(new InformationInterruptResponse(), mCpuComServiceListener);
    }

    /**
     * Resubscribe to CpuComManger messages
     * When CpuComService is restarted we should subscribe again
     */
    void resubscribeToCpuComManager() {
        mCpuComManager.subscribeCB(new InformationInterruptResponse(), mCpuComServiceListener);
    }

    /**
     * Information interrupt sequence (start or stop)
     * Forms {@link InformationInterruptRequest} for request. For this need next parameters
     * from {@link InfoControl}:
     * entertainmentSpeakerOutput{
     * {@link InfoControl#mDriverFrontInterrupt},{@link InfoControl#mPassengerFrontInterrupt },
     * {@link InfoControl#mDriverRearInterrupt},{@link InfoControl#mPassengerRearInterrupt }};
     * {@link InfoControl#mCanAmpOut}; {@link InfoControl#mPriorityType};
     * {@link InfoControl#mAudioSourceId}; {@link InfoControl#mVolumeGroup}.
     *
     * Generates parameters for this request using data from {@link RequestObject}
     * Uses {@link AbstractCommand#sendCmd(CpuComManager)} for sends request to V-CPU
     * Further creates {@link InformationInterruptResponse} and extracts V-CPU response from
     * {@link InformationSequenceProcessor#mInformationInterruptResponses}
     *
     * @param sequenceNumber sequenceNumber
     * @param retAction      list of all (changed and not changed objects from state machine)
     * @see RequestObject
     * @see InfoControl
     * @see InformationInterruptRequest
     */
    boolean process(int sequenceNumber, LinkedList<RequestObject> retAction) {
        // set not interrupted
        mIsInterrupted.set(false);

        mDLog.i(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5002, sequenceNumber);

        int sourceIdToKeepMuteState = AudioSourceIdConstants.AUDIO_SOURCE_OFF;

        int[] entertainmentSpeakerOutput = new int[]{
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
                InformationInterruptRequest.UNMUTE,
        };

        InfoControl naviControl = new InfoControl(
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT, 0,
                InfoControl.VOLUME_GROUP_ENTERTAINMENT
        );
        InfoControl telControl = new InfoControl(
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT, 0,
                InfoControl.VOLUME_GROUP_ENTERTAINMENT
        );
        InfoControl alternateControl = new InfoControl(
                InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT,
                InfoControl.PRIORITY_TYPE_ENTERTAINMENT, 0,
                InfoControl.VOLUME_GROUP_ENTERTAINMENT
        );

        for (RequestObject requestObject : retAction) {

            int audioSourceId = requestObject.getAudioSourceId();
            boolean isStartOrResume = requestObject.isStartOrResume();
            boolean shouldMute = !isStartOrResume;
            int priorityType = AudioSourceIdUtil.getPriorityTypeForId(audioSourceId);

            if (isStartOrResume && (priorityType == AudioModeManager.PRIORITY_TYPE_HFP
                    || priorityType == AudioModeManager.PRIORITY_TYPE_VR)) {
                sourceIdToKeepMuteState = audioSourceId;
            }

            if (isStartOrResume) {
                entertainmentSpeakerOutput =
                        AudioSourceIdUtil.getEntertainmentSpeakerOutput(audioSourceId);
            }

            switch (AudioSourceIdUtil.getMcpuOutputForAudioSourceId(audioSourceId)) {
                case AudioSourceIdUtil.OUTPUT_ENT:
                    // nothing to do here
                    break;
                case AudioSourceIdUtil.OUTPUT_ALTERNATE:
                    setOutputsForId(alternateControl, audioSourceId, shouldMute);
                    break;
                case AudioSourceIdUtil.OUTPUT_INFO1:
                    setOutputsForId(naviControl, audioSourceId, shouldMute);
                    break;
                case AudioSourceIdUtil.OUTPUT_INFO2:
                    setOutputsForId(telControl, audioSourceId, shouldMute);
                    // exclusive behavior for AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE
                    // one interrupt, two outputs - in to the INFO2 and ALTERNATE route
                    if (audioSourceId
                            == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
                        setOutputsForId(alternateControl, audioSourceId, shouldMute);
                    }
                    break;
                default:
                    /* mute alternate, info1, info2 */
                    break;
            }
        }

        if (sourceIdToKeepMuteState > AudioSourceIdConstants.AUDIO_SOURCE_OFF) {
            /* (*1) Entertainment-Speaker mute state of sources(HFP or VR) other than NAVI is
            used if sources marked as o(*1) are played concurrently. */
            entertainmentSpeakerOutput =
                    AudioSourceIdUtil.getEntertainmentSpeakerOutput(sourceIdToKeepMuteState);
        }

        InformationInterruptRequest informationInterruptRequest = new InformationInterruptRequest(
                sequenceNumber, entertainmentSpeakerOutput,
                naviControl, telControl, alternateControl
        );

        mDLog.i(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5003,
                informationInterruptRequest.getSequenceNumber(),
                informationInterruptRequest.getEntertainmentOutputs(),
                informationInterruptRequest.getNaviControl().toString(),
                informationInterruptRequest.getTelControl().toString(),
                informationInterruptRequest.getAlternateControl().toString());

        informationInterruptRequest.sendCmd(mCpuComManager);

        if (mIsInterrupted.getAndSet(false)) {
            mDLog.i(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5009);
            return false;
        }

        InformationInterruptResponse response;
        try {
            response = mInformationInterruptResponses.poll(
                    AudioModeService.VCPU_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            /* nothing to do here */
            response = null;
            mDLog.w(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5004);
            // Restore interrupted state...
            Thread.currentThread().interrupt();
        }

        if (mIsInterrupted.getAndSet(false)) {
            mDLog.i(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5009);
            return false;
        }

        if (response == null) {
            mDLog.w(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5005);
            return false;
        }

        return true;
    }

    /**
     * Converts AudioModeManager priority type to InfoControl`s
     *
     * @param audioSourceId id to get priority type
     * @return InfoControl`s priority type
     * @see AudioSourceIdConstants
     * @see InfoControl
     * @see InformationInterruptRequest
     * @see InfoControl#PRIORITY_TYPE_ECALL
     * @see InfoControl#PRIORITY_TYPE_VR
     * @see InfoControl#PRIORITY_TYPE_HFP_CALL_RCALL
     * @see InfoControl#PRIORITY_TYPE_NAV
     * @see InfoControl#PRIORITY_TYPE_APP_TTS
     * @see InfoControl#PRIORITY_TYPE_ENTERTAINMENT
     * @see AudioModeManager#PRIORITY_TYPE_ECALL
     * @see AudioModeManager#PRIORITY_TYPE_VR
     * @see AudioModeManager#PRIORITY_TYPE_HFP
     * @see AudioModeManager#PRIORITY_TYPE_NAV
     * @see AudioModeManager#PRIORITY_TYPE_APP_TTS
     * @see AudioModeManager#PRIORITY_TYPE_ENTERTAINMENT
     */
    private int interruptPriorityTypeForId(int audioSourceId) {
        mDLog.d(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5006, audioSourceId);
        int priorityType = AudioSourceIdUtil.getPriorityTypeForId(audioSourceId);
        int result;
        switch (priorityType) {
            case AudioModeManager.PRIORITY_TYPE_APP_TTS:
                result = InfoControl.PRIORITY_TYPE_APP_TTS;
                break;
            case AudioModeManager.PRIORITY_TYPE_ECALL:
                result = InfoControl.PRIORITY_TYPE_ECALL;
                break;
            case AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT:
                result = InfoControl.PRIORITY_TYPE_ENTERTAINMENT;
                break;
            case AudioModeManager.PRIORITY_TYPE_HFP:
                result = InfoControl.PRIORITY_TYPE_HFP_CALL_RCALL;
                break;
            case AudioModeManager.PRIORITY_TYPE_NAV:
                result = InfoControl.PRIORITY_TYPE_NAV;
                break;
            case AudioModeManager.PRIORITY_TYPE_VR:
                result = InfoControl.PRIORITY_TYPE_VR;
                break;
            default:
                throw new IllegalArgumentException("Unknown PriorityType: type " + priorityType);
        }
        return result;
    }

    /**
     * Set output parameters for source
     * Checks state of Mute, if mute is true sets {@link InfoControl#INTERRUPT_SOUND_IS_NOT_OUTPUT}
     * state for speakers else using {@link AudioSourceIdUtil} for sets speakers state.
     * Fills the {@link InfoControl} parameters:
     * entertainmentSpeakerOutput{
     * {@link InfoControl#mDriverFrontInterrupt}, {@link InfoControl#mPassengerFrontInterrupt },
     * {@link InfoControl#mDriverRearInterrupt}, {@link InfoControl#mPassengerRearInterrupt }};
     * {@link InfoControl#mCanAmpOut}; {@link InfoControl#mPriorityType};
     * {@link InfoControl#mAudioSourceId}; {@link InfoControl#mVolumeGroup}.
     *
     * @param control       InfoControl
     * @param audioSourceId Source ID
     * @param mute          Mute state on/off
     * @see InfoControl
     * @see AudioSourceIdUtil
     * @see AudioSourceIdConstants
     * @see InformationInterruptRequest
     */
    private void setOutputsForId(InfoControl control, int audioSourceId, boolean mute) {
        mDLog.d(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5007, audioSourceId, mute);
        int driverFront;
        int passFront;
        int driverRear;
        int passRear;
        int outputCAN;

        if (mute) {
            driverFront = InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
            passFront = InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
            driverRear = InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
            passRear = InfoControl.INTERRUPT_SOUND_IS_NOT_OUTPUT;
            outputCAN = InfoControl.CAN_AMP_OUT_SOUND_IS_NOT_OUTPUT;
        } else {
            driverFront = AudioSourceIdUtil.audioInfoDriverFrontById(audioSourceId);
            passFront = AudioSourceIdUtil.audioInfoPassFrontById(audioSourceId);
            driverRear = AudioSourceIdUtil.audioInfoDriverRearById(audioSourceId);
            passRear = AudioSourceIdUtil.audioInfoPassRearById(audioSourceId);
            outputCAN = AudioSourceIdUtil.getCANAMPOutputForAudioSourceId(audioSourceId);
        }

        int priorityType = interruptPriorityTypeForId(audioSourceId);
        int volumeGroup = AudioSourceIdUtil.getVolumeGroupByAudioSourceId(audioSourceId);

        control.setDriverFrontInterrupt(driverFront);
        control.setPassengerFrontInterrupt(passFront);
        control.setDriverRearInterrupt(driverRear);
        control.setPassengerRearInterrupt(passRear);

        control.setCanAmpOut(outputCAN);
        control.setPriorityType(priorityType);
        control.setAudioSourceId(audioSourceId);
        control.setVolumeGroup(volumeGroup);
    }

    /**
     * Interrupt sequence processing
     */
    public void interrupt() {
        mDLog.i(DLog.LOG_ID_INFORMATIONSEQUENCEPROCESSOR_5008);

        mIsInterrupted.set(true);

        // unblock possible wait for a response from V-CPU
        mInformationInterruptResponses.offer(new InformationInterruptResponse());
    }
}
