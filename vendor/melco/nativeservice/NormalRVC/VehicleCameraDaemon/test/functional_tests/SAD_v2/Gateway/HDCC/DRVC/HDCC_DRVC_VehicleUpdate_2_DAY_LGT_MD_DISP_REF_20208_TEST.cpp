/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_VehicleUpdate_2_DAY_LGT_MD_DISP_REF_20208.h"

namespace com::mitsubishielectric::ahu::normalrvc {
class HDCC_DRVC_VehicleUpdate_2_DAY_LGT_MD_DISP_REF_20208_TEST : public ::testing::Test {
protected:
    HDCC_DRVC_VehicleUpdate_2_DAY_LGT_MD_DISP_REF_20208 mVehicleUpdate_2_DAY_LGT_MD_DISP;

protected:
    void SetUp() override
    {
        using namespace testing;

        EXPECT_CALL(mVehicleUpdate_2_DAY_LGT_MD_DISP.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        EXPECT_CALL(mVehicleUpdate_2_DAY_LGT_MD_DISP.getQCarCamMock(),
                    qcarcam_s_param(HANDLER, _, _))
            .Times(AtLeast(1));
    }

    void TearDown() override { mVehicleUpdate_2_DAY_LGT_MD_DISP.stopSequence(); }
};

TEST_F(HDCC_DRVC_VehicleUpdate_2_DAY_LGT_MD_DISP_REF_20208_TEST, test)
{
    mVehicleUpdate_2_DAY_LGT_MD_DISP.setUpSequence();
    mVehicleUpdate_2_DAY_LGT_MD_DISP.startSequence();
}
}  // namespace com::mitsubishielectric::ahu::normalrvc
