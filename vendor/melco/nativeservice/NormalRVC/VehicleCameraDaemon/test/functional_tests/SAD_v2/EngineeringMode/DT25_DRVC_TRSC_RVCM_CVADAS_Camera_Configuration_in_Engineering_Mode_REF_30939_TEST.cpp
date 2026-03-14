/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EConfigMode>> {
protected:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

protected:
    DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939
        mActivateInAutoMode;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939_TEST, test)
{
    mActivateInAutoMode.setUpMainCameraType(std::get<CamType>(GetParam()));
    mActivateInAutoMode.setUpIgnition(EIgnition::RUN);
    mActivateInAutoMode.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    mActivateInAutoMode.setConfigMode(std::get<EConfigMode>(GetParam()));
    mActivateInAutoMode.setUpSuppression();
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939_TEST,
       signal_lost)
{
    mActivateInAutoMode.setUpMainCameraType(std::get<CamType>(GetParam()));
    mActivateInAutoMode.setUpIgnition(EIgnition::RUN);
    mActivateInAutoMode.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mActivateInAutoMode.setConfigMode(std::get<EConfigMode>(GetParam()));
    mActivateInAutoMode.setUpSuppression();
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_DRVC_TRSC_RVCM_CVADAS_Camera_Configuration_in_Engineering_Mode_REF_30939_TEST,
    testing::Combine(testing::Values(CamType::CT_CVADAS, CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EConfigMode::ENABLE, EConfigMode::DISABLE)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
