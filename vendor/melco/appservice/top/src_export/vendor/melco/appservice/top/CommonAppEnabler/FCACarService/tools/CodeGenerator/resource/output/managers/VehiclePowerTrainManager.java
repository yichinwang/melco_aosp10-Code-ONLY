/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehiclePowerTrainManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehiclePowerTrainManager extends Manager implements IVehiclePowerTrainManager {

    public VehiclePowerTrainManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getActualRearDifferentialTorqueLock() throws PropertyNotSupported {
        return getInt(CAEStatic.ActualRearDifferentialTorqueLock);
    }

    @Override
    public boolean registerActualRearDifferentialTorqueLockChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ActualRearDifferentialTorqueLock, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onActualRearDifferentialTorqueLockChange(value);
            }
        });
    }

    @Override
    public boolean unregisterActualRearDifferentialTorqueLockChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ActualRearDifferentialTorqueLock, callback);
    }

    @Override
    public int getAFTER_RUN_STATUS() throws PropertyNotSupported {
        return getInt(CAEStatic.AFTER_RUN_STATUS);
    }

    @Override
    public boolean registerAFTER_RUN_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AFTER_RUN_STATUS, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onAFTER_RUN_STATUSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAFTER_RUN_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AFTER_RUN_STATUS, callback);
    }

    @Override
    public float getAirFuelRatio() throws PropertyNotSupported {
        return getFloat(CAEStatic.AirFuelRatio);
    }

    @Override
    public boolean registerAirFuelRatioChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AirFuelRatio, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onAirFuelRatioChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAirFuelRatioChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AirFuelRatio, callback);
    }

    @Override
    public int getAirPress_Outsd() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.AirPress_Outsd);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerAirPress_OutsdChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AirPress_Outsd, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onAirPress_OutsdChange(Integer.MAX_VALUE);
                } else {
                    callback.onAirPress_OutsdChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAirPress_OutsdChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AirPress_Outsd, callback);
    }

    @Override
    public int getAPM_FailureReason() throws PropertyNotSupported {
        return getInt(CAEStatic.APM_FailureReason);
    }

    @Override
    public boolean registerAPM_FailureReasonChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.APM_FailureReason, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onAPM_FailureReasonChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAPM_FailureReasonChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.APM_FailureReason, callback);
    }

    @Override
    public float getAPM_OperModeStatus() throws PropertyNotSupported {
        int value = getInt(CAEStatic.APM_OperModeStatus);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerAPM_OperModeStatusChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.APM_OperModeStatus, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onAPM_OperModeStatusChange(Float.MAX_VALUE);
                } else {
                    callback.onAPM_OperModeStatusChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAPM_OperModeStatusChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.APM_OperModeStatus, callback);
    }

    @Override
    public float getAPM_OutputPower() throws PropertyNotSupported {
        return getFloat(CAEStatic.APM_OutputPower);
    }

    @Override
    public boolean registerAPM_OutputPowerChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.APM_OutputPower, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onAPM_OutputPowerChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAPM_OutputPowerChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.APM_OutputPower, callback);
    }

    @Override
    public int getBARO_ENG() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BARO_ENG);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBARO_ENGChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BARO_ENG, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBARO_ENGChange(Integer.MAX_VALUE);
                } else {
                    callback.onBARO_ENGChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBARO_ENGChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BARO_ENG, callback);
    }

    @Override
    public int getBoostPressureIndication() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BoostPressureIndication);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBoostPressureIndicationChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BoostPressureIndication, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBoostPressureIndicationChange(Integer.MAX_VALUE);
                } else {
                    callback.onBoostPressureIndicationChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBoostPressureIndicationChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BoostPressureIndication, callback);
    }

    @Override
    public int getCOOLING_REQUIRED_STATUS() throws PropertyNotSupported {
        return getInt(CAEStatic.COOLING_REQUIRED_STATUS);
    }

    @Override
    public boolean registerCOOLING_REQUIRED_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.COOLING_REQUIRED_STATUS, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onCOOLING_REQUIRED_STATUSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCOOLING_REQUIRED_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.COOLING_REQUIRED_STATUS, callback);
    }

    @Override
    public float getDisplacement() throws PropertyNotSupported {
        return getFloat(CAEStatic.Displacement);
    }

    @Override
    public boolean registerDisplacementChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Displacement, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onDisplacementChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDisplacementChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Displacement, callback);
    }

    @Override
    public int getEngineAspiration() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineAspiration);
    }

    @Override
    public boolean registerEngineAspirationChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineAspiration, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onEngineAspirationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineAspirationChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineAspiration, callback);
    }

    @Override
    public int getEngineTorqueDriverReq() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EngineTorqueDriverReq);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngineTorqueDriverReqChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngineTorqueDriverReq, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngineTorqueDriverReqChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngineTorqueDriverReqChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngineTorqueDriverReqChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngineTorqueDriverReq, callback);
    }

    @Override
    public float getEngLoad_OBD() throws PropertyNotSupported {
        return getFloat(CAEStatic.EngLoad_OBD);
    }

    @Override
    public boolean registerEngLoad_OBDChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngLoad_OBD, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onEngLoad_OBDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngLoad_OBDChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngLoad_OBD, callback);
    }

    @Override
    public int getEngPwrUsageDisp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EngPwrUsageDisp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngPwrUsageDispChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngPwrUsageDisp, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngPwrUsageDispChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngPwrUsageDispChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngPwrUsageDispChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngPwrUsageDisp, callback);
    }

    @Override
    public float getEngTrq_Rq_ESC() throws PropertyNotSupported {
        return getFloat(CAEStatic.EngTrq_Rq_ESC);
    }

    @Override
    public boolean registerEngTrq_Rq_ESCChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngTrq_Rq_ESC, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onEngTrq_Rq_ESCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngTrq_Rq_ESCChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngTrq_Rq_ESC, callback);
    }

    @Override
    public int getFt_Rr_SyncReq() throws PropertyNotSupported {
        return getInt(CAEStatic.Ft_Rr_SyncReq);
    }

    @Override
    public boolean registerFt_Rr_SyncReqChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Ft_Rr_SyncReq, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onFt_Rr_SyncReqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFt_Rr_SyncReqChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Ft_Rr_SyncReq, callback);
    }

    @Override
    public float getFt_RrCouplingTrq_percentage() throws PropertyNotSupported {
        return getFloat(CAEStatic.Ft_RrCouplingTrq_percentage);
    }

    @Override
    public boolean registerFt_RrCouplingTrq_percentageChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Ft_RrCouplingTrq_percentage, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onFt_RrCouplingTrq_percentageChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFt_RrCouplingTrq_percentageChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Ft_RrCouplingTrq_percentage, callback);
    }

    @Override
    public int getHP_EngPwrMd_BLACK() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HP_EngPwrMd_BLACK);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHP_EngPwrMd_BLACKChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HP_EngPwrMd_BLACK, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHP_EngPwrMd_BLACKChange(Integer.MAX_VALUE);
                } else {
                    callback.onHP_EngPwrMd_BLACKChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHP_EngPwrMd_BLACKChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HP_EngPwrMd_BLACK, callback);
    }

    @Override
    public float getIntakePressure_2() throws PropertyNotSupported {
        int value = getInt(CAEStatic.IntakePressure_2);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerIntakePressure_2Change(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.IntakePressure_2, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onIntakePressure_2Change(Float.MAX_VALUE);
                } else {
                    callback.onIntakePressure_2Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIntakePressure_2Change(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.IntakePressure_2, callback);
    }

    @Override
    public int getIntkAirTempIntrClr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.IntkAirTempIntrClr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerIntkAirTempIntrClrChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.IntkAirTempIntrClr, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onIntkAirTempIntrClrChange(Integer.MAX_VALUE);
                } else {
                    callback.onIntkAirTempIntrClrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterIntkAirTempIntrClrChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.IntkAirTempIntrClr, callback);
    }

    @Override
    public int getLimit_Max_Power_Sel() throws PropertyNotSupported {
        return getInt(CAEStatic.Limit_Max_Power_Sel);
    }

    @Override
    public boolean registerLimit_Max_Power_SelChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Limit_Max_Power_Sel, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onLimit_Max_Power_SelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLimit_Max_Power_SelChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Limit_Max_Power_Sel, callback);
    }

    @Override
    public void setLimit_Max_Power_Sel_Req(int value, FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Limit_Max_Power_Sel_Req, value, new ManagerSetFailedCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehiclePowerTrainManagerCallback callback, int lid) {
                callback.onSetLimit_Max_Power_Sel_ReqFailed();
            }
        });
    }

    @Override
    public int getLTR_TARGET_TEMP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LTR_TARGET_TEMP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLTR_TARGET_TEMPChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LTR_TARGET_TEMP, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLTR_TARGET_TEMPChange(Integer.MAX_VALUE);
                } else {
                    callback.onLTR_TARGET_TEMPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLTR_TARGET_TEMPChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LTR_TARGET_TEMP, callback);
    }

    @Override
    public int getMaxEngineTorque() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.MaxEngineTorque);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMaxEngineTorqueChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MaxEngineTorque, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMaxEngineTorqueChange(Integer.MAX_VALUE);
                } else {
                    callback.onMaxEngineTorqueChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMaxEngineTorqueChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MaxEngineTorque, callback);
    }

    @Override
    public int getN_Turb() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.N_Turb);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerN_TurbChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.N_Turb, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onN_TurbChange(Integer.MAX_VALUE);
                } else {
                    callback.onN_TurbChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterN_TurbChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.N_Turb, callback);
    }

    @Override
    public int getPowerLevel() throws PropertyNotSupported {
        return getInt(CAEStatic.PowerLevel);
    }

    @Override
    public boolean registerPowerLevelChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PowerLevel, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onPowerLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPowerLevelChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PowerLevel, callback);
    }

    @Override
    public void setPowerLevelReq(int value, FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.PowerLevelReq, value, new ManagerSetFailedCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehiclePowerTrainManagerCallback callback, int lid) {
                callback.onSetPowerLevelReqFailed();
            }
        });
    }

    @Override
    public int getPrcntCplt() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PrcntCplt);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPrcntCpltChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PrcntCplt, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPrcntCpltChange(Integer.MAX_VALUE);
                } else {
                    callback.onPrcntCpltChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPrcntCpltChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PrcntCplt, callback);
    }

    @Override
    public int getRACE_CLDWN_BATT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.RACE_CLDWN_BATT_STAT);
    }

    @Override
    public boolean registerRACE_CLDWN_BATT_STATChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RACE_CLDWN_BATT_STAT, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onRACE_CLDWN_BATT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRACE_CLDWN_BATT_STATChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RACE_CLDWN_BATT_STAT, callback);
    }

    @Override
    public int getRACE_CLDWN_DEAC_TIME() throws PropertyNotSupported {
        return getInt(CAEStatic.RACE_CLDWN_DEAC_TIME);
    }

    @Override
    public boolean registerRACE_CLDWN_DEAC_TIMEChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RACE_CLDWN_DEAC_TIME, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onRACE_CLDWN_DEAC_TIMEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRACE_CLDWN_DEAC_TIMEChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RACE_CLDWN_DEAC_TIME, callback);
    }

    @Override
    public void setRACE_CLDWN_ON_OFF_REQ(int value, FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.RACE_CLDWN_ON_OFF_REQ, value, new ManagerSetFailedCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehiclePowerTrainManagerCallback callback, int lid) {
                callback.onSetRACE_CLDWN_ON_OFF_REQFailed();
            }
        });
    }

    @Override
    public int getRACE_CLDWN_SEL() throws PropertyNotSupported {
        return getInt(CAEStatic.RACE_CLDWN_SEL);
    }

    @Override
    public boolean registerRACE_CLDWN_SELChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RACE_CLDWN_SEL, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onRACE_CLDWN_SELChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRACE_CLDWN_SELChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RACE_CLDWN_SEL, callback);
    }

    @Override
    public int getSYSTEM_STATUS() throws PropertyNotSupported {
        return getInt(CAEStatic.SYSTEM_STATUS);
    }

    @Override
    public boolean registerSYSTEM_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SYSTEM_STATUS, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onSYSTEM_STATUSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSYSTEM_STATUSChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SYSTEM_STATUS, callback);
    }

    @Override
    public int getTCASE_FAIL() throws PropertyNotSupported {
        return getInt(CAEStatic.TCASE_FAIL);
    }

    @Override
    public boolean registerTCASE_FAILChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TCASE_FAIL, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTCASE_FAILChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTCASE_FAILChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TCASE_FAIL, callback);
    }

    @Override
    public int getTcase4Low() throws PropertyNotSupported {
        return getInt(CAEStatic.Tcase4Low);
    }

    @Override
    public boolean registerTcase4LowChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Tcase4Low, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTcase4LowChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcase4LowChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Tcase4Low, callback);
    }

    @Override
    public int getTcaseNtrlStat() throws PropertyNotSupported {
        return getInt(CAEStatic.TcaseNtrlStat);
    }

    @Override
    public boolean registerTcaseNtrlStatChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TcaseNtrlStat, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTcaseNtrlStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcaseNtrlStatChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TcaseNtrlStat, callback);
    }

    @Override
    public int getTCASERANGESTATUS() throws PropertyNotSupported {
        return getInt(CAEStatic.TCASERANGESTATUS);
    }

    @Override
    public boolean registerTCASERANGESTATUSChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TCASERANGESTATUS, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTCASERANGESTATUSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTCASERANGESTATUSChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TCASERANGESTATUS, callback);
    }

    @Override
    public int getTCM_ManMd() throws PropertyNotSupported {
        return getInt(CAEStatic.TCM_ManMd);
    }

    @Override
    public boolean registerTCM_ManMdChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TCM_ManMd, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTCM_ManMdChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTCM_ManMdChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TCM_ManMd, callback);
    }

    @Override
    public float getTorque() throws PropertyNotSupported {
        return getFloat(CAEStatic.Torque);
    }

    @Override
    public boolean registerTorqueChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Torque, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onTorqueChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTorqueChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Torque, callback);
    }

    @Override
    public int getTorque_Vectoring_Sel() throws PropertyNotSupported {
        return getInt(CAEStatic.Torque_Vectoring_Sel);
    }

    @Override
    public boolean registerTorque_Vectoring_SelChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Torque_Vectoring_Sel, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTorque_Vectoring_SelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTorque_Vectoring_SelChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Torque_Vectoring_Sel, callback);
    }

    @Override
    public void setTorque_Vectoring_Sel_Req(int value, FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Torque_Vectoring_Sel_Req, value, new ManagerSetFailedCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehiclePowerTrainManagerCallback callback, int lid) {
                callback.onSetTorque_Vectoring_Sel_ReqFailed();
            }
        });
    }

    @Override
    public float getTrans_Trq_Ratio() throws PropertyNotSupported {
        return getFloat(CAEStatic.Trans_Trq_Ratio);
    }

    @Override
    public boolean registerTrans_Trq_RatioChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Trans_Trq_Ratio, new ManagerFloatChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, float value) {
                callback.onTrans_Trq_RatioChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrans_Trq_RatioChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Trans_Trq_Ratio, callback);
    }

    @Override
    public int getTrboBstPress() throws PropertyNotSupported {
        return getInt(CAEStatic.TrboBstPress);
    }

    @Override
    public boolean registerTrboBstPressChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrboBstPress, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTrboBstPressChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrboBstPressChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrboBstPress, callback);
    }

    @Override
    public int getTX_WARN() throws PropertyNotSupported {
        return getInt(CAEStatic.TX_WARN);
    }

    @Override
    public boolean registerTX_WARNChange(FcaIVehiclePowerTrainManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TX_WARN, new ManagerIntChangeCallback<FcaIVehiclePowerTrainManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehiclePowerTrainManagerCallback callback, int lid, int value) {
                callback.onTX_WARNChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTX_WARNChange(FcaIVehiclePowerTrainManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TX_WARN, callback);
    }
}
