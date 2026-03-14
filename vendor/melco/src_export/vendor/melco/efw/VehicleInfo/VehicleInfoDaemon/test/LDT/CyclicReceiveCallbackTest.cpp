/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicReceiveCallback.h"
#include "MockICyclicDataReceiver.h"
#include "MockILdtConfigProvider.h"
#include "MockILdtEventListener.h"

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
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;

using largedatatrans::CyclicReceiveCallbackStatus;

class CyclicReceiveCallbackTest : public ::testing::Test {
protected:
    CyclicReceiveCallbackTest()
    {
        ON_CALL(mMockILdtConfigProvider, getCyclicDataSize())
            .WillByDefault(Return(testData.size()));
        mCyclicReceiveCallback.reset(new CyclicReceiveCallback(mMockILdtConfigProvider));
    }
    ~CyclicReceiveCallbackTest() override;

    const std::vector<uint8_t> testData{0, 1, 2, 3, 4};

    NiceMock<MockICyclicDataReceiver> mMockICyclicDataReceiver;
    NiceMock<MockILdtConfigProvider> mMockILdtConfigProvider;
    NiceMock<MockILdtEventListener> mMockILdtEventListener;

    std::unique_ptr<CyclicReceiveCallback> mCyclicReceiveCallback;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CyclicReceiveCallbackTest::~CyclicReceiveCallbackTest() {}

/**
 * This test check that received data transmit to
 * Cyclic data handler unit. Also this test is check subscription
 *
 * Path:
 *  1) register not null callback
 *  2) call operator()
 *  3) CyclicReceiveCallbackStatus == Succeeded ==> transmit data to ICyclicDataReceiver
 */
TEST_F(CyclicReceiveCallbackTest, receiveDataWithSucceededStatus)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(testData)).Times(1);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Succeeded);
}

/**
 * Check that data not transmit to Cyclic data handler unit if received status is failed
 *
 * Path:
 *  1) register not null callback
 *  2) call operator()
 *  3) CyclicReceiveCallbackStatus == Failed ==> not transmit data to ICyclicDataReceiver
 */
TEST_F(CyclicReceiveCallbackTest, receiveDataWithFailedStatus)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(_)).Times(0);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Failed);
}

/**
 * Check that data not transmit to Cyclic data handler unit if received status is stopped
 *
 * Path:
 *  1) register not null callback
 *  2) call operator()
 *  3) CyclicReceiveCallbackStatus == Stopped ==> not transmit data to ICyclicDataReceiver
 */
TEST_F(CyclicReceiveCallbackTest, receiveDataWithStoppedStatus)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(_)).Times(0);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Stopped);
}

TEST_F(CyclicReceiveCallbackTest, receiveDataWithUnexpectedStatus)
{
    // Ensure there are no interactions with CyclicDataReceiver
    StrictMock<MockICyclicDataReceiver> mockCyclicDataReceiver;

    CyclicReceiveCallback cyclicReceiveCallback{mMockILdtConfigProvider};
    cyclicReceiveCallback.subscribeCyclicHandler(&mockCyclicDataReceiver);

    const int unexpectedCyclicDataStatus{1000};
    cyclicReceiveCallback(testData,
                          static_cast<CyclicReceiveCallbackStatus>(unexpectedCyclicDataStatus));
}

/**
 * This test check that received data not trasmitted to Cyclic data handler unit.
 *
 * Path:
 *  1) register not null callback
 *  2) remove callback
 *  3) call operator()
 *  4) CyclicReceiveCallbackStatus == Succeeded ==> data not transmitted to ICyclicDataReceiver
 */
TEST_F(CyclicReceiveCallbackTest, receiveDataWithSucceededStatusAfterUnsubscribe)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->unsubscribeCyclicHandler(&mMockICyclicDataReceiver);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(_)).Times(0);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Succeeded);
}

TEST_F(CyclicReceiveCallbackTest, cyclicHandlerResubscription)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(testData)).Times(1);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Succeeded);
}

TEST_F(CyclicReceiveCallbackTest, unsubscribeNotSubscribedCyclicHandler)
{
    mCyclicReceiveCallback->unsubscribeCyclicHandler(&mMockICyclicDataReceiver);

    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(_)).Times(0);

    (*mCyclicReceiveCallback)(testData, CyclicReceiveCallbackStatus::Succeeded);
}

