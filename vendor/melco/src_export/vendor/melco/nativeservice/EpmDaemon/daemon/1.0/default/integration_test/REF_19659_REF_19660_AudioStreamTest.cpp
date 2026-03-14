/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "AvtpHeader.h"
#include "StartStopCommon.h"

#include "IntegrationTestUtils.h"

#include <chrono>
#include <iostream>

using testing::DoAll;
using testing::SaveArg;

namespace {
using namespace std::chrono_literals;
constexpr auto AECP_RESPONSE_TIMEOUT = 10000ms;
}  // namespace

static constexpr AecpHeader startStreamHeader = {
    .sequenceId = 0,
    .flagCommand = START_STREAM_FLAG_COMMAND,
    .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
    .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
};

static constexpr AecpHeader stopStreamHeader = {
    .sequenceId = 0,
    .flagCommand = STOP_STREAM_FLAG_COMMAND,
    .descriptorType = AAF_TALKER_DESCRIPTOR_TYPE,
    .descriptorIndex = AAF_TALKER_DESCRIPTOR_INDEX,
};

class REF_19659_REF_19660_AudioStreamTest : public EpmdIntegrationTest {
public:
    std::function<void()> timeoutTask;
};

TEST_F(REF_19659_REF_19660_AudioStreamTest, start_success)
{
    const auto requestPacket = prepareRequestPacket(startStreamHeader);
    const auto responsePacket = prepareResponsePacket(avtpStatusNoError, startStreamHeader);
    pushResponse(responsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock, onStartAudioStreamResult(EStartStopStreamResult::NO_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->startAudioStream();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, start_badAvtpStatus)
{
    const uint16_t avtpStatusError = 1;

    const auto requestPacket = prepareRequestPacket(startStreamHeader);
    const auto responsePacket = prepareResponsePacket(avtpStatusError, startStreamHeader);
    pushResponse(responsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->startAudioStream();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, start_timeout)
{
    const auto requestPacket = prepareRequestPacket(startStreamHeader);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(aecpTimeoutControl, createTask_rvr(0, AECP_TIMEOUT, _))
            .WillOnce(testing::SaveArg<2>(&timeoutTask));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->startAudioStream();

    timeoutTask();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, start_responseTimeout)
{
    const auto requestPacket = prepareRequestPacket(startStreamHeader);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(aecpResponseTimeoutControl, createTask_rvr(0, AECP_RESPONSE_TIMEOUT, _))
            .WillOnce(testing::SaveArg<2>(&timeoutTask));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStartAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->startAudioStream();

    timeoutTask();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, stop_success)
{
    const auto requestPacket = prepareRequestPacket(stopStreamHeader);
    const auto responsePacket = prepareResponsePacket(avtpStatusNoError, stopStreamHeader);
    pushResponse(responsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock, onStopAudioStreamResult(EStartStopStreamResult::NO_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->stopAudioStream();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, stop_badAvtpStatus)
{
    const uint16_t avtpStatusError = 1;

    const auto requestPacket = prepareRequestPacket(stopStreamHeader);
    const auto responsePacket = prepareResponsePacket(avtpStatusError, stopStreamHeader);
    pushResponse(responsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->stopAudioStream();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, stop_timeout)
{
    const auto requestPacket = prepareRequestPacket(stopStreamHeader);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(aecpTimeoutControl, createTask_rvr(0, AECP_TIMEOUT, _))
            .WillOnce(testing::SaveArg<2>(&timeoutTask));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->stopAudioStream();

    timeoutTask();
}

TEST_F(REF_19659_REF_19660_AudioStreamTest, stop_responseTimeout)
{
    const auto requestPacket = prepareRequestPacket(stopStreamHeader);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(aecpResponseTimeoutControl, createTask_rvr(0, AECP_RESPONSE_TIMEOUT, _))
            .WillOnce(testing::SaveArg<2>(&timeoutTask));
        EXPECT_CALL(avtpSocket, send(requestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onStopAudioStreamResult(EStartStopStreamResult::LAN9360_RESPONSES_ERROR))
            .Times(1);
    }

    service->connect(interfaceName, callbackMock);
    service->stopAudioStream();

    timeoutTask();
}
