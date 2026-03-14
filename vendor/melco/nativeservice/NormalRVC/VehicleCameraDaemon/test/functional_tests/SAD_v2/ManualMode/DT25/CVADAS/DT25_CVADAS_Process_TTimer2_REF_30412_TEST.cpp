/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_Process_TTimer2_REF_30412.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Process_TTimer2_REF_30412_TEST : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_Process_TTimer2_REF_30412 mSequence;
};

TEST_P(DT25_CVADAS_Process_TTimer2_REF_30412_TEST, timerRunOut)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(DT25_CVADAS_Process_TTimer2_REF_30412_TEST, timerNotRunOut)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setBreakVehicleSpeed(true);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30412,
                        DT25_CVADAS_Process_TTimer2_REF_30412_TEST,
                        testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
