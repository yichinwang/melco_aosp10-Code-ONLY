package com.siriusxm.emma.platform.vehicleinfo;

import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;


public class NullVehicleInfoImpl extends IVehicleInfo {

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
        return IVehicleInfo.UNSUPPORTED_LONG;
    }

    @Override
    public byte[] countryCode() {
        return IVehicleInfo.UNKNOWN_BYTES;
    }

    @Override
    public PresetInfo[] presets() {
        return new PresetInfo[0];
    }
}
