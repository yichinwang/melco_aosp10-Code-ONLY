/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeepAliveGetStatusResponseListener.h"
#include "GetStatusResponse.h"

#include "Defs.h"
#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "ELinkState.h"
#include "MockEndpointPowerControl.h"
#include "MockGetStateRequestSender.h"
#include "MockGetStateResponseListener.h"
#include "MockHealthCheckKeepAliveControl.h"
#include "MockLinkStateChangeListener.h"
#include "MockResultNotifier.h"
#include "MockSystemLogSizeKeeper.h"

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
using ::testing::Test;

class KeepAliveGetStatusResponseListenerTest : public Test {
protected:
    KeepAliveGetStatusResponseListenerTest()
        : mMockGetStateResponseListener{std::make_shared<NiceMock<MockGetStateResponseListener>>()}
        , mKeepAliveGetStatusResponseListener{
              mMockGetStateResponseListener,    mMockGetStateRequestSender,
              mMockHealthCheckKeepAliveControl, mMockEndpointPowerControl,
              mMockLinkStateChangeListener,     mMockSystemLogSizeKeeper}
    {
    }
    ~KeepAliveGetStatusResponseListenerTest();

    std::shared_ptr<IGetStateResponseListener> mMockGetStateResponseListener;
    NiceMock<MockGetStateRequestSender> mMockGetStateRequestSender;
    NiceMock<MockHealthCheckKeepAliveControl> mMockHealthCheckKeepAliveControl;
    NiceMock<MockEndpointPowerControl> mMockEndpointPowerControl;
    NiceMock<MockLinkStateChangeListener> mMockLinkStateChangeListener;
    NiceMock<MockSystemLogSizeKeeper> mMockSystemLogSizeKeeper;

    KeepAliveGetStatusResponseListener mKeepAliveGetStatusResponseListener;
};

KeepAliveGetStatusResponseListenerTest::~KeepAliveGetStatusResponseListenerTest() {}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusResponseBlank)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{};

    EXPECT_CALL(mMockGetStateRequestSender, sendGetStateRequest(_)).Times(0);
    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(_)).Times(0);

    mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusResponseNoErrorNormalOperation)
{
    constexpr uint16_t sequenceId{123};
    constexpr uint32_t logFileSize{1000};

    const GetStatusResponse response{.activeExcecutable = FW_FILE_PATH,
                                     .curSizeOfSystemLog = logFileSize};

    EXPECT_CALL(mMockGetStateRequestSender, sendGetStateRequest(mMockGetStateResponseListener));
    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(logFileSize));

    mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusResponseNoErrorUnderUpdate)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = BOOTLOADER_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::SOFTWARE};

    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(ELinkState::LINK_DOWN));

    mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusTimeoutOnce)
{
    constexpr uint16_t sequenceId{123};

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(0);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(0);
    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(1);

    mKeepAliveGetStatusResponseListener.onGetStatusTimeout(sequenceId);
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusTimeoutCycle)
{
    constexpr uint16_t sequenceId{123};
    constexpr int TIMEOUT_VALUE{30};

    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(TIMEOUT_VALUE);
    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(1);

    for (int i = 0; i < TIMEOUT_VALUE; i++) {
        mKeepAliveGetStatusResponseListener.onGetStatusTimeout(sequenceId);
    }
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusErrorOnce)
{
    constexpr uint16_t sequenceId{123};
    constexpr EErrorCode errorCode{EErrorCode::PARSE_ERROR};

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(0);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(0);
    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(1);

    mKeepAliveGetStatusResponseListener.onGetStatusError(sequenceId, errorCode);
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusErrorCycle)
{
    constexpr uint16_t sequenceId{123};
    constexpr EErrorCode errorCode{EErrorCode::PARSE_ERROR};
    constexpr int TIMEOUT_VALUE{30};

    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(TIMEOUT_VALUE);
    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(1);

    for (int i = 0; i < TIMEOUT_VALUE; i++) {
        mKeepAliveGetStatusResponseListener.onGetStatusError(sequenceId, errorCode);
    }
}

TEST_F(KeepAliveGetStatusResponseListenerTest, onGetStatusResponseBootloaderResetReasonNotSW_once)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = BOOTLOADER_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::POWER_UP};

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(0);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(0);
    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(1);

    mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(KeepAliveGetStatusResponseListenerTest,
       onGetStatusResponseBootloaderResetReasonNotSW_repeated)
{
    constexpr uint16_t sequenceId{123};
    constexpr int TIMEOUT_VALUE{30};
    const GetStatusResponse response{.activeExcecutable = BOOTLOADER_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::POWER_UP};

    EXPECT_CALL(mMockSystemLogSizeKeeper, updateCurrentLogFileSize(0)).Times(TIMEOUT_VALUE);
    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);
    EXPECT_CALL(mMockHealthCheckKeepAliveControl, stopHealthCheck()).Times(1);

    for (int i = 0; i < TIMEOUT_VALUE; i++) {
        mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
    }
}

TEST_F(KeepAliveGetStatusResponseListenerTest,
       onGetStatusResponseBadDeviceResetReasonCheckCallbackNotCalled)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = "INVALID",
                                     .deviceResetReason = EDeviceResetReason::POWER_UP};

    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(_)).Times(0);

    mKeepAliveGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
