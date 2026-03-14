/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    DisplayConst.java
/// @brief   DisplayConst.
/// @details DisplayConst.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection;

public class DisplayConst {
    public static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";
    public static final String MP_1024 = "MP_1024";
    public static final String MP_1920 = "MP_1920";
    public static final String TORO_1280 = "TORO_1280";
    public static final String TORO_1200 = "TORO_1200";
    public static final String BEV_1920 = "500BEV_1920";
    public static final String GEN3_CP_8_4_INCH_CONFIG = "debug.gen3.cp.84.config";
    public static final String GEN3_CP_8_4_INCH_ENABLE = "1";

    // MP
    public static final int MP_WIDTH = 1024;
    // CACSS-11594 Change size to 566.
    public static final int MP_HEIGHT = 566;
    public static final int MP_SURFACE_WIDTH = 1024;
    public static final int MP_SURFACE_HEIGHT = 567;
    public static final int MP_AAP_WIDTH_480P = 1024;
    public static final int MP_AAP_HEIGHT_480P = 614;
    public static final int MP_AAP_SCROLL_Y_BY_480P = 24;
    public static final int MP_AAP_SCROLL_X_BY_480P = 0;
    public static final int MP_AAP_WIDTH_720P = 1280;
    public static final int MP_AAP_HEIGHT_720P = 720;
    public static final int MP_AAP_SCROLL_Y_BY_720P = 77;
    public static final int MP_AAP_SCROLL_X_BY_720P = 128;
    public static final int MP_AAP_CLIP_BOUNDS_BY_480P = 25;
    // HDCC/DS/DT Gen3 8.4inch
    public static final int GEN3_WIDTH = 1024;
    public static final int GEN3_HEIGHT = 566;
    public static final int GEN3_SURFACE_WIDTH = 1024;
    public static final int GEN3_SURFACE_HEIGHT = 566;
    public static final int GEN3_AAP_WIDTH_480P = 1024;
    public static final int GEN3_AAP_HEIGHT_480P = 614;
    public static final int GEN3_AAP_SCROLL_Y_BY_480P = 25;
    public static final int GEN3_AAP_SCROLL_X_BY_480P = 0;
    public static final int GEN3_AAP_WIDTH_720P = 1280;
    public static final int GEN3_AAP_HEIGHT_720P = 720;
    public static final int GEN3_AAP_SCROLL_Y_BY_720P = 78;
    public static final int GEN3_AAP_SCROLL_X_BY_720P = 128;
    // Toro and 500BEV
    public static final int TORO_WIDTH = 1280;
    public static final int TORO_HEIGHT = 688;
    public static final int TORO_SURFACE_WIDTH = 1280;
    public static final int TORO_SURFACE_HEIGHT = 640;
    public static final int TORO_AAP_WIDTH_480P = 1280;
    public static final int TORO_AAP_HEIGHT_480P = 768;
    public static final int TORO_AAP_SCROLL_Y_BY_480P = 40;
    public static final int TORO_AAP_SCROLL_X_BY_480P = 0;
    public static final int TORO_AAP_WIDTH_720P = 1280;
    public static final int TORO_AAP_HEIGHT_720P = 720;
    public static final int TORO_AAP_SCROLL_Y_BY_720P = 16;
    public static final int TORO_AAP_SCROLL_X_BY_720P = 0;
    public static final int TORO_AAP_CLIP_BOUNDS_BY_480P = 41;
    // 500BEV 10.25inch
    public static final int BEV_WIDTH = 1724;
    public static final int BEV_HEIGHT = 630;
    public static final int BEV_SURFACE_WIDTH = 1724;
    public static final int BEV_SURFACE_HEIGHT = 630;
    public static final int BEV_AAP_WIDTH_480P = 1724;
    public static final int BEV_AAP_HEIGHT_480P = 1034;
    public static final int BEV_AAP_SCROLL_Y_BY_480P = 202;
    public static final int BEV_AAP_SCROLL_X_BY_480P = 0;
    public static final int BEV_AAP_WIDTH_720P = 1724;
    public static final int BEV_AAP_HEIGHT_720P = 970;
    public static final int BEV_AAP_SCROLL_Y_BY_720P = 170;
    public static final int BEV_AAP_SCROLL_X_BY_720P = 0;
    public static final int BEV_AAP_WIDTH_1080P = 1920;
    public static final int BEV_AAP_HEIGHT_1080P = 1080;
    public static final int BEV_AAP_SCROLL_Y_BY_1080P = 225;
    public static final int BEV_AAP_SCROLL_X_BY_1080P = 98;
    // Toro 1200P
    public static final int TORO_1200P_WIDTH = 1200;
    public static final int TORO_1200P_HEIGHT = 1644;
    public static final int TORO_1200P_SURFACE_WIDTH = 1200;
    public static final int TORO_1200P_SURFACE_HEIGHT = 1644;
    public static final int TORO_1200P_HVAC_WIDTH_924P = 1200;
    public static final int TORO_1200P_HVAC_HEIGHT_924P = 924;
    public static final int TORO_1200P_AAP_WIDTH_480P = 1200;
    public static final int TORO_1200P_AAP_HEIGHT_480P = 720;
    public static final int TORO_1200P_AAP_SCROLL_Y_BY_480P = 0;
    public static final int TORO_1200P_AAP_SCROLL_X_BY_480P = 0;
    public static final int TORO_1200P_AAP_WIDTH_720P = 1280;
    public static final int TORO_1200P_AAP_HEIGHT_720P = 720;
    public static final int TORO_1200P_AAP_SCROLL_Y_BY_720P = 0;
    public static final int TORO_1200P_AAP_SCROLL_X_BY_720P = 40;
    public static final int TORO_1200P_AAP_WIDTH_1080P = 2922;
    public static final int TORO_1200P_AAP_HEIGHT_1080P  = 1644;
    public static final int TORO_1200P_AAP_SCROLL_Y_BY_1080P  = 0;
    public static final int TORO_1200P_AAP_SCROLL_X_BY_1080P  = 860;
    // MP 1920P
    public static final int MP_1920P_WIDTH = 1920;
    public static final int MP_1920P_HEIGHT = 894;
    public static final int MP_1920P_SURFACE_WIDTH = 1920;
    public static final int MP_1920P_SURFACE_HEIGHT = 894;
    public static final int MP_1920P_AAP_WIDTH_480P = 1920;
    public static final int MP_1920P_AAP_HEIGHT_480P = 1152;
    public static final int MP_1920P_AAP_SCROLL_Y_BY_480P = 129;
    public static final int MP_1920P_AAP_SCROLL_X_BY_480P = 0;
    public static final int MP_1920P_AAP_WIDTH_720P = 1920;
    public static final int MP_1920P_AAP_HEIGHT_720P = 1080;
    public static final int MP_1920P_AAP_SCROLL_Y_BY_720P = 93;
    public static final int MP_1920P_AAP_SCROLL_X_BY_720P = 0;
    public static final int MP_1920P_AAP_WIDTH_1080P = 1920;
    public static final int MP_1920P_AAP_HEIGHT_1080P = 1080;
    public static final int MP_1920P_AAP_SCROLL_Y_BY_1080P = 93;
    public static final int MP_1920P_AAP_SCROLL_X_BY_1080P = 0;

    // Visibility type
    public static final int TYPE_CARLIFE_LOGO = 1;
    public static final int TYPE_SURFACE = 2;
    public static final int TYPE_ANDROIDAUTO_COVER = 3;
    public static final int TYPE_CARLIFE_LUNCHPAGR = 4;

}
