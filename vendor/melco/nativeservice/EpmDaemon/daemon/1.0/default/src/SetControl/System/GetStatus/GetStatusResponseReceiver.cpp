/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponseReceiver.h"

#include "AecpHeader.h"
#include "EAppAndCfgId.h"
#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "ELogFileState.h"
#include "EpmdLog.h"
#include "GetStatusResponse.h"
#include "IGetStatusResponseListener.h"
#include "ILoggingConfig.h"
#include "ITbonResponseValidator.h"
#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"
#include "Util.h"

#include <algorithm>
#include <byteswap.h>
#include <iomanip>
#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

GetStatusResponseReceiver::GetStatusResponseReceiver(const ITbonResponseValidator& validator,
                                                     const ILoggingConfig& loggingConfig)
    : mValidator(validator)
    , mLoggingConfig(loggingConfig)
{
}

GetStatusResponse createResponseObject(const std::vector<TbonParameter>& object)
{
    constexpr uint8_t IDX_RESP_ACTIVE_EXEC{0};
    constexpr uint8_t IDX_RESP_CHIP_NAME{1};
    constexpr uint8_t IDX_RESP_APP_CFG_ID{2};
    constexpr uint8_t IDX_DEVICE_RESET_REASON{3};
    constexpr uint8_t IDX_UPTIME{4};
    constexpr uint8_t IDX_MAX_LOG_SIZE{5};
    constexpr uint8_t IDX_CUR_LOG_SIZE{6};
    constexpr uint8_t IDX_LOG_FILE_STATE{7};
    return GetStatusResponse{
        .activeExcecutable = tbon_toString(object[IDX_RESP_ACTIVE_EXEC].data),
        .chipRevision = tbon_toString(object[IDX_RESP_CHIP_NAME].data),
        .identifiers = tbon_toStringArray(object[IDX_RESP_APP_CFG_ID].data),
        .deviceResetReason = tbon_toEnum8<EDeviceResetReason>(object[IDX_DEVICE_RESET_REASON].data),
        .uptime = tbon_toUint64(object[IDX_UPTIME].data),
        .maxSizeOfSystemLog = tbon_toUint32(object[IDX_MAX_LOG_SIZE].data),
        .curSizeOfSystemLog = tbon_toUint32(object[IDX_CUR_LOG_SIZE].data),
        .logFileState = tbon_toEnum8<ELogFileState>(object[IDX_LOG_FILE_STATE].data),
    };
}

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this unit uses functions
// and methods that cannot be mocked and tested.

static void updateRootData(std::vector<uint8_t>& tlvData)
{
    static constexpr size_t FIRST_STR_BEGIN = 21;
    static constexpr size_t ERROR_PACKET_SIZE = 32;
    static constexpr AecpHeader aecpHeader{.descriptorType = 0x1a00, .descriptorIndex = 0x0000};
    const auto headerPtr = reinterpret_cast<const uint8_t*>(&(aecpHeader.descriptorType));

    if (tlvData.size() > ERROR_PACKET_SIZE) {
        // Set an iterator to the length fields of the first string which should be logged
        auto eraseBegins = std::begin(tlvData) + FIRST_STR_BEGIN;
        auto length = *(reinterpret_cast<const uint16_t*>(&*eraseBegins));

        // Skip the first string and set iterator to the data which will be skipped
        // + 2 bytes where actual length value is stored
        eraseBegins += length + 2;

        // Get the length of the second string which should be skipped
        // The current iterator points to the Parameter Type field, which is 2 bytes,
        // so skip these 2 bytes and get the length
        length = *(reinterpret_cast<const uint16_t*>(&*(eraseBegins + 2)));

        // length of the string + Parameter Type + Length bytes
        auto eraseEnds = eraseBegins + length + 4;

        // eraseEnds now points to the Parameter type field of the second object which should be
        // skipped Get the its length
        length = *(reinterpret_cast<const uint16_t*>(&*(eraseEnds + 2)));
        eraseEnds += length + 4;

        tlvData.erase(eraseBegins, eraseEnds);
    }

    tlvData.insert(std::cbegin(tlvData), headerPtr,
                   headerPtr + sizeof(aecpHeader.descriptorType) +
                       sizeof(aecpHeader.descriptorIndex));
}

