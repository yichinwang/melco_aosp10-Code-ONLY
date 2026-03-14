/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_NCD_Startup_Camera_System_REF_15270.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_NCD_Startup_Camera_System_REF_15270_TEST : public ::testing::Test {
protected:
    void TearDown() override { startupCameraSystem.stopSequence(); }

    HDCC_DRVC_NCD_Startup_Camera_System_REF_15270 startupCameraSystem;
};

TEST_F(HDCC_DRVC_NCD_Startup_Camera_System_REF_15270_TEST, test)
{
    startupCameraSystem.setUpIgnition(EIgnitionSR22::RUN);
    startupCameraSystem.addQCarcamSParamSuppressCall();

    startupCameraSystem.setUpSequence();
    startupCameraSystem.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
