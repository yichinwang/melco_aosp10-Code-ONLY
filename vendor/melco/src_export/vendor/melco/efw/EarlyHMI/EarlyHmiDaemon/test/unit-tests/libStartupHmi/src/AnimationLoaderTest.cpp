/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <AnimationLoader.h>
#include <FactoryAnimationLoader.h>
#include <FrameUnpacker.h>
#include <MockIArchiveReaderImg.h>
#include <MockIFactoryAnimationLoader.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using com::mitsubishielectric::ahu::earlyhmi::lib::AnimationLoader;
using earlyhmi::lib::FactoryAnimationLoader;
using earlyhmi::lib::FrameUnpacker;

using ::testing::_;
using ::testing::Return;

const std::string ASSETS_ROOT = "/tmp/hmiassets";
const std::string pathData = "";

class AnimationLoaderTest : public ::testing::Test {
protected:
    MockArchiveReaderImgHolder mArchiveReader;
    MockIFactoryAnimationLoader mFactoryAnimationLoader;
};

TEST_F(AnimationLoaderTest, getTask_Inited)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(1));

    FactoryAnimationLoader factoryAnimationLoader;
    AnimationLoader animationLoader{pathData, factoryAnimationLoader};
    FrameUnpacker frameUnpacker(10, animationLoader, 0);
}

TEST_F(AnimationLoaderTest, getTask_animationLoaderStopped)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(0));

    FactoryAnimationLoader factoryAnimationLoader;
    AnimationLoader animationLoader{pathData, factoryAnimationLoader};
    animationLoader.stop();
    FrameUnpacker frameUnpacker(10, animationLoader, 0);
}

TEST_F(AnimationLoaderTest, stop_NotInited)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    animationLoader.stop();
}

TEST_F(AnimationLoaderTest, stop_Inited)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(0));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(0)).WillOnce(Return(tasks));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    animationLoader.stop();
}

TEST_F(AnimationLoaderTest, getHeight_NotInited)
{
    const uint32_t HEIGHT = 0;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getHeight(), HEIGHT);
}

TEST_F(AnimationLoaderTest, getHeight_Inited)
{
    const uint32_t HEIGHT = 748;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(HEIGHT));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(0));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(0)).WillOnce(Return(tasks));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getHeight(), HEIGHT);
}

TEST_F(AnimationLoaderTest, getWidth_NotInited)
{
    const uint32_t WIDTH = 0;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getWidth(), WIDTH);
}

TEST_F(AnimationLoaderTest, getWidth_Inited)
{
    const uint32_t WIDTH = 1280;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(WIDTH));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(0));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(0)).WillOnce(Return(tasks));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getWidth(), WIDTH);
}

TEST_F(AnimationLoaderTest, getFps_NotInited)
{
    const uint32_t Fps = 0;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getWidth(), Fps);
}

TEST_F(AnimationLoaderTest, getFps_Inited)
{
    const uint32_t Fps = 30;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(8)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(Fps));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(0));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(0)).WillOnce(Return(tasks));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getFps(), Fps);
}

TEST_F(AnimationLoaderTest, getNumOfFrames_NotInited)
{
    const uint32_t NUM = 0;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getNumOfFrames(), NUM);
}

TEST_F(AnimationLoaderTest, getNumOfFrames_Inited)
{
    const uint32_t NUM = 1;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return((uint8_t*)malloc(24)));
    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask[NUM];
    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, getFrameTaskByIndex(i)).WillOnce(Return(&mockFrameTask[i]));
        EXPECT_CALL(mockFrameTask[i], setInBuffer(_, _));
        EXPECT_CALL(mockFrameTask[i], setIndex(_));
    }

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    EXPECT_CALL(*tasks, getOutBuffer(0)).WillOnce(Return(nullptr));

    // call into stop()
    EXPECT_CALL(*tasks, releaseOutBuffer(0));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getNumOfFrames(), NUM);
}

TEST_F(AnimationLoaderTest, getIndexOfFrame_NotInited)
{
    const uint32_t Index = 0;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(Index, animationLoader.getIndexOfFrame());
}

TEST_F(AnimationLoaderTest, getIndexOfFrame_Inited)
{
    const uint32_t NUM = 2;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(4);
        memset(data, 0, 4);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask[NUM];
    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, getFrameTaskByIndex(i)).WillOnce(Return(&mockFrameTask[i]));
        EXPECT_CALL(mockFrameTask[i], setInBuffer(_, _));
        EXPECT_CALL(mockFrameTask[i], setIndex(_));
    }

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    EXPECT_CALL(*tasks, releaseOutBuffer(0));
    EXPECT_CALL(*tasks, releaseOutBuffer(1));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    animationLoader.releaseFrame();
    animationLoader.releaseFrame();

    EXPECT_EQ(NUM, animationLoader.getIndexOfFrame());
}

TEST_F(AnimationLoaderTest, isLastFrame_NotInited_ReturnFalse)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_FALSE(animationLoader.isLastFrame());
}

