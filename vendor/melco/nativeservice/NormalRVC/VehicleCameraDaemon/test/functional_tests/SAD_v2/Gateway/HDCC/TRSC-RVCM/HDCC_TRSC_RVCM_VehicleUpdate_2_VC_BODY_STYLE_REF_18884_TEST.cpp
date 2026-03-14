/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_2_VC_BODY_STYLE_REF_18884.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_2_VC_BODY_STYLE_REF_18884_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_2_VC_BODY_STYLE_REF_18884 mVehicleUpdate_2_VC_BODY_STYLE;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_VC_BODY_STYLE.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_VC_BODY_STYLE.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_2_VC_BODY_STYLE_REF_18884_TEST, sendToRvcm)
{
    mVehicleUpdate_2_VC_BODY_STYLE.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com