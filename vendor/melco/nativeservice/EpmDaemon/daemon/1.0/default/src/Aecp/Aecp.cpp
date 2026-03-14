/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Aecp.h"
#include "AecpTimeoutControl.h"
#include "IAecpLogger.h"
#include "IAvtpSocket.h"
#include "ILoggingConfig.h"
#include "StartStopCommon.h"

#include "Defs.h"
#include "EpmdLog.h"

#include <algorithm>

#include <byteswap.h>

static constexpr uint64_t CONTROLLER_GUID = 0xecfa030087110000;

static constexpr uint16_t COMMAND_MASK = 0x7fff;

namespace {

constexpr uint8_t STATUS_IN_PROGRESS = 9;

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

// LCOV_EXCL_START
void bswap_Aecp(AecpHeader& header)
{
    header.controllerGuid = bswap_64(header.controllerGuid);
    header.sequenceId = bswap_16(header.sequenceId);
    header.flagCommand = bswap_16(header.flagCommand);
    header.descriptorType = bswap_16(header.descriptorType);
    header.descriptorIndex = bswap_16(header.descriptorIndex);
}  // LCOV_EXCL_STOP

uint16_t getCommandFromRaw(const uint16_t flagCommand) { return flagCommand & COMMAND_MASK; }

Aecp::Aecp(IAvtpSocket& avtpSocket,
           IAecpTimeoutControl& aecpTimeoutControl,
           IAecpTimeoutControl& aecpResponseTimeoutControl,
           const ILoggingConfig& loggingConfig,
           IAecpLogger& aecpLogger)
    : mSocket{avtpSocket}
    , mTimeoutControl{aecpTimeoutControl}
    , mResponseTimeoutControl{aecpResponseTimeoutControl}
    , mLoggingConfig{loggingConfig}
    , mAecpLogger{aecpLogger}
{
}

Aecp::~Aecp()
{
    mTimeoutControl.terminateAllTask();
    mResponseTimeoutControl.terminateAllTask();
}

bool Aecp::send(AecpHeader aecpHeader,
                const std::vector<uint8_t>& data,
                const std::chrono::milliseconds timeout,
                bool logResponse)
{
    bool result = false;

    const auto sequenceId = aecpHeader.sequenceId;
    const auto flagCommand = aecpHeader.flagCommand;
    std::vector<uint8_t> sendBuffer;

    // LCOV_EXCL_BR_START
    if (data.size() < MAX_RAW_SEND_SIZE && FULL_HEADER_SIZE + data.size() <= MAX_RAW_SEND_SIZE) {
        sendBuffer.reserve(sizeof(AecpHeader) + data.size());

        aecpHeader.controllerGuid = CONTROLLER_GUID;
        mTimeoutControl.createTask(aecpHeader.sequenceId, timeout,
                                   [this, aecpHeader]() { onTimeout(aecpHeader); });

        bswap_Aecp(aecpHeader);

        const auto headerPtr = reinterpret_cast<const uint8_t*>(&aecpHeader);
        sendBuffer.insert(std::cend(sendBuffer), headerPtr, headerPtr + sizeof(AecpHeader));

        sendBuffer.insert(std::cend(sendBuffer), std::cbegin(data), std::cend(data));

        if (mLoggingConfig.isLoggingEnabled()) {
            mAecpLogger.logOutcomingPacket(sendBuffer, aecpHeader);
            if (logResponse) {
                std::lock_guard<std::mutex> lock{mMutex};
                mResponseToLog.emplace(sequenceId);
            }
        }
        result = mSocket.send(sendBuffer);

        if (!result &&
            (flagCommand == START_STREAM_FLAG_COMMAND || flagCommand == STOP_STREAM_FLAG_COMMAND)) {
            // 'false' result means that command(packet) wasn't delivered to LAN9360, so there is no
            // reason to trigger 'onTimeout' when the timer exceeds.
            mTimeoutControl.terminateTask(sequenceId);
            mResponseTimeoutControl.terminateTask(sequenceId);
        }
    }
    else {
        MLOGW(LogId::Aecp_sendTooLargeData);  // LCOV_EXCL_LINE
    }
    // LCOV_EXCL_BR_STOP

    return result;
}

bool Aecp::send(AecpHeader aecpHeader,
                const std::vector<uint8_t>& data,
                const std::chrono::milliseconds defaultTimeout,
                const std::chrono::milliseconds responseTimeout,
                bool logResponse)
{
    mResponseTimeoutControl.createTask(aecpHeader.sequenceId, responseTimeout,
                                       [this, aecpHeader]() { onResponseTimeout(aecpHeader); });
    return send(aecpHeader, data, defaultTimeout, logResponse);
}

void Aecp::subscribe(uint16_t flagCommand, IAecpResponseHandler& listener)
{
    const std::lock_guard<std::mutex> lock{mMutex};

    if (mHandlers.count(flagCommand) == 0U) {
        mHandlers[flagCommand] = &listener;
    }
    else {
        MLOGW(LogId::Aecp_listenerExists, flagCommand);
    }
}

void Aecp::onReceive(uint8_t status, const std::vector<uint8_t>& data)
{
    if (data.size() < sizeof(AecpHeader)) {
        MLOGW(LogId::Aecp_invalidPacket, data.size());
        return;
    }

    AecpHeader header = {};

    std::copy_n(std::cbegin(data), sizeof(AecpHeader), reinterpret_cast<uint8_t*>(&header));

    bswap_Aecp(header);

    const auto flagCommand = getCommandFromRaw(header.flagCommand);

    if (status == STATUS_IN_PROGRESS) {
        MLOGI(LogId::Aecp_rescheduleTask, header.sequenceId);
        mTimeoutControl.rescheduleTask(header.sequenceId);
    }
    else {
        mTimeoutControl.terminateTask(header.sequenceId);
        mResponseTimeoutControl.terminateTask(header.sequenceId);
        if (mHandlers.count(flagCommand)) {
            std::vector<uint8_t> tlvData(std::cbegin(data) + sizeof(AecpHeader), std::cend(data));

            std::unique_lock<std::mutex> lock{mMutex};
            if (mResponseToLog.count(header.sequenceId)) {
                mAecpLogger.logIncomingPacket(data);
                mResponseToLog.erase(header.sequenceId);
            }
            lock.unlock();

            mHandlers[flagCommand]->onReceive(status, header, tlvData);
        }
        else {
            MLOGW(LogId::Aecp_noHandler, flagCommand);
        }
    }
}

void Aecp::onTimeout(AecpHeader header)
{
    MLOGI(LogId::Aecp_onTimeout, header.sequenceId);

    mResponseTimeoutControl.terminateTask(header.sequenceId);

    const auto key = getCommandFromRaw(header.flagCommand);
    if (mHandlers.count(key)) {
        mHandlers[header.flagCommand]->onTimeout(header);
    }
    else {
        MLOGW(LogId::Aecp_onTimeout_keyNotFound, key);
    }
}

void Aecp::onResponseTimeout(AecpHeader header)
{
    MLOGI(LogId::Aecp_onResponseTimeout, header.sequenceId);

    mTimeoutControl.terminateTask(header.sequenceId);

    const auto key = getCommandFromRaw(header.flagCommand);
    if (mHandlers.count(key)) {
        mHandlers[header.flagCommand]->onTimeout(header);
    }
    else {
        MLOGW(LogId::Aecp_onResponseTimeout_keyNotFound, key);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
