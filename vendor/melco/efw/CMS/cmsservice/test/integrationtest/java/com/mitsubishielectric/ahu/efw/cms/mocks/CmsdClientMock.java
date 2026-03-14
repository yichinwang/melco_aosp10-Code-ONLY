package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdListener;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.NcmDeviceRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiConnectedDevice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CmsdClientMock implements ICmsdClient {
    private final List<ICmsdListener> mListeners = new ArrayList<>();
    private final List<CmsdMockListener> mMockListeners = new ArrayList<>();
    private final Map<String, List<WifiConnectedDevice>> mConnectedDevices = new HashMap<>();
    private byte[] mMhDescriptor;
    private boolean mListenerLock = false;

    @NonNull
    @Override
    public int[] getApChannelList(@NonNull String interfaceName) {
        return new int[0];
    }

    @Override
    public int getApCurrentChannel(@NonNull String interfaceName) {
        return 0;
    }

    @NonNull
    @Override
    public List<WifiConnectedDevice> getApRssi(@NonNull String interfaceName) {
        return mConnectedDevices.getOrDefault(interfaceName, Collections.emptyList());
    }

    public void setApRssi(String ifName, List<WifiConnectedDevice> devices) {
        mConnectedDevices.put(ifName, devices);
    }

    @NonNull
    @Override
    public byte[] getMhDescriptor(@NonNull String deviceName) {
        return mMhDescriptor;
    }

    public void setMhDescriptor(byte[] descriptor) {
        mMhDescriptor = descriptor;
    }

    @Override
    public boolean requestAoapMode(@NonNull String deviceDescriptor) {
        boolean result;
        if (!mListenerLock) {
            result = mMockListeners.stream()
                    .map(it -> it.onAoapCall(deviceDescriptor))
                    .reduce(false, (a, b) -> a || b);
        } else {
            result = true;
        }
        return result;
    }

    @Override
    public boolean requestCarplayMode(@NonNull String deviceDescriptor) {
        boolean result;
        if (!mListenerLock) {
            result = mMockListeners.stream()
                    .map(it -> it.onCarplayCall(deviceDescriptor))
                    .reduce(false, (a, b) -> a || b);
        } else {
            result = true;
        }

        return result;
    }

    @Override
    public boolean requestAoapCarlifeMode(@NonNull String deviceDescriptor) {
        boolean result;
        if (!mListenerLock) {
            result = mMockListeners.stream()
                    .map(it -> it.onAoapCall(deviceDescriptor))
                    .reduce(false, (a, b) -> a || b);
        } else {
            result = true;
        }
        return result;
    }

    @Override
    public boolean requestPeripheralCarlifeMode(@NonNull String deviceDescriptor) {
        boolean result;
        if (!mListenerLock) {
            result = mMockListeners.stream()
                    .map(it -> it.onCarlifeCall(deviceDescriptor))
                    .reduce(false, (a, b) -> a || b);
        } else {
            result = true;
        }

        return result;
    }

    @Override
    public void registerListener(@NonNull ICmsdListener listener) {
        mListeners.add(listener);
    }

    @Override
    public void unregisterListener(@NonNull ICmsdListener listener) {
        mListeners.remove(listener);
    }

    public void notifyListeners(Consumer<ICmsdListener> notifier) {
        mListeners.forEach(notifier);
    }

    public void addMockListener(CmsdMockListener listener) {
        mMockListeners.add(listener);
    }

    public void lockListenersProcessing(boolean status) {
        mListenerLock = status;
    }

}
