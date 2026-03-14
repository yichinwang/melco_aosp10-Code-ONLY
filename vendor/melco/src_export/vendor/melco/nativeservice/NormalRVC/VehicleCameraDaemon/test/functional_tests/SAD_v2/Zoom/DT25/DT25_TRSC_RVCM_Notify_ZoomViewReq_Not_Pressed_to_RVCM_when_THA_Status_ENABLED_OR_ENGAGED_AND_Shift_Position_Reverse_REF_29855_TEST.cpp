/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_Reverse_REF_29855.h"
#include "SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EShiftLeverPosition, ETHAStatus>> {
};

TEST_P(
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855_TEST,
    DISABLED_manual_activate)
{
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setUpNewShiftLeverPosition(std::get<EShiftLeverPosition>(GetParam()));
    mDB.setUpTHAStatus(std::get<ETHAStatus>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855_TEST,
    DISABLED_auto_activate)
{
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setUpNewShiftLeverPosition(std::get<EShiftLeverPosition>(GetParam()));
    mDB.setUpTHAStatus(std::get<ETHAStatus>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EShiftLeverPosition::REVERSE),
                     testing::Values(ETHAStatus::ENABLED, ETHAStatus::ENGAGED)),
    [](const testing::TestParamInfo<
        DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855_TEST::
            ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto shiftLeverPositionNameIt =
            SHIFT_LEVER_POSITION_NAMES.find(std::get<EShiftLeverPosition>(info.param));
        auto thaStatusNameIt = THA_STATUS_NAMES.find(std::get<ETHAStatus>(info.param));

        std::string testName{"UNDEFINED"};
        if (cameraNameIt != CAMERA_TYPE_NAMES.end() &&
            shiftLeverPositionNameIt != SHIFT_LEVER_POSITION_NAMES.end() &&
            thaStatusNameIt != THA_STATUS_NAMES.end()) {
            testName = cameraNameIt->second + "_" + shiftLeverPositionNameIt->second + "_" +
                       thaStatusNameIt->second;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc