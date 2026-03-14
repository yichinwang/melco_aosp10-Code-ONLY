/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/IgnitionCameraActorAdapter.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "IgnStatusSubscription/MockIIgnChangeListener.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

class IgnitionCameraActorAdapterTest : public ::testing::Test {
protected:
    std::shared_ptr<MockICameraActor> mIgnActor = std::make_shared<MockICameraActor>();
    IgnitionCameraActorAdapter mIgnitionCameraActorAdapter{mIgnActor};
};
TEST_F(IgnitionCameraActorAdapterTest, onIgnStatusChanged_active)
{
    EXPECT_CALL(*mIgnActor, enable());
    mIgnitionCameraActorAdapter.onIgnStatusChanged(true);
}

TEST_F(IgnitionCameraActorAdapterTest, onIgnStatusChanged_not_active)
{
    EXPECT_CALL(*mIgnActor, disable());
    mIgnitionCameraActorAdapter.onIgnStatusChanged(false);
}

TEST_F(IgnitionCameraActorAdapterTest, onIgnStatusChanged_double_active)
{
    EXPECT_CALL(*mIgnActor, enable()).Times(1);
    mIgnitionCameraActorAdapter.onIgnStatusChanged(true);

    testing::Mock::VerifyAndClearExpectations(&mIgnActor);

    EXPECT_CALL(*mIgnActor, enable()).Times(1);
    mIgnitionCameraActorAdapter.onIgnStatusChanged(true);
}
