/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothAdapter;

import org.junit.Before;
import org.junit.Test;

public class SwitchBtAdapterPerformerTest {
    private SwitchBtAdapterPerformer mPerformer;
    private BluetoothAdapter mAdapter;

    @Before
    public void setUp() {
        mAdapter = mock(BluetoothAdapter.class);
        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(() -> mAdapter);
        mPerformer = new SwitchBtAdapterPerformer(btAdapterWrapper);
    }

    @Test
    public void testDoSwitchEnable() {
        when(mAdapter.enable()).thenReturn(true);
        boolean result = mPerformer.doSwitch(true);
        assertTrue(result);
    }

    @Test
    public void testDoSwitchDisable() {
        when(mAdapter.disable()).thenReturn(true);
        boolean result = mPerformer.doSwitch(false);
        assertTrue(result);
    }
}
