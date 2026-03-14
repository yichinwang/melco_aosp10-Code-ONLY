/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Camera_Video_Input_Status_REF_20453.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_CHMSL_Camera_Video_Input_Status_REF_20453_TEST : public ::testing::Test {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mVideoInputStatus.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mVideoInputStatus.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mVideoInputStatus.getAndroidInitMock(), property_set(_, _))
            .WillRepeatedly(Return(1));
    }

protected:
    HDCC_CHMSL_Camera_Video_Input_Status_REF_20453 mVideoInputStatus;
};

TEST_F(HDCC_CHMSL_Camera_Video_Input_Status_REF_20453_TEST, test)
{
    mVideoInputStatus.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
