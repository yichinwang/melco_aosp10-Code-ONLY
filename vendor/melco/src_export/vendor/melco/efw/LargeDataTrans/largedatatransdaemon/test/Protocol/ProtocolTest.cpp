/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Protocol/Protocol.h"
#include "LargeDataTransDaemonLogs.h"
#include "MockICpuComResponse.h"
#include "MockISendStateMachine.h"
#include "Protocol/CyclRecvStateMachine.h"
#include "Protocol/SendStateMachine.h"
#include "mock/mock_CpuCom.h"
#include "mock/mock_IODevice.h"

#include <Checksum.h>
#include <Pack.h>

#include <arpa/inet.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

using common::IODevice;
using common::mock_IODevice;
using common::pack;
using cpucom::ICpuCommandListener;
using cpucom::v2::ICpuComResponse;
using cpucom::v2::mock_ICpuCom;
using cpucom::v2::mock_ICpuComResponse;

using ::testing::InSequence;
using ::testing::NiceMock;

using ::testing::_;
using ::testing::A;
using ::testing::Args;
using ::testing::ElementsAreArray;
using ::testing::Eq;
using ::testing::Pointee;

using ::testing::ByMove;
using ::testing::Invoke;
using ::testing::InvokeWithoutArgs;
using ::testing::Return;
using ::testing::SaveArg;
using ::testing::SetArgPointee;
using ::testing::SetArrayArgument;
using ::testing::WithArg;
using ::testing::DoAll;

namespace {

const TransferID kSendTransferID = {0x82, 0x03};
const size_t kSendDataSize = 1088;
const uint16_t kSendSplitSize = 128;

const TransferID kCyclRecvTransferID = {0xF9, 0x0D};
const size_t kCyclRecvSize = 100;
const std::chrono::milliseconds kCyclRecvInterval{100};
const size_t kCyclRecvCount = 5;

const std::chrono::milliseconds kTimeout5{llround(kCyclRecvInterval.count() * kTimeout5Factor)};

}  // namespace

class mock_CyclRecvResultCallback {
public:
    MOCK_METHOD1(call, void(RequestResult result));

    void operator()(RequestResult result) { call(result); }
};

class mock_CyclRecvDataCallback {
public:
    MOCK_METHOD2(call, void(const std::vector<uint8_t>& data, CyclicReceiveCallbackStatus status));

    void operator()(const std::vector<uint8_t>& data, CyclicReceiveCallbackStatus status)
    {
        call(data, status);
    }
};

class ProtocolTest : public ::testing::Test {
public:
    ProtocolTest()
        : m_testSendCommandData(pack(kSendTransferID.command,
                                     kSendTransferID.subcommand,
                                     htonl(kSendDataSize),
                                     htons(kSendSplitSize)))
        , m_testCyclRecvCommandData(pack(kCyclRecvTransferID.command,
                                         kCyclRecvTransferID.subcommand,
                                         htonl(kCyclRecvSize),
                                         htons(kCyclRecvInterval.count())))
        , m_cpuCom(std::make_unique<NiceMock<mock_ICpuCom>>())
        , m_cpuComPtr{m_cpuCom.get()}
        , m_cpuComResponse(new NiceMock<mock_ICpuComResponse>())
        , m_gpio(std::make_unique<NiceMock<mock_IODevice>>())
        , m_spi(std::make_unique<NiceMock<mock_IODevice>>())
        , mSendStateMachine{std::make_unique<SendStateMachine>()}
        , mMockSendStateMachine{std::make_unique<NiceMock<MockISendStateMachine>>()}
        , mCyclRecvStateMachine{std::make_unique<CyclRecvStateMachine>()}
    {
        m_testSendData.reserve(kSendDataSize);
        for (size_t i = 0; i < kSendDataSize; ++i) {
            m_testSendData.push_back(i % UINT8_MAX);
        }

        m_testCyclRecvData.reserve(kCyclRecvSize + 1);
        for (size_t i = 0; i < kCyclRecvSize; ++i) {
            m_testCyclRecvData.push_back(i % UINT8_MAX);
        }
        m_testCyclRecvData.push_back(
            common::checksum(m_testCyclRecvData.begin(), m_testCyclRecvData.end()));

        ON_CALL(*m_cpuCom, initialize(_, _)).WillByDefault(Return(true));
        ON_CALL(*m_cpuCom, connect()).WillByDefault(Return(true));
        ON_CALL(*m_cpuCom, request(_, _, _))
            .WillByDefault(Return(ByMove(std::unique_ptr<ICpuComResponse>(m_cpuComResponse))));
        EXPECT_CALL(*m_cpuComResponse, wait_for(_))
            .WillRepeatedly(Return(std::future_status::timeout));

        ON_CALL(*m_gpio, open(IODevice::OpenMode::ReadOnly)).WillByDefault(Return(true));
        EXPECT_CALL(*m_gpio, read(_, _))
            .WillRepeatedly(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(_)).WillRepeatedly(Return(IODevice::Result::Success));

        ON_CALL(*m_spi, open(IODevice::OpenMode::ReadWrite)).WillByDefault(Return(true));
        EXPECT_CALL(*m_spi, read(_, _, A<const std::chrono::milliseconds&>()))
            .WillRepeatedly(WithArg<1>(Invoke(
                [](size_t size) { return std::make_pair(IODevice::Result::Success, size); })));
        EXPECT_CALL(*m_spi, write(_, _)).WillRepeatedly(WithArg<1>(Invoke([](size_t size) {
            return std::make_pair(IODevice::Result::Success, size);
        })));
    }

