/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "NCDMain/CarLineBase.h"

#include "HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_REF_16328.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

struct HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params {
    ETransmissionEquipped transmission;
    vehiclepwrmgr::common::EVpdState powerState;
};

class HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_REF_16328_TEST
    : public ::testing::TestWithParam<HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params> {
protected:
    HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_REF_16328 mCollectCarSignals;
};

INSTANTIATE_TEST_CASE_P(
    TransmissionType,
    HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_REF_16328_TEST,
    testing::Values(
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT},
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_RESUME},
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_RESTART},
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT},
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_RESUME},
        HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_RESTART}));

TEST_P(HDCC_TRSC_CVPM_NCD_Collect_Car_Signals_REF_16328_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam().transmission);
    mCollectCarSignals.setPowerManagerState(GetParam().powerState);
    mCollectCarSignals.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
