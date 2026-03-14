/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Tbon.h"

#include "EpmdLog.h"

static constexpr uint16_t CRC_SEED = 0xABBA;

static constexpr uint16_t TLV = 0x0;
static constexpr uint16_t SECURED_TLV = 0x1;

constexpr ssize_t MIN_ROOT_OBJECT_SIZE = 6;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static uint16_t calculateCcitt16(std::vector<uint8_t>::const_iterator begin,
                                 std::vector<uint8_t>::const_iterator end)
{
    uint16_t calculatedCrcValue = CRC_SEED;

    for (auto it = begin; it != end; it++) {
        uint8_t highByte = (uint8_t)(calculatedCrcValue >> 8);
        uint8_t lowByte = (uint8_t)(calculatedCrcValue & 0x00FF);

        uint8_t value = *it;
        value = (value ^ lowByte) & 0xFF;
        value = (value ^ ((value << 4) & 0xF0)) & 0xFF;
        lowByte = (highByte ^ ((value << 3) & 0xFC) ^ ((value >> 4) & 0xF)) & 0xFF;
        highByte = (value ^ ((value >> 5) & 0x7)) & 0xFF;
        calculatedCrcValue = ((highByte << 8) & 0xFF00) | (lowByte & 0xFF);
    }

    return calculatedCrcValue;
}

std::vector<uint8_t> fromRootObject(const std::vector<uint8_t>& bytes)
{
    return fromRootObject(std::cbegin(bytes), std::cend(bytes));
}

std::vector<uint8_t> fromRootObject(std::vector<uint8_t>::const_iterator begin,
                                    std::vector<uint8_t>::const_iterator end)
{
    // Object should have at least 2 bytes for format, 2 bytes for size and 2 bytes for CRC.
    //
    // Otherwise it is considered as empty
    const auto objectSize = std::distance(begin, end);

    if (objectSize < MIN_ROOT_OBJECT_SIZE) {
        MLOGW(LogId::Tbon_fromRootObject_emptyObject);
        return {};
    }

    const auto expectedSize = *(reinterpret_cast<const uint16_t*>(&*(begin + 2)));

    // size without TLV format and size field
    const auto actualSize = objectSize - 4;

    if (expectedSize != actualSize) {
        MLOGW(LogId::Tbon_fromRootObject_sizeMismatch, expectedSize, actualSize);
        return {};
    }

    const auto format = *(reinterpret_cast<const uint16_t*>(&*begin));

    uint16_t objectCrc = 0;

    if (format == SECURED_TLV) {
        objectCrc = *(reinterpret_cast<const uint16_t*>(&*(end - 2)));
    }
    else if (format == TLV) {
        MLOGW(LogId::Tbon_fromRootObject_unsecuredFormat);
        return {};
    }
    else {
        MLOGW(LogId::Tbon_fromRootObject_unexpectedFormat);
        return {};
    }

    const auto checksum = calculateCcitt16(begin, end - 2);

    if (checksum != objectCrc) {
        MLOGW(LogId::Tbon_fromRootObject_checksumMismatch, checksum, objectCrc);
        return {};
    }

    return std::vector(begin + 4, end - 2);
}

