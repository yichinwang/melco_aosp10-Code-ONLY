/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    FocusReqType.java
/// @brief    FocusReqType.
/// @details  Focus require type.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus;

public class FocusReqType {
    public static final int GAIN_REQ = 1;
    public static final int GAIN_TRANSIENT_REQ = 2;
    public static final int GAIN_TRANSIENT_MAY_DUCK_REQ = 3;
    public static final int RELEASE_REQ = 4;
    public static final int PLAY_VR_REQ = 5;
    public static final int STOP_VR_REQ = 6;
    public static final int PLAY_NAVI_REQ = 7;
    public static final int STOP_NAVI_REQ = 8;
}
