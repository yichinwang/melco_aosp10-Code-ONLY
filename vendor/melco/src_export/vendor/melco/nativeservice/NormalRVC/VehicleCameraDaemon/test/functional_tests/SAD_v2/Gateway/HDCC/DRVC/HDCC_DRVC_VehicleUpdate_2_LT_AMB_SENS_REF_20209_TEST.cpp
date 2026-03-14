/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_VehicleUpdate_2_LT_AMB_SENS_REF_20209.h"

namespace com::mitsubishielectric::ahu::normalrvc {
class HDCC_DRVC_VehicleUpdate_2_LT_AMB_SENS_REF_20209_TEST : public ::testing::Test {
protected:
    HDCC_DRVC_VehicleUpdate_2_LT_AMB_SENS_REF_20209 mVehicleUpdate_2_LT_AMB_SENS;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_LT_AMB_SENS.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_LT_AMB_SENS.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }

    void TearDown() override { mVehicleUpdate_2_LT_AMB_SENS.stopSequence(); }
};

TEST_F(HDCC_DRVC_VehicleUpdate_2_LT_AMB_SENS_REF_20209_TEST, test)
{
    mVehicleUpdate_2_LT_AMB_SENS.setUpSequence();
    mVehicleUpdate_2_LT_AMB_SENS.startSequence();
}
}  // namespace com::mitsubishielectric::ahu::normalrvc
