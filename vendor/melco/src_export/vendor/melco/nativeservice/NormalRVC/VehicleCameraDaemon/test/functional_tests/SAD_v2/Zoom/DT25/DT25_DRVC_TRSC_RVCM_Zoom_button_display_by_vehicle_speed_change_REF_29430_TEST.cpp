/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430.h"
#include "SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
extern VehicleSpeed const VEHICLE_SPEED_LOW{100};   // 10 km/h
extern VehicleSpeed const VEHICLE_SPEED_HIGH{200};  // 20 km/h (> 12.8 km/h)

enum class EValueID {
    CamType = 0,
    InitZoomViewResp,
    VehicleSpeedInit,
    VehicleSpeedSecond,
};

}  // namespace

class DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430_TEST
    : public ::testing::TestWithParam<
          std::tuple<CamType, EZoomViewResp, VehicleSpeed, VehicleSpeed>> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430_TEST,
       DISABLED_manual_activate)
{
    DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<static_cast<int32_t>(EValueID::CamType)>(GetParam()));
    mDB.setZoomViewResp(std::get<static_cast<int32_t>(EValueID::InitZoomViewResp)>(GetParam()));
    mDB.setUpInitSpeed(std::get<static_cast<uint16_t>(EValueID::VehicleSpeedInit)>(GetParam()));
    mDB.setUpSecondSpeed(std::get<static_cast<uint16_t>(EValueID::VehicleSpeedSecond)>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430_TEST,
       DISABLED_auto_activate)
{
    DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<static_cast<int32_t>(EValueID::CamType)>(GetParam()));
    mDB.setZoomViewResp(std::get<static_cast<int32_t>(EValueID::InitZoomViewResp)>(GetParam()));
    mDB.setUpInitSpeed(std::get<static_cast<uint16_t>(EValueID::VehicleSpeedInit)>(GetParam()));
    mDB.setUpSecondSpeed(std::get<static_cast<uint16_t>(EValueID::VehicleSpeedSecond)>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EZoomViewResp::Zoom1x,
                                     EZoomViewResp::Zoom4x,
                                     EZoomViewResp::TRA,
                                     EZoomViewResp::SNA),
                     testing::Values(VEHICLE_SPEED_LOW, VEHICLE_SPEED_HIGH),
                     testing::Values(VEHICLE_SPEED_HIGH, VEHICLE_SPEED_LOW)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430_TEST::ParamType>&
           info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto initZoomViewRespNameIt = ZOOM_VIEW_RESP_NAMES.find(
            std::get<static_cast<int32_t>(EValueID::InitZoomViewResp)>(info.param));
        auto vehicleSpeedInit =
            std::get<static_cast<uint16_t>(EValueID::VehicleSpeedInit)>(info.param);
        auto vehicleSpeedSecond =
            std::get<static_cast<uint16_t>(EValueID::VehicleSpeedSecond)>(info.param);

        std::string testName{"UNDEFINED"};
        if (cameraNameIt != CAMERA_TYPE_NAMES.end() &&
            initZoomViewRespNameIt != ZOOM_VIEW_RESP_NAMES.end()) {
            testName = cameraNameIt->second + "_" + initZoomViewRespNameIt->second + "_" +
                       ((vehicleSpeedInit == VEHICLE_SPEED_LOW) ? "LOW_SPEED_" : "HIGH_SPEED_") +
                       ((vehicleSpeedSecond == VEHICLE_SPEED_LOW) ? "LOW_SPEED" : "HIGH_SPEED");
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc