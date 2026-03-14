/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResultNotifier.h"

#include <com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/IEpmdCallback.h>

#include <utils/StrongPointer.h>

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
using ::testing::Test;

/**
 * ResultNotifierTest - class to test ResultNotifier.
 */
class ResultNotifierTest : public Test {
public:
    template <class T>
    using sp = android::sp<T>;

protected:
    ResultNotifierTest()
        : mCallbackMock{new NiceMock<MockIEpmdCallback>{}}
    {
    }
    virtual ~ResultNotifierTest() override;

    android::sp<NiceMock<MockIEpmdCallback>> mCallbackMock;
    ResultNotifier mResultNotifier;
};

ResultNotifierTest::~ResultNotifierTest() {}

TEST_F(ResultNotifierTest, OnCheckStartupResultCallbackIsNull)
{
    const ECheckStartupResult result{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION};
    EXPECT_CALL(*mCallbackMock, onCheckStartupResult(_, _)).Times(0);

    mResultNotifier.onCheckStartupResult(result, true);
}

TEST_F(ResultNotifierTest, OnCheckStartupResult)
{
    const ECheckStartupResult result{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION};
    EXPECT_CALL(*mCallbackMock, onCheckStartupResult(result, true)).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onCheckStartupResult(result, true);
}

TEST_F(ResultNotifierTest, OnStartAudioStreamResultCallbackIsNull)
{
    EXPECT_CALL(*mCallbackMock, onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR))
        .Times(0);

    mResultNotifier.onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR);
}

TEST_F(ResultNotifierTest, OnStartAudioStreamResult)
{
    EXPECT_CALL(*mCallbackMock, onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR))
        .Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR);
}

TEST_F(ResultNotifierTest, OnStopAudioStreamResultCallbackIsNull)
{
    EXPECT_CALL(*mCallbackMock, onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR)).Times(0);

    mResultNotifier.onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR);
}

TEST_F(ResultNotifierTest, OnStopAudioStreamResult)
{
    EXPECT_CALL(*mCallbackMock, onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR)).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR);
}

TEST_F(ResultNotifierTest, OnUpdateResultCallbackIsNull)
{
    EXPECT_CALL(*mCallbackMock, onUpdateResult(_)).Times(0);

    mResultNotifier.onUpdateResult(EUpdateResult::NO_ERROR);
}

TEST_F(ResultNotifierTest, OnUpdateResult)
{
    constexpr auto updateResult = EUpdateResult::NO_ERROR;

    EXPECT_CALL(*mCallbackMock, onUpdateResult(updateResult)).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onUpdateResult(updateResult);
}

TEST_F(ResultNotifierTest, OnVersionRequestResultCallbackIsNull)
{
    FwVersion fwVersion;

    EXPECT_CALL(*mCallbackMock, onVersionRequestResult(fwVersion)).Times(0);

    mResultNotifier.onVersionRequestResult(fwVersion);
}

TEST_F(ResultNotifierTest, OnVersionRequestResult)
{
    FwVersion fwVersion;

    EXPECT_CALL(*mCallbackMock, onVersionRequestResult(fwVersion)).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onVersionRequestResult(fwVersion);
}

TEST_F(ResultNotifierTest, onLinkStatusChanged)
{
    bool linkStatus = true;
    EXPECT_CALL(*mCallbackMock, onLinkStatusChanged(linkStatus)).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onLinkStatusChanged(linkStatus);
}

TEST_F(ResultNotifierTest, onLinkStatusChangedCallbackIsNull)
{
    bool linkStatus = true;
    EXPECT_CALL(*mCallbackMock, onLinkStatusChanged(linkStatus)).Times(0);

    mResultNotifier.setCallback(nullptr);
    mResultNotifier.onLinkStatusChanged(linkStatus);
}

TEST_F(ResultNotifierTest, onHwResetRequested)
{
    EXPECT_CALL(*mCallbackMock, onHwResetRequested()).Times(1);

    mResultNotifier.setCallback(mCallbackMock);
    mResultNotifier.onHwResetRequested();
}

TEST_F(ResultNotifierTest, onHwResetRequestedCallbackIsNull)
{
    EXPECT_CALL(*mCallbackMock, onHwResetRequested()).Times(0);

    mResultNotifier.setCallback(nullptr);
    mResultNotifier.onHwResetRequested();
}

TEST_F(ResultNotifierTest, SetCallbackIsNull) { mResultNotifier.setCallback(nullptr); }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
