/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameAllocator.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class FrameTest : public Test {
public:
    FrameTest()
        : mFrame{mFrameAllocator.allocate(500, 12)}
    {
    }

protected:
    FrameAllocator mFrameAllocator;
    std::unique_ptr<IFrame> mFrame;
};

TEST_F(FrameTest, must_return_valid_const_data)
{
    const IFrame& frame = *mFrame;
    const uint8_t* data = frame.getData();
    EXPECT_TRUE(data != nullptr);
}
