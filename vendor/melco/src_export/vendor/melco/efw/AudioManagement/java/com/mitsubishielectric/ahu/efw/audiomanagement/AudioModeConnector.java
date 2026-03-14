/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import android.os.SystemClock;
import android.support.annotation.NonNull;
import android.support.annotation.VisibleForTesting;

import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.MuteControlRequest;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Internal class perform the interrupt of Entertainment source change and the Information source.
 */
final class AudioModeConnector implements AmmConnector {
    private DLog mDLog;

    private AudioStateMachine mAudioStateMachine;
    private IAudioStatus mListener;
    private SourceChangeSequenceProcessor mSourceChangeSequenceProcessor;
    private InformationSequenceProcessor mInformationSequenceProcessor;

    private boolean mIsGen5FeaturesActive = false;

    /**
     * Executor with one thread with THREAD_PRIORITY_URGENT_AUDIO priority
     * Runs actions that cannot be run in parallel (SourceChange and Interrupt)
     */
    private final Executor mSequentialExecutor = Executors.newSingleThreadExecutor(
            (@NonNull Runnable r) -> new Thread(r) {
                @Override
                public void run() {
                    android.os.Process.setThreadPriority(
                            android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
                    super.run();
                }
            });

    /**
     * Number of threads in the pool (pool size)
     */
    private static final int NUMBER_OF_THREADS = 3;

    /**
     * Executor with NUMBER_OF_THREADS threads with THREAD_PRIORITY_URGENT_AUDIO priority
     * Used to run actions that can be run in parallel
     */
    private final Executor mExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS,
            (@NonNull Runnable r) -> new Thread(r) {
                @Override
                public void run() {
                    android.os.Process.setThreadPriority(
                            android.os.Process.THREAD_PRIORITY_URGENT_AUDIO);
                    super.run();
                }
            });

    /**
     * Local instance of CpuComManager
     */
    private CpuComManager mCpuComManager;

    /**
     * Sequence number, range 01h - FFh
     * FCA_R1L_Inter-CPU_message_IF_design_document_6-C
     */
    private int mSequenceNumber = 1;

    private int mEndPointStreamChangeResult = 0;
    private final Object mEndPointStreamChangeResultLock = new Object();
    private boolean mEndPointStreamChangeResultReceived = false;
    private final long END_POINT_RESULT_TIMEOUT = 250;

    /**
     * Default constructor
     * Gets {@link AudioStateMachine} and {@link DLog} instances
     */
    AudioModeConnector() {
        mAudioStateMachine = AudioStateMachine.getInstance();
        mDLog = DLog.getInstanceForAudModeSrv();
    }

