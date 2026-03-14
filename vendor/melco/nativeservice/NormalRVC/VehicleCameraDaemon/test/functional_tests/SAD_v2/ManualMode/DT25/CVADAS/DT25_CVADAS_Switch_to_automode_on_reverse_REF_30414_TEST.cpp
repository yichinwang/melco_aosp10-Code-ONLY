/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_Switch_to_automode_on_reverse_REF_30414.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Switch_to_automode_on_reverse_REF_30414_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_Switch_to_automode_on_reverse_REF_30414 mSequence;
};

TEST_P(DT25_CVADAS_Switch_to_automode_on_reverse_REF_30414_TEST, switchToAutoMode)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30414,
                        DT25_CVADAS_Switch_to_automode_on_reverse_REF_30414_TEST,
                        testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
