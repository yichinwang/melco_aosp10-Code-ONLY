/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.*;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiManager;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class CmsActionBroadcastReceiverTest extends BaseLogCompareTest {

    public void testGetFilter() {
        List<String> expectedActions = Arrays.asList(BluetoothAdapter.ACTION_STATE_CHANGED,
                WifiManager.WIFI_AP_STATE_CHANGED_ACTION,
                WifiManager.WIFI_STATE_CHANGED_ACTION,
                BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        IntentFilter filter = CmsActionBroadcastReceiver.getFilter();

        for (String expectedAction : expectedActions) {
            assertTrue(filter.hasAction(expectedAction));
        }

        assertEquals(5, CmsActionBroadcastReceiver.getFilter().countActions());
    }

    public void testHandleIntentBondStateChanges() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        Intent intent = new Intent();
        intent.setAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_BONDING);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, device);

        Mockito.when(device.getAddress()).thenReturn("90:21:81:EA:C1:75");

        actionReceiver.setPairingFilter("AB:AB:AB:AB:AB:AB");
        actionReceiver.onReceive(getContext(), intent);

        Mockito.verify(device, Mockito.times(1)).cancelBondProcess();
    }

    public void testHandleIntentBondStateChangesWithNullValidPairingMacAddress() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        BluetoothDevice device1 = Mockito.mock(BluetoothDevice.class);

        Mockito.when(device1.getAddress()).thenReturn("11:97:81:EA:C1:75");

        Intent intent1 = new Intent();
        intent1.setAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        intent1.putExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_BONDING);
        intent1.putExtra(BluetoothDevice.EXTRA_DEVICE, device1);

        actionReceiver.onReceive(getContext(), intent1);
        Mockito.verify(device1, Mockito.never()).cancelBondProcess();
    }

    public void testHandleIntentBondStateChangesWithIncorrectAction() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        BluetoothDevice device1 = Mockito.mock(BluetoothDevice.class);

        Mockito.when(device1.getAddress()).thenReturn("11:97:81:EA:C1:75");

        Intent intent1 = new Intent();
        intent1.setAction(BluetoothDevice.EXTRA_BOND_STATE);
        intent1.putExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_BONDING);
        intent1.putExtra(BluetoothDevice.EXTRA_DEVICE, device1);

        actionReceiver.setPairingFilter("11:97:81:EA:C1:75");
        actionReceiver.onReceive(getContext(), intent1);
        Mockito.verify(device1, Mockito.never()).cancelBondProcess();
    }

    public void testHandleIntentBondStateChangesWithIncorrectBondState() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        Intent intent = new Intent();
        intent.setAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_BOND_STATE, -1);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, device);

        Mockito.when(device.getAddress()).thenReturn("90:21:81:EA:C1:75");

        actionReceiver.setPairingFilter("AB:AB:AB:AB:AB:AB");
        actionReceiver.onReceive(getContext(), intent);

        Mockito.verify(device, Mockito.never()).cancelBondProcess();
    }

    public void testHandleIntentBondStateChangesWithDeviceWithValidPAiringMacAddress() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        BluetoothDevice device = Mockito.mock(BluetoothDevice.class);
        Intent intent = new Intent();
        intent.setAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_BONDING);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, device);

        Mockito.when(device.getAddress()).thenReturn("90:21:81:EA:C1:75");

        actionReceiver.setPairingFilter("90:21:81:EA:C1:75");
        actionReceiver.onReceive(getContext(), intent);

        Mockito.verify(device, Mockito.never()).cancelBondProcess();
    }

    public void testGetAndSetPairingFilter() {
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        String mac = "90:21:81:EA:C1:75";

        getActionReceiver().setPairingFilter(mac);

        assertEquals(mac, actionReceiver.getPairingFilter());
    }

    public void testHandleEventWithActionStateChanged() {
        CmsActionBroadcastReceiver receiver = getActionReceiver();
        Intent intent = new Intent();
        intent.setAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);

        receiver.onReceive(getContext(), intent);

        Mockito.verify(receiver, Mockito.never()).getActionList(anyString());
    }

    public void testHandleEventWithWifiStateChangedAction() {
        CmsActionBroadcastReceiver receiver = getActionReceiver();
        Intent intent = new Intent();
        intent.setAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.ERROR);

        receiver.onReceive(getContext(), intent);

        Mockito.verify(receiver, Mockito.never()).getActionList(anyString());
    }

    public void testRemoveAction() {
        CmsActionBroadcastReceiver receiver = getActionReceiver();
        String action = WifiManager.WIFI_STATE_CHANGED_ACTION;
        Intent intent = new Intent();
        intent.setAction(action);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.ERROR);
        CmsActionBroadcastConsumer broadcastConsumer = new CmsActionBroadcastConsumer();

        List<Consumer<Intent>> list = new ArrayList<>();
        list.add(broadcastConsumer);

        Mockito.when(receiver.getActionList(action)).thenReturn(list);

        receiver.removeAction(action, broadcastConsumer);

        assertEquals(0, receiver.getActionList(action).size());
    }

    public void testConsumerWithTimeoutToString() {
        CmsActionBroadcastConsumer broadcastConsumer = new CmsActionBroadcastConsumer();

        CmsActionBroadcastReceiver.ConsumerWithTimeout timeOutConsumer =
                new CmsActionBroadcastReceiver.ConsumerWithTimeout(
                        WifiManager.WIFI_STATE_CHANGED_ACTION,
                        broadcastConsumer);

        assertEquals("ConsumerWithTimeout", timeOutConsumer.toString());
    }

    private class CmsActionBroadcastConsumer implements Consumer<Intent> {
        @Override
        public void accept(Intent intent) {
        }
    }
}