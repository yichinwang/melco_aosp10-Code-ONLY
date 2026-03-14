/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSuspend.h"

#include "MockIBootdStateMachine.h"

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

class WaitSuspendTest : public ::testing::Test {
public:
    WaitSuspendTest()
        : mWaitSuspend{mMockIBootdStateMachine}
    {
    }
    ~WaitSuspendTest() override;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;

    WaitSuspend mWaitSuspend;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitSuspendTest::~WaitSuspendTest() {}

TEST_F(WaitSuspendTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitSuspend";
    EXPECT_THAT(mWaitSuspend.getName(), StrEq(expectedStateName));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
