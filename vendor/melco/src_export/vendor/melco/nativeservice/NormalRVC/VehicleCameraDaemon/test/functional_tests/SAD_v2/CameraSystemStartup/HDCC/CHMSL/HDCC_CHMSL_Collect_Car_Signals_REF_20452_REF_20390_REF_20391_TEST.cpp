/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Collect_Car_Signals_REF_20452.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_CHMSL_Collect_Car_Signals_REF_20452_REF_20390_REF_20391_TEST
    : public TestWithParam<ETransmissionEquipped> {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mCollectCarSignals.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mCollectCarSignals.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mCollectCarSignals.getAndroidInitMock(), property_set(_, _))
            .WillRepeatedly(Return(1));
    }

protected:
    HDCC_CHMSL_Collect_Car_Signals_REF_20452 mCollectCarSignals;
};

TEST_P(HDCC_CHMSL_Collect_Car_Signals_REF_20452_REF_20390_REF_20391_TEST, test)
{
    mCollectCarSignals.setUpTransmission(GetParam());
    mCollectCarSignals.setUpSequence();
}

INSTANTIATE_TEST_CASE_P(TransmissionType,
                        HDCC_CHMSL_Collect_Car_Signals_REF_20452_REF_20390_REF_20391_TEST,
                        Values(ETransmissionEquipped::MANUAL, ETransmissionEquipped::AUTOMATIC));

}  // namespace com::mitsubishielectric::ahu::normalrvc
