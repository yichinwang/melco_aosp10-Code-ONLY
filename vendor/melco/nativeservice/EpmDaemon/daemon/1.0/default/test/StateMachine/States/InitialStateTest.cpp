/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"

#include "MockEndpointFileService.h"
#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h"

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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class InitialStateTest : public Test {
public:
    InitialStateTest()
        : mInitialState{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    InitialState mInitialState;
};

TEST_F(InitialStateTest, getName) { EXPECT_EQ(mInitialState.getName(), "InitialState"); }

TEST_F(InitialStateTest, onStartupResult_result_true)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation));

    mInitialState.onStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION);
}

TEST_F(InitialStateTest, onStartupResult_result_false)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mInitialState.onStartupResult(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
