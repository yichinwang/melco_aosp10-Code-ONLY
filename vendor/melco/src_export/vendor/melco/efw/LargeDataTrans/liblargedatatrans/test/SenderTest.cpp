/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Sender.h"
#include "DataPacker.h"
#include "Internal.h"
#include "LargeDataTransMessage.h"
#include "LargeDataTransMessageParser.h"
#include "libLargeDataTrans.h"
#include "mock/MockIDataPacker.h"
#include "mock/MockILargeDataTransMessageParser.h"

#include <mock/mock_Socket.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::mock_Socket;
using common::pack;
using common::Socket;

using ::testing::_;
using ::testing::Eq;
using ::testing::Invoke;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::WithArg;

class SenderTest : public ::testing::Test {
public:
    SenderTest()
        : mTestData(mDataSize, 'a')
        , mTestRequest(LargeDataTransMessageId::SendRequest,
                       pack(mTransferID, mTestData, mSplitSize))
        , mSerializedRequest(mTestRequest.serialize())
        , mTestResponse(LargeDataTransMessageId::RequestResult,
                        pack(mTransferID, RequestResult::Succeeded))
        , mSerializedResponse(mTestResponse.serialize())
        , mTestBusyResponse(LargeDataTransMessageId::RequestResult,
                            pack(mTransferID, RequestResult::Busy))
        , mSerializedBusyResponse(mTestBusyResponse.serialize())
    {
    }

    void SetUp() override { InitializeLibLargeDataTransLogMessages(); }

    void TearDown() override { TerminateLibLargeDataTransLogMessages(); }

protected:
    const TransferID mTransferID = {0x82, 0x03};
    const size_t mDataSize = 1024;
    const uint16_t mSplitSize = 256;

    std::vector<uint8_t> mTestData;
    LargeDataTransMessage mTestRequest;
    std::vector<uint8_t> mSerializedRequest;

    LargeDataTransMessage mTestResponse;
    std::vector<uint8_t> mSerializedResponse;

    LargeDataTransMessage mTestBusyResponse;
    std::vector<uint8_t> mSerializedBusyResponse;
};

TEST_F(SenderTest, Succeeded)
{
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(mSerializedResponse));

    Sender sender(std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>());
    RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);
    EXPECT_EQ(result, RequestResult::Succeeded);
}

TEST_F(SenderTest, Busy)
{
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(mSerializedBusyResponse));

    Sender sender(std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>());
    RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);
    EXPECT_EQ(result, RequestResult::Busy);
}

TEST_F(SenderTest, ConnectionFailed)
{
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(false));

    Sender sender(std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>());
    RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

TEST_F(SenderTest, ConnectionLost)
{
    auto mockSocket = std::make_unique<mock_Socket>();

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(std::vector<uint8_t>{}));

    Sender sender(std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>());
    RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

TEST_F(SenderTest, send_must_return_Failed_result_if_daemon_responded_with_unexpected_MessageId)
{
    auto mockSocket{std::make_unique<mock_Socket>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));

    LargeDataTransMessage msg{LargeDataTransMessageId::CancelSendRequest,
                              pack(mTransferID, RequestResult::Succeeded)};
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(msg.serialize()));

    Sender sender{std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>()};
    const RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);

    EXPECT_THAT(result, Eq(RequestResult::Failed));
}

TEST_F(SenderTest, send_must_return_Failed_result_if_unpack_failed)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(mSerializedResponse));

    auto dataPacker{std::make_unique<NiceMock<MockIDataPacker>>()};
    EXPECT_CALL(*dataPacker, unpack(_, _, _))
        .WillOnce(WithArg<0>(Invoke([](const std::vector<uint8_t>& data) {
            return data.cbegin();
        })));  // return iterator at cbegin() as a signal of unpack failure

    Sender sender{std::move(mockSocket), std::move(dataPacker),
                  std::make_unique<LargeDataTransMessageParser>()};
    const RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);

    EXPECT_THAT(result, Eq(RequestResult::Failed));
}

TEST_F(SenderTest, send_must_return_Failed_result_if_TransferID_is_wrong)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(mSerializedResponse));

    auto dataPacker{std::make_unique<NiceMock<MockIDataPacker>>()};
    const TransferID wrongTranferID{0x00, 0x00};
    EXPECT_CALL(*dataPacker, unpack(_, _, _))
        .WillOnce(DoAll(
            SetArgReferee<1>(wrongTranferID),
            WithArg<0>(Invoke([](const std::vector<uint8_t>& data) { return data.cend(); }))));

    Sender sender{std::move(mockSocket), std::move(dataPacker),
                  std::make_unique<LargeDataTransMessageParser>()};
    const RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);

    EXPECT_THAT(result, Eq(RequestResult::Failed));
}

TEST_F(SenderTest, cancel_must_send_valid_request_to_daemon)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    auto dataPacker{std::make_unique<DataPacker>()};
    const LargeDataTransMessage cancelMsg{LargeDataTransMessageId::CancelSendRequest,
                                          dataPacker->pack(mTransferID)};

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(cancelMsg.serialize())).Times(1);

    Sender sender{std::move(mockSocket), std::move(dataPacker),
                  std::make_unique<LargeDataTransMessageParser>()};
    sender.cancel(mTransferID);
}

TEST_F(SenderTest, cancel_must_not_send_msg_to_damemon_if_connection_failed)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    auto dataPacker{std::make_unique<DataPacker>()};

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(false));
    EXPECT_CALL(*mockSocket, write(_)).Times(0);

    Sender sender{std::move(mockSocket), std::move(dataPacker),
                  std::make_unique<LargeDataTransMessageParser>()};
    sender.cancel(mTransferID);
}

TEST_F(SenderTest, send_must_return_Failed_result_if_daemon_responded_with_empty_response)
{
    auto mockSocket{std::make_unique<mock_Socket>()};

    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));
    EXPECT_CALL(*mockSocket, read()).WillOnce(Return(std::vector<uint8_t>{}));

    Sender sender{std::move(mockSocket), std::make_unique<DataPacker>(),
                  std::make_unique<LargeDataTransMessageParser>()};
    const RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);

    EXPECT_THAT(result, Eq(RequestResult::Failed));
}

TEST_F(SenderTest, send_must_return_Failed_result_if_daemon_response_does_not_contain_any_messages)
{
    auto mockSocket{std::make_unique<NiceMock<mock_Socket>>()};
    EXPECT_CALL(*mockSocket, connect(kLargeDataTransferSocketName)).WillOnce(Return(true));
    EXPECT_CALL(*mockSocket, write(mSerializedRequest));
    EXPECT_CALL(*mockSocket, read())
        .WillOnce(Return(std::vector<uint8_t>{0}))
        .WillOnce(Return(std::vector<uint8_t>{}));

    auto mockMsgParser{std::make_unique<NiceMock<MockILargeDataTransMessageParser>>()};
    EXPECT_CALL(*mockMsgParser, parse(_)).WillOnce(Return(std::vector<LargeDataTransMessage>{}));

    Sender sender{std::move(mockSocket), std::make_unique<DataPacker>(), std::move(mockMsgParser)};
    const RequestResult result = sender.send(mTransferID, mTestData, mSplitSize);

    EXPECT_THAT(result, Eq(RequestResult::Failed));
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
