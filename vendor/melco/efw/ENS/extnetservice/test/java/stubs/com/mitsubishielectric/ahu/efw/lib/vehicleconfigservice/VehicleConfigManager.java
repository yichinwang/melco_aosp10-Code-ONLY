package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.IBinder;
import android.os.RemoteException;

public final class VehicleConfigManager {

    private static VehicleConfigManager sVehicleConfigManager;
    private static IVehicleConfigServiceReader sConfigServiceReader = new VehicleConfigReaderImpl();

    public static VehicleConfigManager getInstance() {
        if (sVehicleConfigManager == null) {
            sVehicleConfigManager = new VehicleConfigManager();
        }
        return sVehicleConfigManager;
    }

    public static void setReaderBinder(IBinder binder) {
        sConfigServiceReader = (IVehicleConfigServiceReader) binder;
    }

    public int getByte(String str, VCByte vcByte) {
        int result = -1;
        try {
            result = sConfigServiceReader.getByte(str, vcByte);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return result;
    }

    public int getString(String str, VCString vcString) {
        int result = -1;
        try {
            result = sConfigServiceReader.getString(str, vcString);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return result;
    }
}
