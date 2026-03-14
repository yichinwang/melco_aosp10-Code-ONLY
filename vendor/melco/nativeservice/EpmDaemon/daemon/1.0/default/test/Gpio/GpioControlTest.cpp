/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GpioControl.h"
#include "MockGpio.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Return;
using ::testing::Test;

/**
 * GpioControlTest - class to test GpioControl.
 */
class GpioControlTest : public Test {
public:
    GpioControlTest()
        : mGpioControl{mMockGpio}
    {
    }

protected:
    ~GpioControlTest();

    MockGpio mMockGpio;
    GpioControl mGpioControl;
};

GpioControlTest::~GpioControlTest() {}

TEST_F(GpioControlTest, mGpioLowSetLow)
{
    EXPECT_CALL(mMockGpio, get()).WillOnce(Return(GPIO_LOW));
    EXPECT_CALL(mMockGpio, set(_)).Times(0);
    mGpioControl.setLow();
}

TEST_F(GpioControlTest, mGpioLowSetHigh)
{
    EXPECT_CALL(mMockGpio, get()).WillOnce(Return(GPIO_LOW));
    EXPECT_CALL(mMockGpio, set(GPIO_HIGH)).Times(1);
    mGpioControl.setHigh();
}

TEST_F(GpioControlTest, mGpioHighSetLow)
{
    EXPECT_CALL(mMockGpio, get()).WillOnce(Return(GPIO_HIGH));
    EXPECT_CALL(mMockGpio, set(GPIO_LOW)).Times(1);
    mGpioControl.setLow();
}

TEST_F(GpioControlTest, mGpioHighSetHigh)
{
    EXPECT_CALL(mMockGpio, get()).WillOnce(Return(GPIO_HIGH));
    EXPECT_CALL(mMockGpio, set(_)).Times(0);
    mGpioControl.setHigh();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
