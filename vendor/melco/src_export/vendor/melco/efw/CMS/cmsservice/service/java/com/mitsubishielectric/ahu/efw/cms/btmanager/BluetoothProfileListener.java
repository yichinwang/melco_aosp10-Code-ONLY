/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.CLOSE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.CONNECT2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.DISCONNECT2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.DO_PROFILE_ACTION1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.DO_PROFILE_ACTION2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.GET_CONNECTED_DEVICES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.IS_CONNECTED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.ON_SERVICE_CONNECTED2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.ON_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BluetoothProfileListenerEnum.REGISTER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BLUETOOTH_PROFILE_LISTENER;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class BluetoothProfileListener<T extends BluetoothProfile>
        implements BluetoothProfile.ServiceListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BLUETOOTH_PROFILE_LISTENER);

    private T mProfile = null;
    protected int mType;
    private Class<T> mProfileClass;

    public BluetoothProfileListener(int profileType, @NonNull Class<T> profileClass) {
        mType = profileType;
        mProfileClass = profileClass;
    }

    public int getType() {
        return mType;
    }

    @Override
    public void onServiceConnected(int i, @NonNull BluetoothProfile profile) {
        boolean result = mProfileClass.isInstance(profile);
        if (result) {
            mProfile = mProfileClass.cast(profile);
        }
        mLog.i(ON_SERVICE_CONNECTED2, "act: " + i + ", exp: " + mType + ", p: " + result);
    }

    @Override
    public void onServiceDisconnected(int i) {
        mLog.m(ON_SERVICE_DISCONNECTED, i);
        mProfile = null;
    }

    public final boolean disconnect(@NonNull BluetoothDevice device) {
        mLog.m(DISCONNECT2, Objects.requireNonNull(device));
        return doProfileAction(p -> disconnect(mProfile, device), false);
    }

    public final boolean connect(@NonNull BluetoothDevice device) {
        mLog.m(CONNECT2, Objects.requireNonNull(device));
        return doProfileAction(p -> connect(mProfile, device), false);
    }

    public final boolean isConnected(@Nullable BluetoothDevice d) {
        boolean connected = getConnectedDevices().contains(d);
        mLog.i(IS_CONNECTED, "d:" + d + ", c:" + connected);
        return connected;
    }

    @NonNull
    public final List<BluetoothDevice> getConnectedDevices() {
        mLog.m(GET_CONNECTED_DEVICES);
        return doProfileAction(BluetoothProfile::getConnectedDevices, Collections.emptyList());
    }

    public final int getConnectionState(@NonNull BluetoothDevice device) {
        return doProfileAction(
                p -> p.getConnectionState(device), BluetoothProfile.STATE_DISCONNECTED);
    }

    protected abstract boolean disconnect(@NonNull T profile, @NonNull BluetoothDevice device);

    protected abstract boolean connect(@NonNull T profile, @NonNull BluetoothDevice device);

    @NonNull
    protected <R> R doProfileAction(@NonNull Function<T, R> func, @NonNull R def) {
        R result = def;
        T profile = mProfile;
        if (profile != null) {
            result = func.apply(profile);
        } else {
            mLog.w(DO_PROFILE_ACTION1, "p: null");
        }
        return result;
    }

    protected void doProfileAction(@NonNull Consumer<T> func) {
        T profile = mProfile;
        if (profile != null) {
            func.accept(profile);
        } else {
            mLog.w(DO_PROFILE_ACTION2, "p : null");
        }
    }

    void register(@NonNull ConnectionManagementService context) {
        mLog.m(REGISTER, "t: " + mType);
        context.getBtAdapter().getProfileProxy(context, this, mType);
    }

    void close(@NonNull ConnectionManagementService context) {
        mLog.m(CLOSE, "t: " + mType);
        T profile = mProfile;
        mProfile = null;
        if (profile != null) {
            context.getBtAdapter().closeProfileProxy(mType, profile);
        }
    }
}
