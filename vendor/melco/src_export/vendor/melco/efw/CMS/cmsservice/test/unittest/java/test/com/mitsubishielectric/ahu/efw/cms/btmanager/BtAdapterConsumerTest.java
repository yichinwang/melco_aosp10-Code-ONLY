/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import android.bluetooth.BluetoothAdapter;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchPerformer;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;

import org.junit.Before;
import org.junit.Test;

public class BtAdapterConsumerTest {
    private BtAdapterConsumer mStaAdapterConsumer;
    private SwitcherQueue mSwitcherQueue;

    @Before
    public void setUp() {
        BluetoothAdapter mAdapter = mock(BluetoothAdapter.class);
        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(() -> mAdapter);
        ISwitchPerformer performer = new SwitchBtAdapterPerformer(btAdapterWrapper);
        Handler handler = new Handler();
        mSwitcherQueue = new SwitcherQueue(performer, handler);
        mStaAdapterConsumer = new BtAdapterConsumer(mSwitcherQueue);
    }

    @Test
    public void testAccept() {
        mStaAdapterConsumer.accept(BluetoothAdapter.STATE_OFF);
        assertEquals(AdapterState.DISABLED, mSwitcherQueue.getState());

        mStaAdapterConsumer.accept(BluetoothAdapter.STATE_TURNING_OFF);
        assertEquals(AdapterState.DISABLING, mSwitcherQueue.getState());

        mStaAdapterConsumer.accept(BluetoothAdapter.STATE_ON);
        assertEquals(AdapterState.ENABLED, mSwitcherQueue.getState());

        mStaAdapterConsumer.accept(BluetoothAdapter.STATE_TURNING_ON);
        assertEquals(AdapterState.ENABLING, mSwitcherQueue.getState());

        mStaAdapterConsumer.accept(999999);
        assertEquals(AdapterState.DISABLED, mSwitcherQueue.getState());
    }
}
