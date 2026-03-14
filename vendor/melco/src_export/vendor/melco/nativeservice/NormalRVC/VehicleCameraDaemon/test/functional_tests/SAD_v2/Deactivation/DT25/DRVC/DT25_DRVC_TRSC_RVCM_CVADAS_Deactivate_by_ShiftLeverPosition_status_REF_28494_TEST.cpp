/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494.h"

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EShiftLeverPosition>> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494_TEST, TEST)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        dB;

    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpTTimer1Status(false);

    dB.setUpMainCameraType(std::get<CamType>(GetParam()));
    dB.setUpShiftLeverPosition(std::get<EShiftLeverPosition>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494_TEST, CVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        dB;

    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpTTimer1Status(false);

    dB.setUpMainCameraType(CamType::CT_CVADAS);
    dB.setUpShiftLeverPosition(std::get<EShiftLeverPosition>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE,
                                     EShiftLeverPosition::PARK,
                                     EShiftLeverPosition::REVERSE,
                                     EShiftLeverPosition::NEUTRAL,
                                     EShiftLeverPosition::DRIVE,
                                     EShiftLeverPosition::LOW,
                                     EShiftLeverPosition::TIP_AUTOSTICK,
                                     EShiftLeverPosition::PLUS,
                                     EShiftLeverPosition::MINUS,
                                     EShiftLeverPosition::SPORT,
                                     EShiftLeverPosition::SNA)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494_TEST::
            ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto shiftPositionNameIt =
            SHIFT_LEVER_POSITION_NAMES.find(std::get<EShiftLeverPosition>(info.param));
        std::string testName{"UNDEFINED"};

        if (cameraNameIt != CAMERA_TYPE_NAMES.end() &&
            shiftPositionNameIt != SHIFT_LEVER_POSITION_NAMES.end()) {
            testName = cameraNameIt->second + "_" + shiftPositionNameIt->second;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc