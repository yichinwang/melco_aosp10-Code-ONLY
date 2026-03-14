/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSuspend.h"

#include "IDisplayResourceReleaserMock.h"
#include "IEarlyMainStateMachineMock.h"
#include "IEventHandlerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class WaitSuspendTest : public Test {
protected:
    WaitSuspendTest()
        : mWaitSuspend{mEarlyMainStateMachineMock, mEventHandlerMock}
    {
    }

    StrictMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IDisplayResourceReleaserMock> mDisplayResourceReleaserMock;
    NiceMock<IEventHandlerMock> mEventHandlerMock;

    WaitSuspend mWaitSuspend;
};

TEST_F(WaitSuspendTest, must_return_correct_state_name)
{
    const auto expectedName{"WaitSuspend"};

    EXPECT_EQ(mWaitSuspend.getName(), expectedName);
}

TEST_F(WaitSuspendTest, must_call_stop_in_onEnter_method)
{
    EXPECT_CALL(mEventHandlerMock, stop());

    mWaitSuspend.onEnter();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
