/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571.h"
#include "Base/EShiftLeverPosition.h"
#include "gtest/gtest-param-test.h"
#include <gtest/gtest.h>

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EShiftLeverPosition>> {
protected:
    void TearDown() override { mDB.stopSequence(); }
    enum { MAINCAMERATYPE = 0, SHIFTLEVERPOSITION };

    DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571 mDB;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571_TEST, test)
{
    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setShiftLeverPosition(std::get<SHIFTLEVERPOSITION>(GetParam()));
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571_TEST,
       test_qcarcam_start_failure)
{
    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setShiftLeverPosition(std::get<SHIFTLEVERPOSITION>(GetParam()));
    mDB.setIsQCarCamStartOk(false);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EShiftLeverPosition::NEUTRAL, EShiftLeverPosition::PARK)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571_TEST::ParamType>& info) {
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