    void SetUp() override { daemon::InitializeLargeDataTransLogMessages(); }

    void TearDown() override { daemon::TerminateLargeDataTransLogMessages(); }

protected:
    std::vector<uint8_t> m_testSendData;
    std::vector<uint8_t> m_testSendCommandData;

    std::vector<uint8_t> m_testCyclRecvData;
    std::vector<uint8_t> m_testCyclRecvCommandData;

    std::unique_ptr<mock_ICpuCom> m_cpuCom;
    mock_ICpuCom* m_cpuComPtr;
    mock_ICpuComResponse* m_cpuComResponse;
    std::unique_ptr<mock_IODevice> m_gpio;
    std::unique_ptr<mock_IODevice> m_spi;
    std::unique_ptr<SendStateMachine> mSendStateMachine;
    std::unique_ptr<NiceMock<MockISendStateMachine>> mMockSendStateMachine;
    std::unique_ptr<CyclRecvStateMachine> mCyclRecvStateMachine;
};

TEST_F(ProtocolTest, InitializeSuccess)
{
    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    bool result = protocol.initialize();
    EXPECT_TRUE(result);
}

TEST_F(ProtocolTest, InitializeFailGpio)
{
    EXPECT_CALL(*m_gpio, open(IODevice::OpenMode::ReadOnly)).WillOnce(Return(false));

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    bool result = protocol.initialize();
    EXPECT_FALSE(result);
}

TEST_F(ProtocolTest, InitializeFailSpi)
{
    EXPECT_CALL(*m_spi, open(IODevice::OpenMode::ReadWrite)).WillOnce(Return(false));

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    bool result = protocol.initialize();
    EXPECT_FALSE(result);
}

TEST_F(ProtocolTest, InitializeFailCpuComInit)
{
    EXPECT_CALL(*m_cpuCom, initialize(_, _)).WillOnce(Return(false));

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    bool result = protocol.initialize();
    EXPECT_FALSE(result);
}

TEST_F(ProtocolTest, InitializeFailCpuComConnect)
{
    EXPECT_CALL(*m_cpuCom, connect()).WillOnce(Return(false));

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    bool result = protocol.initialize();
    EXPECT_FALSE(result);
}

// 6.2.11.2.1
TEST_F(ProtocolTest, SendNormal)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        size_t chunkCount = kSendDataSize / kSendSplitSize + (kSendDataSize % kSendSplitSize != 0);
        for (size_t i = 0; i < chunkCount - 1; ++i) {
            auto chunkBegin = m_testSendData.begin() + i * kSendSplitSize;
            auto chunkEnd = chunkBegin + kSendSplitSize;
            uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
            // spiSendData
            EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
                .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
                .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
            EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
                .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
            // gpioWait
            EXPECT_CALL(*m_gpio, read(_, kTimeout3))
                .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
            EXPECT_CALL(*m_gpio, poll(kTimeout3)).WillOnce(Return(IODevice::Result::Success));
            EXPECT_CALL(*m_gpio, read(_, kTimeout3))
                .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        }

        auto chunkBegin = m_testSendData.begin() + (chunkCount - 1) * kSendSplitSize;
        auto chunkEnd = m_testSendData.end();
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, chunkEnd - chunkBegin))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, chunkEnd - chunkBegin)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
        // cpuComCheckResult
        EXPECT_CALL(*m_cpuComResponse, wait_for(kTimeout4))
            .WillOnce(Return(std::future_status::ready));
        EXPECT_CALL(*m_cpuComResponse, data()).WillOnce(Return(pack(CpuComSendResult::Success)));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Succeeded);
}

