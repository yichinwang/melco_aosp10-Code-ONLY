/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_during_TTimer1_delay_REF_30587.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_during_TTimer1_delay_REF_30587_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_during_TTimer1_delay_REF_30587
        mSequence;
};

TEST_F(
    DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_during_TTimer1_delay_REF_30587_TEST,
    ActivateAUX1)
{
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
