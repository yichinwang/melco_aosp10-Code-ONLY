/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestEndScreen.h"

#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class RequestEndScreenTest : public ::testing::Test {
public:
    RequestEndScreenTest()
        : mRequestEndScreen{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender}
    {
    }
    ~RequestEndScreenTest() override;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;

    RequestEndScreen mRequestEndScreen;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RequestEndScreenTest::~RequestEndScreenTest() {}

TEST_F(RequestEndScreenTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "RequestEndScreen";
    EXPECT_THAT(mRequestEndScreen.getName(), StrEq(expectedStateName));
}

TEST_F(RequestEndScreenTest, must_call_endScreen_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, endScreen()).Times(1);
    mRequestEndScreen.onEnter();
}

TEST_F(RequestEndScreenTest, must_switch_to_WaitSuspend_state_in_onEnter_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitSuspend)).Times(1);
    mRequestEndScreen.onEnter();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
