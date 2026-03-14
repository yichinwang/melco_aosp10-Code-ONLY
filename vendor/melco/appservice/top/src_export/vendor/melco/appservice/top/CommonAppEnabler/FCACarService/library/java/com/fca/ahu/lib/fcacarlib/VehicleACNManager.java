/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleACNManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleACNManager extends Manager implements IVehicleACNManager {

    public VehicleACNManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getIMPACT_A() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_A);
    }

    @Override
    public boolean registerIMPACT_AChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_A, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_AChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_AChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_A, callback);
    }

    @Override
    public int getIMPACT_B() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_B);
    }

    @Override
    public boolean registerIMPACT_BChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_B, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_BChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_B, callback);
    }

    @Override
    public int getIMPACT_C() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_C);
    }

    @Override
    public boolean registerIMPACT_CChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_C, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_CChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_C, callback);
    }

    @Override
    public int getIMPACT_D() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_D);
    }

    @Override
    public boolean registerIMPACT_DChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_D, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_DChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_DChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_D, callback);
    }

    @Override
    public int getIMPACT_E() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_E);
    }

    @Override
    public boolean registerIMPACT_EChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_E, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_EChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_EChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_E, callback);
    }

    @Override
    public int getIMPACT_F() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_F);
    }

    @Override
    public boolean registerIMPACT_FChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_F, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_FChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_FChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_F, callback);
    }

    @Override
    public int getIMPACT_G() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_G);
    }

    @Override
    public boolean registerIMPACT_GChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_G, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_GChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_GChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_G, callback);
    }

    @Override
    public int getIMPACT_H() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_H);
    }

    @Override
    public boolean registerIMPACT_HChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_H, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_HChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_HChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_H, callback);
    }

    @Override
    public int getIMPACT_I() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_I);
    }

    @Override
    public boolean registerIMPACT_IChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_I, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_IChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_IChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_I, callback);
    }

    @Override
    public int getIMPACT_K() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_K);
    }

    @Override
    public boolean registerIMPACT_KChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_K, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_KChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_KChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_K, callback);
    }

    @Override
    public int getIMPACT_L() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_L);
    }

    @Override
    public boolean registerIMPACT_LChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_L, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_LChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_L, callback);
    }

    @Override
    public int getIMPACT_M() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_M);
    }

    @Override
    public boolean registerIMPACT_MChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_M, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_MChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_MChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_M, callback);
    }

    @Override
    public int getIMPACT_O() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_O);
    }

    @Override
    public boolean registerIMPACT_OChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_O, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_OChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_OChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_O, callback);
    }

    @Override
    public int getIMPACT_X() throws PropertyNotSupported {
        return getInt(CAEStatic.IMPACT_X);
    }

    @Override
    public boolean registerIMPACT_XChange(FcaIVehicleACNManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IMPACT_X, new ManagerIntChangeCallback<FcaIVehicleACNManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleACNManagerCallback callback, int lid, int value) {
                callback.onIMPACT_XChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIMPACT_XChange(FcaIVehicleACNManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IMPACT_X, callback);
    }
}
