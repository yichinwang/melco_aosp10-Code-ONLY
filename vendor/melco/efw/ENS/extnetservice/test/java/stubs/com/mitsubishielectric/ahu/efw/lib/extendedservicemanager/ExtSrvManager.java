package com.mitsubishielectric.ahu.efw.lib.extendedservicemanager;

import android.os.Binder;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigReaderImpl;

public final class ExtSrvManager {

    private static boolean sReturnNull = false;

    private static final String VCSR = Const.VEHICLE_CONFIG_READER_SERVICE;

    public static void setBinder(IBinder var0) {}

    public static void setReturnNull(boolean shouldReturnNull) {
        sReturnNull = shouldReturnNull;
    }

    public static ExtSrvManager getInstance() {
        return new ExtSrvManager();
    }

    public void addService(String var1, IBinder var2) {}

    public IBinder getService(String var1) {
        IBinder result = null;
        if (!sReturnNull) {
            result = VCSR.equals(var1) ? new VehicleConfigReaderImpl() : new Binder();
        }
        return result;
    }
}
