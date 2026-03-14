/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponseListener.h"
#include "GetStatusResponse.h"

#include "Defs.h"
#include "EDeviceResetReason.h"
#include "MockEpmdInternalEventListener.h"
#include "MockIReadMetaInfoResponseListener.h"
#include "MockIReadMetaInfoSender.h"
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

class GetStatusResponseListenerTest : public Test {
protected:
    GetStatusResponseListenerTest()
        : mIReadMetaInfoResponseListenerMock{std::make_shared<
              NiceMock<IReadMetaInfoResponseListenerMock>>()}
        , mSystemLogSizeKeeperMock{std::make_shared<NiceMock<MockSystemLogSizeKeeper>>()}
        , mGetStatusResponseListener{mIReadMetaInfoSenderMock, mIReadMetaInfoResponseListenerMock,
                                     mResultNotifierMock, mEpmdInternalEventListenerMock,
                                     mSystemLogSizeKeeperMock}
    {
    }
    ~GetStatusResponseListenerTest();

    NiceMock<IReadMetaInfoSenderMock> mIReadMetaInfoSenderMock;
    std::shared_ptr<IReadMetaInfoResponseListener> mIReadMetaInfoResponseListenerMock;
    NiceMock<MockResultNotifier> mResultNotifierMock;
    NiceMock<MockEpmdInternalEventListener> mEpmdInternalEventListenerMock;
    std::shared_ptr<NiceMock<MockSystemLogSizeKeeper>> mSystemLogSizeKeeperMock;

    GetStatusResponseListener mGetStatusResponseListener;
};

GetStatusResponseListenerTest::~GetStatusResponseListenerTest() {}

TEST_F(GetStatusResponseListenerTest, onGetStatusResponseDefault)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{};

    EXPECT_CALL(
        mResultNotifierMock,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, true));
    EXPECT_CALL(mEpmdInternalEventListenerMock,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));

    mGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusResponsePathBootAndResReasonNotSoftware)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = BOOTLOADER_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::HARD_FAULT};

    EXPECT_CALL(
        mResultNotifierMock,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, true));
    EXPECT_CALL(mEpmdInternalEventListenerMock,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));

    mGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusResponsePathErrorAndResReasonSoftware)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = "abc",
                                     .deviceResetReason = EDeviceResetReason::SOFTWARE};

    EXPECT_CALL(
        mResultNotifierMock,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, true));
    EXPECT_CALL(mEpmdInternalEventListenerMock,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));

    mGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusResponseNoErrorUnderUpdate)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = BOOTLOADER_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::SOFTWARE};

    EXPECT_CALL(mResultNotifierMock,
                onCheckStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE, true));
    EXPECT_CALL(mEpmdInternalEventListenerMock,
                onStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE));

    mGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusResponseNoErrorNormalOperation)
{
    constexpr uint16_t sequenceId{123};
    const GetStatusResponse response{.activeExcecutable = FW_FILE_PATH,
                                     .deviceResetReason = EDeviceResetReason::POWER_UP};

    EXPECT_CALL(mResultNotifierMock,
                onCheckStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION, true));
    EXPECT_CALL(mEpmdInternalEventListenerMock,
                onStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION));

    mGetStatusResponseListener.onGetStatusResponse(sequenceId, response);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusTimeout)
{
    constexpr uint16_t sequenceId{123};

    EXPECT_CALL(mIReadMetaInfoSenderMock, requestMetaInfo(mIReadMetaInfoResponseListenerMock));
    EXPECT_CALL(*mSystemLogSizeKeeperMock, updateCurrentLogFileSize(0)).Times(1);

    mGetStatusResponseListener.onGetStatusTimeout(sequenceId);
}

TEST_F(GetStatusResponseListenerTest, onGetStatusError)
{
    constexpr uint16_t sequenceId{123};
    constexpr EErrorCode errorCode{EErrorCode::PARSE_ERROR};

    EXPECT_CALL(mIReadMetaInfoSenderMock, requestMetaInfo(mIReadMetaInfoResponseListenerMock));
    EXPECT_CALL(*mSystemLogSizeKeeperMock, updateCurrentLogFileSize(0)).Times(1);

    mGetStatusResponseListener.onGetStatusError(sequenceId, errorCode);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
