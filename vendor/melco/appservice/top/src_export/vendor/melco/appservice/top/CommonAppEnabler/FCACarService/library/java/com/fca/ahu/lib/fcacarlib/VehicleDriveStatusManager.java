/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleDriveStatusManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleDriveStatusManager extends Manager implements IVehicleDriveStatusManager {

    public VehicleDriveStatusManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public void setAcceleration_Req(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Acceleration_Req, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetAcceleration_ReqFailed();
            }
        });
    }

    @Override
    public int getAccelerationSts() throws PropertyNotSupported {
        return getInt(CAEStatic.AccelerationSts);
    }

    @Override
    public boolean registerAccelerationStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AccelerationSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onAccelerationStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAccelerationStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AccelerationSts, callback);
    }

    @Override
    public float getAccelPdlPosn() throws PropertyNotSupported {
        return getFloat(CAEStatic.AccelPdlPosn);
    }

    @Override
    public boolean registerAccelPdlPosnChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AccelPdlPosn, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onAccelPdlPosnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAccelPdlPosnChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AccelPdlPosn, callback);
    }

    @Override
    public float getActlAccelPdlPosn() throws PropertyNotSupported {
        return getFloat(CAEStatic.ActlAccelPdlPosn);
    }

    @Override
    public boolean registerActlAccelPdlPosnChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ActlAccelPdlPosn, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onActlAccelPdlPosnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterActlAccelPdlPosnChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ActlAccelPdlPosn, callback);
    }

    @Override
    public int getADC_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.ADC_Stat);
    }

    @Override
    public boolean registerADC_StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ADC_Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onADC_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterADC_StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ADC_Stat, callback);
    }

    @Override
    public int getASCM_HMI_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.ASCM_HMI_Stat);
    }

    @Override
    public boolean registerASCM_HMI_StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASCM_HMI_Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onASCM_HMI_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASCM_HMI_StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASCM_HMI_Stat, callback);
    }

    @Override
    public int getASCM_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.ASCM_Stat);
    }

    @Override
    public boolean registerASCM_StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ASCM_Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onASCM_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterASCM_StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ASCM_Stat, callback);
    }

    @Override
    public float getAvg_Fuel_Econ() throws PropertyNotSupported {
        return getFloat(CAEStatic.Avg_Fuel_Econ);
    }

    @Override
    public boolean registerAvg_Fuel_EconChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Avg_Fuel_Econ, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onAvg_Fuel_EconChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAvg_Fuel_EconChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Avg_Fuel_Econ, callback);
    }

    @Override
    public float getAvgFuelEcon() throws PropertyNotSupported {
        return getFloat(CAEStatic.AvgFuelEcon);
    }

    @Override
    public boolean registerAvgFuelEconChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AvgFuelEcon, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onAvgFuelEconChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAvgFuelEconChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AvgFuelEcon, callback);
    }

    @Override
    public float getAvgFuelEcon_3() throws PropertyNotSupported {
        return getFloat(CAEStatic.AvgFuelEcon_3);
    }

    @Override
    public boolean registerAvgFuelEcon_3Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AvgFuelEcon_3, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onAvgFuelEcon_3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterAvgFuelEcon_3Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AvgFuelEcon_3, callback);
    }

    @Override
    public int getAxlLckrSts() throws PropertyNotSupported {
        return getInt(CAEStatic.AxlLckrSts);
    }

    @Override
    public boolean registerAxlLckrStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AxlLckrSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onAxlLckrStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAxlLckrStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AxlLckrSts, callback);
    }

    @Override
    public int getBrakeFluid() throws PropertyNotSupported {
        return getInt(CAEStatic.BrakeFluid);
    }

    @Override
    public boolean registerBrakeFluidChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BrakeFluid, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onBrakeFluidChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrakeFluidChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BrakeFluid, callback);
    }

    @Override
    public float getBrkPrss_TMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.BrkPrss_TMC);
    }

    @Override
    public boolean registerBrkPrss_TMCChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BrkPrss_TMC, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onBrkPrss_TMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrkPrss_TMCChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BrkPrss_TMC, callback);
    }

    @Override
    public int getCurrentGear() throws PropertyNotSupported {
        return getInt(CAEStatic.CurrentGear);
    }

    @Override
    public boolean registerCurrentGearChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CurrentGear, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onCurrentGearChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCurrentGearChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CurrentGear, callback);
    }

    @Override
    public int getDRIVE_STYLE_SELECTOR() throws PropertyNotSupported {
        return getInt(CAEStatic.DRIVE_STYLE_SELECTOR);
    }

    @Override
    public boolean registerDRIVE_STYLE_SELECTORChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DRIVE_STYLE_SELECTOR, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDRIVE_STYLE_SELECTORChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDRIVE_STYLE_SELECTORChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DRIVE_STYLE_SELECTOR, callback);
    }

    @Override
    public int getDriveStyleSts() throws PropertyNotSupported {
        return getInt(CAEStatic.DriveStyleSts);
    }

    @Override
    public boolean registerDriveStyleStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DriveStyleSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDriveStyleStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDriveStyleStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DriveStyleSts, callback);
    }

    @Override
    public int getDrvMdHMI_2() throws PropertyNotSupported {
        return getInt(CAEStatic.DrvMdHMI_2);
    }

    @Override
    public boolean registerDrvMdHMI_2Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DrvMdHMI_2, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDrvMdHMI_2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterDrvMdHMI_2Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DrvMdHMI_2, callback);
    }

    @Override
    public int getDrvMdHMI_3() throws PropertyNotSupported {
        return getInt(CAEStatic.DrvMdHMI_3);
    }

    @Override
    public boolean registerDrvMdHMI_3Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DrvMdHMI_3, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDrvMdHMI_3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterDrvMdHMI_3Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DrvMdHMI_3, callback);
    }

    @Override
    public int getDrvMdHMI_4() throws PropertyNotSupported {
        return getInt(CAEStatic.DrvMdHMI_4);
    }

    @Override
    public boolean registerDrvMdHMI_4Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DrvMdHMI_4, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDrvMdHMI_4Change(value);
            }
        });
    }

    @Override
    public boolean unregisterDrvMdHMI_4Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DrvMdHMI_4, callback);
    }

    @Override
    public int getDrvRqShftROT() throws PropertyNotSupported {
        return getInt(CAEStatic.DrvRqShftROT);
    }

    @Override
    public boolean registerDrvRqShftROTChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DrvRqShftROT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onDrvRqShftROTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDrvRqShftROTChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DrvRqShftROT, callback);
    }

    @Override
    public void setDsbl_Loss_Of_Com(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Dsbl_Loss_Of_Com, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetDsbl_Loss_Of_ComFailed();
            }
        });
    }

    @Override
    public int getEB_Power() throws PropertyNotSupported {
        return getInt(CAEStatic.EB_Power);
    }

    @Override
    public boolean registerEB_PowerChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EB_Power, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onEB_PowerChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEB_PowerChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EB_Power, callback);
    }

    @Override
    public int getEconShftRq() throws PropertyNotSupported {
        return getInt(CAEStatic.EconShftRq);
    }

    @Override
    public boolean registerEconShftRqChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EconShftRq, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onEconShftRqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEconShftRqChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EconShftRq, callback);
    }

    @Override
    public void setEModeSwPsd(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.EModeSwPsd, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetEModeSwPsdFailed();
            }
        });
    }

    @Override
    public int getEngineOilTemp_MP() throws PropertyNotSupported {
        return getInt(CAEStatic.EngineOilTemp_MP);
    }

    @Override
    public boolean registerEngineOilTemp_MPChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngineOilTemp_MP, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onEngineOilTemp_MPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngineOilTemp_MPChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngineOilTemp_MP, callback);
    }

    @Override
    public int getEngineRPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EngineRPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngineRPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngineRPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngineRPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngineRPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngineRPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngineRPM, callback);
    }

    @Override
    public int getEngineSpeed_W() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EngineSpeed_W);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngineSpeed_WChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EngineSpeed_W, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngineSpeed_WChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngineSpeed_WChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngineSpeed_WChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EngineSpeed_W, callback);
    }

    @Override
    public int getEPBHoldSts() throws PropertyNotSupported {
        return getInt(CAEStatic.EPBHoldSts);
    }

    @Override
    public boolean registerEPBHoldStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPBHoldSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onEPBHoldStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPBHoldStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPBHoldSts, callback);
    }

    @Override
    public int getEPS_MODE_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.EPS_MODE_STAT);
    }

    @Override
    public boolean registerEPS_MODE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPS_MODE_STAT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onEPS_MODE_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPS_MODE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPS_MODE_STAT, callback);
    }

    @Override
    public int getESS_ENG_ST() throws PropertyNotSupported {
        return getInt(CAEStatic.ESS_ENG_ST);
    }

    @Override
    public boolean registerESS_ENG_STChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESS_ENG_ST, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onESS_ENG_STChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESS_ENG_STChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESS_ENG_ST, callback);
    }

    @Override
    public int getFt_RrCouplingTrq_Actual() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Ft_RrCouplingTrq_Actual);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFt_RrCouplingTrq_ActualChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Ft_RrCouplingTrq_Actual, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFt_RrCouplingTrq_ActualChange(Integer.MAX_VALUE);
                } else {
                    callback.onFt_RrCouplingTrq_ActualChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFt_RrCouplingTrq_ActualChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Ft_RrCouplingTrq_Actual, callback);
    }

    @Override
    public int getFt_RrCouplingTrq_Desired() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Ft_RrCouplingTrq_Desired);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFt_RrCouplingTrq_DesiredChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Ft_RrCouplingTrq_Desired, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFt_RrCouplingTrq_DesiredChange(Integer.MAX_VALUE);
                } else {
                    callback.onFt_RrCouplingTrq_DesiredChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFt_RrCouplingTrq_DesiredChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Ft_RrCouplingTrq_Desired, callback);
    }

    @Override
    public int getFtAxlePrcntgAWD() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FtAxlePrcntgAWD);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFtAxlePrcntgAWDChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FtAxlePrcntgAWD, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFtAxlePrcntgAWDChange(Integer.MAX_VALUE);
                } else {
                    callback.onFtAxlePrcntgAWDChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFtAxlePrcntgAWDChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FtAxlePrcntgAWD, callback);
    }

    @Override
    public int getFuelLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FuelLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFuelLevelChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FuelLevel, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFuelLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onFuelLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFuelLevelChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FuelLevel, callback);
    }

    @Override
    public void setGlobDrvMdRq(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.GlobDrvMdRq, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetGlobDrvMdRqFailed();
            }
        });
    }

    @Override
    public int getGlobDrvMdSts() throws PropertyNotSupported {
        return getInt(CAEStatic.GlobDrvMdSts);
    }

    @Override
    public boolean registerGlobDrvMdStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.GlobDrvMdSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onGlobDrvMdStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGlobDrvMdStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.GlobDrvMdSts, callback);
    }

    @Override
    public int getGr_Target() throws PropertyNotSupported {
        return getInt(CAEStatic.Gr_Target);
    }

    @Override
    public boolean registerGr_TargetChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Gr_Target, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onGr_TargetChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGr_TargetChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Gr_Target, callback);
    }

    @Override
    public int getHDCUserFdBck() throws PropertyNotSupported {
        return getInt(CAEStatic.HDCUserFdBck);
    }

    @Override
    public boolean registerHDCUserFdBckChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HDCUserFdBck, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onHDCUserFdBckChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHDCUserFdBckChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HDCUserFdBck, callback);
    }

    @Override
    public int getHILL_DES_STAT() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HILL_DES_STAT);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHILL_DES_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HILL_DES_STAT, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHILL_DES_STATChange(Integer.MAX_VALUE);
                } else {
                    callback.onHILL_DES_STATChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHILL_DES_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HILL_DES_STAT, callback);
    }

    @Override
    public int getHybridDriveModeSts() throws PropertyNotSupported {
        return getInt(CAEStatic.HybridDriveModeSts);
    }

    @Override
    public boolean registerHybridDriveModeStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HybridDriveModeSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onHybridDriveModeStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHybridDriveModeStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HybridDriveModeSts, callback);
    }

    @Override
    public float getInst_Fuel_Econ() throws PropertyNotSupported {
        return getFloat(CAEStatic.Inst_Fuel_Econ);
    }

    @Override
    public boolean registerInst_Fuel_EconChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Inst_Fuel_Econ, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onInst_Fuel_EconChange(value);
            }
        });
    }

    @Override
    public boolean unregisterInst_Fuel_EconChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Inst_Fuel_Econ, callback);
    }

    @Override
    public int getInstantaneousFuelConsumption1() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.InstantaneousFuelConsumption1);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerInstantaneousFuelConsumption1Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.InstantaneousFuelConsumption1, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onInstantaneousFuelConsumption1Change(Integer.MAX_VALUE);
                } else {
                    callback.onInstantaneousFuelConsumption1Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterInstantaneousFuelConsumption1Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.InstantaneousFuelConsumption1, callback);
    }

    @Override
    public int getInstantaneousFuelConsumption2() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.InstantaneousFuelConsumption2);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerInstantaneousFuelConsumption2Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.InstantaneousFuelConsumption2, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onInstantaneousFuelConsumption2Change(Integer.MAX_VALUE);
                } else {
                    callback.onInstantaneousFuelConsumption2Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterInstantaneousFuelConsumption2Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.InstantaneousFuelConsumption2, callback);
    }

    @Override
    public int getInstantaneousFuelConsumption3() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.InstantaneousFuelConsumption3);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerInstantaneousFuelConsumption3Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.InstantaneousFuelConsumption3, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onInstantaneousFuelConsumption3Change(Integer.MAX_VALUE);
                } else {
                    callback.onInstantaneousFuelConsumption3Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterInstantaneousFuelConsumption3Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.InstantaneousFuelConsumption3, callback);
    }

    @Override
    public int getKeyInIgn() throws PropertyNotSupported {
        return getInt(CAEStatic.KeyInIgn);
    }

    @Override
    public boolean registerKeyInIgnChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.KeyInIgn, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onKeyInIgnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterKeyInIgnChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.KeyInIgn, callback);
    }

    @Override
    public float getLatAcceleration() throws PropertyNotSupported {
        return getFloat(CAEStatic.LatAcceleration);
    }

    @Override
    public boolean registerLatAccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LatAcceleration, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onLatAccelerationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLatAccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LatAcceleration, callback);
    }

    @Override
    public void setLaunch_RPM_Selected_Setting2(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Launch_RPM_Selected_Setting2, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetLaunch_RPM_Selected_Setting2Failed();
            }
        });
    }

    @Override
    public int getLaunchRPMsetting2_ESC() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LaunchRPMsetting2_ESC);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLaunchRPMsetting2_ESCChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LaunchRPMsetting2_ESC, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLaunchRPMsetting2_ESCChange(Integer.MAX_VALUE);
                } else {
                    callback.onLaunchRPMsetting2_ESCChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLaunchRPMsetting2_ESCChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LaunchRPMsetting2_ESC, callback);
    }

    @Override
    public int getLHF_Spin() throws PropertyNotSupported {
        return getInt(CAEStatic.LHF_Spin);
    }

    @Override
    public boolean registerLHF_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LHF_Spin, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onLHF_SpinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLHF_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LHF_Spin, callback);
    }

    @Override
    public float getLHFWheelSpeed() throws PropertyNotSupported {
        return getFloat(CAEStatic.LHFWheelSpeed);
    }

    @Override
    public boolean registerLHFWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LHFWheelSpeed, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onLHFWheelSpeedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLHFWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LHFWheelSpeed, callback);
    }

    @Override
    public int getLHR_Spin() throws PropertyNotSupported {
        return getInt(CAEStatic.LHR_Spin);
    }

    @Override
    public boolean registerLHR_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LHR_Spin, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onLHR_SpinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLHR_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LHR_Spin, callback);
    }

    @Override
    public float getLHRWheelSpeed() throws PropertyNotSupported {
        return getFloat(CAEStatic.LHRWheelSpeed);
    }

    @Override
    public boolean registerLHRWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LHRWheelSpeed, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onLHRWheelSpeedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLHRWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LHRWheelSpeed, callback);
    }

    @Override
    public float getLongAcceleration() throws PropertyNotSupported {
        return getFloat(CAEStatic.LongAcceleration);
    }

    @Override
    public boolean registerLongAccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LongAcceleration, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onLongAccelerationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLongAccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LongAcceleration, callback);
    }

    @Override
    public int getLT_DIST() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LT_DIST);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLT_DISTChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LT_DIST, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLT_DISTChange(Integer.MAX_VALUE);
                } else {
                    callback.onLT_DISTChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLT_DISTChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LT_DIST, callback);
    }

    @Override
    public int getLwsSpeed() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LwsSpeed);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLwsSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LwsSpeed, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLwsSpeedChange(Integer.MAX_VALUE);
                } else {
                    callback.onLwsSpeedChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLwsSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LwsSpeed, callback);
    }

    @Override
    public int getOverSteering() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.OverSteering);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerOverSteeringChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.OverSteering, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onOverSteeringChange(Integer.MAX_VALUE);
                } else {
                    callback.onOverSteeringChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterOverSteeringChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.OverSteering, callback);
    }

    @Override
    public void setPaddlesModeReq(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PaddlesModeReq, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPaddlesModeReqFailed();
            }
        });
    }

    @Override
    public int getPARK_BRAKE_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.PARK_BRAKE_STAT);
    }

    @Override
    public boolean registerPARK_BRAKE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PARK_BRAKE_STAT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPARK_BRAKE_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPARK_BRAKE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PARK_BRAKE_STAT, callback);
    }

    @Override
    public int getPARK_BRK_EGD() throws PropertyNotSupported {
        return getInt(CAEStatic.PARK_BRK_EGD);
    }

    @Override
    public boolean registerPARK_BRK_EGDChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PARK_BRK_EGD, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPARK_BRK_EGDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPARK_BRK_EGDChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PARK_BRK_EGD, callback);
    }

    @Override
    public int getPitchAngle() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PitchAngle);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPitchAngleChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PitchAngle, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPitchAngleChange(Integer.MAX_VALUE);
                } else {
                    callback.onPitchAngleChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPitchAngleChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PitchAngle, callback);
    }

    @Override
    public int getPRND_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.PRND_STAT);
    }

    @Override
    public boolean registerPRND_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PRND_STAT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPRND_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPRND_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PRND_STAT, callback);
    }

    @Override
    public int getPRNDL_DISP() throws PropertyNotSupported {
        return getInt(CAEStatic.PRNDL_DISP);
    }

    @Override
    public boolean registerPRNDL_DISPChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PRNDL_DISP, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPRNDL_DISPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPRNDL_DISPChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PRNDL_DISP, callback);
    }

    @Override
    public int getPSI_EnableSts() throws PropertyNotSupported {
        return getInt(CAEStatic.PSI_EnableSts);
    }

    @Override
    public boolean registerPSI_EnableStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PSI_EnableSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPSI_EnableStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPSI_EnableStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PSI_EnableSts, callback);
    }

    @Override
    public int getPSI_Gr1_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Gr1_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Gr1_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Gr1_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Gr1_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Gr1_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Gr1_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Gr1_RPM, callback);
    }

    @Override
    public void setPSI_Gr1_RPM_SET(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Gr1_RPM_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_Gr1_RPM_SETFailed();
            }
        });
    }

    @Override
    public int getPSI_Gr2_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Gr2_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Gr2_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Gr2_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Gr2_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Gr2_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Gr2_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Gr2_RPM, callback);
    }

    @Override
    public void setPSI_Gr2_RPM_SET(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Gr2_RPM_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_Gr2_RPM_SETFailed();
            }
        });
    }

    @Override
    public int getPSI_Gr3_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Gr3_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Gr3_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Gr3_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Gr3_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Gr3_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Gr3_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Gr3_RPM, callback);
    }

    @Override
    public void setPSI_Gr3_RPM_SET(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Gr3_RPM_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_Gr3_RPM_SETFailed();
            }
        });
    }

    @Override
    public int getPSI_Gr4_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Gr4_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Gr4_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Gr4_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Gr4_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Gr4_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Gr4_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Gr4_RPM, callback);
    }

    @Override
    public void setPSI_Gr4_RPM_SET(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Gr4_RPM_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_Gr4_RPM_SETFailed();
            }
        });
    }

    @Override
    public int getPSI_Gr5_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Gr5_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Gr5_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Gr5_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Gr5_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Gr5_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Gr5_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Gr5_RPM, callback);
    }

    @Override
    public void setPSI_Gr5_RPM_SET(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Gr5_RPM_SET, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_Gr5_RPM_SETFailed();
            }
        });
    }

    @Override
    public int getPSI_Max_RPM() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.PSI_Max_RPM);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerPSI_Max_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PSI_Max_RPM, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onPSI_Max_RPMChange(Integer.MAX_VALUE);
                } else {
                    callback.onPSI_Max_RPMChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterPSI_Max_RPMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PSI_Max_RPM, callback);
    }

    @Override
    public void setPSI_RPM_Reset(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_RPM_Reset, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_RPM_ResetFailed();
            }
        });
    }

    @Override
    public void setPSI_Rq(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.PSI_Rq, (float)value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetPSI_RqFailed();
            }
        });
    }

    @Override
    public int getPwrtrnHV_IsolStat() throws PropertyNotSupported {
        return getInt(CAEStatic.PwrtrnHV_IsolStat);
    }

    @Override
    public boolean registerPwrtrnHV_IsolStatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PwrtrnHV_IsolStat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onPwrtrnHV_IsolStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPwrtrnHV_IsolStatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PwrtrnHV_IsolStat, callback);
    }

    @Override
    public int getRadioTractionControl_Ind() throws PropertyNotSupported {
        return getInt(CAEStatic.RadioTractionControl_Ind);
    }

    @Override
    public boolean registerRadioTractionControl_IndChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RadioTractionControl_Ind, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onRadioTractionControl_IndChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRadioTractionControl_IndChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RadioTractionControl_Ind, callback);
    }

    @Override
    public int getReverseGearStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.ReverseGearStatus);
    }

    @Override
    public boolean registerReverseGearStatusChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ReverseGearStatus, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onReverseGearStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterReverseGearStatusChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ReverseGearStatus, callback);
    }

    @Override
    public int getRHF_Spin() throws PropertyNotSupported {
        return getInt(CAEStatic.RHF_Spin);
    }

    @Override
    public boolean registerRHF_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RHF_Spin, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onRHF_SpinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRHF_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RHF_Spin, callback);
    }

    @Override
    public float getRHFWheelSpeed() throws PropertyNotSupported {
        return getFloat(CAEStatic.RHFWheelSpeed);
    }

    @Override
    public boolean registerRHFWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RHFWheelSpeed, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onRHFWheelSpeedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRHFWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RHFWheelSpeed, callback);
    }

    @Override
    public int getRHR_Spin() throws PropertyNotSupported {
        return getInt(CAEStatic.RHR_Spin);
    }

    @Override
    public boolean registerRHR_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RHR_Spin, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onRHR_SpinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRHR_SpinChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RHR_Spin, callback);
    }

    @Override
    public float getRHRWheelSpeed() throws PropertyNotSupported {
        return getFloat(CAEStatic.RHRWheelSpeed);
    }

    @Override
    public boolean registerRHRWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RHRWheelSpeed, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onRHRWheelSpeedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRHRWheelSpeedChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RHRWheelSpeed, callback);
    }

    @Override
    public int getRollAngle() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RollAngle);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRollAngleChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RollAngle, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRollAngleChange(Integer.MAX_VALUE);
                } else {
                    callback.onRollAngleChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRollAngleChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RollAngle, callback);
    }

    @Override
    public int getRrLkTrq() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RrLkTrq);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRrLkTrqChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RrLkTrq, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRrLkTrqChange(Integer.MAX_VALUE);
                } else {
                    callback.onRrLkTrqChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRrLkTrqChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RrLkTrq, callback);
    }

    @Override
    public int getRT_DIST() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RT_DIST);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRT_DISTChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RT_DIST, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRT_DISTChange(Integer.MAX_VALUE);
                } else {
                    callback.onRT_DISTChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRT_DISTChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RT_DIST, callback);
    }

    @Override
    public int getSHFT_PROG() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SHFT_PROG);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSHFT_PROGChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SHFT_PROG, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSHFT_PROGChange(Integer.MAX_VALUE);
                } else {
                    callback.onSHFT_PROGChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSHFT_PROGChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SHFT_PROG, callback);
    }

    @Override
    public int getShiftLeverPositionReq() throws PropertyNotSupported {
        return getInt(CAEStatic.ShiftLeverPositionReq);
    }

    @Override
    public boolean registerShiftLeverPositionReqChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ShiftLeverPositionReq, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onShiftLeverPositionReqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterShiftLeverPositionReqChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ShiftLeverPositionReq, callback);
    }

    @Override
    public int getSlip_Control_Sel() throws PropertyNotSupported {
        return getInt(CAEStatic.Slip_Control_Sel);
    }

    @Override
    public boolean registerSlip_Control_SelChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Slip_Control_Sel, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onSlip_Control_SelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSlip_Control_SelChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Slip_Control_Sel, callback);
    }

    @Override
    public void setSlip_Control_Sel_Req(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Slip_Control_Sel_Req, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetSlip_Control_Sel_ReqFailed();
            }
        });
    }

    @Override
    public int getSlope() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Slope);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSlopeChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Slope, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSlopeChange(Integer.MAX_VALUE);
                } else {
                    callback.onSlopeChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSlopeChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Slope, callback);
    }

    @Override
    public int getSTR_DIR_LT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.STR_DIR_LT_STAT);
    }

    @Override
    public boolean registerSTR_DIR_LT_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.STR_DIR_LT_STAT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onSTR_DIR_LT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSTR_DIR_LT_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.STR_DIR_LT_STAT, callback);
    }

    @Override
    public void setSuspStiffnessRaceETM_Req(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.SuspStiffnessRaceETM_Req, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetSuspStiffnessRaceETM_ReqFailed();
            }
        });
    }

    @Override
    public int getSuspStiffnessRaceETMSts() throws PropertyNotSupported {
        return getInt(CAEStatic.SuspStiffnessRaceETMSts);
    }

    @Override
    public boolean registerSuspStiffnessRaceETMStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SuspStiffnessRaceETMSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onSuspStiffnessRaceETMStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSuspStiffnessRaceETMStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SuspStiffnessRaceETMSts, callback);
    }

    @Override
    public void setSuspStiffnessSportETM_Req(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.SuspStiffnessSportETM_Req, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetSuspStiffnessSportETM_ReqFailed();
            }
        });
    }

    @Override
    public int getSuspStiffnessSportETMSts() throws PropertyNotSupported {
        return getInt(CAEStatic.SuspStiffnessSportETMSts);
    }

    @Override
    public boolean registerSuspStiffnessSportETMStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SuspStiffnessSportETMSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onSuspStiffnessSportETMStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSuspStiffnessSportETMStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SuspStiffnessSportETMSts, callback);
    }

    @Override
    public int getTCASE_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.TCASE_STAT);
    }

    @Override
    public boolean registerTCASE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TCASE_STAT, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTCASE_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTCASE_STATChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TCASE_STAT, callback);
    }

    @Override
    public int getTcase2WD_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Tcase2WD_Stat);
    }

    @Override
    public boolean registerTcase2WD_StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Tcase2WD_Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTcase2WD_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcase2WD_StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Tcase2WD_Stat, callback);
    }

    @Override
    public int getTcase4Lock() throws PropertyNotSupported {
        return getInt(CAEStatic.Tcase4Lock);
    }

    @Override
    public boolean registerTcase4LockChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Tcase4Lock, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTcase4LockChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcase4LockChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Tcase4Lock, callback);
    }

    @Override
    public int getTcaseAWD() throws PropertyNotSupported {
        return getInt(CAEStatic.TcaseAWD);
    }

    @Override
    public boolean registerTcaseAWDChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TcaseAWD, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTcaseAWDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTcaseAWDChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TcaseAWD, callback);
    }

    @Override
    public void setTCaseAWD_DrvMdRq(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.TCaseAWD_DrvMdRq, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetTCaseAWD_DrvMdRqFailed();
            }
        });
    }

    @Override
    public int getTerrainModeStat_ECM() throws PropertyNotSupported {
        return getInt(CAEStatic.TerrainModeStat_ECM);
    }

    @Override
    public boolean registerTerrainModeStat_ECMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TerrainModeStat_ECM, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTerrainModeStat_ECMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTerrainModeStat_ECMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TerrainModeStat_ECM, callback);
    }

    @Override
    public void setTimeAttack_Req(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.TimeAttack_Req, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetTimeAttack_ReqFailed();
            }
        });
    }

    @Override
    public int getTimeAttackSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TimeAttackSts);
    }

    @Override
    public boolean registerTimeAttackStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TimeAttackSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTimeAttackStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTimeAttackStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TimeAttackSts, callback);
    }

    @Override
    public int getTireFL() throws PropertyNotSupported {
        return getInt(CAEStatic.TireFL);
    }

    @Override
    public boolean registerTireFLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireFL, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireFLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTireFLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireFL, callback);
    }

    @Override
    public int getTireFL_240() throws PropertyNotSupported {
        return getInt(CAEStatic.TireFL_240);
    }

    @Override
    public boolean registerTireFL_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireFL_240, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireFL_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTireFL_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireFL_240, callback);
    }

    @Override
    public int getTireFR() throws PropertyNotSupported {
        return getInt(CAEStatic.TireFR);
    }

    @Override
    public boolean registerTireFRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireFR, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireFRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTireFRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireFR, callback);
    }

    @Override
    public int getTireFR_240() throws PropertyNotSupported {
        return getInt(CAEStatic.TireFR_240);
    }

    @Override
    public boolean registerTireFR_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireFR_240, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireFR_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTireFR_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireFR_240, callback);
    }

    @Override
    public int getTirePressFL() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TirePressFL);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTirePressFLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressFL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTirePressFLChange(Integer.MAX_VALUE);
                } else {
                    callback.onTirePressFLChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTirePressFLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressFL, callback);
    }

    @Override
    public float getTirePressFL_240() throws PropertyNotSupported {
        return getFloat(CAEStatic.TirePressFL_240);
    }

    @Override
    public boolean registerTirePressFL_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressFL_240, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onTirePressFL_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTirePressFL_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressFL_240, callback);
    }

    @Override
    public int getTirePressFR() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TirePressFR);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTirePressFRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressFR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTirePressFRChange(Integer.MAX_VALUE);
                } else {
                    callback.onTirePressFRChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTirePressFRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressFR, callback);
    }

    @Override
    public float getTirePressFR_240() throws PropertyNotSupported {
        return getFloat(CAEStatic.TirePressFR_240);
    }

    @Override
    public boolean registerTirePressFR_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressFR_240, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onTirePressFR_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTirePressFR_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressFR_240, callback);
    }

    @Override
    public int getTirePressRL() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TirePressRL);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTirePressRLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressRL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTirePressRLChange(Integer.MAX_VALUE);
                } else {
                    callback.onTirePressRLChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTirePressRLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressRL, callback);
    }

    @Override
    public float getTirePressRL_240() throws PropertyNotSupported {
        return getFloat(CAEStatic.TirePressRL_240);
    }

    @Override
    public boolean registerTirePressRL_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressRL_240, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onTirePressRL_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTirePressRL_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressRL_240, callback);
    }

    @Override
    public int getTirePressRR() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TirePressRR);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTirePressRRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressRR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTirePressRRChange(Integer.MAX_VALUE);
                } else {
                    callback.onTirePressRRChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTirePressRRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressRR, callback);
    }

    @Override
    public float getTirePressRR_240() throws PropertyNotSupported {
        return getFloat(CAEStatic.TirePressRR_240);
    }

    @Override
    public boolean registerTirePressRR_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressRR_240, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onTirePressRR_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTirePressRR_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressRR_240, callback);
    }

    @Override
    public int getTirePressSpr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TirePressSpr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTirePressSprChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TirePressSpr, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTirePressSprChange(Integer.MAX_VALUE);
                } else {
                    callback.onTirePressSprChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTirePressSprChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TirePressSpr, callback);
    }

    @Override
    public int getTireRL() throws PropertyNotSupported {
        return getInt(CAEStatic.TireRL);
    }

    @Override
    public boolean registerTireRLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireRL, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireRLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTireRLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireRL, callback);
    }

    @Override
    public int getTireRL_240() throws PropertyNotSupported {
        return getInt(CAEStatic.TireRL_240);
    }

    @Override
    public boolean registerTireRL_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireRL_240, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireRL_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTireRL_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireRL_240, callback);
    }

    @Override
    public int getTireRR() throws PropertyNotSupported {
        return getInt(CAEStatic.TireRR);
    }

    @Override
    public boolean registerTireRRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireRR, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireRRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTireRRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireRR, callback);
    }

    @Override
    public int getTireRR_240() throws PropertyNotSupported {
        return getInt(CAEStatic.TireRR_240);
    }

    @Override
    public boolean registerTireRR_240Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireRR_240, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireRR_240Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTireRR_240Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireRR_240, callback);
    }

    @Override
    public int getTireSpr() throws PropertyNotSupported {
        return getInt(CAEStatic.TireSpr);
    }

    @Override
    public boolean registerTireSprChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TireSpr, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTireSprChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTireSprChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TireSpr, callback);
    }

    @Override
    public int getTPMLearnHornChirp() throws PropertyNotSupported {
        return getInt(CAEStatic.TPMLearnHornChirp);
    }

    @Override
    public boolean registerTPMLearnHornChirpChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPMLearnHornChirp, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTPMLearnHornChirpChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPMLearnHornChirpChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPMLearnHornChirp, callback);
    }

    @Override
    public int getTrailerConnectedSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TrailerConnectedSts);
    }

    @Override
    public boolean registerTrailerConnectedStsChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrailerConnectedSts, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrailerConnectedStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailerConnectedStsChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrailerConnectedSts, callback);
    }

    @Override
    public int getTrailerNumber() throws PropertyNotSupported {
        return getInt(CAEStatic.TrailerNumber);
    }

    @Override
    public boolean registerTrailerNumberChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrailerNumber, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrailerNumberChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailerNumberChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrailerNumber, callback);
    }

    @Override
    public int getTrailerStyle() throws PropertyNotSupported {
        return getInt(CAEStatic.TrailerStyle);
    }

    @Override
    public boolean registerTrailerStyleChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrailerStyle, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrailerStyleChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailerStyleChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrailerStyle, callback);
    }

    @Override
    public int getTrailerTirePress1() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress1);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress1Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress1, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress1Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress1Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress1Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress1, callback);
    }

    @Override
    public int getTrailerTirePress10() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress10);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress10Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress10, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress10Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress10Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress10Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress10, callback);
    }

    @Override
    public int getTrailerTirePress11() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress11);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress11Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress11, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress11Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress11Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress11Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress11, callback);
    }

    @Override
    public int getTrailerTirePress12() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress12);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress12Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress12, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress12Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress12Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress12Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress12, callback);
    }

    @Override
    public int getTrailerTirePress2() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress2);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress2Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress2, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress2Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress2Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress2Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress2, callback);
    }

    @Override
    public int getTrailerTirePress3() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress3);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress3Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress3, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress3Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress3Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress3Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress3, callback);
    }

    @Override
    public int getTrailerTirePress4() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress4);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress4Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress4, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress4Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress4Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress4Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress4, callback);
    }

    @Override
    public int getTrailerTirePress5() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress5);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress5Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress5, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress5Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress5Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress5Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress5, callback);
    }

    @Override
    public int getTrailerTirePress6() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress6);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress6Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress6, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress6Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress6Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress6Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress6, callback);
    }

    @Override
    public int getTrailerTirePress7() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress7);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress7Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress7, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress7Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress7Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress7Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress7, callback);
    }

    @Override
    public int getTrailerTirePress8() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress8);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress8Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress8, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress8Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress8Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress8Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress8, callback);
    }

    @Override
    public int getTrailerTirePress9() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TrailerTirePress9);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTrailerTirePress9Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerTirePress9, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTrailerTirePress9Change(Integer.MAX_VALUE);
                } else {
                    callback.onTrailerTirePress9Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTrailerTirePress9Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerTirePress9, callback);
    }

    @Override
    public int getTransmissionType() throws PropertyNotSupported {
        return getInt(CAEStatic.TransmissionType);
    }

    @Override
    public boolean registerTransmissionTypeChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TransmissionType, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTransmissionTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTransmissionTypeChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TransmissionType, callback);
    }

    @Override
    public int getTrlrStyle_1() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlrStyle_1);
    }

    @Override
    public boolean registerTrlrStyle_1Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlrStyle_1, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlrStyle_1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrStyle_1Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlrStyle_1, callback);
    }

    @Override
    public int getTrlrStyle_2() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlrStyle_2);
    }

    @Override
    public boolean registerTrlrStyle_2Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlrStyle_2, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlrStyle_2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrStyle_2Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlrStyle_2, callback);
    }

    @Override
    public int getTrlrStyle_3() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlrStyle_3);
    }

    @Override
    public boolean registerTrlrStyle_3Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlrStyle_3, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlrStyle_3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrStyle_3Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlrStyle_3, callback);
    }

    @Override
    public int getTrlrStyle_4() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlrStyle_4);
    }

    @Override
    public boolean registerTrlrStyle_4Change(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlrStyle_4, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlrStyle_4Change(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlrStyle_4Change(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlrStyle_4, callback);
    }

    @Override
    public int getTrlTire10Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire10Stat);
    }

    @Override
    public boolean registerTrlTire10StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire10Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire10StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire10StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire10Stat, callback);
    }

    @Override
    public int getTrlTire11Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire11Stat);
    }

    @Override
    public boolean registerTrlTire11StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire11Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire11StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire11StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire11Stat, callback);
    }

    @Override
    public int getTrlTire12Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire12Stat);
    }

    @Override
    public boolean registerTrlTire12StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire12Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire12StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire12StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire12Stat, callback);
    }

    @Override
    public int getTrlTire1Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire1Stat);
    }

    @Override
    public boolean registerTrlTire1StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire1Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire1StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire1StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire1Stat, callback);
    }

    @Override
    public int getTrlTire2Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire2Stat);
    }

    @Override
    public boolean registerTrlTire2StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire2Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire2StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire2StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire2Stat, callback);
    }

    @Override
    public int getTrlTire3Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire3Stat);
    }

    @Override
    public boolean registerTrlTire3StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire3Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire3StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire3StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire3Stat, callback);
    }

    @Override
    public int getTrlTire4Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire4Stat);
    }

    @Override
    public boolean registerTrlTire4StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire4Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire4StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire4StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire4Stat, callback);
    }

    @Override
    public int getTrlTire5Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire5Stat);
    }

    @Override
    public boolean registerTrlTire5StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire5Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire5StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire5StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire5Stat, callback);
    }

    @Override
    public int getTrlTire6Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire6Stat);
    }

    @Override
    public boolean registerTrlTire6StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire6Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire6StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire6StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire6Stat, callback);
    }

    @Override
    public int getTrlTire7Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire7Stat);
    }

    @Override
    public boolean registerTrlTire7StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire7Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire7StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire7StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire7Stat, callback);
    }

    @Override
    public int getTrlTire8Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire8Stat);
    }

    @Override
    public boolean registerTrlTire8StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire8Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire8StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire8StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire8Stat, callback);
    }

    @Override
    public int getTrlTire9Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TrlTire9Stat);
    }

    @Override
    public boolean registerTrlTire9StatChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TrlTire9Stat, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTrlTire9StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTire9StatChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TrlTire9Stat, callback);
    }

    @Override
    public void setTrns_DrvMdReq(int value, FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Trns_DrvMdReq, value, new ManagerSetFailedCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleDriveStatusManagerCallback callback, int lid) {
                callback.onSetTrns_DrvMdReqFailed();
            }
        });
    }

    @Override
    public int getTYRE_PRESSURE_SYSTEM() throws PropertyNotSupported {
        return getInt(CAEStatic.TYRE_PRESSURE_SYSTEM);
    }

    @Override
    public boolean registerTYRE_PRESSURE_SYSTEMChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TYRE_PRESSURE_SYSTEM, new ManagerIntChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, int value) {
                callback.onTYRE_PRESSURE_SYSTEMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTYRE_PRESSURE_SYSTEMChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TYRE_PRESSURE_SYSTEM, callback);
    }

    @Override
    public int getUnderSteering() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.UnderSteering);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerUnderSteeringChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.UnderSteering, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onUnderSteeringChange(Integer.MAX_VALUE);
                } else {
                    callback.onUnderSteeringChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterUnderSteeringChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.UnderSteering, callback);
    }

    @Override
    public float getVehAccel_X() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehAccel_X);
    }

    @Override
    public boolean registerVehAccel_XChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehAccel_X, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehAccel_XChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehAccel_XChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehAccel_X, callback);
    }

    @Override
    public float getVehAccel_X_Offset() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehAccel_X_Offset);
    }

    @Override
    public boolean registerVehAccel_X_OffsetChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehAccel_X_Offset, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehAccel_X_OffsetChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehAccel_X_OffsetChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehAccel_X_Offset, callback);
    }

    @Override
    public float getVehAccel_Y() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehAccel_Y);
    }

    @Override
    public boolean registerVehAccel_YChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehAccel_Y, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehAccel_YChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehAccel_YChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehAccel_Y, callback);
    }

    @Override
    public float getVehAccel_Y_Offset() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehAccel_Y_Offset);
    }

    @Override
    public boolean registerVehAccel_Y_OffsetChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehAccel_Y_Offset, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehAccel_Y_OffsetChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehAccel_Y_OffsetChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehAccel_Y_Offset, callback);
    }

    @Override
    public float getVehPerfAccel_X() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccel_X);
    }

    @Override
    public boolean registerVehPerfAccel_XChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccel_X, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccel_XChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccel_XChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccel_X, callback);
    }

    @Override
    public float getVehPerfAccel_Y() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccel_Y);
    }

    @Override
    public boolean registerVehPerfAccel_YChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccel_Y, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccel_YChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccel_YChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccel_Y, callback);
    }

    @Override
    public float getVehPerfAccelPeak_X_Neg() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccelPeak_X_Neg);
    }

    @Override
    public boolean registerVehPerfAccelPeak_X_NegChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccelPeak_X_Neg, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccelPeak_X_NegChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccelPeak_X_NegChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccelPeak_X_Neg, callback);
    }

    @Override
    public float getVehPerfAccelPeak_X_Pos() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccelPeak_X_Pos);
    }

    @Override
    public boolean registerVehPerfAccelPeak_X_PosChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccelPeak_X_Pos, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccelPeak_X_PosChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccelPeak_X_PosChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccelPeak_X_Pos, callback);
    }

    @Override
    public float getVehPerfAccelPeak_Y_Neg() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccelPeak_Y_Neg);
    }

    @Override
    public boolean registerVehPerfAccelPeak_Y_NegChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccelPeak_Y_Neg, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccelPeak_Y_NegChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccelPeak_Y_NegChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccelPeak_Y_Neg, callback);
    }

    @Override
    public float getVehPerfAccelPeak_Y_Pos() throws PropertyNotSupported {
        return getFloat(CAEStatic.VehPerfAccelPeak_Y_Pos);
    }

    @Override
    public boolean registerVehPerfAccelPeak_Y_PosChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehPerfAccelPeak_Y_Pos, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onVehPerfAccelPeak_Y_PosChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVehPerfAccelPeak_Y_PosChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehPerfAccelPeak_Y_Pos, callback);
    }

    @Override
    public int getVehSpdDisp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VehSpdDisp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVehSpdDispChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VehSpdDisp, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVehSpdDispChange(Integer.MAX_VALUE);
                } else {
                    callback.onVehSpdDispChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVehSpdDispChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VehSpdDisp, callback);
    }

    @Override
    public int getWhlPlsCnt_FL() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WhlPlsCnt_FL);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWhlPlsCnt_FLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlPlsCnt_FL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWhlPlsCnt_FLChange(Integer.MAX_VALUE);
                } else {
                    callback.onWhlPlsCnt_FLChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWhlPlsCnt_FLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlPlsCnt_FL, callback);
    }

    @Override
    public int getWhlPlsCnt_FR() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WhlPlsCnt_FR);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWhlPlsCnt_FRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlPlsCnt_FR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWhlPlsCnt_FRChange(Integer.MAX_VALUE);
                } else {
                    callback.onWhlPlsCnt_FRChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWhlPlsCnt_FRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlPlsCnt_FR, callback);
    }

    @Override
    public int getWhlPlsCnt_RL() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WhlPlsCnt_RL);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWhlPlsCnt_RLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlPlsCnt_RL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWhlPlsCnt_RLChange(Integer.MAX_VALUE);
                } else {
                    callback.onWhlPlsCnt_RLChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWhlPlsCnt_RLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlPlsCnt_RL, callback);
    }

    @Override
    public int getWhlPlsCnt_RR() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WhlPlsCnt_RR);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWhlPlsCnt_RRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlPlsCnt_RR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWhlPlsCnt_RRChange(Integer.MAX_VALUE);
                } else {
                    callback.onWhlPlsCnt_RRChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWhlPlsCnt_RRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlPlsCnt_RR, callback);
    }

    @Override
    public float getWhlRPM_FL() throws PropertyNotSupported {
        return getFloat(CAEStatic.WhlRPM_FL);
    }

    @Override
    public boolean registerWhlRPM_FLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlRPM_FL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onWhlRPM_FLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWhlRPM_FLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlRPM_FL, callback);
    }

    @Override
    public float getWhlRPM_FR() throws PropertyNotSupported {
        return getFloat(CAEStatic.WhlRPM_FR);
    }

    @Override
    public boolean registerWhlRPM_FRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlRPM_FR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onWhlRPM_FRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWhlRPM_FRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlRPM_FR, callback);
    }

    @Override
    public float getWhlRPM_RL() throws PropertyNotSupported {
        return getFloat(CAEStatic.WhlRPM_RL);
    }

    @Override
    public boolean registerWhlRPM_RLChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlRPM_RL, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onWhlRPM_RLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWhlRPM_RLChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlRPM_RL, callback);
    }

    @Override
    public float getWhlRPM_RR() throws PropertyNotSupported {
        return getFloat(CAEStatic.WhlRPM_RR);
    }

    @Override
    public boolean registerWhlRPM_RRChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WhlRPM_RR, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onWhlRPM_RRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWhlRPM_RRChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WhlRPM_RR, callback);
    }

    @Override
    public float getYawRate() throws PropertyNotSupported {
        return getFloat(CAEStatic.YawRate);
    }

    @Override
    public boolean registerYawRateChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.YawRate, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                callback.onYawRateChange(value);
            }
        });
    }

    @Override
    public boolean unregisterYawRateChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.YawRate, callback);
    }

    @Override
    public int getZacceleration() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Zacceleration);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerZaccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Zacceleration, new ManagerFloatChangeCallback<FcaIVehicleDriveStatusManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleDriveStatusManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onZaccelerationChange(Integer.MAX_VALUE);
                } else {
                    callback.onZaccelerationChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterZaccelerationChange(FcaIVehicleDriveStatusManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Zacceleration, callback);
    }
}