/**
 * In this test checks that ILdtEventListener.onCancelEvent() called
 * when ILargeDataTrans send CyclicReceiveCallbackStatus::Stopped.
 * Also test subscribe method.
 *
 * Path:
 *  *) subscribe ILdtEventListener
 *  *) send CyclicReceiveCallbackStatus::Stopped
 */
TEST_F(CyclicReceiveCallbackTest, onCancelEventCall)
{
    EXPECT_CALL(mMockILdtEventListener, onCancelEvent()).Times(1);

    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);
    (*mCyclicReceiveCallback)({}, CyclicReceiveCallbackStatus::Stopped);
}

/**
 * In this test checks that ILdtEventListener.onCancelEvent() not called
 * when ILargeDataTrans send CyclicReceiveCallbackStatus::Stopped
 * if unsubscribe called before
 *
 * Path:
 *  *) subscribe ILdtEventListener
 *  *) unsubscribe ILdtEventListener
 *  *) send CyclicReceiveCallbackStatus::Stopped
 */
TEST_F(CyclicReceiveCallbackTest, onCancelEventCallAfterUnsubscribe)
{
    EXPECT_CALL(mMockILdtEventListener, onCancelEvent()).Times(0);

    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);
    mCyclicReceiveCallback->unsubscribe(mMockILdtEventListener);
    (*mCyclicReceiveCallback)({}, CyclicReceiveCallbackStatus::Stopped);
}

TEST_F(CyclicReceiveCallbackTest, must_notify_LdtEventListener_when_Failed_status_received)
{
    EXPECT_CALL(mMockILdtEventListener, onFailEvent()).Times(1);

    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);
    (*mCyclicReceiveCallback)({}, CyclicReceiveCallbackStatus::Failed);
}

TEST_F(CyclicReceiveCallbackTest, must_output_log_msg_in_subscribeCyclicHandler_if_nullptr)
{
    mCyclicReceiveCallback->subscribeCyclicHandler(nullptr);
}

TEST_F(CyclicReceiveCallbackTest,
       must_output_log_msg_if_CyclicReceiveCallbackStatus_Succeeded_with_invalid_data_size)
{
    const std::vector<uint8_t> invalidSizeData{0, 1};
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);

    EXPECT_CALL(mMockILdtEventListener, onCyclicDataReceive()).Times(1);
    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(invalidSizeData)).Times(1);

    (*mCyclicReceiveCallback)(invalidSizeData, CyclicReceiveCallbackStatus::Succeeded);
}

TEST_F(CyclicReceiveCallbackTest,
       must_return_zero_value_if_dataSize_from_configProvider_is_negative)
{
    NiceMock<MockILdtConfigProvider> mockILdtConfigProvider;
    const auto negativeSize{-5};
    ON_CALL(mMockILdtConfigProvider, getCyclicDataSize()).WillByDefault(Return(negativeSize));

    const std::vector<uint8_t> cyclicData{0x01};

    std::unique_ptr<CyclicReceiveCallback> mCyclicReceiveCallback =
        std::make_unique<CyclicReceiveCallback>(mockILdtConfigProvider);
    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);

    EXPECT_CALL(mMockILdtEventListener, onCyclicDataReceive()).Times(1);
    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(cyclicData)).Times(1);

    (*mCyclicReceiveCallback)(cyclicData, CyclicReceiveCallbackStatus::Succeeded);
}

TEST_F(CyclicReceiveCallbackTest,
       must_not_trigger_stateChangeNotification_for_zero_only_incoming_data)
{
    const std::vector<uint8_t> cyclicData{0x00};

    mCyclicReceiveCallback->subscribeCyclicHandler(&mMockICyclicDataReceiver);
    mCyclicReceiveCallback->subscribe(mMockILdtEventListener);

    EXPECT_CALL(mMockILdtEventListener, onCyclicDataReceive()).Times(1);
    EXPECT_CALL(mMockICyclicDataReceiver, stateChangeNotification(cyclicData)).Times(0);

    (*mCyclicReceiveCallback)(cyclicData, CyclicReceiveCallbackStatus::Succeeded);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
