/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.support.annotation.IntDef;
import android.support.annotation.IntRange;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingMicMuteChangedCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioSignalProcessingService;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements Audio Management (signal processing) (Wrapper class)
 * <p>
 * Android PF Design 6.3.3 Audio signal processing
 * <p>
 * AudioSignalProcessingService has the following functions:
 * <ul>
 * <li>Setting/Getting of Microphone volume</li>
 * <li>Setting mute of Microphone</li>
 * <li>Starting/Stopping of audio signal processing</li>
 * <li>Setting the mode of HF</li>
 * <li>Setting/Getting the data of configuration</li>
 * <li>Setting the debug data</li>
 * </ul>
 * <p>
 * AudioSignalProcessingService should be used as follows:
 * <ol>
 * <li> Bind to ExtSrvMngService with bindService() and obtain IBinder instance of
 * ExtSrvMngService (esm_ibinder).</li>
 * <li> Generate ExtSrvManager instance from the IBinder instance acquired in (1) using
 * <code>ExtSrvManager.setBinder(esm_ibinder)</code></li>
 * <li> Use ExtSrvManager instance created in (2) to acquire IBinder instance of
 * AudioSignalProcessingService:
 * <code>IBinder binder = ExtSrvManager.getInstance().getService(Const
 * .AUDIO_SIGNAL_PROCESSING_SERVICE)</code>
 * <li> Create IBinder Wrapper instance of F/W Services from IBinder instance acquired in (3).
 * (<code>AudioSignalProcessingService.setBinder(binder)</code></li>
 * <li> Use AudioSignalProcessingService generated in (4) to access F/W Services:
 * <code>AudioSignalProcessingService.getInstance().callSomeMethod()</code></li>
 * </ol>
 */
public final class AudioSignalProcessingService {

    /**
     * Usecase for audio signal processing.
     * Passes to audio signal processing extension when {@link #start()} calls
     * @see #setMode(int useCase, int samplingRate)
     */
    private int mUseCase;

    /**
     * Sample rate for audio signal processing.
     * Passes to audio signal processing extension when {@link #start()} calls
     * @see #setMode(int useCase, int samplingRate)
     */
    private int mSampling;

    /**
     * Config data for audio signal processing.
     * Passes to audio signal processing extension when {@link #start()} calls
     * @see #setConfigData(String id)
     */
    private String mId = null;

    private final List<OnMicMuteStateChangedListener> mOnMicMuteStateListeners = new ArrayList<>();

    /**
     * Mic mute state listener to get notification from AudioSignalProcessingImp
     */
    private IAudioSignalProcessingMicMuteChangedCallback mMicMuteChangedCallback =
            new IAudioSignalProcessingMicMuteChangedCallback.Stub() {
                @Override
                public void onMicMuteStateChanged(@MicInMuteState int micMuteState) {
                    mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19029, Process.myPid(),
                            micMuteState);
                    synchronized (mOnMicMuteStateListeners) {
                        for (OnMicMuteStateChangedListener listener : mOnMicMuteStateListeners) {
                            try {
                                listener.onMicMuteStateChanged(micMuteState);
                            } catch (RuntimeException e) {
                                mDLog.e(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19028,
                                        Process.myPid(),
                                        DLog.getErrorTypeFromException(e),
                                        DLog.getErrorLineFromException(e),
                                        DLog.getErrorClassFromException(e),
                                        DLog.getErrorPackageFromException(e));
                            }
                        }
                    }
                }
            };

    /**
     * Is used to register and get IBinder instance of AudioSignalProcessingService from Extended
     * Service Manager
     *
     * @deprecated Use Const.AUDIO_SIGNAL_PROCESSING_SERVICE instead
     */
    @Deprecated
    public static final String SERVICE_NAME = AudioSignalProcessingService.class.getName();

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({USECASE_BLUETOOTH,
            USECASE_CARPLAY,
            USECASE_MIC_ONLY,
            USECASE_ECALL_EAVB,
            USECASE_ECALL_USB,
            USECASE_ALEXA_VR,
            USECASE_ALEXA_CALL})
    public @interface UseCase {
    }

    /**
     * Use case: Bluetooth HF
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_BLUETOOTH = 0;

    /**
     * Use case: CarPlay
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_CARPLAY = 1;

    /**
     * Use case: Android Auto VR
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_MIC_ONLY = 2;

    /**
     * Use case: EAVB eCall
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_ECALL_EAVB = 3;

    /**
     * Use case: E-Call USB
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_ECALL_USB = 4;

    /**
     * Use case: Alexa VR
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_ALEXA_VR = 5;

    /**
     * Use case: Alexa CALL
     *
     * @see #setMode(int, int)
     */
    public static final int USECASE_ALEXA_CALL = 6;

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({SAMPLING_8000, SAMPLING_16000, SAMPLING_24000, SAMPLING_32000, SAMPLING_48000})
    public @interface SamplingRate {
    }

    /**
     * Audio Sampling Rate 8 kHz
     *
     * @see #setMode(int, int)
     */
    public static final int SAMPLING_8000 = 0;

    /**
     * Audio Sampling Rate 16 kHz
     *
     * @see #setMode(int, int)
     */
    public static final int SAMPLING_16000 = 1;

    /**
     * Audio Sampling Rate 24 kHz
     *
     * @see #setMode(int, int)
     */
    public static final int SAMPLING_24000 = 2;

    /**
     * Audio Sampling Rate 32 kHz
     *
     * @see #setMode(int, int)
     */
    public static final int SAMPLING_32000 = 3;

    /**
     * Audio Sampling Rate 48 kHz
     *
     * @see #setMode(int, int)
     */
    public static final int SAMPLING_48000 = 4;

    @IntDef({MIC_MUTE_STATE_OFF, MIC_MUTE_STATE_ON, MIC_MUTE_STATE_TOGGLE})
    public @interface MicInMuteState {
    }

    /**
     * Mic in mute state is off - microphone is not muted
     *
     * @see AudioSignalProcessingService.OnMicMuteStateChangedListener
     */
    public static final int MIC_MUTE_STATE_OFF = 0;

    /**
     * Mic in mute state is on - microphone is muted
     *
     * @see AudioSignalProcessingService.OnMicMuteStateChangedListener
     */
    public static final int MIC_MUTE_STATE_ON = 1;

    /**
     * The mic mute state should be changed on the app side
     *
     * @see AudioSignalProcessingService.OnMicMuteStateChangedListener
     */
    public static final int MIC_MUTE_STATE_TOGGLE = 2;

    private DLog mDLog;

    private IAudioSignalProcessingService mInterface;
    private static IBinder sBinder;
    private static AudioSignalProcessingService sInstance;

    private AudioSignalProcessingService(IBinder iBinder) {
        if (iBinder == null) {
            throw new IllegalStateException("Call setBinder() before getInstance()");
        }
        mDLog = DLog.getInstanceForSigProcMgr();
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19001, Process.myPid());
        mInterface = IAudioSignalProcessingService.Stub.asInterface(iBinder);
    }

    /**
     * Register IAudioSignalProcessingMicMuteChangedCallback in AudioSignalProcessingImp to get
     * notification about changed mic mute state
     */
    private void registerOnMicMuteStateListenerCallback() {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902A, Process.myPid());
        try {
            mInterface.registerOnMicMuteStateListener(mMicMuteChangedCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902B, Process.myPid(), e);
        }
    }

    /**
     * Unregister IAudioSignalProcessingMicMuteChangedCallback from AudioSignalProcessingImp to stop
     * getting notification about changed mic mute state
     */
    private void unregisterOnMicMuteStateListenerCallback() {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902C, Process.myPid());
        try {
            mInterface.unregisterOnMicMuteStateListener(mMicMuteChangedCallback);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902D, Process.myPid(), e);
        }
    }

    /**
     * Get singleton instance of this class
     * Can be called only after IBinder instance is set with {@link #setBinder(IBinder)}
     *
     * @return instance of AudioSignalProcessingService
     */
    public static synchronized AudioSignalProcessingService getInstance() {
        if (sInstance == null) {
            sInstance = new AudioSignalProcessingService(sBinder);
        }
        DLog.getInstanceForSigProcMgr().i(
                DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19026, Process.myPid());
        return sInstance;
    }

    /**
     * Set IBinder instance to Melco Service prior using of any other methods
     *
     * @param iBinder IBinder instance of AudioSignalProcessingService acquired from Extended
     *                Service Manager
     */
    public static synchronized void setBinder(@NonNull IBinder iBinder) {
        DLog.getInstanceForSigProcMgr().i(
                DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19027, Process.myPid());
        sBinder = iBinder;
        sInstance = null;
    }

    /**
     * Interface for a callback that receives notifications about microphone mute state changes
     *
     * @see #registerOnMicMuteStateListener(OnMicMuteStateChangedListener)
     * @see #unregisterOnMicMuteStateListener(OnMicMuteStateChangedListener)
     */
    public interface OnMicMuteStateChangedListener {
        void onMicMuteStateChanged(@MicInMuteState int micMuteState);
    }

    /**
     * Register listener of mic mute state notification.
     *
     * @param listener mic mute state listener
     */
    public void registerOnMicMuteStateListener(@NonNull OnMicMuteStateChangedListener listener) {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902E, Process.myPid());
        synchronized (mOnMicMuteStateListeners) {
            if (mOnMicMuteStateListeners.isEmpty()) {
                registerOnMicMuteStateListenerCallback();
            }
            mOnMicMuteStateListeners.add(listener);
        }
    }

    /**
     * Unregister listener of mic mute state notification.
     *
     * @param listener mic mute state listener that should be unregistered
     */
    public void unregisterOnMicMuteStateListener(@NonNull OnMicMuteStateChangedListener listener) {
        mDLog.d(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_1902F, Process.myPid());
        synchronized (mOnMicMuteStateListeners) {
            mOnMicMuteStateListeners.remove(listener);
            if (mOnMicMuteStateListeners.isEmpty()) {
                unregisterOnMicMuteStateListenerCallback();
            }
        }
    }

    /**
     * Start signal processing
     */
    public void start() {
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19002, Process.myPid());
        try {
            mInterface.start(mUseCase, mSampling, mId);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19003, Process.myPid(), e);
        }
    }

    /**
     * Stop signal processing
     */
    public void stop() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19004, Process.myPid());
        try {
            mInterface.stop(mUseCase);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19005, Process.myPid(), e);
        }
    }

    /**
     * Enable signal processing
     */
    public void enable() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19006, Process.myPid());
        try {
            mInterface.enable();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19007, Process.myPid(), e);
        }
    }

    /**
     * Disable signal processing (pass-through mode)
     */
    public void disable() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19008, Process.myPid());
        try {
            mInterface.disable();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19009, Process.myPid(), e);
        }
    }

    /**
     * Set configuration data of signal processing library
     *
     * @param id of file with the scd data, the default data with is loaded with
     *           AudioSignalProcessingDaemon is id's: (SSE_AA_VR.scd, SSE_BT_HF_WB.scd,
     *           SSE_CP_FT.scd, SSE_CP_FT_32k.scd, SSE_CP_FT_48k.scd, SSE_CP_Siri.scd,
     *           SSE_CP_Tel_NB.scd, SSE_CP_Tel_NB_16k.scd, SSE_CP_Tel_NB_24k.scd,
     *           SSE_CP_Tel_NB_32k.scd, SSE_CP_Tel_NB_48k.scd, SSE_CP_Tel_WB.scd,
     *           SSE_CP_Tel_WB_24k.scd, SSE_CP_Tel_WB_32k.scd, SSE_CP_Tel_WB_48k.scd,
     *           SSE_CP_Tel_SWB.scd, SSE_CP_Tel_SWB_48k.scd, SSE_CP_Tel_FB.scd,
     *           SSE_NV_VR.scd, SSE_ECALL_16K.scd)
     */
    public void setConfigData(String id) {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19010, Process.myPid(), id);
        mId = id;
    }

    /**
     * Start signal processing debug service
     */
    public void startAudioSignalProcessingDebugService() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19012, Process.myPid());
        try {
            mInterface.startAudioSignalProcessingDebugService();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19013, Process.myPid(), e);
        }
    }

    /**
     * Stop signal processing debug service
     */
    public void stopAudioSignalProcessingDebugService() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19014, Process.myPid());
        try {
            mInterface.stopAudioSignalProcessingDebugService();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19015, Process.myPid(), e);
        }
    }

    /**
     * Enable/disable MIC mute
     *
     * @param muteState <code>true</code> to enable mute
     */
    public void setMicMute(boolean muteState) {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19016, Process.myPid());
        try {
            mInterface.setMicMute(muteState);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19017, Process.myPid(), e);
        }
    }

    /**
     * Request current MIC mute state
     *
     * @return current MIC mute state (true - mute is on)
     */
    public boolean getMicMute() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19018, Process.myPid());
        boolean micMuteState = false;
        try {
            micMuteState = mInterface.getMicMute();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19019, Process.myPid(), e);
        }
        return micMuteState;
    }

    /**
     * Set MIC gain value
     *
     * @param gainValue range -20..20, default is 0
     */
    public void setMicGain(@IntRange(from = -20, to = 20) int gainValue) {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19020, Process.myPid(), gainValue);
        try {
            mInterface.setMicGain(gainValue);
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19021, Process.myPid(), e);
        }
    }

    /**
     * Get current MIC gain value
     *
     * @return current gain value (-20..20)
     */
    @IntRange(from = -20, to = 20)
    public int getMicGain() {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19022, Process.myPid());
        int micGain = 0;
        try {
            micGain = mInterface.getMicGain();
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19023, Process.myPid(), e);
        }
        return micGain;
    }

    /**
     * Set usecase and sampling rate for audio signal processing
     *
     * @param useCase      usecase Bluetooth or Carplay
     * @param samplingRate sampling rate
     */
    public void setMode(@UseCase int useCase, @SamplingRate int samplingRate) {
        mDLog.i(DLog.LOG_ID_AUDIOSIGNALPROCESSINGSERVICE_19024,
                Process.myPid(), useCase, samplingRate);
        mUseCase = useCase;
        mSampling = samplingRate;
    }
}
