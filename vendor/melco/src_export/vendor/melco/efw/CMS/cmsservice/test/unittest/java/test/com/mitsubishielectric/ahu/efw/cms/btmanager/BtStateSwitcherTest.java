package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;

import junit.framework.TestCase;

public class BtStateSwitcherTest extends TestCase {

    private BluetoothAdapter mAdapter;
    private BtAdapterWrapper mWrapper;
    private BtStateSwitcher mSwitcher;
    private SwitcherQueue mBtSwitcherQueue;

    public void testOnAppStart() {
        doAnswer(i -> BluetoothState.ENABLED).when(mWrapper).getState();
        doAnswer(i -> BluetoothAdapter.STATE_ON).when(mAdapter).getState();
        mSwitcher.onAppStart();
        assertEquals(AdapterState.ENABLED, mBtSwitcherQueue.getState());

        doAnswer(i -> BluetoothState.ENABLING).when(mWrapper).getState();
        doAnswer(i -> BluetoothAdapter.STATE_TURNING_ON).when(mAdapter).getState();
        mSwitcher.onAppStart();
        assertEquals(AdapterState.ENABLING, mBtSwitcherQueue.getState());

        doAnswer(i -> BluetoothState.DISABLING).when(mWrapper).getState();
        doAnswer(i -> BluetoothAdapter.STATE_TURNING_OFF).when(mAdapter).getState();
        mSwitcher.onAppStart();
        assertEquals(AdapterState.DISABLING, mBtSwitcherQueue.getState());

        doAnswer(i -> BluetoothState.DISABLED).when(mWrapper).getState();
        doAnswer(i -> BluetoothAdapter.STATE_OFF).when(mAdapter).getState();
        mSwitcher.onAppStart();
        assertEquals(AdapterState.DISABLED, mBtSwitcherQueue.getState());

        doAnswer(i -> BluetoothState.ERROR).when(mWrapper).getState();
        mSwitcher.onAppStart();
        assertEquals(AdapterState.DISABLED, mBtSwitcherQueue.getState());
    }

    public void testOnEvent() {
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mSwitcher.onEvent(intent);
        assertEquals(AdapterState.ENABLED, mBtSwitcherQueue.getState());

        intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_OFF);
        mSwitcher.onEvent(intent);
        assertEquals(AdapterState.DISABLED, mBtSwitcherQueue.getState());

        intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
        mSwitcher.onEvent(intent);
        assertEquals(AdapterState.DISABLED, mBtSwitcherQueue.getState());
    }

    public void testIncorrectEventReceived() {
        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        mSwitcher.onEvent(wifiIntent);

        assertEquals(AdapterState.DISABLED, mBtSwitcherQueue.getState());
    }

    @Override
    protected void setUp() throws Exception {
        mAdapter = mock(BluetoothAdapter.class);
        mWrapper = spy(new BtAdapterWrapper(() -> mAdapter));
        SwitchBtAdapterPerformer btAdapterPerformer = new SwitchBtAdapterPerformer(mWrapper);
        mBtSwitcherQueue = new SwitcherQueue(btAdapterPerformer, new Handler());
        mSwitcher = new BtStateSwitcher(mWrapper, mBtSwitcherQueue);
    }
}
