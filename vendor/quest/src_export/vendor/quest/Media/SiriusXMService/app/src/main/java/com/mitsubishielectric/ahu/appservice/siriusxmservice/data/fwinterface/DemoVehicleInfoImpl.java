/*
 * @file      DemoVehicleInfoImpl.java
 * @brief     This vehicle info implementation class for EMMA.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import com.siriusxm.emma.generated.IVehicleInfo.Event;
import com.siriusxm.emma.generated.IVehicleInfo.IviAudioCapableInfo;
import com.siriusxm.emma.generated.IVehicleInfo.IviAudioState;
import com.siriusxm.emma.generated.IVehicleInfo.Odometer;
import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;
import com.siriusxm.emma.generated.IVehicleInfo.VehicleLockoutState;

import com.siriusxm.emma.platform.vehicleinfo.IVehicleInfo;

import java.util.Vector;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @brief This vehicle info implementation class for EMMA.
 */
public class DemoVehicleInfoImpl extends IVehicleInfo {

    /**
     * Member variable for saving preset
     */
    private Vector<PresetInfo> mPresets = new Vector<>();

    /**
     * Member variable for saving is preset loaded or not.
     */
    private final AtomicBoolean mPresetsLoaded = new AtomicBoolean(false);

    /**
     * Member variable to save vehicle lock out state.
     */
    private VehicleLockoutState mVehicleLockoutState = VehicleLockoutState.NotLockedOut;

    /**
     * Member variable audio state.
     */
    private IviAudioState mAudioState;

    /**
     * Member variable odometer reading.
     */
    private Odometer mOdometer;

    /**
     * Member variable country code.
     */
    private String mCountryCode = "US";

    /**
     * @brief Method to get the position.
     * @return long : Position.
     */
    @Override
    public long position() {
        return IVehicleInfo.UNSUPPORTED_LONG;
    }

    /**
     * @brief Method to get odometer.
     * @return long : Odometer.
     */
    @Override
    public long odometer() {
        if (mOdometer == null) {
            mOdometer = new Odometer();
        }
        return Odometer.getCPtr(mOdometer);
    }

    /**
     * @brief Method to get vin.
     * @return byte : VIN.
     */
    @Override
    public byte[] vin() {
        return IVehicleInfo.UNKNOWN_BYTES;
    }

    /**
     * @brief Method to get iviAudioState.
     * @return byte : IviAudioState.
     */
    @Override
    public long iviAudioState() {
        if (mAudioState == null) {
            mAudioState = new IviAudioState();
            mAudioState.setAudioCapableInfo(new IviAudioCapableInfo());
        }
        return IviAudioState.getCPtr(mAudioState);
    }

    /**
     * @brief Method to get VehicleLockoutState.
     * @return long : VehicleLockoutState.
     */
    @Override
    public long vehicleLockoutState() {
        return mVehicleLockoutState.swigValue();
    }

    /**
     * @brief Method to get countryCode.
     * @return byte : CountryCode.
     */
    @Override
    public byte[] countryCode() {
        return mCountryCode.getBytes();
    }

    /**
     * @brief Method to set VehicleLockout.
     * @param lockoutState : VehicleLockoutState;
     */
    void setVehicleLockoutState(VehicleLockoutState lockoutState) {
        mVehicleLockoutState = lockoutState;
        sendEvent(Event.VehicleLockout.swigValue());
    }

    /**
     * @brief To get the presets.
     * @return PresetInfo : Presets.
     */
    @Override
    public PresetInfo[] presets() {
        PresetInfo[] presetInfo = null;
        if (!mPresets.isEmpty()) {
            PresetInfo[] presets = new PresetInfo[mPresets.size()];
            presetInfo = mPresets.toArray(presets);
        }
        return presetInfo;
    }

    /**
     * @brief To init the presets.
     * @param presets : User presets.
     */
    void initPresets(Vector<PresetInfo> presets) {
        synchronized (mPresetsLoaded) {
            if (mPresetsLoaded.compareAndSet(false, true)) {
                mPresets.addAll(presets);
                sendEvent(Event.Preset.swigValue());
            }
        }
    }

    /**
     * @brief To set preset changes.
     * @param preset : User updated preset.
     */
    void setPreset(PresetInfo preset) {
        int index = 0;
        for (PresetInfo oldPreset: mPresets) {
            if (oldPreset.getBankNumber() == preset.getBankNumber() && oldPreset.getIndex() == preset.getIndex()) {
                mPresets.setElementAt(preset, index);
                sendEvent(Event.Preset.swigValue());
                return;
            }
            index++;
        }
        mPresets.add(preset);
        sendEvent(Event.Preset.swigValue());
    }

    /**
     * @brief To remove the preset.
     * @param preset : User removed preset.
     */
    void removePreset(PresetInfo preset) {
        int index = 0;
        for (PresetInfo oldPreset: mPresets) {
            if (oldPreset.getBankNumber() == preset.getBankNumber() && oldPreset.getIndex() == preset.getIndex()) {
                mPresets.remove(index);
                sendEvent(Event.Preset.swigValue());
                return;
            }
            index++;
        }
    }

    /**
     * @brief To get the presets for current profile.
     * @param preset : Preset list for user.
     * @return PresetInfo : User preset list.
     */
    public PresetInfo getPreset(PresetInfo preset) {
        for (PresetInfo oldPreset : mPresets) {
            if (oldPreset.getBankNumber() == preset.getBankNumber() && oldPreset.getIndex() == preset.getIndex()) {
                preset = oldPreset;
                break;
            }
        }
        return preset;
    }

    /**
     * @brief To clear the current user preset.
     */
    void clearPresets() {
        mPresets.clear();
        mPresetsLoaded.set(false);
    }
}

