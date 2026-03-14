//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.mitsubishielectric.ahu.efw.lib.audiomanagement;

import android.media.AudioAttributes;
import android.media.AudioAttributes.Builder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import android.os.RemoteException;

import androidx.annotation.IntRange;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceAudioSourceStateInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEndPointNotificationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeNotificationCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback.Stub;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;

public final class AudioModeManager {
    public static final int ACTION_START = 0;
    public static final int ACTION_STOP = 1;
    public static final int ALERT_TYPE_1 = 0;
    public static final int ALERT_TYPE_4 = 3;

    public static final int MUTE_OFF = 0;
    public static final int MUTE_ON = 1;
    @Deprecated
    public static final String SERVICE_NAME = AudioModeManager.class.getName();
    public static final int VOLUME_GROUP_ENTERTAINMENT = 0;
    private static IBinder sBinder;
    private static AudioModeManager sInstance;
    private IAudioModeServiceIntegerCallback mAlertEventCallback;

    private final ConcurrentHashMap<String, AudioModeManager.AudioModeRequest> mAudioModeRequestMap = new ConcurrentHashMap();
    private final IAudioModeServiceEntertainmentCallback mAudioModeServiceEntertainmentCallback = new Stub() {
        public void dispatchAction(int var1, String var2, int var3, AudioModeManager.ReasonInfo var4) throws RemoteException {

        }

        public void unregisterEntertainmentRequest(String var1) throws RemoteException {


        }
    };
    private final IAudioModeServiceInformationCallback mAudioModeServiceInformationCallback = new com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback.Stub() {
        public void dispatchAction(int var1, String var2, int var3, AudioModeManager.ReasonInfo var4) throws RemoteException {

        }
    };
    private final IAudioModeServiceTACallback mAudioModeServiceTACallback = new com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback.Stub() {
        public void dispatchAction(int var1, String var2, int var3, AudioModeManager.ReasonInfo var4) throws RemoteException {

        }
    };
    private final List<AudioModeManager.OnAudioSourceStateListener> mAudioSourceStateListeners = new ArrayList();
    private IAudioModeServiceIntegerCallback mConfirmationToneEventCallback;
    private final List<AudioModeManager.OnConfirmationToneStateListener> mConfirmationToneListeners = new ArrayList();
    private DLog mDLog;
    private IAudioModeServiceEndPointNotificationCallback mEndPointNotificationCallback;
    private final Object mEndPointServiceResponseLock = new Object();
    private boolean mEndPointServiceResponseReceived = false;
    private IAudioModeService mInterface;
    private final List<AudioModeManager.OnEntertainmentMuteStateListener> mMuteStateListeners = new ArrayList();
    private AudioModeManager.OnEndPointStreamChangeListener mOnEndPointStreamChangeListener = null;
    private final IAudioModeServiceIntegerCallback mOnSurroundSoundAvailableListener = new com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback.Stub() {
        public void onFailure(String var1) {
            AudioModeManager.this.mDLog.i(98878, new Object[]{Process.myPid(), var1});
        }

        public void onSuccess(int var1) {
            AudioModeManager.this.mDLog.i(98877, new Object[]{Process.myPid(), var1});
            Iterator var2 = AudioModeManager.this.mSurroundSoundAvailableCallbacks.iterator();

            while(var2.hasNext()) {
                ((AudioModeManager.Callback)var2.next()).onResponse((Throwable)null, var1);
            }

        }
    };
    private final List<AudioModeManager.OnRingtoneMuteStateListener> mRingtoneMuteStateListeners = new ArrayList();
    private final Object mServiceAlertLock = new Object();
    private IAudioModeServiceAudioSourceStateInfoCallback mServiceAudioSourceStateInfoCallback;
    private final Object mServiceAudioSourceStateInfoLock = new Object();
    private final Object mServiceConfirmationToneLock = new Object();
    private IAudioModeServiceIntegerCallback mServiceIntegerCallback;
    private final Object mServiceIntegerLock = new Object();
    private IAudioModeServiceIntegerCallback mServiceRingtoneMuteStateCallback;
    private final Object mServiceRingtoneMuteStateLock = new Object();
    private final Object mServiceSignalSourceLock = new Object();
    private IAudioModeServiceVolumeNotificationCallback mServiceVolumeNotificationCallback;
    private final Object mServiceVolumeNotificationLock = new Object();
    private IAudioModeServiceIntegerCallback mSignalSourceEventCallback;
    private final List<AudioModeManager.OnSignalSourceStateListener> mSignalSourceListeners = new ArrayList();
    private final ConcurrentLinkedDeque<AudioModeManager.Callback<Integer>> mSurroundSoundAvailableCallbacks = new ConcurrentLinkedDeque();
    private final Object mSurroundSoundLock = new Object();
    private final List<AudioModeManager.OnVolumeExtendedStateListener> mVolumeExtendedStateListeners = new ArrayList();
    private final List<AudioModeManager.OnVolumeStateListener> mVolumeStateListeners = new ArrayList();

