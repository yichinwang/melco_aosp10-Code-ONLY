/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_Hide_on_ImageDefeatRQSts_Pressed_REF_30409.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Hide_on_ImageDefeatRQSts_Pressed_REF_30409_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_Hide_on_ImageDefeatRQSts_Pressed_REF_30409 mSequence;
};

TEST_P(DT25_CVADAS_Hide_on_ImageDefeatRQSts_Pressed_REF_30409_TEST, hideCamera)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30409,
                        DT25_CVADAS_Hide_on_ImageDefeatRQSts_Pressed_REF_30409_TEST,
                        testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
