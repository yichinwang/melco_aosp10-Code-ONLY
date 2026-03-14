/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Start_Camera_System_REF_20345_REF_20388_REF_20392.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_CHMSL_Start_Camera_System_REF_20345_REF_20388_REF_20392_TEST : public Test {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mStartCameraSystem.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mStartCameraSystem.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mStartCameraSystem.getAndroidInitMock(), property_set(_, _))
            .WillRepeatedly(Return(1));
    }

protected:
    HDCC_CHMSL_Start_Camera_System_REF_20345_REF_20388_REF_20392 mStartCameraSystem;
};

TEST_F(HDCC_CHMSL_Start_Camera_System_REF_20345_REF_20388_REF_20392_TEST, test)
{
    mStartCameraSystem.setUpSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
