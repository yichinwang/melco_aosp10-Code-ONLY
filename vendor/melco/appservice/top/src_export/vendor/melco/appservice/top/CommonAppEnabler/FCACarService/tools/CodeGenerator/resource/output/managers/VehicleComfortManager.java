/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleComfortManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleComfortManager extends Manager implements IVehicleComfortManager {

    public VehicleComfortManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public void setAllowClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.AllowClimateSchd1, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetAllowClimateSchd1Failed();
            }
        });
    }

    @Override
    public int getAllowClimateSchd1_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.AllowClimateSchd1_Sts);
    }

    @Override
    public boolean registerAllowClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AllowClimateSchd1_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onAllowClimateSchd1_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAllowClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AllowClimateSchd1_Sts, callback);
    }

    @Override
    public void setAllowClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.AllowClimateSchd2, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetAllowClimateSchd2Failed();
            }
        });
    }

    @Override
    public int getAllowClimateSchd2_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.AllowClimateSchd2_Sts);
    }

    @Override
    public boolean registerAllowClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.AllowClimateSchd2_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onAllowClimateSchd2_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAllowClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.AllowClimateSchd2_Sts, callback);
    }

    @Override
    public float getAMB_TEMP_AVG() throws PropertyNotSupported {
        return getFloat(CAEStatic.AMB_TEMP_AVG);
    }

    @Override
    public boolean registerAMB_TEMP_AVGChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AMB_TEMP_AVG, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                callback.onAMB_TEMP_AVGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAMB_TEMP_AVGChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AMB_TEMP_AVG, callback);
    }

    @Override
    public int getAMB_TEMP_AVG_F() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.AMB_TEMP_AVG_F);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerAMB_TEMP_AVG_FChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AMB_TEMP_AVG_F, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onAMB_TEMP_AVG_FChange(Integer.MAX_VALUE);
                } else {
                    callback.onAMB_TEMP_AVG_FChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAMB_TEMP_AVG_FChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AMB_TEMP_AVG_F, callback);
    }

    @Override
    public float getAverageTempC() throws PropertyNotSupported {
        return getFloat(CAEStatic.AverageTempC);
    }

    @Override
    public boolean registerAverageTempCChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AverageTempC, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                callback.onAverageTempCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAverageTempCChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AverageTempC, callback);
    }

    @Override
    public int getAverageTempF() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.AverageTempF);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerAverageTempFChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.AverageTempF, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onAverageTempFChange(Integer.MAX_VALUE);
                } else {
                    callback.onAverageTempFChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterAverageTempFChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.AverageTempF, callback);
    }

    @Override
    public void setClimate_Cabin_Temp1(float value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Climate_Cabin_Temp1, (float)value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimate_Cabin_Temp1Failed();
            }
        });
    }

    @Override
    public float getClimate_Cabin_Temp1_Sts() throws PropertyNotSupported {
        return getFloat(CAEStatic.Climate_Cabin_Temp1_Sts);
    }

    @Override
    public boolean registerClimate_Cabin_Temp1_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Climate_Cabin_Temp1_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                callback.onClimate_Cabin_Temp1_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterClimate_Cabin_Temp1_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Climate_Cabin_Temp1_Sts, callback);
    }

    @Override
    public void setClimate_Cabin_Temp2(float value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Climate_Cabin_Temp2, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimate_Cabin_Temp2Failed();
            }
        });
    }

    @Override
    public float getClimate_Cabin_Temp2_Sts() throws PropertyNotSupported {
        return getFloat(CAEStatic.Climate_Cabin_Temp2_Sts);
    }

    @Override
    public boolean registerClimate_Cabin_Temp2_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Climate_Cabin_Temp2_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                callback.onClimate_Cabin_Temp2_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterClimate_Cabin_Temp2_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Climate_Cabin_Temp2_Sts, callback);
    }

    @Override
    public void setClimateSchd1_Day(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ClimateSchd1_Day, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd1_DayFailed();
            }
        });
    }

    @Override
    public int getClimateSchd1_Day_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.ClimateSchd1_Day_Sts);
    }

    @Override
    public boolean registerClimateSchd1_Day_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ClimateSchd1_Day_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onClimateSchd1_Day_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd1_Day_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ClimateSchd1_Day_Sts, callback);
    }

    @Override
    public void setClimateSchd1_Departure_Hr(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ClimateSchd1_Departure_Hr, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd1_Departure_HrFailed();
            }
        });
    }

    @Override
    public int getClimateSchd1_Departure_Hr_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ClimateSchd1_Departure_Hr_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerClimateSchd1_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ClimateSchd1_Departure_Hr_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onClimateSchd1_Departure_Hr_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onClimateSchd1_Departure_Hr_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd1_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ClimateSchd1_Departure_Hr_Sts, callback);
    }

    @Override
    public void setClimateSchd1_Departure_Min(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ClimateSchd1_Departure_Min, (float)value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd1_Departure_MinFailed();
            }
        });
    }

    @Override
    public int getClimateSchd1_Departure_Min_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ClimateSchd1_Departure_Min_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerClimateSchd1_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ClimateSchd1_Departure_Min_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onClimateSchd1_Departure_Min_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onClimateSchd1_Departure_Min_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd1_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ClimateSchd1_Departure_Min_Sts, callback);
    }

    @Override
    public void setClimateSchd2_Day(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ClimateSchd2_Day, (float)value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd2_DayFailed();
            }
        });
    }

    @Override
    public int getClimateSchd2_Day_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.ClimateSchd2_Day_Sts);
    }

    @Override
    public boolean registerClimateSchd2_Day_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ClimateSchd2_Day_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onClimateSchd2_Day_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd2_Day_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ClimateSchd2_Day_Sts, callback);
    }

    @Override
    public void setClimateSchd2_Departure_Hr(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ClimateSchd2_Departure_Hr, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd2_Departure_HrFailed();
            }
        });
    }

    @Override
    public int getClimateSchd2_Departure_Hr_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ClimateSchd2_Departure_Hr_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerClimateSchd2_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ClimateSchd2_Departure_Hr_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onClimateSchd2_Departure_Hr_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onClimateSchd2_Departure_Hr_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd2_Departure_Hr_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ClimateSchd2_Departure_Hr_Sts, callback);
    }

    @Override
    public void setClimateSchd2_Departure_Min(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.ClimateSchd2_Departure_Min, (float)value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetClimateSchd2_Departure_MinFailed();
            }
        });
    }

    @Override
    public int getClimateSchd2_Departure_Min_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.ClimateSchd2_Departure_Min_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerClimateSchd2_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ClimateSchd2_Departure_Min_Sts, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onClimateSchd2_Departure_Min_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onClimateSchd2_Departure_Min_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterClimateSchd2_Departure_Min_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ClimateSchd2_Departure_Min_Sts, callback);
    }

    @Override
    public void setEnable_ClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Enable_ClimateSchd1, (float)value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetEnable_ClimateSchd1Failed();
            }
        });
    }

    @Override
    public int getEnable_ClimateSchd1_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Enable_ClimateSchd1_Sts);
    }

    @Override
    public boolean registerEnable_ClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Enable_ClimateSchd1_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onEnable_ClimateSchd1_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEnable_ClimateSchd1_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Enable_ClimateSchd1_Sts, callback);
    }

    @Override
    public void setEnable_ClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Enable_ClimateSchd2, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetEnable_ClimateSchd2Failed();
            }
        });
    }

    @Override
    public int getEnable_ClimateSchd2_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.Enable_ClimateSchd2_Sts);
    }

    @Override
    public boolean registerEnable_ClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Enable_ClimateSchd2_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onEnable_ClimateSchd2_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEnable_ClimateSchd2_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Enable_ClimateSchd2_Sts, callback);
    }

    @Override
    public int getFT_DRV_ATC_TEMP_MAS() throws PropertyNotSupported {
        return getInt(CAEStatic.FT_DRV_ATC_TEMP_MAS);
    }

    @Override
    public boolean registerFT_DRV_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FT_DRV_ATC_TEMP_MAS, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onFT_DRV_ATC_TEMP_MASChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFT_DRV_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FT_DRV_ATC_TEMP_MAS, callback);
    }

    @Override
    public int getFT_PSG_ATC_TEMP_MAS() throws PropertyNotSupported {
        return getInt(CAEStatic.FT_PSG_ATC_TEMP_MAS);
    }

    @Override
    public boolean registerFT_PSG_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FT_PSG_ATC_TEMP_MAS, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onFT_PSG_ATC_TEMP_MASChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFT_PSG_ATC_TEMP_MASChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FT_PSG_ATC_TEMP_MAS, callback);
    }

    @Override
    public int getHVAC_ECO_Mode_Sel() throws PropertyNotSupported {
        return getInt(CAEStatic.HVAC_ECO_Mode_Sel);
    }

    @Override
    public boolean registerHVAC_ECO_Mode_SelChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HVAC_ECO_Mode_Sel, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onHVAC_ECO_Mode_SelChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHVAC_ECO_Mode_SelChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HVAC_ECO_Mode_Sel, callback);
    }

    @Override
    public void setHVAC_ECO_Mode_Sel_Req(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.HVAC_ECO_Mode_Sel_Req, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetHVAC_ECO_Mode_Sel_ReqFailed();
            }
        });
    }

    @Override
    public void setKeepHotCold(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.KeepHotCold, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetKeepHotColdFailed();
            }
        });
    }

    @Override
    public void setKeepHotCold_Req(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.KeepHotCold_Req, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetKeepHotCold_ReqFailed();
            }
        });
    }

    @Override
    public int getKeepHotCold_Sts() throws PropertyNotSupported {
        return getInt(CAEStatic.KeepHotCold_Sts);
    }

    @Override
    public boolean registerKeepHotCold_StsChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.KeepHotCold_Sts, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onKeepHotCold_StsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterKeepHotCold_StsChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.KeepHotCold_Sts, callback);
    }

    @Override
    public int getKeepHotCold_VDCM() throws PropertyNotSupported {
        return getInt(CAEStatic.KeepHotCold_VDCM);
    }

    @Override
    public boolean registerKeepHotCold_VDCMChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.KeepHotCold_VDCM, new ManagerIntChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleComfortManagerCallback callback, int lid, int value) {
                callback.onKeepHotCold_VDCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterKeepHotCold_VDCMChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterIntChange(CAEStatic.KeepHotCold_VDCM, callback);
    }

    @Override
    public float getNext_SchCabin_Temp() throws PropertyNotSupported {
        return getFloat(CAEStatic.Next_SchCabin_Temp);
    }

    @Override
    public boolean registerNext_SchCabin_TempChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Next_SchCabin_Temp, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                callback.onNext_SchCabin_TempChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNext_SchCabin_TempChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Next_SchCabin_Temp, callback);
    }

    @Override
    public void setSubmit_ClimateSchd1(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Submit_ClimateSchd1, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetSubmit_ClimateSchd1Failed();
            }
        });
    }

    @Override
    public void setSubmit_ClimateSchd2(int value, FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        setFloat(CAEStatic.Submit_ClimateSchd2, value, new ManagerSetFailedCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleComfortManagerCallback callback, int lid) {
                callback.onSetSubmit_ClimateSchd2Failed();
            }
        });
    }

    @Override
    public int getVEH_INT_TEMP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VEH_INT_TEMP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVEH_INT_TEMPChange(FcaIVehicleComfortManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VEH_INT_TEMP, new ManagerFloatChangeCallback<FcaIVehicleComfortManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleComfortManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVEH_INT_TEMPChange(Integer.MAX_VALUE);
                } else {
                    callback.onVEH_INT_TEMPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVEH_INT_TEMPChange(FcaIVehicleComfortManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VEH_INT_TEMP, callback);
    }
}
