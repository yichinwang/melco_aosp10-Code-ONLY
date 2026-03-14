/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.android;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

public class BluetoothAdapterRepr implements IRepresentation<BluetoothAdapter> {

    private static final int DEFAULT_ADAPTER_DELAY = 0;
    private final CmsContextIntegration mAppContext;
    private final Map<String, BluetoothDevice> mBondedDevices = new HashMap<>();
    private int mbtState = BluetoothAdapter.STATE_OFF;
    private int mbtEnablingTime = DEFAULT_ADAPTER_DELAY;
    private int mbtDisablingTime = DEFAULT_ADAPTER_DELAY;
    private boolean mFailureToEnable = false;
    private boolean mFailureToDisable = false;
    private boolean mFailureToNotify = false;
    private boolean isDiscovering = false;
    private TestCmsCallback mValueCallback;

    public BluetoothAdapterRepr(CmsContextIntegration appContext) {
        mAppContext = appContext;
    }

    @Override
    public BluetoothAdapter initMock() {
        BluetoothAdapter bluetoothAdapter = mock(BluetoothAdapter.class);
        doAnswer(i -> enable()).when(bluetoothAdapter).enable();
        doAnswer(i -> disable()).when(bluetoothAdapter).disable();
        doAnswer(i -> getState()).when(bluetoothAdapter).getState();
        doAnswer(i -> isEnabled()).when(bluetoothAdapter).isEnabled();
        doAnswer(i -> isDiscovering()).when(bluetoothAdapter).isDiscovering();
        doAnswer(i -> setScanMode(i.getArgument(0))).when(bluetoothAdapter).setScanMode(anyInt());
        doAnswer(i -> getAddress()).when(bluetoothAdapter).getAddress();
        doAnswer(i -> getName()).when(bluetoothAdapter).getName();
        doAnswer(i -> {
            String mac = i.getArgument(0);
            return mBondedDevices.get(mac);
        })
                .when(bluetoothAdapter)
                .getRemoteDevice(anyString());
        doAnswer(i -> getBondedDevices())
                .when(bluetoothAdapter)
                .getBondedDevices();
        return bluetoothAdapter;
    }

    public boolean enable() {
        boolean result = false;
        if (mFailureToEnable) {
            return false;
        }

        if (mFailureToNotify) {
            setMbtState(BluetoothAdapter.ERROR);
            mAppContext.notifyReceivers(createIntent(mbtState));
            return true;
        }

        if (Boolean.parseBoolean(mAppContext.getSystemProperty("persist.vendor.bt_allowed"))) {
            if (mbtState != BluetoothAdapter.STATE_ON) {
                // enabling
                setMbtState(BluetoothAdapter.STATE_TURNING_ON);
                mAppContext.notifyReceivers(createIntent(mbtState));
                // enabled
                setStableState(BluetoothAdapter.STATE_ON, mbtEnablingTime);
            }
            result = true;
        }
        isDiscovering = result;
        return result;
    }

    public boolean disable() {
        if (mFailureToDisable) {
            return false;
        }
        if (mFailureToNotify) {
            setMbtState(BluetoothAdapter.ERROR);
            mAppContext.notifyReceivers(createIntent(mbtState));
            return true;
        }

        if (mbtState != BluetoothAdapter.STATE_OFF) {
            // disabling
            setMbtState(BluetoothAdapter.STATE_TURNING_OFF);
            mAppContext.notifyReceivers(createIntent(mbtState));
            // disabled
            setStableState(BluetoothAdapter.STATE_OFF, mbtDisablingTime);
        }
        isDiscovering = false;
        return true;
    }

    private void setStableState(int state, int time) {
        if (time > 0) {
            TimerTask task = new TimerTask() {
                @Override
                public void run() {
                    setMbtState(state);
                    mAppContext.notifyReceivers(createIntent(mbtState));
                }
            };
            Timer timer = new Timer();
            timer.schedule(task, time);
        } else {
            setMbtState(state);
            mAppContext.notifyReceivers(createIntent(mbtState));
        }
    }

    public void setEnablingTime(int time) {
        mbtEnablingTime = time;
    }

    public void setDisablingTime(int time) {
        mbtDisablingTime = time;
    }

    public int getState() {
        return mbtState;
    }

    public boolean isEnabled() {
        return getState() == BluetoothAdapter.STATE_ON;
    }

    public boolean isDiscovering(){
        return isDiscovering;
    }

    public void setDiscovering(boolean discovering) {
        isDiscovering = discovering;
    }

    public boolean setScanMode(int scanMode) {
        return true;
    }

    public void setStateCallback(TestCmsCallback valueCallback) {
        mValueCallback = valueCallback;
    }

    public String getAddress() {
        return "DE:ED:AD:01:55:22";
    }

    public String getName() {
        return "Bt adapter name";
    }

    private Intent createIntent(int state) {
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, state);
        return intent;
    }

    public void setFailureToEnable(boolean failureToEnable) {
        mFailureToEnable = failureToEnable;
    }

    public void setFailureToDisable(boolean failureToDisable) {
        mFailureToDisable = failureToDisable;
    }

    public void setFailureToNotify(boolean failureToNotify) {
        mFailureToNotify = failureToNotify;
    }

    public boolean bondDevice(String address) {
        BluetoothDevice device = mock(BluetoothDevice.class);
        doReturn(address)
                .when(device)
                .getAddress();
        doAnswer(i -> unbondDevice(address))
                .when(device)
                .removeBond();
        return mBondedDevices.put(address, device) == null;
    }

    private boolean unbondDevice(String address) {
        return mBondedDevices.remove(address) != null;
    }

    public Set<BluetoothDevice> getBondedDevices() {
        return new HashSet<>(mBondedDevices.values());
    }

    public void setMbtState(int mbtState) {
        this.mbtState = mbtState;
        if (mValueCallback != null) {
            mValueCallback.onFinish(mbtState);
        }
    }
}
