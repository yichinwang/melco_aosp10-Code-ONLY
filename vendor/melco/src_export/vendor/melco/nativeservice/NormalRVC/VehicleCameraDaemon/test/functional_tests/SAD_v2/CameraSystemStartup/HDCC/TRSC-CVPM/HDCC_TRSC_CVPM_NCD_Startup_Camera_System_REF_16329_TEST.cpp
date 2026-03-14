/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_CVPM_NCD_Startup_Camera_System_REF_16329.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_CVPM_NCD_Startup_Camera_System_REF_16329_TEST : public ::testing::Test {
};

TEST_F(HDCC_TRSC_CVPM_NCD_Startup_Camera_System_REF_16329_TEST, test)
{
    HDCC_TRSC_CVPM_NCD_Startup_Camera_System_REF_16329 startupCameraSystem;
    startupCameraSystem.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
