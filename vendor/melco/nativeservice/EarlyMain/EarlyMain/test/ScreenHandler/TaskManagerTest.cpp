/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TaskManager.h"
#include "ITaskMock.h"
#include "Task.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class TaskManagerTest : public ::testing::Test {
public:
    TaskManagerTest()
        : mTaskManager(getPreparedTasks())
    {
    }

    ~TaskManagerTest()
    {
        testing::Mock::VerifyAndClearExpectations(mBlackScreenTaskMockPtr);
        testing::Mock::VerifyAndClearExpectations(mSplashTaskMockPtr);
        testing::Mock::VerifyAndClearExpectations(mSplashLastFrameTaskMockPtr);
        testing::Mock::VerifyAndClearExpectations(mAnimationTaskMockPtr);
    }

protected:
    std::unordered_map<ScreenHandlerState, std::unique_ptr<ITask>> getPreparedTasks()
    {
        std::unordered_map<ScreenHandlerState, std::unique_ptr<ITask>> testTasks;
        auto blackScreenTaskMock = std::make_unique<ITaskMock>();
        mBlackScreenTaskMockPtr = blackScreenTaskMock.get();
        testTasks.insert({DISPLAY_BLACK_SCREEN, std::move(blackScreenTaskMock)});
        auto splashTaskMock = std::make_unique<ITaskMock>();
        mSplashTaskMockPtr = splashTaskMock.get();
        testTasks.insert({DISPLAY_SPLASH, std::move(splashTaskMock)});
        auto splashLastFrameTaskMock = std::make_unique<ITaskMock>();
        mSplashLastFrameTaskMockPtr = splashLastFrameTaskMock.get();
        testTasks.insert({DISPLAY_SPLASH_LAST_FRAME, std::move(splashLastFrameTaskMock)});
        auto animationTaskMock = std::make_unique<ITaskMock>();
        mAnimationTaskMockPtr = animationTaskMock.get();
        testTasks.insert({DISPLAY_ANIMATION, std::move(animationTaskMock)});
        return testTasks;
    }

    TaskManager mTaskManager;
    ITaskMock* mBlackScreenTaskMockPtr;
    ITaskMock* mSplashTaskMockPtr;
    ITaskMock* mSplashLastFrameTaskMockPtr;
    ITaskMock* mAnimationTaskMockPtr;
};

TEST_F(TaskManagerTest, task_manager_bs_test)
{
    EXPECT_CALL(*mBlackScreenTaskMockPtr, stop()).Times(1);
    EXPECT_CALL(*mBlackScreenTaskMockPtr, start()).Times(1);
    mTaskManager.showBlackScreen();
}

TEST_F(TaskManagerTest, task_manager_splash_test)
{
    EXPECT_CALL(*mBlackScreenTaskMockPtr, stop()).Times(1);
    EXPECT_CALL(*mSplashTaskMockPtr, start()).Times(1);
    mTaskManager.showSplash();
}

TEST_F(TaskManagerTest, task_manager_splash_last_frame_test)
{
    EXPECT_CALL(*mBlackScreenTaskMockPtr, stop()).Times(1);
    EXPECT_CALL(*mSplashLastFrameTaskMockPtr, start()).Times(1);
    mTaskManager.showSplashLastFrame();
}

TEST_F(TaskManagerTest, task_manager_animation_test)
{
    EXPECT_CALL(*mBlackScreenTaskMockPtr, stop()).Times(1);
    EXPECT_CALL(*mAnimationTaskMockPtr, start()).Times(1);
    mTaskManager.showStartupAnimation();
}

TEST_F(TaskManagerTest, stopDiosplaying_test)
{
    EXPECT_CALL(*mBlackScreenTaskMockPtr, stop()).Times(1);
    mTaskManager.stopDisplaying();
}

TEST_F(TaskManagerTest, task_manager_dtor_test)
{
    std::unordered_map<ScreenHandlerState, std::unique_ptr<ITask>> testTasks;
    auto someTaskMock = std::make_unique<ITaskMock>();
    auto someTaskMockPtr = someTaskMock.get();
    testTasks.insert({DISPLAY_BLACK_SCREEN, std::move(someTaskMock)});
    EXPECT_CALL(*someTaskMockPtr, stop()).Times(1);
    TaskManager taskManager{std::move(testTasks)};
}

TEST_F(TaskManagerTest, trigger_all_destructors_test)
{
    std::make_unique<TaskManager>(getPreparedTasks());
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
