/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_AppDrawer_21716.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_AppDrawer_21716_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mActivateAUX1ByCameraIcon.stopSequence(); }

    HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_AppDrawer_21716 mActivateAUX1ByCameraIcon;
};

TEST_F(HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_AppDrawer_21716_TEST,
       activate_by_camera_icon)
{
    mActivateAUX1ByCameraIcon.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateAUX1ByCameraIcon.setUpSequence();
    mActivateAUX1ByCameraIcon.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
