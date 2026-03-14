/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    void SetUp() override
    {
        mSequence.setUpCarline(GetParam());
        mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    }
    void TearDown() override { mSequence.stopSequence(); }

protected:
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613 mSequence;
};

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST, test_timeout)
{
    mSequence.setTimeout(STOP_CAMERA_DELAY + 65ms);
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST,
       test_deactivation_before_timeout)
{
    mSequence.setTimeout(165ms);
    mSequence.setUpNegativeCaseSequence();
    // less than timer (to check that delay was not ommited)
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_ARVC_AUX_Deactivate_AUX_camera_by_TTimer2_REF_24613_TEST,
                         ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