    /**
     * Start connector
     * Gets {@link CpuComManager} instance. Creates {@link SourceChangeSequenceProcessor} instance
     * with generated CpuComManager. Creates {@link InformationSequenceProcessor} instance
     * for interrupts processing.
     */
    void startConnector() {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1001);
        mCpuComManager = CpuComManager.getInstance();
        mSourceChangeSequenceProcessor = new SourceChangeSequenceProcessor(mCpuComManager);
        mInformationSequenceProcessor = new InformationSequenceProcessor(mCpuComManager);
    }

    /**
     * Update connector
     * Refresh subscriptions to CpuCom after its restart
     */
    void updateConnectorAfterCpuComRestart() {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1041);

        mSourceChangeSequenceProcessor.resubscribeToCpuComManager();
        mInformationSequenceProcessor.resubscribeToCpuComManager();
    }

    /**
     * Interface for action listener.
     * This listener is implemented in AudioModeService and is used here.
     *
     * @see AudioModeManager.Action
     * @see AudioModeConnector#addListener(IAudioStatus)
     * @see AudioModeService#mAudioModeConnectorCallback
     */
    public interface IAudioStatus {
        void doAction(@AudioModeManager.Action int action, int audioSourceId, String sessionId,
                AudioModeManager.ReasonInfo reasonInfo, Object parameter);

        void notifyAudioSourceStateListeners(
                List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo);

        List<AudioModeManager.AudioSourceStateInfo> getCurrentActiveSources();

        boolean isAudioModeManagerStarted();

        void notifyEndPointService(int action);
    }

    /**
     * Adds action listener
     *
     * @param listener IAudioStatus listener
     * @see AudioModeManager.Action
     */
    void addListener(IAudioStatus listener) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1002);
        mListener = listener;
    }

    /**
     * Get sequence number for each request, range 01h - FFh.
     *
     * @return {@link AudioModeConnector#mSequenceNumber}
     */
    @Override
    public synchronized int getSequenceNumber() {
        mSequenceNumber = (mSequenceNumber % 0xFF) + 1;
        return mSequenceNumber;
    }

    /**
     * Processes the request
     * Sends into {@link AudioStateMachine}
     * Processes result from {@link AudioStateMachine} and executes
     * {@link AudioModeConnector#processArbitrationResult(int, int, java.util.LinkedList,
     * AudioModeManager.ReasonInfo)}
     * using {@link AudioModeConnector#mExecutor} or {@link AudioModeConnector#mSequentialExecutor}
     * (if action cannot be run in parallel)
     *
     * @param msgObject - request
     * @throws IllegalArgumentException Unknown RequestObject request type
     */
    void runCmd(RequestObject msgObject) {
        if (!mListener.isAudioModeManagerStarted()) {
            mDLog.i(DLog.LOG_ID_AUDIOMODESERVICE_2199);
            return;
        }
        if (null == msgObject) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1004);
            return;
        }

        final LinkedList<RequestObject> retAction;

        int requestType = msgObject.getRequestType();


        if (requestType == RequestObject.REQUEST_ENTERTAINMENT_MUTE_CONTROL) {
            mSequentialExecutor.execute(() -> onRequestEntertainmentMuteControl(msgObject));
            return;
        }

        dumpRetActionList(mAudioStateMachine.gettingRequest());

        switch (requestType) {
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START:
            case RequestObject.REQUEST_TYPE_INTERRUPT_START:
            case RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE:
            case RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START:
            case RequestObject.REQUEST_TYPE_ALERT_PLAY_START:
            case RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS:
                retAction = mAudioStateMachine.requestAudioOutput(msgObject);
                break;
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END:
            case RequestObject.REQUEST_TYPE_INTERRUPT_STOP:
            case RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE:
            case RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP:
            case RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP:
            case RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS:
            case RequestObject.REQUEST_TYPE_TA_CANCEL:
                retAction = mAudioStateMachine.cancelAudioOutput(msgObject);
                break;
            case RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL:
                retAction = mAudioStateMachine.cancelInterruptPriority(
                        (Integer) msgObject.getParameter());
                break;
            case RequestObject.REQUEST_TYPE_STOP_ALL:
                retAction = mAudioStateMachine.requestStopAll();
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF:
                if (mAudioStateMachine.getCurrentAudioModeStatus()
                        == AudioStateMachine.AUDIO_MODE_OFF) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODECONNECTOR_1036);
                    return;
                }
                retAction = mAudioStateMachine.requestAudioModeOff();
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON:
                if (mAudioStateMachine.getCurrentAudioModeStatus()
                        == AudioStateMachine.AUDIO_MODE_ON) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODECONNECTOR_1037);
                    return;
                }
                retAction = mAudioStateMachine.requestAudioModeOn();
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT:
                if (mAudioStateMachine.getCurrentAudioModeStatus()
                        == AudioStateMachine.AUDIO_MODE_ON_NSE) {
                    mDLog.i(DLog.LOG_ID_AUDIOMODECONNECTOR_1038);
                    return;
                }
                retAction = mAudioStateMachine.requestAudioModeOnNotStartEntertainment();
                break;
            case RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START:
                retAction = mAudioStateMachine.requestForceAudioOutput(msgObject);
                break;
            default:
                throw new IllegalArgumentException("Unknown RequestObject request type");
        }

        if (retAction.isEmpty()) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1005, msgObject.getAudioSourceId());
            return;
        }

        dumpRetActionList(retAction);

        int reason = reasonForRequestType(requestType);

        AudioModeManager.ReasonInfo reasonInfo = getCurrentReasonInfo(reason);

        // copy retAction, because the status of the object can be changed by
        // the next requests that may come during the doAction()
        LinkedList<RequestObject> retActionCopy = new LinkedList<>();
        /* set reason for all changed objects */
        for (RequestObject requestObject : retAction) {
            if (requestObject.getChangeSource()) {
                requestObject.setReason(reason);
            }
            retActionCopy.add(new RequestObject(requestObject));
        }

        List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo =
                mListener.getCurrentActiveSources();
        if (requestType == RequestObject.REQUEST_TYPE_INTERRUPT_STOP ||
                requestType == RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL) {
            audioSourceStateInfo.addAll(stoppedInterruptsFrom(retActionCopy));
        }

        int currentStatus = msgObject.getCurrentStatus();
        int audioSourceId = msgObject.getAudioSourceId();

        if (requestType == RequestObject.REQUEST_TYPE_INTERRUPT_START
                && mAudioStateMachine.isReverseMuteOn()) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1043);
            mSequentialExecutor.execute(
                    () -> interruptStartInReverseMute(audioSourceId, retActionCopy, reasonInfo,
                            audioSourceStateInfo));
            return;
        }

        // Wait and Deny cases:
        if (currentStatus == AudioModeManager.ACTION_WAIT
                || currentStatus == AudioModeManager.ACTION_DENY) {
            mExecutor.execute(() -> doActions(retActionCopy, reasonInfo));
            return;
        }

        if (requestType == RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END
                || requestType == RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS) {
            /* requesting object should not receive any notifications */
            retActionCopy.remove(msgObject);
        }

        final Executor executor;

        switch (requestType) {
            case RequestObject.REQUEST_TYPE_STOP_ALL:
                // special case: should be run synchronously
                interruptSequenceProcessors();
                executor = mExecutor;
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT:
                /* requests are allowed to run in parallel */
                executor = mExecutor;
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF:
                /* as V-CPU doesn't accept SourceChange and Interrupt process when
                   AudioMode is OFF  - stop SequenceProcessors */
                interruptSequenceProcessors();
                executor = mSequentialExecutor;
                break;
            default:
                executor = mSequentialExecutor;
                break;
        }

        executor.execute(
                () -> processArbitrationResult(requestType, audioSourceId, retActionCopy,
                        reasonInfo, audioSourceStateInfo));
    }

    /**
     * Interrupt current running Source Change or Information sequence processors
     */
    private void interruptSequenceProcessors() {
        mSourceChangeSequenceProcessor.interrupt();
        mInformationSequenceProcessor.interrupt();
    }

    /**
     * Processes the arbitration result and performs actions in accordance with the request
     *
     * @param requestType   request type
     * @param audioSourceId source ID
     * @param retAction     List of RequestObject
     * @param reasonInfo    Reason for entertainment and information action
     * @see RequestObject
     * @see AudioSourceIdConstants
     * @see AudioModeManager.Reason
     */
    @VisibleForTesting
    void processArbitrationResult(int requestType, int audioSourceId,
            LinkedList<RequestObject> retAction, AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {

        // Grant/Mix, Grant/Cancel, Grant/Suspend cases:
        switch (requestType) {
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START:
                sourceChangeStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START:
                forceSourceChangeStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END:
            case RequestObject.REQUEST_TYPE_TA_CANCEL:
                sourceChangeEnd(retAction, reasonInfo, audioSourceStateInfo, audioSourceId);
                break;
            case RequestObject.REQUEST_TYPE_INTERRUPT_START:
                interruptStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_INTERRUPT_STOP:
                interruptStop(retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL:
                interruptCancel(retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON:
                onAudioModeOn(retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF:
                onAudioModeOff(retAction, reasonInfo, audioSourceStateInfo);
                if (shouldNotifyEndPointService(retAction)) {
                    notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
                }
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT:
                doActions(retAction, reasonInfo);
                mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_STOP_ALL:
                doActions(retAction, reasonInfo);
                if (shouldNotifyEndPointService(retAction)) {
                    notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
                }
                break;
            case RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_ACTIVE:
            case RequestObject.REQUEST_TYPE_SIGNAL_SOURCE_INACTIVE:
                updateAudioPathForSignalSource(retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_START:
            case RequestObject.REQUEST_TYPE_CONF_TONE_PLAY_STOP:
            case RequestObject.REQUEST_TYPE_ALERT_PLAY_START:
            case RequestObject.REQUEST_TYPE_ALERT_PLAY_STOP:
                updateAudioPath(retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_3RD_REQUEST_FOCUS:
                on3rdPartyFocusRequest(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            case RequestObject.REQUEST_TYPE_3RD_ABANDON_FOCUS:
                on3rdPartyFocusAbandon(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            default:
                throw new IllegalArgumentException("Unknown RequestObject request type");
        }
    }

    /**
     * Send Mute Control Request
     * Creates {@link MuteControlRequest} request with passed mute state and
     * sends to V-CPU
     */
    private void onRequestEntertainmentMuteControl(RequestObject requestObject) {
        Integer muteState = (Integer) requestObject.getParameter();
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1042, muteState);
        MuteControlRequest request = new MuteControlRequest(muteState);
        mCpuComManager.sendCmd(request);
    }

    /**
     * Mute control of a TA source
     * Refer to Android PF Design 7.1.3.3.3 Mute control of Traffic Announcement
     * @param audioSourceId Audio Source Id
     */
    private void processTAMuteControl(int audioSourceId) {
        if (AudioSourceIdUtil.getTypeById(audioSourceId)
                == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
            mSourceChangeSequenceProcessor.setShouldKeepMuteState(true);
        }
    }

    /**
     * Check if audioSourceId is currently active
     *
     * @param audioSourceId which would be checked
     * @return true if at least one of audioSourceIds is active
     */
    public boolean isAudioSourceActive(int... audioSourceId) {
        LinkedList<RequestObject> currentSources = mAudioStateMachine.gettingRequest();
        for (int currentAudioSourceId : audioSourceId) {
            for (RequestObject requestObject : currentSources) {
                if (requestObject.isStartOrResume()
                        && requestObject.getAudioSourceId() == currentAudioSourceId) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Source Change Start.
     * Calls
     * {@link AudioModeConnector#sourceChangeRequest(int, java.util.LinkedList,
     * AudioModeManager.ReasonInfo)} for
     * request to Audio source changing and notifies all Audio Source state listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()} if the source has been changed
     * {@link SourceChangeSequenceProcessor#sourceChange(int, int,
     * SourceChangeSequenceProcessor.Callback)}
     *
     * @param audioSourceId source ID
     * @param retAction     List of RequestObject formed by Arbitration
     * @return true if the source has been changed and false if not
     * @see AudioSourceIdConstants
     * @see RequestObject
     */
    private boolean sourceChangeStart(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        processTAMuteControl(audioSourceId);
        if (sourceChangeRequest(audioSourceId, retAction, reasonInfo)) {
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
            return true;
        }
        LinkedList<RequestObject> rollbackAction = mAudioStateMachine.rollbackStartedAudioSource(
                audioSourceId, AudioModeManager.ACTION_DENY);
        for (RequestObject reqObj : retAction) {
            // add stopped sources for correct notification after rollback
            if (reqObj.getCurrentStatus() == AudioModeManager.ACTION_STOP) {
                rollbackAction.add(reqObj);
            }
        }
        doActions(rollbackAction, reasonInfo);

        return false;
    }

    /**
     * Source Change End.
     * Looking for resuming or starting actions
     * {@link AudioModeConnector#getNextEntertainmentPriority(java.util.LinkedList, int...)}
     * Requests the source change, if the source with start/resume status has been found.
     *
     * @param retAction List of RequestObject
     * @param lastAudioSourceId Audio Source Id that stopped playing
     * @see RequestObject
     */
    private void sourceChangeEnd(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo,
            int lastAudioSourceId) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1007);
        processTAMuteControl(lastAudioSourceId);
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START, AudioModeManager.ACTION_RESUME);
        if (nextPrioritySourceId > 0) {
            if (!sourceChangeRequest(nextPrioritySourceId, retAction, reasonInfo)) {
                mAudioStateMachine.rollbackStartedAudioSource(nextPrioritySourceId,
                        AudioModeManager.ACTION_WAIT);
            }
        }
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
    }

    public void setGen5FeaturesState(boolean isActive) {
        mIsGen5FeaturesActive = isActive;
    }

    /**
     * Uses to decide if E-call/R-call should be started
     *
     * @param result of notifyEndPointService operation
     */
    public void setEndPointStreamChangeResult(int result) {
        synchronized (mEndPointStreamChangeResultLock) {
            mEndPointStreamChangeResult = result;
            mEndPointStreamChangeResultReceived = true;
            mEndPointStreamChangeResultLock.notifyAll();
        }
    }

    private boolean notifyEndPointAndWaitForResult(int action) {
        try {
            synchronized (mEndPointStreamChangeResultLock) {
                mEndPointStreamChangeResultReceived = false;
                mListener.notifyEndPointService(action);

                long timeout = SystemClock.elapsedRealtime()
                        + END_POINT_RESULT_TIMEOUT;
                while (SystemClock.elapsedRealtime() < timeout
                        && !mEndPointStreamChangeResultReceived) {
                    mEndPointStreamChangeResultLock.wait(250);
                }

                return mEndPointStreamChangeResultReceived &&
                        mEndPointStreamChangeResult == AudioModeManager.END_POINT_NO_ERROR;
            }
        } catch (InterruptedException e) {
            mEndPointStreamChangeResultReceived = false;
            // Restore interrupted state...
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private boolean shouldNotifyEndPointService(LinkedList<RequestObject> retAction){
        return mIsGen5FeaturesActive &&
                retAction.stream().anyMatch(c -> (
                        c.getAudioSourceId() == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL ||
                        c.getAudioSourceId() == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL) &&
                        c.getCurrentStatus() == AudioModeManager.ACTION_STOP);
    }

    /**
     * Start interrupt.
     * Using a new retAction list (after arbitration) callbacks with a new Action is formed.
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo,
     * int...)} at the first
     * for Pause/Stop action.
     * Calls {@link InformationSequenceProcessor#process(int, java.util.LinkedList)}
     * for process the interrupt start action. Further forms callback for start action and at last
     * notifies all Audio Source state listeners about source change.
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction List of RequestObject formed by Arbitration
     * @see RequestObject
     */
    private void interruptStart(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1008);
        doActions(retAction, reasonInfo,
                AudioModeManager.ACTION_STOP, AudioModeManager.ACTION_PAUSE);
        if (shouldNotifyEndPointService(retAction)) {
            notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
        }

        if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL
                || audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL) {
            if (mIsGen5FeaturesActive &&
                    !notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_START)) {
                doActions(mAudioStateMachine.rollbackStartedAudioSource(audioSourceId,
                        AudioModeManager.ACTION_DENY),
                        reasonInfo);
                return;
            }
        }

        LinkedList<RequestObject> TAs = findAllTAs(retAction);
        boolean stoppedTAisFound = false;
        for (RequestObject TA : TAs) {
            if (TA.getCurrentStatus() == AudioModeManager.ACTION_STOP) {
                stoppedTAisFound = true;
                break;
            }
        }
        if (stoppedTAisFound) {
            int nextPrioritySourceId = getPausedEntertainment(retAction);
            if (nextPrioritySourceId > 0) {
                if (!mSourceChangeSequenceProcessor.sourceChange(getSequenceNumber(),
                        nextPrioritySourceId)) {
                    mAudioStateMachine.rollbackStartedAudioSource(nextPrioritySourceId,
                            AudioModeManager.ACTION_WAIT);
                }
            }
        }
        boolean isNeedActionForEnt = false;
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START, AudioModeManager.ACTION_RESUME);
        if (nextPrioritySourceId > 0 && mSourceChangeSequenceProcessor.sourceChange(
                getSequenceNumber(), nextPrioritySourceId)) {
            isNeedActionForEnt = true;
        }

        if (mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            if (isNeedActionForEnt) {
                doActions(retAction, reasonInfo, AudioModeManager.ACTION_START,
                        AudioModeManager.ACTION_RESUME);
            } else {
                doActions(retAction, reasonInfo, AudioModeManager.ACTION_START);
            }
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        } else {
            doActions(mAudioStateMachine.rollbackStartedAudioSource(audioSourceId,
                    AudioModeManager.ACTION_DENY),
                    reasonInfo);
            if (mIsGen5FeaturesActive &&
                    (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL ||
                    audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL)) {
                notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
            }
        }
    }

    private void interruptStartInReverseMute(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        if (AudioSourceIdUtil.getVrSourceType(audioSourceId) == AudioSourceIdUtil.OTHER_VR) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1044);
            doActions(retAction, reasonInfo, AudioModeManager.ACTION_DENY);
        } else if (AudioSourceIdUtil.getVrSourceType(audioSourceId) == AudioSourceIdUtil.SIRI_VR){
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1045);
            doActions(retAction, reasonInfo);

            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        } else {
            interruptStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
        }
    }

    private LinkedList<RequestObject> findAllTAs(LinkedList<RequestObject> retAction) {
        LinkedList<RequestObject> TAs = new LinkedList<>();
        for (RequestObject rq :
                retAction) {
            if (AudioSourceIdUtil.getTypeById(rq.getAudioSourceId())
                    == AudioSourceIdUtil.AUDIO_REQ_ENTERTAINMENT_TA) {
                TAs.add(rq);
            }
        }

        return TAs;
    }

    private int getPausedEntertainment(LinkedList<RequestObject> retAction) {
        int audioSourceId = 0;
        for (RequestObject requestObject : retAction) {
            int currentStatus = requestObject.getCurrentStatus();
            int id = requestObject.getAudioSourceId();
            int type = AudioSourceIdUtil.audioSourceTypeById(id);

            if (currentStatus == AudioModeManager.ACTION_PAUSE
                    && type == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) {
                audioSourceId = id;
                break;
            }
        }
        return audioSourceId;
    }

    /**
     * Stop interrupt.
     * Looking for sources with action start status
     * {@link AudioModeConnector#getNextEntertainmentPriority(java.util.LinkedList, int...) }
     * Generates a request to change the source if the source has been found.
     * {@link AudioModeConnector#sourceChangeRequest(int, java.util.LinkedList,
     * AudioModeManager.ReasonInfo)}
     * Processes interruptStop {@link InformationSequenceProcessor#process(int,
     * java.util.LinkedList)}
     * Sends callback if source with start action status has been found.
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo,
     * int...)}
     * And at last notifies all Audio Source state listeners about source change.
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction List of RequestObject formed by Arbitration
     * @see RequestObject
     */
    private void interruptStop(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1009);
        boolean needActions = true;
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START);
        if (nextPrioritySourceId > 0 && sourceChangeRequest(nextPrioritySourceId, retAction,
                reasonInfo)) {
            needActions = false;
        }
        if (mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            if (needActions) {
                doActions(retAction, reasonInfo,
                        AudioModeManager.ACTION_RESUME, AudioModeManager.ACTION_START);
            }
            if (shouldNotifyEndPointService(retAction)) {
                notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
            }
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        }
    }

    /**
     * Cancel interrupt
     * Sends the callback to sources which have the stop action status after arbitration.
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo,
     * int...)}. Processes
     * interruptCancel {@link InformationSequenceProcessor#process(int, java.util.LinkedList)}
     * and notify all Audio Source State listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction List of RequestObject formed by Arbitration
     * @see RequestObject
     */
    private void interruptCancel(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1010);
        doActions(retAction, reasonInfo);
        if (mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            if (shouldNotifyEndPointService(retAction)) {
                notifyEndPointAndWaitForResult(AudioModeManager.END_POINT_STOP);
            }
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        }
    }

    /**
     * Change Audio Mode status to On.
     * Looking for sources with action start/resume status
     * {@link AudioModeConnector#getNextEntertainmentPriority(java.util.LinkedList, int...) }
     * Generates Source change request for found sources.
     * {@link AudioModeConnector#sourceChangeRequest(int, java.util.LinkedList,
     * AudioModeManager.ReasonInfo)}
     * Notify all Audio Source State listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction List of RequestObject formed by Arbitration
     * @see RequestObject
     */
    private void onAudioModeOn(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1011);
        /* if there is a source waiting for Entertainment source change, AudioModeManager performs
        Entertainment source change. */
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START, AudioModeManager.ACTION_RESUME);
        if (nextPrioritySourceId > 0) {
            if (!sourceChangeRequest(nextPrioritySourceId, retAction, reasonInfo)) {
                mAudioStateMachine.rollbackStartedAudioSource(nextPrioritySourceId,
                        AudioModeManager.ACTION_WAIT);
            }
        }
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
    }

    /**
     * Change Audio Mode status to Off.
     * Processes onAudioModeOff
     * {@link InformationSequenceProcessor#process(int, java.util.LinkedList)}
     * Forms callback
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo)}
     * and notify all Audio Source State listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction  List of RequestObject formed by Arbitration
     * @param reasonInfo information about reason of this update
     * @see RequestObject
     */
    private void onAudioModeOff(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1033);
        doActions(retAction, reasonInfo);
        if (listContainsInformationSource(retAction) &&
                mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1034);
        }
        mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
    }

    /**
     * Update audio path for all audio routes and notifyAudioSourceStateListeners() if
     * Information source is changed
     * {@link InformationSequenceProcessor#process(int, java.util.LinkedList)}
     * Forms callback
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo)}
     * and notify all Audio Source State listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction  List of RequestObject formed by Arbitration
     * @param reasonInfo information about reason of this update
     * @see RequestObject
     */
    private void updateAudioPath(LinkedList<RequestObject> retAction,
                                 AudioModeManager.ReasonInfo reasonInfo,
                                 List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1039);
        doActions(retAction, reasonInfo);
        if (listContainsChangedInformationSource(retAction) &&
                mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1040);
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        }
    }

    /**
     * Update audio path (due to Signal Source) for all audio routes and
     * notifyAudioSourceStateListeners() if Entertainment or Information source is changed
     * {@link InformationSequenceProcessor#process(int, java.util.LinkedList)}
     * {@link SourceChangeSequenceProcessor#sourceChange(int, int)}
     * Forms callback
     * {@link AudioModeConnector#doActions(java.util.LinkedList, AudioModeManager.ReasonInfo)}
     * and notify all Audio Source State listeners
     * {@link IAudioStatus#notifyAudioSourceStateListeners()}
     *
     * @param retAction  List of RequestObject formed by Arbitration
     * @param reasonInfo information about reason of this update
     * @see RequestObject
     */
    private void updateAudioPathForSignalSource(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1039);
        boolean needActions = false;
        doActions(retAction, reasonInfo);
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START, AudioModeManager.ACTION_RESUME);
        if (nextPrioritySourceId > 0 && mSourceChangeSequenceProcessor.sourceChange(
                getSequenceNumber(), nextPrioritySourceId)) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1046);
            needActions = true;
        }

        if (listContainsChangedInformationSource(retAction) &&
                mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1040);
            needActions = true;
        }
        if (needActions) {
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        }
    }

    /**
     * Handle of 3rd Party Focus Request
     * For Entertainment
     * {@link AudioModeConnector#sourceChangeStart(int, java.util.LinkedList,
     * AudioModeManager.ReasonInfo)} or
     * {@link AudioModeConnector#interruptStart(java.util.LinkedList, AudioModeManager.ReasonInfo)}
     * for Information source
     *
     * @param audioSourceId source ID
     * @param retAction     List of RequestObject formed by Arbitration
     * @see AudioSourceIdConstants
     * @see RequestObject
     */
    private void on3rdPartyFocusRequest(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1012, audioSourceId);
        switch (AudioSourceIdUtil.audioSourceTypeById(audioSourceId)) {
            case AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT:
                sourceChangeStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                break;
            case AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION:
                if (audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT) {
                    sourceChangeStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                } else {
                    interruptStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
                }
                break;
            default:
                break;
        }
    }

    /**
     * Handle of 3rd Party Focus Abandon
     * Uses sequence similar to
     * {@link AudioModeConnector#interruptStop(java.util.LinkedList, AudioModeManager.ReasonInfo)}
     *
     * @param audioSourceId source ID
     * @param retAction     List of RequestObject formed by Arbitration
     * @see AudioSourceIdConstants
     * @see RequestObject
     */
    private void on3rdPartyFocusAbandon(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo,
            List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1013, audioSourceId);
        boolean needActions = true;
        int nextPrioritySourceId = getNextEntertainmentPriority(retAction,
                AudioModeManager.ACTION_START, AudioModeManager.ACTION_RESUME);
        if (nextPrioritySourceId > 0 && sourceChangeStart(nextPrioritySourceId, retAction,
                reasonInfo, audioSourceStateInfo)) {
            needActions = false;
        }
        if (mInformationSequenceProcessor.process(getSequenceNumber(), retAction)) {
            if (needActions) {
                doActions(retAction, reasonInfo,
                        AudioModeManager.ACTION_RESUME, AudioModeManager.ACTION_START);
            }
            mListener.notifyAudioSourceStateListeners(audioSourceStateInfo);
        }
    }

    /**
     * Get Source ID for the next priority entertainment source
     *
     * @param retAction List of RequestObject formed by Arbitration
     * @param statuses  AudioModeManager action
     * @return next priority AudioSource ID or 0 if there are no sources
     * @see RequestObject
     * @see AudioModeManager.Action
     */
    private int getNextEntertainmentPriority(LinkedList<RequestObject> retAction, int... statuses) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1014);
        int audioSourceId = 0;

        /* looking for resuming or starting audio source */
        for (RequestObject requestObject : retAction) {
            int currentStatus = requestObject.getCurrentStatus();
            int id = requestObject.getAudioSourceId();
            int type = AudioSourceIdUtil.audioSourceTypeById(id);

            boolean statusFound = false;
            for (int value : statuses) {
                if (value == currentStatus) {
                    statusFound = true;
                    break;
                }
            }

            if (requestObject.getChangeSource()
                    && statusFound
                    && type == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) {
                audioSourceId = id;
                break;
            }
        }
        mDLog.i(DLog.LOG_ID_AUDIOMODECONNECTOR_1015, audioSourceId);
        return audioSourceId;
    }

    /**
     * Source Change Request
     * Processes Source Change Request using {@link SourceChangeSequenceProcessor#sourceChange(int,
     * int, SourceChangeSequenceProcessor.Callback)}.{@link SourceChangeSequenceProcessor.Callback}
     * implementation: method {@link SourceChangeSequenceProcessor.Callback#onSourceChangeStart()}
     * send callback for stop/pause source. And
     * {@link SourceChangeSequenceProcessor.Callback#onPathChangeFinish()} for start/resume source
     *
     * @param audioSourceId source ID
     * @param retAction     List of RequestObject formed by Arbitration
     * @see AudioSourceIdConstants
     * @see RequestObject
     */
    private boolean sourceChangeRequest(int audioSourceId, LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1016, audioSourceId);
        return mSourceChangeSequenceProcessor.sourceChange(getSequenceNumber(), audioSourceId,
                new SourceChangeSequenceProcessor.Callback() {
                    @Override
                    public void onSourceChangeStart() {
                        doActions(retAction, reasonInfo,
                                AudioModeManager.ACTION_STOP, AudioModeManager.ACTION_PAUSE);
                    }

                    @Override
                    public void onPathChangeFinish() {
                        doActions(retAction, reasonInfo,
                                AudioModeManager.ACTION_RESUME, AudioModeManager.ACTION_START);
                    }
                });
    }

    /**
     * Get Reason For Request Type
     *
     * @param type request type
     * @return reason of this action
     * @see RequestObject
     * @see AudioModeManager.Reason
     */
    @AudioModeManager.Reason
    private int reasonForRequestType(int type) {
        int reason;
        switch (type) {
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_START:
            case RequestObject.REQUEST_TYPE_SOURCE_CHANGE_END:
            case RequestObject.REQUEST_TYPE_FORCE_SOURCE_CHANGE_START:
                reason = AudioModeManager.REASON_SOURCE_CHANGE;
                break;
            case RequestObject.REQUEST_TYPE_INTERRUPT_START:
            case RequestObject.REQUEST_TYPE_INTERRUPT_STOP:
            case RequestObject.REQUEST_TYPE_INTERRUPT_CANCEL:
                reason = AudioModeManager.REASON_INTERRUPT;
                break;
            case RequestObject.REQUEST_TYPE_STOP_ALL:
                reason = AudioModeManager.REASON_SHUTDOWN;
                break;
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_OFF:
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON:
            case RequestObject.REQUEST_TYPE_AUDIO_MODE_ON_NOT_START_ENTERTAINMENT:
                reason = AudioModeManager.REASON_AUDIOMODE;
                break;
            default:
                reason = AudioModeManager.REASON_SOURCE_CHANGE;
                break;
        }
        return reason;
    }

    /**
     * Get Current Reason Info
     * Finds all Information Source and Entertainment Source ID for passed reason and returns
     * {@link AudioModeManager.ReasonInfo} with filled id fields for this sources.
     *
     * @param reason reason of this action
     * @return {@link AudioModeManager.ReasonInfo}
     * @see AudioModeManager.Reason
     */
    @NonNull
    private AudioModeManager.ReasonInfo getCurrentReasonInfo(@AudioModeManager.Reason int reason) {
        ArrayList<Integer> activeEntertainments = new ArrayList<>();
        ArrayList<Integer> activeInformations = new ArrayList<>();
        LinkedList<RequestObject> requestObjects = mAudioStateMachine.gettingRequest();

        for (RequestObject requestObject : requestObjects) {
            int audioSourceId = requestObject.getAudioSourceId();
            int audioSourceType = AudioSourceIdUtil.audioSourceTypeById(audioSourceId);
            switch (audioSourceType) {
                case AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT:
                    activeEntertainments.add(audioSourceId);
                    break;
                case AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION:
                    activeInformations.add(audioSourceId);
                    break;
                default:
                    break;
            }
        }

        AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
        reasonInfo.reason = reason;
        if (activeEntertainments.isEmpty()) {
            reasonInfo.activeEntertainment = 0;
        } else {
            reasonInfo.activeEntertainment = activeEntertainments.get(0);
        }
        reasonInfo.activeInformations = new int[activeInformations.size()];
        for (int i = 0; i < activeInformations.size(); i++) {
            reasonInfo.activeInformations[i] = activeInformations.get(i);
        }

        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1025, reasonInfo.reason,
                reasonInfo.activeEntertainment, reasonInfo.toString());
        return reasonInfo;
    }

    /**
     * Processes changed objects from retAction and calls action callbacks
     *
     * @param retAction  list of action from AudioStateMachine
     * @param reasonInfo reason information of this action
     * @see RequestObject
     * @see AudioModeManager.Reason
     */
    private void doActions(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1027, reasonInfo.reason);
        for (RequestObject requestObject : retAction) {
            if (requestObject.getChangeSource()) {
                mListener.doAction(requestObject.getCurrentStatus(),
                        requestObject.getAudioSourceId(), requestObject.getSessionId(),
                        reasonInfo, requestObject.getParameter());
            }
        }
    }

    /**
     * Processes changed objects from retAction and calls action callbacks
     * See implementation for {@link IAudioStatus#doAction(int, int, java.lang.String,
     * AudioModeManager.ReasonInfo, java.lang.Object)} in
     * {@link AudioModeService#mAudioModeConnectorCallback}
     *
     * @param retAction  list of action from AudioStateMachine
     * @param reasonInfo reason of this action
     * @param status     process actions of this status(es) only (getCurrentStatus)
     * @see RequestObject
     * @see AudioModeManager.Reason
     * @see AudioModeManager.Action
     */
    private void doActions(LinkedList<RequestObject> retAction,
            AudioModeManager.ReasonInfo reasonInfo, int... status) {
        mDLog.d(DLog.LOG_ID_AUDIOMODECONNECTOR_1028, reasonInfo.reason);
        for (RequestObject requestObject : retAction) {
            if (!requestObject.getChangeSource()) {
                continue;
            }
            int currentStatus = requestObject.getCurrentStatus();
            for (int value : status) {
                if (value == currentStatus) {
                    mListener.doAction(currentStatus, requestObject.getAudioSourceId(),
                            requestObject.getSessionId(), reasonInfo,
                            requestObject.getParameter());
                    break;
                }
            }
        }
    }

    /**
     * Method for logging of RetAction List state
     *
     * @param retAction list of action from AudioStateMachine
     * @see RequestObject
     */
    static void dumpRetActionList(LinkedList<RequestObject> retAction) {
        DLog.getInstanceForAudModeSrv().i(DLog.LOG_ID_AUDIOMODECONNECTOR_1030, retAction.size());
        for (RequestObject iterator : retAction) {
            DLog.getInstanceForAudModeSrv().i(DLog.LOG_ID_AUDIOMODECONNECTOR_1031,
                    iterator.getAudioSourceId(),
                    iterator.getCurrentStatus(),
                    iterator.getChangeSource());
        }
    }

    /**
     * Checks if Information source is present in the source list.
     *
     * @param retAction list of RequestObject objects
     * @return true if reAction contains information audio source id
     */
    private boolean listContainsInformationSource(LinkedList<RequestObject> retAction) {
        boolean contains = false;
        for (RequestObject requestObject : retAction) {
            int audioSourceId = requestObject.getAudioSourceId();
            if (AudioSourceIdUtil.audioSourceTypeById(audioSourceId)
                    == AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION) {
                contains = true;
                break;
            }
        }
        return contains;
    }

    /**
     * Checks if a changed Information source is present in the source list.
     *
     * @param retAction list of RequestObject objects
     * @return true if reAction contains changed information audio source id
     */
    private boolean listContainsChangedInformationSource(LinkedList<RequestObject> retAction) {
        boolean contains = false;
        for (RequestObject requestObject : retAction) {
            boolean isChanged = requestObject.getChangeSource();
            int audioSourceId = requestObject.getAudioSourceId();
            int type = AudioSourceIdUtil.audioSourceTypeById(audioSourceId);
            boolean isInformation = (type == AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION);

            if (isChanged && isInformation) {
                contains = true;
                break;
            }
        }
        return contains;
    }

    /**
     * Set last audio source to SourceChangeSequenceProcessor
     */
    void setLastAudioSourceId(int audioSourceId) {
        mDLog.i(DLog.LOG_ID_AUDIOMODECONNECTOR_1035, audioSourceId);
        mSourceChangeSequenceProcessor.setLastAudioSourceId(audioSourceId);
    }

    /**
     * Send notifications on force source change
     * and remove objects with current status ACTION_STOP
     *
     * @param retAction  List of RequestObject
     * @param reasonInfo Reason for entertainment and information action
     */
    @VisibleForTesting
    void forceSourceChangeStart(final int audioSourceId, final LinkedList<RequestObject> retAction,
            final AudioModeManager.ReasonInfo reasonInfo,
            final List<AudioModeManager.AudioSourceStateInfo> audioSourceStateInfo) {

        // STOP current Entertainment source
        doActions(retAction, reasonInfo, AudioModeManager.ACTION_STOP);
        // remove this action
        for (Iterator<RequestObject> iterator = retAction.iterator(); iterator.hasNext(); ) {
            RequestObject object = iterator.next();
            if (object.getCurrentStatus() == AudioModeManager.ACTION_STOP) {
                iterator.remove();
            }
        }

        sourceChangeStart(audioSourceId, retAction, reasonInfo, audioSourceStateInfo);
    }

    /*
        CACAQ-14402 (AAHSS-2798, HAC-12246 backport)
        Audio state change information
        When an information source is stopped or canceled the Audio state change notification should
        be informed from the AudioModeManager to applications which had registered the notification
        request to the manager in advance.
     */
    private List<AudioModeManager.AudioSourceStateInfo> stoppedInterruptsFrom(
            List<RequestObject> retAction) {
        List<AudioModeManager.AudioSourceStateInfo> stoppedInterrupts = new ArrayList<>();
        for (RequestObject req : retAction) {
            if (req.getCurrentStatus() == AudioModeManager.ACTION_STOP) {
                AudioModeManager.AudioSourceStateInfo sourceStateInfo = new AudioModeManager
                        .AudioSourceStateInfo();
                sourceStateInfo.audioSourceId = req.getAudioSourceId();
                sourceStateInfo.priorityType = AudioSourceIdUtil.getPriorityTypeForId(
                        sourceStateInfo.audioSourceId);
                sourceStateInfo.audioSourceType = AudioSourceIdUtil.audioSourceTypeById(
                        sourceStateInfo.audioSourceId);
                sourceStateInfo.audioSourceState = AudioModeManager.AUDIOSOURCE_STATE_STOP;
                sourceStateInfo.reason = req.getReason();
                stoppedInterrupts.add(sourceStateInfo);
            }
        }
        return stoppedInterrupts;
    }
}
