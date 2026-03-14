/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_Hide_on_ignition_off_REF_30410.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Hide_on_ignition_off_REF_30410_TEST : public ::testing::TestWithParam<CamType> {
protected:
    DT25_CVADAS_Hide_on_ignition_off_REF_30410 mSequence;
};

TEST_P(DT25_CVADAS_Hide_on_ignition_off_REF_30410_TEST, hideCamera)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(REF_30410,
                        DT25_CVADAS_Hide_on_ignition_off_REF_30410_TEST,
                        testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
