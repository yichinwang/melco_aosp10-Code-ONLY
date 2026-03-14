/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

public final class VehLineConstants {
    public final static int VEH_LINE_UNKNOWN = -1;

    //Veh line codes from FCA_R1L_VehicleConfigList_39D.xlsx
    //"ME_Config Set Table(R1LR)" sheet
    //PNet
    public final static int VEH_LINE_PNET_DJ = 0x22; //RAM 3500
    public final static int VEH_LINE_PNET_D2 = 0x1F; //RAM 2500
    public final static int VEH_LINE_PNET_RU = 0x2D; //Pacifica
    //"PNet2"
    public final static int VEH_LINE_PNET_DT = 0x35; //RAM 1500
    //AtlHi
    public final static int VEH_LINE_ATL_DT = 0x7C; //RAM 1500
}
