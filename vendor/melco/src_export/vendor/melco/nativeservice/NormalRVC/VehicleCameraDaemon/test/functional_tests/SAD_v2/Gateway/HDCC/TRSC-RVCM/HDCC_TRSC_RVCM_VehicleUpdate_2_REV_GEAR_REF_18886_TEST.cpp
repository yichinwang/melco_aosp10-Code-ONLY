/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_2_REV_GEAR_REF_18886.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_2_REV_GEAR_REF_18886_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_2_REV_GEAR_REF_18886 mVehicleUpdate_2_REV_GEAR;

protected:
    void SetUp() override
    {
        using namespace testing;
        mVehicleUpdate_2_REV_GEAR.setUpTransmission(ETransmissionEquipped::MANUAL);
        EXPECT_CALL(mVehicleUpdate_2_REV_GEAR.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_REV_GEAR.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_2_REV_GEAR_REF_18886_TEST, sendToRvcm)
{
    mVehicleUpdate_2_REV_GEAR.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com