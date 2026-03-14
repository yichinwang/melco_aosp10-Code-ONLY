/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST_H_
#define com_mitsubishielectric_ahu_normalrvc_HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST_H_

#include "HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    void SetUp()
    {
        mSequence.setUpCarline(GetParam());
        mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    }

protected:
    HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613 mSequence;
};

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613_TEST,
       test_deactivate_on_timeout)
{
    mSequence.setUpSequence();
    mSequence.setUpActions(10050ms);  // 10 seconds timer works
}

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613_TEST,
       test_deactivate_did_not_happened_without_timer)
{
    mSequence.setUpNegativeCaseSequence();
    mSequence.setUpActions(150ms);  // camera should not deactivate without delay
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Deactivate_AUX_camera_activated_from_ARVC_screen_by_TTimer2_REF_24613_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST_H_
