/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleExtrasManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleExtrasManager extends Manager implements IVehicleExtrasManager {

    public VehicleExtrasManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getCMP_DIR() throws PropertyNotSupported {
        return getInt(CAEStatic.CMP_DIR);
    }

    @Override
    public boolean registerCMP_DIRChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CMP_DIR, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onCMP_DIRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCMP_DIRChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CMP_DIR, callback);
    }

    @Override
    public int getDoorLockStatus() throws PropertyNotSupported {
        return getInt(CAEStatic.DoorLockStatus);
    }

    @Override
    public boolean registerDoorLockStatusChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DoorLockStatus, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onDoorLockStatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDoorLockStatusChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DoorLockStatus, callback);
    }

    @Override
    public int getDOORS_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.DOORS_STAT);
    }

    @Override
    public boolean registerDOORS_STATChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DOORS_STAT, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onDOORS_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDOORS_STATChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DOORS_STAT, callback);
    }

    @Override
    public int getDR_LKD() throws PropertyNotSupported {
        return getInt(CAEStatic.DR_LKD);
    }

    @Override
    public boolean registerDR_LKDChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DR_LKD, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onDR_LKDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDR_LKDChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DR_LKD, callback);
    }

    @Override
    public void setEnhancedSound_Req(int value, FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.EnhancedSound_Req, value, new ManagerSetFailedCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleExtrasManagerCallback callback, int lid) {
                callback.onSetEnhancedSound_ReqFailed();
            }
        });
    }

    @Override
    public int getEnhancedSoundSts() throws PropertyNotSupported {
        return getInt(CAEStatic.EnhancedSoundSts);
    }

    @Override
    public boolean registerEnhancedSoundStsChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EnhancedSoundSts, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onEnhancedSoundStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEnhancedSoundStsChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EnhancedSoundSts, callback);
    }

    @Override
    public int getExteriorRearReleaseSwitchSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ExteriorRearReleaseSwitchSts);
    }

    @Override
    public boolean registerExteriorRearReleaseSwitchStsChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ExteriorRearReleaseSwitchSts, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onExteriorRearReleaseSwitchStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterExteriorRearReleaseSwitchStsChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ExteriorRearReleaseSwitchSts, callback);
    }

    @Override
    public int getFrontLeftLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FrontLeftLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFrontLeftLevelChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FrontLeftLevel, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFrontLeftLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onFrontLeftLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFrontLeftLevelChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FrontLeftLevel, callback);
    }

    @Override
    public int getFrontRightLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.FrontRightLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerFrontRightLevelChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.FrontRightLevel, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onFrontRightLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onFrontRightLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterFrontRightLevelChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.FrontRightLevel, callback);
    }

    @Override
    public int getHIBEAM_ON() throws PropertyNotSupported {
        return getInt(CAEStatic.HIBEAM_ON);
    }

    @Override
    public boolean registerHIBEAM_ONChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HIBEAM_ON, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onHIBEAM_ONChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHIBEAM_ONChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HIBEAM_ON, callback);
    }

    @Override
    public int getHiBmLvr_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.HiBmLvr_Stat);
    }

    @Override
    public boolean registerHiBmLvr_StatChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HiBmLvr_Stat, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onHiBmLvr_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHiBmLvr_StatChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HiBmLvr_Stat, callback);
    }

    @Override
    public int getHOOD_AJAR_STATUS() throws PropertyNotSupported {
        return getInt(CAEStatic.HOOD_AJAR_STATUS);
    }

    @Override
    public boolean registerHOOD_AJAR_STATUSChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HOOD_AJAR_STATUS, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onHOOD_AJAR_STATUSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHOOD_AJAR_STATUSChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HOOD_AJAR_STATUS, callback);
    }

    @Override
    public int getITBM_BrkStyle() throws PropertyNotSupported {
        return getInt(CAEStatic.ITBM_BrkStyle);
    }

    @Override
    public boolean registerITBM_BrkStyleChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ITBM_BrkStyle, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onITBM_BrkStyleChange(value);
            }
        });
    }

    @Override
    public boolean unregisterITBM_BrkStyleChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ITBM_BrkStyle, callback);
    }

    @Override
    public float getITBM_GAIN_STAT() throws PropertyNotSupported {
        return getFloat(CAEStatic.ITBM_GAIN_STAT);
    }

    @Override
    public boolean registerITBM_GAIN_STATChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.ITBM_GAIN_STAT, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onITBM_GAIN_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterITBM_GAIN_STATChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.ITBM_GAIN_STAT, callback);
    }

    @Override
    public int getITBM_TrlrStat() throws PropertyNotSupported {
        return getInt(CAEStatic.ITBM_TrlrStat);
    }

    @Override
    public boolean registerITBM_TrlrStatChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ITBM_TrlrStat, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onITBM_TrlrStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterITBM_TrlrStatChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ITBM_TrlrStat, callback);
    }

    @Override
    public int getL_R_AJAR() throws PropertyNotSupported {
        return getInt(CAEStatic.L_R_AJAR);
    }

    @Override
    public boolean registerL_R_AJARChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.L_R_AJAR, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onL_R_AJARChange(value);
            }
        });
    }

    @Override
    public boolean unregisterL_R_AJARChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.L_R_AJAR, callback);
    }

    @Override
    public int getL_R_Req_PE() throws PropertyNotSupported {
        return getInt(CAEStatic.L_R_Req_PE);
    }

    @Override
    public boolean registerL_R_Req_PEChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.L_R_Req_PE, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onL_R_Req_PEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterL_R_Req_PEChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.L_R_Req_PE, callback);
    }

    @Override
    public int getLRW_PLRTY() throws PropertyNotSupported {
        return getInt(CAEStatic.LRW_PLRTY);
    }

    @Override
    public boolean registerLRW_PLRTYChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LRW_PLRTY, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onLRW_PLRTYChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLRW_PLRTYChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LRW_PLRTY, callback);
    }

    @Override
    public int getLRWS_ST() throws PropertyNotSupported {
        return getInt(CAEStatic.LRWS_ST);
    }

    @Override
    public boolean registerLRWS_STChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.LRWS_ST, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onLRWS_STChange(value);
            }
        });
    }

    @Override
    public boolean unregisterLRWS_STChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.LRWS_ST, callback);
    }

    @Override
    public int getMem_D_Pos_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.Mem_D_Pos_Rq);
    }

    @Override
    public boolean registerMem_D_Pos_RqChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Mem_D_Pos_Rq, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMem_D_Pos_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMem_D_Pos_RqChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Mem_D_Pos_Rq, callback);
    }

    @Override
    public int getMem_D_Rc_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.Mem_D_Rc_Rq);
    }

    @Override
    public boolean registerMem_D_Rc_RqChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Mem_D_Rc_Rq, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMem_D_Rc_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMem_D_Rc_RqChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Mem_D_Rc_Rq, callback);
    }

    @Override
    public int getMem_D_Sv_Rq() throws PropertyNotSupported {
        return getInt(CAEStatic.Mem_D_Sv_Rq);
    }

    @Override
    public boolean registerMem_D_Sv_RqChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Mem_D_Sv_Rq, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMem_D_Sv_RqChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMem_D_Sv_RqChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Mem_D_Sv_Rq, callback);
    }

    @Override
    public int getMirrAdj_P_Dn() throws PropertyNotSupported {
        return getInt(CAEStatic.MirrAdj_P_Dn);
    }

    @Override
    public boolean registerMirrAdj_P_DnChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MirrAdj_P_Dn, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMirrAdj_P_DnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMirrAdj_P_DnChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MirrAdj_P_Dn, callback);
    }

    @Override
    public int getMirrAdj_P_Lt() throws PropertyNotSupported {
        return getInt(CAEStatic.MirrAdj_P_Lt);
    }

    @Override
    public boolean registerMirrAdj_P_LtChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MirrAdj_P_Lt, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMirrAdj_P_LtChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMirrAdj_P_LtChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MirrAdj_P_Lt, callback);
    }

    @Override
    public int getMirrAdj_P_Rt() throws PropertyNotSupported {
        return getInt(CAEStatic.MirrAdj_P_Rt);
    }

    @Override
    public boolean registerMirrAdj_P_RtChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MirrAdj_P_Rt, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMirrAdj_P_RtChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMirrAdj_P_RtChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MirrAdj_P_Rt, callback);
    }

    @Override
    public int getMirrAdj_P_Up() throws PropertyNotSupported {
        return getInt(CAEStatic.MirrAdj_P_Up);
    }

    @Override
    public boolean registerMirrAdj_P_UpChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MirrAdj_P_Up, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMirrAdj_P_UpChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMirrAdj_P_UpChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MirrAdj_P_Up, callback);
    }

    @Override
    public int getMirrFld_Rq_P() throws PropertyNotSupported {
        return getInt(CAEStatic.MirrFld_Rq_P);
    }

    @Override
    public boolean registerMirrFld_Rq_PChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.MirrFld_Rq_P, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onMirrFld_Rq_PChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMirrFld_Rq_PChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.MirrFld_Rq_P, callback);
    }

    @Override
    public float getMOOD_LGT_INTS() throws PropertyNotSupported {
        return getFloat(CAEStatic.MOOD_LGT_INTS);
    }

    @Override
    public boolean registerMOOD_LGT_INTSChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.MOOD_LGT_INTS, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onMOOD_LGT_INTSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterMOOD_LGT_INTSChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.MOOD_LGT_INTS, callback);
    }

    @Override
    public int getNumTrlAxles_TTPM() throws PropertyNotSupported {
        return getInt(CAEStatic.NumTrlAxles_TTPM);
    }

    @Override
    public boolean registerNumTrlAxles_TTPMChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.NumTrlAxles_TTPM, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onNumTrlAxles_TTPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNumTrlAxles_TTPMChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.NumTrlAxles_TTPM, callback);
    }

    @Override
    public int getNumTrlTires_TTPM() throws PropertyNotSupported {
        return getInt(CAEStatic.NumTrlTires_TTPM);
    }

    @Override
    public boolean registerNumTrlTires_TTPMChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.NumTrlTires_TTPM, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onNumTrlTires_TTPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNumTrlTires_TTPMChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.NumTrlTires_TTPM, callback);
    }

    @Override
    public int getOffRd_FL_Lvl() throws PropertyNotSupported {
        return getInt(CAEStatic.OffRd_FL_Lvl);
    }

    @Override
    public boolean registerOffRd_FL_LvlChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OffRd_FL_Lvl, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onOffRd_FL_LvlChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOffRd_FL_LvlChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OffRd_FL_Lvl, callback);
    }

    @Override
    public int getOffRd_FR_Lvl() throws PropertyNotSupported {
        return getInt(CAEStatic.OffRd_FR_Lvl);
    }

    @Override
    public boolean registerOffRd_FR_LvlChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OffRd_FR_Lvl, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onOffRd_FR_LvlChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOffRd_FR_LvlChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OffRd_FR_Lvl, callback);
    }

    @Override
    public int getOffRd_RL_Lvl() throws PropertyNotSupported {
        return getInt(CAEStatic.OffRd_RL_Lvl);
    }

    @Override
    public boolean registerOffRd_RL_LvlChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OffRd_RL_Lvl, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onOffRd_RL_LvlChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOffRd_RL_LvlChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OffRd_RL_Lvl, callback);
    }

    @Override
    public int getOffRd_RR_Lvl() throws PropertyNotSupported {
        return getInt(CAEStatic.OffRd_RR_Lvl);
    }

    @Override
    public boolean registerOffRd_RR_LvlChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.OffRd_RR_Lvl, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onOffRd_RR_LvlChange(value);
            }
        });
    }

    @Override
    public boolean unregisterOffRd_RR_LvlChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.OffRd_RR_Lvl, callback);
    }

    @Override
    public int getPaddlesModeSts() throws PropertyNotSupported {
        return getInt(CAEStatic.PaddlesModeSts);
    }

    @Override
    public boolean registerPaddlesModeStsChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PaddlesModeSts, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onPaddlesModeStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPaddlesModeStsChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PaddlesModeSts, callback);
    }

    @Override
    public float getPANEL_INTS() throws PropertyNotSupported {
        return getFloat(CAEStatic.PANEL_INTS);
    }

    @Override
    public boolean registerPANEL_INTSChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.PANEL_INTS, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onPANEL_INTSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPANEL_INTSChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.PANEL_INTS, callback);
    }

    @Override
    public int getPass_Door_Ajar_Status() throws PropertyNotSupported {
        return getInt(CAEStatic.Pass_Door_Ajar_Status);
    }

    @Override
    public boolean registerPass_Door_Ajar_StatusChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Pass_Door_Ajar_Status, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onPass_Door_Ajar_StatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPass_Door_Ajar_StatusChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Pass_Door_Ajar_Status, callback);
    }

    @Override
    public int getPSD_LT_DrStat() throws PropertyNotSupported {
        return getInt(CAEStatic.PSD_LT_DrStat);
    }

    @Override
    public boolean registerPSD_LT_DrStatChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PSD_LT_DrStat, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onPSD_LT_DrStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPSD_LT_DrStatChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PSD_LT_DrStat, callback);
    }

    @Override
    public int getPSD_RT_DrStat() throws PropertyNotSupported {
        return getInt(CAEStatic.PSD_RT_DrStat);
    }

    @Override
    public boolean registerPSD_RT_DrStatChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PSD_RT_DrStat, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onPSD_RT_DrStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPSD_RT_DrStatChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PSD_RT_DrStat, callback);
    }

    @Override
    public int getPSG_ODS_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.PSG_ODS_STAT);
    }

    @Override
    public boolean registerPSG_ODS_STATChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PSG_ODS_STAT, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onPSG_ODS_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPSG_ODS_STATChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PSG_ODS_STAT, callback);
    }

    @Override
    public int getR_R_AJAR() throws PropertyNotSupported {
        return getInt(CAEStatic.R_R_AJAR);
    }

    @Override
    public boolean registerR_R_AJARChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.R_R_AJAR, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onR_R_AJARChange(value);
            }
        });
    }

    @Override
    public boolean unregisterR_R_AJARChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.R_R_AJAR, callback);
    }

    @Override
    public int getRearLeftLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RearLeftLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRearLeftLevelChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RearLeftLevel, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRearLeftLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onRearLeftLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRearLeftLevelChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RearLeftLevel, callback);
    }

    @Override
    public int getRearRightLevel() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.RearRightLevel);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerRearRightLevelChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.RearRightLevel, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onRearRightLevelChange(Integer.MAX_VALUE);
                } else {
                    callback.onRearRightLevelChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterRearRightLevelChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.RearRightLevel, callback);
    }

    @Override
    public int getRR_DR_UNLKD() throws PropertyNotSupported {
        return getInt(CAEStatic.RR_DR_UNLKD);
    }

    @Override
    public boolean registerRR_DR_UNLKDChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RR_DR_UNLKD, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onRR_DR_UNLKDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRR_DR_UNLKDChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RR_DR_UNLKD, callback);
    }

    @Override
    public int getSD_LO_Status() throws PropertyNotSupported {
        return getInt(CAEStatic.SD_LO_Status);
    }

    @Override
    public boolean registerSD_LO_StatusChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SD_LO_Status, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onSD_LO_StatusChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSD_LO_StatusChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SD_LO_Status, callback);
    }

    @Override
    public int getSEAT_BELT_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.SEAT_BELT_STAT);
    }

    @Override
    public boolean registerSEAT_BELT_STATChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SEAT_BELT_STAT, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onSEAT_BELT_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSEAT_BELT_STATChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SEAT_BELT_STAT, callback);
    }

    @Override
    public float getSteeringWheelAngle() throws PropertyNotSupported {
        return getFloat(CAEStatic.SteeringWheelAngle);
    }

    @Override
    public boolean registerSteeringWheelAngleChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SteeringWheelAngle, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onSteeringWheelAngleChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSteeringWheelAngleChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SteeringWheelAngle, callback);
    }

    @Override
    public int getTLG_AJAR() throws PropertyNotSupported {
        return getInt(CAEStatic.TLG_AJAR);
    }

    @Override
    public boolean registerTLG_AJARChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TLG_AJAR, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTLG_AJARChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTLG_AJARChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TLG_AJAR, callback);
    }

    @Override
    public int getTPM_Prog_Not_Complete() throws PropertyNotSupported {
        return getInt(CAEStatic.TPM_Prog_Not_Complete);
    }

    @Override
    public boolean registerTPM_Prog_Not_CompleteChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPM_Prog_Not_Complete, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTPM_Prog_Not_CompleteChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPM_Prog_Not_CompleteChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPM_Prog_Not_Complete, callback);
    }

    @Override
    public int getTPM_Programming_Complete() throws PropertyNotSupported {
        return getInt(CAEStatic.TPM_Programming_Complete);
    }

    @Override
    public boolean registerTPM_Programming_CompleteChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPM_Programming_Complete, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTPM_Programming_CompleteChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPM_Programming_CompleteChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPM_Programming_Complete, callback);
    }

    @Override
    public int getTPMSensor_Programmed() throws PropertyNotSupported {
        return getInt(CAEStatic.TPMSensor_Programmed);
    }

    @Override
    public boolean registerTPMSensor_ProgrammedChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TPMSensor_Programmed, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTPMSensor_ProgrammedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTPMSensor_ProgrammedChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TPMSensor_Programmed, callback);
    }

    @Override
    public int getTrailer_Configured() throws PropertyNotSupported {
        return getInt(CAEStatic.Trailer_Configured);
    }

    @Override
    public boolean registerTrailer_ConfiguredChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Trailer_Configured, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTrailer_ConfiguredChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailer_ConfiguredChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Trailer_Configured, callback);
    }

    @Override
    public int getTrailer_Not_Configured() throws PropertyNotSupported {
        return getInt(CAEStatic.Trailer_Not_Configured);
    }

    @Override
    public boolean registerTrailer_Not_ConfiguredChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Trailer_Not_Configured, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTrailer_Not_ConfiguredChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailer_Not_ConfiguredChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Trailer_Not_Configured, callback);
    }

    @Override
    public float getTrailerBrake() throws PropertyNotSupported {
        return getFloat(CAEStatic.TrailerBrake);
    }

    @Override
    public boolean registerTrailerBrakeChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrailerBrake, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onTrailerBrakeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrailerBrakeChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrailerBrake, callback);
    }

    @Override
    public int getTRK_OPN_STAT() throws PropertyNotSupported {
        return getInt(CAEStatic.TRK_OPN_STAT);
    }

    @Override
    public boolean registerTRK_OPN_STATChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TRK_OPN_STAT, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTRK_OPN_STATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTRK_OPN_STATChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TRK_OPN_STAT, callback);
    }

    @Override
    public float getTrlTPMSetPress_TTPM() throws PropertyNotSupported {
        return getFloat(CAEStatic.TrlTPMSetPress_TTPM);
    }

    @Override
    public boolean registerTrlTPMSetPress_TTPMChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.TrlTPMSetPress_TTPM, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                callback.onTrlTPMSetPress_TTPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrlTPMSetPress_TTPMChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.TrlTPMSetPress_TTPM, callback);
    }

    @Override
    public int getTurnInd_LT_ON() throws PropertyNotSupported {
        return getInt(CAEStatic.TurnInd_LT_ON);
    }

    @Override
    public boolean registerTurnInd_LT_ONChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TurnInd_LT_ON, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTurnInd_LT_ONChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTurnInd_LT_ONChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TurnInd_LT_ON, callback);
    }

    @Override
    public int getTurnInd_RT_ON() throws PropertyNotSupported {
        return getInt(CAEStatic.TurnInd_RT_ON);
    }

    @Override
    public boolean registerTurnInd_RT_ONChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TurnInd_RT_ON, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTurnInd_RT_ONChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTurnInd_RT_ONChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TurnInd_RT_ON, callback);
    }

    @Override
    public int getTurnIndLvr_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.TurnIndLvr_Stat);
    }

    @Override
    public boolean registerTurnIndLvr_StatChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TurnIndLvr_Stat, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onTurnIndLvr_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTurnIndLvr_StatChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TurnIndLvr_Stat, callback);
    }

    @Override
    public int getWinPos_D_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WinPos_D_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWinPos_D_StsChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WinPos_D_Sts, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWinPos_D_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onWinPos_D_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWinPos_D_StsChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WinPos_D_Sts, callback);
    }

    @Override
    public int getWinPos_P_Sts() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.WinPos_P_Sts);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerWinPos_P_StsChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.WinPos_P_Sts, new ManagerFloatChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleExtrasManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onWinPos_P_StsChange(Integer.MAX_VALUE);
                } else {
                    callback.onWinPos_P_StsChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterWinPos_P_StsChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.WinPos_P_Sts, callback);
    }

    @Override
    public int getWPR_SYS_HIGH() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_HIGH);
    }

    @Override
    public boolean registerWPR_SYS_HIGHChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_HIGH, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_HIGHChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_HIGHChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_HIGH, callback);
    }

    @Override
    public int getWPR_SYS_INT() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_INT);
    }

    @Override
    public boolean registerWPR_SYS_INTChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_INT, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_INTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_INTChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_INT, callback);
    }

    @Override
    public int getWPR_SYS_LOW() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_LOW);
    }

    @Override
    public boolean registerWPR_SYS_LOWChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_LOW, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_LOWChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_LOWChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_LOW, callback);
    }

    @Override
    public int getWPR_SYS_MIST() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_MIST);
    }

    @Override
    public boolean registerWPR_SYS_MISTChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_MIST, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_MISTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_MISTChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_MIST, callback);
    }

    @Override
    public int getWPR_SYS_OFF() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_OFF);
    }

    @Override
    public boolean registerWPR_SYS_OFFChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_OFF, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_OFFChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_OFFChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_OFF, callback);
    }

    @Override
    public int getWPR_SYS_WASH() throws PropertyNotSupported {
        return getInt(CAEStatic.WPR_SYS_WASH);
    }

    @Override
    public boolean registerWPR_SYS_WASHChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WPR_SYS_WASH, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWPR_SYS_WASHChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWPR_SYS_WASHChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WPR_SYS_WASH, callback);
    }

    @Override
    public int getWprSw6Posn() throws PropertyNotSupported {
        return getInt(CAEStatic.WprSw6Posn);
    }

    @Override
    public boolean registerWprSw6PosnChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WprSw6Posn, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWprSw6PosnChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWprSw6PosnChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WprSw6Posn, callback);
    }

    @Override
    public int getWprWash_R_Sw_Posn_V3() throws PropertyNotSupported {
        return getInt(CAEStatic.WprWash_R_Sw_Posn_V3);
    }

    @Override
    public boolean registerWprWash_R_Sw_Posn_V3Change(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WprWash_R_Sw_Posn_V3, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWprWash_R_Sw_Posn_V3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterWprWash_R_Sw_Posn_V3Change(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WprWash_R_Sw_Posn_V3, callback);
    }

    @Override
    public int getWprWashSw_Psd() throws PropertyNotSupported {
        return getInt(CAEStatic.WprWashSw_Psd);
    }

    @Override
    public boolean registerWprWashSw_PsdChange(FcaIVehicleExtrasManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.WprWashSw_Psd, new ManagerIntChangeCallback<FcaIVehicleExtrasManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleExtrasManagerCallback callback, int lid, int value) {
                callback.onWprWashSw_PsdChange(value);
            }
        });
    }

    @Override
    public boolean unregisterWprWashSw_PsdChange(FcaIVehicleExtrasManagerCallback callback) {
        return unregisterIntChange(CAEStatic.WprWashSw_Psd, callback);
    }
}
