/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_1_VC_WHL_BASE_LENGTH_REF_18828.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_1_VC_WHL_BASE_LENGTH_REF_18828_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_1_VC_WHL_BASE_LENGTH_REF_18828 mVehicleUpdate_1_VC_WHL_BASE_LENGTH;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_1_VC_WHL_BASE_LENGTH.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_1_VC_WHL_BASE_LENGTH.getQCarCamMock(),
                    qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_WHL_BASE_LENGTH_REF_18828_TEST, sendToRvcm)
{
    mVehicleUpdate_1_VC_WHL_BASE_LENGTH.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com