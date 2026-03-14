/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtAdapterWrapperEnum.DO_BT_ACT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BT_ADAPTER_WRAPPER;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Collections;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class BtAdapterWrapper {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BT_ADAPTER_WRAPPER);
    private final Supplier<BluetoothAdapter> mBluetoothAdapterProvider;

    public BtAdapterWrapper(@NonNull Supplier<BluetoothAdapter> provider) {
        mBluetoothAdapterProvider = provider;
    }

    @Nullable
    public String getAddress() {
        return doBtAct(BluetoothAdapter::getAddress, null);
    }

    @Nullable
    public String getName() {
        return doBtAct(BluetoothAdapter::getName, null);
    }

    @Nullable
    public Set<BluetoothDevice> getBondedDevices() {
        return doBtAct(BluetoothAdapter::getBondedDevices, Collections.emptySet());
    }

    @Nullable
    public BluetoothDevice getRemoteDevice(@NonNull String mac) {
        return doBtAct(bt -> bt.getRemoteDevice(mac), null);
    }

    public boolean isEnabled() {
        //noinspection ConstantConditions
        return doBtAct(BluetoothAdapter::isEnabled, false);
    }

    public boolean isDiscovering() {
        //noinspection ConstantConditions
        return doBtAct(BluetoothAdapter::isDiscovering, false);
    }

    public boolean setScanMode(int scanMode) {
        //noinspection ConstantConditions
        return doBtAct(bt -> bt.setScanMode(scanMode), false);
    }

    public boolean startDiscovery() {
        //noinspection ConstantConditions
        return doBtAct(BluetoothAdapter::startDiscovery, false);
    }

    public <T extends BluetoothProfile> boolean closeProfileProxy(int type, @Nullable T profile) {
        //noinspection ConstantConditions
        return doBtAct(
                bt -> {
                    bt.closeProfileProxy(type, profile);
                    return true;
                },
                false);
    }

    public boolean getProfileProxy(
            @NonNull Context context,
            @Nullable BluetoothProfile.ServiceListener listener,
            int type) {
        //noinspection ConstantConditions
        return doBtAct(bt -> bt.getProfileProxy(context, listener, type), false);
    }

    public boolean enable() {
        //noinspection ConstantConditions
        return doBtAct(BluetoothAdapter::enable, false);
    }

    public boolean disable() {
        //noinspection ConstantConditions
        return doBtAct(BluetoothAdapter::disable, false);
    }

    @NonNull
    public BluetoothState getState() {
        BluetoothAdapter btAdapter = mBluetoothAdapterProvider.get();
        return btAdapter != null
                ? convertBtAdapterState(btAdapter.getState())
                : BluetoothState.ERROR;
    }

    public int getBtAdapterState() {
        BluetoothAdapter btAdapter = mBluetoothAdapterProvider.get();
        return btAdapter != null ? btAdapter.getState() : BluetoothAdapter.ERROR;
    }

    public boolean checkBluetoothAddress(@Nullable String address) {
        //noinspection ConstantConditions
        return doBtAct(bt -> BluetoothAdapter.checkBluetoothAddress(address), false);
    }

    @Nullable
    private <E> E doBtAct(@NonNull Function<BluetoothAdapter, E> func, @Nullable E defaultValue) {
        BluetoothAdapter btAdapter = mBluetoothAdapterProvider.get();
        E result = defaultValue;

        if (btAdapter != null) {
            result = func.apply(btAdapter);
        } else {
            mLog.w(DO_BT_ACT, "BT adapter is null. Check BT service");
        }

        return result;
    }

    @NonNull
    private BluetoothState convertBtAdapterState(int state) {
        BluetoothState result;

        switch (state) {
            case BluetoothAdapter.STATE_ON:
                result = BluetoothState.ENABLED;
                break;
            case BluetoothAdapter.STATE_TURNING_ON:
                result = BluetoothState.ENABLING;
                break;
            case BluetoothAdapter.STATE_TURNING_OFF:
                result = BluetoothState.DISABLING;
                break;
            case BluetoothAdapter.STATE_OFF:
                result = BluetoothState.DISABLED;
                break;
            case BluetoothAdapter.ERROR:
            default:
                result = BluetoothState.ERROR;
        }

        return result;
    }
}
