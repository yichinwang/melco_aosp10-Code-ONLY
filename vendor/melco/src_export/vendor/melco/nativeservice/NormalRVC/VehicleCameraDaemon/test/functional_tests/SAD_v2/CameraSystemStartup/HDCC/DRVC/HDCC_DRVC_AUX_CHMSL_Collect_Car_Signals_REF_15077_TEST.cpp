/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Collect_Car_Signals_REF_15077.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_CHMSL_Collect_Car_Signals_REF_15077_TEST
    : public ::testing::TestWithParam<ETransmissionEquipped> {
protected:
    void SetUp() {}

    void TearDown() override { mCollectCarSignals.stopSequence(); }

protected:
    HDCC_DRVC_AUX_CHMSL_Collect_Car_Signals_REF_15077 mCollectCarSignals;
};

INSTANTIATE_TEST_CASE_P(TransmissionType,
                        HDCC_DRVC_AUX_CHMSL_Collect_Car_Signals_REF_15077_TEST,
                        testing::Values(ETransmissionEquipped::MANUAL,
                                        ETransmissionEquipped::AUTOMATIC));

TEST_P(HDCC_DRVC_AUX_CHMSL_Collect_Car_Signals_REF_15077_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam());
    mCollectCarSignals.setUpSequence();
    mCollectCarSignals.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc