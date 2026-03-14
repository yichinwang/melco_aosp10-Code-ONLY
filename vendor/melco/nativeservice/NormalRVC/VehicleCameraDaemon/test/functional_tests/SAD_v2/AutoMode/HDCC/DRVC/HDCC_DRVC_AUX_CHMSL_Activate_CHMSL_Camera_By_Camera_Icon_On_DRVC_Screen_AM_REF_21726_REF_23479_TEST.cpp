/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_ABSENT_BY_ICON)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_ICON);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_PRESENT_BY_ICON)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_ICON);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_ABSENT_BY_GEARPOSITION)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_GEARPOSITION);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_PRESENT_BY_GEARPOSITION)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_GEARPOSITION);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_ABSENT_BY_REVERSEGEAR)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_REVERSEGEAR);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    setup_DRVC_CHMSL_PRESENT_AUX_PRESENT_BY_REVERSEGEAR)
{
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479
        mActivateCHMSLSubCamera(EMainCameraActivationType::BY_REVERSEGEAR);

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Activate_CHMSL_Camera_By_Camera_Icon_On_DRVC_Screen_AM_REF_21726_REF_23479_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
