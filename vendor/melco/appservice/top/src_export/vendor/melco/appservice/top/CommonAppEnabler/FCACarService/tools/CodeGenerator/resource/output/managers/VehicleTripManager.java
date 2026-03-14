/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleTripManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleTripManager extends Manager implements IVehicleTripManager {

    public VehicleTripManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public float getA_EV_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_EV_Miles);
    }

    @Override
    public boolean registerA_EV_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_EV_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_EV_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_EV_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_EV_Miles, callback);
    }

    @Override
    public float getA_Hybrid_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_Hybrid_Miles);
    }

    @Override
    public boolean registerA_Hybrid_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_Hybrid_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_Hybrid_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_Hybrid_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_Hybrid_Miles, callback);
    }

    @Override
    public float getA_KMpL() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_KMpL);
    }

    @Override
    public boolean registerA_KMpLChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_KMpL, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_KMpLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_KMpLChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_KMpL, callback);
    }

    @Override
    public float getA_MPG() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_MPG);
    }

    @Override
    public boolean registerA_MPGChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_MPG, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_MPGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_MPGChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_MPG, callback);
    }

    @Override
    public float getA_Total_Dist_Kilometers() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_Total_Dist_Kilometers);
    }

    @Override
    public boolean registerA_Total_Dist_KilometersChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_Total_Dist_Kilometers, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_Total_Dist_KilometersChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_Total_Dist_KilometersChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_Total_Dist_Kilometers, callback);
    }

    @Override
    public float getA_Total_Dist_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.A_Total_Dist_Miles);
    }

    @Override
    public boolean registerA_Total_Dist_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.A_Total_Dist_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onA_Total_Dist_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterA_Total_Dist_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.A_Total_Dist_Miles, callback);
    }

    @Override
    public float getB_EV_Kilometers() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_EV_Kilometers);
    }

    @Override
    public boolean registerB_EV_KilometersChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_EV_Kilometers, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_EV_KilometersChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_EV_KilometersChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_EV_Kilometers, callback);
    }

    @Override
    public float getB_EV_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_EV_Miles);
    }

    @Override
    public boolean registerB_EV_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_EV_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_EV_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_EV_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_EV_Miles, callback);
    }

    @Override
    public float getB_Hybrid_Kilometers() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_Hybrid_Kilometers);
    }

    @Override
    public boolean registerB_Hybrid_KilometersChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_Hybrid_Kilometers, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_Hybrid_KilometersChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_Hybrid_KilometersChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_Hybrid_Kilometers, callback);
    }

    @Override
    public float getB_Hybrid_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_Hybrid_Miles);
    }

    @Override
    public boolean registerB_Hybrid_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_Hybrid_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_Hybrid_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_Hybrid_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_Hybrid_Miles, callback);
    }

    @Override
    public float getB_KMpL() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_KMpL);
    }

    @Override
    public boolean registerB_KMpLChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_KMpL, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_KMpLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_KMpLChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_KMpL, callback);
    }

    @Override
    public float getB_MPG() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_MPG);
    }

    @Override
    public boolean registerB_MPGChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_MPG, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_MPGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_MPGChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_MPG, callback);
    }

    @Override
    public float getB_Total_Dist_Kilometers() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_Total_Dist_Kilometers);
    }

    @Override
    public boolean registerB_Total_Dist_KilometersChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_Total_Dist_Kilometers, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_Total_Dist_KilometersChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_Total_Dist_KilometersChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_Total_Dist_Kilometers, callback);
    }

    @Override
    public float getB_Total_Dist_Miles() throws PropertyNotSupported {
        return getFloat(CAEStatic.B_Total_Dist_Miles);
    }

    @Override
    public boolean registerB_Total_Dist_MilesChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.B_Total_Dist_Miles, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onB_Total_Dist_MilesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterB_Total_Dist_MilesChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.B_Total_Dist_Miles, callback);
    }

    @Override
    public int getMtrAPwrUsageDisp() throws PropertyNotSupported {
        return getInt(CAEStatic.MtrAPwrUsageDisp);
    }

    @Override
    public boolean registerMtrAPwrUsageDispChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MtrAPwrUsageDisp, new ManagerIntChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleTripManagerCallback callback, int lid, int value) {
                callback.onMtrAPwrUsageDispChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMtrAPwrUsageDispChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MtrAPwrUsageDisp, callback);
    }

    @Override
    public int getMtrBPwrUsageDisp() throws PropertyNotSupported {
        return getInt(CAEStatic.MtrBPwrUsageDisp);
    }

    @Override
    public boolean registerMtrBPwrUsageDispChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MtrBPwrUsageDisp, new ManagerIntChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleTripManagerCallback callback, int lid, int value) {
                callback.onMtrBPwrUsageDispChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMtrBPwrUsageDispChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MtrBPwrUsageDisp, callback);
    }

    @Override
    public int getResetTripAPlusACK() throws PropertyNotSupported {
        return getInt(CAEStatic.ResetTripAPlusACK);
    }

    @Override
    public boolean registerResetTripAPlusACKChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ResetTripAPlusACK, new ManagerIntChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleTripManagerCallback callback, int lid, int value) {
                callback.onResetTripAPlusACKChange(value);
            }
        });
    }

    @Override
    public boolean unregisterResetTripAPlusACKChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ResetTripAPlusACK, callback);
    }

    @Override
    public int getResetTripBPlusACK() throws PropertyNotSupported {
        return getInt(CAEStatic.ResetTripBPlusACK);
    }

    @Override
    public boolean registerResetTripBPlusACKChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ResetTripBPlusACK, new ManagerIntChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleTripManagerCallback callback, int lid, int value) {
                callback.onResetTripBPlusACKChange(value);
            }
        });
    }

    @Override
    public boolean unregisterResetTripBPlusACKChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ResetTripBPlusACK, callback);
    }

    @Override
    public float getTrlrTripDist() throws PropertyNotSupported {
        return getFloat(CAEStatic.TrlrTripDist);
    }

    @Override
    public boolean registerTrlrTripDistChange(FcaIVehicleTripManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrlrTripDist, new ManagerFloatChangeCallback<FcaIVehicleTripManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleTripManagerCallback callback, int lid, float value) {
                callback.onTrlrTripDistChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrTripDistChange(FcaIVehicleTripManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrlrTripDist, callback);
    }
}
