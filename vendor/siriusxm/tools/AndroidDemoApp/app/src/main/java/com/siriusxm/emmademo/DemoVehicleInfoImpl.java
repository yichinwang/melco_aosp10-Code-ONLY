package com.siriusxm.emmademo;

import android.text.TextUtils;
import android.util.Log;

import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.VectorStringType;
import com.siriusxm.emma.platform.vehicleinfo.IVehicleInfo;
import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;
import com.siriusxm.emma.generated.IVehicleInfo.PresetOrigin;
import com.siriusxm.emma.generated.IVehicleInfo.VehicleLockoutState;
import com.siriusxm.emma.generated.IVehicleInfo.Event;

import java.util.concurrent.atomic.AtomicBoolean;


public class DemoVehicleInfoImpl extends IVehicleInfo {
    static {
        System.loadLibrary("android_emma_pal_wrapper");
    }

    private VehicleLockoutState m_vehicleLockoutState = VehicleLockoutState.NotLockedOut;
    private java.util.Vector<PresetInfo> m_presets = new java.util.Vector<>();
    private final AtomicBoolean m_presetsLoaded = new AtomicBoolean(false);

    @Override
    public long position() {
        return IVehicleInfo.UNSUPPORTED_LONG;
    }

    @Override
    public long odometer() {
        return IVehicleInfo.UNSUPPORTED_LONG;
    }

    @Override
    public byte[] vin() {
        return IVehicleInfo.UNKNOWN_BYTES;
    }

    @Override
    public long iviAudioState() {
        return IVehicleInfo.UNSUPPORTED_LONG;
    }

    @Override
    public long vehicleLockoutState() {
        Log.d("DemoVehicleInfoImpl", "vehicleLockoutState");
        return m_vehicleLockoutState.swigValue();
    }

    @Override
    public byte[] countryCode() {
        return "US".getBytes();
    }

    @Override
    public PresetInfo[] presets() {
        initPresets();
        if (!m_presets.isEmpty()) {
            PresetInfo[] presets = new PresetInfo[m_presets.size()];
            return m_presets.toArray(presets);
        } else {
            return null;
        }
    }

    public void initPresets() {
        synchronized (m_presetsLoaded) {
            if(m_presetsLoaded.compareAndSet(false, true)) {
                Presets presets = new Presets();

                IUserDataService userDataService = ServiceUtil.getUserDataService();
                if ((userDataService == null) || !userDataService.getPresets(presets).isSuccessful()) {
                    m_presetsLoaded.set(false);
                    return;
                }

                VectorStringType keys = presets.getKeys();
                for (int i = 0; i < keys.size(); i++) {
                    String key = keys.at(i).get();
                    PresetInfo preset_info = new PresetInfo();
                    preset_info.setOrigin(PresetOrigin.User);
                    preset_info.setContentId(key);
                    String[] parsed_key = TextUtils.split(key, "-");
                    preset_info.setBankNumber(Integer.parseInt(parsed_key[0]));
                    preset_info.setIndex(Integer.parseInt(parsed_key[1]));
                    m_presets.add(preset_info);
                }
                sendEvent(Event.Preset.swigValue());
            }
        }
    }

    public void setPreset(PresetInfo preset) {
        initPresets();
        int index = 0;
        for (PresetInfo old_preset: m_presets) {
            if (old_preset.getBankNumber() == preset.getBankNumber() && old_preset.getIndex() == preset.getIndex()) {
                m_presets.setElementAt(preset, index);
                sendEvent(Event.Preset.swigValue());
                return;
            }
            index++;
        }
        m_presets.add(preset);
        sendEvent(Event.Preset.swigValue());
    }

    public PresetInfo getPreset(PresetInfo preset) {
        initPresets();
        for (PresetInfo old_preset: m_presets) {
            if (old_preset.getBankNumber() == preset.getBankNumber() && old_preset.getIndex() == preset.getIndex()) {
                return old_preset;
            }
        }
        return preset;
    }

    void removePreset(PresetInfo preset) {
        initPresets();
        int index = 0;
        for (PresetInfo old_preset: m_presets) {
            if (old_preset.getBankNumber() == preset.getBankNumber() && old_preset.getIndex() == preset.getIndex()) {
                m_presets.remove(index);
                sendEvent(Event.Preset.swigValue());
                return;
            }
            index++;
        }
    }

    void toggleVehicleLockoutState(){
        Log.d("DemoVehicleInfoImpl", "toggleVehicleLockoutState");
        m_vehicleLockoutState = m_vehicleLockoutState == VehicleLockoutState.LockedOut ? VehicleLockoutState.NotLockedOut : VehicleLockoutState.LockedOut;
        sendEvent(Event.VehicleLockout.swigValue());
    }
}
