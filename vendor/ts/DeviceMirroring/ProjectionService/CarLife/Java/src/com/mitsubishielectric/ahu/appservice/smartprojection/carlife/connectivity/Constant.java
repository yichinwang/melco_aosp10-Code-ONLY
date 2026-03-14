///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    Constant.java
/// @brief   The Constant of CarLife.
/// @details The Constant of CarLife.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

/**
 * Constant utils.
 */
public class Constant {
    protected static final int LEN_OF_MSG_HEAD = 8;
    protected static final int MSG_CMD_HEAD_SIZE_BYTE = 8;
    protected static final int MSG_CMD_HEAD_SIZE_BIT = 8 * 8;
    protected static final int MSG_CMD_HEAD_SIZE_LENGTH = 16;
    protected static final int MSG_CMD_HEAD_SIZE_RESERVED = 16;
    protected static final int MSG_CMD_HEAD_SIZE_SERVICE_TYPE = 32;
    protected static final int MSG_VIDEO_HEAD_SIZE_BYTE = 12;

    protected static final int SOCKET_LOCALHOST_PORT = 7220;
    protected static final int SOCKET_VIDEO_LOCALHOST_PORT = 8220;
    protected static final int SOCKET_AUDIO_LOCALHOST_PORT = 9220;
    protected static final int SOCKET_AUDIO_TTS_LOCALHOST_PORT = 9221;
    protected static final int SOCKET_AUDIO_VR_LOCALHOST_PORT = 9222;
    protected static final int SOCKET_TOUCH_LOCALHOST_PORT = 9320;

    protected static final String SERVER_SOCKET_NAME = "Cmd";
    protected static final String SERVER_SOCKET_VIDEO_NAME = "Video";
    protected static final String SERVER_SOCKET_AUDIO_NAME = "Media";
    protected static final String SERVER_SOCKET_AUDIO_TTS_NAME = "TTS";
    protected static final String SERVER_SOCKET_AUDIO_VR_NAME = "VR";
    protected static final String SERVER_SOCKET_TOUCH_NAME = "Touch";

    protected static final int MSG_CHANNEL_ID = 0x0001;
    protected static final int MSG_CHANNEL_ID_VIDEO = 0x0002;
    protected static final int MSG_CHANNEL_ID_AUDIO = 0x0003;
    protected static final int MSG_CHANNEL_ID_AUDIO_TTS = 0x0004;
    protected static final int MSG_CHANNEL_ID_AUDIO_VR = 0x0005;
    protected static final int MSG_CHANNEL_ID_TOUCH = 0x0006;

    protected static final String CONNECT_WITH_AOA = "AOA";
    protected static final String CONNECT_WITH_EAP = "EAP";

    public static final int PROTOCOL_NEGOTIATION_TIMEOUT_ERROR          = -1;
    public static final int PROTOCOL_NEGOTIATION_VERSION_NOT_MATCH      = -2;
    public static final int PROTOCOL_NEGOTIATION_AUTHEN_FAILED          = -3;
    public static final int PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5   = -4;
}
