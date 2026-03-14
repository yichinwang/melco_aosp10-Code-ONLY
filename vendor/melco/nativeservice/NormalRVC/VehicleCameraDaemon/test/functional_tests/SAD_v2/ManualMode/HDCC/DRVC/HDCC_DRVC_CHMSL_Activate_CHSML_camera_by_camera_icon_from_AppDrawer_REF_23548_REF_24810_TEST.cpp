/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810_TEST,
       test_with_CHMSL_only_REF_23548)
{
    HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810
        mActivateCHMSL;
    mActivateCHMSL.setUpCarline(GetParam());
    mActivateCHMSL.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSL.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);

    mActivateCHMSL.setUpSequence();
    mActivateCHMSL.startSequence();

    mActivateCHMSL.stopSequence();
}

TEST_P(HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810_TEST,
       test_with_AUX_and_CHMSL_REF_24810)
{
    HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810
        mActivateCHMSL;
    mActivateCHMSL.setUpCarline(GetParam());
    mActivateCHMSL.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSL.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSL.setUpSequence();
    mActivateCHMSL.startSequence();

    mActivateCHMSL.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_CHMSL_Activate_CHSML_camera_by_camera_icon_from_AppDrawer_REF_23548_REF_24810_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
