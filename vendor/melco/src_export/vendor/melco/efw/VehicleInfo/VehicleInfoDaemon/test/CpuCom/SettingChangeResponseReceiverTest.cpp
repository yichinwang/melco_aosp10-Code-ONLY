/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingChangeResponseReceiver.h"
#include "CpuComCommands.h"
#include "MockISignalChangeResponseListener.h"
#include "SignalChangeResponseStatus.h"

#include <gtest/gtest.h>

#include <cstdint>
#include <memory>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;

class SettingChangeResponseReceiverTest : public testing::Test {
protected:
    MockISignalChangeResponseListener mMockListener;
    SettingChangeResponseReceiver mSettingChangeResponseReceiver;
};

TEST_F(SettingChangeResponseReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto settingChangeResponseReceiver{std::make_unique<SettingChangeResponseReceiver>()};
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * can be called when Setting Change is SUCCESS.
 */
TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseStatusSuccessCall)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 0, 2, 3};
    std::vector<int> outData;

    // Expectations
    EXPECT_CALL(mMockListener,
                onReceiveResponse(inData[0], SignalChangeResponseStatus::SUCCESS, outData))
        .Times(1);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * can be called when Setting Change is FAILURE.
 */
TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseStatusFailureCall)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 1, 2, 3};
    std::vector<int> outData = {0x203};

    // Expectations
    EXPECT_CALL(mMockListener,
                onReceiveResponse(inData[0], SignalChangeResponseStatus::FAILURE, outData))
        .Times(1);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when there is no listener.
 */
TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallEmptyListener)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    mSettingChangeResponseReceiver.unsubscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 1, 2, 3};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when wrong error information received.
 */
TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallWrongErrorInfo)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 2, 2, 3};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when wrong command received.
 */

TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallWrongCmd)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 1, 2, 3};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(STATE_DATA_RECEIVE_START_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when data size less than 2.
 */

TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallDataLess2)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when data size less than 4 while response status is FAILURE.
 */

TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallDataLess4)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 1, 2};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

/**
 * Verifies that the function onReceiveResponse() from the interface ISignalChangeResponseListener
 * cannot be called when one of SignalIDs does not have a pair.
 */

TEST_F(SettingChangeResponseReceiverTest, onReceiveResponseNoCallDataNoPair)
{
    // Arrangements
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 1, 2, 3, 4};

    // Expectations
    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    // Action
    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

TEST_F(SettingChangeResponseReceiverTest, subscribe_null_does_not_change_current_listener)
{
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    mSettingChangeResponseReceiver.subscribe(nullptr);

    std::vector<uint8_t> inData = {1, 1, 2, 3, 4};

    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

TEST_F(SettingChangeResponseReceiverTest, unsubscribe_null_does_not_change_current_listener)
{
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    mSettingChangeResponseReceiver.unsubscribe(nullptr);

    std::vector<uint8_t> inData = {1, 1, 2, 3, 4};

    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

TEST_F(SettingChangeResponseReceiverTest, wrong_command_is_rejected)
{
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {1, 0, 2, 3};

    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    mSettingChangeResponseReceiver.onReceiveCmd(CpuCommand{0x00, 0x00}, inData);
}

TEST_F(SettingChangeResponseReceiverTest, notify_success_with_min_data_size)
{
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {0, 0};
    std::vector<int> outData;

    EXPECT_CALL(mMockListener,
                onReceiveResponse(inData[0], SignalChangeResponseStatus::SUCCESS, outData))
        .Times(1);

    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

TEST_F(SettingChangeResponseReceiverTest, must_not_notify_failure_if_data_size_is_too_low)
{
    mSettingChangeResponseReceiver.subscribe(&mMockListener);
    std::vector<uint8_t> inData = {0, 1};

    EXPECT_CALL(mMockListener, onReceiveResponse(_, _, _)).Times(0);

    mSettingChangeResponseReceiver.onReceiveCmd(SETTING_CHANGE_RESPONSE, inData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
