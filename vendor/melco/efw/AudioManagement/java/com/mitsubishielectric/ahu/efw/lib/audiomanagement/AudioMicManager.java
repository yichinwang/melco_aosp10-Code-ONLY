/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.media.AudioSystem;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.SystemClock;
import android.support.annotation.IntDef;
import android.support.annotation.NonNull;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicDispatcher;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioMicService;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Wrapper class for AudioMicService, exposes public API for Audio Management (Input)
 * <p>
 * Android PF Design 6.3.2 Input
 * <p>
 * AudioMicManager has the following functions:
 * <ul>
 * <li>Judgment of the priority of MIC-in usage by 1stPartyApp/AppService</li>
 * <li>Notification of request about freeing of MIC-in source to 1stPartyApp/AppService which uses
 * MIC-in source</li>
 * </ul>
 * <p>
 * AudioMicManager should be used as follows:
 * <ol>
 * <li> Bind to ExtSrvMngService with bindService() and obtain IBinder instance of
 * ExtSrvMngService (esm_ibinder).</li>
 * <li> Generate ExtSrvManager instance from the IBinder instance acquired in (1) using
 * <code>ExtSrvManager.setBinder(esm_ibinder)</code></li>
 * <li> Use ExtSrvManager instance created in (2) to acquire IBinder instance of
 * AudioMicManager:
 * <code>IBinder binder = ExtSrvManager.getInstance().getService(Const.AUDIO_MIC_MANAGER)
 * </code>
 * <li> Create IBinder Wrapper instance of F/W Services from IBinder instance acquired in (3).
 * (<code>AudioMicManager.setBinder(binder)</code></li>
 * <li> Use AudioMicManager generated in (4) to access F/W Services:
 * <code>AudioMicManager.getInstance().callSomeMethod()</code></li>
 * </ol>
 */
public final class AudioMicManager {

    /**
     * Is used to register and get IBinder instance of AudioMicManager from Extended Service Manager
     *
     * @deprecated Use Const.AUDIO_MIC_MANAGER instead
     */
    @Deprecated
    public static final String SERVICE_NAME = AudioMicManager.class.getName();

    private static final int AUDIO_MIC_REQUESTS_MAP_INITIAL_CAPACITY = 5;
    /**
     * Is used  is used for storing requests for MIC
     */
    private final SparseArray<MicRequest> mAudioMicRequestMap = new SparseArray<>(
            AUDIO_MIC_REQUESTS_MAP_INITIAL_CAPACITY);

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({EVENT_NOT_GRANTED, EVENT_GRANTED, EVENT_RELEASE_NOTIFICATION, EVENT_ERROR})
    public @interface MicChangeEvent {
    }

    /**
     * Interface for callback that receives notifications about the status of mic request
     * Every caller of requestMic must have own realization of OnMicEventListener.
     *
     * @see #requestMic(int, OnMicEventListener)
     * @see #releaseMic(int, OnMicEventListener)
     */
    public interface OnMicEventListener {

        /**
         * Mic event notification
         *
         * @param micChange see {@link #EVENT_NOT_GRANTED}, {@link #EVENT_GRANTED}
         *                  {@link #EVENT_RELEASE_NOTIFICATION} {@link #EVENT_ERROR}
         */
        void onMicEvent(@MicChangeEvent int micChange);

        default void onMicEvent(@MicChangeEvent int micChange,
                @AudioSourceIdConstants.AudioSourceId int audioSourceId) {
            onMicEvent(micChange);
        }
    }

    /**
     * MIC-In request has not been granted
     *
     * @see OnMicEventListener
     */
    public static final int EVENT_NOT_GRANTED = 0;

    /**
     * MIC-In request has been granted
     *
     * @see OnMicEventListener
     */
    public static final int EVENT_GRANTED = 1;

    /**
     * Request for app to release MIC-In for higher priority app
     *
     * @see OnMicEventListener
     */
    public static final int EVENT_RELEASE_NOTIFICATION = 2;

    /**
     * MIC-In request error
     *
     * @see OnMicEventListener
     */
    public static final int EVENT_ERROR = 3;

    /**
     * IAudioMicDispatcher is used to pass the notifications about MIC state to
     * 1stPartyApp/AppService
     */
    private final IAudioMicDispatcher mAudioMicDispatcher = new AudioMicDispatcherImpl();

    private DLog mDLog;

    private IAudioMicService mInterface;
    private static IBinder sBinder;
    private static AudioMicManager sInstance;
    private static final long CHECK_INPUT_PERIOD_MS = 2000;

    private AudioMicManager(IBinder iBinder) {
        if (iBinder == null) {
            throw new IllegalStateException("Call setBinder() before getInstance()");
        }
        mDLog = DLog.getInstanceForAudMicMgr();
        mDLog.d(DLog.LOG_ID_AUDIOMICMANAGER_17001, Process.myPid());
        mInterface = IAudioMicService.Stub.asInterface(iBinder);
    }

    /**
     * Is used to get instance of AudioMicManager
     * Can be called only after IBinder instance is set with {@link #setBinder(IBinder)}
     *
     * @return singleton instance of AudioMicManager
     */
    public static synchronized AudioMicManager getInstance() {
        if (sInstance == null) {
            sInstance = new AudioMicManager(sBinder);
        }
        DLog.getInstanceForAudMicMgr().i(DLog.LOG_ID_AUDIOMICMANAGER_17018, Process.myPid());
        return sInstance;
    }

    /**
     * Set IBinder instance to Melco Service prior using of any other methods
     *
     * @param iBinder IBinder instance of AudioMicManager acquired from Extended Service Manager
     */
    public static synchronized void setBinder(@NonNull IBinder iBinder) {
        DLog.getInstanceForAudMicMgr().i(DLog.LOG_ID_AUDIOMICMANAGER_17019, Process.myPid());
        sBinder = iBinder;
        sInstance = null;
    }

    /**
     * Used for storing information about requestMic
     */
    private static class MicRequest {
        @NonNull
        private final OnMicEventListener mListener;
        private final String mListenerString;

        MicRequest(@NonNull OnMicEventListener listener, String listenerString) {
            mListener = listener;
            mListenerString = listenerString;
        }

        @NonNull
        public OnMicEventListener getListener() {
            return mListener;
        }

        @NonNull
            /* default */ String getListenerString() {
            return mListenerString;
        }
    }

    private MicRequest findMicRequest(int id) {
        synchronized (mAudioMicRequestMap) {
            return mAudioMicRequestMap.get(id);
        }
    }

    /**
     * Register MicRequest in requests map that contains OnMicEventListeners
     *
     * @param micRequest MicRequest with listener that will be added to requests map
     * @return generated key for this MicRequest
     */
    private int registerAudioMicRequest(MicRequest micRequest) {
        mDLog.d(DLog.LOG_ID_AUDIOMICMANAGER_17005);
        int key = getIdForAudioMicListener(micRequest.getListenerString());
        synchronized (mAudioMicRequestMap) {
            mAudioMicRequestMap.put(key, micRequest);
        }
        return key;
    }

    private void unregisterAudioMicRequest(int id) {
        mDLog.d(DLog.LOG_ID_AUDIOMICMANAGER_17006);
        synchronized (mAudioMicRequestMap) {
            mAudioMicRequestMap.remove(id);
        }
    }

    private int getIdForAudioMicListener(String listenerString) {
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17009);
        return (this.toString() + listenerString).hashCode();
    }

    /**
     * Request MIC-In
     * <p>
     * Android PF Design 6.3.2.3 Audio input source control
     *
     * @param audioSourceId AudioSourceId of requesting app
     * @param listener      listener receives notifications about request result
     * @see #releaseMic(int, OnMicEventListener)
     * @see #EVENT_NOT_GRANTED
     * @see #EVENT_GRANTED
     * @see #EVENT_RELEASE_NOTIFICATION
     * @see #EVENT_ERROR
     */
    public void requestMic(int audioSourceId, @NonNull OnMicEventListener listener) {
        final String listenerString = makeListenerString(audioSourceId, listener);
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17010, Process.myPid(), audioSourceId, listenerString);
        try {
            synchronized (this) {
                int id = registerAudioMicRequest(new MicRequest(listener, listenerString));
                mInterface.requestMic(audioSourceId, mAudioMicDispatcher, id);
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMICMANAGER_17012, Process.myPid(), e);
        }
    }

    /**
     * Release MIC-In
     * <p>
     * Android PF Design 6.3.2.3 Audio input source control
     *
     * @param audioSourceId AudioSourceId of requesting app
     * @param listener      used for identifying the request (should be the same
     *                      instance that was passed to
     *                      {@link #requestMic(int, OnMicEventListener)})
     * @see #requestMic(int, OnMicEventListener)
     * @see #EVENT_NOT_GRANTED
     * @see #EVENT_GRANTED
     * @see #EVENT_RELEASE_NOTIFICATION
     * @see #EVENT_ERROR
     * @throws IllegalStateException if trying to release already released audio source ID
     */
    public void releaseMic(int audioSourceId, @NonNull OnMicEventListener listener) {
        final String listenerString = makeListenerString(audioSourceId, listener);
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17013, Process.myPid(), audioSourceId, listenerString);
        try {
            int id = getIdForAudioMicListener(listenerString);
            MicRequest request = findMicRequest(id);
            if (request != null) {
                mInterface.releaseMic(audioSourceId, mAudioMicDispatcher, id);
            } else {
                throw (new IllegalStateException(
                        "Trying to release not requested or already released Mic"));
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMICMANAGER_17014, Process.myPid(), e);
        }
    }

    /**
     * Request Input Stream Check
     * <p>
     * Reflect the status of Microphone Input. CarPlay/AA application need
     * to know the timing of MIC open exactly because CarPlay/AA application
     * notifies the timing to iPhone/Smartphone.
     *
     * @return Return <code>true</code>TRUE if Microphone Stream is opened or
     *                <code>false</code> in case of timeout occurred.
     * @throws InterruptedException In case Thread.sleep is interrupted
     */
    public boolean inputStreamCheck() throws InterruptedException {
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17021, Process.myPid());
        long timeout = SystemClock.elapsedRealtime() + CHECK_INPUT_PERIOD_MS;
        String state = AudioSystem.getParameters("AUDIO_SIGNAL_PROCESSING_MIC_OPEN");

        while (SystemClock.elapsedRealtime() < timeout &&
                !state.equals("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true")) {
            Thread.sleep(10);
            state = AudioSystem.getParameters("AUDIO_SIGNAL_PROCESSING_MIC_OPEN");
        }

        boolean result = state.equals("AUDIO_SIGNAL_PROCESSING_MIC_OPEN=true");
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17022, Process.myPid(), result);
        return result;
    }

    /**
     * Set option for audioSourceId to be transient
     * <p>
     * Enable or disable transient release of MIC-in for given audio source ID
     *
     * @param audioSourceId AudioSourceId of requesting app
     * @param state         true - transient release, false - permanent release
     * @see HAC-109, HAC-203
     */
    public void setTransient(int audioSourceId, boolean state) {
        mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17024, Process.myPid(), audioSourceId, state);
        try {
            synchronized (this) {
                mInterface.setTransient(audioSourceId, state);
            }
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMICMANAGER_17023, Process.myPid(), e);
        }
    }

    private class AudioMicDispatcherImpl extends IAudioMicDispatcher.Stub {
        /**
         * Method for dispatching notifications from AudioMicService to AudioMicManager
         *
         * @param micChange the type of notification see #EVENT_NOT_GRANTED
         * @param clientId  the Id of MicRequest record using getIdForAudioMicListener
         */
        @Override
        public void dispatchAudioMicChange(int micChange, int clientId, int audioSourceId) {
            synchronized (this) {
                mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17002, Process.myPid(), micChange, clientId);
                final MicRequest micRequest = findMicRequest(clientId);
                if (micRequest != null) {
                    final OnMicEventListener listener = micRequest.getListener();
                    try {
                        listener.onMicEvent(micChange, audioSourceId);
                        mDLog.d(DLog.LOG_ID_AUDIOMICMANAGER_17003);
                    } catch (RuntimeException e) {
                        mDLog.w(DLog.LOG_ID_AUDIOMICMANAGER_17020, Process.myPid(),
                                DLog.getErrorTypeFromException(e),
                                DLog.getErrorLineFromException(e),
                                DLog.getErrorClassFromException(e),
                                DLog.getErrorPackageFromException(e));
                    }
                    if (micChange == EVENT_ERROR || micChange == EVENT_NOT_GRANTED) {
                        unregisterAudioMicRequest(clientId);
                    }
                } else {
                    mDLog.w(DLog.LOG_ID_AUDIOMICMANAGER_17004, Process.myPid());
                }
            }
        }

        /**
         * Method for receiving notifications from AudioMicService to AudioMicManager
         * about release Mic situations
         *
         * @param isPermanent is releseMic was permanent(true) or transient(false)
         * @param clientId    the Id of MicRequest record using getIdForAudioMicListener
         */
        @Override
        public void dispatchReleaseMic(boolean isPermanent, int clientId) {
            synchronized (this) {
                mDLog.i(DLog.LOG_ID_AUDIOMICMANAGER_17025, Process.myPid(), isPermanent, clientId);
                if (isPermanent) {
                    final MicRequest micRequest = findMicRequest(clientId);
                    if (micRequest != null) {
                        unregisterAudioMicRequest(clientId);
                    }
                }
            }
        }
    }

    /**
     * Helper method that generate unique string for mic request
     *
      * @param audioSourceId
     * @param listener
     * @return
     */
    private String makeListenerString(int audioSourceId, @NonNull OnMicEventListener listener) {
        return listener.toString() + ':' + audioSourceId + ":" + Process.myPid();
    }
}
