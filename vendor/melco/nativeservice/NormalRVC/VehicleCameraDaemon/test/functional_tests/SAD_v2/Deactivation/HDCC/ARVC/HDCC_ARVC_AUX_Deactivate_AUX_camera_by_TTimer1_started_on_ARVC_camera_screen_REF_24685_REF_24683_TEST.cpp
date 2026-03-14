/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683_TEST
    : public TestWithParam<VehicleLineIdSR22> {
public:
protected:
};

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683_TEST,
    test_timeout_ByGearPosition)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683
        mActivateAux(EMainCameraActivationType::BY_GEARPOSITION);

    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683_TEST,
    test_timeout_ByReverseGear)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683
        mActivateAux(EMainCameraActivationType::BY_REVERSEGEAR);

    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer1_started_on_ARVC_camera_screen_REF_24685_REF_24683_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
