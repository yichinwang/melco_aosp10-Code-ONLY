/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605.h"
#include <gtest/gtest.h>

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition, EAuxPresent>> {
protected:
    void TearDown() override { startupCameraSystem.stopSequence(); }
    enum { MAINCAMERATYPE = 0, IGNITIONSTATUS, AUXPRESENT };

    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605
        startupCameraSystem;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605_TEST,
       AUX_ABSENT)
{
    startupCameraSystem.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    startupCameraSystem.setUpIgnition(std::get<IGNITIONSTATUS>(GetParam()));
    startupCameraSystem.setProxiAuxiliaryCamera(
        static_cast<uint8_t>(std::get<AUXPRESENT>(GetParam())));
    startupCameraSystem.setUpSuppression();
    startupCameraSystem.setUpSequence();
    startupCameraSystem.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX,
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS),
                     testing::Values(EIgnition::START, EIgnition::RUN),
                     testing::Values(OPTION_CAMERA_TYPE_ABSENT, OPTION_CAMERA_TYPE_PRESENT)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_CVADAS_AUX_NCD_Startup_Camera_System_REF_27661_REF_27605_TEST::
            ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto ignitionNameIt = IGNITION_NAMES.find(std::get<EIgnition>(info.param));
        auto auxPresentNameIt = AUX_PRESENT_NAMES.find(std::get<EAuxPresent>(info.param));
        std::string testName{"UNDEFINED"};

        if (cameraNameIt != CAMERA_TYPE_NAMES.end() && ignitionNameIt != IGNITION_NAMES.end() &&
            auxPresentNameIt != AUX_PRESENT_NAMES.end()) {
            testName = cameraNameIt->second + "_" + ignitionNameIt->second + "_" +
                       auxPresentNameIt->second;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc
