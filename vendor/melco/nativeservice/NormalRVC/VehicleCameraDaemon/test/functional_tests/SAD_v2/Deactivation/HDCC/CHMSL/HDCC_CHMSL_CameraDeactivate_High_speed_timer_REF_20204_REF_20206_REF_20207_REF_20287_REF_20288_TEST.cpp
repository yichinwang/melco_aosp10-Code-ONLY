/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class
    HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288_TEST
    : public testing::Test {
public:
    HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288
        mSequence;

public:
    void SetUp() override
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mSequence.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));
        // load backup settings
        EXPECT_CALL(mSequence.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mSequence.getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(1));
    }
};

TEST_F(
    HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288_TEST,
    hide_test)
{
    mSequence.setUpResetTimer(false);
    mSequence.setUpSequence();
}

TEST_F(
    HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288_TEST,
    reset_timer_test)
{
    mSequence.setUpResetTimer(true);
    mSequence.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
