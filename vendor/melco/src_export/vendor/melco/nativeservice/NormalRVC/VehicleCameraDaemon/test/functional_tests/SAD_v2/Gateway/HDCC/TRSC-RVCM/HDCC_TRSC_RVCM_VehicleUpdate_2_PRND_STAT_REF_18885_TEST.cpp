/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_2_PRND_STAT_REF_18885.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_2_PRND_STAT_REF_18885_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_2_PRND_STAT_REF_18885 mVehicleUpdate_2_PRND_STAT;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_PRND_STAT.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_PRND_STAT.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_2_PRND_STAT_REF_18885_TEST, sendToRvcm)
{
    mVehicleUpdate_2_PRND_STAT.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com