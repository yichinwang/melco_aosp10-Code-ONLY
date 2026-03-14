/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_REF_23170.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_REF_23170_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_REF_23170 mActivateCHMSLByCameraIcon;
};

TEST_F(HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_REF_23170_TEST, activate_by_camera_icon)
{
    mActivateCHMSLByCameraIcon.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLByCameraIcon.setUpSequence();
    mActivateCHMSLByCameraIcon.startSequence();

    mActivateCHMSLByCameraIcon.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
