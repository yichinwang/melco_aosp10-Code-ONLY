/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457.h"
#include "SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

using AuxPresence = uint8_t;
using Cancellation = bool;

class DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition, AuxPresence, Cancellation>> {
protected:
    DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457 mShutDownSequence;

    void SetUp() override
    {
        auto& param = GetParam();
        mShutDownSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(param));
        mShutDownSequence.setUpIgnition(std::get<IGNITION>(param));
        mShutDownSequence.setProxiAuxiliaryCamera(std::get<AUX>(param));
        mShutDownSequence.setUpShutdownCancellation(std::get<CANCELLATION>(param));
    }

private:
    enum { MAINCAMERATYPE, IGNITION, AUX, CANCELLATION };
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457_TEST, test)
{
    mShutDownSequence.setUpSuppression();
    mShutDownSequence.setUpSequence();
    mShutDownSequence.startSequence();
    mShutDownSequence.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown,
    DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS),
                     testing::Values(EIgnition::IGN_LK, EIgnition::SNA),
                     testing::Values(OPTION_CAMERA_TYPE_PRESENT, OPTION_CAMERA_TYPE_ABSENT),
                     testing::Values(true, false)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_CVADAS_Shutdown_On_Ignition_REF_28457_TEST::ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto ignitionNameIt = IGNITION_NAMES.find(std::get<EIgnition>(info.param));
        auto isAuxPresent =
            std::get<AuxPresence>(info.param) ? "_AUX_IS_PRESENT_" : "_AUX_IS_ABSENT_";
        auto cancellation =
            std::get<Cancellation>(info.param) ? "_WithCancellation_" : "_WithoutCancellation_";
        std::string testName{"UNDEFINED"};
        if (cameraNameIt != CAMERA_TYPE_NAMES.end() && ignitionNameIt != IGNITION_NAMES.end()) {
            testName = cameraNameIt->second + "_IGNITION_" + ignitionNameIt->second + isAuxPresent +
                       cancellation;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc
