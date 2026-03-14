/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleCruiseControlManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleCruiseControlManager extends Manager implements IVehicleCruiseControlManager {

    public VehicleCruiseControlManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getACC_DistSwDec() throws PropertyNotSupported {
        return getInt(CAEStatic.ACC_DistSwDec);
    }

    @Override
    public boolean registerACC_DistSwDecChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ACC_DistSwDec, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onACC_DistSwDecChange(value);
            }
        });
    }

    @Override
    public boolean unregisterACC_DistSwDecChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ACC_DistSwDec, callback);
    }

    @Override
    public int getACC_DistSwInc() throws PropertyNotSupported {
        return getInt(CAEStatic.ACC_DistSwInc);
    }

    @Override
    public boolean registerACC_DistSwIncChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ACC_DistSwInc, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onACC_DistSwIncChange(value);
            }
        });
    }

    @Override
    public boolean unregisterACC_DistSwIncChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ACC_DistSwInc, callback);
    }

    @Override
    public int getACC_On() throws PropertyNotSupported {
        return getInt(CAEStatic.ACC_On);
    }

    @Override
    public boolean registerACC_OnChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ACC_On, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onACC_OnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterACC_OnChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ACC_On, callback);
    }

    @Override
    public int getAcceleratorSts() throws PropertyNotSupported {
        return getInt(CAEStatic.AcceleratorSts);
    }

    @Override
    public boolean registerAcceleratorStsChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AcceleratorSts, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onAcceleratorStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAcceleratorStsChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AcceleratorSts, callback);
    }

    @Override
    public int getAdaptiveCruiseEngaged() throws PropertyNotSupported {
        return getInt(CAEStatic.AdaptiveCruiseEngaged);
    }

    @Override
    public boolean registerAdaptiveCruiseEngagedChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AdaptiveCruiseEngaged, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onAdaptiveCruiseEngagedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAdaptiveCruiseEngagedChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AdaptiveCruiseEngaged, callback);
    }

    @Override
    public int getCC_SetSpdDsplMPH() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.CC_SetSpdDsplMPH);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerCC_SetSpdDsplMPHChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.CC_SetSpdDsplMPH, new ManagerFloatChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onCC_SetSpdDsplMPHChange(Integer.MAX_VALUE);
                } else {
                    callback.onCC_SetSpdDsplMPHChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterCC_SetSpdDsplMPHChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.CC_SetSpdDsplMPH, callback);
    }

    @Override
    public int getCRUISE_EGD() throws PropertyNotSupported {
        return getInt(CAEStatic.CRUISE_EGD);
    }

    @Override
    public boolean registerCRUISE_EGDChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CRUISE_EGD, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onCRUISE_EGDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCRUISE_EGDChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CRUISE_EGD, callback);
    }

    @Override
    public int getCruiseControlOnOffSts() throws PropertyNotSupported {
        return getInt(CAEStatic.CruiseControlOnOffSts);
    }

    @Override
    public boolean registerCruiseControlOnOffStsChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CruiseControlOnOffSts, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onCruiseControlOnOffStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCruiseControlOnOffStsChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CruiseControlOnOffSts, callback);
    }

    @Override
    public int getCrusCnclSwitch() throws PropertyNotSupported {
        return getInt(CAEStatic.CrusCnclSwitch);
    }

    @Override
    public boolean registerCrusCnclSwitchChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CrusCnclSwitch, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onCrusCnclSwitchChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCrusCnclSwitchChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CrusCnclSwitch, callback);
    }

    @Override
    public int getDeceleratorSts() throws PropertyNotSupported {
        return getInt(CAEStatic.DeceleratorSts);
    }

    @Override
    public boolean registerDeceleratorStsChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DeceleratorSts, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onDeceleratorStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDeceleratorStsChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DeceleratorSts, callback);
    }

    @Override
    public int getLANE_DEPART_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.LANE_DEPART_STAT);
    }

    @Override
    public boolean registerLANE_DEPART_STATChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LANE_DEPART_STAT, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onLANE_DEPART_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLANE_DEPART_STATChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LANE_DEPART_STAT, callback);
    }

    @Override
    public float getRel_Pdl_ENG() throws PropertyNotSupported {
        return getFloat(CAEStatic.Rel_Pdl_ENG);
    }

    @Override
    public boolean registerRel_Pdl_ENGChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Rel_Pdl_ENG, new ManagerFloatChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, float value) {
                callback.onRel_Pdl_ENGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRel_Pdl_ENGChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Rel_Pdl_ENG, callback);
    }

    @Override
    public float getRel_Thrt_ENG() throws PropertyNotSupported {
        return getFloat(CAEStatic.Rel_Thrt_ENG);
    }

    @Override
    public boolean registerRel_Thrt_ENGChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Rel_Thrt_ENG, new ManagerFloatChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, float value) {
                callback.onRel_Thrt_ENGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRel_Thrt_ENGChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Rel_Thrt_ENG, callback);
    }

    @Override
    public int getResumeSwitch() throws PropertyNotSupported {
        return getInt(CAEStatic.ResumeSwitch);
    }

    @Override
    public boolean registerResumeSwitchChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ResumeSwitch, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onResumeSwitchChange(value);
            }
        });
    }

    @Override
    public boolean unregisterResumeSwitchChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ResumeSwitch, callback);
    }

    @Override
    public int getSPEED_CTRL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.SPEED_CTRL_STAT);
    }

    @Override
    public boolean registerSPEED_CTRL_STATChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SPEED_CTRL_STAT, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onSPEED_CTRL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSPEED_CTRL_STATChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SPEED_CTRL_STAT, callback);
    }

    @Override
    public int getSPEED_LMT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.SPEED_LMT_STAT);
    }

    @Override
    public boolean registerSPEED_LMT_STATChange(FcaIVehicleCruiseControlManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SPEED_LMT_STAT, new ManagerIntChangeCallback<FcaIVehicleCruiseControlManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleCruiseControlManagerCallback callback, int lid, int value) {
                callback.onSPEED_LMT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSPEED_LMT_STATChange(FcaIVehicleCruiseControlManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SPEED_LMT_STAT, callback);
    }
}
