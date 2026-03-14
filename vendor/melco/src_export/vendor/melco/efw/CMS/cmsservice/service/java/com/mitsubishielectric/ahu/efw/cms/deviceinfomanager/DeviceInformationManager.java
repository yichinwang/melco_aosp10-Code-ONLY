/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.deviceinfomanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceInformationManagerEnum.SET_CAPABILITY2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceInformationManagerEnum.SET_CAP_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceInformationManagerEnum.UNSET_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.DEVICE_INFORMATION_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_START;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_DEVNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.ALL_CAPABILITIES;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.IDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityStateChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceInformationManagerEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbGroupResetHandler;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Manager for device information records. */
public class DeviceInformationManager implements IDeviceInfoManager {

    private static final LogdogCMS mLogDog = new LogdogCMSImpl(DEVICE_INFORMATION_MANAGER);

    /**
     * Device should be marked to remove in case if requested to be removed. In some cases removing
     * cannot be done because of role switch and device should be filtered in output and removed
     * after role switching or onAppStart, onAppResume. <code>
     *     DeviceInformation di = ...;<br/>
     *     di.setExtraData(TO_REMOVE, TO_REMOVE);<br/>
     * </code>
     */
    public static final String TO_REMOVE = "to_remove";

    private int mIdCounter;

    /** DeviceInformation list. */
    private final LinkedList<DeviceInformation> mDevices = new LinkedList<>();

    /** List of removed devices */
    private final LinkedList<DeviceInformation> mRemovedDevices = new LinkedList<>();

    /** Database manager */
    private final IDeviceStorage mStorage;

    private final ICmsContext mContext;

    public DeviceInformationManager(@NonNull IDeviceStorage storage, @NonNull ICmsContext context) {
        mStorage = Objects.requireNonNull(storage);
        mContext = Objects.requireNonNull(context);
    }

    /**
     * Open connection to database
     *
     * @param context is a service context
     */
    public void open(@NonNull Context context) {
        mStorage.open(context);
    }

    /** Restore all devices by restorePolicy */
    public void restoreDevices() {
        mLogDog.m(DeviceInformationManagerEnum.RESTORE_DEVICES);
        synchronized (this) {
            mDevices.clear();
            mLogDog.m(DeviceInformationManagerEnum.RESTORE_DEVICES, "restore all devices");
            mDevices.addAll(mStorage.restore());
            Iterator<DeviceInformation> it = mDevices.iterator();

            boolean hasRemovedDevices = false;
            while (it.hasNext()) {
                DeviceInformation next = it.next();
                if (TextUtils.isEmpty(next.getExtraData(BT_ADDRESS))) {
                    it.remove();
                    hasRemovedDevices = true;
                    mLogDog.m(
                            DeviceInformationManagerEnum.RESTORE_DEVICES,
                            "clear empty:" + next.getId());
                }
            }

            if (hasRemovedDevices) {
                mStorage.save(mDevices);
            }

            mLogDog.m(DeviceInformationManagerEnum.RESTORE_DEVICES, "Find suitable id");
            mIdCounter =
                    mDevices.stream().map(DeviceInformation::getId).reduce(Integer::max).orElse(0);
            if (mIdCounter == Integer.MAX_VALUE) {
                mIdCounter = 0;
            } else {
                ++mIdCounter;
            }
            mLogDog.m(DeviceInformationManagerEnum.RESTORE_DEVICES, "idCounter:" + mIdCounter);
        }
    }

    /** Save all devices and close database connection */
    public void destroy() {
        synchronized (this) {
            storeDevices(mDevices);
            mStorage.close();
            mDevices.clear();
        }
    }

