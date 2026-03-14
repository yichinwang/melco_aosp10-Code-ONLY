/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <BootAnimation.h>
#include <MockDrawDestination.h>
#include <MockIFrameTaskSource.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::testing::Return;

class BootAnimationBaseTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIFrameTaskSource> mAnimationLoader =
        std::make_shared<MockIFrameTaskSource>();
    std::shared_ptr<lib::IFrameTaskSource> mIFrameTaskSource{mAnimationLoader};

    std::shared_ptr<MockDrawDestination> mMockDrawDestination =
        std::make_shared<MockDrawDestination>();
    std::shared_ptr<lib::DrawDestination> mDrawDestination{mMockDrawDestination};
};

TEST_F(BootAnimationBaseTest, constructor_AnimationCounter1)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(11));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
}

TEST_F(BootAnimationBaseTest, constructor_AnimationCounter2)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(12));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(1));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
}

TEST_F(BootAnimationBaseTest, setDrawDestination)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->setDrawDestination(nullptr);
}

TEST_F(BootAnimationBaseTest, activate)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->activate();
}

TEST_F(BootAnimationBaseTest, deactivate)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, stop());

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->deactivate();
}

TEST_F(BootAnimationBaseTest, draw_DurationIsEmpty)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->draw();
}

TEST_F(BootAnimationBaseTest, draw_isLastScreen)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, isLastFrame()).WillOnce(Return(true));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->draw();
}

TEST_F(BootAnimationBaseTest, draw_DrawDestinationIsNull)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, isLastFrame()).WillOnce(Return(false));
    EXPECT_CALL(*mAnimationLoader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getNextFrame()).WillOnce(Return(nullptr));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->setDrawDestination(nullptr);

    bootAnimationBase->draw();
}

TEST_F(BootAnimationBaseTest, draw)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(1));
    EXPECT_CALL(*mAnimationLoader, isLastFrame()).WillOnce(Return(false));
    EXPECT_CALL(*mAnimationLoader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getNextFrame()).WillOnce(Return(nullptr));

    EXPECT_CALL(*mMockDrawDestination, flush());

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->setDrawDestination(mDrawDestination);

    bootAnimationBase->draw();
}

TEST_F(BootAnimationBaseTest, waitForDraw_NotLastFrame)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, isLastFrame()).WillOnce(Return(false));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->waitForDraw();
}

TEST_F(BootAnimationBaseTest, waitForDraw_IsLastFrame)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, isLastFrame()).WillOnce(Return(true));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->waitForDraw();
}

TEST_F(BootAnimationBaseTest, registerAnimationFinListener)
{
    EXPECT_CALL(*mAnimationLoader, getNumOfFrames()).WillOnce(Return(0));
    EXPECT_CALL(*mAnimationLoader, getFps()).WillOnce(Return(0));

    std::unique_ptr<lib::BootAnimationBase> bootAnimationBase =
        std::make_unique<lib::BootAnimation>(mIFrameTaskSource);
    bootAnimationBase->registerAnimationFinListener(nullptr);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
