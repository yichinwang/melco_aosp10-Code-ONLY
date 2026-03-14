/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_1_NetCfg_TRSCM_REF_18822.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_1_NetCfg_TRSCM_REF_18822_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_1_NetCfg_TRSCM_REF_18822 mVehicleUpdate_1_NetCfg_TRSCM;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_1_NetCfg_TRSCM.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_1_NetCfg_TRSCM.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_NetCfg_TRSCM_REF_18822_TEST, sendToRvcm)
{
    mVehicleUpdate_1_NetCfg_TRSCM.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com