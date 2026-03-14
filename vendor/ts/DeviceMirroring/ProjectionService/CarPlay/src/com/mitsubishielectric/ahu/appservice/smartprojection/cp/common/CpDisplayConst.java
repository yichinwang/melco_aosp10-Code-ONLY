/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpDisplayConst.java
/// @brief   CpDisplayConst.
/// @details CpDisplayConst.
/// @version 1.0
/// @author  shichuangkai
/// @date    2020-03-24
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-03-24.          shichuangkai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

public class CpDisplayConst {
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
    public static final int MP_HEIGHT = 768;
    public static final int MP_SURFACE_WIDTH = 1024;
    // CACSS-11594 Change size to 566.
    public static final int MP_SURFACE_HEIGHT = 566;
    public static final int MP_SURFACE_X = 0;
    public static final int MP_SURFACE_Y = 80;
    // GEN3 HDCC/DT/DC 8.4 inch
    public static final int GEN3_WIDTH = 1024;
    public static final int GEN3_HEIGHT = 768;
    public static final int GEN3_SURFACE_WIDTH = 1024;
    public static final int GEN3_VIEW_AREA_SURFACE_HEIGHT = 768;
    // 8.4 inch screen SurfaceView DispFrame is lower than the set height.
    public static final int GEN3_VIEW_AREA_SURFACE_MAXHEIGHT = 646;
    public static final int GEN3_SURFACE_HEIGHT = 566;
    public static final int GEN3_SURFACE_X = 0;
    public static final int GEN3_SURFACE_Y = 80;
    // Toro and 500BEV
    public static final int TORO_WIDTH = 1280;
    public static final int TORO_HEIGHT = 768;
    public static final int TORO_SURFACE_WIDTH = 1280;
    public static final int TORO_VIEW_AREA_SURFACE_HEIGHT = 768;
    public static final int TORO_SURFACE_HEIGHT = 640;
    public static final int TORO_SURFACE_X = 0;
    public static final int TORO_SURFACE_Y = 128;
    // 500BEV 10.25inch
    public static final int BEV_WIDTH = 1920;
    public static final int BEV_HEIGHT = 720;
    public static final int BEV_SURFACE_WIDTH = 1724;
    public static final int BEV_SURFACE_HEIGHT = 630;
    public static final int BEV_SURFACE_X = 196;
    public static final int BEV_SURFACE_Y = 90;
    // Toro 1200P
    public static final int TORO_1200P_WIDTH = 1200;
    public static final int TORO_1200P_HEIGHT = 1920;
    public static final int TORO_1200P_SURFACE_WIDTH = 1200;
    public static final int TORO_1200P_SURFACE_HEIGHT = 1641;
    public static final int TORO_1200P_SURFACE_X = 0;
    public static final int TORO_1200P_SURFACE_Y = 279;
    // MP 1920P
    public static final int MP_1920P_WIDTH = 1920;
    public static final int MP_1920P_HEIGHT = 1200;
    public static final int MP_1920P_SURFACE_WIDTH = 1920;
    public static final int MP_1920P_SURFACE_HEIGHT = 894;
    public static final int MP_1920P_SURFACE_X = 0;
    public static final int MP_1920P_SURFACE_Y = 306;

    // Hide Surface Width
    public static final int HIDE_SURFACE_WIDTH = 1;
    public static final int HIDE_SURFACE_HEIGHT = 1;

    /**
     * Support feature.
     */
    public static final class Feature {
        public static final int INVALID             = 0x00;
        public static final int ENHANCEDSIRI        = 0x01;
        public static final int VIEWAREAS           = 0x02;
        public static final int UICONTEXT           = 0x04;
        public static final int ALTSCREEN           = 0x08;
        public static final int CORNERMASKS         = 0x10;
        public static final int FOCUSTRANSFER       = 0x20;
    }

}
