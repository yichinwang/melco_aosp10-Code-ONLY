/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Renderer/SurfaceHMIController.h"
#include "Camera/SwitchController/MockITargetCameraProvider.h"
#include "Renderer/MockISurfaceHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::Return;

class SurfaceHMIControllerTest : public testing::Test {
protected:
    void SetUp() override
    {
        ASSERT_TRUE(mHMISurfaceHolder);
        ASSERT_TRUE(mTargetCameraProvider);
    }
    std::shared_ptr<MockISurfaceHolder> mHMISurfaceHolder{new MockISurfaceHolder};
    std::shared_ptr<MockITargetCameraProvider> mTargetCameraProvider{new MockITargetCameraProvider};
    SurfaceHMIController mSurfaceHMIController{mHMISurfaceHolder, mTargetCameraProvider};
};

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraActivated_showHMISurface)
{
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).WillOnce(Return(false));
    EXPECT_CALL(*mHMISurfaceHolder, showSurface()).WillOnce(Return(true));

    mSurfaceHMIController.onCameraActivated(true);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraActivated_HolderIsNull)
{
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).Times(0);
    EXPECT_CALL(*mHMISurfaceHolder, showSurface()).Times(0);
    mHMISurfaceHolder.reset();

    mSurfaceHMIController.onCameraActivated(true);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraActivated_SurfaceVisible)
{
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).WillOnce(Return(true));
    EXPECT_CALL(*mHMISurfaceHolder, showSurface()).Times(0);

    mSurfaceHMIController.onCameraActivated(true);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraDeactivated_hideHMISurface)
{
    EXPECT_CALL(*mTargetCameraProvider, isAllCamerasClosed()).WillOnce(Return(true));
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).WillOnce(Return(true));
    EXPECT_CALL(*mHMISurfaceHolder, hideSurface()).WillOnce(Return(true));

    mSurfaceHMIController.onCameraActivated(false);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraDeactivated_SurfaceIsnotVisible)
{
    EXPECT_CALL(*mTargetCameraProvider, isAllCamerasClosed()).WillOnce(Return(true));
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).WillOnce(Return(false));
    EXPECT_CALL(*mHMISurfaceHolder, hideSurface()).Times(0);

    mSurfaceHMIController.onCameraActivated(false);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraDeactivated_HolderIsNull)
{
    EXPECT_CALL(*mTargetCameraProvider, isAllCamerasClosed()).WillOnce(Return(true));
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).Times(0);
    EXPECT_CALL(*mHMISurfaceHolder, showSurface()).Times(0);
    mHMISurfaceHolder.reset();

    mSurfaceHMIController.onCameraActivated(false);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraDeactivated_keepHMISurface)
{
    EXPECT_CALL(*mTargetCameraProvider, isAllCamerasClosed()).WillOnce(Return(false));
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).Times(0);
    EXPECT_CALL(*mHMISurfaceHolder, hideSurface()).Times(0);

    mSurfaceHMIController.onCameraActivated(false);
}

TEST_F(SurfaceHMIControllerTest, onCameraEvent_ECameraDeactivated_TargetCameraProviderIsNull)
{
    EXPECT_CALL(*mTargetCameraProvider, isAllCamerasClosed()).Times(0);
    EXPECT_CALL(*mHMISurfaceHolder, isSurfaceVisible()).Times(0);
    EXPECT_CALL(*mHMISurfaceHolder, hideSurface()).Times(0);
    mTargetCameraProvider.reset();

    mSurfaceHMIController.onCameraActivated(false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
