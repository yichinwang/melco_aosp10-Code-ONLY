/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IEVManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class EVManager extends Manager implements IEVManager {

    public EVManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getBatPwrUsage() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BatPwrUsage);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBatPwrUsageChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BatPwrUsage, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBatPwrUsageChange(Integer.MAX_VALUE);
                } else {
                    callback.onBatPwrUsageChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBatPwrUsageChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BatPwrUsage, callback);
    }

    @Override
    public int getBatPwrUsageDisp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BatPwrUsageDisp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBatPwrUsageDispChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BatPwrUsageDisp, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBatPwrUsageDispChange(Integer.MAX_VALUE);
                } else {
                    callback.onBatPwrUsageDispChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBatPwrUsageDispChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BatPwrUsageDisp, callback);
    }

    @Override
    public void setBatt_CabinPriority1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Batt_CabinPriority1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetBatt_CabinPriority1Failed();
            }
        });
    }

    @Override
    public int getBatt_CabinPriority1_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Batt_CabinPriority1_Sts);
    }

    @Override
    public boolean registerBatt_CabinPriority1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Batt_CabinPriority1_Sts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBatt_CabinPriority1_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatt_CabinPriority1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Batt_CabinPriority1_Sts, callback);
    }

    @Override
    public void setBatt_CabinPriority2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Batt_CabinPriority2, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetBatt_CabinPriority2Failed();
            }
        });
    }

    @Override
    public int getBatt_CabinPriority2_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Batt_CabinPriority2_Sts);
    }

    @Override
    public boolean registerBatt_CabinPriority2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Batt_CabinPriority2_Sts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBatt_CabinPriority2_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatt_CabinPriority2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Batt_CabinPriority2_Sts, callback);
    }

    @Override
    public void setBatt_CabinPriority3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Batt_CabinPriority3, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetBatt_CabinPriority3Failed();
            }
        });
    }

    @Override
    public int getBatt_CabinPriority3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Batt_CabinPriority3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBatt_CabinPriority3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Batt_CabinPriority3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBatt_CabinPriority3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onBatt_CabinPriority3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBatt_CabinPriority3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Batt_CabinPriority3_Sts, callback);
    }

    @Override
    public int getBattery_charge_stat() throws PropertyNotSupported {
        return getInt(CAEStatic.Battery_charge_stat);
    }

    @Override
    public boolean registerBattery_charge_statChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Battery_charge_stat, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBattery_charge_statChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBattery_charge_statChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Battery_charge_stat, callback);
    }

    @Override
    public int getBattery_Volt_2() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Battery_Volt_2);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBattery_Volt_2Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Battery_Volt_2, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBattery_Volt_2Change(Integer.MAX_VALUE);
                } else {
                    callback.onBattery_Volt_2Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBattery_Volt_2Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Battery_Volt_2, callback);
    }

    @Override
    public float getBatteryCurrentLevel() throws PropertyNotSupported {
        return getFloat(CAEStatic.BatteryCurrentLevel);
    }

    @Override
    public boolean registerBatteryCurrentLevelChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BatteryCurrentLevel, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onBatteryCurrentLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatteryCurrentLevelChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BatteryCurrentLevel, callback);
    }

    @Override
    public int getBatteryPowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BatteryPowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBatteryPowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BatteryPowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBatteryPowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onBatteryPowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBatteryPowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BatteryPowerUse_Display, callback);
    }

    @Override
    public int getBatteryPowerUse_DisplayV() throws PropertyNotSupported {
        return getInt(CAEStatic.BatteryPowerUse_DisplayV);
    }

    @Override
    public boolean registerBatteryPowerUse_DisplayVChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BatteryPowerUse_DisplayV, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBatteryPowerUse_DisplayVChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatteryPowerUse_DisplayVChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BatteryPowerUse_DisplayV, callback);
    }

    @Override
    public float getBatteryVoltageLevel() throws PropertyNotSupported {
        return getFloat(CAEStatic.BatteryVoltageLevel);
    }

    @Override
    public boolean registerBatteryVoltageLevelChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BatteryVoltageLevel, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onBatteryVoltageLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBatteryVoltageLevelChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BatteryVoltageLevel, callback);
    }

    @Override
    public int getBattPowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.BattPowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerBattPowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.BattPowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onBattPowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onBattPowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterBattPowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.BattPowerUse_Display, callback);
    }

    @Override
    public int getBPCMCellOverWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMCellOverWrn);
    }

    @Override
    public boolean registerBPCMCellOverWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMCellOverWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMCellOverWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMCellOverWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMCellOverWrn, callback);
    }

    @Override
    public int getBPCMCellUnderWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMCellUnderWrn);
    }

    @Override
    public boolean registerBPCMCellUnderWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMCellUnderWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMCellUnderWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMCellUnderWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMCellUnderWrn, callback);
    }

    @Override
    public int getBPCMHighSOCWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMHighSOCWrn);
    }

    @Override
    public boolean registerBPCMHighSOCWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMHighSOCWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMHighSOCWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMHighSOCWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMHighSOCWrn, callback);
    }

    @Override
    public int getBPCMInsulWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMInsulWrn);
    }

    @Override
    public boolean registerBPCMInsulWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMInsulWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMInsulWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMInsulWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMInsulWrn, callback);
    }

    @Override
    public int getBPCMMaxTempWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMMaxTempWrn);
    }

    @Override
    public boolean registerBPCMMaxTempWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMMaxTempWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMMaxTempWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMMaxTempWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMMaxTempWrn, callback);
    }

    @Override
    public int getBPCMOverChrgWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMOverChrgWrn);
    }

    @Override
    public boolean registerBPCMOverChrgWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMOverChrgWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMOverChrgWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMOverChrgWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMOverChrgWrn, callback);
    }

    @Override
    public int getBPCMOverVoltWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMOverVoltWrn);
    }

    @Override
    public boolean registerBPCMOverVoltWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMOverVoltWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMOverVoltWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMOverVoltWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMOverVoltWrn, callback);
    }

    @Override
    public int getBPCMSOCLowWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.BPCMSOCLowWrn);
    }

    @Override
    public boolean registerBPCMSOCLowWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.BPCMSOCLowWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onBPCMSOCLowWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBPCMSOCLowWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.BPCMSOCLowWrn, callback);
    }

    @Override
    public int getCabinPreCondReqStat() throws PropertyNotSupported {
        return getInt(CAEStatic.CabinPreCondReqStat);
    }

    @Override
    public boolean registerCabinPreCondReqStatChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CabinPreCondReqStat, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onCabinPreCondReqStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCabinPreCondReqStatChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CabinPreCondReqStat, callback);
    }

    @Override
    public void setChargeNow(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ChargeNow, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetChargeNowFailed();
            }
        });
    }

    @Override
    public void setChargeUntilFull1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ChargeUntilFull1, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetChargeUntilFull1Failed();
            }
        });
    }

    @Override
    public int getChargeUntilFull1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ChargeUntilFull1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerChargeUntilFull1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ChargeUntilFull1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onChargeUntilFull1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onChargeUntilFull1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterChargeUntilFull1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ChargeUntilFull1_Sts, callback);
    }

    @Override
    public void setChargeUntilFull2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ChargeUntilFull2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetChargeUntilFull2Failed();
            }
        });
    }

    @Override
    public int getChargeUntilFull2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ChargeUntilFull2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerChargeUntilFull2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ChargeUntilFull2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onChargeUntilFull2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onChargeUntilFull2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterChargeUntilFull2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ChargeUntilFull2_Sts, callback);
    }

    @Override
    public void setChargeUntilFull3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ChargeUntilFull3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetChargeUntilFull3Failed();
            }
        });
    }

    @Override
    public int getChargeUntilFull3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ChargeUntilFull3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerChargeUntilFull3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ChargeUntilFull3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onChargeUntilFull3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onChargeUntilFull3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterChargeUntilFull3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ChargeUntilFull3_Sts, callback);
    }

    @Override
    public int getChargingDestinationPwr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ChargingDestinationPwr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerChargingDestinationPwrChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ChargingDestinationPwr, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onChargingDestinationPwrChange(Integer.MAX_VALUE);
                } else {
                    callback.onChargingDestinationPwrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterChargingDestinationPwrChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ChargingDestinationPwr, callback);
    }

    @Override
    public int getChargingDestinationVoltage() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ChargingDestinationVoltage);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerChargingDestinationVoltageChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ChargingDestinationVoltage, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onChargingDestinationVoltageChange(Integer.MAX_VALUE);
                } else {
                    callback.onChargingDestinationVoltageChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterChargingDestinationVoltageChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ChargingDestinationVoltage, callback);
    }

    @Override
    public int getChargingLevel() throws PropertyNotSupported {
        return getInt(CAEStatic.ChargingLevel);
    }

    @Override
    public boolean registerChargingLevelChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ChargingLevel, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onChargingLevelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterChargingLevelChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ChargingLevel, callback);
    }

    @Override
    public int getChargingSysSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ChargingSysSts);
    }

    @Override
    public boolean registerChargingSysStsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ChargingSysSts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onChargingSysStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterChargingSysStsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ChargingSysSts, callback);
    }

    @Override
    public int getDC_EstChargeTime1() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.DC_EstChargeTime1);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDC_EstChargeTime1Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.DC_EstChargeTime1, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDC_EstChargeTime1Change(Integer.MAX_VALUE);
                } else {
                    callback.onDC_EstChargeTime1Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDC_EstChargeTime1Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.DC_EstChargeTime1, callback);
    }

    @Override
    public int getDC_EstChargeTime2() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.DC_EstChargeTime2);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDC_EstChargeTime2Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.DC_EstChargeTime2, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDC_EstChargeTime2Change(Integer.MAX_VALUE);
                } else {
                    callback.onDC_EstChargeTime2Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDC_EstChargeTime2Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.DC_EstChargeTime2, callback);
    }

    @Override
    public int getDC_PwrLev() throws PropertyNotSupported {
        return getInt(CAEStatic.DC_PwrLev);
    }

    @Override
    public boolean registerDC_PwrLevChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DC_PwrLev, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onDC_PwrLevChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDC_PwrLevChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DC_PwrLev, callback);
    }

    @Override
    public void setDC_PwrLev_Req(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.DC_PwrLev_Req, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetDC_PwrLev_ReqFailed();
            }
        });
    }

    @Override
    public int getDistanceToCharge() throws PropertyNotSupported {
        return getInt(CAEStatic.DistanceToCharge);
    }

    @Override
    public boolean registerDistanceToChargeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DistanceToCharge, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onDistanceToChargeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDistanceToChargeChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DistanceToCharge, callback);
    }

    @Override
    public void setDo_Not_Repeat1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Do_Not_Repeat1, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetDo_Not_Repeat1Failed();
            }
        });
    }

    @Override
    public int getDo_Not_Repeat1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Do_Not_Repeat1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDo_Not_Repeat1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Do_Not_Repeat1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDo_Not_Repeat1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onDo_Not_Repeat1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDo_Not_Repeat1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Do_Not_Repeat1_Sts, callback);
    }

    @Override
    public void setDo_Not_Repeat2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Do_Not_Repeat2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetDo_Not_Repeat2Failed();
            }
        });
    }

    @Override
    public int getDo_Not_Repeat2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Do_Not_Repeat2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDo_Not_Repeat2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Do_Not_Repeat2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDo_Not_Repeat2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onDo_Not_Repeat2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDo_Not_Repeat2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Do_Not_Repeat2_Sts, callback);
    }

    @Override
    public void setDo_Not_Repeat3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Do_Not_Repeat3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetDo_Not_Repeat3Failed();
            }
        });
    }

    @Override
    public int getDo_Not_Repeat3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Do_Not_Repeat3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerDo_Not_Repeat3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Do_Not_Repeat3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onDo_Not_Repeat3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onDo_Not_Repeat3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterDo_Not_Repeat3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Do_Not_Repeat3_Sts, callback);
    }

    @Override
    public int getECharge_SOC() throws PropertyNotSupported {
        return getInt(CAEStatic.ECharge_SOC);
    }

    @Override
    public boolean registerECharge_SOCChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ECharge_SOC, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onECharge_SOCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterECharge_SOCChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ECharge_SOC, callback);
    }

    @Override
    public void setEcharge_SOC_req(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Echarge_SOC_req, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEcharge_SOC_reqFailed();
            }
        });
    }

    @Override
    public int getElectric_Dist_Kilometers() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Electric_Dist_Kilometers);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerElectric_Dist_KilometersChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Electric_Dist_Kilometers, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onElectric_Dist_KilometersChange(Integer.MAX_VALUE);
                } else {
                    callback.onElectric_Dist_KilometersChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterElectric_Dist_KilometersChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Electric_Dist_Kilometers, callback);
    }

    @Override
    public int getElectric_Dist_Miles() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Electric_Dist_Miles);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerElectric_Dist_MilesChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Electric_Dist_Miles, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onElectric_Dist_MilesChange(Integer.MAX_VALUE);
                } else {
                    callback.onElectric_Dist_MilesChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterElectric_Dist_MilesChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Electric_Dist_Miles, callback);
    }

    @Override
    public void setEnable_Schedule1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Enable_Schedule1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnable_Schedule1Failed();
            }
        });
    }

    @Override
    public void setEnable_Schedule2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Enable_Schedule2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnable_Schedule2Failed();
            }
        });
    }

    @Override
    public void setEnable_Schedule3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Enable_Schedule3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnable_Schedule3Failed();
            }
        });
    }

    @Override
    public void setEnd_Time_Hr1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Hr1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Hr1Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Hr1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Hr1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Hr1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Hr1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Hr1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Hr1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Hr1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Hr1_Sts, callback);
    }

    @Override
    public void setEnd_Time_Hr2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Hr2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Hr2Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Hr2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Hr2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Hr2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Hr2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Hr2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Hr2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Hr2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Hr2_Sts, callback);
    }

    @Override
    public void setEnd_Time_Hr3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Hr3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Hr3Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Hr3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Hr3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Hr3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Hr3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Hr3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Hr3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Hr3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Hr3_Sts, callback);
    }

    @Override
    public void setEnd_Time_Min1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Min1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Min1Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Min1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Min1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Min1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Min1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Min1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Min1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Min1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Min1_Sts, callback);
    }

    @Override
    public void setEnd_Time_Min2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Min2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Min2Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Min2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Min2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Min2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Min2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Min2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Min2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Min2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Min2_Sts, callback);
    }

    @Override
    public void setEnd_Time_Min3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.End_Time_Min3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetEnd_Time_Min3Failed();
            }
        });
    }

    @Override
    public int getEnd_Time_Min3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.End_Time_Min3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnd_Time_Min3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.End_Time_Min3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnd_Time_Min3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnd_Time_Min3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnd_Time_Min3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.End_Time_Min3_Sts, callback);
    }

    @Override
    public int getEnginePowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EnginePowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEnginePowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EnginePowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEnginePowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onEnginePowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEnginePowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EnginePowerUse_Display, callback);
    }

    @Override
    public int getESave() throws PropertyNotSupported {
        return getInt(CAEStatic.ESave);
    }

    @Override
    public boolean registerESaveChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESave, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onESaveChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESaveChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESave, callback);
    }

    @Override
    public void setESaveReq(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ESaveReq, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetESaveReqFailed();
            }
        });
    }

    @Override
    public int getESS_ENG_ST_PHEV() throws PropertyNotSupported {
        return getInt(CAEStatic.ESS_ENG_ST_PHEV);
    }

    @Override
    public boolean registerESS_ENG_ST_PHEVChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESS_ENG_ST_PHEV, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onESS_ENG_ST_PHEVChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESS_ENG_ST_PHEVChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESS_ENG_ST_PHEV, callback);
    }

    @Override
    public float getEst_HVBatSOC_HCP() throws PropertyNotSupported {
        return getFloat(CAEStatic.Est_HVBatSOC_HCP);
    }

    @Override
    public boolean registerEst_HVBatSOC_HCPChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Est_HVBatSOC_HCP, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onEst_HVBatSOC_HCPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEst_HVBatSOC_HCPChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Est_HVBatSOC_HCP, callback);
    }

    @Override
    public float getEst_HVBatSOC_VDCM() throws PropertyNotSupported {
        return getFloat(CAEStatic.Est_HVBatSOC_VDCM);
    }

    @Override
    public boolean registerEst_HVBatSOC_VDCMChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Est_HVBatSOC_VDCM, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onEst_HVBatSOC_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEst_HVBatSOC_VDCMChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Est_HVBatSOC_VDCM, callback);
    }

    @Override
    public int getEst_Range() throws PropertyNotSupported {
        return getInt(CAEStatic.Est_Range);
    }

    @Override
    public boolean registerEst_RangeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Est_Range, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onEst_RangeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEst_RangeChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Est_Range, callback);
    }

    @Override
    public float getEst_Range_ChrgStopTime() throws PropertyNotSupported {
        return getFloat(CAEStatic.Est_Range_ChrgStopTime);
    }

    @Override
    public boolean registerEst_Range_ChrgStopTimeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Est_Range_ChrgStopTime, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onEst_Range_ChrgStopTimeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEst_Range_ChrgStopTimeChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Est_Range_ChrgStopTime, callback);
    }

    @Override
    public int getEst_Range_Long() throws PropertyNotSupported {
        return getInt(CAEStatic.Est_Range_Long);
    }

    @Override
    public boolean registerEst_Range_LongChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Est_Range_Long, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onEst_Range_LongChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEst_Range_LongChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Est_Range_Long, callback);
    }

    @Override
    public int getEstTimeofChrg_DC_Fast_100() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EstTimeofChrg_DC_Fast_100);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEstTimeofChrg_DC_Fast_100Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_100, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEstTimeofChrg_DC_Fast_100Change(Integer.MAX_VALUE);
                } else {
                    callback.onEstTimeofChrg_DC_Fast_100Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEstTimeofChrg_DC_Fast_100Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_100, callback);
    }

    @Override
    public int getEstTimeofChrg_DC_Fast_80() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EstTimeofChrg_DC_Fast_80);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEstTimeofChrg_DC_Fast_80Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_80, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEstTimeofChrg_DC_Fast_80Change(Integer.MAX_VALUE);
                } else {
                    callback.onEstTimeofChrg_DC_Fast_80Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEstTimeofChrg_DC_Fast_80Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_80, callback);
    }

    @Override
    public int getEstTimeofChrg_Lv1() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EstTimeofChrg_Lv1);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEstTimeofChrg_Lv1Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EstTimeofChrg_Lv1, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEstTimeofChrg_Lv1Change(Integer.MAX_VALUE);
                } else {
                    callback.onEstTimeofChrg_Lv1Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEstTimeofChrg_Lv1Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EstTimeofChrg_Lv1, callback);
    }

    @Override
    public int getEstTimeofChrg_Lv2() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.EstTimeofChrg_Lv2);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEstTimeofChrg_Lv2Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.EstTimeofChrg_Lv2, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEstTimeofChrg_Lv2Change(Integer.MAX_VALUE);
                } else {
                    callback.onEstTimeofChrg_Lv2Change((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEstTimeofChrg_Lv2Change(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.EstTimeofChrg_Lv2, callback);
    }

    @Override
    public int getGas_Range() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Gas_Range);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerGas_RangeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Gas_Range, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onGas_RangeChange(Integer.MAX_VALUE);
                } else {
                    callback.onGas_RangeChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterGas_RangeChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Gas_Range, callback);
    }

    @Override
    public int getHEV_EVT_MD() throws PropertyNotSupported {
        return getInt(CAEStatic.HEV_EVT_MD);
    }

    @Override
    public boolean registerHEV_EVT_MDChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HEV_EVT_MD, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHEV_EVT_MDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHEV_EVT_MDChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HEV_EVT_MD, callback);
    }

    @Override
    public int getHV_Battery_Capacity() throws PropertyNotSupported {
        return getInt(CAEStatic.HV_Battery_Capacity);
    }

    @Override
    public boolean registerHV_Battery_CapacityChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HV_Battery_Capacity, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHV_Battery_CapacityChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHV_Battery_CapacityChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HV_Battery_Capacity, callback);
    }

    @Override
    public int getHVACPwrUsageDisp() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HVACPwrUsageDisp);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHVACPwrUsageDispChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVACPwrUsageDisp, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHVACPwrUsageDispChange(Integer.MAX_VALUE);
                } else {
                    callback.onHVACPwrUsageDispChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHVACPwrUsageDispChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVACPwrUsageDisp, callback);
    }

    @Override
    public int getHVBat_CoolantLvlLo() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBat_CoolantLvlLo);
    }

    @Override
    public boolean registerHVBat_CoolantLvlLoChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBat_CoolantLvlLo, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBat_CoolantLvlLoChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBat_CoolantLvlLoChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBat_CoolantLvlLo, callback);
    }

    @Override
    public float getHVBatCellVltMax() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatCellVltMax);
    }

    @Override
    public boolean registerHVBatCellVltMaxChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatCellVltMax, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatCellVltMaxChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatCellVltMaxChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatCellVltMax, callback);
    }

    @Override
    public float getHVBatCellVltMin() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatCellVltMin);
    }

    @Override
    public boolean registerHVBatCellVltMinChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatCellVltMin, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatCellVltMinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatCellVltMinChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatCellVltMin, callback);
    }

    @Override
    public int getHVBatCntctrStat() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBatCntctrStat);
    }

    @Override
    public boolean registerHVBatCntctrStatChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBatCntctrStat, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBatCntctrStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatCntctrStatChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBatCntctrStat, callback);
    }

    @Override
    public float getHVBatCrnt() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatCrnt);
    }

    @Override
    public boolean registerHVBatCrntChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatCrnt, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatCrntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatCrntChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatCrnt, callback);
    }

    @Override
    public int getHVBatIsolStat() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBatIsolStat);
    }

    @Override
    public boolean registerHVBatIsolStatChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBatIsolStat, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBatIsolStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatIsolStatChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBatIsolStat, callback);
    }

    @Override
    public int getHVBatMod_NumMaxVlt() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBatMod_NumMaxVlt);
    }

    @Override
    public boolean registerHVBatMod_NumMaxVltChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBatMod_NumMaxVlt, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBatMod_NumMaxVltChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatMod_NumMaxVltChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBatMod_NumMaxVlt, callback);
    }

    @Override
    public int getHVBatMod_NumMinVlt() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBatMod_NumMinVlt);
    }

    @Override
    public boolean registerHVBatMod_NumMinVltChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBatMod_NumMinVlt, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBatMod_NumMinVltChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatMod_NumMinVltChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBatMod_NumMinVlt, callback);
    }

    @Override
    public int getHVBatPk_CellNumMaxVlt() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HVBatPk_CellNumMaxVlt);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHVBatPk_CellNumMaxVltChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatPk_CellNumMaxVlt, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHVBatPk_CellNumMaxVltChange(Integer.MAX_VALUE);
                } else {
                    callback.onHVBatPk_CellNumMaxVltChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHVBatPk_CellNumMaxVltChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatPk_CellNumMaxVlt, callback);
    }

    @Override
    public int getHVBatPk_CellNumMinVlt() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HVBatPk_CellNumMinVlt);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHVBatPk_CellNumMinVltChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatPk_CellNumMinVlt, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHVBatPk_CellNumMinVltChange(Integer.MAX_VALUE);
                } else {
                    callback.onHVBatPk_CellNumMinVltChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHVBatPk_CellNumMinVltChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatPk_CellNumMinVlt, callback);
    }

    @Override
    public float getHVBatSOC_HCP() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatSOC_HCP);
    }

    @Override
    public boolean registerHVBatSOC_HCPChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatSOC_HCP, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatSOC_HCPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatSOC_HCPChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatSOC_HCP, callback);
    }

    @Override
    public int getHVBatSOCV_HCP() throws PropertyNotSupported {
        return getInt(CAEStatic.HVBatSOCV_HCP);
    }

    @Override
    public boolean registerHVBatSOCV_HCPChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVBatSOCV_HCP, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVBatSOCV_HCPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatSOCV_HCPChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVBatSOCV_HCP, callback);
    }

    @Override
    public float getHVBatSOH() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatSOH);
    }

    @Override
    public boolean registerHVBatSOHChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatSOH, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatSOHChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatSOHChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatSOH, callback);
    }

    @Override
    public int getHVBatteryTempForDisplay() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.HVBatteryTempForDisplay);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHVBatteryTempForDisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatteryTempForDisplay, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHVBatteryTempForDisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onHVBatteryTempForDisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHVBatteryTempForDisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatteryTempForDisplay, callback);
    }

    @Override
    public float getHVBatVlt() throws PropertyNotSupported {
        return getFloat(CAEStatic.HVBatVlt);
    }

    @Override
    public boolean registerHVBatVltChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.HVBatVlt, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                callback.onHVBatVltChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVBatVltChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.HVBatVlt, callback);
    }

    @Override
    public int getHVILWrn() throws PropertyNotSupported {
        return getInt(CAEStatic.HVILWrn);
    }

    @Override
    public boolean registerHVILWrnChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVILWrn, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onHVILWrnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVILWrnChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVILWrn, callback);
    }

    @Override
    public int getHybrid_Dist_Kilometers() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Hybrid_Dist_Kilometers);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHybrid_Dist_KilometersChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Hybrid_Dist_Kilometers, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHybrid_Dist_KilometersChange(Integer.MAX_VALUE);
                } else {
                    callback.onHybrid_Dist_KilometersChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHybrid_Dist_KilometersChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Hybrid_Dist_Kilometers, callback);
    }

    @Override
    public int getHybrid_Dist_Miles() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Hybrid_Dist_Miles);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerHybrid_Dist_MilesChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Hybrid_Dist_Miles, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onHybrid_Dist_MilesChange(Integer.MAX_VALUE);
                } else {
                    callback.onHybrid_Dist_MilesChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterHybrid_Dist_MilesChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Hybrid_Dist_Miles, callback);
    }

    @Override
    public int getMCPA_MotorTempForDisplay() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.MCPA_MotorTempForDisplay);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMCPA_MotorTempForDisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MCPA_MotorTempForDisplay, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMCPA_MotorTempForDisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMCPA_MotorTempForDisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMCPA_MotorTempForDisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MCPA_MotorTempForDisplay, callback);
    }

    @Override
    public int getMCPB_MotorTempForDisplay() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.MCPB_MotorTempForDisplay);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMCPB_MotorTempForDisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MCPB_MotorTempForDisplay, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMCPB_MotorTempForDisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMCPB_MotorTempForDisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMCPB_MotorTempForDisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MCPB_MotorTempForDisplay, callback);
    }

    @Override
    public int getMCPC_MotorTempForDisplay() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.MCPC_MotorTempForDisplay);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMCPC_MotorTempForDisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MCPC_MotorTempForDisplay, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMCPC_MotorTempForDisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMCPC_MotorTempForDisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMCPC_MotorTempForDisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MCPC_MotorTempForDisplay, callback);
    }

    @Override
    public int getMotor1PowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Motor1PowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMotor1PowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Motor1PowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMotor1PowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMotor1PowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMotor1PowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Motor1PowerUse_Display, callback);
    }

    @Override
    public int getMotor2PowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Motor2PowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMotor2PowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Motor2PowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMotor2PowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMotor2PowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMotor2PowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Motor2PowerUse_Display, callback);
    }

    @Override
    public int getMotor3PowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Motor3PowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMotor3PowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Motor3PowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMotor3PowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMotor3PowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMotor3PowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Motor3PowerUse_Display, callback);
    }

    @Override
    public int getMotorsPowerUse_Display() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.MotorsPowerUse_Display);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerMotorsPowerUse_DisplayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MotorsPowerUse_Display, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onMotorsPowerUse_DisplayChange(Integer.MAX_VALUE);
                } else {
                    callback.onMotorsPowerUse_DisplayChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterMotorsPowerUse_DisplayChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MotorsPowerUse_Display, callback);
    }

    @Override
    public int getNext_Charge_End_Time_Hr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Next_Charge_End_Time_Hr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerNext_Charge_End_Time_HrChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Next_Charge_End_Time_Hr, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onNext_Charge_End_Time_HrChange(Integer.MAX_VALUE);
                } else {
                    callback.onNext_Charge_End_Time_HrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_End_Time_HrChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Next_Charge_End_Time_Hr, callback);
    }

    @Override
    public int getNext_Charge_End_Time_Min() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Next_Charge_End_Time_Min);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerNext_Charge_End_Time_MinChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Next_Charge_End_Time_Min, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onNext_Charge_End_Time_MinChange(Integer.MAX_VALUE);
                } else {
                    callback.onNext_Charge_End_Time_MinChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_End_Time_MinChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Next_Charge_End_Time_Min, callback);
    }

    @Override
    public int getNext_Charge_EndDay() throws PropertyNotSupported {
        return getInt(CAEStatic.Next_Charge_EndDay);
    }

    @Override
    public boolean registerNext_Charge_EndDayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Next_Charge_EndDay, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onNext_Charge_EndDayChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_EndDayChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Next_Charge_EndDay, callback);
    }

    @Override
    public int getNext_Charge_Start_Time_Hr() throws PropertyNotSupported {
        return getInt(CAEStatic.Next_Charge_Start_Time_Hr);
    }

    @Override
    public boolean registerNext_Charge_Start_Time_HrChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Next_Charge_Start_Time_Hr, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onNext_Charge_Start_Time_HrChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_Start_Time_HrChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Next_Charge_Start_Time_Hr, callback);
    }

    @Override
    public int getNext_Charge_Start_Time_Min() throws PropertyNotSupported {
        return getInt(CAEStatic.Next_Charge_Start_Time_Min);
    }

    @Override
    public boolean registerNext_Charge_Start_Time_MinChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Next_Charge_Start_Time_Min, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onNext_Charge_Start_Time_MinChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_Start_Time_MinChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Next_Charge_Start_Time_Min, callback);
    }

    @Override
    public int getNext_Charge_StartDay() throws PropertyNotSupported {
        return getInt(CAEStatic.Next_Charge_StartDay);
    }

    @Override
    public boolean registerNext_Charge_StartDayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Next_Charge_StartDay, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onNext_Charge_StartDayChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_Charge_StartDayChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Next_Charge_StartDay, callback);
    }

    @Override
    public int getNext_Climate_Day() throws PropertyNotSupported {
        return getInt(CAEStatic.Next_Climate_Day);
    }

    @Override
    public boolean registerNext_Climate_DayChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Next_Climate_Day, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onNext_Climate_DayChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_Climate_DayChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Next_Climate_Day, callback);
    }

    @Override
    public int getNext_Climate_Time_Hr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Next_Climate_Time_Hr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerNext_Climate_Time_HrChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Next_Climate_Time_Hr, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onNext_Climate_Time_HrChange(Integer.MAX_VALUE);
                } else {
                    callback.onNext_Climate_Time_HrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterNext_Climate_Time_HrChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Next_Climate_Time_Hr, callback);
    }

    @Override
    public int getNext_Climate_Time_Min() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Next_Climate_Time_Min);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerNext_Climate_Time_MinChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Next_Climate_Time_Min, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onNext_Climate_Time_MinChange(Integer.MAX_VALUE);
                } else {
                    callback.onNext_Climate_Time_MinChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterNext_Climate_Time_MinChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Next_Climate_Time_Min, callback);
    }

    @Override
    public int getPrplsnSysAtv() throws PropertyNotSupported {
        return getInt(CAEStatic.PrplsnSysAtv);
    }

    @Override
    public boolean registerPrplsnSysAtvChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PrplsnSysAtv, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onPrplsnSysAtvChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPrplsnSysAtvChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PrplsnSysAtv, callback);
    }

    @Override
    public int getSchedule_Confirmed1() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Confirmed1);
    }

    @Override
    public boolean registerSchedule_Confirmed1Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Confirmed1, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Confirmed1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Confirmed1Change(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Confirmed1, callback);
    }

    @Override
    public int getSchedule_Confirmed2() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Confirmed2);
    }

    @Override
    public boolean registerSchedule_Confirmed2Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Confirmed2, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Confirmed2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Confirmed2Change(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Confirmed2, callback);
    }

    @Override
    public int getSchedule_Confirmed3() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Confirmed3);
    }

    @Override
    public boolean registerSchedule_Confirmed3Change(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Confirmed3, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Confirmed3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Confirmed3Change(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Confirmed3, callback);
    }

    @Override
    public void setSchedule_Day1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Schedule_Day1, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Day1Failed();
            }
        });
    }

    @Override
    public int getSchedule_Day1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Schedule_Day1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSchedule_Day1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Schedule_Day1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSchedule_Day1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onSchedule_Day1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Day1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Schedule_Day1_Sts, callback);
    }

    @Override
    public void setSchedule_Day2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Schedule_Day2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Day2Failed();
            }
        });
    }

    @Override
    public int getSchedule_Day2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Schedule_Day2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSchedule_Day2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Schedule_Day2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSchedule_Day2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onSchedule_Day2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Day2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Schedule_Day2_Sts, callback);
    }

    @Override
    public void setSchedule_Day3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Schedule_Day3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Day3Failed();
            }
        });
    }

    @Override
    public int getSchedule_Day3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Schedule_Day3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSchedule_Day3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Schedule_Day3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSchedule_Day3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onSchedule_Day3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Day3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Schedule_Day3_Sts, callback);
    }

    @Override
    public void setSchedule_Type1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Schedule_Type1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Type1Failed();
            }
        });
    }

    @Override
    public int getSchedule_Type1_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Type1_Sts);
    }

    @Override
    public boolean registerSchedule_Type1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Type1_Sts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Type1_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Type1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Type1_Sts, callback);
    }

    @Override
    public void setSchedule_Type2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Schedule_Type2, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Type2Failed();
            }
        });
    }

    @Override
    public int getSchedule_Type2_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Type2_Sts);
    }

    @Override
    public boolean registerSchedule_Type2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Type2_Sts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Type2_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Type2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Type2_Sts, callback);
    }

    @Override
    public void setSchedule_Type3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Schedule_Type3, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSchedule_Type3Failed();
            }
        });
    }

    @Override
    public int getSchedule_Type3_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Schedule_Type3_Sts);
    }

    @Override
    public boolean registerSchedule_Type3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Schedule_Type3_Sts, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSchedule_Type3_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSchedule_Type3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Schedule_Type3_Sts, callback);
    }

    @Override
    public int getSOC_Max_Lev() throws PropertyNotSupported {
        return getInt(CAEStatic.SOC_Max_Lev);
    }

    @Override
    public boolean registerSOC_Max_LevChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SOC_Max_Lev, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onSOC_Max_LevChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSOC_Max_LevChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SOC_Max_Lev, callback);
    }

    @Override
    public void setSOC_Max_Lev_Req(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.SOC_Max_Lev_Req, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSOC_Max_Lev_ReqFailed();
            }
        });
    }

    @Override
    public void setStart_Time_Hr1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Start_Time_Hr1, value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Hr1Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Hr1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Hr1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Hr1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Hr1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Hr1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Hr1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Hr1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Hr1_Sts, callback);
    }

    @Override
    public void setStart_Time_Hr2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_Time_Hr2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Hr2Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Hr2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Hr2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Hr2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Hr2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Hr2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Hr2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Hr2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Hr2_Sts, callback);
    }

    @Override
    public void setStart_Time_Hr3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_Time_Hr3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Hr3Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Hr3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Hr3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Hr3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Hr3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Hr3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Hr3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Hr3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Hr3_Sts, callback);
    }

    @Override
    public void setStart_Time_Min1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_Time_Min1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Min1Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Min1_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Min1_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Min1_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Min1_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Min1_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Min1_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Min1_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Min1_Sts, callback);
    }

    @Override
    public void setStart_Time_Min2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_Time_Min2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Min2Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Min2_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Min2_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Min2_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Min2_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Min2_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Min2_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Min2_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Min2_Sts, callback);
    }

    @Override
    public void setStart_Time_Min3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Start_Time_Min3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetStart_Time_Min3Failed();
            }
        });
    }

    @Override
    public int getStart_Time_Min3_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Start_Time_Min3_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerStart_Time_Min3_StsChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Start_Time_Min3_Sts, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onStart_Time_Min3_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onStart_Time_Min3_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterStart_Time_Min3_StsChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Start_Time_Min3_Sts, callback);
    }

    @Override
    public void setSubmit_Schedule1(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Submit_Schedule1, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSubmit_Schedule1Failed();
            }
        });
    }

    @Override
    public void setSubmit_Schedule2(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Submit_Schedule2, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSubmit_Schedule2Failed();
            }
        });
    }

    @Override
    public void setSubmit_Schedule3(int value, FcaIEVManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Submit_Schedule3, (float)value, new ManagerSetFailedCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIEVManagerCallback callback, int lid) {
                callback.onSetSubmit_Schedule3Failed();
            }
        });
    }

    @Override
    public int getTimeToCharge() throws PropertyNotSupported {
        return getInt(CAEStatic.TimeToCharge);
    }

    @Override
    public boolean registerTimeToChargeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TimeToCharge, new ManagerIntChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIEVManagerCallback callback, int lid, int value) {
                callback.onTimeToChargeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTimeToChargeChange(FcaIEVManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TimeToCharge, callback);
    }

    @Override
    public int getTotal_Range() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Total_Range);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTotal_RangeChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Total_Range, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTotal_RangeChange(Integer.MAX_VALUE);
                } else {
                    callback.onTotal_RangeChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTotal_RangeChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Total_Range, callback);
    }

    @Override
    public int getTravelDistance() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.TravelDistance);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerTravelDistanceChange(FcaIEVManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TravelDistance, new ManagerFloatChangeCallback<FcaIEVManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onTravelDistanceChange(Integer.MAX_VALUE);
                } else {
                    callback.onTravelDistanceChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterTravelDistanceChange(FcaIEVManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TravelDistance, callback);
    }
}