std::vector<std::vector<uint8_t>> fromRootObjects(std::vector<uint8_t>::const_iterator begin,
                                                  std::vector<uint8_t>::const_iterator end)
{
    std::vector<std::vector<uint8_t>> rootObjectsBytes;

    // Binary data should contain at least one root object.
    const auto objectSize = std::distance(begin, end);
    if (objectSize < MIN_ROOT_OBJECT_SIZE) {
        MLOGW(LogId::Tbon_fromRootObjects_emptyObject);
        return rootObjectsBytes;
    }

    while (begin != end) {
        const auto expectedSize = *(reinterpret_cast<const uint16_t*>(&*(begin + 2)));
        // 2 for TVL format, 2 for size
        const auto expectedDistance = expectedSize + 4;

        if (begin + expectedDistance > end) {
            MLOGW(LogId::Tbon_fromRootObjects_lengthExceedsEndOfData, expectedDistance,
                  std::distance(begin, end));
            break;
        }

        rootObjectsBytes.emplace_back(fromRootObject(begin, begin + expectedDistance));
        begin += expectedDistance;
    }

    return rootObjectsBytes;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<uint8_t> toRootObject(const std::vector<uint8_t>& bytes)
{
    std::vector<uint8_t> rootObjectBytes;

    // 2 bytes for format, 2 bytes for size and 2 bytes for CRC
    rootObjectBytes.reserve(bytes.size() + 6);

    const auto formatPtr = reinterpret_cast<const uint8_t*>(&SECURED_TLV);
    rootObjectBytes.insert(std::cend(rootObjectBytes), formatPtr, formatPtr + 2);

    // Number of bytes following length field (data size + 2 bytes for CRC)
    const uint16_t dataLength = bytes.size() + 2;
    const auto dataLengthPtr = reinterpret_cast<const uint8_t*>(&dataLength);
    rootObjectBytes.insert(std::cend(rootObjectBytes), dataLengthPtr, dataLengthPtr + 2);

    rootObjectBytes.insert(std::cend(rootObjectBytes), std::cbegin(bytes), std::cend(bytes));

    const auto checksum =
        calculateCcitt16(std::cbegin(rootObjectBytes), std::cend(rootObjectBytes));

    const auto checksumPtr = reinterpret_cast<const uint8_t*>(&checksum);
    rootObjectBytes.insert(std::cend(rootObjectBytes), checksumPtr, checksumPtr + 2);

    return rootObjectBytes;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

std::vector<TbonParameter> fromByteArray(const std::vector<uint8_t>& bytes)
{
    std::vector<TbonParameter> params;

    const auto itBegin = std::cbegin(bytes);
    const auto itEnd = std::cend(bytes);
    for (auto it = itBegin; it != itEnd;) {
        // check if there is at least 5 bytes of data available:
        // type(2 bytes) + lenght(2 bytes), data size can be 0
        if (it + 4 > itEnd) {
            MLOGW(LogId::Tbon_fromByteArray_dataExceedsEndOfArray, std::distance(itBegin, it + 4),
                  bytes.size());
            return {};
        }

        const auto type = *(reinterpret_cast<const TbonParamType*>(&*it));
        it += 2;

        const auto length = *(reinterpret_cast<const uint16_t*>(&*it));
        it += 2;

        // check if the length exceeds data size
        if (it + length > itEnd) {
            MLOGW(LogId::Tbon_fromByteArray_lengthExceedsEndOfArray,
                  std::distance(itBegin, it + length), bytes.size());
            return {};
        }

        params.emplace_back(type, std::vector<uint8_t>(it, it + length));

        it += length;
    }
    return params;
}

// LCOV_EXCL_START
uint16_t getParamSize(TbonParamType type, const std::vector<uint8_t>& data)
{
    uint16_t size = 0;

    switch (type) {
    case TbonParamType::BOOL:
    case TbonParamType::UINT8:
    case TbonParamType::UINT16:
    case TbonParamType::UINT32:
    case TbonParamType::UINT64:
    case TbonParamType::ENUM8:
    case TbonParamType::ENUM16:
        size = getSize(type);
        if (size != data.size()) {
            MLOGW(Tbon_getParamSize_sizeMismatch, size, data.size(), toString(type));
        }
        break;
    case TbonParamType::STRING:
    case TbonParamType::STRING_ARR:
    case TbonParamType::UINT8_ARR:
    case TbonParamType::UINT32_ARR:
    case TbonParamType::OBJECT:
        size = data.size();
        break;
    }

    return size;
}
// LCOV_EXCL_STOP

std::vector<uint8_t> toByteArray(const std::vector<TbonParameter>& params)
{
    std::vector<uint8_t> bytes;

    for (const auto& param : params) {
        const auto typePtr = reinterpret_cast<const uint8_t*>(&param.type);
        const auto length = getParamSize(param.type, param.data);
        const auto lengthPtr = reinterpret_cast<const uint8_t*>(&length);

        bytes.insert(std::cend(bytes), typePtr, typePtr + 2);
        bytes.insert(std::cend(bytes), lengthPtr, lengthPtr + 2);
        bytes.insert(std::cend(bytes), std::cbegin(param.data), std::cend(param.data));
    }

    return bytes;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
