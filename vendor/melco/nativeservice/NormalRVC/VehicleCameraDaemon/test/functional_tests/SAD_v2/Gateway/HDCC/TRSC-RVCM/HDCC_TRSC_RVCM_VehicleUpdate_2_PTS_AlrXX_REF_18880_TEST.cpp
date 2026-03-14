/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_2_PTS_AlrXX_REF_18880.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_2_PTS_AlrXX_REF_18880_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_2_PTS_AlrXX_REF_18880 mVehicleUpdate_2_PTS_AlrXX;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_PTS_AlrXX.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_PTS_AlrXX.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_2_PTS_AlrXX_REF_18880_TEST, sendToRvcm)
{
    mVehicleUpdate_2_PTS_AlrXX.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com