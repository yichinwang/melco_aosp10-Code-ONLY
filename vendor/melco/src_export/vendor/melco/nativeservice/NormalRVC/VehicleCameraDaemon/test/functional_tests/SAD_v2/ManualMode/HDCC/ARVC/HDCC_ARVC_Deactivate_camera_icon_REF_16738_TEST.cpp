/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Deactivate_camera_icon_REF_16738.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Deactivate_camera_icon_REF_16738_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_Deactivate_camera_icon_REF_16738 mDeactivateCameraIcon;
};

TEST_F(HDCC_ARVC_Deactivate_camera_icon_REF_16738_TEST, test)
{
    mDeactivateCameraIcon.setUpSequence();
    mDeactivateCameraIcon.startSequence();
    mDeactivateCameraIcon.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
