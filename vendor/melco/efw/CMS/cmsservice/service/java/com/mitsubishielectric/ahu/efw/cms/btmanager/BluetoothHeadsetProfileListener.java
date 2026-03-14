/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothHeadsetProfileListenerEnum.CONNECT_AUDIO;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothHeadsetProfileListenerEnum.DISCONNECT_AUDIO;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothHeadsetProfileListenerEnum.GET_AUDIO_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BLUETOOTH_HEADSET_PROFILE_LISTENER;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothProfile;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Objects;

public class BluetoothHeadsetProfileListener
        extends BluetoothProfileListener<BluetoothHeadsetClient> {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BLUETOOTH_HEADSET_PROFILE_LISTENER);

    public BluetoothHeadsetProfileListener() {
        super(BluetoothProfile.HEADSET_CLIENT, BluetoothHeadsetClient.class);
    }

    @Override
    protected boolean disconnect(
            @NonNull BluetoothHeadsetClient profile, @NonNull BluetoothDevice device) {
        // logging is not required
        return profile.disconnect(device);
    }

    @Override
    protected boolean connect(
            @NonNull BluetoothHeadsetClient profile, @NonNull BluetoothDevice device) {
        // logging is not required
        return profile.connect(device);
    }

    public boolean connectAudio(@NonNull BluetoothDevice device) {
        mLog.m(CONNECT_AUDIO, Objects.requireNonNull(device));
        return doProfileAction(p -> p.connectAudio(device), false);
    }

    public boolean disconnectAudio(@NonNull BluetoothDevice device) {
        mLog.m(DISCONNECT_AUDIO, Objects.requireNonNull(device));
        return doProfileAction(p -> p.disconnectAudio(device), false);
    }

    public int getAudioState(@NonNull BluetoothDevice device) {
        mLog.m(GET_AUDIO_STATE, Objects.requireNonNull(device));
        return doProfileAction(
                p -> p.getAudioState(device), BluetoothHeadsetClient.STATE_AUDIO_DISCONNECTED);
    }
}
