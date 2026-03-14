/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411 mSequence;
};

TEST_P(DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST, hideCamera)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST, test2)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mSequence.displayViewReceived(true);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST, test3)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mSequence.displayViewReceived(false);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST, testWithError)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    mSequence.displayViewReceived(false);
    mSequence.setUpSuppression();
    mSequence.setUpErrorSequence();
    mSequence.startErrorSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30411,
                        DT25_CVADAS_Hide_on_x_button_wo_signal_REF_30411_TEST,
                        testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
