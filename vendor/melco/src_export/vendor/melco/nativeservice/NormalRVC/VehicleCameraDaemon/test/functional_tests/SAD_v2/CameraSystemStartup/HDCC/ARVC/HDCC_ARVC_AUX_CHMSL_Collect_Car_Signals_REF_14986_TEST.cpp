/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_CHMSL_Collect_Car_Signals_REF_14986.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_AUX_CHMSL_Collect_Car_Signals_REF_14986_TEST
    : public ::testing::TestWithParam<ETransmissionEquipped> {
protected:
    HDCC_ARVC_AUX_CHMSL_Collect_Car_Signals_REF_14986 mCollectCarSignals;
};

INSTANTIATE_TEST_CASE_P(TransmissionType,
                        HDCC_ARVC_AUX_CHMSL_Collect_Car_Signals_REF_14986_TEST,
                        testing::Values(ETransmissionEquipped::MANUAL,
                                        ETransmissionEquipped::AUTOMATIC));

TEST_P(HDCC_ARVC_AUX_CHMSL_Collect_Car_Signals_REF_14986_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam());
    mCollectCarSignals.setUpSequence();
    mCollectCarSignals.startSequence();

    mCollectCarSignals.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
