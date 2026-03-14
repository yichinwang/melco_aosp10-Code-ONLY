/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_1_VC_Trans_Equipped_REF_18826.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_1_VC_Trans_Equipped_REF_18826_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_1_VC_Trans_Equipped_REF_18826 mVehicleUpdate_1_VC_Trans_Equipped;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_1_VC_Trans_Equipped.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_1_VC_Trans_Equipped.getQCarCamMock(),
                    qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_Trans_Equipped_REF_18826_TEST, sendToRvcm_Manual)
{
    mVehicleUpdate_1_VC_Trans_Equipped.setUpTransmission(ETransmissionEquipped::MANUAL);
    mVehicleUpdate_1_VC_Trans_Equipped.setUpSequence();
}

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_Trans_Equipped_REF_18826_TEST, sendToRvcm_Automatic)
{
    mVehicleUpdate_1_VC_Trans_Equipped.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mVehicleUpdate_1_VC_Trans_Equipped.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com