/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032.h"
#include <thread>

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032_TEST
    : public testing::TestWithParam<std::tuple<ETransmissionEquipped, ETRSCStatus, EZoomViewResp>> {
protected:
    HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032 mActivateByCameraIcon;
    enum { TRANSMISSION = 0, TRSC_STATUS, ZOOM_VIEW_RESP };

protected:
    void SetUp() override
    {
        EXPECT_CALL(mActivateByCameraIcon.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mActivateByCameraIcon.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_P(HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032_TEST, test_receive_within_1000ms)
{
    mActivateByCameraIcon.setUpTransmission(std::get<TRANSMISSION>(GetParam()));
    mActivateByCameraIcon.setTrscStatus(std::get<TRSC_STATUS>(GetParam()));
    mActivateByCameraIcon.setZoomViewRespStatus(std::get<ZOOM_VIEW_RESP>(GetParam()));
    mActivateByCameraIcon.setSendResponse(true);
    mActivateByCameraIcon.setUpSequence();
}

TEST_P(HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032_TEST, DISABLED_test_not_receive)
{
    mActivateByCameraIcon.setUpTransmission(std::get<TRANSMISSION>(GetParam()));
    mActivateByCameraIcon.setTrscStatus(std::get<TRSC_STATUS>(GetParam()));
    mActivateByCameraIcon.setZoomViewRespStatus(std::get<ZOOM_VIEW_RESP>(GetParam()));
    mActivateByCameraIcon.setSendResponse(false);
    mActivateByCameraIcon.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(
    HDCC_TRSC_RVCM,
    HDCC_TRSC_RVCM_Activate_camera_by_camera_icon_REF_17032_TEST,
    testing::Values(
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::STANDBY,
                        EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::PREACTIVE,
                        EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::ACTIVE,
                        EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC, ETRSCStatus::SNA, EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::STANDBY,
                        EZoomViewResp::Zoom4x),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::PREACTIVE,
                        EZoomViewResp::SNA),
        std::make_tuple(ETransmissionEquipped::AUTOMATIC,
                        ETRSCStatus::ACTIVE,
                        EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::MANUAL, ETRSCStatus::SNA, EZoomViewResp::Zoom1x),
        std::make_tuple(ETransmissionEquipped::MANUAL, ETRSCStatus::SNA, EZoomViewResp::Zoom4x)));

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
