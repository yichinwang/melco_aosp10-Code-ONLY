/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AecpLogger.h"

#include "AecpHeader.h"
#include "EpmdLog.h"
#include "Util.h"

#include <algorithm>
#include <byteswap.h>
#include <iomanip>
#include <sstream>

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this unit uses functions
// and methods that cannot be mocked and tested.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static uint16_t convertToUInt16t(const std::vector<uint8_t>::const_iterator pos)
{
    const auto d1 = *pos;
    const auto d2 = *(pos + 1);

    return ((uint16_t)d2 << 8) | d1;
}

static bool isSentWriteCommand(const std::vector<uint8_t>& data, const AecpHeader& header)
{
    // The minimal size for WRITE command
    static constexpr size_t WRITE_COMMAND_SIZE = 56U;
    // For a write command the descriptor index and method id are in the same place in the packet
    static constexpr size_t METHOD_ID_POSITION = 24U;
    static constexpr uint16_t WRITE_DESC_INDEX = 0x0001;
    static constexpr uint16_t WRITE_METHOD_ID = 0x0003;

    const auto descriptorIndex = bswap_16(header.descriptorIndex);
    bool result = false;

    if (data.size() >= WRITE_COMMAND_SIZE) {
        result = WRITE_DESC_INDEX == descriptorIndex;
        // Get a methodId from the packet
        const uint16_t METHOD_ID = convertToUInt16t(std::cbegin(data) + METHOD_ID_POSITION);
        result &= (METHOD_ID == WRITE_METHOD_ID);
    }

    return result;
}

static bool isReceivedWriteCommand(const std::vector<uint8_t>& data)
{
    static constexpr size_t WRITE_COMMAND_MIN_SIZE = 55;
    static constexpr size_t DESC_INDEX_POSITION = 14;
    static constexpr size_t METHOD_ID_POSITION = 20;
    static constexpr uint16_t WRITE_DESC_INDEX = 0x0001;
    static constexpr uint16_t WRITE_METHOD_ID = 0x0003;

    bool result = false;

    if (data.size() >= WRITE_COMMAND_MIN_SIZE) {
        const uint16_t DESC_INDEX = convertToUInt16t(std::cbegin(data) + DESC_INDEX_POSITION);
        result = DESC_INDEX == WRITE_DESC_INDEX;

        if (result) {
            const uint16_t METHOD_ID = convertToUInt16t(std::cbegin(data) + METHOD_ID_POSITION);
            result &= (METHOD_ID == WRITE_METHOD_ID);
        }
    }

    return result;
}

static bool isReadCommand(const std::vector<uint8_t>& data, const AecpHeader& header)
{
    static constexpr size_t READ_COMMAND_SIZE = 58;
    static constexpr size_t METHOD_ID_POSITION = 24U;
    static constexpr uint16_t READ_DESC_INDEX = 0x0001;
    static constexpr uint16_t READ_METHOD_ID = 0x0002;

    bool result = false;

    if (data.size() >= READ_COMMAND_SIZE) {
        const auto descriptorIndex = bswap_16(header.descriptorIndex);
        result = READ_DESC_INDEX == descriptorIndex;
        // Get a methodId from the packet
        const uint16_t METHOD_ID = convertToUInt16t(std::cbegin(data) + METHOD_ID_POSITION);
        result &= (METHOD_ID == READ_METHOD_ID);
    }
    return result;
}

static bool isReadMetaInfoCommand(const std::vector<uint8_t>& data, const AecpHeader& header)
{
    static constexpr size_t READ_META_INFO_SIZE = 32;
    static constexpr size_t METHOD_ID_POSITION = 24U;
    static constexpr uint16_t SYSTEM_COMMAND_DESC_INDEX = 0;
    static constexpr uint16_t READ_META_INFO_METHOD_ID = 0x0001;

    const auto descriptorIndex = bswap_16(header.descriptorIndex);
    bool result = false;

    if (data.size() >= READ_META_INFO_SIZE) {
        result = SYSTEM_COMMAND_DESC_INDEX == descriptorIndex;
        const uint16_t METHOD_ID = convertToUInt16t(std::cbegin(data) + METHOD_ID_POSITION);
        result &= (METHOD_ID == READ_META_INFO_METHOD_ID);
    }

    return result;
}

static bool isGetCountersCommands(const std::vector<uint8_t>& data, const AecpHeader& header)
{
    // A check condition for AVNU counters
    static constexpr uint16_t GET_AVNU_COUNTERS_FLAG_COMMAND = 0x0029;
    // Check conditions for GetCounters command
    static constexpr size_t GET_COUNTERS_SIZE = 68;
    static constexpr size_t METHOD_ID_POSITION = 24;
    static constexpr uint16_t COMO_ACCESS_DESCRIPTOR_INDEX = 0x0002;
    static constexpr uint16_t COMO_ACCESS_METHOD_ID = 0x0007;

    const auto descriptorIndex = bswap_16(header.descriptorIndex);
    // As COMMAND_TYPE is unique for all AVNU counters, it can be used to identify them
    bool result = GET_AVNU_COUNTERS_FLAG_COMMAND == bswap_16(header.flagCommand);

    if (!result && data.size() == GET_COUNTERS_SIZE) {
        result = COMO_ACCESS_DESCRIPTOR_INDEX == descriptorIndex;
        const uint16_t METHOD_ID = convertToUInt16t(std::cbegin(data) + METHOD_ID_POSITION);
        result &= (METHOD_ID == COMO_ACCESS_METHOD_ID);
    }

    return result;
}

void AecpLogger::logOutcomingPacket(const std::vector<uint8_t>& buffer, const AecpHeader& header)
{
    // According to the System Documentation, for a write command the written data should be skipped
    // for logging (excepting 4 first bytes for the first and the last packet). As AECP doesn't
    // control write process, the logging of the data bytes are performed by the corresponding unit.
    // So at this point we just skip the data bytes.
    static constexpr size_t WRITE_COMMAND_DATA_BEGINS{48};

    static constexpr size_t LOGGING_BEGINS{12};

    static constexpr size_t TAIL_BYTES_LEFT{8};

    // According to the System Documentation, the maximum amout of bytes to log is 100
    const size_t upperLimit = std::min(buffer.size(), static_cast<size_t>(100) + LOGGING_BEGINS);

    std::stringstream ss;
    ss << std::hex << std::setfill('0');
    if (isGetCountersCommands(buffer, header) || isReadCommand(buffer, header) ||
        isReadMetaInfoCommand(buffer, header)) {
        // According to the System Documentation, (FileAccess, Read), (System, ReadMetaInfo)
        // and GetCounters(AVNU and ComoAccess) commands aren't logged
        return;
    }

    if (isSentWriteCommand(buffer, header)) {
        if (mWriteCommandIsLogged) {
            mWriteCommandIsLogged = false;

            outputBuffer(std::cbegin(buffer) + LOGGING_BEGINS,
                         std::cbegin(buffer) + WRITE_COMMAND_DATA_BEGINS,
                         LogId::AecpLogger_logOutcomingPacket_data);

            // Output the data for write command
            outputBuffer(std::cbegin(mWriteCommandData), std::cend(mWriteCommandData),
                         LogId::AecpLogger_logOutcomingPacket_data);

            // Log the tail bytes
            for (auto i = (std::crbegin(buffer) + TAIL_BYTES_LEFT).base(); i != std::cend(buffer);
                 ++i) {
                ss << "0x" << std::setw(2) << static_cast<int>(*i) << " ";
            }
            MLOGI(LogId::AecpLogger_logOutcomingPacket_data, ss.str().c_str());
        }
    }
    else {
        outputBuffer(std::cbegin(buffer) + LOGGING_BEGINS, std::cbegin(buffer) + upperLimit,
                     LogId::AecpLogger_logOutcomingPacket_data);
    }
}

void AecpLogger::logIncomingPacket(const std::vector<uint8_t>& data)
{
    // Skip controllerGuid, sequenceId, flagCommand
    static constexpr size_t LOWER_LIMIT{12};
    const size_t MAX_LOGGING_SIZE = isReceivedWriteCommand(data) ? 48 : 100;
    const size_t UPPER_LIMIT = std::min(data.size(), MAX_LOGGING_SIZE + LOWER_LIMIT);
    outputBuffer(std::cbegin(data) + LOWER_LIMIT, std::cbegin(data) + UPPER_LIMIT,
                 LogId::AecpLogger_logIncomingPacket_data);
}

void AecpLogger::writeCommandLogging(bool isLogged, const std::vector<uint8_t>& data)
{
    mWriteCommandIsLogged = isLogged;
    mWriteCommandData = data;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
