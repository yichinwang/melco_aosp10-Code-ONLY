/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420 mSequence;
};

TEST_P(DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420_TEST, test)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420_TEST, test2)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mSequence.displayViewReceived(true);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420_TEST, test3)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mSequence.displayViewReceived(false);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}
INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420_TEST,
    testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
