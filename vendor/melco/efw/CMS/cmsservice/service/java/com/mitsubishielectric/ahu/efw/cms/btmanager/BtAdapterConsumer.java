/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtAdapterConsumerEnum.ACCEPT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BT_ADAPTER_CONSUMER;

import android.bluetooth.BluetoothAdapter;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.function.IntConsumer;

public class BtAdapterConsumer implements IntConsumer {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BT_ADAPTER_CONSUMER);
    private final SwitcherQueue mBtQueue;

    public BtAdapterConsumer(@NonNull SwitcherQueue btQueue) {
        mBtQueue = btQueue;
    }

    /**
     * Converts AOSP BluetoothAdapter's constants to AdapterState constants
     *
     * @param state of AOSP BluetoothAdapter
     */
    @Override
    public void accept(int state) {
        AdapterState adapterState;
        mLog.i(ACCEPT, "BluetoothAdapter state: " + state);
        if (BluetoothAdapter.STATE_ON == state) {
            adapterState = AdapterState.ENABLED;
        } else if (BluetoothAdapter.STATE_TURNING_ON == state) {
            adapterState = AdapterState.ENABLING;
        } else if (BluetoothAdapter.STATE_OFF == state) {
            adapterState = AdapterState.DISABLED;
        } else if (BluetoothAdapter.STATE_TURNING_OFF == state) {
            adapterState = AdapterState.DISABLING;
        } else {
            adapterState = AdapterState.DISABLED;
        }

        mBtQueue.notifyStateChanged(adapterState);
        mLog.m(ACCEPT);
    }
}
