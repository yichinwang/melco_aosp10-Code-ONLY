/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_Deactivate_camera_icon_REF_16739.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_SVC_Deactivate_camera_icon_REF_16739_TEST : public ::testing::Test {
public:
    void TearDown() override { mDeactivateCameraIcon.stopSequence(); }

protected:
    HDCC_SVC_Deactivate_camera_icon_REF_16739 mDeactivateCameraIcon;
};

TEST_F(HDCC_SVC_Deactivate_camera_icon_REF_16739_TEST, test)
{
    mDeactivateCameraIcon.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
