/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogValidator.h"

#include "TbonValidation.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

bool validateLogEntryParamTypes(const std::vector<TbonParameter>& data)
{
    const std::vector<TbonParamType> logEntryParamTypes = {
        TbonParamType::UINT8,       // type
        TbonParamType::UINT32_ARR,  // message
    };

    return validateTbonTypes(data, logEntryParamTypes);
}

bool validateMessageLength(const std::vector<TbonParameter>& data)
{
    constexpr int MESSAGE_INDEX = 1;

    // System log message should consist of at least 4 uint32 entries (16 bytes):
    // - Timestamp [63:32] bits
    // - Timestamp [31:0] bits
    // - Unique indentifier
    // - Extended indentifier
    // - Parameters (variable length, minimum 0, maximum 12)
    //
    // Maximum size of message array is 64.
    constexpr int MESSAGE_MIN_LENGTH = 16;
    constexpr int MESSAGE_MAX_LENGTH = 64;

    const auto messageDataSize = data[MESSAGE_INDEX].data.size();

    return MESSAGE_MIN_LENGTH <= messageDataSize && messageDataSize <= MESSAGE_MAX_LENGTH;
}

bool SystemLogValidator::isValid(const std::vector<TbonParameter>& data) const
{
    bool result = false;
    if (validateLogEntryParamTypes(data)) {
        result = validateMessageLength(data);
    }

    return result;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
