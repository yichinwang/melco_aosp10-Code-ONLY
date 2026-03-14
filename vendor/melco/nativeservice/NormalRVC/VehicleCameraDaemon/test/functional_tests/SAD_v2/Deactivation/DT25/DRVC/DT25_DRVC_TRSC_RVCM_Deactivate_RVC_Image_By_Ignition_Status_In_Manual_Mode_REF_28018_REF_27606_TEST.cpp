/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606.h"
#include "CpuComInteraction/EIgnition.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition>> {
protected:
    void TearDown() override { mDeactivateByIgnition.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606
        mDeactivateByIgnition;

    enum { MAINCAMERATYPE = 0, IGNITIONSTATUS };
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606_TEST,
    test)
{
    mDeactivateByIgnition.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDeactivateByIgnition.setUpIgnitionStatus(std::get<IGNITIONSTATUS>(GetParam()));
    mDeactivateByIgnition.setUpSuppression();
    mDeactivateByIgnition.setUpSequence();
    mDeactivateByIgnition.startSequence();
}

auto print_param =
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606_TEST::
            ParamType>& info) {
        static int counter{0};
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto ignitionNameIt = IGNITION_NAMES.find(std::get<EIgnition>(info.param));
        std::string testName{std::to_string(counter++)};
        if (cameraNameIt != CAMERA_TYPE_NAMES.end() && ignitionNameIt != IGNITION_NAMES.end())
            testName = cameraNameIt->second + "_" + ignitionNameIt->second;
        return testName;
    };

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606_TEST,
    testing::Combine(
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        testing::Values(EIgnition::IGN_LK, EIgnition::ACC, EIgnition::START, EIgnition::SNA)),
    print_param);

}  // namespace com::mitsubishielectric::ahu::normalrvc