// 6.2.11.2.2
TEST_F(ProtocolTest, SendStartFail)
{
    EXPECT_CALL(*m_spi, write(_, _)).Times(0);

    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // cpuComPeekResult
        EXPECT_CALL(*m_cpuComResponse, wait_for(kTimeoutImmediate))
            .WillOnce(Return(std::future_status::ready));
        EXPECT_CALL(*m_cpuComResponse, data())
            .WillOnce(Return(pack(CpuComSendResult::InvalidCommand)));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

// 6.2.11.2.3, 6.2.11.2.5
TEST_F(ProtocolTest, SendTransferFail)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        auto chunkBegin = m_testSendData.begin();
        auto chunkEnd = chunkBegin + kSendSplitSize;
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
        // cpuComPeekResult
        EXPECT_CALL(*m_cpuComResponse, wait_for(kTimeoutImmediate))
            .WillOnce(Return(std::future_status::ready));
        EXPECT_CALL(*m_cpuComResponse, data()).WillOnce(Return(pack(CpuComSendResult::SPIFailure)));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

TEST_F(ProtocolTest, SendWriteFail)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        auto chunkBegin = m_testSendData.begin();
        auto chunkEnd = chunkBegin + kSendSplitSize;
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Error, 0)));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

TEST_F(ProtocolTest, SendWriteChecksumFail)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        auto chunkBegin = m_testSendData.begin();
        auto chunkEnd = chunkBegin + kSendSplitSize;
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Error, 0)));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

// 6.2.11.2.4
TEST_F(ProtocolTest, SendTimeout1)
{
    EXPECT_CALL(*m_spi, write(_, _)).Times(0);

    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Timeout));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

// 6.2.11.2.6
TEST_F(ProtocolTest, SendTimeout3)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        auto chunkBegin = m_testSendData.begin();
        auto chunkEnd = chunkBegin + kSendSplitSize;
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
        // gpioWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout3))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout3)).WillOnce(Return(IODevice::Result::Timeout));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

// 6.2.11.2.7
TEST_F(ProtocolTest, SendTimeout4)
{
    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        size_t chunkCount = kSendDataSize / kSendSplitSize + (kSendDataSize % kSendSplitSize != 0);
        for (size_t i = 0; i < chunkCount - 1; ++i) {
            auto chunkBegin = m_testSendData.begin() + i * kSendSplitSize;
            auto chunkEnd = chunkBegin + kSendSplitSize;
            uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
            // spiSendData
            EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
                .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
                .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
            EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
                .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
            // gpioWait
            EXPECT_CALL(*m_gpio, read(_, kTimeout3))
                .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
            EXPECT_CALL(*m_gpio, poll(kTimeout3)).WillOnce(Return(IODevice::Result::Success));
            EXPECT_CALL(*m_gpio, read(_, kTimeout3))
                .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        }

        auto chunkBegin = m_testSendData.begin() + (chunkCount - 1) * kSendSplitSize;
        auto chunkEnd = m_testSendData.end();
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, chunkEnd - chunkBegin))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, chunkEnd - chunkBegin)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, sizeof(checksum))));
        // cpuComResponse is not delivered in kTimeout4
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol.send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Failed);
}

