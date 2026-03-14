/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_Activate_AUX2_camera_by_camera_icon_on_AppDrawer_21719.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_AUX_Activate_AUX2_camera_by_camera_icon_on_AppDrawer_21719_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mActivateAUX2ByCameraIcon.stopSequence(); }

    HDCC_DRVC_AUX_Activate_AUX2_camera_by_camera_icon_on_AppDrawer_21719 mActivateAUX2ByCameraIcon;
};

TEST_F(HDCC_DRVC_AUX_Activate_AUX2_camera_by_camera_icon_on_AppDrawer_21719_TEST,
       activate_by_camera_icon)
{
    mActivateAUX2ByCameraIcon.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateAUX2ByCameraIcon.setUpSequence();
    mActivateAUX2ByCameraIcon.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