    private AudioModeManager(IBinder var1) {
        if (var1 != null) {
            this.mDLog = DLog.getInstanceForAudModeMgr();
            this.mDLog.i(98305, new Object[]{Process.myPid()});
            this.mInterface = com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeService.Stub.asInterface(var1);
        } else {
            throw new IllegalStateException("Call setBinder() before getInstance()");
        }
    }


    public static AudioModeManager getInstance() {
        synchronized(AudioModeManager.class){}

        AudioModeManager var0;
        try {
            if (sInstance == null) {
                var0 = new AudioModeManager(sBinder);
                sInstance = var0;
            }

            DLog.getInstanceForAudModeMgr().i(98611, new Object[]{Process.myPid()});
            var0 = sInstance;
        } finally {
            ;
        }

        return var0;
    }

    private void registerAudioIdRequest(AudioModeManager.AudioModeRequest var1) {
        String var2 = var1.getKeyId();
        this.mAudioModeRequestMap.put(var2, var1);
    }

    public static void setBinder(@NonNull IBinder var0) {
        synchronized(AudioModeManager.class){}

        try {
            DLog.getInstanceForAudModeMgr().i(98561, new Object[]{Process.myPid()});
            sBinder = var0;
            sInstance = null;
        } finally {
            ;
        }

    }

    public void cancelInterrupt(int var1) {
        this.mDLog.i(98368, new Object[]{Process.myPid(), var1});

        try {
            this.mInterface.cancelInterrupt(var1);
        } catch (RemoteException var3) {
            this.mDLog.w(98369, new Object[]{Process.myPid(), var3});
        }

    }

    public int getArbitrationTableCondition(int var1, int var2) {
        this.mDLog.i(98456, new Object[]{Process.myPid()});
        byte var3 = 0;

        try {
            var1 = this.mInterface.getArbitrationTableCondition(var1, var2);
        } catch (RemoteException var5) {
            this.mDLog.w(98457, new Object[]{Process.myPid(), var5});
            var1 = var3;
        }

        this.mDLog.i(98560, new Object[]{Process.myPid(), var1});
        return var1;
    }

    @NonNull
    public AudioAttributes getAudioAttributes(int var1) {
        Builder var2 = new Builder();
        return var2.build();
    }

    @NonNull
    public List<AudioModeManager.AudioSourceStateInfo> getAudioSourceStateInfo() {
        Object var1 = new ArrayList();

        List var2;

        return (List)var1;
    }

    public void playAlert(int var1) {
        try {
            this.mInterface.requestEntertainmentAndInformationAlertsPlay(var1);
        } catch (RemoteException var3) {

        }

    }

    public void playConfirmationTone(int var1) {

        try {
            this.mInterface.requestConfirmationPlayTone(var1);
        } catch (RemoteException var3) {

        }

    }