// 6.2.11.2.8
TEST_F(ProtocolTest, SendCancel)
{
    std::unique_ptr<Protocol> protocol;

    {
        InSequence sequence;
        // cpuComRequest
        EXPECT_CALL(*m_cpuCom,
                    request(kSendRequestCommand, m_testSendCommandData, kSendResultCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));

        auto chunkBegin = m_testSendData.begin();
        auto chunkEnd = chunkBegin + kSendSplitSize;
        uint8_t checksum = common::checksum(chunkBegin, chunkEnd);
        // spiSendData
        EXPECT_CALL(*m_spi, write(_, kSendSplitSize))
            .With(Args<0, 1>(ElementsAreArray(chunkBegin, chunkEnd)))
            .WillOnce(Return(std::make_pair(IODevice::Result::Success, kSendSplitSize)));
        EXPECT_CALL(*m_spi, write(Pointee(Eq(checksum)), sizeof(checksum)))
            .WillOnce(DoAll(InvokeWithoutArgs([&protocol] { protocol->cancelSend(); }),
                            Return(std::make_pair(IODevice::Result::Success, sizeof(checksum)))));
    }

    protocol =
        std::make_unique<Protocol>(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                                   std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    RequestResult result = protocol->send(kSendTransferID, m_testSendData, kSendSplitSize);
    EXPECT_EQ(result, RequestResult::Canceled);
}

// 6.2.11.2.24
TEST_F(ProtocolTest, CyclRecvNormal)
{
    std::unique_ptr<Protocol> protocol;

    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // startSuccess
        EXPECT_CALL(resultCallback, call(RequestResult::Succeeded));

        for (size_t i = 0; i < kCyclRecvCount; ++i) {
            // spiRecvData
            EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
                .WillOnce(
                    DoAll(SetArrayArgument<0>(m_testCyclRecvData.begin(), m_testCyclRecvData.end()),
                          Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
            // transferSuccess
            EXPECT_CALL(dataCallback, call(ElementsAreArray(m_testCyclRecvData.begin(),
                                                            m_testCyclRecvData.end() - 1),
                                           CyclicReceiveCallbackStatus::Succeeded));
            // gpioWait
            EXPECT_CALL(*m_gpio, read(_, kTimeout5))
                .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
            EXPECT_CALL(*m_gpio, poll(kTimeout5)).WillOnce(Return(IODevice::Result::Success));
            EXPECT_CALL(*m_gpio, read(_, kTimeout5))
                .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        }

        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(
                DoAll(SetArrayArgument<0>(m_testCyclRecvData.begin(), m_testCyclRecvData.end()),
                      Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
        // transferSuccess
        EXPECT_CALL(dataCallback,
                    call(ElementsAreArray(m_testCyclRecvData.begin(), m_testCyclRecvData.end() - 1),
                         CyclicReceiveCallbackStatus::Succeeded))
            .WillOnce(InvokeWithoutArgs([&protocol] { protocol->cyclicReceiveStop(); }));
        // transferStopped
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Stopped));
        // cpuComStopRequest
        EXPECT_CALL(*m_cpuCom, send(kCyclicRecvStopCommand, _));
    }

    protocol =
        std::make_unique<Protocol>(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                                   std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol->cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                 std::ref(resultCallback), std::ref(dataCallback));
}

// 6.2.11.2.25
TEST_F(ProtocolTest, CyclRecvStartFail)
{
    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // cpuComStartErrorCheck
        EXPECT_CALL(*m_cpuComResponse, wait_for(kTimeoutImmediate))
            .WillOnce(Return(std::future_status::ready));
        EXPECT_CALL(*m_cpuComResponse, data())
            .WillOnce(Return(pack(CpuComCyclRecvError::InvalidCommand)));
        // startFailure
        EXPECT_CALL(resultCallback, call(RequestResult::Failed));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol.cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                std::ref(resultCallback), std::ref(dataCallback));
}

// 6.2.11.2.26
TEST_F(ProtocolTest, CyclRecvTransferFail)
{
    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // startSuccess
        EXPECT_CALL(resultCallback, call(RequestResult::Succeeded));
        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(Return(std::make_pair(IODevice::Result::Error, 0)));
        // transferFailure
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Failed));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol.cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                std::ref(resultCallback), std::ref(dataCallback));
}

TEST_F(ProtocolTest, CyclRecvChecksumFail)
{
    std::unique_ptr<Protocol> protocol;

    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    std::vector<uint8_t> corruptedData = m_testCyclRecvData;
    --corruptedData.back();

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // startSuccess
        EXPECT_CALL(resultCallback, call(RequestResult::Succeeded));

        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(DoAll(SetArrayArgument<0>(corruptedData.begin(), corruptedData.end()),
                            Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
        // gpioWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout5))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout5)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout5))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(
                DoAll(SetArrayArgument<0>(m_testCyclRecvData.begin(), m_testCyclRecvData.end()),
                      Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
        // transferSuccess
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Succeeded))
            .WillOnce(InvokeWithoutArgs([&protocol] { protocol->cyclicReceiveStop(); }));
        // transferStopped
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Stopped));
        // cpuComStopRequest
        EXPECT_CALL(*m_cpuCom, send(kCyclicRecvStopCommand, _));
    }

    protocol =
        std::make_unique<Protocol>(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                                   std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol->cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                 std::ref(resultCallback), std::ref(dataCallback));
}

