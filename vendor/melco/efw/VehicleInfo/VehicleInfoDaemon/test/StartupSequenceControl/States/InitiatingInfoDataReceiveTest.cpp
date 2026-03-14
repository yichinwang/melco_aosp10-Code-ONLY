/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitiatingInfoDataReceive.h"
#include "MockICounter.h"
#include "MockISelfRebootRequester.h"
#include "MockITimerCtrl.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "MockVehicleInfoRequest.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class InitiatingInfoDataReceiveTest : public ::testing::Test {
protected:
    InitiatingInfoDataReceiveTest()
        : mMockRequestingInfoData{std::make_unique<NiceMock<MockStartupState>>()}
        , mRequestingInfoData{mMockRequestingInfoData.get()}
        , mMockInfoDataRequestDenied{std::make_unique<NiceMock<MockStartupState>>()}
        , mInfoDataRequestDenied{mMockInfoDataRequestDenied.get()}
        , mMockStopped{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopped{mMockStopped.get()}
        , mInitiatingInfoDataReceive{mMockStartupStateMachine,        mMockStartupStatesFactory,
                                     mMockStartupTimerCtrl,           mMockVehicleInfoRequest,
                                     mMockVehicleInfoRecoveryCounter, mMockISelfRebootRequester}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::RequestingInfoData))
            .WillByDefault(Return(ByMove(std::move(mMockRequestingInfoData))));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::InfoDataRequestDenied))
            .WillByDefault(Return(ByMove(std::move(mMockInfoDataRequestDenied))));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopped))
            .WillByDefault(Return(ByMove(std::move(mMockStopped))));

        ON_CALL(mMockVehicleInfoRecoveryCounter, pre_increment())
            .WillByDefault(ReturnPointee(&mMockVehicleInfoRecoveryCounter));
    }
    ~InitiatingInfoDataReceiveTest() override;

    std::unique_ptr<MockStartupState> mMockRequestingInfoData;
    MockStartupState* const mRequestingInfoData;
    std::unique_ptr<MockStartupState> mMockInfoDataRequestDenied;
    MockStartupState* const mInfoDataRequestDenied;
    std::unique_ptr<MockStartupState> mMockStopped;
    MockStartupState* const mStopped;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;
    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockVehicleInfoRequest> mMockVehicleInfoRequest;
    NiceMock<MockICounter> mMockVehicleInfoRecoveryCounter;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    InitiatingInfoDataReceive mInitiatingInfoDataReceive;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
InitiatingInfoDataReceiveTest::~InitiatingInfoDataReceiveTest() {}

TEST_F(InitiatingInfoDataReceiveTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"InitiatingInfoDataReceive"};
    EXPECT_THAT(mInitiatingInfoDataReceive.getName(), Eq(expectedStateName));
}

TEST_F(InitiatingInfoDataReceiveTest,
       must_request_to_initiate_Info_State_Data_sending_from_CpuCom_in_enter_method)
{
    EXPECT_CALL(mMockVehicleInfoRequest, vehicleInfoStateDataRequest()).Times(1);
    mInitiatingInfoDataReceive.enter();
}

TEST_F(InitiatingInfoDataReceiveTest,
       state_must_be_set_to_RequestingInfoData_if_InfoDataReceive_is_allowed)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mRequestingInfoData)).Times(1);
    const bool requestApproved = true;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestApproved);
}

TEST_F(InitiatingInfoDataReceiveTest,
       state_must_be_set_to_InfoDataRequestDenied_if_InfoDataReceive_is_not_allowed)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mInfoDataRequestDenied)).Times(1);
    const bool requestNotApproved = false;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestNotApproved);
}

TEST_F(InitiatingInfoDataReceiveTest, must_set_state_to_Stopped_in_onAppStop_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopped)).Times(1);
    mInitiatingInfoDataReceive.onAppStop();
}

TEST_F(InitiatingInfoDataReceiveTest, must_increment_counter_if_response_result_is_fail)
{
    EXPECT_CALL(mMockVehicleInfoRecoveryCounter, pre_increment()).Times(1);
    const bool requestNotApproved = false;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestNotApproved);
}

TEST_F(InitiatingInfoDataReceiveTest, must_not_increment_counter_if_response_result_is_success)
{
    EXPECT_CALL(mMockVehicleInfoRecoveryCounter, pre_increment()).Times(0);
    const bool requestApproved = true;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestApproved);
}

TEST_F(InitiatingInfoDataReceiveTest, must_reset_counter_if_response_result_is_success)
{
    EXPECT_CALL(mMockVehicleInfoRecoveryCounter, resetCount()).Times(1);
    const bool requestApproved = true;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestApproved);
}

TEST_F(InitiatingInfoDataReceiveTest, must_not_reset_counter_if_response_result_is_fail)
{
    EXPECT_CALL(mMockVehicleInfoRecoveryCounter, resetCount()).Times(0);
    const bool requestNotApproved = false;
    mInitiatingInfoDataReceive.vehicleInfoStateDataResponse(requestNotApproved);
}

TEST_F(InitiatingInfoDataReceiveTest, call_vehicleInfoStateDataRequest_on_enter)
{
    EXPECT_CALL(mMockVehicleInfoRequest, vehicleInfoStateDataRequest()).Times(1);
    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitBeforeResendReceiveStartRequest))
        .Times(1);

    mInitiatingInfoDataReceive.enter();
}

TEST_F(InitiatingInfoDataReceiveTest, on_invalid_timer_timeout)
{
    EXPECT_CALL(mMockVehicleInfoRequest, vehicleInfoStateDataRequest()).Times(0);

    mInitiatingInfoDataReceive.onTimeout(TimerId::InvalidId);
}

TEST_F(InitiatingInfoDataReceiveTest, on_WaitBeforeResendReceiveStartRequest_timeout)
{
    EXPECT_CALL(mMockVehicleInfoRequest, vehicleInfoStateDataRequest()).Times(1);

    mInitiatingInfoDataReceive.onTimeout(TimerId::WaitBeforeResendReceiveStartRequest);
}

TEST_F(InitiatingInfoDataReceiveTest, request_self_reboot_if_counter_reaches_fail_threshold)
{
    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitBeforeResendReceiveStartRequest))
        .Times(4);
    EXPECT_CALL(mMockVehicleInfoRequest, vehicleInfoStateDataRequest()).Times(4);
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(1);

    mInitiatingInfoDataReceive.enter();
    mInitiatingInfoDataReceive.onTimeout(TimerId::WaitBeforeResendReceiveStartRequest);
    mInitiatingInfoDataReceive.onTimeout(TimerId::WaitBeforeResendReceiveStartRequest);
    mInitiatingInfoDataReceive.onTimeout(TimerId::WaitBeforeResendReceiveStartRequest);
    mInitiatingInfoDataReceive.onTimeout(TimerId::WaitBeforeResendReceiveStartRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
