/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InfoDataRequestDenied.h"
#include "MockICounter.h"
#include "MockISelfRebootRequester.h"
#include "MockITimerCtrl.h"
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

class InfoDataRequestDeniedTest : public ::testing::Test {
public:
    InfoDataRequestDeniedTest()
        : mMockStopped{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopped{mMockStopped.get()}
        , mMockInitiatingInfoDataReceive{std::make_unique<NiceMock<MockStartupState>>()}
        , mInitiatingInfoDataReceive{mMockInitiatingInfoDataReceive.get()}
        , mInfoDataRequestDenied{mMockStartupStateMachine, mMockStartupStatesFactory,
                                 mMockStartupTimerCtrl, mMockVehicleInfoRecoveryCounter,
                                 mMockISelfRebootRequester}

    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopped))
            .WillByDefault(Return(ByMove(std::move(mMockStopped))));

        ON_CALL(mMockStartupStatesFactory,
                makeStartupState(StartupStateId::InitiatingInfoDataReceive))
            .WillByDefault(Return(ByMove(std::move(mMockInitiatingInfoDataReceive))));
    }
    ~InfoDataRequestDeniedTest() override;

    std::unique_ptr<MockStartupState> mMockStopped;
    MockStartupState* const mStopped;
    std::unique_ptr<MockStartupState> mMockInitiatingInfoDataReceive;
    MockStartupState* const mInitiatingInfoDataReceive;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockICounter> mMockVehicleInfoRecoveryCounter;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    InfoDataRequestDenied mInfoDataRequestDenied;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
InfoDataRequestDeniedTest::~InfoDataRequestDeniedTest() {}

TEST_F(InfoDataRequestDeniedTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"InfoDataRequestDenied"};
    EXPECT_THAT(mInfoDataRequestDenied.getName(), Eq(expectedStateName));
}

TEST_F(InfoDataRequestDeniedTest, must_set_state_to_Stopped_in_onAppStop_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopped)).Times(1);
    mInfoDataRequestDenied.onAppStop();
}

TEST_F(InfoDataRequestDeniedTest, must_set_timer_in_enter_method_until_3_unsuccessful_requests)
{
    const int requests{2};
    ON_CALL(mMockVehicleInfoRecoveryCounter, getCount()).WillByDefault(Return(requests));
    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitBeforeRepeatInfoStateDataRequest))
        .Times(1);
    mInfoDataRequestDenied.enter();
}

TEST_F(InfoDataRequestDeniedTest, must_not_set_timer_in_enter_method_after_3_unsuccessful_requests)
{
    const int requests{3};
    ON_CALL(mMockVehicleInfoRecoveryCounter, getCount()).WillByDefault(Return(requests));
    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitBeforeRepeatInfoStateDataRequest))
        .Times(0);
    mInfoDataRequestDenied.enter();
}

TEST_F(InfoDataRequestDeniedTest,
       must_set_InitiatingInfoDataReceive_state_on_WaitBeforeRepeatInfoStateDataRequest_timeout)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mInitiatingInfoDataReceive)).Times(1);
    mInfoDataRequestDenied.onTimeout(TimerId::WaitBeforeRepeatInfoStateDataRequest);
}

TEST_F(InfoDataRequestDeniedTest,
       must_not_set_InitiatingInfoDataReceive_state_on_not_expected_timeout)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).Times(0);
    mInfoDataRequestDenied.onTimeout(TimerId::InvalidId);
}

TEST_F(InfoDataRequestDeniedTest, must_request_SelfReboot_after_3_unsuccessful_requests)
{
    const int requests{3};
    ON_CALL(mMockVehicleInfoRecoveryCounter, getCount()).WillByDefault(Return(requests));
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(1);
    mInfoDataRequestDenied.enter();
}

TEST_F(InfoDataRequestDeniedTest, must_not_request_SelfReboot_until_3_unsuccessful_requests)
{
    const int requests{2};
    ON_CALL(mMockVehicleInfoRecoveryCounter, getCount()).WillByDefault(Return(requests));
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(0);
    mInfoDataRequestDenied.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
