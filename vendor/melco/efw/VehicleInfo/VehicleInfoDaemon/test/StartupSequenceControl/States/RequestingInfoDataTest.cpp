/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestingInfoData.h"
#include "MockLdtControl.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using largedatatrans::RequestResult;

class RequestingInfoDataTest : public ::testing::Test {
protected:
    RequestingInfoDataTest()
        : mMockStarted{std::make_unique<NiceMock<MockStartupState>>()}
        , mStarted{mMockStarted.get()}
        , mMockWaitLdtRecovery{std::make_unique<NiceMock<MockStartupState>>()}
        , mWaitLdtRecovery{mMockWaitLdtRecovery.get()}
        , mRequestingInfoData{mMockStartupStateMachine, mMockStartupStatesFactory, mMockLdtControl}
    {
        ON_CALL(mMockLdtControl, cyclicDataReceiveRequest())
            .WillByDefault(Return(RequestResult::Succeeded));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Started))
            .WillByDefault(Return(ByMove(std::move(mMockStarted))));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::WaitLdtRecovery))
            .WillByDefault(Return(ByMove(std::move(mMockWaitLdtRecovery))));
    }

    ~RequestingInfoDataTest() override;

    std::unique_ptr<MockStartupState> mMockStarted;
    MockStartupState* const mStarted;
    std::unique_ptr<MockStartupState> mMockWaitLdtRecovery;
    MockStartupState* const mWaitLdtRecovery;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockLdtControl> mMockLdtControl;

    RequestingInfoData mRequestingInfoData;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RequestingInfoDataTest::~RequestingInfoDataTest() {}

TEST_F(RequestingInfoDataTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"RequestingInfoData"};
    EXPECT_THAT(mRequestingInfoData.getName(), Eq(expectedStateName));
}

TEST_F(RequestingInfoDataTest, must_request_current_Cyclic_Data_from_LDT_daemon_in_enter_method)
{
    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveRequest()).Times(1);
    mRequestingInfoData.enter();
}

TEST_F(RequestingInfoDataTest,
       state_must_be_set_to_Started_if_cyclicDataReceiveRequest_is_successful)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStarted)).Times(1);
    mRequestingInfoData.enter();
}

TEST_F(RequestingInfoDataTest,
       state_must_be_set_to_WaitLdtRecovery_in_enter_method_if_RequestResult_Failed)
{
    ON_CALL(mMockLdtControl, cyclicDataReceiveRequest())
        .WillByDefault(Return(RequestResult::Failed));
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mWaitLdtRecovery)).Times(1);
    mRequestingInfoData.enter();
}

TEST_F(RequestingInfoDataTest,
       state_must_be_set_to_WaitLdtRecovery_in_enter_method_if_RequestResult_Busy)
{
    ON_CALL(mMockLdtControl, cyclicDataReceiveRequest()).WillByDefault(Return(RequestResult::Busy));
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mWaitLdtRecovery)).Times(1);
    mRequestingInfoData.enter();
}

TEST_F(RequestingInfoDataTest, setState_must_be_the_last_method_to_call_in_enter_method)
{
    ::testing::Sequence s1, s2;

    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveRequest()).InSequence(s1);
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).InSequence(s1, s2);

    mRequestingInfoData.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
