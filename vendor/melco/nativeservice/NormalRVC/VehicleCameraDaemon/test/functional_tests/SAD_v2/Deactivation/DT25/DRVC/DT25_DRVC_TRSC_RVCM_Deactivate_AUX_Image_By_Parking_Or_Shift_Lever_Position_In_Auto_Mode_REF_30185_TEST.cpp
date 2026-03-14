/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185.h"

#include <tuple>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EShiftLeverPosition, AuxCamera>> {
protected:
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDeactivationSequence;
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185_TEST,
    DelaySettingOff)
{
    mDeactivationSequence.setUpTTimer1Status(false);
    mDeactivationSequence.setUpIgnition(EIgnition::RUN);
    mDeactivationSequence.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDeactivationSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivationSequence.setUpShiftLeverPosition(std::get<EShiftLeverPosition>(GetParam()));
    mDeactivationSequence.setOptionalCamera(std::get<AuxCamera>(GetParam()));
    mDeactivationSequence.setUpSuppression();
    mDeactivationSequence.setUpSequence();
    mDeactivationSequence.startSequence();
    mDeactivationSequence.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185_TEST,
    DelaySettingON)
{
    mDeactivationSequence.setUpTTimer1Status(true);
    mDeactivationSequence.setUpIgnition(EIgnition::RUN);
    mDeactivationSequence.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDeactivationSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivationSequence.setUpShiftLeverPosition(EShiftLeverPosition::PARK);
    mDeactivationSequence.setOptionalCamera(std::get<AuxCamera>(GetParam()));
    mDeactivationSequence.setUpSuppression();
    mDeactivationSequence.setUpSequence();
    mDeactivationSequence.startSequence();
    mDeactivationSequence.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Parking_Or_Shift_Lever_Position_In_Auto_Mode_REF_30185_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE,
                                     EShiftLeverPosition::PARK,
                                     EShiftLeverPosition::NEUTRAL,
                                     EShiftLeverPosition::DRIVE,
                                     EShiftLeverPosition::LOW,
                                     EShiftLeverPosition::TIP_AUTOSTICK,
                                     EShiftLeverPosition::PLUS,
                                     EShiftLeverPosition::MINUS,
                                     EShiftLeverPosition::SPORT,
                                     EShiftLeverPosition::SNA),
                     testing::Values(AuxCamera::AUX2, AuxCamera::AUX2)));

}  // namespace com::mitsubishielectric::ahu::normalrvc