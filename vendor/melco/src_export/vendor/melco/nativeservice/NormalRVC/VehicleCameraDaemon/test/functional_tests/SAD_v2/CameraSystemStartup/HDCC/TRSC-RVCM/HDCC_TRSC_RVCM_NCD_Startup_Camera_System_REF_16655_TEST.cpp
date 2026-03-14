/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_NCD_Startup_Camera_System_REF_16655.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_NCD_Startup_Camera_System_REF_16655_TEST : public ::testing::Test {
protected:
    HDCC_TRSC_RVCM_NCD_Startup_Camera_System_REF_16655 mStartupCameraSystem;

protected:
    void SetUp() override
    {
        // getByte() is called with lots of other PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mStartupCameraSystem.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mStartupCameraSystem.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_F(HDCC_TRSC_RVCM_NCD_Startup_Camera_System_REF_16655_TEST, test)
{
    mStartupCameraSystem.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