    /**
     * Set device capability by id. It is a thread-safe operation.
     *
     * @param deviceId is an id of device information.
     * @param capabilities is list of capabilities sep
     * @param isForAddition flag for set or unset capabilities
     * @return <code>true</code> if operation was successful or <code>false</code> if device was not
     *     found or capability is invalid.
     */
    public boolean setCapability(
            int deviceId, @NonNull String capabilities, boolean isForAddition) {
        long result = 0;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                result =
                        Arrays.stream(capabilities.split("[ ]+"))
                                .filter(ALL_CAPABILITIES::contains)
                                .filter(
                                        cap ->
                                                (isForAddition
                                                        ? setCapability(info.getId(), cap)
                                                        : unsetCapability(info.getId(), cap)))
                                .count();
                storeDevice(info);
            }
        }
        mLogDog.i(
                DeviceInformationManagerEnum.SET_CAPABILITY1.ordinal(),
                "setCapability(" + deviceId + "," + capabilities + "," + isForAddition + ")");
        return result > 0;
    }

    /**
     * Sets device capability by id.
     *
     * @param devId is ID of device information
     * @param key is capability of device
     * @return true if capability is new and it was added, false if it is already present
     */
    public boolean setCapability(int devId, @NonNull String key) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(devId);
            if (info != null) {
                result = info.setCapability(key);
                if (result) {
                    mLogDog.i(SET_CAPABILITY2, "setCapability(" + devId + "," + key + ")");
                    IInternalCallbackManager intCallbackManager =
                            mContext.getLocalService(IInternalCallbackManager.class);
                    intCallbackManager.onCapabilityChanged(
                            new CapabilityChangedEvent(devId, key, true));
                }
            }
        }
        return result;
    }

    /**
     * Removes device capability by id.
     *
     * @param devId is ID of device information
     * @param key is capability of device
     * @return true if capability was present, otherwise it returns false
     */
    public boolean unsetCapability(int devId, @NonNull String key) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(devId);
            if (info != null) {
                result = info.unsetCapability(key);
                mLogDog.i(UNSET_CAPABILITY, "unsetCapability(" + devId + "," + key + ")");
            }
        }
        if (result) {
            IInternalCallbackManager intCallbackManager =
                    mContext.getLocalService(IInternalCallbackManager.class);
            intCallbackManager.onCapabilityChanged(new CapabilityChangedEvent(devId, key, false));
        }
        return result;
    }

    /**
     * Sets device capability state by id
     *
     * @param devId is ID of device information
     * @param key is capability of device
     * @param state is a new state of capability
     * @return returns true if capability was changed
     */
    public boolean setCapState(int devId, @NonNull String key, int state) {
        boolean result = false;
        int oldState = 0;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(devId);
            if (info != null) {
                oldState = info.getCapabilityState(key);
                if (oldState != state) {
                    info.setCapabilityState(key, state);
                    result = true;
                    mLogDog.i(
                            SET_CAP_STATE, "setCapState(" + devId + "," + key + "," + state + ")");
                }
            }
        }
        if (result) {
            IInternalCallbackManager intCallbackManager =
                    mContext.getLocalService(IInternalCallbackManager.class);
            intCallbackManager.onCapabilityStateChanged(
                    new CapabilityStateChangedEvent(devId, key, oldState, state));
        }
        return result;
    }

    /**
     * Set device capability state by id. It is a thread-safe operation.
     *
     * @param deviceId is id of device information.
     * @param capability is a device capability. All allowed values are defined in {@link
     *     DeviceInformation.DeviceCapability}
     * @param state is a state of capability. All allowed values are defined in {@link
     *     DeviceInformation.DeviceCapabilityState}. Also all unknown bits will be ignored.
     * @return <code>true</code> if operation was successful or <code>false</code> if device was not
     *     found, capability or state is invalid.
     */
    public boolean setCapabilityState(int deviceId, @NonNull String capability, int state) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null
                    && ALL_CAPABILITIES.contains(capability)
                    && DeviceCapabilityState.isAvailableState(state)) {
                state = state & DeviceCapabilityState.ALL_AVAILABLE_STATES;
                setCapState(info.getId(), capability, state);
                if ((state & DeviceCapabilityState.ACTIVE) != 0) {
                    info.setLastActiveCapability(capability);
                    mDevices.remove(info);
                    mDevices.addFirst(info);
                }

                result = true;
            }
        }
        mLogDog.i(
                DeviceInformationManagerEnum.SET_CAPABILITY_STATE.ordinal(),
                "setCapabilityState(" + deviceId + "," + capability + "," + state + ")");
        return result;
    }

    /** @see IDeviceInfoManager#getDevices() */
    @Override
    @NonNull
    public List<DeviceInformation> getDevices() {
        List<DeviceInformation> result;
        synchronized (this) {
            result = new ArrayList<>(mDevices);
        }
        return result;
    }

    /**
     * Get devices from removedDevices list
     *
     * @return non <code>null</code> unmodifiable list with devices.
     */
    @NonNull
    public List<DeviceInformation> getRemovedDevices() {
        List<DeviceInformation> result;
        synchronized (this) {
            result = new ArrayList<>(mRemovedDevices);
        }
        return result;
    }

    public void removeFromRemovedDevicesList(@Nullable DeviceInformation di) {
        synchronized (this) {
            mRemovedDevices.remove(di);
        }
    }

    /**
     * Get single device information. It is a thread-safe operation.
     *
     * @param devId is an integer value of device ID
     * @return DeviceInformation instance or <code>null</code> if devId is wrong
     */
    @Override
    @Nullable
    public DeviceInformation getDeviceInformation(int devId) {
        DeviceInformation result;
        synchronized (this) {
            result = getDeviceInfoUnsafe(devId);
        }
        return result;
    }

    /**
     * Get single device information. It is not a thread-safe operation.
     *
     * @param devId is an integer value of device ID
     * @return DeviceInformation instance or <code>null</code> if devId is wrong
     */
    @Nullable
    private DeviceInformation getDeviceInfoUnsafe(int devId) {
        return mDevices.stream().filter(device -> device.getId() == devId).findAny().orElse(null);
    }

    @Override
    public boolean setExtraData(int deviceId, @NonNull String key, @Nullable String value) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                if (USB_ID.equals(key)) {
                    value = UsbUtils.adjustSerialNumber(value);
                }
                info.setExtraData(key, value);
                result = true;
                if (info.getExtraData().isEmpty()) {
                    dropDevice(info);
                } else {
                    storeDevice(info);
                }
            }
        }
        mLogDog.i(
                DeviceInformationManagerEnum.SET_EXTRA_DATA1,
                "id: " + deviceId + ",k:" + key + ",v:" + value + ")");
        return result;
    }

    @Override
    public boolean setExtraData(int deviceId, @NonNull Map<String, String> map) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                for (Map.Entry<String, String> e : map.entrySet()) {
                    info.setExtraData(e.getKey(), e.getValue());
                }
                if (info.getExtraData().isEmpty()) {
                    dropDevice(info);
                } else {
                    storeDevice(info);
                }
                result = true;
            }
        }
        mLogDog.i(DeviceInformationManagerEnum.SET_EXTRA_DATA2, "id: " + deviceId + "," + map);
        return result;
    }

    private void dropDevice(@Nullable DeviceInformation info) {
        if (info != null) {
            mStorage.delete(info);
        }
    }

    @Override
    public void setRuntimeData(int id, @NonNull String key, @Nullable String value) {
        DeviceInformation info = getDeviceInformation(id);
        if (info != null) {
            info.setExtraData(key, value);
        }
    }

    @Override
    public boolean setRuntimeData(int deviceId, @NonNull Map<String, String> map) {
        boolean result = false;
        DeviceInformation info = getDeviceInformation(deviceId);
        if (info != null) {
            for (Map.Entry<String, String> e : map.entrySet()) {
                info.setExtraData(e.getKey(), e.getValue());
            }
            result = true;
        }
        return result;
    }

    /** @see IDeviceInfoManager#createDevice() */
    @Override
    @NonNull
    public DeviceInformation createDevice() {
        DeviceInformation result;
        synchronized (this) {
            result = createDeviceUnsafe();
        }
        return result;
    }

    /**
     * Create new device information. It is not a thread-safe operation.
     *
     * @return new {@link DeviceInformation} and add it to list of devices or <code>null</code> if
     *     device can not be created.
     */
    @NonNull
    private DeviceInformation createDeviceUnsafe() {
        Set<Integer> keys =
                mDevices.stream().map(DeviceInformation::getId).collect(Collectors.toSet());

        int deviceId;
        do {
            deviceId = mIdCounter;
            mIdCounter++;
            if (deviceId == Integer.MAX_VALUE) {
                mIdCounter = 0;
            }
        } while (keys.contains(deviceId));

        DeviceInformation result = new DeviceInformation(deviceId);
        mDevices.add(result);

        return result;
    }

    /**
     * Merge two device information records into one. The first one will be find by bluetooth MAC
     * address and the second will be find by id. It is a thread-safe operation.
     *
     * @param mac is a bluetooth MAX address of the first device.
     * @param usbDeviceId is id of the second device.
     * @param table is a table with state priorities for merging.
     * @return <code>true</code> if operation was successful.
     */
    public boolean mergeDevices(
            @NonNull String mac, int usbDeviceId, @NonNull StatePriorityTable table) {
        boolean result = false;
        Objects.requireNonNull(table);
        synchronized (this) {
            DeviceInformation usbDevice = getDeviceInfoUnsafe(usbDeviceId);
            if (usbDevice != null) {

                DeviceInformation btDevice =
                        mDevices.stream()
                                .filter(device -> mac.equals(device.getExtraData(BT_ADDRESS)))
                                .findAny()
                                .orElse(null);

                if (btDevice != null && usbDevice.getId() != btDevice.getId()) {
                    usbDevice.merge(btDevice);

                    btDevice.setExtraData(
                            Constants.DeviceInfoKey.MERGED_TO, Integer.toString(usbDeviceId));
                    btDevice.setExtraData(TO_REMOVE, Boolean.toString(true));

                    usbDevice.setExtraData(
                            Constants.DeviceInfoKey.MERGED_FROM,
                            Integer.toString(btDevice.getId()));

                    String name = btDevice.getName();

                    if (!name.isEmpty()) {
                        usbDevice.setName(btDevice.getName());
                    }
                    String newState =
                            table.getPriorState(btDevice.getState(), usbDevice.getState());
                    usbDevice.setState(newState);

                    storeDevice(usbDevice);

                    result = true;
                }
            }
        }
        return result;
    }

    /**
     * Add Bt device information storage. It is a thread-safe operation.
     *
     * @param name paired bluetooth device name.
     * @param mac paired bluetooth MAC address.
     * @return integer value with device id.
     */
    public int addBtDevice(@NonNull String name, @NonNull String mac) {
        int resultId;
        synchronized (this) {
            DeviceInformation info =
                    mDevices.stream()
                            .filter(di -> mac.equals(di.getExtraData(BT_ADDRESS)))
                            .findFirst()
                            .orElseGet(this::createDeviceUnsafe);

            info.setName(name);
            info.setExtraData(BT_ADDRESS, mac);
            resultId = info.getId();
            storeDevice(info);
        }

        return resultId;
    }

    /**
     * Remove device from list by Id. It is a thread-safe operation.
     *
     * @param deviceId removal device identifier.
     * @return <code>true</code> if device was deleted successful or <code>false</code> if device
     *     was not found by id or device cannot be removed.
     */
    public boolean removeDevice(int deviceId) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                if (info.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB)) {
                    mRemovedDevices.add(info);
                }
                dropDevice(info);
                mDevices.remove(info);
                result = true;
            }
        }

        return result;
    }

    /**
     * Return last used device id regarding the capability. It is a thread-safe operation.
     *
     * @return deviceId, if none return {@link Constants#INVALID_DEVICE_ID}
     */
    public int getLastUsedDeviceId(@NonNull String capability) {
        int result;
        synchronized (this) {
            result =
                    mDevices.stream()
                            .filter(d -> d.getLastActiveCapability().equals(capability))
                            .findFirst()
                            .map(DeviceInformation::getId)
                            .orElse(INVALID_DEVICE_ID);
        }
        return result;
    }

    /**
     * Return last active capability regarding the device. It is a thread-safe operation.
     *
     * @return active capability, if none return {@link
     *     DeviceInformation.DeviceCapability#CAP_INVALID}
     */
    @NonNull
    public String getLastActivedCapability(int deviceId) {
        DeviceInformation info = getDeviceInformation(deviceId);
        return info == null ? CAP_INVALID : info.getLastActiveCapability();
    }

    /** Clear last used device id regarding the capability */
    public void clearLastUsedDeviceId(@NonNull String capability) {
        synchronized (this) {
            mDevices.stream()
                    .filter(d -> d.getLastActiveCapability().equals(capability))
                    .forEach(d -> d.setLastActiveCapability(CAP_INVALID));
            storeDevices(mDevices);
        }
    }

    /** Clear last active capability regarding the device. It is a thread-safe operation. */
    public void clearLastActivedCapability(int deviceId) {
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                info.setLastActiveCapability(CAP_INVALID);
                storeDevice(info);
            }
        }
    }

    public boolean setConnected(int deviceId, @NonNull String connectionType, boolean isConnected) {
        boolean result = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                if (isConnected) {
                    if (!info.getConnected().contains(connectionType)) {
                        info.setConnected(connectionType);
                        result = true;
                    }
                } else {
                    if (info.getConnected().contains(connectionType)) {
                        info.unsetConnected(connectionType);
                        result = true;
                    }
                }
            }
        }
        return result;
    }

    /**
     * Set chosen device name. It is a thread-safe operation.
     *
     * @param deviceId chosen device id
     * @param name new device name
     * @return <code>true</code> if name set operation was successful.
     */
    public boolean setDeviceName(int deviceId, @NonNull String name) {
        boolean isSucceed = false;
        synchronized (this) {
            DeviceInformation info = getDeviceInfoUnsafe(deviceId);
            if (info != null) {
                info.setName(name);
                storeDevice(info);
                isSucceed = true;
            }
        }
        return isSucceed;
    }

    /**
     * Find device by name. It is a thread-safe operation.
     *
     * @param name of required device
     * @return device id or Constants#INVALID_DEVICE_ID if device with required name does not exist.
     */
    public int findDeviceByName(@NonNull String name) {
        int result;
        synchronized (this) {
            result =
                    mDevices.stream()
                            .filter(d -> name.equals(d.getName()))
                            .map(DeviceInformation::getId)
                            .findAny()
                            .orElse(Constants.INVALID_DEVICE_ID);
        }
        return result;
    }

    /** @deprecated please use {@link #getCurrentStandByWirelessCapability()} */
    @Deprecated
    @NonNull
    public String getLastActiveWirelessMode() {
        return getCurrentStandByWirelessCapability();
    }

    @Override
    @NonNull
    public String getCurrentStandByWirelessCapability() {
        String cap = CAP_INVALID;
        for (DeviceInformation di : this.getDevices()) {
            if (di.getCapabilityState(DeviceCapability.CAP_WIFI_ANDROIDAUTO) == STANDBY) {
                cap = DeviceCapability.CAP_WIFI_ANDROIDAUTO;
                break;
            }
            if (di.getCapabilityState(DeviceCapability.CAP_WIFI_CARPLAY) == STANDBY) {
                cap = DeviceCapability.CAP_WIFI_CARPLAY;
                break;
            }
        }
        return cap;
    }

    private void clearRuntimeData() {
        for (DeviceInformation di : getDevices()) {
            // clear capabilities
            mLogDog.i(
                    DeviceInformationManagerEnum.CLEAR_RUNTIME_DATA,
                    "cap states and state of the device for d:" + di.getId());
            di.getCapabilityStatus().keySet().removeAll(ALL_CAPABILITIES);

            // clear projection data
            di.setExtraData(PROJECTION_START, null);
            di.setExtraData(PROJECTION_STOP, null);

            // clear states
            di.setState(TransitionState.DISCONNECTED_ALL.toString());

            // clear usb data
            di.setExtraData(USB_BUSNUM, null);
            di.setExtraData(USB_DEVNUM, null);
        }
    }

    @Nullable
    public String getExtraData(int deviceId, @NonNull String key) {
        DeviceInformation di = getDeviceInformation(deviceId);
        return di == null ? null : di.getExtraData(key);
    }

    @Override
    public void onAppStart() {
        synchronized (this) {
            clearRuntimeData();
            ListIterator<DeviceInformation> iterator = mDevices.listIterator();
            while (iterator.hasNext()) {
                DeviceInformation info = iterator.next();
                if (info.getFlag(TO_REMOVE)) {
                    mStorage.delete(info);
                    iterator.remove();
                }
            }

            mDevices.forEach(d -> d.setExtraData(UsbGroupResetHandler.EXTRA_LOCAL_RESET, null));
        }
    }

    @Override
    public void onAppStop() {
        clearRemovedDevicesList();
    }

    private void clearRemovedDevicesList() {
        synchronized (this) {
            String ids =
                    mRemovedDevices.stream()
                            .map(d -> "" + d.getId())
                            .collect(Collectors.joining(","));
            mLogDog.m(DeviceInformationManagerEnum.CLEAR_REMOVED_DEVICES_LIST, ids);
            mRemovedDevices.clear();
        }
    }

    /**
     *
     *
     * <pre>
     * Performs storing in case if extra data is not empty.
     * If we will try to store device without extra data then it can lead to storing empty devices
     * in storage and other services will not have ability to recognize it, work with it
     * and drop it.
     * </pre>
     */
    private void storeDevice(@NonNull DeviceInformation info) {
        if (!TextUtils.isEmpty(info.getExtraData(BT_ADDRESS))) {
            mStorage.save(info);
        }
    }

    private void storeDevices(@NonNull List<DeviceInformation> devices) {
        devices.forEach(this::storeDevice);
    }
}
