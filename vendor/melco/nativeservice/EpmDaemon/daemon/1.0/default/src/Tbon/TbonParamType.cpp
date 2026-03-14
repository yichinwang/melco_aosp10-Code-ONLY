/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TbonParamType.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

// LCOV_EXCL_START
const char* toString(TbonParamType paramType)
{
    const char* str = "UNKNOWN";

    switch (paramType) {
    case TbonParamType::BOOL:
        str = "BOOL";
        break;
    case TbonParamType::UINT8:
        str = "UINT8";
        break;
    case TbonParamType::UINT16:
        str = "UINT16";
        break;
    case TbonParamType::UINT32:
        str = "UINT32";
        break;
    case TbonParamType::UINT64:
        str = "UINT64";
        break;
    case TbonParamType::ENUM8:
        str = "ENUM8";
        break;
    case TbonParamType::ENUM16:
        str = "ENUM16";
        break;
    case TbonParamType::STRING:
        str = "STRING";
        break;
    case TbonParamType::UINT8_ARR:
        str = "UINT8_ARR";
        break;
    case TbonParamType::UINT32_ARR:
        str = "UINT32_ARR";
        break;
    case TbonParamType::OBJECT:
        str = "OBJECT";
        break;
    default:
        // do nothing, str is already set to UNKNOWN
        break;
    }

    return str;
}
// LCOV_EXCL_STOP

uint16_t getSize(TbonParamType paramType)
{
    uint16_t size = 0;

    switch (paramType) {
    case TbonParamType::BOOL:
        size = 1;
        break;
    case TbonParamType::UINT8:
        size = 1;
        break;
    case TbonParamType::UINT16:
        size = 2;
        break;
    case TbonParamType::UINT32:
        size = 4;
        break;
    case TbonParamType::UINT64:
        size = 8;
        break;
    case TbonParamType::ENUM8:
        size = 1;
        break;
    case TbonParamType::ENUM16:
        size = 2;
        break;
    default:
        // do nothing, 0 will be returned for unknown type
        break;
    }

    return size;
}

bool tbon_toBool(const std::vector<uint8_t>& data) { return data[0] != 0; }

uint8_t tbon_toUint8(const std::vector<uint8_t>& data) { return data[0]; }

uint16_t tbon_toUint16(const std::vector<uint8_t>& data)
{
    return *(reinterpret_cast<const uint16_t*>(data.data()));
}
uint32_t tbon_toUint32(const std::vector<uint8_t>& data)
{
    return *(reinterpret_cast<const uint32_t*>(data.data()));
}

uint64_t tbon_toUint64(const std::vector<uint8_t>& data)
{
    return *(reinterpret_cast<const uint64_t*>(data.data()));
}

std::string tbon_toString(const std::vector<uint8_t>& data)
{
    // When string object is conscruted from iterator range, null terminator is
    // automatically added to the end of string, so there is no need include
    // null terminator from received data.
    //
    // Futhermore, two null terminators cause bugs when string is being printed
    // and can even crash the process when such string is being transfered via IPC!
    return std::string{std::cbegin(data), std::cend(data) - 1};
}

std::vector<std::string> tbon_toStringArray(const std::vector<uint8_t>& data)
{
    std::vector<std::string> result;
    auto first = std::begin(data);
    auto last = std::cend(data);
    while (first < last) {
        auto pos = std::find(first, last, 0);
        if (pos != last) {  // LCOV_EXCL_BR_LINE - infinity loop will be if 0 not found
            result.push_back(std::string(first, pos));
            first = pos + 1;
        }
    }
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint32_t> tbon_toUint32Arr(const std::vector<uint8_t>& data)
{
    std::vector<uint32_t> result(data.size() / sizeof(uint32_t));
    memcpy(result.data(), data.data(), data.size());
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint8_t> tbon_fromBool(bool val) { return std::vector<uint8_t>{val}; }

std::vector<uint8_t> tbon_fromUint8(uint8_t val) { return std::vector<uint8_t>{val}; }

std::vector<uint8_t> tbon_fromUint16(uint16_t val)
{
    const auto valPtr = reinterpret_cast<const uint8_t*>(&val);
    return std::vector<uint8_t>(valPtr, valPtr + sizeof(val));
}

std::vector<uint8_t> tbon_fromUint32(uint32_t val)
{
    const auto valPtr = reinterpret_cast<const uint8_t*>(&val);
    return std::vector<uint8_t>(valPtr, valPtr + sizeof(val));
}

std::vector<uint8_t> tbon_fromUint64(uint64_t val)
{
    const auto valPtr = reinterpret_cast<const uint8_t*>(&val);
    return std::vector<uint8_t>(valPtr, valPtr + sizeof(val));
}

std::vector<uint8_t> tbon_fromEnum8(uint8_t val) { return tbon_fromUint8(val); }

std::vector<uint8_t> tbon_fromEnum16(uint16_t val) { return tbon_fromUint16(val); }

std::vector<uint8_t> tbon_fromString(const std::string& val)
{
    // +1 for null terminator
    std::vector<uint8_t> bytes(val.size() + 1, 0);
    std::copy(std::cbegin(val), std::cend(val), std::begin(bytes));
    return bytes;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint8_t> tbon_fromUint32Arr(const std::vector<uint32_t>& val)
{
    const auto sizeInBytes = val.size() * sizeof(uint32_t);
    std::vector<uint8_t> result(sizeInBytes);
    memcpy(result.data(), val.data(), sizeInBytes);
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint8_t> tbon_fromStringArr(const std::vector<std::string>& val)
{
    size_t sizeInBytes{0};
    for (const auto& str : val) {
        // +1 for null terminator
        sizeInBytes += str.size() + 1;
    }
    std::vector<uint8_t> result(sizeInBytes, 0);
    auto currentPos = std::begin(result);
    for (const auto& str : val) {
        currentPos = std::copy(str.c_str(), str.c_str() + str.length() + 1, currentPos);
    }
    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