// LCOV_EXCL_STOP

void GetStatusResponseReceiver::onResponse(const std::vector<TbonParameter>& data)
{
    if (mValidator.isValid(data)) {
        const auto sequenceId = tbon_toUint16(data[3].data);
        MLOGI(LogId::GetStatusResponseReceiver_onReceive, sequenceId);

        // LCOV_EXCL_START
        if (mLoggingConfig.isLoggingEnabled()) {
            logIncomingPacket(data);
        }
        // LCOV_EXCL_STOP

        std::lock_guard<std::mutex> lock{mMutex};
        if (mListeners.count(sequenceId)) {
            handleResponse(sequenceId, data);
            mListeners.erase(sequenceId);
        }
        else {
            MLOGW(LogId::GetStatusResponseReceiver_onReceive_invalidSequenceId, sequenceId);
        }
    }
    else {
        MLOGW(LogId::GetStatusResponseReceiver_onReceive_invalidResponseContent);
    }
}

void GetStatusResponseReceiver::logIncomingPacket(const std::vector<TbonParameter>& data) const
{
    static constexpr size_t LOWER_LIMIT{0};
    static constexpr size_t MAX_PACKET_SIZE{69};
    auto rootObj = toRootObject(toByteArray(data));
    updateRootData(rootObj);
    const size_t upperLimit = std::min(rootObj.size(), MAX_PACKET_SIZE);

    outputBuffer(std::cbegin(rootObj) + LOWER_LIMIT, std::cbegin(rootObj) + upperLimit,
                 LogId::GetStatusResponseReceiver_packetLogging_data);
}

void GetStatusResponseReceiver::handleResponse(uint16_t sequenceId,
                                               const std::vector<TbonParameter>& data) const
{
    constexpr int IDX_GS_RESPONSE_TYPE{1};
    constexpr int IDX_GS_RESPONSE_BODY{2};

    const auto object = fromByteArray(data[IDX_GS_RESPONSE_BODY].data);
    const auto result = tbon_toEnum8<TbonResponse>(data[IDX_GS_RESPONSE_TYPE].data);
    auto listener = mListeners.at(sequenceId);
    if (result == TbonResponse::RESULT) {
        auto response = createResponseObject(object);
        listener->onGetStatusResponse(sequenceId, response);
    }
    else if (result == TbonResponse::ERROR) {
        constexpr uint8_t IDX_ERROR_CODE{0};
        auto gsResultErrorCode = tbon_toEnum8<EErrorCode>(object[IDX_ERROR_CODE].data);
        listener->onGetStatusError(sequenceId, gsResultErrorCode);
    }
    // LCOV_EXCL_START
    else {
        MLOGW(LogId::GetStatusResponseReceiver_onReceive_invalidResultType);
    }
    // LCOV_EXCL_STOP
}

void GetStatusResponseReceiver::onTimeout(uint16_t sequenceId)
{
    std::lock_guard<std::mutex> lock{mMutex};
    if (mListeners.count(sequenceId)) {
        MLOGI(LogId::GetStatusResponseReceiver_onTimeout, sequenceId);
        mListeners[sequenceId]->onGetStatusTimeout(sequenceId);
        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::GetStatusResponseReceiver_onTimeoutListenerIsNotRegistered, sequenceId);
    }
}

void GetStatusResponseReceiver::onCommonError(uint16_t sequenceId, EErrorCode error)
{
    std::lock_guard<std::mutex> lock{mMutex};
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onGetStatusError(sequenceId, error);
        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::GetStatusResponseReceiver_onCommonError_No_Listener, sequenceId);
    }
}

void GetStatusResponseReceiver::registerListener(
    uint16_t sequenceId,
    std::shared_ptr<IGetStatusResponseListener> listener)
{
    std::lock_guard<std::mutex> lock{mMutex};
    mListeners[sequenceId] = listener;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
