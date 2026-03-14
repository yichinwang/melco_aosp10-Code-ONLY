package com.google.android.embedded.projection.gal;

import android.support.annotation.MainThread;
import android.util.Log;
import com.google.android.embedded.projection.AndroidAutoHeadunitLog;
import com.google.android.embedded.projection.service.AndroidAutoHeadunitService;
import com.google.android.embedded.projection.settings.DeviceRegistry.ProjectionDevice;
import com.google.android.projection.proto.Protos.UserSwitchStatus;
import com.google.android.projection.protocol.GalReceiver;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Keeps track of available devices to switch to and responds to requests from the MD.
 */
public class UserSwitchHandler implements GalReceiver.UserSwitchListener {
    private static final String TAG =
            AndroidAutoHeadunitLog.getTag(UserSwitchHandler.class.getSimpleName());

    private final AndroidAutoHeadunitService mService;
    private int mDeviceCounter;
    private final Map<Integer, ProjectionDevice> mDevices = new ConcurrentHashMap<>();
    private final AtomicReference<GalReceiver.ConnectedDevice> mSelectedDevice =
            new AtomicReference<>();

    public UserSwitchHandler(AndroidAutoHeadunitService service) {
        mService = service;
    }

    public void reset() {
        mDeviceCounter = 0;
        mDevices.clear();
        mSelectedDevice.set(null);
    }

    @Override
    public void onCarConnectedDevicesRequest() {
        Log.i(TAG, "onCarConnectedDevicesRequest");
        mService.sendGetProjectionDevices();
    }

    @Override
    public void onUserSwitchRequest(GalReceiver.ConnectedDevice selectedDevice) {
        Log.i(TAG, "onUserSwitchRequest");

        if (!mSelectedDevice.compareAndSet(null, selectedDevice)) {
            onUserSwitchStatus(
                        UserSwitchStatus.ERROR_MULTIPLE_USER_SWITCH_REQUEST_VALUE, selectedDevice);
            return;
        }

        ProjectionDevice device = mDevices.get(selectedDevice.deviceId);
        if (device == null) {
            Log.w(TAG, "Selected device is no longer connected");
            onUserSwitchStatus(
                        UserSwitchStatus.ERROR_NO_RFCOMM_CONNECTION_VALUE, selectedDevice);
        } else {
            mService.switchDeviceTo(device);
        }
    }

    private void onUserSwitchStatus(int status, GalReceiver.ConnectedDevice selectedDevice) {
        GalIntegration gal = mService.getGal();
        if (gal == null) {
            Log.w(TAG, "Could not send UserSwitchResponse; GAL closed");
        } else {
            gal.mGalReceiver.sendUserSwitchResponse(status, selectedDevice);
        }
    }

    public void onUserSwitchStatus(int status) {
        GalReceiver.ConnectedDevice selectedDevice = mSelectedDevice.getAndSet(null);
        if (selectedDevice == null) {
            Log.i(TAG, "User switch status update, but no user selected device");
        } else {
            onUserSwitchStatus(status, selectedDevice);
        }
    }

    @MainThread
    public void onDeviceAdded(ProjectionDevice device) {
        if (mDevices.values().contains(device)) {
            onDeviceUpdated(device);
        } else {
            mDevices.put(++mDeviceCounter, device);
            sendConnectedDevices(true);
        }
    }

    @MainThread
    public void onDeviceRemoved(ProjectionDevice device) {
        if (mDevices.values().remove(device)) {
            sendConnectedDevices(true);
        }
    }

    @MainThread
    public void onDeviceUpdated(ProjectionDevice device) {
        for (Entry<Integer, ProjectionDevice> existingDevice : mDevices.entrySet()) {
            if (existingDevice.getValue().equals(device)) {
                mDevices.put(existingDevice.getKey(), device);
                sendConnectedDevices(true);
                return;
            }
        }
    }

    @MainThread
    public void sendConnectedDevices(List<ProjectionDevice> devices) {
        Log.i(TAG, "Received updated list of connected devices: " + devices);

        // Because the hashCode for a ProjectionDevice is not guaranteed to be consistent across
        // associations, it cannot be used to determine equality.
        for (Iterator<ProjectionDevice> existingDevices = mDevices.values().iterator();
             existingDevices.hasNext(); ) {
            ProjectionDevice existing = existingDevices.next();
            boolean isObsolete = true;
            for (ProjectionDevice maybeNew : devices) {
                if (existing.equals(maybeNew)) {
                    isObsolete = false;
                    break;
                }
            }
            if (isObsolete) {
                existingDevices.remove();
            }
        }

        for (ProjectionDevice maybeNew : devices) {
            boolean isNew = true;
            for (ProjectionDevice existing : mDevices.values()) {
                if (maybeNew.equals(existing)) {
                    isNew = false;
                    break;
                }
            }
            if (isNew) {
                mDevices.put(++mDeviceCounter, maybeNew);
            }
        }

        sendConnectedDevices(false);
    }

    @MainThread
    private void sendConnectedDevices(boolean unsolicited) {
        GalIntegration gal = mService.getGal();
        if (gal != null) {
            gal.mGalReceiver.sendCarConnectedDevices(getConnectedDevices(), unsolicited, true);
        }
    }

    @MainThread
    private List<GalReceiver.ConnectedDevice> getConnectedDevices() {
        List<GalReceiver.ConnectedDevice> galDevices = new ArrayList<>(mDevices.size());
        for (Map.Entry<Integer, ProjectionDevice> device : mDevices.entrySet()) {
            galDevices.add(
                    new GalReceiver.ConnectedDevice(device.getValue().getName(), device.getKey()));
        }
        return galDevices;
    }

    @MainThread
    public void onStartProjectingFailed(ProjectionDevice toDevice, int status) {
        mDevices.values().remove(toDevice);
        onUserSwitchStatus(status);
    }
}
