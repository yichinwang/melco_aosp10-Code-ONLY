/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleStatusManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleStatusManager extends Manager implements IVehicleStatusManager {

    public VehicleStatusManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public void setADS_MODE_REQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ADS_MODE_REQ, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetADS_MODE_REQFailed();
            }
        });
    }

    @Override
    public int getADS_SrvSys() throws PropertyNotSupported {
        return getInt(CAEStatic.ADS_SrvSys);
    }

    @Override
    public boolean registerADS_SrvSysChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ADS_SrvSys, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onADS_SrvSysChange(value);
            }
        });
    }

    @Override
    public boolean unregisterADS_SrvSysChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ADS_SrvSys, callback);
    }

    @Override
    public int getAlternatorFail_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.AlternatorFail_VDCM);
    }

    @Override
    public boolean registerAlternatorFail_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AlternatorFail_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onAlternatorFail_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAlternatorFail_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AlternatorFail_VDCM, callback);
    }

    @Override
    public int getASCM_DesiredLevel() throws PropertyNotSupported {
        return getInt(CAEStatic.ASCM_DesiredLevel);
    }

    @Override
    public boolean registerASCM_DesiredLevelChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASCM_DesiredLevel, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onASCM_DesiredLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASCM_DesiredLevelChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASCM_DesiredLevel, callback);
    }

    @Override
    public int getASRActive() throws PropertyNotSupported {
        return getInt(CAEStatic.ASRActive);
    }

    @Override
    public boolean registerASRActiveChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASRActive, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onASRActiveChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASRActiveChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASRActive, callback);
    }

    @Override
    public int getAvgFuelLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.AvgFuelLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerAvgFuelLevelChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AvgFuelLevel, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onAvgFuelLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onAvgFuelLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAvgFuelLevelChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AvgFuelLevel, callback);
    }

    @Override
    public int getBackliteFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.BackliteFailSts);
    }

    @Override
    public boolean registerBackliteFailStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BackliteFailSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onBackliteFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBackliteFailStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BackliteFailSts, callback);
    }

    @Override
    public int getBackliteSts() throws PropertyNotSupported {
        return getInt(CAEStatic.BackliteSts);
    }

    @Override
    public boolean registerBackliteStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BackliteSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onBackliteStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBackliteStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BackliteSts, callback);
    }

    @Override
    public float getBattery() throws PropertyNotSupported {
        return getFloat(CAEStatic.Battery);
    }

    @Override
    public boolean registerBatteryChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Battery, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onBatteryChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatteryChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Battery, callback);
    }

    @Override
    public int getBrakePedal() throws PropertyNotSupported {
        return getInt(CAEStatic.BrakePedal);
    }

    @Override
    public boolean registerBrakePedalChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BrakePedal, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onBrakePedalChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrakePedalChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BrakePedal, callback);
    }

    @Override
    public float getBrakePedalPressure() throws PropertyNotSupported {
        return getFloat(CAEStatic.BrakePedalPressure);
    }

    @Override
    public boolean registerBrakePedalPressureChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BrakePedalPressure, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onBrakePedalPressureChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrakePedalPressureChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BrakePedalPressure, callback);
    }

    @Override
    public int getBrk_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Brk_Stat);
    }

    @Override
    public boolean registerBrk_StatChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Brk_Stat, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onBrk_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrk_StatChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Brk_Stat, callback);
    }

    @Override
    public int getBrkTrq() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BrkTrq);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBrkTrqChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BrkTrq, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBrkTrqChange(Integer.MAX_VALUE);
                } else {
                    callback.onBrkTrqChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBrkTrqChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BrkTrq, callback);
    }

    @Override
    public int getCapoteFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.CapoteFailSts);
    }

    @Override
    public boolean registerCapoteFailStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CapoteFailSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCapoteFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCapoteFailStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CapoteFailSts, callback);
    }

    @Override
    public int getCapoteSts() throws PropertyNotSupported {
        return getInt(CAEStatic.CapoteSts);
    }

    @Override
    public boolean registerCapoteStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CapoteSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCapoteStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCapoteStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CapoteSts, callback);
    }

    @Override
    public int getCC_SetSpdDspl_MPH_VDCM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.CC_SetSpdDspl_MPH_VDCM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerCC_SetSpdDspl_MPH_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.CC_SetSpdDspl_MPH_VDCM, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onCC_SetSpdDspl_MPH_VDCMChange(Integer.MAX_VALUE);
                } else {
                    callback.onCC_SetSpdDspl_MPH_VDCMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterCC_SetSpdDspl_MPH_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.CC_SetSpdDspl_MPH_VDCM, callback);
    }

    @Override
    public void setCFG_Feature(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.CFG_Feature, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetCFG_FeatureFailed();
            }
        });
    }

    @Override
    public void setCFG_SET(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.CFG_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetCFG_SETFailed();
            }
        });
    }

    @Override
    public void setCFG_STAT_RQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.CFG_STAT_RQ, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetCFG_STAT_RQFailed();
            }
        });
    }

    @Override
    public void setClear_Trailer_TPM_Settings(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Clear_Trailer_TPM_Settings, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetClear_Trailer_TPM_SettingsFailed();
            }
        });
    }

    @Override
    public void setClose_Backlite_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Close_Backlite_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetClose_Backlite_ButtonStsFailed();
            }
        });
    }

    @Override
    public void setClose_Capote_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Close_Capote_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetClose_Capote_ButtonStsFailed();
            }
        });
    }

    @Override
    public void setClose_Tonneau_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Close_Tonneau_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetClose_Tonneau_ButtonStsFailed();
            }
        });
    }

    @Override
    public int getCOOLENT_LEVEL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.COOLENT_LEVEL_STAT);
    }

    @Override
    public boolean registerCOOLENT_LEVEL_STATChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.COOLENT_LEVEL_STAT, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCOOLENT_LEVEL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCOOLENT_LEVEL_STATChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.COOLENT_LEVEL_STAT, callback);
    }

    @Override
    public int getCruiseControlLampSts() throws PropertyNotSupported {
        return getInt(CAEStatic.CruiseControlLampSts);
    }

    @Override
    public boolean registerCruiseControlLampStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CruiseControlLampSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCruiseControlLampStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCruiseControlLampStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CruiseControlLampSts, callback);
    }

    @Override
    public int getCruiseControlLampSts_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.CruiseControlLampSts_VDCM);
    }

    @Override
    public boolean registerCruiseControlLampSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CruiseControlLampSts_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCruiseControlLampSts_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCruiseControlLampSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CruiseControlLampSts_VDCM, callback);
    }

    @Override
    public int getCruiseControlSts_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.CruiseControlSts_VDCM);
    }

    @Override
    public boolean registerCruiseControlSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CruiseControlSts_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onCruiseControlSts_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCruiseControlSts_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CruiseControlSts_VDCM, callback);
    }

    @Override
    public int getDaysToService() throws PropertyNotSupported {
        return getInt(CAEStatic.DaysToService);
    }

    @Override
    public boolean registerDaysToServiceChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DaysToService, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onDaysToServiceChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDaysToServiceChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DaysToService, callback);
    }

    @Override
    public int getDistanceToService() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.DistanceToService);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDistanceToServiceChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.DistanceToService, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDistanceToServiceChange(Integer.MAX_VALUE);
                } else {
                    callback.onDistanceToServiceChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDistanceToServiceChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.DistanceToService, callback);
    }

    @Override
    public float getDriverPowerReq() throws PropertyNotSupported {
        return getFloat(CAEStatic.DriverPowerReq);
    }

    @Override
    public boolean registerDriverPowerReqChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.DriverPowerReq, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onDriverPowerReqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDriverPowerReqChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.DriverPowerReq, callback);
    }

    @Override
    public void setEcoIndexOnIPC(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.EcoIndexOnIPC, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetEcoIndexOnIPCFailed();
            }
        });
    }

    @Override
    public int getELDActive() throws PropertyNotSupported {
        return getInt(CAEStatic.ELDActive);
    }

    @Override
    public boolean registerELDActiveChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ELDActive, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onELDActiveChange(value);
            }
        });
    }

    @Override
    public boolean unregisterELDActiveChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ELDActive, callback);
    }

    @Override
    public int getElecClntHtrInletTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ElecClntHtrInletTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerElecClntHtrInletTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ElecClntHtrInletTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onElecClntHtrInletTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onElecClntHtrInletTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterElecClntHtrInletTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ElecClntHtrInletTemp, callback);
    }

    @Override
    public float getElecCoolantHtrPwr() throws PropertyNotSupported {
        return getFloat(CAEStatic.ElecCoolantHtrPwr);
    }

    @Override
    public boolean registerElecCoolantHtrPwrChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ElecCoolantHtrPwr, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onElecCoolantHtrPwrChange(value);
            }
        });
    }

    @Override
    public boolean unregisterElecCoolantHtrPwrChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ElecCoolantHtrPwr, callback);
    }

    @Override
    public int getElectrochromicFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ElectrochromicFailSts);
    }

    @Override
    public boolean registerElectrochromicFailStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ElectrochromicFailSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onElectrochromicFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterElectrochromicFailStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ElectrochromicFailSts, callback);
    }

    @Override
    public int getElectrochromicSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ElectrochromicSts);
    }

    @Override
    public boolean registerElectrochromicStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ElectrochromicSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onElectrochromicStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterElectrochromicStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ElectrochromicSts, callback);
    }

    @Override
    public void setEng_DrvMdRq(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Eng_DrvMdRq, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetEng_DrvMdRqFailed();
            }
        });
    }

    @Override
    public int getEngCoolTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EngCoolTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngCoolTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngCoolTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngCoolTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngCoolTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngCoolTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngCoolTemp, callback);
    }

    @Override
    public int getEngineOilLevel() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilLevel);
    }

    @Override
    public boolean registerEngineOilLevelChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilLevel, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onEngineOilLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilLevelChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilLevel, callback);
    }

    @Override
    public int getEngineOilMin() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilMin);
    }

    @Override
    public boolean registerEngineOilMinChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilMin, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onEngineOilMinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilMinChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilMin, callback);
    }

    @Override
    public int getEngineOilOverfill() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilOverfill);
    }

    @Override
    public boolean registerEngineOilOverfillChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilOverfill, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onEngineOilOverfillChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilOverfillChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilOverfill, callback);
    }

    @Override
    public int getEngineOilTemp() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilTemp);
    }

    @Override
    public boolean registerEngineOilTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilTemp, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onEngineOilTempChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilTemp, callback);
    }

    @Override
    public int getEngRun_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.EngRun_Stat);
    }

    @Override
    public boolean registerEngRun_StatChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngRun_Stat, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onEngRun_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngRun_StatChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngRun_Stat, callback);
    }

    @Override
    public void setEPS_MODE_REQ(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.EPS_MODE_REQ, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetEPS_MODE_REQFailed();
            }
        });
    }

    @Override
    public int getErrSys_7() throws PropertyNotSupported {
        return getInt(CAEStatic.ErrSys_7);
    }

    @Override
    public boolean registerErrSys_7Change(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ErrSys_7, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onErrSys_7Change(value);
            }
        });
    }

    @Override
    public boolean unregisterErrSys_7Change(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ErrSys_7, callback);
    }

    @Override
    public void setESC_Sft_btn_status(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ESC_Sft_btn_status, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetESC_Sft_btn_statusFailed();
            }
        });
    }

    @Override
    public int getExhaustTemperature() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ExhaustTemperature);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerExhaustTemperatureChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ExhaustTemperature, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onExhaustTemperatureChange(Integer.MAX_VALUE);
                } else {
                    callback.onExhaustTemperatureChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterExhaustTemperatureChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ExhaustTemperature, callback);
    }

    @Override
    public int getExternalLightSensorLevel() throws PropertyNotSupported {
        return getInt(CAEStatic.ExternalLightSensorLevel);
    }

    @Override
    public boolean registerExternalLightSensorLevelChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ExternalLightSensorLevel, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onExternalLightSensorLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterExternalLightSensorLevelChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ExternalLightSensorLevel, callback);
    }

    @Override
    public int getF_DiscTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.F_DiscTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerF_DiscTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.F_DiscTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onF_DiscTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onF_DiscTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterF_DiscTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.F_DiscTemp, callback);
    }

    @Override
    public int getFRfShVlvSts() throws PropertyNotSupported {
        return getInt(CAEStatic.FRfShVlvSts);
    }

    @Override
    public boolean registerFRfShVlvStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FRfShVlvSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onFRfShVlvStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFRfShVlvStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FRfShVlvSts, callback);
    }

    @Override
    public int getFrontWindowsEnable() throws PropertyNotSupported {
        return getInt(CAEStatic.FrontWindowsEnable);
    }

    @Override
    public boolean registerFrontWindowsEnableChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FrontWindowsEnable, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onFrontWindowsEnableChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFrontWindowsEnableChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FrontWindowsEnable, callback);
    }

    @Override
    public float getFuelCons() throws PropertyNotSupported {
        return getFloat(CAEStatic.FuelCons);
    }

    @Override
    public boolean registerFuelConsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FuelCons, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onFuelConsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFuelConsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FuelCons, callback);
    }

    @Override
    public int getFuelType() throws PropertyNotSupported {
        return getInt(CAEStatic.FuelType);
    }

    @Override
    public boolean registerFuelTypeChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FuelType, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onFuelTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFuelTypeChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FuelType, callback);
    }

    @Override
    public float getGasPedalPosition_VDCM() throws PropertyNotSupported {
        return getFloat(CAEStatic.GasPedalPosition_VDCM);
    }

    @Override
    public boolean registerGasPedalPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.GasPedalPosition_VDCM, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onGasPedalPosition_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGasPedalPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.GasPedalPosition_VDCM, callback);
    }

    @Override
    public int getGbxOilTempFront() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.GbxOilTempFront);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerGbxOilTempFrontChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.GbxOilTempFront, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onGbxOilTempFrontChange(Integer.MAX_VALUE);
                } else {
                    callback.onGbxOilTempFrontChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterGbxOilTempFrontChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.GbxOilTempFront, callback);
    }

    @Override
    public int getGbxOilTempRear() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.GbxOilTempRear);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerGbxOilTempRearChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.GbxOilTempRear, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onGbxOilTempRearChange(Integer.MAX_VALUE);
                } else {
                    callback.onGbxOilTempRearChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterGbxOilTempRearChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.GbxOilTempRear, callback);
    }

    @Override
    public int getGearEngaged_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.GearEngaged_VDCM);
    }

    @Override
    public boolean registerGearEngaged_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GearEngaged_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onGearEngaged_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGearEngaged_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GearEngaged_VDCM, callback);
    }

    @Override
    public int getGearEngagedForDisplay() throws PropertyNotSupported {
        return getInt(CAEStatic.GearEngagedForDisplay);
    }

    @Override
    public boolean registerGearEngagedForDisplayChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GearEngagedForDisplay, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onGearEngagedForDisplayChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGearEngagedForDisplayChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GearEngagedForDisplay, callback);
    }

    @Override
    public int getGearEngagedForDisplay_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.GearEngagedForDisplay_VDCM);
    }

    @Override
    public boolean registerGearEngagedForDisplay_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GearEngagedForDisplay_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onGearEngagedForDisplay_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGearEngagedForDisplay_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GearEngagedForDisplay_VDCM, callback);
    }

    @Override
    public float getGF_Charge() throws PropertyNotSupported {
        return getFloat(CAEStatic.GF_Charge);
    }

    @Override
    public boolean registerGF_ChargeChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.GF_Charge, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onGF_ChargeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGF_ChargeChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.GF_Charge, callback);
    }

    @Override
    public int getHDCAutoDisabled() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCAutoDisabled);
    }

    @Override
    public boolean registerHDCAutoDisabledChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCAutoDisabled, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCAutoDisabledChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCAutoDisabledChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCAutoDisabled, callback);
    }

    @Override
    public int getHDCAutoDisabledBrakes() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCAutoDisabledBrakes);
    }

    @Override
    public boolean registerHDCAutoDisabledBrakesChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCAutoDisabledBrakes, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCAutoDisabledBrakesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCAutoDisabledBrakesChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCAutoDisabledBrakes, callback);
    }

    @Override
    public int getHDCDisabled() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCDisabled);
    }

    @Override
    public boolean registerHDCDisabledChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCDisabled, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCDisabledChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCDisabledChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCDisabled, callback);
    }

    @Override
    public int getHDCEnabled() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCEnabled);
    }

    @Override
    public boolean registerHDCEnabledChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCEnabled, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCEnabledChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCEnabledChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCEnabled, callback);
    }

    @Override
    public int getHDCIntervention() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCIntervention);
    }

    @Override
    public boolean registerHDCInterventionChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCIntervention, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCInterventionChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCInterventionChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCIntervention, callback);
    }

    @Override
    public int getHDCUnavailable4WDlow() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCUnavailable4WDlow);
    }

    @Override
    public boolean registerHDCUnavailable4WDlowChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCUnavailable4WDlow, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHDCUnavailable4WDlowChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCUnavailable4WDlowChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCUnavailable4WDlow, callback);
    }

    @Override
    public void setHP_MODE_SEL(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.HP_MODE_SEL, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetHP_MODE_SELFailed();
            }
        });
    }

    @Override
    public int getHP_MODE_STS() throws PropertyNotSupported {
        return getInt(CAEStatic.HP_MODE_STS);
    }

    @Override
    public boolean registerHP_MODE_STSChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HP_MODE_STS, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHP_MODE_STSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHP_MODE_STSChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HP_MODE_STS, callback);
    }

    @Override
    public int getHTAuxPmpMontrngRPM() throws PropertyNotSupported {
        return getInt(CAEStatic.HTAuxPmpMontrngRPM);
    }

    @Override
    public boolean registerHTAuxPmpMontrngRPMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HTAuxPmpMontrngRPM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHTAuxPmpMontrngRPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHTAuxPmpMontrngRPMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HTAuxPmpMontrngRPM, callback);
    }

    @Override
    public int getHTAuxPmpRPMAct() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HTAuxPmpRPMAct);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHTAuxPmpRPMActChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HTAuxPmpRPMAct, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHTAuxPmpRPMActChange(Integer.MAX_VALUE);
                } else {
                    callback.onHTAuxPmpRPMActChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHTAuxPmpRPMActChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HTAuxPmpRPMAct, callback);
    }

    @Override
    public int getHTCabVlvPosn() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HTCabVlvPosn);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHTCabVlvPosnChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HTCabVlvPosn, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHTCabVlvPosnChange(Integer.MAX_VALUE);
                } else {
                    callback.onHTCabVlvPosnChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHTCabVlvPosnChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HTCabVlvPosn, callback);
    }

    @Override
    public int getHTShtOffVlvReq() throws PropertyNotSupported {
        return getInt(CAEStatic.HTShtOffVlvReq);
    }

    @Override
    public boolean registerHTShtOffVlvReqChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HTShtOffVlvReq, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onHTShtOffVlvReqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHTShtOffVlvReqChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HTShtOffVlvReq, callback);
    }

    @Override
    public int getIBS_I_BATT() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IBS_I_BATT);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIBS_I_BATTChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IBS_I_BATT, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIBS_I_BATTChange(Integer.MAX_VALUE);
                } else {
                    callback.onIBS_I_BATTChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIBS_I_BATTChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IBS_I_BATT, callback);
    }

    @Override
    public int getIBS_SOC() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IBS_SOC);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIBS_SOCChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IBS_SOC, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIBS_SOCChange(Integer.MAX_VALUE);
                } else {
                    callback.onIBS_SOCChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIBS_SOCChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IBS_SOC, callback);
    }

    @Override
    public int getIBS_T_BATT() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IBS_T_BATT);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIBS_T_BATTChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IBS_T_BATT, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIBS_T_BATTChange(Integer.MAX_VALUE);
                } else {
                    callback.onIBS_T_BATTChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIBS_T_BATTChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IBS_T_BATT, callback);
    }

    @Override
    public float getIBS_V_BATT() throws PropertyNotSupported {
        return getFloat(CAEStatic.IBS_V_BATT);
    }

    @Override
    public boolean registerIBS_V_BATTChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IBS_V_BATT, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onIBS_V_BATTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIBS_V_BATTChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IBS_V_BATT, callback);
    }

    @Override
    public int getIGN_OFF_TIME_LNG() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IGN_OFF_TIME_LNG);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIGN_OFF_TIME_LNGChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IGN_OFF_TIME_LNG, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIGN_OFF_TIME_LNGChange(Integer.MAX_VALUE);
                } else {
                    callback.onIGN_OFF_TIME_LNGChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIGN_OFF_TIME_LNGChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IGN_OFF_TIME_LNG, callback);
    }

    @Override
    public int getIgnPosSts() throws PropertyNotSupported {
        return getInt(CAEStatic.IgnPosSts);
    }

    @Override
    public boolean registerIgnPosStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IgnPosSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onIgnPosStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterIgnPosStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IgnPosSts, callback);
    }

    @Override
    public int getIntkAirTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IntkAirTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIntkAirTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IntkAirTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIntkAirTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onIntkAirTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIntkAirTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IntkAirTemp, callback);
    }

    @Override
    public int getIsolationResistance() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IsolationResistance);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIsolationResistanceChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IsolationResistance, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIsolationResistanceChange(Integer.MAX_VALUE);
                } else {
                    callback.onIsolationResistanceChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIsolationResistanceChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IsolationResistance, callback);
    }

    @Override
    public void setLaunch_Sft_Btn_status(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Launch_Sft_Btn_status, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetLaunch_Sft_Btn_statusFailed();
            }
        });
    }

    @Override
    public int getLOBEAM_ON() throws PropertyNotSupported {
        return getInt(CAEStatic.LOBEAM_ON);
    }

    @Override
    public boolean registerLOBEAM_ONChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LOBEAM_ON, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onLOBEAM_ONChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLOBEAM_ONChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LOBEAM_ON, callback);
    }

    @Override
    public int getLT_EXH_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.LT_EXH_STAT);
    }

    @Override
    public boolean registerLT_EXH_STATChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LT_EXH_STAT, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onLT_EXH_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLT_EXH_STATChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LT_EXH_STAT, callback);
    }

    @Override
    public int getLTR_CoolantTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LTR_CoolantTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLTR_CoolantTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LTR_CoolantTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLTR_CoolantTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onLTR_CoolantTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLTR_CoolantTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LTR_CoolantTemp, callback);
    }

    @Override
    public float getMAP_ENG() throws PropertyNotSupported {
        return getFloat(CAEStatic.MAP_ENG);
    }

    @Override
    public boolean registerMAP_ENGChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MAP_ENG, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onMAP_ENGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMAP_ENGChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MAP_ENG, callback);
    }

    @Override
    public int getMdsAct() throws PropertyNotSupported {
        return getInt(CAEStatic.MdsAct);
    }

    @Override
    public boolean registerMdsActChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MdsAct, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onMdsActChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMdsActChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MdsAct, callback);
    }

    @Override
    public int getMemRq_FobNum() throws PropertyNotSupported {
        return getInt(CAEStatic.MemRq_FobNum);
    }

    @Override
    public boolean registerMemRq_FobNumChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MemRq_FobNum, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onMemRq_FobNumChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMemRq_FobNumChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MemRq_FobNum, callback);
    }

    @Override
    public int getMRM_Status() throws PropertyNotSupported {
        return getInt(CAEStatic.MRM_Status);
    }

    @Override
    public boolean registerMRM_StatusChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MRM_Status, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onMRM_StatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMRM_StatusChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MRM_Status, callback);
    }

    @Override
    public int getMRM_Status_C2() throws PropertyNotSupported {
        return getInt(CAEStatic.MRM_Status_C2);
    }

    @Override
    public boolean registerMRM_Status_C2Change(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MRM_Status_C2, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onMRM_Status_C2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterMRM_Status_C2Change(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MRM_Status_C2, callback);
    }

    @Override
    public float getMtrPwrUsageDisp() throws PropertyNotSupported {
        return getFloat(CAEStatic.MtrPwrUsageDisp);
    }

    @Override
    public boolean registerMtrPwrUsageDispChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MtrPwrUsageDisp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onMtrPwrUsageDispChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMtrPwrUsageDispChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MtrPwrUsageDisp, callback);
    }

    @Override
    public float getNAT_GAS_STAT() throws PropertyNotSupported {
        int value = getInt(CAEStatic.NAT_GAS_STAT);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerNAT_GAS_STATChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.NAT_GAS_STAT, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onNAT_GAS_STATChange(Float.MAX_VALUE);
                } else {
                    callback.onNAT_GAS_STATChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterNAT_GAS_STATChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.NAT_GAS_STAT, callback);
    }

    @Override
    public void setNumTrlAxles(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.NumTrlAxles, (int)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetNumTrlAxlesFailed();
            }
        });
    }

    @Override
    public void setNumTrlTires(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.NumTrlTires, (int)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetNumTrlTiresFailed();
            }
        });
    }

    @Override
    public float getOdometer() throws PropertyNotSupported {
        return getFloat(CAEStatic.Odometer);
    }

    @Override
    public boolean registerOdometerChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Odometer, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onOdometerChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOdometerChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Odometer, callback);
    }

    @Override
    public int getOIL_PRESS() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.OIL_PRESS);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerOIL_PRESSChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.OIL_PRESS, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onOIL_PRESSChange(Integer.MAX_VALUE);
                } else {
                    callback.onOIL_PRESSChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterOIL_PRESSChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.OIL_PRESS, callback);
    }

    @Override
    public int getOilLifeLeft() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.OilLifeLeft);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerOilLifeLeftChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.OilLifeLeft, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onOilLifeLeftChange(Integer.MAX_VALUE);
                } else {
                    callback.onOilLifeLeftChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterOilLifeLeftChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.OilLifeLeft, callback);
    }

    @Override
    public void setOpen_Backlite_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Open_Backlite_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetOpen_Backlite_ButtonStsFailed();
            }
        });
    }

    @Override
    public void setOpen_Capote_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Open_Capote_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetOpen_Capote_ButtonStsFailed();
            }
        });
    }

    @Override
    public void setOpen_Tonneau_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Open_Tonneau_ButtonSts, (float)value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetOpen_Tonneau_ButtonStsFailed();
            }
        });
    }

    @Override
    public int getOperationalModeSts() throws PropertyNotSupported {
        return getInt(CAEStatic.OperationalModeSts);
    }

    @Override
    public boolean registerOperationalModeStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OperationalModeSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onOperationalModeStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOperationalModeStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OperationalModeSts, callback);
    }

    @Override
    public float getPdlPosActual_VDCM() throws PropertyNotSupported {
        return getFloat(CAEStatic.PdlPosActual_VDCM);
    }

    @Override
    public boolean registerPdlPosActual_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PdlPosActual_VDCM, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onPdlPosActual_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPdlPosActual_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PdlPosActual_VDCM, callback);
    }

    @Override
    public int getPowerMode() throws PropertyNotSupported {
        return getInt(CAEStatic.PowerMode);
    }

    @Override
    public boolean registerPowerModeChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PowerMode, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onPowerModeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPowerModeChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PowerMode, callback);
    }

    @Override
    public int getPowertrainPrplsnActv() throws PropertyNotSupported {
        return getInt(CAEStatic.PowertrainPrplsnActv);
    }

    @Override
    public boolean registerPowertrainPrplsnActvChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PowertrainPrplsnActv, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onPowertrainPrplsnActvChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPowertrainPrplsnActvChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PowertrainPrplsnActv, callback);
    }

    @Override
    public int getPowertrainPrplsnActv_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.PowertrainPrplsnActv_VDCM);
    }

    @Override
    public boolean registerPowertrainPrplsnActv_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PowertrainPrplsnActv_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onPowertrainPrplsnActv_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPowertrainPrplsnActv_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PowertrainPrplsnActv_VDCM, callback);
    }

    @Override
    public void setProgram_Single_TPM(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Program_Single_TPM, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetProgram_Single_TPMFailed();
            }
        });
    }

    @Override
    public int getR_DiscTemp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.R_DiscTemp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerR_DiscTempChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.R_DiscTemp, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onR_DiscTempChange(Integer.MAX_VALUE);
                } else {
                    callback.onR_DiscTempChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterR_DiscTempChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.R_DiscTemp, callback);
    }

    @Override
    public int getRAD_FAN1_STAT() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RAD_FAN1_STAT);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRAD_FAN1_STATChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RAD_FAN1_STAT, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRAD_FAN1_STATChange(Integer.MAX_VALUE);
                } else {
                    callback.onRAD_FAN1_STATChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRAD_FAN1_STATChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RAD_FAN1_STAT, callback);
    }

    @Override
    public float getREF_VEH_SPEED() throws PropertyNotSupported {
        return getFloat(CAEStatic.REF_VEH_SPEED);
    }

    @Override
    public boolean registerREF_VEH_SPEEDChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.REF_VEH_SPEED, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onREF_VEH_SPEEDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterREF_VEH_SPEEDChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.REF_VEH_SPEED, callback);
    }

    @Override
    public int getRemoteStart() throws PropertyNotSupported {
        return getInt(CAEStatic.RemoteStart);
    }

    @Override
    public boolean registerRemoteStartChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RemoteStart, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onRemoteStartChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRemoteStartChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RemoteStart, callback);
    }

    @Override
    public int getRemSt_Inhibit() throws PropertyNotSupported {
        return getInt(CAEStatic.RemSt_Inhibit);
    }

    @Override
    public boolean registerRemSt_InhibitChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RemSt_Inhibit, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onRemSt_InhibitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRemSt_InhibitChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RemSt_Inhibit, callback);
    }

    @Override
    public void setRoof_Elec_ButtonSts(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Roof_Elec_ButtonSts, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetRoof_Elec_ButtonStsFailed();
            }
        });
    }

    @Override
    public void setSelectedTPMTrailer_Number(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.SelectedTPMTrailer_Number, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetSelectedTPMTrailer_NumberFailed();
            }
        });
    }

    @Override
    public int getShiftInProgress() throws PropertyNotSupported {
        return getInt(CAEStatic.ShiftInProgress);
    }

    @Override
    public boolean registerShiftInProgressChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ShiftInProgress, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onShiftInProgressChange(value);
            }
        });
    }

    @Override
    public boolean unregisterShiftInProgressChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ShiftInProgress, callback);
    }

    @Override
    public int getShiftLeverPosition_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.ShiftLeverPosition_VDCM);
    }

    @Override
    public boolean registerShiftLeverPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ShiftLeverPosition_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onShiftLeverPosition_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterShiftLeverPosition_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ShiftLeverPosition_VDCM, callback);
    }

    @Override
    public int getSpeedLimit_Value() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SpeedLimit_Value);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSpeedLimit_ValueChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SpeedLimit_Value, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSpeedLimit_ValueChange(Integer.MAX_VALUE);
                } else {
                    callback.onSpeedLimit_ValueChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSpeedLimit_ValueChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SpeedLimit_Value, callback);
    }

    @Override
    public float getSpeedometer() throws PropertyNotSupported {
        return getFloat(CAEStatic.Speedometer);
    }

    @Override
    public boolean registerSpeedometerChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Speedometer, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                callback.onSpeedometerChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSpeedometerChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Speedometer, callback);
    }

    @Override
    public void setStart_TPM_Programming(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_TPM_Programming, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetStart_TPM_ProgrammingFailed();
            }
        });
    }

    @Override
    public void setStop_TPM_Programming(int value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Stop_TPM_Programming, value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetStop_TPM_ProgrammingFailed();
            }
        });
    }

    @Override
    public int getSumTorqueStatic() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SumTorqueStatic);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSumTorqueStaticChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SumTorqueStatic, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSumTorqueStaticChange(Integer.MAX_VALUE);
                } else {
                    callback.onSumTorqueStaticChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSumTorqueStaticChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SumTorqueStatic, callback);
    }

    @Override
    public int getSumTorqueStatic_VDCM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SumTorqueStatic_VDCM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSumTorqueStatic_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SumTorqueStatic_VDCM, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSumTorqueStatic_VDCMChange(Integer.MAX_VALUE);
                } else {
                    callback.onSumTorqueStatic_VDCMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSumTorqueStatic_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SumTorqueStatic_VDCM, callback);
    }

    @Override
    public int getSwayBar_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SwayBar_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSwayBar_StsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SwayBar_Sts, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSwayBar_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onSwayBar_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSwayBar_StsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SwayBar_Sts, callback);
    }

    @Override
    public int getSwayBarEVICDisplay() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SwayBarEVICDisplay);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSwayBarEVICDisplayChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SwayBarEVICDisplay, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSwayBarEVICDisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onSwayBarEVICDisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSwayBarEVICDisplayChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SwayBarEVICDisplay, callback);
    }

    @Override
    public int getTargetGear_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.TargetGear_VDCM);
    }

    @Override
    public boolean registerTargetGear_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TargetGear_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTargetGear_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTargetGear_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TargetGear_VDCM, callback);
    }

    @Override
    public int getTerrainModeStat_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.TerrainModeStat_VDCM);
    }

    @Override
    public boolean registerTerrainModeStat_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TerrainModeStat_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTerrainModeStat_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTerrainModeStat_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TerrainModeStat_VDCM, callback);
    }

    @Override
    public int getTonneauFailSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TonneauFailSts);
    }

    @Override
    public boolean registerTonneauFailStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TonneauFailSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTonneauFailStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTonneauFailStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TonneauFailSts, callback);
    }

    @Override
    public int getTonneauSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TonneauSts);
    }

    @Override
    public boolean registerTonneauStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TonneauSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTonneauStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTonneauStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TonneauSts, callback);
    }

    @Override
    public int getTPMActivitySts() throws PropertyNotSupported {
        return getInt(CAEStatic.TPMActivitySts);
    }

    @Override
    public boolean registerTPMActivityStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPMActivitySts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTPMActivityStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPMActivityStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPMActivitySts, callback);
    }

    @Override
    public int getTrailerLightCheck() throws PropertyNotSupported {
        return getInt(CAEStatic.TrailerLightCheck);
    }

    @Override
    public boolean registerTrailerLightCheckChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrailerLightCheck, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTrailerLightCheckChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailerLightCheckChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrailerLightCheck, callback);
    }

    @Override
    public int getTransmissionWarnings_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.TransmissionWarnings_VDCM);
    }

    @Override
    public boolean registerTransmissionWarnings_VDCMChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TransmissionWarnings_VDCM, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTransmissionWarnings_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTransmissionWarnings_VDCMChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TransmissionWarnings_VDCM, callback);
    }

    @Override
    public int getTrlrLgtChkSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlrLgtChkSts);
    }

    @Override
    public boolean registerTrlrLgtChkStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlrLgtChkSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTrlrLgtChkStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrLgtChkStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlrLgtChkSts, callback);
    }

    @Override
    public void setTrlTPMSetPress(float value, FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.TrlTPMSetPress, (int) value, new ManagerSetFailedCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleStatusManagerCallback callback, int lid) {
                callback.onSetTrlTPMSetPressFailed();
            }
        });
    }

    @Override
    public int getTSCActive() throws PropertyNotSupported {
        return getInt(CAEStatic.TSCActive);
    }

    @Override
    public boolean registerTSCActiveChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TSCActive, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTSCActiveChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTSCActiveChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TSCActive, callback);
    }

    @Override
    public int getTX_FAULT() throws PropertyNotSupported {
        return getInt(CAEStatic.TX_FAULT);
    }

    @Override
    public boolean registerTX_FAULTChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TX_FAULT, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onTX_FAULTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTX_FAULTChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TX_FAULT, callback);
    }

    @Override
    public int getTX_TEMP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TX_TEMP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTX_TEMPChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TX_TEMP, new ManagerFloatChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTX_TEMPChange(Integer.MAX_VALUE);
                } else {
                    callback.onTX_TEMPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTX_TEMPChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TX_TEMP, callback);
    }

    @Override
    public int getVehSpd_MPH() throws PropertyNotSupported {
        return getInt(CAEStatic.VehSpd_MPH);
    }

    @Override
    public boolean registerVehSpd_MPHChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VehSpd_MPH, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onVehSpd_MPHChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehSpd_MPHChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VehSpd_MPH, callback);
    }

    @Override
    public int getWakeRsn() throws PropertyNotSupported {
        return getInt(CAEStatic.WakeRsn);
    }

    @Override
    public boolean registerWakeRsnChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WakeRsn, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onWakeRsnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWakeRsnChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WakeRsn, callback);
    }

    @Override
    public int getWindshield_Fluid_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Windshield_Fluid_Stat);
    }

    @Override
    public boolean registerWindshield_Fluid_StatChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Windshield_Fluid_Stat, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onWindshield_Fluid_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWindshield_Fluid_StatChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Windshield_Fluid_Stat, callback);
    }

    @Override
    public int getWirelessPadSts() throws PropertyNotSupported {
        return getInt(CAEStatic.WirelessPadSts);
    }

    @Override
    public boolean registerWirelessPadStsChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WirelessPadSts, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onWirelessPadStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWirelessPadStsChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WirelessPadSts, callback);
    }

    @Override
    public int getWtrFuelIndLmp_On_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.WtrFuelIndLmp_On_Rq);
    }

    @Override
    public boolean registerWtrFuelIndLmp_On_RqChange(FcaIVehicleStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WtrFuelIndLmp_On_Rq, new ManagerIntChangeCallback<FcaIVehicleStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleStatusManagerCallback callback, int lid, int value) {
                callback.onWtrFuelIndLmp_On_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWtrFuelIndLmp_On_RqChange(FcaIVehicleStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WtrFuelIndLmp_On_Rq, callback);
    }
}
