/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Frame.h>
#include <FrameUnpacker.h>
#include <gtest/gtest.h>

#include <MockIFrame.h>
#include <MockIFrameTaskSource.h>

#include "zlib.h"
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::testing::_;
using ::testing::Return;

class FrameUnpackerTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIFrameTaskSource> mAnimationLoader =
        std::make_shared<MockIFrameTaskSource>();

    std::shared_ptr<MockIFrameTask> mFrameTask = std::make_shared<MockIFrameTask>();
};

TEST_F(FrameUnpackerTest, constructor1)
{
    EXPECT_CALL(*mAnimationLoader, getTask())
        .WillOnce(Return(mFrameTask.get()))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(*mFrameTask, performUnpack(_));
    lib::FrameUnpacker frameUnpacker(10, *mAnimationLoader, 0);
}

TEST_F(FrameUnpackerTest, decodeDeflate_OneFrame)
{
    inflateClearAll();

    lib::FrameTask frameTask;
    int index = 0;
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};
    frameTask.setInBuffer(buffer, sizeBuf);
    frameTask.setIndex(index);

    // without threads because we do once cycle
    EXPECT_CALL(*mAnimationLoader, getTask())
        .WillOnce(Return(&frameTask))
        .WillOnce(Return(nullptr));
    {
        lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, index);

        frameTask.getOutBuffer();
        frameTask.releaseOutBuffer();
    }

    EXPECT_EQ(getNumInflateEndResult(), 1);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 0);
    EXPECT_EQ(getNumInflateResult(), 1);
}

TEST_F(FrameUnpackerTest, decodeDeflate_TwoFrame)
{
    inflateClearAll();

    const size_t count = 2;
    lib::FrameTask frameTask[count];
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};

    for (auto& it : frameTask) {
        it.setInBuffer(buffer, sizeBuf);
        it.setIndex(count);
    }

    std::thread t([&]() {
        EXPECT_CALL(*mAnimationLoader, getTask())
            .WillOnce(Return(&frameTask[0]))
            .WillOnce(Return(&frameTask[1]))
            .WillOnce(Return(nullptr));
        lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, count);
    });

    using std::chrono_literals::operator""ms;
    for (auto& it : frameTask) {
        std::this_thread::sleep_for(500ms);
        it.getOutBuffer();
        it.releaseOutBuffer();
    }

    t.join();

    EXPECT_EQ(getNumInflateEndResult(), 1);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 1);
    EXPECT_EQ(getNumInflateResult(), 2);
}

TEST_F(FrameUnpackerTest, decodeDeflate_inflateInit_ReturnError)
{
    inflateClearAll();
    setInflateInitResult(-1);
    lib::FrameTask frameTask;

    int index = 0;
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};
    frameTask.setInBuffer(buffer, sizeBuf);
    frameTask.setIndex(index);

    // without threads because we do once cicle
    EXPECT_CALL(*mAnimationLoader, getTask())
        .WillOnce(Return(&frameTask))
        .WillOnce(Return(nullptr));
    lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, index);

    frameTask.getOutBuffer();
    frameTask.releaseOutBuffer();

    EXPECT_EQ(getNumInflateEndResult(), 0);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 0);
    EXPECT_EQ(getNumInflateResult(), 0);
}

TEST_F(FrameUnpackerTest, decodeDeflate_inflateReset2_ReturnError)
{
    inflateClearAll();
    setInflateReset2Result(-1);

    const size_t count = 2;
    lib::FrameTask frameTask[count];
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};

    for (auto& it : frameTask) {
        it.setInBuffer(buffer, sizeBuf);
        it.setIndex(count);
    }

    std::thread t([&]() {
        EXPECT_CALL(*mAnimationLoader, getTask())
            .WillOnce(Return(&frameTask[0]))
            .WillOnce(Return(&frameTask[1]))
            .WillOnce(Return(nullptr));
        lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, count);
    });

    using std::chrono_literals::operator""ms;
    for (auto& it : frameTask) {
        std::this_thread::sleep_for(500ms);
        it.getOutBuffer();
        it.releaseOutBuffer();
    }

    t.join();

    EXPECT_EQ(getNumInflateEndResult(), 1);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 1);
    EXPECT_EQ(getNumInflateResult(), 1);
}

TEST_F(FrameUnpackerTest, decodeDeflate_inflate_ReturnError)
{
    inflateClearAll();
    setInflateResult(-1);
    lib::FrameTask frameTask;

    int index = 0;
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};
    frameTask.setInBuffer(buffer, sizeBuf);
    frameTask.setIndex(index);

    // without threads because we do once cicle
    EXPECT_CALL(*mAnimationLoader, getTask())
        .WillOnce(Return(&frameTask))
        .WillOnce(Return(nullptr));
    {
        lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, index);

        frameTask.getOutBuffer();
        frameTask.releaseOutBuffer();
    }

    EXPECT_EQ(getNumInflateEndResult(), 1);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 0);
    EXPECT_EQ(getNumInflateResult(), 1);
}

TEST_F(FrameUnpackerTest, decodeDeflate_inflateEnd_ReturnError)
{
    inflateClearAll();
    setInflateEndResult(-1);
    lib::FrameTask frameTask;

    int index = 0;
    const size_t sizeBuf = 1024;
    unsigned char buffer[1024] = {0};
    frameTask.setInBuffer(buffer, sizeBuf);
    frameTask.setIndex(index);

    // without threads because we do once cicle
    EXPECT_CALL(*mAnimationLoader, getTask())
        .WillOnce(Return(&frameTask))
        .WillOnce(Return(nullptr));
    {
        lib::FrameUnpacker frameUnpacker(sizeBuf, *mAnimationLoader, index);

        frameTask.getOutBuffer();
        frameTask.releaseOutBuffer();
    }

    EXPECT_EQ(getNumInflateEndResult(), 1);
    EXPECT_EQ(getNumInflateInitResult(), 1);
    EXPECT_EQ(getNumInflateReset2Result(), 0);
    EXPECT_EQ(getNumInflateResult(), 1);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
