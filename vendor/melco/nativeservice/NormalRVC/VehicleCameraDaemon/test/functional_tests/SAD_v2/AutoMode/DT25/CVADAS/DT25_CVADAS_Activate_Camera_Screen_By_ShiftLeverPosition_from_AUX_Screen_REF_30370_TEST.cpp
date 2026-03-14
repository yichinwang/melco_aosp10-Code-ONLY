/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

protected:
    DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370
        mActivateInAutoMode;
};

TEST_P(DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370_TEST,
       test)
{
    mActivateInAutoMode.setUpMainCameraType(GetParam());
    mActivateInAutoMode.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateInAutoMode.setUpIgnition(EIgnition::RUN);
    mActivateInAutoMode.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    mActivateInAutoMode.setUpSuppression();
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

TEST_P(DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370_TEST,
       signal_lost)
{
    mActivateInAutoMode.setUpMainCameraType(GetParam());
    mActivateInAutoMode.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateInAutoMode.setUpIgnition(EIgnition::RUN);
    mActivateInAutoMode.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mActivateInAutoMode.setUpSuppression();
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_from_AUX_Screen_REF_30370_TEST,
    testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
