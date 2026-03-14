/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_2_VC_Steering_Cfactor_REF_18882.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_2_VC_Steering_Cfactor_REF_18882_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_2_VC_Steering_Cfactor_REF_18882
        mVehicleUpdate_2_VC_Steering_Cfactor;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_VC_Steering_Cfactor.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_VC_Steering_Cfactor.getQCarCamMock(),
                    qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_2_VC_Steering_Cfactor_REF_18882_TEST, sendToRvcm)
{
    mVehicleUpdate_2_VC_Steering_Cfactor.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com