    public void registerAlertEventCallback(@NonNull AudioModeManager.OnAlertStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerConfirmationToneEventCallback(@NonNull AudioModeManager.OnConfirmationToneStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnAudioSourceStateListener(@NonNull AudioModeManager.OnAudioSourceStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnEndPointStreamChangeListener(@NonNull AudioModeManager.OnEndPointStreamChangeListener var1) {

    }

    public void registerOnEntertainmentMuteStateChangeListener(@NonNull AudioModeManager.OnEntertainmentMuteStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnRingtoneMuteStateListener(@NonNull AudioModeManager.OnRingtoneMuteStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnSurroundSoundAvailableListener(@NonNull AudioModeManager.Callback<Integer> param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnVolumeChangeListener(@NonNull AudioModeManager.OnVolumeExtendedStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerOnVolumeChangeListener(@NonNull AudioModeManager.OnVolumeStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void registerSignalSourceEventCallback(@NonNull AudioModeManager.OnSignalSourceStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void requestAudioModeState(@NonNull final AudioModeManager.Callback<Integer> var1) {

    }

    public void requestAudioSetting(@NonNull final AudioModeManager.Callback<AudioModeManager.AudioSettings> var1) {

    }

    public void requestChangeAudioSetting(int var1, int var2, @NonNull final AudioModeManager.Callback<Void> var3) {

    }

    public void requestChangeEntertainmentMute(int var1) {

    }

    public void requestChangeRingtoneMute(int var1) {

    }

    public void requestChangeVolume(int var1, int var2) {

    }

    public void requestEntertainmentMuteState(@NonNull final AudioModeManager.Callback<Integer> var1) {

    }

    public void requestForceSourceChangeStart(int var1, AudioModeManager.OnEntertainmentActionListener var2) {

    }

    public void requestIgnoringVolumeChange(int var1, int var2, @NonNull final AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> var3) {

    }

    public void requestLastAudio(@NonNull final AudioModeManager.Callback<Integer> var1) {

    }

    public void requestSourceChangeStart(int var1, @NonNull AudioModeManager.OnEntertainmentActionListener var2) {

    }

    public void requestSurroundSoundAvailable(@NonNull final AudioModeManager.Callback<Integer> var1) {

    }

    public void requestTACancel() {

    }

    public void requestTAEnd(int var1, @NonNull AudioModeManager.OnTAActionListener var2) {

    }

    public void requestTAStart(int var1, @NonNull AudioModeManager.OnTAActionListener var2) {

    }

    public void requestVolume(@NonNull final AudioModeManager.Callback<AudioModeManager.VolumeInfo> var1) {

    }

    public void setArbitrationTableCondition(int var1, int var2, int var3) {

    }

    public int setEndPointStreamChangeResult(int var1) {
        return 0;
    }

    public void startInterrupt(int var1, @NonNull AudioModeManager.OnInformationActionListener var2) {

    }

    public void stopInterrupt(int var1, @NonNull AudioModeManager.OnInformationActionListener var2) {

    }

    public void unregisterAlertEventCallback(@NonNull AudioModeManager.OnAlertStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterConfirmationToneEventCallback(@NonNull AudioModeManager.OnConfirmationToneStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnAudioSourceStateListener(@NonNull AudioModeManager.OnAudioSourceStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnEndPointStreamChangeListener(@NonNull AudioModeManager.OnEndPointStreamChangeListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnEntertainmentMuteStateChangeListener(@NonNull AudioModeManager.OnEntertainmentMuteStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnRingtoneMuteStateListener(@NonNull AudioModeManager.OnRingtoneMuteStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnSurroundSoundAvailableListener(@NonNull AudioModeManager.Callback<Integer> param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnVolumeChangeListener(@NonNull AudioModeManager.OnVolumeExtendedStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterOnVolumeChangeListener(@NonNull AudioModeManager.OnVolumeStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    public void unregisterSignalSourceEventCallback(@NonNull AudioModeManager.OnSignalSourceStateListener param1) {
        // $FF: Couldn't be decompiled
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface Action {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AlertType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface ArbitrationCondition {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface ArbitrationType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioMode {
    }

    private static class AudioModeRequest {
        private final int mAudioSourceId;
        private final AtomicInteger mCurrentAction = new AtomicInteger(-1);
        private AudioModeManager.OnEntertainmentActionListener mEntListener;
        private AudioModeManager.OnInformationActionListener mInfoListener;
        private String mKeyId;
        private int mRequestsCount = 1;
        private AudioModeManager.OnTAActionListener mTAListener;

        AudioModeRequest(int var1, AudioModeManager.OnEntertainmentActionListener var2, String var3) {
            this.mAudioSourceId = var1;
            this.mEntListener = var2;
            this.mKeyId = var3;
        }

        AudioModeRequest(int var1, AudioModeManager.OnInformationActionListener var2, String var3) {
            this.mAudioSourceId = var1;
            this.mInfoListener = var2;
            this.mKeyId = var3;
        }

        AudioModeRequest(int var1, AudioModeManager.OnTAActionListener var2, String var3) {
            this.mAudioSourceId = var1;
            this.mTAListener = var2;
            this.mKeyId = var3;
        }

        public void decreaseCounter() {
            --this.mRequestsCount;
        }

        public int getAudioSourceId() {
            DLog.getInstanceForAudModeMgr().d(98600, new Object[]{Process.myPid(), this.mAudioSourceId});
            return this.mAudioSourceId;
        }

        public int getCounter() {
            return this.mRequestsCount;
        }

        public int getCurrentAction() {
            return this.mCurrentAction.get();
        }

        public AudioModeManager.OnEntertainmentActionListener getEntListener() {
            return this.mEntListener;
        }

        public AudioModeManager.OnInformationActionListener getInfoListener() {
            return this.mInfoListener;
        }

        public String getKeyId() {
            return this.mKeyId;
        }

        public AudioModeManager.OnTAActionListener getTAListener() {
            return this.mTAListener;
        }

        public void increaseCounter() {
            ++this.mRequestsCount;
        }

        public void setCurrentAction(int var1) {
            this.mCurrentAction.set(var1);
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSetting {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(
        from = -3L,
        to = 3L
    )
    public @interface AudioSettingAuxVolumeOffset {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(
        from = -9L,
        to = 9L
    )
    public @interface AudioSettingRange {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSettingSpeedAdjVolume {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSettingValue {
    }

    public static final class AudioSettings implements Parcelable {
        public static final Creator<AudioModeManager.AudioSettings> CREATOR = new Creator<AudioModeManager.AudioSettings>() {
            public AudioModeManager.AudioSettings createFromParcel(Parcel var1) {
                DLog.getInstanceForAudModeMgr().d(98593, new Object[]{Process.myPid()});
                return new AudioModeManager.AudioSettings(var1);
            }

            public AudioModeManager.AudioSettings[] newArray(int var1) {
                DLog.getInstanceForAudModeMgr().d(98594, new Object[]{Process.myPid(), var1});
                return new AudioModeManager.AudioSettings[var1];
            }
        };
        public int auxVolumeOffset;
        public int auxVolumePresent;
        public int balance;
        public int balancePresent;
        public int equalizerBass;
        public int equalizerBassPresent;
        public int equalizerMid;
        public int equalizerMidPresent;
        public int equalizerTreble;
        public int equalizerTreblePresent;
        public int fade;
        public int fadePresent;
        public int loudnessEnabled;
        public int loudnessPresent;
        public int speedAdjustedVolumeLevel;
        public int speedAdjustedVolumeLevelPresent;
        public int surroundSoundEnabled;
        public int surroundSoundPresent;

        public AudioSettings() {
            DLog.getInstanceForAudModeMgr().d(98585, new Object[]{Process.myPid()});
        }

        protected AudioSettings(Parcel var1) {
            DLog.getInstanceForAudModeMgr().d(98592, new Object[]{Process.myPid()});
            this.fadePresent = var1.readInt();
            this.fade = var1.readInt();
            this.balancePresent = var1.readInt();
            this.balance = var1.readInt();
            this.equalizerBassPresent = var1.readInt();
            this.equalizerBass = var1.readInt();
            this.equalizerMidPresent = var1.readInt();
            this.equalizerMid = var1.readInt();
            this.equalizerTreblePresent = var1.readInt();
            this.equalizerTreble = var1.readInt();
            this.speedAdjustedVolumeLevelPresent = var1.readInt();
            this.speedAdjustedVolumeLevel = var1.readInt();
            this.surroundSoundPresent = var1.readInt();
            this.surroundSoundEnabled = var1.readInt();
            this.loudnessPresent = var1.readInt();
            this.loudnessEnabled = var1.readInt();
            this.auxVolumePresent = var1.readInt();
            this.auxVolumeOffset = var1.readInt();
        }

        void copySettings(AudioModeManager.AudioSettings var1) {
            DLog.getInstanceForAudModeMgr().d(98663, new Object[]{Process.myPid()});
            this.fade = var1.fade;
            this.fadePresent = var1.fadePresent;
            this.balance = var1.balance;
            this.balancePresent = var1.balancePresent;
            this.equalizerBass = var1.equalizerBass;
            this.equalizerBassPresent = var1.equalizerBassPresent;
            this.equalizerMid = var1.equalizerMid;
            this.equalizerMidPresent = var1.equalizerMidPresent;
            this.equalizerTreble = var1.equalizerTreble;
            this.equalizerTreblePresent = var1.equalizerTreblePresent;
            this.speedAdjustedVolumeLevel = var1.speedAdjustedVolumeLevel;
            this.speedAdjustedVolumeLevelPresent = var1.speedAdjustedVolumeLevelPresent;
            this.surroundSoundEnabled = var1.surroundSoundEnabled;
            this.surroundSoundPresent = var1.surroundSoundPresent;
            this.loudnessEnabled = var1.loudnessEnabled;
            this.loudnessPresent = var1.loudnessPresent;
            this.auxVolumeOffset = var1.auxVolumeOffset;
            this.auxVolumePresent = var1.auxVolumePresent;
        }

        public int describeContents() {
            DLog.getInstanceForAudModeMgr().d(98595, new Object[]{Process.myPid()});
            return 0;
        }

        public boolean isSettingAbsent(int var1) {
            boolean var2;
            switch(var1) {
            case 0:
                if (this.fadePresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 1:
                if (this.balancePresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 2:
                if (this.equalizerBassPresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 3:
                if (this.equalizerMidPresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 4:
                if (this.equalizerTreblePresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 5:
                if (this.speedAdjustedVolumeLevelPresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 6:
                if (this.surroundSoundPresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 7:
                if (this.loudnessPresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            case 8:
                if (this.auxVolumePresent == 0) {
                    var2 = true;
                } else {
                    var2 = false;
                }
                break;
            default:
                throw new IllegalArgumentException(String.format("Invalid setting: [%d]", var1));
            }

            DLog.getInstanceForAudModeMgr().d(98664, new Object[]{Process.myPid(), var1, var2});
            return var2;
        }

        public void updateSetting(int var1, int var2) {
            DLog.getInstanceForAudModeMgr().d(98662, new Object[]{Process.myPid(), var1, var2});
            switch(var1) {
            case 0:
                this.fade = var2;
                break;
            case 1:
                this.balance = var2;
                break;
            case 2:
                this.equalizerBass = var2;
                break;
            case 3:
                this.equalizerMid = var2;
                break;
            case 4:
                this.equalizerTreble = var2;
                break;
            case 5:
                this.speedAdjustedVolumeLevel = var2;
                break;
            case 6:
                this.surroundSoundEnabled = var2;
                break;
            case 7:
                this.loudnessEnabled = var2;
                break;
            case 8:
                this.auxVolumeOffset = var2;
                break;
            default:
                throw new IllegalArgumentException(String.format("Invalid setting: [%d]", var1));
            }

        }

        public void writeToParcel(Parcel var1, int var2) {
            DLog.getInstanceForAudModeMgr().d(98596, new Object[]{Process.myPid()});
            var1.writeInt(this.fadePresent);
            var1.writeInt(this.fade);
            var1.writeInt(this.balancePresent);
            var1.writeInt(this.balance);
            var1.writeInt(this.equalizerBassPresent);
            var1.writeInt(this.equalizerBass);
            var1.writeInt(this.equalizerMidPresent);
            var1.writeInt(this.equalizerMid);
            var1.writeInt(this.equalizerTreblePresent);
            var1.writeInt(this.equalizerTreble);
            var1.writeInt(this.speedAdjustedVolumeLevelPresent);
            var1.writeInt(this.speedAdjustedVolumeLevel);
            var1.writeInt(this.surroundSoundPresent);
            var1.writeInt(this.surroundSoundEnabled);
            var1.writeInt(this.loudnessPresent);
            var1.writeInt(this.loudnessEnabled);
            var1.writeInt(this.auxVolumePresent);
            var1.writeInt(this.auxVolumeOffset);
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSourceIsTA {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSourceState {
    }

    public static final class AudioSourceStateInfo implements Parcelable {
        public static final Creator<AudioModeManager.AudioSourceStateInfo> CREATOR = new Creator<AudioModeManager.AudioSourceStateInfo>() {
            public AudioModeManager.AudioSourceStateInfo createFromParcel(Parcel var1) {
                return new AudioModeManager.AudioSourceStateInfo(var1);
            }

            public AudioModeManager.AudioSourceStateInfo[] newArray(int var1) {
                return new AudioModeManager.AudioSourceStateInfo[var1];
            }
        };
        public int audioSourceId;
        public int audioSourceState;
        public int audioSourceType;
        public boolean isTA;
        public int priorityType;
        public int reason;

        public AudioSourceStateInfo() {
        }

        protected AudioSourceStateInfo(Parcel var1) {
            this.audioSourceId = var1.readInt();
            this.audioSourceState = var1.readInt();
            this.audioSourceType = var1.readInt();
            this.reason = var1.readInt();
            this.priorityType = var1.readInt();
            boolean var2;
            if (var1.readInt() != 0) {
                var2 = true;
            } else {
                var2 = false;
            }

            this.isTA = var2;
        }

        public int describeContents() {
            return 0;
        }

        public void writeToParcel(Parcel var1, int var2) {

        }
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioSourceType {
    }

    public interface Callback<V> {
        void onResponse(Throwable var1, V var2);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface ConfirmationTones {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface DeviceAddress {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface IgnoreState {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface KeySenseVolumeLimitStatus {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface MuteState {
    }

    public interface OnAlertStateListener {
        void onAlertChanged(int var1);
    }

    public interface OnAudioSourceStateListener {
        void onAudioSourceStateChanged(@NonNull List<AudioModeManager.AudioSourceStateInfo> var1);
    }

    public interface OnConfirmationToneStateListener {
        void onConfirmationToneChanged(int var1);
    }

    public interface OnEndPointStreamChangeListener {
        void onEndPointStreamChangeAction(int var1);
    }

    public interface OnEntertainmentActionListener {
        void onRequestEntertainmentAction(int var1, int var2, @NonNull AudioModeManager.ReasonInfo var3);
    }

    public interface OnEntertainmentMuteStateListener {
        void onEntertainmentMuteStateChanged(int var1);
    }

    public interface OnInformationActionListener {
        void onRequestInformationAction(int var1, int var2, @NonNull AudioModeManager.ReasonInfo var3);
    }

    public interface OnRingtoneMuteStateListener {
        void onMuteStateRingtoneChanged(int var1);
    }

    public interface OnSignalSourceStateListener {
        void onSignalSourceChanged(int var1);
    }

    public interface OnTAActionListener {
        void onRequestTAAction(int var1, int var2, @NonNull AudioModeManager.ReasonInfo var3);
    }

    public interface OnVolumeExtendedStateListener {
        void onVolumeStateChanged(int var1, int var2, int var3, int var4);
    }

    public interface OnVolumeStateListener {
        void onVolumeStateChanged(int var1, int var2, boolean var3);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface PriorityType {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface Reason {
    }

    public static final class ReasonInfo implements Parcelable {
        public static final Creator<AudioModeManager.ReasonInfo> CREATOR = new Creator<AudioModeManager.ReasonInfo>() {
            public AudioModeManager.ReasonInfo createFromParcel(Parcel var1) {
                return new AudioModeManager.ReasonInfo(var1);
            }

            public AudioModeManager.ReasonInfo[] newArray(int var1) {
                return new AudioModeManager.ReasonInfo[var1];
            }
        };
        public int activeEntertainment;
        public int[] activeInformations;
        public int reason;

        public ReasonInfo() {
        }

        protected ReasonInfo(Parcel var1) {
            this.reason = var1.readInt();
            this.activeEntertainment = var1.readInt();
            this.activeInformations = var1.createIntArray();
        }

        public int describeContents() {
            return 0;
        }

        public void writeToParcel(Parcel var1, int var2) {
            var1.writeInt(this.reason);
            var1.writeInt(this.activeEntertainment);
            var1.writeIntArray(this.activeInformations);
        }
    }

    public static final class ResultIgnoringVolumeChange implements Parcelable {
        public static final Creator<AudioModeManager.ResultIgnoringVolumeChange> CREATOR = new Creator<AudioModeManager.ResultIgnoringVolumeChange>() {
            public AudioModeManager.ResultIgnoringVolumeChange createFromParcel(Parcel var1) {
                return new AudioModeManager.ResultIgnoringVolumeChange(var1);
            }

            public AudioModeManager.ResultIgnoringVolumeChange[] newArray(int var1) {
                return new AudioModeManager.ResultIgnoringVolumeChange[var1];
            }
        };
        public int statusVolumeGroup;
        public int volumeGroup;

        public ResultIgnoringVolumeChange() {
        }

        protected ResultIgnoringVolumeChange(Parcel var1) {
            this.statusVolumeGroup = var1.readInt();
            this.volumeGroup = var1.readInt();
        }

        public int describeContents() {
            return 0;
        }

        public void writeToParcel(Parcel var1, int var2) {
            var1.writeInt(this.statusVolumeGroup);
            var1.writeInt(this.volumeGroup);
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface RingtoneMuteState {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemSoundStatus {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface VolumeChangeReason {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface VolumeGroup {
    }

    public static final class VolumeInfo implements Parcelable {
        public static final Creator<AudioModeManager.VolumeInfo> CREATOR = new Creator<AudioModeManager.VolumeInfo>() {
            public AudioModeManager.VolumeInfo createFromParcel(Parcel var1) {
                DLog.getInstanceForAudModeMgr().d(98569, new Object[]{Process.myPid()});
                return new AudioModeManager.VolumeInfo(var1);
            }

            public AudioModeManager.VolumeInfo[] newArray(int var1) {
                DLog.getInstanceForAudModeMgr().d(98576, new Object[]{Process.myPid()});
                return new AudioModeManager.VolumeInfo[var1];
            }
        };
        public int currentVolumeGroup;
        public int[] volume;

        public VolumeInfo() {
            DLog.getInstanceForAudModeMgr().i(98567, new Object[]{Process.myPid()});
        }

        protected VolumeInfo(Parcel var1) {
            DLog.getInstanceForAudModeMgr().d(98568, new Object[]{Process.myPid()});
            this.volume = var1.createIntArray();
            this.currentVolumeGroup = var1.readInt();
        }

        public int describeContents() {
            DLog.getInstanceForAudModeMgr().d(98577, new Object[]{Process.myPid()});
            return 0;
        }

        public void writeToParcel(Parcel var1, int var2) {
            DLog.getInstanceForAudModeMgr().d(98578, new Object[]{Process.myPid()});
            var1.writeIntArray(this.volume);
            var1.writeInt(this.currentVolumeGroup);
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntRange(
        from = 0L,
        to = 38L
    )
    public @interface VolumeLevel {
    }
}