// 6.2.11.2.27
TEST_F(ProtocolTest, CyclRecvTimeout1)
{
    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Timeout));
        // startFailure
        EXPECT_CALL(resultCallback, call(RequestResult::Failed));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol.cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                std::ref(resultCallback), std::ref(dataCallback));
}

// 6.2.11.2.28
TEST_F(ProtocolTest, CyclRecvTimeout2)
{
    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // startSuccess
        EXPECT_CALL(resultCallback, call(RequestResult::Succeeded));
        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(
                DoAll(SetArrayArgument<0>(m_testCyclRecvData.begin(), m_testCyclRecvData.end()),
                      Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
        // transferSuccess
        EXPECT_CALL(dataCallback,
                    call(ElementsAreArray(m_testCyclRecvData.begin(), m_testCyclRecvData.end() - 1),
                         CyclicReceiveCallbackStatus::Succeeded));
        // cpuComTransferErrorCheck
        EXPECT_CALL(*m_cpuComResponse, wait_for(kTimeoutImmediate))
            .WillOnce(Return(std::future_status::ready));
        EXPECT_CALL(*m_cpuComResponse, data()).WillOnce(Return(pack(CpuComCyclRecvError::Failure)));
        // transferFailure
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Failed));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol.cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                std::ref(resultCallback), std::ref(dataCallback));
}

// 6.2.11.2.29
TEST_F(ProtocolTest, CyclRecvTimeout5)
{
    mock_CyclRecvResultCallback resultCallback;
    mock_CyclRecvDataCallback dataCallback;

    {
        InSequence sequence;
        // cpuComStartRequest
        EXPECT_CALL(*m_cpuCom, request(kCyclicRecvRequestCommand, m_testCyclRecvCommandData,
                                       kCyclicRecvErrorCommand));
        // gpioFirstWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout1)).WillOnce(Return(IODevice::Result::Success));
        EXPECT_CALL(*m_gpio, read(_, kTimeout1))
            .WillOnce(DoAll(SetArgPointee<0>('1'), Return(IODevice::Result::Success)));
        // startSuccess
        EXPECT_CALL(resultCallback, call(RequestResult::Succeeded));
        // spiRecvData
        EXPECT_CALL(*m_spi, read(_, kCyclRecvSize + 1, kTimeout2))
            .WillOnce(
                DoAll(SetArrayArgument<0>(m_testCyclRecvData.begin(), m_testCyclRecvData.end()),
                      Return(std::make_pair(IODevice::Result::Success, kCyclRecvSize + 1))));
        // transferSuccess
        EXPECT_CALL(dataCallback,
                    call(ElementsAreArray(m_testCyclRecvData.begin(), m_testCyclRecvData.end() - 1),
                         CyclicReceiveCallbackStatus::Succeeded));
        // gpioWait
        EXPECT_CALL(*m_gpio, read(_, kTimeout5))
            .WillOnce(DoAll(SetArgPointee<0>('0'), Return(IODevice::Result::Success)));
        EXPECT_CALL(*m_gpio, poll(kTimeout5)).WillOnce(Return(IODevice::Result::Timeout));
        // transferFailure
        EXPECT_CALL(dataCallback, call(_, CyclicReceiveCallbackStatus::Failed));
    }

    Protocol protocol(std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine));
    protocol.cyclicReceiveStart(kCyclRecvTransferID, kCyclRecvSize, kCyclRecvInterval,
                                std::ref(resultCallback), std::ref(dataCallback));
}

TEST_F(ProtocolTest, onCpuComCommandError_must_produce_log_message)
{
    std::function<void(common::CpuCommand, int)> onCpuComCommandErrorCallback;

    ON_CALL(*m_cpuCom, initialize(_, _))
        .WillByDefault(DoAll(SaveArg<0>(&onCpuComCommandErrorCallback), Return(true)));

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mSendStateMachine), std::move(mCyclRecvStateMachine)};
    protocol.initialize();

    onCpuComCommandErrorCallback({0, 0}, 0);
}

TEST_F(ProtocolTest, commonCpuComCheckResult_must_return_Success_if_Result_is_already_known)
{
    std::function<Event(SendContext&)> commonCpuComCheckResult;

    ON_CALL(*mMockSendStateMachine, addState("cpuComCheckResult", _))
        .WillByDefault(SaveArg<1>(&commonCpuComCheckResult));

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mMockSendStateMachine), std::move(mCyclRecvStateMachine)};

    SendContext context{{}, {}, {}};
    context.mCpuComResult = std::make_unique<uint8_t>();

    ASSERT_THAT(commonCpuComCheckResult(context), Eq(Event::Success));
}

TEST_F(ProtocolTest, commonCpuComCheckResult_must_return_Failure_if_response_Data_is_empty)
{
    std::function<Event(SendContext&)> commonCpuComCheckResult;

    ON_CALL(*mMockSendStateMachine, addState("cpuComCheckResult", _))
        .WillByDefault(SaveArg<1>(&commonCpuComCheckResult));

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mMockSendStateMachine), std::move(mCyclRecvStateMachine)};

    SendContext context{{}, {}, {}};
    auto mockResponse = std::make_unique<MockICpuComResponse>();

    ON_CALL(*mockResponse, wait_for(_)).WillByDefault(Return(std::future_status::ready));
    ON_CALL(*mockResponse, data()).WillByDefault(Return(std::vector<uint8_t>{}));

    context.mCpuComResponse = std::move(mockResponse);

    ASSERT_THAT(commonCpuComCheckResult(context), Eq(Event::Failure));
}

TEST_F(ProtocolTest, sendSpiSendData_must_return_Failure_if_Spi_failed_to_write_data)
{
    std::function<Event(SendContext&)> sendSpiSendData;

    ON_CALL(*mMockSendStateMachine, addState("spiSendData", _))
        .WillByDefault(SaveArg<1>(&sendSpiSendData));

    EXPECT_CALL(*m_spi, write(_, _)).WillRepeatedly(WithArg<1>(Invoke([](size_t size) {
        return std::make_pair(IODevice::Result::Success, size + 1);
    })));

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mMockSendStateMachine), std::move(mCyclRecvStateMachine)};
    SendContext context{{}, {}, {}};

    ASSERT_THAT(sendSpiSendData(context), Eq(Event::Failure));
}

TEST_F(ProtocolTest, sendSpiSendData_must_return_Failure_if_Spi_failed_to_write_checksum)
{
    std::function<Event(SendContext&)> sendSpiSendData;

    ON_CALL(*mMockSendStateMachine, addState("spiSendData", _))
        .WillByDefault(SaveArg<1>(&sendSpiSendData));

    {
        InSequence seq;

        // write data, success
        EXPECT_CALL(*m_spi, write(_, _)).WillOnce(WithArg<1>(Invoke([](size_t size) {
            return std::make_pair(IODevice::Result::Success, size);
        })));

        // write checksum, error
        EXPECT_CALL(*m_spi, write(_, _)).WillOnce(WithArg<1>(Invoke([](size_t size) {
            return std::make_pair(IODevice::Result::Error, size);
        })));
    }

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mMockSendStateMachine), std::move(mCyclRecvStateMachine)};
    SendContext context{{}, {}, {}};

    ASSERT_THAT(sendSpiSendData(context), Eq(Event::Failure));
}

TEST_F(ProtocolTest, sendSpiSendData_must_return_Failure_if_written_data_size_is_wrong)
{
    std::function<Event(SendContext&)> sendSpiSendData;

    ON_CALL(*mMockSendStateMachine, addState("spiSendData", _))
        .WillByDefault(SaveArg<1>(&sendSpiSendData));

    {
        InSequence seq;

        // write data, success
        EXPECT_CALL(*m_spi, write(_, _)).WillOnce(WithArg<1>(Invoke([](size_t size) {
            return std::make_pair(IODevice::Result::Success, size);
        })));

        // write checksum, error
        EXPECT_CALL(*m_spi, write(_, _)).WillOnce(WithArg<1>(Invoke([](size_t size) {
            return std::make_pair(IODevice::Result::Success, size + 1);
        })));
    }

    Protocol protocol{std::move(m_cpuCom), std::move(m_gpio), std::move(m_spi),
                      std::move(mMockSendStateMachine), std::move(mCyclRecvStateMachine)};
    SendContext context{{}, {}, {}};

    ASSERT_THAT(sendSpiSendData(context), Eq(Event::Failure));
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