TEST_F(AnimationLoaderTest, isLastFrame_LastFrame)
{
    const uint32_t NUM = 2;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(4);
        memset(data, 0, 4);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask[NUM];
    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, getFrameTaskByIndex(i)).WillOnce(Return(&mockFrameTask[i]));
        EXPECT_CALL(mockFrameTask[i], setInBuffer(_, _));
        EXPECT_CALL(mockFrameTask[i], setIndex(_));
    }

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    EXPECT_CALL(*tasks, releaseOutBuffer(0));
    EXPECT_CALL(*tasks, releaseOutBuffer(1));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    animationLoader.releaseFrame();
    EXPECT_FALSE(animationLoader.isLastFrame());
    animationLoader.releaseFrame();
    EXPECT_TRUE(animationLoader.isLastFrame());
}

TEST_F(AnimationLoaderTest, getNextFrame_ImplIsEmpty_ReturnsNullptr)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    EXPECT_EQ(animationLoader.getNextFrame(), nullptr);
}

TEST_F(AnimationLoaderTest, getNextFrame_UnpackersIsEmpty_ReturnsNullptr)
{
    const uint32_t NUM = 1;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(4);
        memset(data, 0, 2);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask;
    EXPECT_CALL(*tasks, getFrameTaskByIndex(0)).WillOnce(Return(&mockFrameTask));
    EXPECT_CALL(mockFrameTask, setInBuffer(_, _));
    EXPECT_CALL(mockFrameTask, setIndex(_));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _)).WillOnce(Return(nullptr));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};

    EXPECT_EQ(animationLoader.getNextFrame(), nullptr);
}

TEST_F(AnimationLoaderTest, getNextFrame_IsLastFrameAndSomeThreads_ReturnsNullptr)
{
    const uint32_t NUM = 2;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(4);
        memset(data, 0, 4);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask[NUM];
    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, getFrameTaskByIndex(i)).WillOnce(Return(&mockFrameTask[i]));
        EXPECT_CALL(mockFrameTask[i], setInBuffer(_, _));
        EXPECT_CALL(mockFrameTask[i], setIndex(_));
    }

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    EXPECT_CALL(*tasks, releaseOutBuffer(0));
    EXPECT_CALL(*tasks, releaseOutBuffer(1));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    animationLoader.releaseFrame();
    animationLoader.releaseFrame();

    EXPECT_TRUE(animationLoader.isLastFrame());
    EXPECT_EQ(animationLoader.getNextFrame(), nullptr);
}

TEST_F(AnimationLoaderTest, getNextFrame_IsLastFrame_ReturnsNullptr)
{
    const uint32_t NUM = 4;
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(1024);
        memset(data, 0, 1024);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask[NUM];
    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, getFrameTaskByIndex(i)).WillOnce(Return(&mockFrameTask[i]));
        EXPECT_CALL(mockFrameTask[i], setInBuffer(_, _));
        EXPECT_CALL(mockFrameTask[i], setIndex(_));
    }

    for (uint32_t i = 0; i < NUM; ++i) {
        std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
        EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, i))
            .WillOnce(Return(frameUnpacker));
    }

    for (uint32_t i = 0; i < NUM; ++i) {
        EXPECT_CALL(*tasks, releaseOutBuffer(i));
    }

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};
    for (uint32_t i = 0; i < NUM; ++i) {
        animationLoader.releaseFrame();
    }

    EXPECT_TRUE(animationLoader.isLastFrame());
    EXPECT_EQ(animationLoader.getNextFrame(), nullptr);
}

TEST_F(AnimationLoaderTest, getNextFrame_GetOutBuffer_ReturnsOutBuffer)
{
    const uint32_t NUM = 1;
    EXPECT_CALL(*mArchiveReader, readFile(pathData)).WillOnce([](const std::string& path) {
        (void)path;
        uint8_t* data = (uint8_t*)malloc(4);
        memset(data, 0, 2);
        return data;
    });

    EXPECT_CALL(*mArchiveReader, getWidth()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getHeight()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getFps()).WillOnce(Return(0));
    EXPECT_CALL(*mArchiveReader, getNumFrames()).WillOnce(Return(NUM));

    std::shared_ptr<MockIFrame> tasks = std::make_shared<MockIFrame>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameTasks(NUM)).WillOnce(Return(tasks));

    MockIFrameTask mockFrameTask;
    EXPECT_CALL(*tasks, getFrameTaskByIndex(0)).WillOnce(Return(&mockFrameTask));
    EXPECT_CALL(mockFrameTask, setInBuffer(_, _));
    EXPECT_CALL(mockFrameTask, setIndex(_));

    std::shared_ptr<lib::IFrameUnpacker> frameUnpacker = std::make_shared<MockIFrameUnpacker>();
    EXPECT_CALL(mFactoryAnimationLoader, generateFrameUnpacker(_, _, _))
        .WillOnce(Return(frameUnpacker));

    std::string keyWorld("googletest");
    EXPECT_CALL(*tasks, getOutBuffer(0)).WillOnce(Return((unsigned char*)keyWorld.data()));

    EXPECT_CALL(*tasks, releaseOutBuffer(0));

    AnimationLoader animationLoader{pathData, mFactoryAnimationLoader};

    EXPECT_TRUE(keyWorld.compare(0, 5, (const char*)animationLoader.getNextFrame()));
    animationLoader.releaseFrame();
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
