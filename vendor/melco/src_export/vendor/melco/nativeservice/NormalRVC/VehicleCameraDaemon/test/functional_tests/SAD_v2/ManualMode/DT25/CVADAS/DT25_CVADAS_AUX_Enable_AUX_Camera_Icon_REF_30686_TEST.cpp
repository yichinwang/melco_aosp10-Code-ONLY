/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/ManualMode/DT25/CVADAS/DT25_CVADAS_AUX_Enable_AUX_Camera_Icon_REF_30686.h"
#include "SAD_v2/FunctionalTestsMaps.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_AUX_Enable_AUX_Camera_Icon_REF_30686_TEST
    : public ::testing::TestWithParam<EIgnition> {
protected:
    void TearDown() override { test.stopSequence(); }

    DT25_CVADAS_AUX_Enable_AUX_Camera_Icon_REF_30686 test;
};

TEST_P(DT25_CVADAS_AUX_Enable_AUX_Camera_Icon_REF_30686_TEST, test)
{
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setUpIgnition(GetParam());
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_CVADAS_AUX,
                        DT25_CVADAS_AUX_Enable_AUX_Camera_Icon_REF_30686_TEST,
                        testing::Values(EIgnition::START, EIgnition::RUN));

}  // namespace com::mitsubishielectric::ahu::normalrvc
