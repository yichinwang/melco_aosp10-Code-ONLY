/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleInputManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleInputManager extends Manager implements IVehicleInputManager {

    public VehicleInputManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public void setAutoshow_Off_Rd_Req(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Autoshow_Off_Rd_Req, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetAutoshow_Off_Rd_ReqFailed();
            }
        });
    }

    @Override
    public int getCLS_LkSw_Psd_D() throws PropertyNotSupported {
        return getInt(CAEStatic.CLS_LkSw_Psd_D);
    }

    @Override
    public boolean registerCLS_LkSw_Psd_DChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CLS_LkSw_Psd_D, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCLS_LkSw_Psd_DChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCLS_LkSw_Psd_DChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CLS_LkSw_Psd_D, callback);
    }

    @Override
    public int getCLS_LkSw_Psd_P() throws PropertyNotSupported {
        return getInt(CAEStatic.CLS_LkSw_Psd_P);
    }

    @Override
    public boolean registerCLS_LkSw_Psd_PChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CLS_LkSw_Psd_P, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCLS_LkSw_Psd_PChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCLS_LkSw_Psd_PChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CLS_LkSw_Psd_P, callback);
    }

    @Override
    public int getCLS_UnlkSw_Psd_D() throws PropertyNotSupported {
        return getInt(CAEStatic.CLS_UnlkSw_Psd_D);
    }

    @Override
    public boolean registerCLS_UnlkSw_Psd_DChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CLS_UnlkSw_Psd_D, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCLS_UnlkSw_Psd_DChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCLS_UnlkSw_Psd_DChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CLS_UnlkSw_Psd_D, callback);
    }

    @Override
    public int getCLS_UnlkSw_Psd_P() throws PropertyNotSupported {
        return getInt(CAEStatic.CLS_UnlkSw_Psd_P);
    }

    @Override
    public boolean registerCLS_UnlkSw_Psd_PChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.CLS_UnlkSw_Psd_P, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCLS_UnlkSw_Psd_PChange(value);
            }
        });
    }

    @Override
    public boolean unregisterCLS_UnlkSw_Psd_PChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.CLS_UnlkSw_Psd_P, callback);
    }

    @Override
    public int getCommand_01() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_01);
    }

    @Override
    public boolean registerCommand_01Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_01, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_01Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_01Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_01, callback);
    }

    @Override
    public int getCommand_02() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_02);
    }

    @Override
    public boolean registerCommand_02Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_02, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_02Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_02Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_02, callback);
    }

    @Override
    public int getCommand_03() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_03);
    }

    @Override
    public boolean registerCommand_03Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_03, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_03Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_03Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_03, callback);
    }

    @Override
    public int getCommand_04() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_04);
    }

    @Override
    public boolean registerCommand_04Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_04, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_04Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_04Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_04, callback);
    }

    @Override
    public int getCommand_05() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_05);
    }

    @Override
    public boolean registerCommand_05Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_05, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_05Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_05Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_05, callback);
    }

    @Override
    public int getCommand_07() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_07);
    }

    @Override
    public boolean registerCommand_07Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_07, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_07Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_07Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_07, callback);
    }

    @Override
    public int getCommand_08() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_08);
    }

    @Override
    public boolean registerCommand_08Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_08, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_08Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_08Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_08, callback);
    }

    @Override
    public int getCommand_09() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_09);
    }

    @Override
    public boolean registerCommand_09Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_09, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_09Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_09Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_09, callback);
    }

    @Override
    public int getCommand_10() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_10);
    }

    @Override
    public boolean registerCommand_10Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_10, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_10Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_10Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_10, callback);
    }

    @Override
    public int getCommand_11() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_11);
    }

    @Override
    public boolean registerCommand_11Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_11, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_11Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_11Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_11, callback);
    }

    @Override
    public int getCommand_12() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_12);
    }

    @Override
    public boolean registerCommand_12Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_12, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_12Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_12Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_12, callback);
    }

    @Override
    public int getCommand_13() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_13);
    }

    @Override
    public boolean registerCommand_13Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_13, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_13Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_13Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_13, callback);
    }

    @Override
    public int getCommand_14() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_14);
    }

    @Override
    public boolean registerCommand_14Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_14, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_14Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_14Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_14, callback);
    }

    @Override
    public int getCommand_15() throws PropertyNotSupported {
        return getInt(CAEStatic.Command_15);
    }

    @Override
    public boolean registerCommand_15Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Command_15, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onCommand_15Change(value);
            }
        });
    }

    @Override
    public boolean unregisterCommand_15Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Command_15, callback);
    }

    @Override
    public int getESC_OFF_Hrd_Sft_Button_sts() throws PropertyNotSupported {
        return getInt(CAEStatic.ESC_OFF_Hrd_Sft_Button_sts);
    }

    @Override
    public boolean registerESC_OFF_Hrd_Sft_Button_stsChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESC_OFF_Hrd_Sft_Button_sts, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onESC_OFF_Hrd_Sft_Button_stsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESC_OFF_Hrd_Sft_Button_stsChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESC_OFF_Hrd_Sft_Button_sts, callback);
    }

    @Override
    public int getESC_sftbtn_launch_sel() throws PropertyNotSupported {
        return getInt(CAEStatic.ESC_sftbtn_launch_sel);
    }

    @Override
    public boolean registerESC_sftbtn_launch_selChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ESC_sftbtn_launch_sel, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onESC_sftbtn_launch_selChange(value);
            }
        });
    }

    @Override
    public boolean unregisterESC_sftbtn_launch_selChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ESC_sftbtn_launch_sel, callback);
    }

    @Override
    public void setFL_HS_RQ_TGW(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.FL_HS_RQ_TGW, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetFL_HS_RQ_TGWFailed();
            }
        });
    }

    @Override
    public void setFL_VS_RQ_TGW(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.FL_VS_RQ_TGW, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetFL_VS_RQ_TGWFailed();
            }
        });
    }

    @Override
    public void setFR_HS_RQ_TGW(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.FR_HS_RQ_TGW, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetFR_HS_RQ_TGWFailed();
            }
        });
    }

    @Override
    public void setFR_VS_RQ_TGW(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.FR_VS_RQ_TGW, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetFR_VS_RQ_TGWFailed();
            }
        });
    }

    @Override
    public int getFront_Int_SD_LT_Sw() throws PropertyNotSupported {
        return getInt(CAEStatic.Front_Int_SD_LT_Sw);
    }

    @Override
    public boolean registerFront_Int_SD_LT_SwChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Front_Int_SD_LT_Sw, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onFront_Int_SD_LT_SwChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFront_Int_SD_LT_SwChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Front_Int_SD_LT_Sw, callback);
    }

    @Override
    public int getFront_Int_SD_RT_Sw() throws PropertyNotSupported {
        return getInt(CAEStatic.Front_Int_SD_RT_Sw);
    }

    @Override
    public boolean registerFront_Int_SD_RT_SwChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Front_Int_SD_RT_Sw, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onFront_Int_SD_RT_SwChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFront_Int_SD_RT_SwChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Front_Int_SD_RT_Sw, callback);
    }

    @Override
    public int getFrontFogLightSts() throws PropertyNotSupported {
        return getInt(CAEStatic.FrontFogLightSts);
    }

    @Override
    public boolean registerFrontFogLightStsChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.FrontFogLightSts, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onFrontFogLightStsChange(value);
            }
        });
    }

    @Override
    public boolean unregisterFrontFogLightStsChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.FrontFogLightSts, callback);
    }

    @Override
    public int getGate_Req_PE() throws PropertyNotSupported {
        return getInt(CAEStatic.Gate_Req_PE);
    }

    @Override
    public boolean registerGate_Req_PEChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.Gate_Req_PE, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onGate_Req_PEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterGate_Req_PEChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.Gate_Req_PE, callback);
    }

    @Override
    public void setHSW_RQ_TGW(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.HSW_RQ_TGW, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetHSW_RQ_TGWFailed();
            }
        });
    }

    @Override
    public int getICS_btn_0() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_0);
    }

    @Override
    public boolean registerICS_btn_0Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_0, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_0Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_0Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_0, callback);
    }

    @Override
    public int getICS_btn_1() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_1);
    }

    @Override
    public boolean registerICS_btn_1Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_1, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_1Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_1, callback);
    }

    @Override
    public int getICS_btn_12() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_12);
    }

    @Override
    public boolean registerICS_btn_12Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_12, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_12Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_12Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_12, callback);
    }

    @Override
    public int getICS_btn_13() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_13);
    }

    @Override
    public boolean registerICS_btn_13Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_13, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_13Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_13Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_13, callback);
    }

    @Override
    public int getICS_btn_16() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_16);
    }

    @Override
    public boolean registerICS_btn_16Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_16, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_16Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_16Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_16, callback);
    }

    @Override
    public int getICS_btn_17() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_17);
    }

    @Override
    public boolean registerICS_btn_17Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_17, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_17Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_17Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_17, callback);
    }

    @Override
    public int getICS_btn_18() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_18);
    }

    @Override
    public boolean registerICS_btn_18Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_18, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_18Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_18Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_18, callback);
    }

    @Override
    public int getICS_btn_24() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_24);
    }

    @Override
    public boolean registerICS_btn_24Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_24, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_24Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_24Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_24, callback);
    }

    @Override
    public int getICS_btn_26() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_26);
    }

    @Override
    public boolean registerICS_btn_26Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_26, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_26Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_26Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_26, callback);
    }

    @Override
    public int getICS_btn_27() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_27);
    }

    @Override
    public boolean registerICS_btn_27Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_27, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_27Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_27Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_27, callback);
    }

    @Override
    public int getICS_btn_28() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_28);
    }

    @Override
    public boolean registerICS_btn_28Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_28, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_28Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_28Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_28, callback);
    }

    @Override
    public int getICS_btn_29() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_29);
    }

    @Override
    public boolean registerICS_btn_29Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_29, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_29Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_29Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_29, callback);
    }

    @Override
    public int getICS_btn_30() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_30);
    }

    @Override
    public boolean registerICS_btn_30Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_30, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_30Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_30Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_30, callback);
    }

    @Override
    public int getICS_btn_31() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_31);
    }

    @Override
    public boolean registerICS_btn_31Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_31, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_31Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_31Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_31, callback);
    }

    @Override
    public int getICS_btn_32() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_32);
    }

    @Override
    public boolean registerICS_btn_32Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_32, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_32Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_32Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_32, callback);
    }

    @Override
    public int getICS_btn_33() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_33);
    }

    @Override
    public boolean registerICS_btn_33Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_33, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_33Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_33Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_33, callback);
    }

    @Override
    public int getICS_btn_40() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_40);
    }

    @Override
    public boolean registerICS_btn_40Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_40, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_40Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_40Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_40, callback);
    }

    @Override
    public int getICS_btn_5() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_5);
    }

    @Override
    public boolean registerICS_btn_5Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_5, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_5Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_5Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_5, callback);
    }

    @Override
    public int getICS_btn_9() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_btn_9);
    }

    @Override
    public boolean registerICS_btn_9Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_btn_9, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_btn_9Change(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_btn_9Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_btn_9, callback);
    }

    @Override
    public int getICS_KNOB1_DIR() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB1_DIR);
    }

    @Override
    public boolean registerICS_KNOB1_DIRChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB1_DIR, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB1_DIRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB1_DIRChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB1_DIR, callback);
    }

    @Override
    public int getICS_KNOB1_VAL() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB1_VAL);
    }

    @Override
    public boolean registerICS_KNOB1_VALChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB1_VAL, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB1_VALChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB1_VALChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB1_VAL, callback);
    }

    @Override
    public int getICS_KNOB2_DIR() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB2_DIR);
    }

    @Override
    public boolean registerICS_KNOB2_DIRChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB2_DIR, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB2_DIRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB2_DIRChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB2_DIR, callback);
    }

    @Override
    public int getICS_KNOB2_VAL() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB2_VAL);
    }

    @Override
    public boolean registerICS_KNOB2_VALChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB2_VAL, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB2_VALChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB2_VALChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB2_VAL, callback);
    }

    @Override
    public int getICS_KNOB3_DIR() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB3_DIR);
    }

    @Override
    public boolean registerICS_KNOB3_DIRChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB3_DIR, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB3_DIRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB3_DIRChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB3_DIR, callback);
    }

    @Override
    public int getICS_KNOB3_VAL() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_KNOB3_VAL);
    }

    @Override
    public boolean registerICS_KNOB3_VALChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_KNOB3_VAL, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_KNOB3_VALChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_KNOB3_VALChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_KNOB3_VAL, callback);
    }

    @Override
    public int getICS_R_L_BlowerDown() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_R_L_BlowerDown);
    }

    @Override
    public boolean registerICS_R_L_BlowerDownChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_R_L_BlowerDown, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_R_L_BlowerDownChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_R_L_BlowerDownChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_R_L_BlowerDown, callback);
    }

    @Override
    public int getICS_R_L_BlowerUp() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_R_L_BlowerUp);
    }

    @Override
    public boolean registerICS_R_L_BlowerUpChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_R_L_BlowerUp, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_R_L_BlowerUpChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_R_L_BlowerUpChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_R_L_BlowerUp, callback);
    }

    @Override
    public int getICS_R_L_TempDown() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_R_L_TempDown);
    }

    @Override
    public boolean registerICS_R_L_TempDownChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_R_L_TempDown, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_R_L_TempDownChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_R_L_TempDownChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_R_L_TempDown, callback);
    }

    @Override
    public int getICS_R_L_TempUp() throws PropertyNotSupported {
        return getInt(CAEStatic.ICS_R_L_TempUp);
    }

    @Override
    public boolean registerICS_R_L_TempUpChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ICS_R_L_TempUp, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onICS_R_L_TempUpChange(value);
            }
        });
    }

    @Override
    public boolean unregisterICS_R_L_TempUpChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ICS_R_L_TempUp, callback);
    }

    @Override
    public int getITBM_BRK_SW() throws PropertyNotSupported {
        return getInt(CAEStatic.ITBM_BRK_SW);
    }

    @Override
    public boolean registerITBM_BRK_SWChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ITBM_BRK_SW, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onITBM_BRK_SWChange(value);
            }
        });
    }

    @Override
    public boolean unregisterITBM_BRK_SWChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ITBM_BRK_SW, callback);
    }

    @Override
    public int getPW_Adj_P() throws PropertyNotSupported {
        return getInt(CAEStatic.PW_Adj_P);
    }

    @Override
    public boolean registerPW_Adj_PChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PW_Adj_P, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onPW_Adj_PChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPW_Adj_PChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PW_Adj_P, callback);
    }

    @Override
    public int getPW_Adj_RL() throws PropertyNotSupported {
        return getInt(CAEStatic.PW_Adj_RL);
    }

    @Override
    public boolean registerPW_Adj_RLChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PW_Adj_RL, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onPW_Adj_RLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPW_Adj_RLChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PW_Adj_RL, callback);
    }

    @Override
    public int getPW_Adj_RR() throws PropertyNotSupported {
        return getInt(CAEStatic.PW_Adj_RR);
    }

    @Override
    public boolean registerPW_Adj_RRChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PW_Adj_RR, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onPW_Adj_RRChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPW_Adj_RRChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PW_Adj_RR, callback);
    }

    @Override
    public int getPW_LKOUT() throws PropertyNotSupported {
        return getInt(CAEStatic.PW_LKOUT);
    }

    @Override
    public boolean registerPW_LKOUTChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PW_LKOUT, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onPW_LKOUTChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPW_LKOUTChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PW_LKOUT, callback);
    }

    @Override
    public int getR_R_Req_PE() throws PropertyNotSupported {
        return getInt(CAEStatic.R_R_Req_PE);
    }

    @Override
    public boolean registerR_R_Req_PEChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.R_R_Req_PE, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onR_R_Req_PEChange(value);
            }
        });
    }

    @Override
    public boolean unregisterR_R_Req_PEChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.R_R_Req_PE, callback);
    }

    @Override
    public int getRL_HndlSw() throws PropertyNotSupported {
        return getInt(CAEStatic.RL_HndlSw);
    }

    @Override
    public boolean registerRL_HndlSwChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RL_HndlSw, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onRL_HndlSwChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRL_HndlSwChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RL_HndlSw, callback);
    }

    @Override
    public int getRR_HndlSw() throws PropertyNotSupported {
        return getInt(CAEStatic.RR_HndlSw);
    }

    @Override
    public boolean registerRR_HndlSwChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.RR_HndlSw, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onRR_HndlSwChange(value);
            }
        });
    }

    @Override
    public boolean unregisterRR_HndlSwChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.RR_HndlSw, callback);
    }

    @Override
    public int getSpSt_Pad1() throws PropertyNotSupported {
        return getInt(CAEStatic.SpSt_Pad1);
    }

    @Override
    public boolean registerSpSt_Pad1Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SpSt_Pad1, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onSpSt_Pad1Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSpSt_Pad1Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SpSt_Pad1, callback);
    }

    @Override
    public int getSpSt_Pad2() throws PropertyNotSupported {
        return getInt(CAEStatic.SpSt_Pad2);
    }

    @Override
    public boolean registerSpSt_Pad2Change(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SpSt_Pad2, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onSpSt_Pad2Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSpSt_Pad2Change(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SpSt_Pad2, callback);
    }

    @Override
    public void setTerrain_HMI_Rq_ECM(int value, FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.Terrain_HMI_Rq_ECM, value, new ManagerSetFailedCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleInputManagerCallback callback, int lid) {
                callback.onSetTerrain_HMI_Rq_ECMFailed();
            }
        });
    }

    @Override
    public int getTRAC_PSD() throws PropertyNotSupported {
        return getInt(CAEStatic.TRAC_PSD);
    }

    @Override
    public boolean registerTRAC_PSDChange(FcaIVehicleInputManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TRAC_PSD, new ManagerIntChangeCallback<FcaIVehicleInputManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleInputManagerCallback callback, int lid, int value) {
                callback.onTRAC_PSDChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTRAC_PSDChange(FcaIVehicleInputManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TRAC_PSD, callback);
    }
}
