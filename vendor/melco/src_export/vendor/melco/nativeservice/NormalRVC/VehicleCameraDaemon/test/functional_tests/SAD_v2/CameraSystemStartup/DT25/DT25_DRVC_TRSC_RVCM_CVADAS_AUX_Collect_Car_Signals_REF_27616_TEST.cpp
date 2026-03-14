/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mCollectCarSignals.stopSequence(); }

protected:
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616 mCollectCarSignals;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616_TEST, test)
{
    mCollectCarSignals.setUpMainCameraType(GetParam());
    mCollectCarSignals.setUpSuppression();
    mCollectCarSignals.setUpSequence();
    mCollectCarSignals.startSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM_CVADAS_AUX,
                        DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616_TEST,
                        testing::Values(CamType::CT_DRVC,
                                        CamType::CT_TRSC_RVCM,
                                        CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
