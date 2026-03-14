/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    FocusStateType.java
/// @brief    FocusStateType.
/// @details  Focus state type.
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

public class FocusStateType {
    
    //Notify MD focus state type
    public static final int AUDIO_FOCUS_STATE_GAIN = 1;
    public static final int AUDIO_FOCUS_STATE_GAIN_TRANSIENT = 2;
    public static final int AUDIO_FOCUS_STATE_LOSS = 3;
    public static final int AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK = 4;
    public static final int AUDIO_FOCUS_STATE_LOSS_TRANSIENT = 5;
    public static final int AUDIO_FOCUS_STATE_GAIN_MEDIA_ONLY = 6;
    public static final int AUDIO_FOCUS_STATE_GAIN_TRANSIENT_GUIDANCE_ONLY = 7;

}
