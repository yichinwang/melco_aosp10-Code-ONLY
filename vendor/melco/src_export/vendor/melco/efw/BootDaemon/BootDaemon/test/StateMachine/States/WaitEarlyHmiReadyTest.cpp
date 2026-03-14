/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyHmiReady.h"

#include "MockIBootdStateMachine.h"
#include "MockIHwComposerSwitcher.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class WaitEarlyHmiReadyTest : public ::testing::Test {
public:
    WaitEarlyHmiReadyTest()
        : mWaitEarlyHmiReady{mMockIBootdStateMachine, mMockIHwComposerSwitcher}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitEarlyHmiReadyTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;

    WaitEarlyHmiReady mWaitEarlyHmiReady;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitEarlyHmiReadyTest::~WaitEarlyHmiReadyTest() {}

TEST_F(WaitEarlyHmiReadyTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitEarlyHmiReady";
    EXPECT_THAT(mWaitEarlyHmiReady.getName(), StrEq(expectedStateName));
}

TEST_F(WaitEarlyHmiReadyTest, must_switch_to_WaitLkStatusNotNone_state_in_earlyHmiReady_method)
{
    mBootdFsmContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitSurfaceFlinger)).Times(1);
    mWaitEarlyHmiReady.earlyHmiReady();
}

TEST_F(WaitEarlyHmiReadyTest, must_call_disableDisplaying_in_onExit_method)
{
    EXPECT_CALL(mMockIHwComposerSwitcher, disableDisplaying()).Times(1);
    mWaitEarlyHmiReady.onExit();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
