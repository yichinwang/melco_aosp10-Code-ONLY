/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_CHMSL_CameraDeactivate_Hide_camera_on_PARK_received_REF_20286_REF_20287_REF_20288.h"
#include "HDCC_CHMSL_CameraDeactivate_Hide_camera_on_ignition_REF_20202_REF_20287_REF_20288.h"
#include "HDCC_CHMSL_CameraDeactivate_Hide_camera_on_soft_button_pressed_REF_20203_REF_20287_REF_20288.h"
#include "HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288.h"

#include "HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

template <class TParentSequence>
class HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205_TEST : public testing::Test {
protected:
    HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205<TParentSequence> mSequence;

    void SetUp()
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

using NotifyTestTypes = ::testing::Types<
    HDCC_CHMSL_CameraDeactivate_Hide_camera_on_PARK_received_REF_20286_REF_20287_REF_20288,
    HDCC_CHMSL_CameraDeactivate_Hide_camera_on_soft_button_pressed_REF_20203_REF_20287_REF_20288,
    HDCC_CHMSL_CameraDeactivate_High_speed_timer_REF_20204_REF_20206_REF_20207_REF_20287_REF_20288>;

TYPED_TEST_SUITE(HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205_TEST,
                 NotifyTestTypes);

TYPED_TEST(HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205_TEST, test)
{
    this->mSequence.setUpSequence();
}

TEST(HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_on_ignition_REF_20205_TEST, test)
{
    HDCC_CHMSL_CameraDeactivate_Notify_VCPU_on_camera_hide_REF_20205<
        HDCC_CHMSL_CameraDeactivate_Hide_camera_on_ignition_REF_20202_REF_20287_REF_20288>
        sequence;

    // getByte() is called with lots of PROXIes which are not interested here.
    // But in order not to fail VehicleConfigMock should expect calls with any parameter.
    EXPECT_CALL(sequence.getVehicleConfigMock(), getByte(_, _))
        .WillRepeatedly(Return(common::ERR_SUCCESS));
    // load backup settings
    EXPECT_CALL(sequence.getAndroidInitMock(), property_get(_, _, _)).WillRepeatedly(Return(1));
    EXPECT_CALL(sequence.getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(1));

    sequence.setUpShutdownExpectation();
    sequence.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
