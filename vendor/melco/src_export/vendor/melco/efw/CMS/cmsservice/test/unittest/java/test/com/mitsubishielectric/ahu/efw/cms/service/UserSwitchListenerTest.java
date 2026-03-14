/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Intent;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.List;

public class UserSwitchListenerTest extends TestCase {

    private ConnectionManagementService mMockedCtx;
    private IStateMachine mMockedSm;
    private IDeviceInfoManager mMockedDeviceInfoManager;
    private IBtManager mMockedBtManager;
    private BluetoothProfileListenerAdapter mMockedAdapter;
    private List<DeviceInformation> mDummyDevices;

    public void testGetFilter() {
        assertEquals(Intent.ACTION_USER_SWITCHED, UserSwitchListener.getFilter().getAction(0));
    }

    public void testCorrectOnReceive() {
        Intent intent = new Intent(Intent.ACTION_USER_SWITCHED);
        UserSwitchListener userSwitchListener = new UserSwitchListener(mMockedCtx);
        userSwitchListener.onReceive(mMockedCtx, intent);
        verify(mMockedCtx).getLocalService(eq(IStateMachine.class));
        verify(mMockedCtx).getLocalService(eq(IDeviceInfoManager.class));
        verify(mMockedBtManager).getBtProfileAdapter();
        verify(mMockedAdapter).stopListeningProfiles(any());
        verify(mMockedAdapter).listenProfiles(any());
    }

    public void testCorrectResetDevices() {
        UserSwitchListener userSwitchListener = new UserSwitchListener(mMockedCtx);
        userSwitchListener.resetDevices(mMockedSm, mMockedDeviceInfoManager);
        verify(mMockedSm, times(1)).requestAction(eq(1), any(), any());
        verify(mMockedSm, times(1)).requestAction(eq(2), any(), any());
        verify(mMockedSm, times(2)).requestAction(eq(3), any(), any());
        for (DeviceInformation dev: mDummyDevices) {
            assertTrue(dev.getConnected().isEmpty());
        }
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();
        mMockedCtx = mock(ConnectionManagementService.class);
        mMockedSm = mock(IStateMachine.class);
        mMockedDeviceInfoManager = mock(IDeviceInfoManager.class);
        mMockedBtManager = mock(IBtManager.class);
        mMockedAdapter = mock(BluetoothProfileListenerAdapter.class);
        when(mMockedCtx.getLocalService(eq(IStateMachine.class))).thenReturn(mMockedSm);
        when(mMockedCtx.getLocalService(eq(IDeviceInfoManager.class)))
                .thenReturn(mMockedDeviceInfoManager);
        when(mMockedCtx.getLocalService(eq(IBtManager.class))).thenReturn(mMockedBtManager);
        when(mMockedBtManager.getBtProfileAdapter()).thenReturn(mMockedAdapter);
        mDummyDevices = generateDeviceList();
        when(mMockedDeviceInfoManager.getDevices()).thenReturn(mDummyDevices);
    }

    private List<DeviceInformation> generateDeviceList() {
        List<DeviceInformation> list = new ArrayList<>();
        list.add(createDevice(0));
        list.add(createDevice(1, CONN_BT, CONN_A2DP));
        list.add(createDevice(2, CONN_BT, CONN_HFP));
        list.add(createDevice(3, CONN_BT, CONN_HFP, CONN_A2DP));
        return list;
    }

    private DeviceInformation createDevice(int id, String... connAttributes) {
        DeviceInformation device = new DeviceInformation();
        device.setId(id);
        for (String attribute : connAttributes) {
            device.setConnected(attribute);
        }
        return device;
    }
}