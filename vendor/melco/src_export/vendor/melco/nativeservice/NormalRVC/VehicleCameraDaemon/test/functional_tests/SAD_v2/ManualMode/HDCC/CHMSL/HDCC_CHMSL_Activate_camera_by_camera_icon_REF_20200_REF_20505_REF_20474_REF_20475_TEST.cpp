/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_CHMSL_Activate_camera_by_camera_icon_REF_20200_REF_20505.h"

#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_CHMSL_Activate_camera_by_camera_icon_REF_20200_REF_20505_REF_20474_REF_20475_TEST
    : public ::testing::Test {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mActivateInManualMode.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mActivateInManualMode.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mActivateInManualMode.getAndroidInitMock(), property_set(_, _))
            .WillRepeatedly(Return(1));
    }

    void TearDown() override { mActivateInManualMode.stopSequence(); }

    HDCC_CHMSL_Activate_camera_by_camera_icon_REF_20200_REF_20505 mActivateInManualMode;
};

TEST_F(HDCC_CHMSL_Activate_camera_by_camera_icon_REF_20200_REF_20505_REF_20474_REF_20475_TEST, test)
{
    mActivateInManualMode.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
