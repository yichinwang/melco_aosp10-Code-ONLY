/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_constants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {
/**
 * Descriptors of all available DCSD messages
 */
const std::array<DscdMessageDescriptor, 9> DCSD_MESSAGE_DESCRIPTORS{
    {{TOUCH_LITE_ID, DCSD_MSG_DATA_OFFSET + 8},
     {TWO_MULTI_TOUCH_TEN_BITS_ID, DCSD_MSG_DATA_OFFSET + 19},
     {FIVE_MULTI_TOUCH_TEN_BITS_ID, DCSD_MSG_DATA_OFFSET + 40},
     {VERSION_DATA_ID, DCSD_MSG_DATA_OFFSET + 10},
     {TWO_MULTI_TOUCH_ELEVEN_BITS_ID, DCSD_MSG_DATA_OFFSET + 17},
     {FIVE_MULTI_TOUCH_ELEVEN_BITS_ID, DCSD_MSG_DATA_OFFSET + 25},
     {INT_TYPE_ID, DCSD_MSG_DATA_OFFSET + 1},
     {BUTTON_CTRL_ID, DCSD_MSG_DATA_OFFSET + 4},
     {KNOB_CTRL_ID, DCSD_MSG_DATA_OFFSET + 4}}};

const std::array<DisplayResolution, DCSD_DISPLAY_NUMBER> DCSD_TYPES = {{
    {DCSD84_NOMT, {DisplayType::DCSD_TYPE, 0, 0, 0}},
    {DCSD_8_4P_MT, {DisplayType::DCSD_TYPE, 0, 0, 90}},
    {DCSD_8_4L_MT, {DisplayType::DCSD_TYPE, 1024, 768, 0}},
    {DCSD_10_1L_MT, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
    {DCSD_10_1L_MT_CC, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
    {DCSD_12_0P_MT, {DisplayType::DCSD_TYPE, 800, 1200, 90}},
    {DCSD_12_0L_MT_CC, {DisplayType::DCSD_TYPE, 1920, 1200, 0}},
    {DCSD_7_0L_MT_CL, {DisplayType::DCSD_TYPE, 0, 0, 0}},
    {DCSD_7_0L_MT, {DisplayType::DCSD_TYPE, 1280, 768, 0}},
    {DCSD_10_25L_MT, {DisplayType::DCSD_TYPE, 1920, 720, 0}},
    {DCSD_12_3L_MT, {DisplayType::DCSD_TYPE, 0, 0, 0}},
    {DCSD_10_1P_MT, {DisplayType::DCSD_TYPE, 1920, 1200, 90}},
    {DCSD_12P_MT, {DisplayType::DCSD_TYPE, 1920, 1200, 90}},
    {DCSD_10_0P_MT, {DisplayType::DCSD_TYPE, 1920, 1200, 90}},
}};

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
