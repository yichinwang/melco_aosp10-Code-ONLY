/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Frame.h>
#include <chrono>
#include <gtest/gtest.h>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

class FrameTaskTest : public ::testing::Test {
protected:
    std::unique_ptr<lib::IFrameTask> mFrameTask = std::make_unique<lib::FrameTask>();
};

typedef std::function<unsigned char*(unsigned char*, int)> UnpackFunction;

TEST_F(FrameTaskTest, setInBuffer)
{
    unsigned char buf[] = "google";
    uint32_t size = 6;
    mFrameTask->setInBuffer(buf, size);
}

TEST_F(FrameTaskTest, performUnpack_InitedBufAndSize)
{
    unsigned char buf[] = "google";
    uint32_t size = 6;

    mFrameTask->setInBuffer(buf, size);
    UnpackFunction unpackFunction = [&](unsigned char* buf, int size) {
        std::thread t([&]() {
            using std::chrono::operator""ms;
            std::this_thread::sleep_for(100ms);
            mFrameTask->getOutBuffer();
            mFrameTask->releaseOutBuffer();
        });
        t.detach();
        return buf;
    };

    mFrameTask->performUnpack(unpackFunction);
}

TEST_F(FrameTaskTest, getOutBuffer_Inited_RetrunValidBuffer)
{
    unsigned char buf[] = "google";
    uint32_t size = 6;

    mFrameTask->setInBuffer(buf, size);
    UnpackFunction unpackFunction = [&](unsigned char* buf, int size) {
        std::thread t([&]() {
            using std::chrono::operator""ms;
            std::this_thread::sleep_for(100ms);
            char* outBuf = (char*)mFrameTask->getOutBuffer();
            EXPECT_TRUE(strncmp((const char*)buf, (const char*)outBuf, size) == 0);
            mFrameTask->releaseOutBuffer();
        });
        t.detach();
        return buf;
    };

    mFrameTask->performUnpack(unpackFunction);
}

TEST_F(FrameTaskTest, setIndex)
{
    int index = 5;
    mFrameTask->setIndex(index);
    EXPECT_EQ(mFrameTask->getIndex(), index);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com