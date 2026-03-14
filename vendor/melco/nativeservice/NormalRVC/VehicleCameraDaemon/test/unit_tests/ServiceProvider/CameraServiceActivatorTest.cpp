/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "ServiceProvider/CameraServiceActivator.h"

#include "AndroidPropertyManager/MockIActivationHolder.h"
#include "CameraSystem/MockICameraSystemHandler.h"
#include "Renderer/MockISurfaceManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::Return;
using ::testing::ReturnRef;

class CameraServiceActivatorTest : public ::testing::Test {
protected:
    MockIActivationHolder mActivationHolder;
    MockISurfaceManager mSurfaceManager;
    MockICameraSystemHandler mCameraSystemHandler;

    std::unique_ptr<ICameraServiceActivator> mCameraServiceActivator;

protected:
    CameraServiceActivatorTest()
        : mCameraServiceActivator{
              new CameraServiceActivator(mActivationHolder, mCameraSystemHandler, mSurfaceManager)}
    {
    }
};

TEST_F(CameraServiceActivatorTest, activateNonActive)
{
    EXPECT_CALL(mSurfaceManager, init()).WillOnce(::testing::Return(true));

    EXPECT_CALL(mActivationHolder, setActivate());
    EXPECT_CALL(mCameraSystemHandler, enableCameraRole());

    mCameraServiceActivator->activate();
}

TEST_F(CameraServiceActivatorTest, activateAlreadyActive)
{
    EXPECT_CALL(mSurfaceManager, init()).WillOnce(::testing::Return(true));

    EXPECT_CALL(mActivationHolder, setActivate());
    EXPECT_CALL(mCameraSystemHandler, enableCameraRole());

    mCameraServiceActivator->activate();
    mCameraServiceActivator->activate();
}

TEST_F(CameraServiceActivatorTest, managerInitFailed)
{
    EXPECT_CALL(mSurfaceManager, init()).WillOnce(::testing::Return(false));

    EXPECT_CALL(mActivationHolder, setActivate());
    EXPECT_CALL(mCameraSystemHandler, enableCameraRole());

    mCameraServiceActivator->activate();

    EXPECT_TRUE(mCameraServiceActivator->isActivated());
}

TEST_F(CameraServiceActivatorTest, deactivateNonActive)
{
    EXPECT_CALL(mSurfaceManager, init()).Times(0);

    EXPECT_CALL(mActivationHolder, setActivate()).Times(0);
    EXPECT_CALL(mCameraSystemHandler, enableCameraRole()).Times(0);

    mCameraServiceActivator->deactivate();
    ASSERT_FALSE(mCameraServiceActivator->isActivated());
}

TEST_F(CameraServiceActivatorTest, deactivateActive)
{
    EXPECT_CALL(mSurfaceManager, init()).WillOnce(::testing::Return(true));

    EXPECT_CALL(mActivationHolder, setActivate());
    EXPECT_CALL(mCameraSystemHandler, enableCameraRole());

    mCameraServiceActivator->activate();
    mCameraServiceActivator->deactivate();
    ASSERT_FALSE(mCameraServiceActivator->isActivated());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
