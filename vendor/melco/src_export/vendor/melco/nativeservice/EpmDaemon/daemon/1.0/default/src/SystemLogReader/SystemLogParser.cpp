/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogParser.h"

#include "SystemLogEntry.h"
#include "TbonParamType.h"
#include "TbonParameter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

SystemLogEntry SystemLogParser::parseLogMessage(const std::vector<TbonParameter>& params)
{
    constexpr int PARAMS_TYPE_INDEX = 0;
    constexpr int PARAMS_MESSAGE_INDEX = 1;

    constexpr int MESSAGE_TIMESTAMP_MSB_INDEX = 0;
    constexpr int MESSAGE_TIMESTAMP_LSB_INDEX = 1;
    constexpr int MESSAGE_UNIQUE_IDENTIFIER_INDEX = 2;
    constexpr int MESSAGE_DATA_START_INDEX = 3;

    SystemLogEntry systemLogEntry;

    systemLogEntry.type = tbon_toUint8(params[PARAMS_TYPE_INDEX].data);

    const auto message = tbon_toUint32Arr(params[PARAMS_MESSAGE_INDEX].data);

    systemLogEntry.timestamp = (static_cast<uint64_t>(message[MESSAGE_TIMESTAMP_MSB_INDEX]) << 32) |
                               (message[MESSAGE_TIMESTAMP_LSB_INDEX] & 0xffffffffL);

    systemLogEntry.uniqueIdentifier = message[MESSAGE_UNIQUE_IDENTIFIER_INDEX];

    // skip non-parameter data of message
    systemLogEntry.data =
        std::vector<uint32_t>(std::cbegin(message) + MESSAGE_DATA_START_INDEX, std::cend(message));

    return systemLogEntry;
}  // LCOV_EXCL_LINE

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
