/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_REF_16654.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

struct HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params {
    ETransmissionEquipped transmission;
    vehiclepwrmgr::common::EVpdState powerState;
};

class HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_REF_16654_TEST
    : public ::testing::TestWithParam<HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params> {
protected:
    void SetUp()
    {  // getByte() is called with lots of other PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mCollectCarSignals.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
    }

protected:
    HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_REF_16654 mCollectCarSignals;
};

INSTANTIATE_TEST_CASE_P(
    TransmissionType,
    HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_REF_16654_TEST,
    testing::Values(
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT},
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_RESUME},
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::MANUAL, vehiclepwrmgr::common::EVpdState::APP_RESTART},
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT},
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_RESUME},
        HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_Test_params{
            ETransmissionEquipped::AUTOMATIC, vehiclepwrmgr::common::EVpdState::APP_RESTART}));

TEST_P(HDCC_TRSC_RVCM_NCD_Collect_Car_Signals_REF_16654_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam().transmission);
    mCollectCarSignals.setPowerManagerState(GetParam().powerState);
    mCollectCarSignals.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
