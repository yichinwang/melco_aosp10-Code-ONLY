/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

struct TestSuites {
    VehicleLineIdSR22 mCarLine;
    EShiftLeverPositionSR22 mShiftLeverPosition;
};
class HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569_TEST
    : public ::testing::TestWithParam<TestSuites> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569 mSequence;
};

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569_TEST,
       AUX_PRESENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam().mCarLine);
    mSequence.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setGearPosition(GetParam().mShiftLeverPosition);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569_TEST,
       AUX_ABSENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam().mCarLine);
    mSequence.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setGearPosition(GetParam().mShiftLeverPosition);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_GearPosition_Auto_Mode_REF_26569_TEST,
    ::testing::Values(TestSuites{VehicleLineIdSR22::VL_DJ, EShiftLeverPositionSR22::DRIVE},
                      TestSuites{VehicleLineIdSR22::VL_DJ, EShiftLeverPositionSR22::NEUTRAL},
                      TestSuites{VehicleLineIdSR22::VL_DJ, EShiftLeverPositionSR22::NOT_R},
                      TestSuites{VehicleLineIdSR22::VL_DJ, EShiftLeverPositionSR22::SNA},
                      TestSuites{VehicleLineIdSR22::VL_D2, EShiftLeverPositionSR22::DRIVE},
                      TestSuites{VehicleLineIdSR22::VL_D2, EShiftLeverPositionSR22::NEUTRAL},
                      TestSuites{VehicleLineIdSR22::VL_D2, EShiftLeverPositionSR22::NOT_R},
                      TestSuites{VehicleLineIdSR22::VL_D2, EShiftLeverPositionSR22::SNA}));

}  // namespace com::mitsubishielectric::ahu::normalrvc
