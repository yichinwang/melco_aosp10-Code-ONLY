/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097.h"
#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852.h"
#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854.h"

#include "Base/EShiftLeverPosition.h"
#include "gtest/gtest-param-test.h"
#include <gtest/gtest.h>

#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST
    : public ::testing::TestWithParam<std::tuple<CamType>> {
protected:
    enum { MAINCAMERATYPE = 0 };
};

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST,
       AUX1FromAppMenu)
{
    DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mDB;

    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setEnableCondition(true);

    mDB.setInputSignal(qcarcam_input_signal_t::QCARCAM_INPUT_SIGNAL_LOST);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST,
       AUX2FromAppMenu)
{
    DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mDB;

    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setEnableCondition(true);
    mDB.setInputSignal(qcarcam_input_signal_t::QCARCAM_INPUT_SIGNAL_LOST);
    mDB.setAuxCamera(AuxCamera::AUX2);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST,
       FromRVCScreen)
{
    DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>
        mDB;

    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setEnableCondition(true);
    mDB.setInputSignal(qcarcam_input_signal_t::QCARCAM_INPUT_SIGNAL_LOST);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpMainCameraSuppresion();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST,
       AUX1FromSwitching)
{
    DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097<
        DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>>
        mDB;

    mDB.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setEnableCondition(true);

    mDB.setInputSignal(qcarcam_input_signal_t::QCARCAM_INPUT_SIGNAL_LOST);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpMainCameraSuppresion();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    DT25_DRVC_TRSC_RVCM_AUX,
    DT25_DRVC_TRSC_RVCM_AUX_Display_blue_screen_when_AUX_is_not_connected_REF_30097_TEST,
    Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
