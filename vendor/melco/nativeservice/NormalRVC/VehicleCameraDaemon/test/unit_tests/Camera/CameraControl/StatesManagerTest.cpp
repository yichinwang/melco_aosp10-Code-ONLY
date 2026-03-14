/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/StatesManager.h"
#include "Camera/CameraControl/CameraState/MockICameraStateBase.h"
#include "Camera/CameraControl/MockICameraStateProvider.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

using ::testing::Return;

TEST(StatesManagerTest, obtainState_no_provider)
{
    std::unique_ptr<ICameraStateProvider> provider;

    ASSERT_FALSE(provider);

    StatesManager manager{ECameraTarget::MainCam, std::move(provider)};

    EXPECT_FALSE(manager.obtainState(CameraControllerState::INITIAL));
}

TEST(StatesManagerTest, obtainState_empty_state)
{
    auto requestedStateName{CameraControllerState::INITIAL};
    ICameraStateBasePtr emptyState;
    ASSERT_FALSE(emptyState);

    std::unique_ptr<MockICameraStateProvider> provider =
        std::make_unique<MockICameraStateProvider>();
    ASSERT_TRUE(provider);
    EXPECT_CALL(*provider, provideState(requestedStateName)).WillOnce(Return(emptyState));

    StatesManager manager{ECameraTarget::MainCam, std::move(provider)};

    EXPECT_FALSE(manager.obtainState(requestedStateName));
}

TEST(StatesManagerTest, obtainState_valid_state)
{
    auto requestedStateName{CameraControllerState::INITIAL};
    ICameraStateBasePtr validState = std::make_shared<MockICameraStateBase>();
    ASSERT_TRUE(validState);

    std::unique_ptr<MockICameraStateProvider> provider =
        std::make_unique<MockICameraStateProvider>();
    ASSERT_TRUE(provider);
    EXPECT_CALL(*provider, provideState(requestedStateName)).WillOnce(Return(validState));

    StatesManager manager{ECameraTarget::MainCam, std::move(provider)};

    auto requestedState1 = manager.obtainState(requestedStateName);
    EXPECT_TRUE(requestedState1);

    auto requestedState2 = manager.obtainState(requestedStateName);
    EXPECT_EQ(requestedState1, requestedState2);
}
