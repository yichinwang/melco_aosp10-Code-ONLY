/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;

import org.mockito.Mockito;

public class BluetoothProfileListenerAdapterTest extends BaseLogCompareTest {

    private BluetoothProfileListenerAdapter mAdapter;

    public void testStopListeningProfiles() {
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .getProfileProxy(eq(getContext()), any(), eq(BluetoothProfile.A2DP_SINK));
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .getProfileProxy(eq(getContext()), any(), eq(BluetoothProfile.HEADSET_CLIENT));
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .getProfileProxy(eq(getContext()), any(), eq(BluetoothProfile.PBAP_CLIENT));
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .getProfileProxy(eq(getContext()), any(), eq(BluetoothProfile.MAP_CLIENT));

        mAdapter.stopListeningProfiles(getContext());

        Mockito.verify(getContext().getBtAdapter(), times(1))
                .closeProfileProxy(eq(BluetoothProfile.A2DP_SINK), any());
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .closeProfileProxy(eq(BluetoothProfile.HEADSET_CLIENT), any());
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .closeProfileProxy(eq(BluetoothProfile.PBAP_CLIENT), any());
        Mockito.verify(getContext().getBtAdapter(), times(1))
                .closeProfileProxy(eq(BluetoothProfile.MAP_CLIENT), any());
    }

    public void testPbapMapClientConnect() {
        int profiles[] = {BluetoothProfile.PBAP_CLIENT, BluetoothProfile.MAP_CLIENT};
        BluetoothDevice device = createBtDevice("00:00:00:00:00:01", profiles);
        checkProfiles(0, 0, 1, 1);
        getPbapProfile().connect(device);
        getMapProfile().connect(device);
        assertEquals(1, getPbapProfile().getConnectedDevices().size());
        assertEquals(1, getMapProfile().getConnectedDevices().size());
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();

        mAdapter = getContext().getLocalService(IBtManager.class).getBtProfileAdapter();
    }
}
