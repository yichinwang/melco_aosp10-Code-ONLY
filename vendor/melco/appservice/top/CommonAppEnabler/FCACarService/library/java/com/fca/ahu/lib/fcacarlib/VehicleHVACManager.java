/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleHVACManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleHVACManager extends Manager implements IVehicleHVACManager {

    public VehicleHVACManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getCompressorSts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.CompressorSts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerCompressorStsChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.CompressorSts, new ManagerFloatChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleHVACManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onCompressorStsChange(Integer.MAX_VALUE);
                } else {
                    callback.onCompressorStsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterCompressorStsChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.CompressorSts, callback);
    }

    @Override
    public int getCompStat() throws PropertyNotSupported {
        return getInt(CAEStatic.CompStat);
    }

    @Override
    public boolean registerCompStatChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CompStat, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onCompStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCompStatChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CompStat, callback);
    }

    @Override
    public int getFANRequestNCA() throws PropertyNotSupported {
        return getInt(CAEStatic.FANRequestNCA);
    }

    @Override
    public boolean registerFANRequestNCAChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FANRequestNCA, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onFANRequestNCAChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFANRequestNCAChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FANRequestNCA, callback);
    }

    @Override
    public int getFT_DRV_ATC_TEMP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FT_DRV_ATC_TEMP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFT_DRV_ATC_TEMPChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FT_DRV_ATC_TEMP, new ManagerFloatChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleHVACManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFT_DRV_ATC_TEMPChange(Integer.MAX_VALUE);
                } else {
                    callback.onFT_DRV_ATC_TEMPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFT_DRV_ATC_TEMPChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FT_DRV_ATC_TEMP, callback);
    }

    @Override
    public int getFT_HVAC_BLW_FN_SP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FT_HVAC_BLW_FN_SP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFT_HVAC_BLW_FN_SPChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FT_HVAC_BLW_FN_SP, new ManagerFloatChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleHVACManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFT_HVAC_BLW_FN_SPChange(Integer.MAX_VALUE);
                } else {
                    callback.onFT_HVAC_BLW_FN_SPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFT_HVAC_BLW_FN_SPChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FT_HVAC_BLW_FN_SP, callback);
    }

    @Override
    public int getFT_HVAC_CTRL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.FT_HVAC_CTRL_STAT);
    }

    @Override
    public boolean registerFT_HVAC_CTRL_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FT_HVAC_CTRL_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onFT_HVAC_CTRL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFT_HVAC_CTRL_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FT_HVAC_CTRL_STAT, callback);
    }

    @Override
    public int getFT_HVAC_MD_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.FT_HVAC_MD_STAT);
    }

    @Override
    public boolean registerFT_HVAC_MD_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FT_HVAC_MD_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onFT_HVAC_MD_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFT_HVAC_MD_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FT_HVAC_MD_STAT, callback);
    }

    @Override
    public int getFT_PSG_ATC_TEMP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FT_PSG_ATC_TEMP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFT_PSG_ATC_TEMPChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FT_PSG_ATC_TEMP, new ManagerFloatChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleHVACManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFT_PSG_ATC_TEMPChange(Integer.MAX_VALUE);
                } else {
                    callback.onFT_PSG_ATC_TEMPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFT_PSG_ATC_TEMPChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FT_PSG_ATC_TEMP, callback);
    }

    @Override
    public int getR_FOG_RQ() throws PropertyNotSupported {
        return getInt(CAEStatic.R_FOG_RQ);
    }

    @Override
    public boolean registerR_FOG_RQChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.R_FOG_RQ, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onR_FOG_RQChange(value);
            }
        });
    }

    @Override
    public boolean unregisterR_FOG_RQChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.R_FOG_RQ, callback);
    }

    @Override
    public int getR_HVAC_BLW_FN_SP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.R_HVAC_BLW_FN_SP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerR_HVAC_BLW_FN_SPChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.R_HVAC_BLW_FN_SP, new ManagerFloatChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleHVACManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onR_HVAC_BLW_FN_SPChange(Integer.MAX_VALUE);
                } else {
                    callback.onR_HVAC_BLW_FN_SPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterR_HVAC_BLW_FN_SPChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.R_HVAC_BLW_FN_SP, callback);
    }

    @Override
    public int getR_HVAC_CTRL_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.R_HVAC_CTRL_STAT);
    }

    @Override
    public boolean registerR_HVAC_CTRL_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.R_HVAC_CTRL_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onR_HVAC_CTRL_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterR_HVAC_CTRL_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.R_HVAC_CTRL_STAT, callback);
    }

    @Override
    public int getR_HVAC_MD_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.R_HVAC_MD_STAT);
    }

    @Override
    public boolean registerR_HVAC_MD_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.R_HVAC_MD_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onR_HVAC_MD_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterR_HVAC_MD_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.R_HVAC_MD_STAT, callback);
    }

    @Override
    public int getRearModeCntrl() throws PropertyNotSupported {
        return getInt(CAEStatic.RearModeCntrl);
    }

    @Override
    public boolean registerRearModeCntrlChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RearModeCntrl, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onRearModeCntrlChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRearModeCntrlChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RearModeCntrl, callback);
    }

    @Override
    public int getRL_HEAT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.RL_HEAT_STAT);
    }

    @Override
    public boolean registerRL_HEAT_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RL_HEAT_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onRL_HEAT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRL_HEAT_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RL_HEAT_STAT, callback);
    }

    @Override
    public int getRR_HEAT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.RR_HEAT_STAT);
    }

    @Override
    public boolean registerRR_HEAT_STATChange(FcaIVehicleHVACManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RR_HEAT_STAT, new ManagerIntChangeCallback<FcaIVehicleHVACManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleHVACManagerCallback callback, int lid, int value) {
                callback.onRR_HEAT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRR_HEAT_STATChange(FcaIVehicleHVACManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RR_HEAT_STAT, callback);
    }
}
