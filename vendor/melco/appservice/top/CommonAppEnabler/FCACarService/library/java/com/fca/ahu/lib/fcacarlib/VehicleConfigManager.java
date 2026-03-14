/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleConfigManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleConfigManager extends Manager implements IVehicleConfigManager {

    public VehicleConfigManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getAcustic_Configuration() throws PropertyNotSupported {
        return getInt(CAEStatic.Acustic_Configuration);
    }

    @Override
    public boolean registerAcustic_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Acustic_Configuration, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onAcustic_ConfigurationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAcustic_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Acustic_Configuration, callback);
    }

    @Override
    public int getADC_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ADC_DrvMd_CfgSts);
    }

    @Override
    public boolean registerADC_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ADC_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onADC_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterADC_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ADC_DrvMd_CfgSts, callback);
    }

    @Override
    public int getAntinclination_Sensor() throws PropertyNotSupported {
        return getInt(CAEStatic.Antinclination_Sensor);
    }

    @Override
    public boolean registerAntinclination_SensorChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Antinclination_Sensor, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onAntinclination_SensorChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAntinclination_SensorChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Antinclination_Sensor, callback);
    }

    @Override
    public int getAutoshow_Off_Rd() throws PropertyNotSupported {
        return getInt(CAEStatic.Autoshow_Off_Rd);
    }

    @Override
    public boolean registerAutoshow_Off_RdChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Autoshow_Off_Rd, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onAutoshow_Off_RdChange(value);
            }
        });
    }

    @Override
    public boolean unregisterAutoshow_Off_RdChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Autoshow_Off_Rd, callback);
    }

    @Override
    public int getBrake_System_Families() throws PropertyNotSupported {
        return getInt(CAEStatic.Brake_System_Families);
    }

    @Override
    public boolean registerBrake_System_FamiliesChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Brake_System_Families, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onBrake_System_FamiliesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterBrake_System_FamiliesChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Brake_System_Families, callback);
    }

    @Override
    public int getCar_Shape_Configuration() throws PropertyNotSupported {
        return getInt(CAEStatic.Car_Shape_Configuration);
    }

    @Override
    public boolean registerCar_Shape_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Car_Shape_Configuration, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onCar_Shape_ConfigurationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCar_Shape_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Car_Shape_Configuration, callback);
    }

    @Override
    public int getCluster_display_type() throws PropertyNotSupported {
        return getInt(CAEStatic.Cluster_display_type);
    }

    @Override
    public boolean registerCluster_display_typeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Cluster_display_type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onCluster_display_typeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCluster_display_typeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Cluster_display_type, callback);
    }

    @Override
    public int getConnected_Services_Presence() throws PropertyNotSupported {
        return getInt(CAEStatic.Connected_Services_Presence);
    }

    @Override
    public boolean registerConnected_Services_PresenceChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Connected_Services_Presence, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onConnected_Services_PresenceChange(value);
            }
        });
    }

    @Override
    public boolean unregisterConnected_Services_PresenceChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Connected_Services_Presence, callback);
    }

    @Override
    public int getDamping_Tuning_Set() throws PropertyNotSupported {
        return getInt(CAEStatic.Damping_Tuning_Set);
    }

    @Override
    public boolean registerDamping_Tuning_SetChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Damping_Tuning_Set, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onDamping_Tuning_SetChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDamping_Tuning_SetChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Damping_Tuning_Set, callback);
    }

    @Override
    public long getEC_AudTel3B() throws PropertyNotSupported {
        return getLong(CAEStatic.EC_AudTel3B);
    }

    @Override
    public boolean registerEC_AudTel3BChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerLongChange(CAEStatic.EC_AudTel3B, new ManagerLongChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onLongChange(FcaIVehicleConfigManagerCallback callback, int lid, long value) {
                callback.onEC_AudTel3BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEC_AudTel3BChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterLongChange(CAEStatic.EC_AudTel3B, callback);
    }

    @Override
    public int getEC_Cluster1A() throws PropertyNotSupported {
        return getInt(CAEStatic.EC_Cluster1A);
    }

    @Override
    public boolean registerEC_Cluster1AChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EC_Cluster1A, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onEC_Cluster1AChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEC_Cluster1AChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EC_Cluster1A, callback);
    }

    @Override
    public float getEcall_Button_Config() throws PropertyNotSupported {
        int value = getInt(CAEStatic.Ecall_Button_Config);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerEcall_Button_ConfigChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Ecall_Button_Config, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onEcall_Button_ConfigChange(Float.MAX_VALUE);
                } else {
                    callback.onEcall_Button_ConfigChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEcall_Button_ConfigChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Ecall_Button_Config, callback);
    }

    @Override
    public int getEngDrvMdStat() throws PropertyNotSupported {
        return getInt(CAEStatic.EngDrvMdStat);
    }

    @Override
    public boolean registerEngDrvMdStatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EngDrvMdStat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onEngDrvMdStatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEngDrvMdStatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EngDrvMdStat, callback);
    }

    @Override
    public int getEngine_Torque_MAX() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.Engine_Torque_MAX);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerEngine_Torque_MAXChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.Engine_Torque_MAX, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onEngine_Torque_MAXChange(Integer.MAX_VALUE);
                } else {
                    callback.onEngine_Torque_MAXChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterEngine_Torque_MAXChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.Engine_Torque_MAX, callback);
    }

    @Override
    public int getEPS_Configuration_Families() throws PropertyNotSupported {
        return getInt(CAEStatic.EPS_Configuration_Families);
    }

    @Override
    public boolean registerEPS_Configuration_FamiliesChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPS_Configuration_Families, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onEPS_Configuration_FamiliesChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPS_Configuration_FamiliesChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPS_Configuration_Families, callback);
    }

    @Override
    public int getEPS_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.EPS_DrvMd_CfgSts);
    }

    @Override
    public boolean registerEPS_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EPS_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onEPS_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEPS_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EPS_DrvMd_CfgSts, callback);
    }

    @Override
    public int getESC_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.ESC_DrvMd_CfgSts);
    }

    @Override
    public boolean registerESC_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESC_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onESC_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESC_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESC_DrvMd_CfgSts, callback);
    }

    @Override
    public int getETCM_Present() throws PropertyNotSupported {
        return getInt(CAEStatic.ETCM_Present);
    }

    @Override
    public boolean registerETCM_PresentChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ETCM_Present, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onETCM_PresentChange(value);
            }
        });
    }

    @Override
    public boolean unregisterETCM_PresentChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ETCM_Present, callback);
    }

    @Override
    public int getForward_Facing_Camera() throws PropertyNotSupported {
        return getInt(CAEStatic.Forward_Facing_Camera);
    }

    @Override
    public boolean registerForward_Facing_CameraChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Forward_Facing_Camera, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onForward_Facing_CameraChange(value);
            }
        });
    }

    @Override
    public boolean unregisterForward_Facing_CameraChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Forward_Facing_Camera, callback);
    }

    @Override
    public int getFPDM_Present() throws PropertyNotSupported {
        return getInt(CAEStatic.FPDM_Present);
    }

    @Override
    public boolean registerFPDM_PresentChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FPDM_Present, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onFPDM_PresentChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFPDM_PresentChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FPDM_Present, callback);
    }

    @Override
    public int getGear_Box_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.Gear_Box_Type);
    }

    @Override
    public boolean registerGear_Box_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Gear_Box_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onGear_Box_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGear_Box_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Gear_Box_Type, callback);
    }

    @Override
    public int getHP_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.HP_DrvMd_CfgSts);
    }

    @Override
    public boolean registerHP_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HP_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onHP_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHP_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HP_DrvMd_CfgSts, callback);
    }

    @Override
    public int getHV_Battery_Pack() throws PropertyNotSupported {
        return getInt(CAEStatic.HV_Battery_Pack);
    }

    @Override
    public boolean registerHV_Battery_PackChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.HV_Battery_Pack, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onHV_Battery_PackChange(value);
            }
        });
    }

    @Override
    public boolean unregisterHV_Battery_PackChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.HV_Battery_Pack, callback);
    }

    @Override
    public int getModel_Equipement() throws PropertyNotSupported {
        return getInt(CAEStatic.Model_Equipement);
    }

    @Override
    public boolean registerModel_EquipementChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Model_Equipement, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onModel_EquipementChange(value);
            }
        });
    }

    @Override
    public boolean unregisterModel_EquipementChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Model_Equipement, callback);
    }

    @Override
    public int getNetCfg_VRM() throws PropertyNotSupported {
        return getInt(CAEStatic.NetCfg_VRM);
    }

    @Override
    public boolean registerNetCfg_VRMChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.NetCfg_VRM, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onNetCfg_VRMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterNetCfg_VRMChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.NetCfg_VRM, callback);
    }

    @Override
    public int getPaddles_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.Paddles_DrvMd_CfgSts);
    }

    @Override
    public boolean registerPaddles_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Paddles_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onPaddles_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPaddles_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Paddles_DrvMd_CfgSts, callback);
    }

    @Override
    public int getPower_Top_Control_Module() throws PropertyNotSupported {
        return getInt(CAEStatic.Power_Top_Control_Module);
    }

    @Override
    public boolean registerPower_Top_Control_ModuleChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Power_Top_Control_Module, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onPower_Top_Control_ModuleChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPower_Top_Control_ModuleChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Power_Top_Control_Module, callback);
    }

    @Override
    public int getPS_SysType() throws PropertyNotSupported {
        return getInt(CAEStatic.PS_SysType);
    }

    @Override
    public boolean registerPS_SysTypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PS_SysType, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onPS_SysTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPS_SysTypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PS_SysType, callback);
    }

    @Override
    public int getRRM_VP_LEVEL() throws PropertyNotSupported {
        return getInt(CAEStatic.RRM_VP_LEVEL);
    }

    @Override
    public boolean registerRRM_VP_LEVELChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RRM_VP_LEVEL, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onRRM_VP_LEVELChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRRM_VP_LEVELChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RRM_VP_LEVEL, callback);
    }

    @Override
    public int getSelec_Speed_Control_Feature() throws PropertyNotSupported {
        return getInt(CAEStatic.Selec_Speed_Control_Feature);
    }

    @Override
    public boolean registerSelec_Speed_Control_FeatureChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Selec_Speed_Control_Feature, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onSelec_Speed_Control_FeatureChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSelec_Speed_Control_FeatureChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Selec_Speed_Control_Feature, callback);
    }

    @Override
    public int getSelector_Logic() throws PropertyNotSupported {
        return getInt(CAEStatic.Selector_Logic);
    }

    @Override
    public boolean registerSelector_LogicChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Selector_Logic, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onSelector_LogicChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSelector_LogicChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Selector_Logic, callback);
    }

    @Override
    public int getSteering_Ratio_Rack_Pinion_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.Steering_Ratio_Rack_Pinion_Type);
    }

    @Override
    public boolean registerSteering_Ratio_Rack_Pinion_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Steering_Ratio_Rack_Pinion_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onSteering_Ratio_Rack_Pinion_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSteering_Ratio_Rack_Pinion_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Steering_Ratio_Rack_Pinion_Type, callback);
    }

    @Override
    public int getStop_And_Start() throws PropertyNotSupported {
        return getInt(CAEStatic.Stop_And_Start);
    }

    @Override
    public boolean registerStop_And_StartChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Stop_And_Start, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onStop_And_StartChange(value);
            }
        });
    }

    @Override
    public boolean unregisterStop_And_StartChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Stop_And_Start, callback);
    }

    @Override
    public int getTerAWD_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.TerAWD_DrvMd_CfgSts);
    }

    @Override
    public boolean registerTerAWD_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TerAWD_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onTerAWD_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTerAWD_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TerAWD_DrvMd_CfgSts, callback);
    }

    @Override
    public int getTrans_DrvMd_CfgSts() throws PropertyNotSupported {
        return getInt(CAEStatic.Trans_DrvMd_CfgSts);
    }

    @Override
    public boolean registerTrans_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Trans_DrvMd_CfgSts, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onTrans_DrvMd_CfgStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTrans_DrvMd_CfgStsChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Trans_DrvMd_CfgSts, callback);
    }

    @Override
    public int getVC_ABSM() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ABSM);
    }

    @Override
    public boolean registerVC_ABSMChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ABSM, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ABSMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ABSMChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ABSM, callback);
    }

    @Override
    public int getVC_AC_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AC_Prsnt);
    }

    @Override
    public boolean registerVC_AC_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AC_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AC_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AC_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AC_Prsnt, callback);
    }

    @Override
    public int getVC_ACC_DLY_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ACC_DLY_CSO);
    }

    @Override
    public boolean registerVC_ACC_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ACC_DLY_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ACC_DLY_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ACC_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ACC_DLY_CSO, callback);
    }

    @Override
    public int getVC_ACC_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ACC_Type);
    }

    @Override
    public boolean registerVC_ACC_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ACC_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ACC_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ACC_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ACC_Type, callback);
    }

    @Override
    public int getVC_ADJ_PDL_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ADJ_PDL_PRSNT);
    }

    @Override
    public boolean registerVC_ADJ_PDL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ADJ_PDL_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ADJ_PDL_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ADJ_PDL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ADJ_PDL_PRSNT, callback);
    }

    @Override
    public int getVC_ADR_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ADR_PRSNT);
    }

    @Override
    public boolean registerVC_ADR_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ADR_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ADR_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ADR_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ADR_PRSNT, callback);
    }

    @Override
    public int getVC_AFLS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AFLS_CSO);
    }

    @Override
    public boolean registerVC_AFLS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AFLS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AFLS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AFLS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AFLS_CSO, callback);
    }

    @Override
    public int getVC_AIRBAG_ON_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AIRBAG_ON_CSO);
    }

    @Override
    public boolean registerVC_AIRBAG_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AIRBAG_ON_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AIRBAG_ON_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AIRBAG_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AIRBAG_ON_CSO, callback);
    }

    @Override
    public int getVC_AMB_DMR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AMB_DMR_CSO);
    }

    @Override
    public boolean registerVC_AMB_DMR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AMB_DMR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AMB_DMR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AMB_DMR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AMB_DMR_CSO, callback);
    }

    @Override
    public int getVC_AmbLtgPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AmbLtgPrsnt);
    }

    @Override
    public boolean registerVC_AmbLtgPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AmbLtgPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AmbLtgPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AmbLtgPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AmbLtgPrsnt, callback);
    }

    @Override
    public int getVC_AmbTempLct() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AmbTempLct);
    }

    @Override
    public boolean registerVC_AmbTempLctChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AmbTempLct, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AmbTempLctChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AmbTempLctChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AmbTempLct, callback);
    }

    @Override
    public int getVC_AnlgDrSnsr() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AnlgDrSnsr);
    }

    @Override
    public boolean registerVC_AnlgDrSnsrChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AnlgDrSnsr, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AnlgDrSnsrChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AnlgDrSnsrChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AnlgDrSnsr, callback);
    }

    @Override
    public int getVC_AQS_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AQS_Prsnt);
    }

    @Override
    public boolean registerVC_AQS_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AQS_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AQS_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AQS_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AQS_Prsnt, callback);
    }

    @Override
    public int getVC_ARC_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ARC_PRSNT);
    }

    @Override
    public boolean registerVC_ARC_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ARC_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ARC_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ARC_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ARC_PRSNT, callback);
    }

    @Override
    public int getVC_AS_ERS() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AS_ERS);
    }

    @Override
    public boolean registerVC_AS_ERSChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AS_ERS, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AS_ERSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AS_ERSChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AS_ERS, callback);
    }

    @Override
    public int getVC_ASCM_TJ_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ASCM_TJ_CSO);
    }

    @Override
    public boolean registerVC_ASCM_TJ_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ASCM_TJ_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ASCM_TJ_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ASCM_TJ_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ASCM_TJ_CSO, callback);
    }

    @Override
    public int getVC_ASCM_WRN_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ASCM_WRN_CSO);
    }

    @Override
    public boolean registerVC_ASCM_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ASCM_WRN_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ASCM_WRN_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ASCM_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ASCM_WRN_CSO, callback);
    }

    @Override
    public int getVC_AUTO_AERO_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_AERO_CSO);
    }

    @Override
    public boolean registerVC_AUTO_AERO_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_AERO_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_AERO_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_AERO_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_AERO_CSO, callback);
    }

    @Override
    public int getVC_AUTO_HB() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_HB);
    }

    @Override
    public boolean registerVC_AUTO_HBChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_HB, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_HBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_HBChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_HB, callback);
    }

    @Override
    public int getVC_AUTO_HB_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_HB_CSO);
    }

    @Override
    public boolean registerVC_AUTO_HB_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_HB_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_HB_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_HB_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_HB_CSO, callback);
    }

    @Override
    public int getVC_AUTO_HL() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_HL);
    }

    @Override
    public boolean registerVC_AUTO_HLChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_HL, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_HLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_HLChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_HL, callback);
    }

    @Override
    public int getVC_AUTO_PRK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_PRK_CSO);
    }

    @Override
    public boolean registerVC_AUTO_PRK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_PRK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_PRK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_PRK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_PRK_CSO, callback);
    }

    @Override
    public int getVC_AUTO_SS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUTO_SS_CSO);
    }

    @Override
    public boolean registerVC_AUTO_SS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUTO_SS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUTO_SS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUTO_SS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUTO_SS_CSO, callback);
    }

    @Override
    public int getVC_AutoParkPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AutoParkPrsnt);
    }

    @Override
    public boolean registerVC_AutoParkPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AutoParkPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AutoParkPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AutoParkPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AutoParkPrsnt, callback);
    }

    @Override
    public int getVC_AUX_SWS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AUX_SWS_CSO);
    }

    @Override
    public boolean registerVC_AUX_SWS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AUX_SWS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AUX_SWS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AUX_SWS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AUX_SWS_CSO, callback);
    }

    @Override
    public float getVC_AXLE_RATIO() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_AXLE_RATIO);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_AXLE_RATIOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AXLE_RATIO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_AXLE_RATIOChange(Float.MAX_VALUE);
                } else {
                    callback.onVC_AXLE_RATIOChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_AXLE_RATIOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AXLE_RATIO, callback);
    }

    @Override
    public int getVC_AxleLockerPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_AxleLockerPrsnt);
    }

    @Override
    public boolean registerVC_AxleLockerPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_AxleLockerPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_AxleLockerPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_AxleLockerPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_AxleLockerPrsnt, callback);
    }

    @Override
    public int getVC_Base_TPM() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Base_TPM);
    }

    @Override
    public boolean registerVC_Base_TPMChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Base_TPM, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Base_TPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Base_TPMChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Base_TPM, callback);
    }

    @Override
    public int getVC_BLIND_SPOT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_BLIND_SPOT_CSO);
    }

    @Override
    public boolean registerVC_BLIND_SPOT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_BLIND_SPOT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_BLIND_SPOT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_BLIND_SPOT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_BLIND_SPOT_CSO, callback);
    }

    @Override
    public int getVC_BODY_STYLE() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_BODY_STYLE);
    }

    @Override
    public boolean registerVC_BODY_STYLEChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_BODY_STYLE, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_BODY_STYLEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_BODY_STYLEChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_BODY_STYLE, callback);
    }

    @Override
    public int getVC_Brake_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Brake_Type);
    }

    @Override
    public boolean registerVC_Brake_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Brake_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Brake_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Brake_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Brake_Type, callback);
    }

    @Override
    public int getVC_BrkTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_BrkTyp);
    }

    @Override
    public boolean registerVC_BrkTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_BrkTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_BrkTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_BrkTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_BrkTyp, callback);
    }

    @Override
    public int getVC_BSM_TRLR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_BSM_TRLR_CSO);
    }

    @Override
    public boolean registerVC_BSM_TRLR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_BSM_TRLR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_BSM_TRLR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_BSM_TRLR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_BSM_TRLR_CSO, callback);
    }

    @Override
    public int getVC_CAPACITY_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CAPACITY_CSO);
    }

    @Override
    public boolean registerVC_CAPACITY_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CAPACITY_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CAPACITY_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CAPACITY_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CAPACITY_CSO, callback);
    }

    @Override
    public int getVC_ChassisType() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ChassisType);
    }

    @Override
    public boolean registerVC_ChassisTypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ChassisType, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ChassisTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ChassisTypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ChassisType, callback);
    }

    @Override
    public int getVC_ChildDisp_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ChildDisp_Prsnt);
    }

    @Override
    public boolean registerVC_ChildDisp_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ChildDisp_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ChildDisp_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ChildDisp_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ChildDisp_Prsnt, callback);
    }

    @Override
    public int getVC_CHILLER_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CHILLER_PRSNT);
    }

    @Override
    public boolean registerVC_CHILLER_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CHILLER_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CHILLER_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CHILLER_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CHILLER_PRSNT, callback);
    }

    @Override
    public int getVC_CHMCM_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CHMCM_Prsnt);
    }

    @Override
    public boolean registerVC_CHMCM_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CHMCM_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CHMCM_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CHMCM_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CHMCM_Prsnt, callback);
    }

    @Override
    public int getVC_CHMSL_LINE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CHMSL_LINE_CSO);
    }

    @Override
    public boolean registerVC_CHMSL_LINE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CHMSL_LINE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CHMSL_LINE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CHMSL_LINE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CHMSL_LINE_CSO, callback);
    }

    @Override
    public int getVC_CLK_DSP_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CLK_DSP_CSO);
    }

    @Override
    public boolean registerVC_CLK_DSP_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CLK_DSP_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CLK_DSP_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CLK_DSP_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CLK_DSP_CSO, callback);
    }

    @Override
    public int getVC_CMP_CAL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CMP_CAL_CSO);
    }

    @Override
    public boolean registerVC_CMP_CAL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CMP_CAL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CMP_CAL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CMP_CAL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CMP_CAL_CSO, callback);
    }

    @Override
    public int getVC_CMP_DISP() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CMP_DISP);
    }

    @Override
    public boolean registerVC_CMP_DISPChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CMP_DISP, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CMP_DISPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CMP_DISPChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CMP_DISP, callback);
    }

    @Override
    public int getVC_CMP_VAR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CMP_VAR_CSO);
    }

    @Override
    public boolean registerVC_CMP_VAR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CMP_VAR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CMP_VAR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CMP_VAR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CMP_VAR_CSO, callback);
    }

    @Override
    public int getVC_CMRA_GRDLNS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CMRA_GRDLNS_CSO);
    }

    @Override
    public boolean registerVC_CMRA_GRDLNS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CMRA_GRDLNS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CMRA_GRDLNS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CMRA_GRDLNS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CMRA_GRDLNS_CSO, callback);
    }

    @Override
    public int getVC_CMS() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CMS);
    }

    @Override
    public boolean registerVC_CMSChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CMS, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CMSChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CMSChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CMS, callback);
    }

    @Override
    public int getVC_CONS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CONS_CSO);
    }

    @Override
    public boolean registerVC_CONS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CONS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CONS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CONS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CONS_CSO, callback);
    }

    @Override
    public int getVC_COUNTRY() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_COUNTRY);
    }

    @Override
    public boolean registerVC_COUNTRYChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_COUNTRY, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_COUNTRYChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_COUNTRYChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_COUNTRY, callback);
    }

    @Override
    public int getVC_CRUISE_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_CRUISE_PRSNT);
    }

    @Override
    public boolean registerVC_CRUISE_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_CRUISE_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_CRUISE_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_CRUISE_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_CRUISE_PRSNT, callback);
    }

    @Override
    public int getVC_DampingPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DampingPrsnt);
    }

    @Override
    public boolean registerVC_DampingPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DampingPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DampingPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DampingPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DampingPrsnt, callback);
    }

    @Override
    public int getVC_DCS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DCS_CSO);
    }

    @Override
    public boolean registerVC_DCS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DCS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DCS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DCS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DCS_CSO, callback);
    }

    @Override
    public int getVC_DISTANCE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DISTANCE_CSO);
    }

    @Override
    public boolean registerVC_DISTANCE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DISTANCE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DISTANCE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DISTANCE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DISTANCE_CSO, callback);
    }

    @Override
    public int getVC_DR_LK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DR_LK_CSO);
    }

    @Override
    public boolean registerVC_DR_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DR_LK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DR_LK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DR_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DR_LK_CSO, callback);
    }

    @Override
    public int getVC_DR_UNLK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DR_UNLK_CSO);
    }

    @Override
    public boolean registerVC_DR_UNLK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DR_UNLK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DR_UNLK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DR_UNLK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DR_UNLK_CSO, callback);
    }

    @Override
    public int getVC_Drag_Prsnt() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_Drag_Prsnt);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_Drag_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_Drag_Prsnt, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_Drag_PrsntChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_Drag_PrsntChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Drag_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_Drag_Prsnt, callback);
    }

    @Override
    public int getVC_DrAlrPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DrAlrPrsnt);
    }

    @Override
    public boolean registerVC_DrAlrPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DrAlrPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DrAlrPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DrAlrPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DrAlrPrsnt, callback);
    }

    @Override
    public int getVC_DRL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DRL_CSO);
    }

    @Override
    public boolean registerVC_DRL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DRL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DRL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DRL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DRL_CSO, callback);
    }

    @Override
    public int getVC_DRVMD_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DRVMD_Prsnt);
    }

    @Override
    public boolean registerVC_DRVMD_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DRVMD_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DRVMD_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DRVMD_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DRVMD_Prsnt, callback);
    }

    @Override
    public int getVC_DSBL_CLK_DISP() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DSBL_CLK_DISP);
    }

    @Override
    public boolean registerVC_DSBL_CLK_DISPChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DSBL_CLK_DISP, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DSBL_CLK_DISPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DSBL_CLK_DISPChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DSBL_CLK_DISP, callback);
    }

    @Override
    public int getVC_DST_Present() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DST_Present);
    }

    @Override
    public boolean registerVC_DST_PresentChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DST_Present, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DST_PresentChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DST_PresentChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DST_Present, callback);
    }

    @Override
    public int getVC_DualFuelSens() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_DualFuelSens);
    }

    @Override
    public boolean registerVC_DualFuelSensChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_DualFuelSens, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_DualFuelSensChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_DualFuelSensChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_DualFuelSens, callback);
    }

    @Override
    public int getVC_EASY_EXIT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EASY_EXIT_CSO);
    }

    @Override
    public boolean registerVC_EASY_EXIT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EASY_EXIT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EASY_EXIT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EASY_EXIT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EASY_EXIT_CSO, callback);
    }

    @Override
    public int getVC_ECO_Indicator() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ECO_Indicator);
    }

    @Override
    public boolean registerVC_ECO_IndicatorChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ECO_Indicator, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ECO_IndicatorChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ECO_IndicatorChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ECO_Indicator, callback);
    }

    @Override
    public int getVC_ELV_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ELV_Prsnt);
    }

    @Override
    public boolean registerVC_ELV_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ELV_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ELV_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ELV_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ELV_Prsnt, callback);
    }

    @Override
    public int getVC_EmodePrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EmodePrsnt);
    }

    @Override
    public boolean registerVC_EmodePrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EmodePrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EmodePrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EmodePrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EmodePrsnt, callback);
    }

    @Override
    public int getVC_EngPowerDrvMd_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EngPowerDrvMd_Prsnt);
    }

    @Override
    public boolean registerVC_EngPowerDrvMd_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EngPowerDrvMd_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EngPowerDrvMd_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EngPowerDrvMd_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EngPowerDrvMd_Prsnt, callback);
    }

    @Override
    public int getVC_ENTRY_EXIT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ENTRY_EXIT_CSO);
    }

    @Override
    public boolean registerVC_ENTRY_EXIT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ENTRY_EXIT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ENTRY_EXIT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ENTRY_EXIT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ENTRY_EXIT_CSO, callback);
    }

    @Override
    public int getVC_EPB_ON_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EPB_ON_CSO);
    }

    @Override
    public boolean registerVC_EPB_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EPB_ON_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EPB_ON_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EPB_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EPB_ON_CSO, callback);
    }

    @Override
    public int getVC_EPB_SERV_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EPB_SERV_CSO);
    }

    @Override
    public boolean registerVC_EPB_SERV_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EPB_SERV_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EPB_SERV_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EPB_SERV_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EPB_SERV_CSO, callback);
    }

    @Override
    public int getVC_EPS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_EPS_CSO);
    }

    @Override
    public boolean registerVC_EPS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_EPS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_EPS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_EPS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_EPS_CSO, callback);
    }

    @Override
    public int getVC_ESAVE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ESAVE_CSO);
    }

    @Override
    public boolean registerVC_ESAVE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ESAVE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ESAVE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ESAVE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ESAVE_CSO, callback);
    }

    @Override
    public int getVC_ESCDrvMd_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ESCDrvMd_Prsnt);
    }

    @Override
    public boolean registerVC_ESCDrvMd_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ESCDrvMd_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ESCDrvMd_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ESCDrvMd_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ESCDrvMd_Prsnt, callback);
    }

    @Override
    public int getVC_ESCL_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ESCL_PRSNT);
    }

    @Override
    public boolean registerVC_ESCL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ESCL_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ESCL_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ESCL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ESCL_PRSNT, callback);
    }

    @Override
    public int getVC_eShifter_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_eShifter_Prsnt);
    }

    @Override
    public boolean registerVC_eShifter_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_eShifter_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_eShifter_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_eShifter_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_eShifter_Prsnt, callback);
    }

    @Override
    public int getVC_FCW() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FCW);
    }

    @Override
    public boolean registerVC_FCWChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FCW, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FCWChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FCWChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FCW, callback);
    }

    @Override
    public int getVC_FCW_BRK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FCW_BRK_CSO);
    }

    @Override
    public boolean registerVC_FCW_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FCW_BRK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FCW_BRK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FCW_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FCW_BRK_CSO, callback);
    }

    @Override
    public int getVC_FCW_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FCW_CSO);
    }

    @Override
    public boolean registerVC_FCW_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FCW_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FCW_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FCW_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FCW_CSO, callback);
    }

    @Override
    public int getVC_FCW_SW_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FCW_SW_CSO);
    }

    @Override
    public boolean registerVC_FCW_SW_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FCW_SW_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FCW_SW_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FCW_SW_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FCW_SW_CSO, callback);
    }

    @Override
    public int getVC_FG_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FG_PRSNT);
    }

    @Override
    public boolean registerVC_FG_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FG_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FG_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FG_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FG_PRSNT, callback);
    }

    @Override
    public int getVC_FLSH_LMP_LK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FLSH_LMP_LK_CSO);
    }

    @Override
    public boolean registerVC_FLSH_LMP_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FLSH_LMP_LK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FLSH_LMP_LK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FLSH_LMP_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FLSH_LMP_LK_CSO, callback);
    }

    @Override
    public int getVC_FLSH_LMP_SLDR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FLSH_LMP_SLDR_CSO);
    }

    @Override
    public boolean registerVC_FLSH_LMP_SLDR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FLSH_LMP_SLDR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FLSH_LMP_SLDR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FLSH_LMP_SLDR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FLSH_LMP_SLDR_CSO, callback);
    }

    @Override
    public int getVC_FOBIKsafeENBL() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FOBIKsafeENBL);
    }

    @Override
    public boolean registerVC_FOBIKsafeENBLChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FOBIKsafeENBL, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FOBIKsafeENBLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FOBIKsafeENBLChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FOBIKsafeENBL, callback);
    }

    @Override
    public int getVC_FUEL_CAP() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_FUEL_CAP);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_FUEL_CAPChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_FUEL_CAP, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_FUEL_CAPChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_FUEL_CAPChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_FUEL_CAPChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_FUEL_CAP, callback);
    }

    @Override
    public int getVC_FUEL_SAV_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FUEL_SAV_CSO);
    }

    @Override
    public boolean registerVC_FUEL_SAV_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FUEL_SAV_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FUEL_SAV_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FUEL_SAV_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FUEL_SAV_CSO, callback);
    }

    @Override
    public int getVC_FULL_SPARE() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FULL_SPARE);
    }

    @Override
    public boolean registerVC_FULL_SPAREChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FULL_SPARE, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FULL_SPAREChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FULL_SPAREChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FULL_SPARE, callback);
    }

    @Override
    public int getVC_FullSpeedRange_FCW() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_FullSpeedRange_FCW);
    }

    @Override
    public boolean registerVC_FullSpeedRange_FCWChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_FullSpeedRange_FCW, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_FullSpeedRange_FCWChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_FullSpeedRange_FCWChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_FullSpeedRange_FCW, callback);
    }

    @Override
    public int getVC_Glovebox() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Glovebox);
    }

    @Override
    public boolean registerVC_GloveboxChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Glovebox, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_GloveboxChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_GloveboxChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Glovebox, callback);
    }

    @Override
    public int getVC_HANDS_FREE_LFT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HANDS_FREE_LFT_CSO);
    }

    @Override
    public boolean registerVC_HANDS_FREE_LFT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HANDS_FREE_LFT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HANDS_FREE_LFT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HANDS_FREE_LFT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HANDS_FREE_LFT_CSO, callback);
    }

    @Override
    public int getVC_HANDS_FREE_SLDR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HANDS_FREE_SLDR_CSO);
    }

    @Override
    public boolean registerVC_HANDS_FREE_SLDR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HANDS_FREE_SLDR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HANDS_FREE_SLDR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HANDS_FREE_SLDR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HANDS_FREE_SLDR_CSO, callback);
    }

    @Override
    public int getVC_HDC_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HDC_Prsnt);
    }

    @Override
    public boolean registerVC_HDC_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HDC_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HDC_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HDC_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HDC_Prsnt, callback);
    }

    @Override
    public int getVC_HdRstPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HdRstPrsnt);
    }

    @Override
    public boolean registerVC_HdRstPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HdRstPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HdRstPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HdRstPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HdRstPrsnt, callback);
    }

    @Override
    public int getVC_HID_HL() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HID_HL);
    }

    @Override
    public boolean registerVC_HID_HLChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HID_HL, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HID_HLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HID_HLChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HID_HL, callback);
    }

    @Override
    public int getVC_HL_DRP_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HL_DRP_CSO);
    }

    @Override
    public boolean registerVC_HL_DRP_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HL_DRP_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HL_DRP_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HL_DRP_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HL_DRP_CSO, callback);
    }

    @Override
    public int getVC_HL_OFF_DLY_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HL_OFF_DLY_CSO);
    }

    @Override
    public boolean registerVC_HL_OFF_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HL_OFF_DLY_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HL_OFF_DLY_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HL_OFF_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HL_OFF_DLY_CSO, callback);
    }

    @Override
    public int getVC_HL_WPR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HL_WPR_CSO);
    }

    @Override
    public boolean registerVC_HL_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HL_WPR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HL_WPR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HL_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HL_WPR_CSO, callback);
    }

    @Override
    public int getVC_HOLD_N_GO_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HOLD_N_GO_CSO);
    }

    @Override
    public boolean registerVC_HOLD_N_GO_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HOLD_N_GO_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HOLD_N_GO_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HOLD_N_GO_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HOLD_N_GO_CSO, callback);
    }

    @Override
    public int getVC_HRN_RMT_LK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HRN_RMT_LK_CSO);
    }

    @Override
    public boolean registerVC_HRN_RMT_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HRN_RMT_LK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HRN_RMT_LK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HRN_RMT_LK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HRN_RMT_LK_CSO, callback);
    }

    @Override
    public int getVC_HRN_RMT_LWR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HRN_RMT_LWR_CSO);
    }

    @Override
    public boolean registerVC_HRN_RMT_LWR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HRN_RMT_LWR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HRN_RMT_LWR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HRN_RMT_LWR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HRN_RMT_LWR_CSO, callback);
    }

    @Override
    public int getVC_HRN_RMT_ST_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HRN_RMT_ST_CSO);
    }

    @Override
    public boolean registerVC_HRN_RMT_ST_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HRN_RMT_ST_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HRN_RMT_ST_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HRN_RMT_ST_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HRN_RMT_ST_CSO, callback);
    }

    @Override
    public int getVC_HSA_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HSA_CSO);
    }

    @Override
    public boolean registerVC_HSA_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HSA_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HSA_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HSA_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HSA_CSO, callback);
    }

    @Override
    public int getVC_HVAC_Config() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HVAC_Config);
    }

    @Override
    public boolean registerVC_HVAC_ConfigChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HVAC_Config, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HVAC_ConfigChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HVAC_ConfigChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HVAC_Config, callback);
    }

    @Override
    public int getVC_HybridType() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_HybridType);
    }

    @Override
    public boolean registerVC_HybridTypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_HybridType, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_HybridTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_HybridTypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_HybridType, callback);
    }

    @Override
    public int getVC_ILL_APPRCH_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ILL_APPRCH_CSO);
    }

    @Override
    public boolean registerVC_ILL_APPRCH_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ILL_APPRCH_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ILL_APPRCH_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ILL_APPRCH_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ILL_APPRCH_CSO, callback);
    }

    @Override
    public int getVC_IntEC_MIRR() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_IntEC_MIRR);
    }

    @Override
    public boolean registerVC_IntEC_MIRRChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_IntEC_MIRR, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_IntEC_MIRRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_IntEC_MIRRChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_IntEC_MIRR, callback);
    }

    @Override
    public int getVC_KG_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_KG_Prsnt);
    }

    @Override
    public boolean registerVC_KG_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_KG_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_KG_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_KG_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_KG_Prsnt, callback);
    }

    @Override
    public int getVC_LDW() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LDW);
    }

    @Override
    public boolean registerVC_LDWChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LDW, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LDWChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LDWChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LDW, callback);
    }

    @Override
    public int getVC_LDW_ON_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LDW_ON_CSO);
    }

    @Override
    public boolean registerVC_LDW_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LDW_ON_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LDW_ON_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LDW_ON_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LDW_ON_CSO, callback);
    }

    @Override
    public int getVC_LDW_TRQ_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LDW_TRQ_CSO);
    }

    @Override
    public boolean registerVC_LDW_TRQ_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LDW_TRQ_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LDW_TRQ_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LDW_TRQ_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LDW_TRQ_CSO, callback);
    }

    @Override
    public int getVC_LDW_WRN_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LDW_WRN_CSO);
    }

    @Override
    public boolean registerVC_LDW_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LDW_WRN_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LDW_WRN_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LDW_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LDW_WRN_CSO, callback);
    }

    @Override
    public int getVC_LGHT_RMT_LWR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LGHT_RMT_LWR_CSO);
    }

    @Override
    public boolean registerVC_LGHT_RMT_LWR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LGHT_RMT_LWR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LGHT_RMT_LWR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LGHT_RMT_LWR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LGHT_RMT_LWR_CSO, callback);
    }

    @Override
    public int getVC_LgtLdPressFtTr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_LgtLdPressFtTr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_LgtLdPressFtTrChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_LgtLdPressFtTr, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_LgtLdPressFtTrChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_LgtLdPressFtTrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_LgtLdPressFtTrChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_LgtLdPressFtTr, callback);
    }

    @Override
    public int getVC_LgtLdPressRrTr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_LgtLdPressRrTr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_LgtLdPressRrTrChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_LgtLdPressRrTr, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_LgtLdPressRrTrChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_LgtLdPressRrTrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_LgtLdPressRrTrChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_LgtLdPressRrTr, callback);
    }

    @Override
    public int getVC_LHD_RHD() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LHD_RHD);
    }

    @Override
    public boolean registerVC_LHD_RHDChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LHD_RHD, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LHD_RHDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LHD_RHDChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LHD_RHD, callback);
    }

    @Override
    public int getVC_Liftgate_Trunk() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Liftgate_Trunk);
    }

    @Override
    public boolean registerVC_Liftgate_TrunkChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Liftgate_Trunk, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Liftgate_TrunkChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Liftgate_TrunkChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Liftgate_Trunk, callback);
    }

    @Override
    public int getVC_LUCI_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_LUCI_PRSNT);
    }

    @Override
    public boolean registerVC_LUCI_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_LUCI_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_LUCI_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_LUCI_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_LUCI_PRSNT, callback);
    }

    @Override
    public int getVC_MaseratiMd() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_MaseratiMd);
    }

    @Override
    public boolean registerVC_MaseratiMdChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_MaseratiMd, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_MaseratiMdChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_MaseratiMdChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_MaseratiMd, callback);
    }

    @Override
    public int getVC_MAX_VEH_SPD() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_MAX_VEH_SPD);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_MAX_VEH_SPDChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_MAX_VEH_SPD, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_MAX_VEH_SPDChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_MAX_VEH_SPDChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_MAX_VEH_SPDChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_MAX_VEH_SPD, callback);
    }

    @Override
    public int getVC_MaxLdPressFtTr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_MaxLdPressFtTr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_MaxLdPressFtTrChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_MaxLdPressFtTr, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_MaxLdPressFtTrChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_MaxLdPressFtTrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_MaxLdPressFtTrChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_MaxLdPressFtTr, callback);
    }

    @Override
    public int getVC_MaxLdPressRrTr() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_MaxLdPressRrTr);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_MaxLdPressRrTrChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_MaxLdPressRrTr, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_MaxLdPressRrTrChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_MaxLdPressRrTrChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_MaxLdPressRrTrChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_MaxLdPressRrTr, callback);
    }

    @Override
    public int getVC_MemoryDRVMD_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_MemoryDRVMD_Prsnt);
    }

    @Override
    public boolean registerVC_MemoryDRVMD_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_MemoryDRVMD_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_MemoryDRVMD_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_MemoryDRVMD_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_MemoryDRVMD_Prsnt, callback);
    }

    @Override
    public int getVC_MOC_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_MOC_Type);
    }

    @Override
    public boolean registerVC_MOC_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_MOC_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_MOC_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_MOC_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_MOC_Type, callback);
    }

    @Override
    public int getVC_MODEL_YEAR() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_MODEL_YEAR);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_MODEL_YEARChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_MODEL_YEAR, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_MODEL_YEARChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_MODEL_YEARChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_MODEL_YEARChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_MODEL_YEAR, callback);
    }

    @Override
    public int getVC_NAV_TRN_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_NAV_TRN_CSO);
    }

    @Override
    public boolean registerVC_NAV_TRN_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_NAV_TRN_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_NAV_TRN_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_NAV_TRN_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_NAV_TRN_CSO, callback);
    }

    @Override
    public int getVC_NonReg_TPIS() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_NonReg_TPIS);
    }

    @Override
    public boolean registerVC_NonReg_TPISChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_NonReg_TPIS, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_NonReg_TPISChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_NonReg_TPISChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_NonReg_TPIS, callback);
    }

    @Override
    public int getVC_OffRoad() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_OffRoad);
    }

    @Override
    public boolean registerVC_OffRoadChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_OffRoad, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_OffRoadChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_OffRoadChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_OffRoad, callback);
    }

    @Override
    public int getVC_OFFroad_Camera() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_OFFroad_Camera);
    }

    @Override
    public boolean registerVC_OFFroad_CameraChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_OFFroad_Camera, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_OFFroad_CameraChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_OFFroad_CameraChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_OFFroad_Camera, callback);
    }

    @Override
    public int getVC_OFFRoadModePrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_OFFRoadModePrsnt);
    }

    @Override
    public boolean registerVC_OFFRoadModePrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_OFFRoadModePrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_OFFRoadModePrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_OFFRoadModePrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_OFFRoadModePrsnt, callback);
    }

    @Override
    public int getVC_OffRoadPg() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_OffRoadPg);
    }

    @Override
    public boolean registerVC_OffRoadPgChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_OffRoadPg, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_OffRoadPgChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_OffRoadPgChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_OffRoadPg, callback);
    }

    @Override
    public int getVC_PADDLE_SHIFT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PADDLE_SHIFT_CSO);
    }

    @Override
    public boolean registerVC_PADDLE_SHIFT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PADDLE_SHIFT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PADDLE_SHIFT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PADDLE_SHIFT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PADDLE_SHIFT_CSO, callback);
    }

    @Override
    public int getVC_PADS_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PADS_Prsnt);
    }

    @Override
    public boolean registerVC_PADS_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PADS_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PADS_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PADS_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PADS_Prsnt, callback);
    }

    @Override
    public int getVC_ParkStopPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ParkStopPrsnt);
    }

    @Override
    public boolean registerVC_ParkStopPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ParkStopPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ParkStopPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ParkStopPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ParkStopPrsnt, callback);
    }

    @Override
    public int getVC_PBTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PBTyp);
    }

    @Override
    public boolean registerVC_PBTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PBTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PBTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PBTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PBTyp, callback);
    }

    @Override
    public int getVC_PCS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PCS_CSO);
    }

    @Override
    public boolean registerVC_PCS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PCS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PCS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PCS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PCS_CSO, callback);
    }

    @Override
    public int getVC_PDDL_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PDDL_PRSNT);
    }

    @Override
    public boolean registerVC_PDDL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PDDL_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PDDL_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PDDL_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PDDL_PRSNT, callback);
    }

    @Override
    public int getVC_PdlsMdPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PdlsMdPrsnt);
    }

    @Override
    public boolean registerVC_PdlsMdPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PdlsMdPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PdlsMdPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PdlsMdPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PdlsMdPrsnt, callback);
    }

    @Override
    public int getVC_PE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PE_CSO);
    }

    @Override
    public boolean registerVC_PE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PE_CSO, callback);
    }

    @Override
    public int getVC_PE_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PE_Prsnt);
    }

    @Override
    public boolean registerVC_PE_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PE_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PE_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PE_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PE_Prsnt, callback);
    }

    @Override
    public int getVC_PER_SHFT_ENBL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PER_SHFT_ENBL_CSO);
    }

    @Override
    public boolean registerVC_PER_SHFT_ENBL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PER_SHFT_ENBL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PER_SHFT_ENBL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PER_SHFT_ENBL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PER_SHFT_ENBL_CSO, callback);
    }

    @Override
    public int getVC_PER_SHFT_RPM_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PER_SHFT_RPM_CSO);
    }

    @Override
    public boolean registerVC_PER_SHFT_RPM_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PER_SHFT_RPM_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PER_SHFT_RPM_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PER_SHFT_RPM_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PER_SHFT_RPM_CSO, callback);
    }

    @Override
    public int getVC_PLG_CHM_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PLG_CHM_CSO);
    }

    @Override
    public boolean registerVC_PLG_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PLG_CHM_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PLG_CHM_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PLG_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PLG_CHM_CSO, callback);
    }

    @Override
    public int getVC_POLICE() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_POLICE);
    }

    @Override
    public boolean registerVC_POLICEChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_POLICE, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_POLICEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_POLICEChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_POLICE, callback);
    }

    @Override
    public int getVC_POLICE_PE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_POLICE_PE_CSO);
    }

    @Override
    public boolean registerVC_POLICE_PE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_POLICE_PE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_POLICE_PE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_POLICE_PE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_POLICE_PE_CSO, callback);
    }

    @Override
    public int getVC_POWER_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_POWER_CSO);
    }

    @Override
    public boolean registerVC_POWER_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_POWER_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_POWER_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_POWER_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_POWER_CSO, callback);
    }

    @Override
    public int getVC_PP_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PP_Prsnt);
    }

    @Override
    public boolean registerVC_PP_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PP_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PP_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PP_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PP_Prsnt, callback);
    }

    @Override
    public int getVC_PPPA_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PPPA_Prsnt);
    }

    @Override
    public boolean registerVC_PPPA_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PPPA_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PPPA_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PPPA_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PPPA_Prsnt, callback);
    }

    @Override
    public int getVC_Prem_TPM() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Prem_TPM);
    }

    @Override
    public boolean registerVC_Prem_TPMChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Prem_TPM, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Prem_TPMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Prem_TPMChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Prem_TPM, callback);
    }

    @Override
    public int getVC_PRESSURE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRESSURE_CSO);
    }

    @Override
    public boolean registerVC_PRESSURE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRESSURE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRESSURE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRESSURE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRESSURE_CSO, callback);
    }

    @Override
    public int getVC_PRK_ASST_TYPE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRK_ASST_TYPE_CSO);
    }

    @Override
    public boolean registerVC_PRK_ASST_TYPE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRK_ASST_TYPE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRK_ASST_TYPE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRK_ASST_TYPE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRK_ASST_TYPE_CSO, callback);
    }

    @Override
    public int getVC_PRK_AST_BRK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRK_AST_BRK_CSO);
    }

    @Override
    public boolean registerVC_PRK_AST_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRK_AST_BRK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRK_AST_BRK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRK_AST_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRK_AST_BRK_CSO, callback);
    }

    @Override
    public int getVC_PRK_AST_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRK_AST_CSO);
    }

    @Override
    public boolean registerVC_PRK_AST_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRK_AST_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRK_AST_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRK_AST_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRK_AST_CSO, callback);
    }

    @Override
    public int getVC_PRK_FT_VOL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRK_FT_VOL_CSO);
    }

    @Override
    public boolean registerVC_PRK_FT_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRK_FT_VOL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRK_FT_VOL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRK_FT_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRK_FT_VOL_CSO, callback);
    }

    @Override
    public int getVC_PRK_RR_VOL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PRK_RR_VOL_CSO);
    }

    @Override
    public boolean registerVC_PRK_RR_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PRK_RR_VOL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PRK_RR_VOL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PRK_RR_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PRK_RR_VOL_CSO, callback);
    }

    @Override
    public int getVC_PTO_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PTO_CSO);
    }

    @Override
    public boolean registerVC_PTO_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PTO_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PTO_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PTO_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PTO_CSO, callback);
    }

    @Override
    public int getVC_PTS_Config() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PTS_Config);
    }

    @Override
    public boolean registerVC_PTS_ConfigChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PTS_Config, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PTS_ConfigChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PTS_ConfigChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PTS_Config, callback);
    }

    @Override
    public int getVC_PTS_DispTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PTS_DispTyp);
    }

    @Override
    public boolean registerVC_PTS_DispTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PTS_DispTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PTS_DispTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PTS_DispTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PTS_DispTyp, callback);
    }

    @Override
    public int getVC_PWR_FLD_MRR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PWR_FLD_MRR_CSO);
    }

    @Override
    public boolean registerVC_PWR_FLD_MRR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PWR_FLD_MRR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PWR_FLD_MRR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PWR_FLD_MRR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PWR_FLD_MRR_CSO, callback);
    }

    @Override
    public int getVC_PWR_LFT_GT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PWR_LFT_GT);
    }

    @Override
    public boolean registerVC_PWR_LFT_GTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PWR_LFT_GT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PWR_LFT_GTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PWR_LFT_GTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PWR_LFT_GT, callback);
    }

    @Override
    public int getVC_PWR_LT_SLDR() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PWR_LT_SLDR);
    }

    @Override
    public boolean registerVC_PWR_LT_SLDRChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PWR_LT_SLDR, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PWR_LT_SLDRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PWR_LT_SLDRChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PWR_LT_SLDR, callback);
    }

    @Override
    public int getVC_PWR_RT_SLDR() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PWR_RT_SLDR);
    }

    @Override
    public boolean registerVC_PWR_RT_SLDRChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PWR_RT_SLDR, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PWR_RT_SLDRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PWR_RT_SLDRChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PWR_RT_SLDR, callback);
    }

    @Override
    public int getVC_PwrIvtrTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_PwrIvtrTyp);
    }

    @Override
    public boolean registerVC_PwrIvtrTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_PwrIvtrTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_PwrIvtrTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_PwrIvtrTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_PwrIvtrTyp, callback);
    }

    @Override
    public int getVC_RAIN_WPR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RAIN_WPR_CSO);
    }

    @Override
    public boolean registerVC_RAIN_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RAIN_WPR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RAIN_WPR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RAIN_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RAIN_WPR_CSO, callback);
    }

    @Override
    public int getVC_RainSnsPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RainSnsPrsnt);
    }

    @Override
    public boolean registerVC_RainSnsPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RainSnsPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RainSnsPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RainSnsPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RainSnsPrsnt, callback);
    }

    @Override
    public int getVC_RDY_DRV_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RDY_DRV_CSO);
    }

    @Override
    public boolean registerVC_RDY_DRV_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RDY_DRV_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RDY_DRV_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RDY_DRV_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RDY_DRV_CSO, callback);
    }

    @Override
    public int getVC_REAR_CMRA_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_REAR_CMRA_CSO);
    }

    @Override
    public boolean registerVC_REAR_CMRA_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_REAR_CMRA_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_REAR_CMRA_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_REAR_CMRA_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_REAR_CMRA_CSO, callback);
    }

    @Override
    public int getVC_REAR_CMRA_DLY_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_REAR_CMRA_DLY_CSO);
    }

    @Override
    public boolean registerVC_REAR_CMRA_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_REAR_CMRA_DLY_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_REAR_CMRA_DLY_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_REAR_CMRA_DLY_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_REAR_CMRA_DLY_CSO, callback);
    }

    @Override
    public int getVC_RearDoorLocks2DCM() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RearDoorLocks2DCM);
    }

    @Override
    public boolean registerVC_RearDoorLocks2DCMChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RearDoorLocks2DCM, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RearDoorLocks2DCMChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RearDoorLocks2DCMChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RearDoorLocks2DCM, callback);
    }

    @Override
    public int getVC_RedKey() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RedKey);
    }

    @Override
    public boolean registerVC_RedKeyChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RedKey, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RedKeyChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RedKeyChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RedKey, callback);
    }

    @Override
    public int getVC_RemStPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RemStPrsnt);
    }

    @Override
    public boolean registerVC_RemStPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RemStPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RemStPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RemStPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RemStPrsnt, callback);
    }

    @Override
    public int getVC_RKE_MEM_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RKE_MEM_CSO);
    }

    @Override
    public boolean registerVC_RKE_MEM_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RKE_MEM_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RKE_MEM_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RKE_MEM_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RKE_MEM_CSO, callback);
    }

    @Override
    public int getVC_RKE_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RKE_PRSNT);
    }

    @Override
    public boolean registerVC_RKE_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RKE_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RKE_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RKE_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RKE_PRSNT, callback);
    }

    @Override
    public int getVC_RKE_UNLK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RKE_UNLK_CSO);
    }

    @Override
    public boolean registerVC_RKE_UNLK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RKE_UNLK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RKE_UNLK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RKE_UNLK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RKE_UNLK_CSO, callback);
    }

    @Override
    public int getVC_RR_DuallyPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RR_DuallyPrsnt);
    }

    @Override
    public boolean registerVC_RR_DuallyPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RR_DuallyPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RR_DuallyPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RR_DuallyPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RR_DuallyPrsnt, callback);
    }

    @Override
    public int getVC_RunFlatTirePrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RunFlatTirePrsnt);
    }

    @Override
    public boolean registerVC_RunFlatTirePrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RunFlatTirePrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RunFlatTirePrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RunFlatTirePrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RunFlatTirePrsnt, callback);
    }

    @Override
    public int getVC_RVCM_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_RVCM_Prsnt);
    }

    @Override
    public boolean registerVC_RVCM_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_RVCM_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_RVCM_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_RVCM_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_RVCM_Prsnt, callback);
    }

    @Override
    public int getVC_SBR_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SBR_Prsnt);
    }

    @Override
    public boolean registerVC_SBR_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SBR_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SBR_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SBR_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SBR_Prsnt, callback);
    }

    @Override
    public int getVC_SCR_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SCR_Prsnt);
    }

    @Override
    public boolean registerVC_SCR_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SCR_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SCR_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SCR_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SCR_Prsnt, callback);
    }

    @Override
    public int getVC_SecLkPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SecLkPrsnt);
    }

    @Override
    public boolean registerVC_SecLkPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SecLkPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SecLkPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SecLkPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SecLkPrsnt, callback);
    }

    @Override
    public int getVC_SecPrkPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SecPrkPrsnt);
    }

    @Override
    public boolean registerVC_SecPrkPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SecPrkPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SecPrkPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SecPrkPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SecPrkPrsnt, callback);
    }

    @Override
    public int getVC_ShftInd_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ShftInd_Prsnt);
    }

    @Override
    public boolean registerVC_ShftInd_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ShftInd_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ShftInd_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ShftInd_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ShftInd_Prsnt, callback);
    }

    @Override
    public int getVC_ShftrTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ShftrTyp);
    }

    @Override
    public boolean registerVC_ShftrTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ShftrTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ShftrTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ShftrTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ShftrTyp, callback);
    }

    @Override
    public int getVC_SKIM_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SKIM_PRSNT);
    }

    @Override
    public boolean registerVC_SKIM_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SKIM_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SKIM_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SKIM_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SKIM_PRSNT, callback);
    }

    @Override
    public int getVC_SLD_DR_ALRT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SLD_DR_ALRT_CSO);
    }

    @Override
    public boolean registerVC_SLD_DR_ALRT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SLD_DR_ALRT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SLD_DR_ALRT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SLD_DR_ALRT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SLD_DR_ALRT_CSO, callback);
    }

    @Override
    public int getVC_SLD_DR_CHM_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SLD_DR_CHM_CSO);
    }

    @Override
    public boolean registerVC_SLD_DR_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SLD_DR_CHM_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SLD_DR_CHM_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SLD_DR_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SLD_DR_CHM_CSO, callback);
    }

    @Override
    public int getVC_SmartAlternator() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SmartAlternator);
    }

    @Override
    public boolean registerVC_SmartAlternatorChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SmartAlternator, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SmartAlternatorChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SmartAlternatorChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SmartAlternator, callback);
    }

    @Override
    public int getVC_SpdLmt_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SpdLmt_PRSNT);
    }

    @Override
    public boolean registerVC_SpdLmt_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SpdLmt_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SpdLmt_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SpdLmt_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SpdLmt_PRSNT, callback);
    }

    @Override
    public int getVC_SpecialPKG() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SpecialPKG);
    }

    @Override
    public boolean registerVC_SpecialPKGChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SpecialPKG, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SpecialPKGChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SpecialPKGChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SpecialPKG, callback);
    }

    @Override
    public int getVC_SpecialPKG_IC() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SpecialPKG_IC);
    }

    @Override
    public boolean registerVC_SpecialPKG_ICChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SpecialPKG_IC, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SpecialPKG_ICChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SpecialPKG_ICChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SpecialPKG_IC, callback);
    }

    @Override
    public int getVC_SPEED_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SPEED_CSO);
    }

    @Override
    public boolean registerVC_SPEED_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SPEED_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SPEED_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SPEED_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SPEED_CSO, callback);
    }

    @Override
    public int getVC_SPEED_WARNING_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SPEED_WARNING_CSO);
    }

    @Override
    public boolean registerVC_SPEED_WARNING_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SPEED_WARNING_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SPEED_WARNING_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SPEED_WARNING_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SPEED_WARNING_CSO, callback);
    }

    @Override
    public int getVC_SPORT_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SPORT_PRSNT);
    }

    @Override
    public boolean registerVC_SPORT_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SPORT_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SPORT_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SPORT_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SPORT_PRSNT, callback);
    }

    @Override
    public int getVC_SRT_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SRT_PRSNT);
    }

    @Override
    public boolean registerVC_SRT_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SRT_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SRT_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SRT_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SRT_PRSNT, callback);
    }

    @Override
    public int getVC_SSC_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SSC_Prsnt);
    }

    @Override
    public boolean registerVC_SSC_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SSC_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SSC_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SSC_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SSC_Prsnt, callback);
    }

    @Override
    public int getVC_STP_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_STP_PRSNT);
    }

    @Override
    public boolean registerVC_STP_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_STP_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_STP_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_STP_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_STP_PRSNT, callback);
    }

    @Override
    public float getVC_Strng_Rt_0() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_0);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_0Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_0, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_0Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_0Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_0Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_0, callback);
    }

    @Override
    public float getVC_Strng_Rt_Mns1() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_Mns1);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_Mns1Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_Mns1, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_Mns1Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_Mns1Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_Mns1Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_Mns1, callback);
    }

    @Override
    public float getVC_Strng_Rt_Mns2() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_Mns2);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_Mns2Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_Mns2, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_Mns2Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_Mns2Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_Mns2Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_Mns2, callback);
    }

    @Override
    public float getVC_Strng_Rt_Mns3() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_Mns3);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_Mns3Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_Mns3, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_Mns3Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_Mns3Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_Mns3Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_Mns3, callback);
    }

    @Override
    public float getVC_Strng_Rt_Mns4() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_Mns4);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_Mns4Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_Mns4, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_Mns4Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_Mns4Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_Mns4Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_Mns4, callback);
    }

    @Override
    public float getVC_Strng_Rt_Mns5() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_Mns5);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_Mns5Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_Mns5, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_Mns5Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_Mns5Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_Mns5Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_Mns5, callback);
    }

    @Override
    public float getVC_Strng_Rt_pls1() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_pls1);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_pls1Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_pls1, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_pls1Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_pls1Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_pls1Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_pls1, callback);
    }

    @Override
    public float getVC_Strng_Rt_pls2() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_pls2);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_pls2Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_pls2, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_pls2Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_pls2Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_pls2Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_pls2, callback);
    }

    @Override
    public float getVC_Strng_Rt_pls3() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_pls3);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_pls3Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_pls3, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_pls3Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_pls3Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_pls3Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_pls3, callback);
    }

    @Override
    public float getVC_Strng_Rt_pls4() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_pls4);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_pls4Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_pls4, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_pls4Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_pls4Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_pls4Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_pls4, callback);
    }

    @Override
    public float getVC_Strng_Rt_pls5() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_Strng_Rt_pls5);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_Strng_Rt_pls5Change(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Strng_Rt_pls5, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_Strng_Rt_pls5Change(Float.MAX_VALUE);
                } else {
                    callback.onVC_Strng_Rt_pls5Change((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_Strng_Rt_pls5Change(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Strng_Rt_pls5, callback);
    }

    @Override
    public int getVC_SUNR_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SUNR_Prsnt);
    }

    @Override
    public boolean registerVC_SUNR_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SUNR_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SUNR_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SUNR_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SUNR_Prsnt, callback);
    }

    @Override
    public int getVC_SunShade_Present() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SunShade_Present);
    }

    @Override
    public boolean registerVC_SunShade_PresentChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SunShade_Present, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SunShade_PresentChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SunShade_PresentChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SunShade_Present, callback);
    }

    @Override
    public int getVC_Suspension_Type() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Suspension_Type);
    }

    @Override
    public boolean registerVC_Suspension_TypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Suspension_Type, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Suspension_TypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Suspension_TypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Suspension_Type, callback);
    }

    @Override
    public int getVC_SuspPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SuspPrsnt);
    }

    @Override
    public boolean registerVC_SuspPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SuspPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SuspPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SuspPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SuspPrsnt, callback);
    }

    @Override
    public int getVC_SVC_DELAY_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SVC_DELAY_CSO);
    }

    @Override
    public boolean registerVC_SVC_DELAY_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SVC_DELAY_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SVC_DELAY_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SVC_DELAY_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SVC_DELAY_CSO, callback);
    }

    @Override
    public int getVC_SVC_GRIDLINES_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SVC_GRIDLINES_CSO);
    }

    @Override
    public boolean registerVC_SVC_GRIDLINES_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SVC_GRIDLINES_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SVC_GRIDLINES_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SVC_GRIDLINES_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SVC_GRIDLINES_CSO, callback);
    }

    @Override
    public int getVC_SVC_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_SVC_Prsnt);
    }

    @Override
    public boolean registerVC_SVC_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_SVC_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_SVC_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_SVC_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_SVC_Prsnt, callback);
    }

    @Override
    public float getVC_TCASE_HI_RATIO() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_TCASE_HI_RATIO);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_TCASE_HI_RATIOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TCASE_HI_RATIO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_TCASE_HI_RATIOChange(Float.MAX_VALUE);
                } else {
                    callback.onVC_TCASE_HI_RATIOChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_TCASE_HI_RATIOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TCASE_HI_RATIO, callback);
    }

    @Override
    public float getVC_TCASE_LO_RATIO() throws PropertyNotSupported {
        int value = getInt(CAEStatic.VC_TCASE_LO_RATIO);
        if (value == Integer.MAX_VALUE) {
            return Float.MAX_VALUE;
        }
        return (float)value;
    }

    @Override
    public boolean registerVC_TCASE_LO_RATIOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TCASE_LO_RATIO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                if (value == Integer.MAX_VALUE) {
                    callback.onVC_TCASE_LO_RATIOChange(Float.MAX_VALUE);
                } else {
                    callback.onVC_TCASE_LO_RATIOChange((float)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_TCASE_LO_RATIOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TCASE_LO_RATIO, callback);
    }

    @Override
    public int getVC_TcaseTyp() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TcaseTyp);
    }

    @Override
    public boolean registerVC_TcaseTypChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TcaseTyp, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TcaseTypChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TcaseTypChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TcaseTyp, callback);
    }

    @Override
    public int getVC_TEEN_AUTO_HB_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_AUTO_HB_CSO);
    }

    @Override
    public boolean registerVC_TEEN_AUTO_HB_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_AUTO_HB_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_AUTO_HB_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_AUTO_HB_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_AUTO_HB_CSO, callback);
    }

    @Override
    public int getVC_TEEN_BLIND_SPOT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_BLIND_SPOT_CSO);
    }

    @Override
    public boolean registerVC_TEEN_BLIND_SPOT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_BLIND_SPOT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_BLIND_SPOT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_BLIND_SPOT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_BLIND_SPOT_CSO, callback);
    }

    @Override
    public int getVC_TEEN_FCW_BRK_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_FCW_BRK_CSO);
    }

    @Override
    public boolean registerVC_TEEN_FCW_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_FCW_BRK_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_FCW_BRK_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_FCW_BRK_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_FCW_BRK_CSO, callback);
    }

    @Override
    public int getVC_TEEN_FCW_SENS_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_FCW_SENS_CSO);
    }

    @Override
    public boolean registerVC_TEEN_FCW_SENS_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_FCW_SENS_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_FCW_SENS_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_FCW_SENS_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_FCW_SENS_CSO, callback);
    }

    @Override
    public int getVC_TEEN_FT_PRK_VOL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_FT_PRK_VOL_CSO);
    }

    @Override
    public boolean registerVC_TEEN_FT_PRK_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_FT_PRK_VOL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_FT_PRK_VOL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_FT_PRK_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_FT_PRK_VOL_CSO, callback);
    }

    @Override
    public int getVC_TEEN_FUEL_POPUP_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_FUEL_POPUP_CSO);
    }

    @Override
    public boolean registerVC_TEEN_FUEL_POPUP_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_FUEL_POPUP_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_FUEL_POPUP_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_FUEL_POPUP_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_FUEL_POPUP_CSO, callback);
    }

    @Override
    public int getVC_TEEN_FUEL_WRN_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_FUEL_WRN_CSO);
    }

    @Override
    public boolean registerVC_TEEN_FUEL_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_FUEL_WRN_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_FUEL_WRN_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_FUEL_WRN_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_FUEL_WRN_CSO, callback);
    }

    @Override
    public int getVC_TEEN_LGHT_WPR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_LGHT_WPR_CSO);
    }

    @Override
    public boolean registerVC_TEEN_LGHT_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_LGHT_WPR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_LGHT_WPR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_LGHT_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_LGHT_WPR_CSO, callback);
    }

    @Override
    public int getVC_TEEN_MAX_SPEED_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_MAX_SPEED_CSO);
    }

    @Override
    public boolean registerVC_TEEN_MAX_SPEED_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_MAX_SPEED_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_MAX_SPEED_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_MAX_SPEED_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_MAX_SPEED_CSO, callback);
    }

    @Override
    public int getVC_TEEN_PLG_CHIME_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_PLG_CHIME_CSO);
    }

    @Override
    public boolean registerVC_TEEN_PLG_CHIME_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_PLG_CHIME_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_PLG_CHIME_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_PLG_CHIME_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_PLG_CHIME_CSO, callback);
    }

    @Override
    public int getVC_TEEN_PRK_ASST_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_PRK_ASST_CSO);
    }

    @Override
    public boolean registerVC_TEEN_PRK_ASST_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_PRK_ASST_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_PRK_ASST_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_PRK_ASST_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_PRK_ASST_CSO, callback);
    }

    @Override
    public int getVC_TEEN_RAIN_WPR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_RAIN_WPR_CSO);
    }

    @Override
    public boolean registerVC_TEEN_RAIN_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_RAIN_WPR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_RAIN_WPR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_RAIN_WPR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_RAIN_WPR_CSO, callback);
    }

    @Override
    public int getVC_TEEN_RR_PRK_VOL_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_RR_PRK_VOL_CSO);
    }

    @Override
    public boolean registerVC_TEEN_RR_PRK_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_RR_PRK_VOL_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_RR_PRK_VOL_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_RR_PRK_VOL_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_RR_PRK_VOL_CSO, callback);
    }

    @Override
    public int getVC_TEEN_SLD_DR_ALRT_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_SLD_DR_ALRT_CSO);
    }

    @Override
    public boolean registerVC_TEEN_SLD_DR_ALRT_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_SLD_DR_ALRT_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_SLD_DR_ALRT_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_SLD_DR_ALRT_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_SLD_DR_ALRT_CSO, callback);
    }

    @Override
    public int getVC_TEEN_SLD_DR_CHM_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEEN_SLD_DR_CHM_CSO);
    }

    @Override
    public boolean registerVC_TEEN_SLD_DR_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEEN_SLD_DR_CHM_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEEN_SLD_DR_CHM_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEEN_SLD_DR_CHM_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEEN_SLD_DR_CHM_CSO, callback);
    }

    @Override
    public int getVC_TeenKey() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TeenKey);
    }

    @Override
    public boolean registerVC_TeenKeyChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TeenKey, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TeenKeyChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TeenKeyChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TeenKey, callback);
    }

    @Override
    public int getVC_TEMP_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEMP_CSO);
    }

    @Override
    public boolean registerVC_TEMP_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEMP_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEMP_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEMP_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEMP_CSO, callback);
    }

    @Override
    public int getVC_TEMP_DISP() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TEMP_DISP);
    }

    @Override
    public boolean registerVC_TEMP_DISPChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TEMP_DISP, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TEMP_DISPChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TEMP_DISPChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TEMP_DISP, callback);
    }

    @Override
    public int getVC_ThatchamPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_ThatchamPrsnt);
    }

    @Override
    public boolean registerVC_ThatchamPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_ThatchamPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_ThatchamPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_ThatchamPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_ThatchamPrsnt, callback);
    }

    @Override
    public int getVC_TIRE_CIRCUMF() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_TIRE_CIRCUMF);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_TIRE_CIRCUMFChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_TIRE_CIRCUMF, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_TIRE_CIRCUMFChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_TIRE_CIRCUMFChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_TIRE_CIRCUMFChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_TIRE_CIRCUMF, callback);
    }

    @Override
    public int getVC_TireCircumfFT() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.VC_TireCircumfFT);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerVC_TireCircumfFTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.VC_TireCircumfFT, new ManagerFloatChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleConfigManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onVC_TireCircumfFTChange(Integer.MAX_VALUE);
                } else {
                    callback.onVC_TireCircumfFTChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterVC_TireCircumfFTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.VC_TireCircumfFT, callback);
    }

    @Override
    public int getVC_TLC_PRSNT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TLC_PRSNT);
    }

    @Override
    public boolean registerVC_TLC_PRSNTChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TLC_PRSNT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TLC_PRSNTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TLC_PRSNTChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TLC_PRSNT, callback);
    }

    @Override
    public int getVC_TLT_MRR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TLT_MRR_CSO);
    }

    @Override
    public boolean registerVC_TLT_MRR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TLT_MRR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TLT_MRR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TLT_MRR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TLT_MRR_CSO, callback);
    }

    @Override
    public int getVC_TORQUE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TORQUE_CSO);
    }

    @Override
    public boolean registerVC_TORQUE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TORQUE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TORQUE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TORQUE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TORQUE_CSO, callback);
    }

    @Override
    public int getVC_TPMS_Configuration() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TPMS_Configuration);
    }

    @Override
    public boolean registerVC_TPMS_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TPMS_Configuration, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TPMS_ConfigurationChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TPMS_ConfigurationChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TPMS_Configuration, callback);
    }

    @Override
    public int getVC_TrailerTPM_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TrailerTPM_Prsnt);
    }

    @Override
    public boolean registerVC_TrailerTPM_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TrailerTPM_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TrailerTPM_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TrailerTPM_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TrailerTPM_Prsnt, callback);
    }

    @Override
    public int getVC_Trans_Equipped() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Trans_Equipped);
    }

    @Override
    public boolean registerVC_Trans_EquippedChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Trans_Equipped, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Trans_EquippedChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Trans_EquippedChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Trans_Equipped, callback);
    }

    @Override
    public int getVC_Trans_N_Hold_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_Trans_N_Hold_Prsnt);
    }

    @Override
    public boolean registerVC_Trans_N_Hold_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_Trans_N_Hold_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_Trans_N_Hold_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_Trans_N_Hold_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_Trans_N_Hold_Prsnt, callback);
    }

    @Override
    public int getVC_TransType() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TransType);
    }

    @Override
    public boolean registerVC_TransTypeChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TransType, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TransTypeChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TransTypeChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TransType, callback);
    }

    @Override
    public int getVC_TRLR_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TRLR_CSO);
    }

    @Override
    public boolean registerVC_TRLR_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TRLR_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TRLR_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TRLR_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TRLR_CSO, callback);
    }

    @Override
    public int getVC_TRLR_NAME_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TRLR_NAME_CSO);
    }

    @Override
    public boolean registerVC_TRLR_NAME_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TRLR_NAME_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TRLR_NAME_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TRLR_NAME_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TRLR_NAME_CSO, callback);
    }

    @Override
    public int getVC_TRLR_TYPE_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TRLR_TYPE_CSO);
    }

    @Override
    public boolean registerVC_TRLR_TYPE_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TRLR_TYPE_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TRLR_TYPE_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TRLR_TYPE_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TRLR_TYPE_CSO, callback);
    }

    @Override
    public int getVC_TRNS_MD_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TRNS_MD_CSO);
    }

    @Override
    public boolean registerVC_TRNS_MD_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TRNS_MD_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TRNS_MD_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TRNS_MD_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TRNS_MD_CSO, callback);
    }

    @Override
    public int getVC_TrnsDrvMdPrsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TrnsDrvMdPrsnt);
    }

    @Override
    public boolean registerVC_TrnsDrvMdPrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TrnsDrvMdPrsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TrnsDrvMdPrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TrnsDrvMdPrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TrnsDrvMdPrsnt, callback);
    }

    @Override
    public int getVC_TSBM_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_TSBM_Prsnt);
    }

    @Override
    public boolean registerVC_TSBM_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_TSBM_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_TSBM_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_TSBM_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_TSBM_Prsnt, callback);
    }

    @Override
    public int getVC_UNIT_SET_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_UNIT_SET_CSO);
    }

    @Override
    public boolean registerVC_UNIT_SET_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_UNIT_SET_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_UNIT_SET_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_UNIT_SET_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_UNIT_SET_CSO, callback);
    }

    @Override
    public int getVC_US_METRIC_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_US_METRIC_CSO);
    }

    @Override
    public boolean registerVC_US_METRIC_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_US_METRIC_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_US_METRIC_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_US_METRIC_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_US_METRIC_CSO, callback);
    }

    @Override
    public int getVC_VEH_BRAND() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VEH_BRAND);
    }

    @Override
    public boolean registerVC_VEH_BRANDChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VEH_BRAND, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VEH_BRANDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VEH_BRANDChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VEH_BRAND, callback);
    }

    @Override
    public int getVC_VEH_LINE() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VEH_LINE);
    }

    @Override
    public boolean registerVC_VEH_LINEChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VEH_LINE, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VEH_LINEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VEH_LINEChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VEH_LINE, callback);
    }

    @Override
    public int getVC_VehCfg1_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg1_Stat);
    }

    @Override
    public boolean registerVC_VehCfg1_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg1_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg1_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg1_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg1_Stat, callback);
    }

    @Override
    public int getVC_VehCfg2_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg2_Stat);
    }

    @Override
    public boolean registerVC_VehCfg2_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg2_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg2_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg2_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg2_Stat, callback);
    }

    @Override
    public int getVC_VehCfg3_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg3_Stat);
    }

    @Override
    public boolean registerVC_VehCfg3_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg3_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg3_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg3_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg3_Stat, callback);
    }

    @Override
    public int getVC_VehCfg4_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg4_Stat);
    }

    @Override
    public boolean registerVC_VehCfg4_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg4_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg4_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg4_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg4_Stat, callback);
    }

    @Override
    public int getVC_VehCfg5_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg5_Stat);
    }

    @Override
    public boolean registerVC_VehCfg5_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg5_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg5_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg5_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg5_Stat, callback);
    }

    @Override
    public int getVC_VehCfg6_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg6_Stat);
    }

    @Override
    public boolean registerVC_VehCfg6_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg6_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg6_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg6_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg6_Stat, callback);
    }

    @Override
    public int getVC_VehCfg7_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfg7_Stat);
    }

    @Override
    public boolean registerVC_VehCfg7_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfg7_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfg7_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfg7_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfg7_Stat, callback);
    }

    @Override
    public int getVC_VehCfgCSO1_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfgCSO1_Stat);
    }

    @Override
    public boolean registerVC_VehCfgCSO1_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfgCSO1_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfgCSO1_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfgCSO1_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfgCSO1_Stat, callback);
    }

    @Override
    public int getVC_VehCfgCSO2_Stat() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_VehCfgCSO2_Stat);
    }

    @Override
    public boolean registerVC_VehCfgCSO2_StatChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_VehCfgCSO2_Stat, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_VehCfgCSO2_StatChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_VehCfgCSO2_StatChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_VehCfgCSO2_Stat, callback);
    }

    @Override
    public int getVC_WHL_ALGN_CSO() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_WHL_ALGN_CSO);
    }

    @Override
    public boolean registerVC_WHL_ALGN_CSOChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_WHL_ALGN_CSO, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_WHL_ALGN_CSOChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_WHL_ALGN_CSOChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_WHL_ALGN_CSO, callback);
    }

    @Override
    public int getVC_WHL_BASE() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_WHL_BASE);
    }

    @Override
    public boolean registerVC_WHL_BASEChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_WHL_BASE, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_WHL_BASEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_WHL_BASEChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_WHL_BASE, callback);
    }

    @Override
    public int getVC_WIN_EXPR_FEAT() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_WIN_EXPR_FEAT);
    }

    @Override
    public boolean registerVC_WIN_EXPR_FEATChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_WIN_EXPR_FEAT, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_WIN_EXPR_FEATChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_WIN_EXPR_FEATChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_WIN_EXPR_FEAT, callback);
    }

    @Override
    public int getVC_WTS_Prsnt() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_WTS_Prsnt);
    }

    @Override
    public boolean registerVC_WTS_PrsntChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_WTS_Prsnt, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_WTS_PrsntChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_WTS_PrsntChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_WTS_Prsnt, callback);
    }

    @Override
    public int getVC_XWD() throws PropertyNotSupported {
        return getInt(CAEStatic.VC_XWD);
    }

    @Override
    public boolean registerVC_XWDChange(FcaIVehicleConfigManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.VC_XWD, new ManagerIntChangeCallback<FcaIVehicleConfigManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleConfigManagerCallback callback, int lid, int value) {
                callback.onVC_XWDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterVC_XWDChange(FcaIVehicleConfigManagerCallback callback) {
        return unregisterIntChange(CAEStatic.VC_XWD, callback);
    }
}
