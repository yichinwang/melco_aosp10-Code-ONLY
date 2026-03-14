/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StopDiagRead.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockReadDiagnosisInformationController.h"
#include "MockTimer.h"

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
using ::testing::ReturnRef;
using ::testing::Test;

static constexpr std::chrono::seconds RESPONSE_TIMEOUT{10};

class StopDiagReadTest : public Test {
public:
    StopDiagReadTest()
        : mStopDiagRead{mMockEpmdStateMachine, mMockReadDiagnosisInformationController, mMockTimer}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockTimer> mMockTimer;
    NiceMock<MockReadDiagnosisInformationController> mMockReadDiagnosisInformationController;
    StopDiagRead mStopDiagRead;
};

TEST_F(StopDiagReadTest, getName) { EXPECT_EQ(mStopDiagRead.getName(), "StopDiagRead"); }

TEST_F(StopDiagReadTest, onEnter)
{
    EXPECT_CALL(mMockTimer,
                start(std::chrono::duration_cast<std::chrono::milliseconds>(RESPONSE_TIMEOUT)))
        .Times(1);
    EXPECT_CALL(mMockReadDiagnosisInformationController, stop()).Times(1);

    mStopDiagRead.onEnter();
}

TEST_F(StopDiagReadTest, onFileClosed)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::OpenFwFile)).Times(1);
    EXPECT_CALL(mMockTimer, stop()).Times(1);

    mStopDiagRead.onFileClosed();
}

TEST_F(StopDiagReadTest, onStopDiagReadTimeout)
{
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckUpdateRequired)).Times(1);

    mStopDiagRead.onStopDiagReadTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
