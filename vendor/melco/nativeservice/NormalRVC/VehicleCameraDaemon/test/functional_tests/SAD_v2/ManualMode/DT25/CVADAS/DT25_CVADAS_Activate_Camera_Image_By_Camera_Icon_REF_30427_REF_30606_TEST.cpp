/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/ManualMode/DT25/CVADAS/DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606.h"
#include "Base/EShiftLeverPosition.h"
#include "gtest/gtest-param-test.h"
#include <gtest/gtest.h>

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EShiftLeverPosition, bool>> {
protected:
    void TearDown() override { mDB.stopSequence(); }
    enum { MAINCAMERATYPE = 0, SHIFTLEVERPOSITION, DISPLAYVIEW };

    DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606 mDB;
};

TEST_P(DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606_TEST, test_REF_30426)
{
    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setShiftLeverPosition(std::get<SHIFTLEVERPOSITION>(GetParam()));
    mDB.displayViewReceived(std::get<DISPLAYVIEW>(GetParam()));
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

TEST_P(DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606_TEST,
       test_qcarcam_start_failure_REF_30606)
{
    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setShiftLeverPosition(std::get<SHIFTLEVERPOSITION>(GetParam()));
    mDB.displayViewReceived(std::get<DISPLAYVIEW>(GetParam()));
    mDB.setIsQCarCamStartOk(false);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606_TEST,
    testing::Combine(testing::Values(CamType::CT_CVADAS),
                     testing::Values(EShiftLeverPosition::NEUTRAL, EShiftLeverPosition::PARK),
                     testing::Values(true, false)),
    [](const testing::TestParamInfo<
        DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606_TEST::ParamType>&
           info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto shiftPositionNameIt =
            SHIFT_LEVER_POSITION_NAMES.find(std::get<EShiftLeverPosition>(info.param));
        auto displayViewReceived =
            std::get<bool>(info.param) ? "DisplayViewReceived" : "DisplayViewNotReceived";
        std::string testName{"UNDEFINED"};

        if (cameraNameIt != CAMERA_TYPE_NAMES.end() &&
            shiftPositionNameIt != SHIFT_LEVER_POSITION_NAMES.end()) {
            testName = cameraNameIt->second + "_" + shiftPositionNameIt->second + "_" +
                       displayViewReceived;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc
