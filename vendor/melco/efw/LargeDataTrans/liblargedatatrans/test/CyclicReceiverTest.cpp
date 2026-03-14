/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicReceiver.h"
#include "DataPacker.h"
#include "Internal.h"
#include "LargeDataTransMessage.h"
#include "LargeDataTransMessageParser.h"
#include "libLargeDataTrans.h"
#include "mock/MockIDataPacker.h"
#include "mock/MockILargeDataTransMessageParser.h"

#include <Executors.h>
#include <mock/mock_Socket.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::mock_Socket;
using common::pack;
using common::SameThreadExecutor;
using common::Socket;

using ::testing::_;
using ::testing::AtLeast;
using ::testing::DoAll;
using ::testing::Eq;
using ::testing::InSequence;
using ::testing::Invoke;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::WithArg;

class MockCyclicReceiveCallback {
public:
    MOCK_METHOD2(call, void(std::vector<uint8_t> data, CyclicReceiveCallbackStatus status));

    void operator()(std::vector<uint8_t> data, CyclicReceiveCallbackStatus status)
    {
        call(std::move(data), status);
    }
};

class CyclicReceiverTest : public ::testing::Test {
public:
    CyclicReceiverTest()
        : mTestData(mSize, 'b')
        , mTestStartRequest(LargeDataTransMessageId::CyclicReceiveStartRequest,
                            pack(mTransferID, mSize, static_cast<uint16_t>(mInterval.count())))
        , mSerializedStartRequest(mTestStartRequest.serialize())
        , mTestStopRequest(LargeDataTransMessageId::CyclicReceiveStopRequest, pack(mTransferID))
        , mSerializedStopRequest(mTestStopRequest.serialize())
        , mTestResponse(LargeDataTransMessageId::RequestResult,
                        pack(mTransferID, RequestResult::Succeeded))
        , mSerializedResponse(mTestResponse.serialize())
        , mTestBusyResponse(LargeDataTransMessageId::RequestResult,
                            pack(mTransferID, RequestResult::Busy))
        , mSerializedBusyResponse(mTestBusyResponse.serialize())
        , mTestDataResponse(LargeDataTransMessageId::CyclicReceiveData,
                            pack(mTransferID, mTestData, CyclicReceiveCallbackStatus::Succeeded))
        , mSerializedDataResponse(mTestDataResponse.serialize())
        , mTestTransferFailedResponse(
              LargeDataTransMessageId::CyclicReceiveData,
              pack(mTransferID, std::vector<uint8_t>{}, CyclicReceiveCallbackStatus::Failed))
        , mSerializedTransferFailedResponse(mTestTransferFailedResponse.serialize())
        , mTestTransferStoppedResponse(
              LargeDataTransMessageId::CyclicReceiveData,
              pack(mTransferID, mTestData, CyclicReceiveCallbackStatus::Stopped))
        , mSerializedTransferStoppedResponse(mTestTransferStoppedResponse.serialize())
    {
    }

    void SetUp() override { InitializeLibLargeDataTransLogMessages(); }

    void TearDown() override { TerminateLibLargeDataTransLogMessages(); }

protected:
    const TransferID mTransferID = {0x82, 0x03};
    const uint32_t mSize = 512;
    std::chrono::milliseconds mInterval{500};

    std::vector<uint8_t> mTestData;
    LargeDataTransMessage mTestStartRequest;
    std::vector<uint8_t> mSerializedStartRequest;
    LargeDataTransMessage mTestStopRequest;
    std::vector<uint8_t> mSerializedStopRequest;

    LargeDataTransMessage mTestResponse;
    std::vector<uint8_t> mSerializedResponse;

    LargeDataTransMessage mTestBusyResponse;
    std::vector<uint8_t> mSerializedBusyResponse;

    LargeDataTransMessage mTestDataResponse;
    std::vector<uint8_t> mSerializedDataResponse;

    LargeDataTransMessage mTestTransferFailedResponse;
    std::vector<uint8_t> mSerializedTransferFailedResponse;

    LargeDataTransMessage mTestTransferStoppedResponse;
    std::vector<uint8_t> mSerializedTransferStoppedResponse;
};

TEST_F(CyclicReceiverTest, StartSucceeded)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(mSerializedResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Succeeded);
}

TEST_F(CyclicReceiverTest, StartBusy)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(mSerializedBusyResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Busy);
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, StartConnectionFailed)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(false));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);
    EXPECT_EQ(result.get(), RequestResult::Failed);
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, StartConnectionLost)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(std::vector<uint8_t>{}));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Failed);
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, TransferSucceeded)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll())
        .WillOnce(Return(mSerializedResponse))
        .WillOnce(Return(mSerializedDataResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Succeeded);

    EXPECT_CALL(callback, call(mTestData, CyclicReceiveCallbackStatus::Succeeded));
    receiver.onReadyReadFromDaemon();
}

TEST_F(CyclicReceiverTest, TransferFailed)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll())
        .WillOnce(Return(mSerializedResponse))
        .WillOnce(Return(mSerializedTransferFailedResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Succeeded);

    EXPECT_CALL(callback, call(std::vector<uint8_t>{}, CyclicReceiveCallbackStatus::Failed));
    receiver.onReadyReadFromDaemon();
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, TransferConnectionLost)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll())
        .WillOnce(Return(mSerializedResponse))
        .WillOnce(Return(std::vector<uint8_t>{}));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Succeeded);

    EXPECT_CALL(callback, call(_, CyclicReceiveCallbackStatus::Failed));
    receiver.onReadyReadFromDaemon();
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, Stop)
{
    MockCyclicReceiveCallback callback;
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, write(mSerializedStopRequest));
    EXPECT_CALL(*mockSocket, readAll())
        .WillOnce(Return(mSerializedResponse))
        .WillOnce(Return(mSerializedTransferStoppedResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_EQ(result.get(), RequestResult::Succeeded);

    EXPECT_CALL(callback, call(mTestData, CyclicReceiveCallbackStatus::Stopped));
    receiver.stop(mTransferID);
    receiver.onReadyReadFromDaemon();
    EXPECT_TRUE(receiver.isFinished());
}

TEST_F(CyclicReceiverTest, must_not_send_Stop_request_for_unknown_TransferID)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    EXPECT_CALL(*mockSocket, write(mSerializedStopRequest)).Times(0);

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};
    const TransferID unknownTransferId{0x00, 0x00};

    receiver.stop(unknownTransferId);
}

TEST_F(
    CyclicReceiverTest,
    onReadyReadFromDaemon_must_not_initialize_RequiestResult_if_daemon_responded_with_unexpected_message)
{
    const LargeDataTransMessage unexpectedMsg{
        LargeDataTransMessageId::CancelSendRequest,  // unexpected LargeDataTransMessageId
        pack(mTransferID, RequestResult::Succeeded)};
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(unexpectedMsg.serialize()));

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};
    MockCyclicReceiveCallback mockCallback;
    const auto result = receiver.start(mTransferID, std::ref(mockCallback), mSize, mInterval);
    receiver.onReadyReadFromDaemon();

    EXPECT_THAT(result.wait_for(std::chrono::milliseconds(100)), Eq(std::future_status::timeout));
}

TEST_F(CyclicReceiverTest,
       calling_onErrorReadFromDaemon_in_Finished_state_does_not_change_the_state)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    ON_CALL(*mockSocket, readAll()).WillByDefault(Return(std::vector<uint8_t>{}));

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};

    // trigger Finished state
    receiver.onReadyReadFromDaemon();

    receiver.onReadyReadFromDaemon();
    ASSERT_THAT(receiver.isFinished(), Eq(true));
}

TEST_F(
    CyclicReceiverTest,
    onReadyReadFromDaemon_must_not_initialize_RequiestResult_if_daemon_responded_with_unexpected_TransferID)
{
    auto mockSocket{std::make_unique<mock_Socket>()};

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));

    const TransferID differentTransferId{0x00, 0x00};
    const LargeDataTransMessage msg{LargeDataTransMessageId::RequestResult,
                                    pack(differentTransferId, RequestResult::Succeeded)};
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(msg.serialize()));

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};
    MockCyclicReceiveCallback callback;
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_THAT(result.wait_for(std::chrono::milliseconds(100)), Eq(std::future_status::timeout));
}

TEST_F(CyclicReceiverTest, onDataReceived_must_not_lead_to_crash_if_callback_is_not_callable)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    auto socketPtr{mockSocket.get()};
    std::function<void(std::vector<uint8_t>, CyclicReceiveCallbackStatus)> notCallableFunction;

    EXPECT_CALL(*socketPtr, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*socketPtr, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*socketPtr, write(mSerializedStartRequest));
    EXPECT_CALL(*socketPtr, readAll()).WillOnce(Return(mSerializedResponse));

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};
    auto result = receiver.start(mTransferID, std::ref(notCallableFunction), mSize, mInterval);

    receiver.onReadyReadFromDaemon();

    EXPECT_CALL(*socketPtr, readAll()).WillOnce(Return(mSerializedDataResponse));
    receiver.onReadyReadFromDaemon();  // must not crash the app
}

TEST_F(CyclicReceiverTest, stopOnFail_must_call_CyclicReceiveCallback_with_Failed_status)
{
    auto mockSocket{std::make_unique<mock_Socket>()};

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));

    const TransferID differentTransferId{0x00, 0x00};
    const LargeDataTransMessage msg{LargeDataTransMessageId::RequestResult,
                                    pack(differentTransferId, RequestResult::Succeeded)};

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>()};
    MockCyclicReceiveCallback callback;
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    EXPECT_CALL(callback, call(_, CyclicReceiveCallbackStatus::Failed)).Times(1);
    receiver.stopOnFail();
}

TEST_F(CyclicReceiverTest, stopOnFail_must_not_lead_to_crash_if_callback_is_not_callable)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    std::function<void(std::vector<uint8_t>, CyclicReceiveCallbackStatus)> notCallableFunction;

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, write(mSerializedStartRequest));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(mSerializedResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    auto result = receiver.start(mTransferID, std::ref(notCallableFunction), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    receiver.stopOnFail();  // must not crash the app
}

TEST_F(CyclicReceiverTest, onErrorReadFromDaemon_must_not_lead_to_crash_if_callback_is_not_callable)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    auto socketPtr{mockSocket.get()};

    EXPECT_CALL(*socketPtr, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*socketPtr, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*socketPtr, write(mSerializedStartRequest));
    EXPECT_CALL(*socketPtr, readAll()).WillOnce(Return(mSerializedResponse));

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::make_unique<DataPacker>(),
                            std::make_unique<LargeDataTransMessageParser>());
    std::function<void(std::vector<uint8_t>, CyclicReceiveCallbackStatus)> notCallableFunction;
    auto result = receiver.start(mTransferID, std::ref(notCallableFunction), mSize, mInterval);

    receiver.onReadyReadFromDaemon();

    EXPECT_CALL(*socketPtr, readAll()).WillOnce(Return(std::vector<uint8_t>{}));
    receiver.onReadyReadFromDaemon();  // must not crash the app
}

TEST_F(CyclicReceiverTest, onResultReceived_must_not_initialize_RequestResult_if_unpack_failed)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(mSerializedResponse));

    auto msgParser{std::make_unique<NiceMock<MockILargeDataTransMessageParser>>()};
    std::vector<LargeDataTransMessage> parsedMsg{
        LargeDataTransMessage{LargeDataTransMessageId::RequestResult, {0}}};
    EXPECT_CALL(*msgParser, parse(_)).WillOnce(Return(parsedMsg));

    auto dataPacker{std::make_unique<NiceMock<MockIDataPacker>>()};
    EXPECT_CALL(*dataPacker, unpack(_, _, _))
        .WillOnce(WithArg<0>(Invoke([](const std::vector<uint8_t>& data) {
            return data.begin();
        })));  // returns iterator at begin() as a signal of unpack failure

    CyclicReceiver receiver{std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::move(dataPacker), std::move(msgParser)};
    MockCyclicReceiveCallback callback;
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_THAT(result.wait_for(std::chrono::milliseconds(100)), Eq(std::future_status::timeout));
}

TEST_F(CyclicReceiverTest, onDataReceived_must_not_initialize_RequestResult_if_unpack_failed)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, getFileDescriptor()).WillRepeatedly(Return(-1));
    EXPECT_CALL(*mockSocket, readAll()).WillOnce(Return(mSerializedResponse));

    auto msgParser{std::make_unique<NiceMock<MockILargeDataTransMessageParser>>()};
    std::vector<LargeDataTransMessage> parsedMsg{
        LargeDataTransMessage{LargeDataTransMessageId::CyclicReceiveData, {0}}};
    EXPECT_CALL(*msgParser, parse(_)).WillOnce(Return(parsedMsg));

    auto dataPacker{std::make_unique<NiceMock<MockIDataPacker>>()};
    EXPECT_CALL(*dataPacker, unpack(_, _, _, _))
        .WillOnce(WithArg<0>(Invoke([](const std::vector<uint8_t>& data) {
            return data.begin();
        })));  // returns iterator at begin() as a signal of unpack failure

    CyclicReceiver receiver(std::move(mockSocket), std::make_shared<SameThreadExecutor>(),
                            std::move(dataPacker), std::move(msgParser));
    MockCyclicReceiveCallback callback;
    auto result = receiver.start(mTransferID, std::ref(callback), mSize, mInterval);

    receiver.onReadyReadFromDaemon();
    EXPECT_THAT(result.wait_for(std::chrono::milliseconds(100)), Eq(std::future_status::timeout));
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
