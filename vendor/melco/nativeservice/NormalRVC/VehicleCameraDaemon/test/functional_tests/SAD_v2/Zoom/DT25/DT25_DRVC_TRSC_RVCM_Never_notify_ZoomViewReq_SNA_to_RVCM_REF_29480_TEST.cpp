/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480.h"

#include "DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430.h"
#include "DT25_DRVC_TRSC_RVCM_Zoom_button_press_and_release_REF_29350.h"
#include "DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_Reverse_REF_29855.h"

#include "SAD_v2/FunctionalTestsMaps.h"

template <class TBaseSequence>
class DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480_TEST
    : public testing::Test {
protected:
    DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480<TBaseSequence> mDB;
};

using ShiftPositionSequence =
    DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502;

using MyTypes = ::testing::Types<
    DT25_DRVC_TRSC_RVCM_Zoom_button_press_and_release_REF_29350<ShiftPositionSequence>,
    DT25_DRVC_TRSC_RVCM_Zoom_button_display_by_vehicle_speed_change_REF_29430<
        ShiftPositionSequence>,
    DT25_TRSC_RVCM_Notify_ZoomViewReq_Not_Pressed_to_RVCM_when_THA_Status_ENABLED_OR_ENGAGED_AND_Shift_Position_REF_29855<
        ShiftPositionSequence>>;

TYPED_TEST_SUITE(DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480_TEST, MyTypes);

TYPED_TEST(DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480_TEST,
           DISABLED_test_drvc)
{
    DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480<TypeParam>& dB = this->mDB;

    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_DRVC);
    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();

    dB.stopSequence();
}

TYPED_TEST(DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480_TEST,
           DISABLED_test_trsc)
{
    DT25_DRVC_TRSC_RVCM_Never_notify_ZoomViewReq_SNA_to_RVCM_REF_29480<TypeParam>& dB = this->mDB;

    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_TRSC_RVCM);
    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();

    dB.stopSequence();
}
