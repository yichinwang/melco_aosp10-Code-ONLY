/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Disable_camera_icon_REF_16737.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_Disable_camera_icon_REF_16737_TEST : public ::testing::Test {
protected:
    void TearDown() override { mDeactivateCameraIcon.stopSequence(); }

    HDCC_DRVC_Disable_camera_icon_REF_16737 mDeactivateCameraIcon;
};

TEST_F(HDCC_DRVC_Disable_camera_icon_REF_16737_TEST, test)
{
    mDeactivateCameraIcon.setUpSequence();
    mDeactivateCameraIcon.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
