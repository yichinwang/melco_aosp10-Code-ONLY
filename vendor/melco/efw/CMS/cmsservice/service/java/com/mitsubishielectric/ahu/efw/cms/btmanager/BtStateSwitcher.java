/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.BtStateSwitcherEnum.ON_EVENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.BT_STATE_SWITCHER;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.service.EventListener;

public class BtStateSwitcher implements EventListener {

    private static final LogdogCMS mLog = new LogdogCMSImpl(BT_STATE_SWITCHER);
    private final BtAdapterWrapper mWrapper;
    private final Object mStateLock = new Object();
    private final BtAdapterConsumer mBtAdapterConsumer;

    public BtStateSwitcher(@NonNull BtAdapterWrapper wrapper, @NonNull SwitcherQueue btQueue) {
        mWrapper = wrapper;
        mBtAdapterConsumer = new BtAdapterConsumer(btQueue);
    }

    public void onAppStart() {
        synchronized (mStateLock) {
            mBtAdapterConsumer.accept(mWrapper.getBtAdapterState());
        }
    }

    @Override
    public void onEvent(@NonNull Intent i) {
        if (ACTION_STATE_CHANGED.equals(i.getAction())) {
            int btState = i.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
            mLog.m(ON_EVENT, "state: " + btState);

            mBtAdapterConsumer.accept(btState);
        }
    }
}
