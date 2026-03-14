/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothMapClient;
import android.bluetooth.BluetoothPbapClient;
import android.bluetooth.BluetoothProfile;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import java.util.Arrays;
import java.util.List;

public final class BluetoothProfileListenerAdapter {

    private final BluetoothA2dpServerListener mA2dpListener = new BluetoothA2dpServerListener();

    private final BluetoothProfileListener<BluetoothPbapClient> mPbapListener =
            new BluetoothProfileListener<BluetoothPbapClient>(
                    BluetoothProfile.PBAP_CLIENT, BluetoothPbapClient.class) {
                @Override
                protected boolean disconnect(
                        @NonNull BluetoothPbapClient profile, @NonNull BluetoothDevice device) {
                    return profile.disconnect(device);
                }

                @Override
                protected boolean connect(
                        @NonNull BluetoothPbapClient profile, @NonNull BluetoothDevice device) {
                    return profile.connect(device);
                }
            };

    private final BluetoothProfileListener<BluetoothMapClient> mMapClient =
            new BluetoothProfileListener<BluetoothMapClient>(
                    BluetoothProfile.MAP_CLIENT, BluetoothMapClient.class) {
                @Override
                protected boolean disconnect(
                        @NonNull BluetoothMapClient profile, @NonNull BluetoothDevice device) {
                    return profile.disconnect(device);
                }

                @Override
                protected boolean connect(
                        @NonNull BluetoothMapClient profile, @NonNull BluetoothDevice device) {
                    return profile.connect(device);
                }
            };

    private final BluetoothHeadsetProfileListener mHeadsetListener =
            new BluetoothHeadsetProfileListener();

    @NonNull
    public BluetoothProfileListener<?> getProfileListener(int profile) {
        BluetoothProfileListener<?> listener;
        switch (profile) {
            case BluetoothProfile.A2DP_SINK:
                listener = mA2dpListener;
                break;

            case BluetoothProfile.HEADSET_CLIENT:
                listener = mHeadsetListener;
                break;

            case BluetoothProfile.MAP_CLIENT:
                listener = mMapClient;
                break;

            case BluetoothProfile.PBAP_CLIENT:
                listener = mPbapListener;
                break;

            default:
                throw new IllegalArgumentException("Wrong profile!");
        }

        return listener;
    }

    @NonNull
    public List<BluetoothProfileListener<?>> getAllProfiles() {
        return Arrays.asList(mA2dpListener, mHeadsetListener, mMapClient, mPbapListener);
    }

    @NonNull
    public BluetoothHeadsetProfileListener getHeadsetListener() {
        return mHeadsetListener;
    }

    @NonNull
    public BluetoothA2dpServerListener getA2dpListener() {
        return mA2dpListener;
    }

    public void listenProfiles(@NonNull ConnectionManagementService context) {
        mA2dpListener.register(context);
        mHeadsetListener.register(context);
        mMapClient.register(context);
        mPbapListener.register(context);
    }

    public void stopListeningProfiles(@NonNull ConnectionManagementService context) {
        mA2dpListener.close(context);
        mHeadsetListener.close(context);
        mMapClient.close(context);
        mPbapListener.close(context);
    }
}
