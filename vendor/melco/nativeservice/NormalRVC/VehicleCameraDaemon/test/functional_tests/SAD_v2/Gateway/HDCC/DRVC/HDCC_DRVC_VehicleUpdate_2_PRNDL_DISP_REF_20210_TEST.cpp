/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_VehicleUpdate_2_PRNDL_DISP_REF_20210.h"

namespace com::mitsubishielectric::ahu::normalrvc {
class HDCC_DRVC_VehicleUpdate_2_PRNDL_DISP_REF_20210_TEST : public ::testing::Test {
protected:
    HDCC_DRVC_VehicleUpdate_2_PRNDL_DISP_REF_20210 mVehicleUpdate_2_PRNDL_DISP;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_PRNDL_DISP.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_PRNDL_DISP.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }

    void TearDown() override { mVehicleUpdate_2_PRNDL_DISP.stopSequence(); }
};

TEST_F(HDCC_DRVC_VehicleUpdate_2_PRNDL_DISP_REF_20210_TEST, test)
{
    mVehicleUpdate_2_PRNDL_DISP.setUpSequence();
    mVehicleUpdate_2_PRNDL_DISP.startSequence();
}
}  // namespace com::mitsubishielectric::ahu::normalrvc
