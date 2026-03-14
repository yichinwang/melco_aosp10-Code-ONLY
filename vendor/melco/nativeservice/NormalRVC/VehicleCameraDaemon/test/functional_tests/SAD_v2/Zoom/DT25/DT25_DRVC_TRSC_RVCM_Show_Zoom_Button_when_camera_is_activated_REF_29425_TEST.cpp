/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425.h"
#include "SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EZoomViewResp>> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425_TEST,
       DISABLED_manual_activate)
{
    DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setZoomViewResp(std::get<EZoomViewResp>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425_TEST,
       DISABLED_auto_activate)
{
    DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setZoomViewResp(std::get<EZoomViewResp>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EZoomViewResp::Zoom1x,
                                     EZoomViewResp::Zoom4x,
                                     EZoomViewResp::TRA,
                                     EZoomViewResp::SNA)),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Show_Zoom_Button_when_camera_is_activated_REF_29425_TEST::ParamType>&
           info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));
        auto zoomViewRespNameIt = ZOOM_VIEW_RESP_NAMES.find(std::get<EZoomViewResp>(info.param));
        std::string testName{"UNDEFINED"};

        if (cameraNameIt != CAMERA_TYPE_NAMES.end() &&
            zoomViewRespNameIt != ZOOM_VIEW_RESP_NAMES.end()) {
            testName = cameraNameIt->second + "_" + zoomViewRespNameIt->second;
        }
        return testName;
    });

}  // namespace com::mitsubishielectric::ahu::normalrvc