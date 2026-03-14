/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_NCD_Startup_Camera_System_REF_15271.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_SVC_NCD_Startup_Camera_System_REF_15271_TEST : public ::testing::Test {
};

TEST_F(HDCC_SVC_NCD_Startup_Camera_System_REF_15271_TEST, test)
{
    HDCC_SVC_NCD_Startup_Camera_System_REF_15271 startupCameraSystem;
    startupCameraSystem.setUpSequence();
    startupCameraSystem.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
