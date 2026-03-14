/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404.h"

#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_REF_28017.h"

#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_X_Button_during_TTimer1_REF_28461.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ignition_status_during_TTimer1_REF_28490.h"
#include "SAD_v2/Deactivation/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469.h"

#include "SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

template <class TBaseSequence>
class
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404_TEST
    : public testing::Test {
protected:
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404<
        TBaseSequence>
        mDB;
};

using ShiftPositionSequence =
    DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502;
using MyTypes = ::testing::Types<
    // deactivation in manual mode
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_REF_28017,
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Ignition_Status_In_Manual_Mode_REF_28018_REF_27606,
    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_Parking_In_Manual_Mode_REF_28019,
    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123,

    // Deactivation in auto mode
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_Ignition_status_REF_28460<ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_X_Button_during_TTimer1_REF_28461<
        ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469<
        ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474<ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ignition_status_during_TTimer1_REF_28490<
        ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_status_REF_28494<
        ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576<
        ShiftPositionSequence>>;

TYPED_TEST_SUITE(
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404_TEST,
    MyTypes);

TYPED_TEST(
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404_TEST,
    DISABLED_test_drvc)
{
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404<
        TypeParam>& mDB = this->mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(CamType::CT_DRVC);
    mDB.setZoomViewResp(EZoomViewResp::Zoom1x);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TYPED_TEST(
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404_TEST,
    DISABLED_test_trscrvcm)
{
    DT25_DRVC_TRSC_RVCM_Notify_ZoomViewReq_Default_to_RVCM_when_camera_is_deactivated_REF_29404<
        TypeParam>& mDB = this->mDB;

    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(CamType::CT_TRSC_RVCM);
    mDB.setZoomViewResp(EZoomViewResp::Zoom1x);

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc