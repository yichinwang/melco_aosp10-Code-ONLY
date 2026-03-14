/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleWarningManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleWarningManager extends Manager implements IVehicleWarningManager {

    public VehicleWarningManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getABS_BrkEvt() throws PropertyNotSupported {
        return getInt(CAEStatic.ABS_BrkEvt);
    }

    @Override
    public boolean registerABS_BrkEvtChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ABS_BrkEvt, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onABS_BrkEvtChange(value);
            }
        });
    }

    @Override
    public boolean unregisterABS_BrkEvtChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ABS_BrkEvt, callback);
    }

    @Override
    public int getABS_IND_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.ABS_IND_STAT);
    }

    @Override
    public boolean registerABS_IND_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ABS_IND_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onABS_IND_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterABS_IND_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ABS_IND_STAT, callback);
    }

    @Override
    public int getABS_IndLmp_On_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.ABS_IndLmp_On_Rq);
    }

    @Override
    public boolean registerABS_IndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ABS_IndLmp_On_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onABS_IndLmp_On_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterABS_IndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ABS_IndLmp_On_Rq, callback);
    }

    @Override
    public int getAC_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.AC_Stat);
    }

    @Override
    public boolean registerAC_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AC_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAC_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAC_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AC_Stat, callback);
    }

    @Override
    public int getACC_WARN_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.ACC_WARN_STAT);
    }

    @Override
    public boolean registerACC_WARN_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ACC_WARN_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onACC_WARN_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterACC_WARN_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ACC_WARN_STAT, callback);
    }

    @Override
    public int getAdblue_FL_LVL() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Adblue_FL_LVL);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerAdblue_FL_LVLChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Adblue_FL_LVL, new ManagerFloatChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleWarningManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onAdblue_FL_LVLChange(Integer.MAX_VALUE);
                } else {
                    callback.onAdblue_FL_LVLChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAdblue_FL_LVLChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Adblue_FL_LVL, callback);
    }

    @Override
    public int getAdblue_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Adblue_Stat);
    }

    @Override
    public boolean registerAdblue_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Adblue_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAdblue_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAdblue_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Adblue_Stat, callback);
    }

    @Override
    public int getAHBFault() throws PropertyNotSupported {
        return getInt(CAEStatic.AHBFault);
    }

    @Override
    public boolean registerAHBFaultChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AHBFault, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAHBFaultChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAHBFaultChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AHBFault, callback);
    }

    @Override
    public int getAIR_BAG_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.AIR_BAG_STAT);
    }

    @Override
    public boolean registerAIR_BAG_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AIR_BAG_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAIR_BAG_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAIR_BAG_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AIR_BAG_STAT, callback);
    }

    @Override
    public int getAirbagIndLamp() throws PropertyNotSupported {
        return getInt(CAEStatic.AirbagIndLamp);
    }

    @Override
    public boolean registerAirbagIndLampChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AirbagIndLamp, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAirbagIndLampChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAirbagIndLampChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AirbagIndLamp, callback);
    }

    @Override
    public int getASCM_Srv() throws PropertyNotSupported {
        return getInt(CAEStatic.ASCM_Srv);
    }

    @Override
    public boolean registerASCM_SrvChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASCM_Srv, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onASCM_SrvChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASCM_SrvChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASCM_Srv, callback);
    }

    @Override
    public int getASCM_SysFail() throws PropertyNotSupported {
        return getInt(CAEStatic.ASCM_SysFail);
    }

    @Override
    public boolean registerASCM_SysFailChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASCM_SysFail, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onASCM_SysFailChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASCM_SysFailChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASCM_SysFail, callback);
    }

    @Override
    public int getAutomaticOilChange() throws PropertyNotSupported {
        return getInt(CAEStatic.AutomaticOilChange);
    }

    @Override
    public boolean registerAutomaticOilChangeChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AutomaticOilChange, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAutomaticOilChangeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAutomaticOilChangeChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AutomaticOilChange, callback);
    }

    @Override
    public int getAWD_service_stat() throws PropertyNotSupported {
        return getInt(CAEStatic.AWD_service_stat);
    }

    @Override
    public boolean registerAWD_service_statChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AWD_service_stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onAWD_service_statChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAWD_service_statChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AWD_service_stat, callback);
    }

    @Override
    public int getBatt_ST_Crit() throws PropertyNotSupported {
        return getInt(CAEStatic.Batt_ST_Crit);
    }

    @Override
    public boolean registerBatt_ST_CritChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Batt_ST_Crit, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onBatt_ST_CritChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatt_ST_CritChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Batt_ST_Crit, callback);
    }

    @Override
    public int getBoostVacGauge() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BoostVacGauge);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBoostVacGaugeChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BoostVacGauge, new ManagerFloatChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleWarningManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBoostVacGaugeChange(Integer.MAX_VALUE);
                } else {
                    callback.onBoostVacGaugeChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBoostVacGaugeChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BoostVacGauge, callback);
    }

    @Override
    public int getBRAKE_PAD_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.BRAKE_PAD_STAT);
    }

    @Override
    public boolean registerBRAKE_PAD_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BRAKE_PAD_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onBRAKE_PAD_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBRAKE_PAD_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BRAKE_PAD_STAT, callback);
    }

    @Override
    public int getBrakeIndicationLampStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.BrakeIndicationLampStatus);
    }

    @Override
    public boolean registerBrakeIndicationLampStatusChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BrakeIndicationLampStatus, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onBrakeIndicationLampStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrakeIndicationLampStatusChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BrakeIndicationLampStatus, callback);
    }

    @Override
    public int getBRK_IND_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.BRK_IND_STAT);
    }

    @Override
    public boolean registerBRK_IND_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BRK_IND_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onBRK_IND_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBRK_IND_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BRK_IND_STAT, callback);
    }

    @Override
    public int getBrkPdl_Flt() throws PropertyNotSupported {
        return getInt(CAEStatic.BrkPdl_Flt);
    }

    @Override
    public boolean registerBrkPdl_FltChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BrkPdl_Flt, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onBrkPdl_FltChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrkPdl_FltChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BrkPdl_Flt, callback);
    }

    @Override
    public int getCARGO_LT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.CARGO_LT_STAT);
    }

    @Override
    public boolean registerCARGO_LT_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CARGO_LT_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onCARGO_LT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCARGO_LT_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CARGO_LT_STAT, callback);
    }

    @Override
    public int getCATALYST_TEMP_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.CATALYST_TEMP_STAT);
    }

    @Override
    public boolean registerCATALYST_TEMP_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CATALYST_TEMP_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onCATALYST_TEMP_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCATALYST_TEMP_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CATALYST_TEMP_STAT, callback);
    }

    @Override
    public int getChrgSysFault() throws PropertyNotSupported {
        return getInt(CAEStatic.ChrgSysFault);
    }

    @Override
    public boolean registerChrgSysFaultChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ChrgSysFault, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onChrgSysFaultChange(value);
            }
        });
    }

    @Override
    public boolean unregisterChrgSysFaultChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ChrgSysFault, callback);
    }

    @Override
    public int getCHRGSystemFail() throws PropertyNotSupported {
        return getInt(CAEStatic.CHRGSystemFail);
    }

    @Override
    public boolean registerCHRGSystemFailChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CHRGSystemFail, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onCHRGSystemFailChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCHRGSystemFailChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CHRGSystemFail, callback);
    }

    @Override
    public int getCruise_Lamp_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Cruise_Lamp_Stat);
    }

    @Override
    public boolean registerCruise_Lamp_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Cruise_Lamp_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onCruise_Lamp_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCruise_Lamp_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Cruise_Lamp_Stat, callback);
    }

    @Override
    public int getCRUISE_SET_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.CRUISE_SET_STAT);
    }

    @Override
    public boolean registerCRUISE_SET_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CRUISE_SET_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onCRUISE_SET_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCRUISE_SET_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CRUISE_SET_STAT, callback);
    }

    @Override
    public int getDamping_system_stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Damping_system_stat);
    }

    @Override
    public boolean registerDamping_system_statChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Damping_system_stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDamping_system_statChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDamping_system_statChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Damping_system_stat, callback);
    }

    @Override
    public int getDay_Night_Mode() throws PropertyNotSupported {
        return getInt(CAEStatic.Day_Night_Mode);
    }

    @Override
    public boolean registerDay_Night_ModeChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Day_Night_Mode, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDay_Night_ModeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDay_Night_ModeChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Day_Night_Mode, callback);
    }

    @Override
    public int getDef_stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Def_stat);
    }

    @Override
    public boolean registerDef_statChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Def_stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDef_statChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDef_statChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Def_stat, callback);
    }

    @Override
    public int getDpfDefWarningStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.DpfDefWarningStatus);
    }

    @Override
    public boolean registerDpfDefWarningStatusChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DpfDefWarningStatus, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDpfDefWarningStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDpfDefWarningStatusChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DpfDefWarningStatus, callback);
    }

    @Override
    public int getDriverBelt() throws PropertyNotSupported {
        return getInt(CAEStatic.DriverBelt);
    }

    @Override
    public boolean registerDriverBeltChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DriverBelt, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDriverBeltChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDriverBeltChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DriverBelt, callback);
    }

    @Override
    public int getDRV_AJAR() throws PropertyNotSupported {
        return getInt(CAEStatic.DRV_AJAR);
    }

    @Override
    public boolean registerDRV_AJARChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DRV_AJAR, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onDRV_AJARChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDRV_AJARChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DRV_AJAR, callback);
    }

    @Override
    public int getE_Mode_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.E_Mode_Sts);
    }

    @Override
    public boolean registerE_Mode_StsChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.E_Mode_Sts, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onE_Mode_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterE_Mode_StsChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.E_Mode_Sts, callback);
    }

    @Override
    public int getEBL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.EBL_STAT);
    }

    @Override
    public boolean registerEBL_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EBL_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEBL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEBL_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EBL_STAT, callback);
    }

    @Override
    public int getEC_MirrStat() throws PropertyNotSupported {
        return getInt(CAEStatic.EC_MirrStat);
    }

    @Override
    public boolean registerEC_MirrStatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EC_MirrStat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEC_MirrStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEC_MirrStatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EC_MirrStat, callback);
    }

    @Override
    public int getECO_MODE_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.ECO_MODE_STAT);
    }

    @Override
    public boolean registerECO_MODE_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ECO_MODE_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onECO_MODE_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterECO_MODE_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ECO_MODE_STAT, callback);
    }

    @Override
    public int getELEC_STAB_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.ELEC_STAB_STAT);
    }

    @Override
    public boolean registerELEC_STAB_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ELEC_STAB_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onELEC_STAB_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterELEC_STAB_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ELEC_STAB_STAT, callback);
    }

    @Override
    public int getElectric_Wrench_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Electric_Wrench_Stat);
    }

    @Override
    public boolean registerElectric_Wrench_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Electric_Wrench_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onElectric_Wrench_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterElectric_Wrench_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Electric_Wrench_Stat, callback);
    }

    @Override
    public int getEngine_MIL_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Engine_MIL_Stat);
    }

    @Override
    public boolean registerEngine_MIL_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Engine_MIL_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngine_MIL_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngine_MIL_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Engine_MIL_Stat, callback);
    }

    @Override
    public int getEngine_Temp_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Engine_Temp_Stat);
    }

    @Override
    public boolean registerEngine_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Engine_Temp_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngine_Temp_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngine_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Engine_Temp_Stat, callback);
    }

    @Override
    public int getEngineOilOverTemp() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilOverTemp);
    }

    @Override
    public boolean registerEngineOilOverTempChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilOverTemp, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngineOilOverTempChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilOverTempChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilOverTemp, callback);
    }

    @Override
    public int getEngineSpeedFailSts_W() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineSpeedFailSts_W);
    }

    @Override
    public boolean registerEngineSpeedFailSts_WChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineSpeedFailSts_W, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngineSpeedFailSts_WChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineSpeedFailSts_WChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineSpeedFailSts_W, callback);
    }

    @Override
    public int getEngineWaterTempFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineWaterTempFailSts);
    }

    @Override
    public boolean registerEngineWaterTempFailStsChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineWaterTempFailSts, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngineWaterTempFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineWaterTempFailStsChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineWaterTempFailSts, callback);
    }

    @Override
    public int getEngineWaterTempWarningLightSts() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineWaterTempWarningLightSts);
    }

    @Override
    public boolean registerEngineWaterTempWarningLightStsChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineWaterTempWarningLightSts, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngineWaterTempWarningLightStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineWaterTempWarningLightStsChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineWaterTempWarningLightSts, callback);
    }

    @Override
    public int getEngOilIndLmp_On_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.EngOilIndLmp_On_Rq);
    }

    @Override
    public boolean registerEngOilIndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngOilIndLmp_On_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEngOilIndLmp_On_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngOilIndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngOilIndLmp_On_Rq, callback);
    }

    @Override
    public int getEPB_WARN_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.EPB_WARN_STAT);
    }

    @Override
    public boolean registerEPB_WARN_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPB_WARN_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEPB_WARN_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPB_WARN_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPB_WARN_STAT, callback);
    }

    @Override
    public int getEPS_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.EPS_Stat);
    }

    @Override
    public boolean registerEPS_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPS_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEPS_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPS_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPS_Stat, callback);
    }

    @Override
    public int getEPS_Warn_Disp_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.EPS_Warn_Disp_Rq);
    }

    @Override
    public boolean registerEPS_Warn_Disp_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPS_Warn_Disp_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEPS_Warn_Disp_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPS_Warn_Disp_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPS_Warn_Disp_Rq, callback);
    }

    @Override
    public int getErrSys_1() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_1);
    }

    @Override
    public boolean registerErrSys_1Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_1, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onErrSys_1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_1Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_1, callback);
    }

    @Override
    public int getErrSys_2() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_2);
    }

    @Override
    public boolean registerErrSys_2Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_2, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onErrSys_2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_2Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_2, callback);
    }

    @Override
    public int getErrSys_3() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_3);
    }

    @Override
    public boolean registerErrSys_3Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_3, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onErrSys_3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_3Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_3, callback);
    }

    @Override
    public int getErrSys_4() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_4);
    }

    @Override
    public boolean registerErrSys_4Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_4, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onErrSys_4Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_4Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_4, callback);
    }

    @Override
    public int getErrSys_5() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_5);
    }

    @Override
    public boolean registerErrSys_5Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_5, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onErrSys_5Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_5Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_5, callback);
    }

    @Override
    public int getESC_CtrlLmp_Info() throws PropertyNotSupported {
        return getInt(CAEStatic.ESC_CtrlLmp_Info);
    }

    @Override
    public boolean registerESC_CtrlLmp_InfoChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESC_CtrlLmp_Info, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onESC_CtrlLmp_InfoChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESC_CtrlLmp_InfoChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESC_CtrlLmp_Info, callback);
    }

    @Override
    public int getESC_OFF_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.ESC_OFF_STAT);
    }

    @Override
    public boolean registerESC_OFF_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESC_OFF_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onESC_OFF_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESC_OFF_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESC_OFF_STAT, callback);
    }

    @Override
    public int getESCActive_Timer() throws PropertyNotSupported {
        return getInt(CAEStatic.ESCActive_Timer);
    }

    @Override
    public boolean registerESCActive_TimerChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESCActive_Timer, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onESCActive_TimerChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESCActive_TimerChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESCActive_Timer, callback);
    }

    @Override
    public int getESP_Off_IndLmp_On_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.ESP_Off_IndLmp_On_Rq);
    }

    @Override
    public boolean registerESP_Off_IndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESP_Off_IndLmp_On_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onESP_Off_IndLmp_On_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESP_Off_IndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESP_Off_IndLmp_On_Rq, callback);
    }

    @Override
    public int getETC_Control_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.ETC_Control_Stat);
    }

    @Override
    public boolean registerETC_Control_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ETC_Control_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onETC_Control_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterETC_Control_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ETC_Control_Stat, callback);
    }

    @Override
    public int getETC_IND_LMP() throws PropertyNotSupported {
        return getInt(CAEStatic.ETC_IND_LMP);
    }

    @Override
    public boolean registerETC_IND_LMPChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ETC_IND_LMP, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onETC_IND_LMPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterETC_IND_LMPChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ETC_IND_LMP, callback);
    }

    @Override
    public int getEXH_BRK_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.EXH_BRK_STAT);
    }

    @Override
    public boolean registerEXH_BRK_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EXH_BRK_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onEXH_BRK_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEXH_BRK_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EXH_BRK_STAT, callback);
    }

    @Override
    public int getFCW_System_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.FCW_System_Stat);
    }

    @Override
    public boolean registerFCW_System_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FCW_System_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFCW_System_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFCW_System_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FCW_System_Stat, callback);
    }

    @Override
    public int getFour_WD_Service_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Four_WD_Service_Stat);
    }

    @Override
    public boolean registerFour_WD_Service_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Four_WD_Service_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFour_WD_Service_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFour_WD_Service_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Four_WD_Service_Stat, callback);
    }

    @Override
    public int getFT_FOG_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.FT_FOG_STAT);
    }

    @Override
    public boolean registerFT_FOG_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FT_FOG_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFT_FOG_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFT_FOG_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FT_FOG_STAT, callback);
    }

    @Override
    public int getFuel_Cap_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Fuel_Cap_Stat);
    }

    @Override
    public boolean registerFuel_Cap_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Fuel_Cap_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFuel_Cap_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFuel_Cap_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Fuel_Cap_Stat, callback);
    }

    @Override
    public int getFUEL_CUT_OFF_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.FUEL_CUT_OFF_STAT);
    }

    @Override
    public boolean registerFUEL_CUT_OFF_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FUEL_CUT_OFF_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFUEL_CUT_OFF_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFUEL_CUT_OFF_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FUEL_CUT_OFF_STAT, callback);
    }

    @Override
    public int getFuelLvlLow() throws PropertyNotSupported {
        return getInt(CAEStatic.FuelLvlLow);
    }

    @Override
    public boolean registerFuelLvlLowChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FuelLvlLow, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFuelLvlLowChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFuelLvlLowChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FuelLvlLow, callback);
    }

    @Override
    public int getFunctionLamp() throws PropertyNotSupported {
        return getInt(CAEStatic.FunctionLamp);
    }

    @Override
    public boolean registerFunctionLampChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FunctionLamp, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onFunctionLampChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFunctionLampChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FunctionLamp, callback);
    }

    @Override
    public int getGasPedalPositionFailSts_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.GasPedalPositionFailSts_VDCM);
    }

    @Override
    public boolean registerGasPedalPositionFailSts_VDCMChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GasPedalPositionFailSts_VDCM, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onGasPedalPositionFailSts_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGasPedalPositionFailSts_VDCMChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GasPedalPositionFailSts_VDCM, callback);
    }

    @Override
    public int getGasPedalPositionFailSts_W() throws PropertyNotSupported {
        return getInt(CAEStatic.GasPedalPositionFailSts_W);
    }

    @Override
    public boolean registerGasPedalPositionFailSts_WChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GasPedalPositionFailSts_W, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onGasPedalPositionFailSts_WChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGasPedalPositionFailSts_WChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GasPedalPositionFailSts_W, callback);
    }

    @Override
    public int getHDLT_LVL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.HDLT_LVL_STAT);
    }

    @Override
    public boolean registerHDLT_LVL_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDLT_LVL_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onHDLT_LVL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDLT_LVL_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDLT_LVL_STAT, callback);
    }

    @Override
    public int getHEV_LMP_RQ() throws PropertyNotSupported {
        return getInt(CAEStatic.HEV_LMP_RQ);
    }

    @Override
    public boolean registerHEV_LMP_RQChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HEV_LMP_RQ, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onHEV_LMP_RQChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHEV_LMP_RQChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HEV_LMP_RQ, callback);
    }

    @Override
    public int getHI_BEAM_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.HI_BEAM_STAT);
    }

    @Override
    public boolean registerHI_BEAM_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HI_BEAM_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onHI_BEAM_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHI_BEAM_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HI_BEAM_STAT, callback);
    }

    @Override
    public int getHVY_EXH_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.HVY_EXH_STAT);
    }

    @Override
    public boolean registerHVY_EXH_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVY_EXH_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onHVY_EXH_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVY_EXH_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVY_EXH_STAT, callback);
    }

    @Override
    public int getLane_Sense_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Lane_Sense_Stat);
    }

    @Override
    public boolean registerLane_Sense_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Lane_Sense_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLane_Sense_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLane_Sense_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Lane_Sense_Stat, callback);
    }

    @Override
    public int getLatAccelerationFailSts_BSM() throws PropertyNotSupported {
        return getInt(CAEStatic.LatAccelerationFailSts_BSM);
    }

    @Override
    public boolean registerLatAccelerationFailSts_BSMChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LatAccelerationFailSts_BSM, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLatAccelerationFailSts_BSMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLatAccelerationFailSts_BSMChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LatAccelerationFailSts_BSM, callback);
    }

    @Override
    public int getLDW_LEDControlSts() throws PropertyNotSupported {
        return getInt(CAEStatic.LDW_LEDControlSts);
    }

    @Override
    public boolean registerLDW_LEDControlStsChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LDW_LEDControlSts, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLDW_LEDControlStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLDW_LEDControlStsChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LDW_LEDControlSts, callback);
    }

    @Override
    public int getLHTurnLightFault_1() throws PropertyNotSupported {
        return getInt(CAEStatic.LHTurnLightFault_1);
    }

    @Override
    public boolean registerLHTurnLightFault_1Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LHTurnLightFault_1, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLHTurnLightFault_1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterLHTurnLightFault_1Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LHTurnLightFault_1, callback);
    }

    @Override
    public int getLHTurnLightFault_2() throws PropertyNotSupported {
        return getInt(CAEStatic.LHTurnLightFault_2);
    }

    @Override
    public boolean registerLHTurnLightFault_2Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LHTurnLightFault_2, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLHTurnLightFault_2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterLHTurnLightFault_2Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LHTurnLightFault_2, callback);
    }

    @Override
    public int getLIFT_GATE_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.LIFT_GATE_STAT);
    }

    @Override
    public boolean registerLIFT_GATE_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LIFT_GATE_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLIFT_GATE_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLIFT_GATE_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LIFT_GATE_STAT, callback);
    }

    @Override
    public int getLongAccelerationFailSts_BSM() throws PropertyNotSupported {
        return getInt(CAEStatic.LongAccelerationFailSts_BSM);
    }

    @Override
    public boolean registerLongAccelerationFailSts_BSMChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LongAccelerationFailSts_BSM, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onLongAccelerationFailSts_BSMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLongAccelerationFailSts_BSMChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LongAccelerationFailSts_BSM, callback);
    }

    @Override
    public int getMIL_OnRq_BPCM() throws PropertyNotSupported {
        return getInt(CAEStatic.MIL_OnRq_BPCM);
    }

    @Override
    public boolean registerMIL_OnRq_BPCMChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MIL_OnRq_BPCM, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onMIL_OnRq_BPCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMIL_OnRq_BPCMChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MIL_OnRq_BPCM, callback);
    }

    @Override
    public int getMilLampStat() throws PropertyNotSupported {
        return getInt(CAEStatic.MilLampStat);
    }

    @Override
    public boolean registerMilLampStatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MilLampStat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onMilLampStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMilLampStatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MilLampStat, callback);
    }

    @Override
    public int getOIL_IND_LMP_FLSH() throws PropertyNotSupported {
        return getInt(CAEStatic.OIL_IND_LMP_FLSH);
    }

    @Override
    public boolean registerOIL_IND_LMP_FLSHChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OIL_IND_LMP_FLSH, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOIL_IND_LMP_FLSHChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOIL_IND_LMP_FLSHChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OIL_IND_LMP_FLSH, callback);
    }

    @Override
    public int getOIL_LEVEL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.OIL_LEVEL_STAT);
    }

    @Override
    public boolean registerOIL_LEVEL_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OIL_LEVEL_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOIL_LEVEL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOIL_LEVEL_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OIL_LEVEL_STAT, callback);
    }

    @Override
    public int getOil_Pressure_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Oil_Pressure_Stat);
    }

    @Override
    public boolean registerOil_Pressure_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Oil_Pressure_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOil_Pressure_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOil_Pressure_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Oil_Pressure_Stat, callback);
    }

    @Override
    public int getOil_Temp_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Oil_Temp_Stat);
    }

    @Override
    public boolean registerOil_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Oil_Temp_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOil_Temp_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOil_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Oil_Temp_Stat, callback);
    }

    @Override
    public int getOILTempChime() throws PropertyNotSupported {
        return getInt(CAEStatic.OILTempChime);
    }

    @Override
    public boolean registerOILTempChimeChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OILTempChime, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOILTempChimeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOILTempChimeChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OILTempChime, callback);
    }

    @Override
    public int getOver_Temp_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Over_Temp_Stat);
    }

    @Override
    public boolean registerOver_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Over_Temp_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onOver_Temp_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOver_Temp_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Over_Temp_Stat, callback);
    }

    @Override
    public int getPARK_LMP_ON() throws PropertyNotSupported {
        return getInt(CAEStatic.PARK_LMP_ON);
    }

    @Override
    public boolean registerPARK_LMP_ONChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PARK_LMP_ON, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPARK_LMP_ONChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPARK_LMP_ONChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PARK_LMP_ON, callback);
    }

    @Override
    public int getPassengerBELT() throws PropertyNotSupported {
        return getInt(CAEStatic.PassengerBELT);
    }

    @Override
    public boolean registerPassengerBELTChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PassengerBELT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPassengerBELTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPassengerBELTChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PassengerBELT, callback);
    }

    @Override
    public int getPOS_LIGHT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.POS_LIGHT_STAT);
    }

    @Override
    public boolean registerPOS_LIGHT_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.POS_LIGHT_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPOS_LIGHT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPOS_LIGHT_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.POS_LIGHT_STAT, callback);
    }

    @Override
    public int getPPPA_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.PPPA_STAT);
    }

    @Override
    public boolean registerPPPA_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PPPA_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPPPA_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPPPA_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PPPA_STAT, callback);
    }

    @Override
    public int getPreHtIndLmp_On_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.PreHtIndLmp_On_Rq);
    }

    @Override
    public boolean registerPreHtIndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PreHtIndLmp_On_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPreHtIndLmp_On_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPreHtIndLmp_On_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PreHtIndLmp_On_Rq, callback);
    }

    @Override
    public int getPTS_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.PTS_STAT);
    }

    @Override
    public boolean registerPTS_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PTS_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onPTS_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPTS_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PTS_STAT, callback);
    }

    @Override
    public int getReagentRemainingDist() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ReagentRemainingDist);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerReagentRemainingDistChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ReagentRemainingDist, new ManagerFloatChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleWarningManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onReagentRemainingDistChange(Integer.MAX_VALUE);
                } else {
                    callback.onReagentRemainingDistChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterReagentRemainingDistChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ReagentRemainingDist, callback);
    }

    @Override
    public int getRECIRC_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.RECIRC_STAT);
    }

    @Override
    public boolean registerRECIRC_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RECIRC_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onRECIRC_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRECIRC_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RECIRC_STAT, callback);
    }

    @Override
    public int getRHTurnLightFault_1() throws PropertyNotSupported {
        return getInt(CAEStatic.RHTurnLightFault_1);
    }

    @Override
    public boolean registerRHTurnLightFault_1Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RHTurnLightFault_1, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onRHTurnLightFault_1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterRHTurnLightFault_1Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RHTurnLightFault_1, callback);
    }

    @Override
    public int getRHTurnLightFault_2() throws PropertyNotSupported {
        return getInt(CAEStatic.RHTurnLightFault_2);
    }

    @Override
    public boolean registerRHTurnLightFault_2Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RHTurnLightFault_2, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onRHTurnLightFault_2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterRHTurnLightFault_2Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RHTurnLightFault_2, callback);
    }

    @Override
    public int getRunFlatTireLow() throws PropertyNotSupported {
        return getInt(CAEStatic.RunFlatTireLow);
    }

    @Override
    public boolean registerRunFlatTireLowChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RunFlatTireLow, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onRunFlatTireLowChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRunFlatTireLowChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RunFlatTireLow, callback);
    }

    @Override
    public int getSelectSpeedStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.SelectSpeedStatus);
    }

    @Override
    public boolean registerSelectSpeedStatusChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SelectSpeedStatus, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onSelectSpeedStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSelectSpeedStatusChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SelectSpeedStatus, callback);
    }

    @Override
    public int getSelSpdLmp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SelSpdLmp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSelSpdLmpChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SelSpdLmp, new ManagerFloatChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleWarningManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSelSpdLmpChange(Integer.MAX_VALUE);
                } else {
                    callback.onSelSpdLmpChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSelSpdLmpChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SelSpdLmp, callback);
    }

    @Override
    public int getService_ACC_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Service_ACC_Stat);
    }

    @Override
    public boolean registerService_ACC_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Service_ACC_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onService_ACC_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterService_ACC_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Service_ACC_Stat, callback);
    }

    @Override
    public int getService_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Service_Stat);
    }

    @Override
    public boolean registerService_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Service_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onService_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterService_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Service_Stat, callback);
    }

    @Override
    public int getSpStSwStat() throws PropertyNotSupported {
        return getInt(CAEStatic.SpStSwStat);
    }

    @Override
    public boolean registerSpStSwStatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SpStSwStat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onSpStSwStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSpStSwStatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SpStSwStat, callback);
    }

    @Override
    public int getSRS_IndLmp_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.SRS_IndLmp_Rq);
    }

    @Override
    public boolean registerSRS_IndLmp_RqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SRS_IndLmp_Rq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onSRS_IndLmp_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRS_IndLmp_RqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SRS_IndLmp_Rq, callback);
    }

    @Override
    public int getSRS_LMP_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.SRS_LMP_STAT);
    }

    @Override
    public boolean registerSRS_LMP_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SRS_LMP_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onSRS_LMP_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRS_LMP_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SRS_LMP_STAT, callback);
    }

    @Override
    public int getSTOP_START_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.STOP_START_STAT);
    }

    @Override
    public boolean registerSTOP_START_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.STOP_START_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onSTOP_START_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSTOP_START_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.STOP_START_STAT, callback);
    }

    @Override
    public int getTcaseLampStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.TcaseLampStatus);
    }

    @Override
    public boolean registerTcaseLampStatusChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TcaseLampStatus, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTcaseLampStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcaseLampStatusChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TcaseLampStatus, callback);
    }

    @Override
    public int getTHEFT_ALARM_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.THEFT_ALARM_STAT);
    }

    @Override
    public boolean registerTHEFT_ALARM_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.THEFT_ALARM_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTHEFT_ALARM_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTHEFT_ALARM_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.THEFT_ALARM_STAT, callback);
    }

    @Override
    public int getTire_Pressure_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Tire_Pressure_Stat);
    }

    @Override
    public boolean registerTire_Pressure_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Tire_Pressure_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTire_Pressure_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTire_Pressure_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Tire_Pressure_Stat, callback);
    }

    @Override
    public int getTorque_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Torque_Stat);
    }

    @Override
    public boolean registerTorque_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Torque_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTorque_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTorque_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Torque_Stat, callback);
    }

    @Override
    public int getTOW_HAUL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.TOW_HAUL_STAT);
    }

    @Override
    public boolean registerTOW_HAUL_STATChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TOW_HAUL_STAT, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTOW_HAUL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTOW_HAUL_STATChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TOW_HAUL_STAT, callback);
    }

    @Override
    public int getTPM_IndLmpOnRq() throws PropertyNotSupported {
        return getInt(CAEStatic.TPM_IndLmpOnRq);
    }

    @Override
    public boolean registerTPM_IndLmpOnRqChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPM_IndLmpOnRq, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTPM_IndLmpOnRqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPM_IndLmpOnRqChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPM_IndLmpOnRq, callback);
    }

    @Override
    public int getTransmissionFailSts_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.TransmissionFailSts_VDCM);
    }

    @Override
    public boolean registerTransmissionFailSts_VDCMChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TransmissionFailSts_VDCM, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTransmissionFailSts_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTransmissionFailSts_VDCMChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TransmissionFailSts_VDCM, callback);
    }

    @Override
    public int getTransmissionTemperatureFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TransmissionTemperatureFailSts);
    }

    @Override
    public boolean registerTransmissionTemperatureFailStsChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TransmissionTemperatureFailSts, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTransmissionTemperatureFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTransmissionTemperatureFailStsChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TransmissionTemperatureFailSts, callback);
    }

    @Override
    public int getTransOverTemp() throws PropertyNotSupported {
        return getInt(CAEStatic.TransOverTemp);
    }

    @Override
    public boolean registerTransOverTempChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TransOverTemp, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTransOverTempChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTransOverTempChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TransOverTemp, callback);
    }

    @Override
    public int getTrnsLampStat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrnsLampStat);
    }

    @Override
    public boolean registerTrnsLampStatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrnsLampStat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTrnsLampStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrnsLampStatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrnsLampStat, callback);
    }

    @Override
    public int getTX_WARN2() throws PropertyNotSupported {
        return getInt(CAEStatic.TX_WARN2);
    }

    @Override
    public boolean registerTX_WARN2Change(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TX_WARN2, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onTX_WARN2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTX_WARN2Change(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TX_WARN2, callback);
    }

    @Override
    public int getWarningLightEvent() throws PropertyNotSupported {
        return getInt(CAEStatic.WarningLightEvent);
    }

    @Override
    public boolean registerWarningLightEventChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WarningLightEvent, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onWarningLightEventChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWarningLightEventChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WarningLightEvent, callback);
    }

    @Override
    public int getWater_In_Fuel_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Water_In_Fuel_Stat);
    }

    @Override
    public boolean registerWater_In_Fuel_StatChange(FcaIVehicleWarningManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Water_In_Fuel_Stat, new ManagerIntChangeCallback<FcaIVehicleWarningManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleWarningManagerCallback callback, int lid, int value) {
                callback.onWater_In_Fuel_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWater_In_Fuel_StatChange(FcaIVehicleWarningManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Water_In_Fuel_Stat, callback);
    }
}
