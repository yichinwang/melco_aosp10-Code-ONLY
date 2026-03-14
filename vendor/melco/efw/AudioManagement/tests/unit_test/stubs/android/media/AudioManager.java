/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.media;

import android.media.audiopolicy.AudioPolicy;

public class AudioManager {
    public static String sParameters = "";
    public static String sGetParameters = "";
    public static String sNextGetParameters = "";
    public static boolean sIsGetParametersInvoked = false;
    public static boolean sIsSwitchParameters = false;
    public static boolean isFirst = true;
    public static final String GET_DEVICES_OUTPUTS = "AudioManager";
    public static final int AUDIOFOCUS_REQUEST_FAILED = 0;
    public static final int AUDIOFOCUS_REQUEST_GRANTED = 1;
    public static final int AUDIOFOCUS_NONE = -1;
    public static final int AUDIOFOCUS_GAIN = 1;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT = 2;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK = 3;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE = 4;
    public static final int AUDIOFOCUS_LOSS = -1 * AUDIOFOCUS_GAIN;
    public static final int AUDIOFOCUS_LOSS_TRANSIENT = -1 * AUDIOFOCUS_GAIN_TRANSIENT;
    public static final int AUDIOFOCUS_REQUEST_DELAYED = 2;
    public static final int AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK =
            -1 * AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;


    public AudioDeviceInfo[] getDevices(String getDevicesOutputs) {
        return new AudioDeviceInfo[0];
    }

    public int registerAudioPolicy(AudioPolicy audioPolicy) {
        return 0;
    }

    public void unregisterAudioPolicyAsync(AudioPolicy audioRoutingPolicy) {

    }

    public void unregisterAudioPolicy(AudioPolicy audioPolicy) {

    }

    public void unlockAudioFocus(int audiofocusRequestGranted) {

    }

    public void setAudioFocusProcessingLocked(boolean b) {
    }

    public void dispatchAudioFocusChange(AudioFocusInfo afi, int focusChange, AudioPolicy mAudioRoutingPolicy) {
    }

    public void setParameters(String s) {
        sParameters = s;
    }

    public static void setParametersForGet (String s){
        sGetParameters = s;
    }

    public static void setParametersForGet (String firstParameter, String secondParameter){
        sIsSwitchParameters = true;
        sGetParameters = firstParameter;
        sNextGetParameters = secondParameter;
    }

    public static void resetAudioManagerStub(){
        sGetParameters = "";
        sParameters = "";
        sIsGetParametersInvoked = false;
        sIsSwitchParameters = false;
    }

    public String getParameters(String s) {
        sIsGetParametersInvoked = true;
        if (sIsSwitchParameters) {
            if (isFirst) {
                isFirst = false;
                return sGetParameters;
            } else {
                isFirst = true;
                return sNextGetParameters;
            }
        }
        return sGetParameters;
    }

    public void registerAudioDeviceCallback(AudioDeviceCallback callback,
            android.os.Handler handler) {
    }

    public void setFocusRequestResult(AudioFocusInfo afi, int result, AudioPolicy policy) {
    }
}
