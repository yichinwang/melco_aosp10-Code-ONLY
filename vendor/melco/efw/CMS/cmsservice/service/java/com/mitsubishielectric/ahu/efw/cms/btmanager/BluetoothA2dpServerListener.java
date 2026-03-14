/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothA2dpServerListenerEnum.REJECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothA2dpServerListenerEnum.SET_PROJECTION_A_2DP_REJECT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BLUETOOTH_A_2DP_SERVER_LISTENER;

import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;

public class BluetoothA2dpServerListener extends BluetoothProfileListener<BluetoothA2dpSink> {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BLUETOOTH_A_2DP_SERVER_LISTENER);

    public BluetoothA2dpServerListener() {
        super(BluetoothProfile.A2DP_SINK, BluetoothA2dpSink.class);
    }

    @Override
    protected boolean disconnect(
            @NonNull BluetoothA2dpSink profile, @NonNull BluetoothDevice device) {
        // logging is not required
        return profile.disconnect(device);
    }

    @Override
    protected boolean connect(@NonNull BluetoothA2dpSink profile, @NonNull BluetoothDevice device) {
        // logging is not required
        return profile.connect(device);
    }

    public void reject(boolean state) {
        mLog.m(REJECT, state);
        doProfileAction((p) -> p.setIncomingA2dpReject(state));
    }

    public void setProjectionA2dpRejectAddress(@Nullable BluetoothDevice device) {
        mLog.m(SET_PROJECTION_A_2DP_REJECT_ADDRESS, device);
        doProfileAction(p -> p.setIncomingA2dpRejectAddress(device));
    }
}
