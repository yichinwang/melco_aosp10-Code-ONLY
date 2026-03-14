/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_Deactivate_camera_icon_by_speed_REF_16911.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_SVC_Deactivate_camera_icon_by_speed_REF_16911_TEST : public ::testing::Test {
    void TearDown() override { mDeactivateCameraIcon.stopSequence(); }

protected:
    HDCC_SVC_Deactivate_camera_icon_by_speed_REF_16911 mDeactivateCameraIcon;
};

TEST_F(HDCC_SVC_Deactivate_camera_icon_by_speed_REF_16911_TEST, test)
{
    mDeactivateCameraIcon.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
