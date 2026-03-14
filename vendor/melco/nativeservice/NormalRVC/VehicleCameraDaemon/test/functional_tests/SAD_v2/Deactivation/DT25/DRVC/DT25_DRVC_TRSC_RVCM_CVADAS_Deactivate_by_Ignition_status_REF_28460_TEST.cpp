/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460.h"

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition>> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460_TEST, test)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        dB;

    dB.setUpTTimer1Status(false);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(std::get<CamType>(GetParam()));
    dB.resetIgnition(std::get<EIgnition>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460_TEST, testCVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        dB;

    dB.setUpTTimer1Status(false);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_CVADAS);
    dB.resetIgnition(std::get<EIgnition>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EIgnition::INITIALIZATION,
                                     EIgnition::IGN_LK,
                                     EIgnition::ACC,
                                     EIgnition::START,
                                     EIgnition::SNA)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460_TEST::ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto ignitionNameIt = IGNITION_NAMES.find(std::get<EIgnition>(info.param));
        std::string testName{"UNDEFINED"};

        if (cameraNameIt != CAMERA_TYPE_NAMES.end() && ignitionNameIt != IGNITION_NAMES.end()) {
            testName = cameraNameIt->second + "_" + ignitionNameIt->second;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc