/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TerminationRequest.h"

#include "IEarlyCameraNotificationSenderMock.h"
#include "IEarlyMainStateMachineMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class TerminationRequestTest : public Test {
protected:
    TerminationRequestTest()
        : mTerminationRequest{mEarlyMainStateMachineMock, mEarlyCameraNotificationSenderMock}
    {
    }

    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IEarlyCameraNotificationSenderMock> mEarlyCameraNotificationSenderMock;

    TerminationRequest mTerminationRequest;
};

TEST_F(TerminationRequestTest, must_return_correct_state_name)
{
    const auto expectedName{"TerminationRequest"};

    EXPECT_EQ(mTerminationRequest.getName(), expectedName);
}

TEST_F(TerminationRequestTest, must_switch_to_EarlyMainFinished_in_onEnter_method)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::EarlyMainFinished));

    mTerminationRequest.onEnter();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
