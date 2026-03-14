/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_NCD_Collect_Car_Signals_REF_15333.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_SVC_NCD_Collect_Car_Signals_REF_15333_TEST
    : public ::testing::TestWithParam<ETransmissionEquipped> {
public:
    void TearDown() override { mCollectCarSignals.stopSequence(); }

protected:
    HDCC_SVC_NCD_Collect_Car_Signals_REF_15333 mCollectCarSignals;
};

INSTANTIATE_TEST_CASE_P(TransmissionType,
                        HDCC_SVC_NCD_Collect_Car_Signals_REF_15333_TEST,
                        testing::Values(ETransmissionEquipped::MANUAL,
                                        ETransmissionEquipped::AUTOMATIC));

TEST_P(HDCC_SVC_NCD_Collect_Car_Signals_REF_15333_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam());
    mCollectCarSignals.setUpSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
