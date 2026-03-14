/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_NCD_Startup_Camera_System_REF_14992.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_NCD_Startup_Camera_System_REF_14992_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_NCD_Startup_Camera_System_REF_14992 mStartupCameraSystem;
};

TEST_F(HDCC_ARVC_NCD_Startup_Camera_System_REF_14992_TEST, test)
{
    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();

    mStartupCameraSystem.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
