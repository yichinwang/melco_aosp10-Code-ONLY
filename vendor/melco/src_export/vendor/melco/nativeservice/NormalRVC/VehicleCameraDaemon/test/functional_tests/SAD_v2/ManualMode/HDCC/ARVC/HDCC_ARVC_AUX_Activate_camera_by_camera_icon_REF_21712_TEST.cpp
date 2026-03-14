/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Activate_camera_by_camera_icon_REF_21712.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_AUX_Activate_camera_by_camera_icon_REF_21712_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_AUX_Activate_camera_by_camera_icon_REF_21712 mActivateAUX2ByCameraIcon;
};

TEST_F(HDCC_ARVC_AUX_Activate_camera_by_camera_icon_REF_21712_TEST, activate_by_camera_icon)
{
    mActivateAUX2ByCameraIcon.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateAUX2ByCameraIcon.setUpSequence();
    mActivateAUX2ByCameraIcon.startSequence();

    mActivateAUX2ByCameraIcon.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
