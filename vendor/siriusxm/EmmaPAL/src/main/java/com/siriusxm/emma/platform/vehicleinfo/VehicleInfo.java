package com.siriusxm.emma.platform.vehicleinfo;

import androidx.annotation.NonNull;

import com.siriusxm.emma.platform.log.CclLogger;
import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;

public enum VehicleInfo {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                vehicleInfoImpl.getClass().getCanonicalName().getBytes());
    }

    native void initNative();
    native void teardownNative();

    public void init() {
        initNative();
    }

    public void teardown() {
        vehicleInfoImpl.assignEventPtr(IVehicleInfo.INVALID_PTR);
        setVehicleInfoImpl(new NullVehicleInfoImpl());
        teardownNative();
    }

    private IVehicleInfo vehicleInfoImpl = new NullVehicleInfoImpl();

    public void setVehicleInfoImpl(@NonNull IVehicleInfo impl) {
        IVehicleInfo oldImpl = vehicleInfoImpl;
        vehicleInfoImpl = impl;

        // Pull the event ptr from the old impl
        vehicleInfoImpl.assignEventPtr(oldImpl.eventPtr());
    }

    // region JNI Methods
    long position() {
        return vehicleInfoImpl.position();
    }

    long odometer() {
        return vehicleInfoImpl.odometer();
    }

    byte[] vin() {
        return vehicleInfoImpl.vin();
    }

    long iviAudioState() {
        return vehicleInfoImpl.iviAudioState();
    }

    long vehicleLockoutState() {
        return vehicleInfoImpl.vehicleLockoutState();
    }

    byte[] countryCode() {
        return vehicleInfoImpl.countryCode();
    }

    PresetInfo[] presets() { return vehicleInfoImpl.presets(); }

    void setEventPtr(long eventPtr) {
        vehicleInfoImpl.assignEventPtr(eventPtr);
    }
    // endregion
}
