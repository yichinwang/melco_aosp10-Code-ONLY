/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EndpointPowerControl.h"
#include "MockGpioControl.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Test;

class EndpointPowerControlTest : public Test {
public:
    EndpointPowerControlTest()
        : mEndpointPowerControl{mMockLoopbackGpioControl, mMockHwResetGpioControl,
                                mMockVbusGpioControl}
    {
    }

    ~EndpointPowerControlTest() {}

protected:
    EndpointPowerControl mEndpointPowerControl;

    MockGpioControl mMockLoopbackGpioControl;
    MockGpioControl mMockHwResetGpioControl;
    MockGpioControl mMockVbusGpioControl;
};

TEST_F(EndpointPowerControlTest, enableEndpoint)
{
    EXPECT_CALL(mMockLoopbackGpioControl, setHigh()).Times(1);
    EXPECT_CALL(mMockHwResetGpioControl, setHigh()).Times(1);
    EXPECT_CALL(mMockVbusGpioControl, setHigh()).Times(1);
    mEndpointPowerControl.enableEndpoint();
}

TEST_F(EndpointPowerControlTest, disableEndpoint)
{
    EXPECT_CALL(mMockHwResetGpioControl, setLow()).Times(1);
    mEndpointPowerControl.disableEndpoint();
}

TEST_F(EndpointPowerControlTest, resetEndpoint)
{
    EXPECT_CALL(mMockHwResetGpioControl, setLow()).Times(1);
    EXPECT_CALL(mMockHwResetGpioControl, setHigh()).Times(1);
    mEndpointPowerControl.resetEndpoint();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
