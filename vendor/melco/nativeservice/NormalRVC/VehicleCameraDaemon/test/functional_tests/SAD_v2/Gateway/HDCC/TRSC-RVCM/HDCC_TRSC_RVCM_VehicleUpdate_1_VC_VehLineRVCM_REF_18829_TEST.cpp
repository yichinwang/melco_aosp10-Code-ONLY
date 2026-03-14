/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829_TEST : public testing::Test {
protected:
    HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829 mVehicleUpdate_1_VC_VehLineRVCM;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_1_VC_VehLineRVCM.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_1_VC_VehLineRVCM.getQCarCamMock(),
                    qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }
};

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829_TEST, sendToRvcm_D2_PNET)
{
    mVehicleUpdate_1_VC_VehLineRVCM.setUpCarline(VehicleLineIdSR22::VL_D2);
    mVehicleUpdate_1_VC_VehLineRVCM.setUpCarline(VehicleLineIdSR22::VL_D2);
    mVehicleUpdate_1_VC_VehLineRVCM.setUpSequence();
}

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829_TEST, sendToRvcm_D2_ME)
{
    mVehicleUpdate_1_VC_VehLineRVCM.setUpCarline(VehicleLineIdSR22::VL_D2);
    mVehicleUpdate_1_VC_VehLineRVCM.setUpCarline(VehicleLineIdSR22::VL_DJ);
    mVehicleUpdate_1_VC_VehLineRVCM.setUpSequence();
}

TEST_F(HDCC_TRSC_RVCM_VehicleUpdate_1_VC_VehLineRVCM_REF_18829_TEST, sendToRvcm_Non_D2)
{
    mVehicleUpdate_1_VC_VehLineRVCM.setUpCarline(VehicleLineIdSR22::VL_DJ);
    mVehicleUpdate_1_VC_VehLineRVCM.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com