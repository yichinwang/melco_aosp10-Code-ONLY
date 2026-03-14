/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Frame.h>
#include <cstring>
#include <gtest/gtest.h>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

class FrameTest : public ::testing::Test {
};

typedef std::function<unsigned char*(unsigned char*, int)> UnpackFunction;

TEST_F(FrameTest, IFrame_CheckConstructor)
{
    std::unique_ptr<lib::IFrame> frames = std::make_unique<lib::Frame>(0);
    EXPECT_EQ(frames->getFrameTaskByIndex(2), nullptr);
}

TEST_F(FrameTest, getFrameTaskByIndex_FramesIsEmpty_ReturnNullptr)
{
    lib::Frame frames(0);
    EXPECT_EQ(frames.getFrameTaskByIndex(5), nullptr);
}

TEST_F(FrameTest, getFrameTaskByIndex_FramesIsNotEmpty_ReturnValidBuffer)
{
    lib::Frame frames(4);
    EXPECT_NE(frames.getFrameTaskByIndex(0), nullptr);
}

TEST_F(FrameTest, getOutBuffer_FramesIsEmpty_ReturnNullptr)
{
    lib::Frame frames(0);
    EXPECT_EQ(frames.getOutBuffer(5), nullptr);
}

TEST_F(FrameTest, getOutBuffer_FramesIsNotEmpty_ReturnValidBuffer)
{
    const unsigned int index = 0;
    lib::Frame frames(5);
    lib::IFrameTask* pFrameTask = frames.getFrameTaskByIndex(index);
    EXPECT_NE(pFrameTask, nullptr);

    unsigned char tmpStr[] = "Hello";
    uint32_t size = 5;
    pFrameTask->setInBuffer(tmpStr, size);
    UnpackFunction unpackFunction = [&](unsigned char* buf, int size) {
        std::thread t([&]() {
            using std::chrono::operator""ms;
            std::this_thread::sleep_for(100ms);
            char* str = (char*)frames.getOutBuffer(index);
            // EXPECT_TRUE(std::strncmp((const char*)tmpStr, (const char*)str, size));
            frames.releaseOutBuffer(index);
        });
        t.detach();

        return buf;
    };

    pFrameTask->performUnpack(unpackFunction);
}

TEST_F(FrameTest, releaseOutBuffer_FramesIsEmpty)
{
    lib::Frame frames(0);
    frames.releaseOutBuffer(5);
}

TEST_F(FrameTest, releaseOutBuffer_FramesIsNotEmpty)
{
    lib::Frame frames(3);
    frames.releaseOutBuffer(1);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com