/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/MessageConverters/BitOrderConverter.h"
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint32_t BITS_IN_BYTE = 8;
}

uint16_t BitOrderConverter::getValueByBits(uint16_t inputValue, uint32_t from, uint32_t to)
{
    uint32_t res = from - to;
    if (!(res > from || res < 1)) {
        res = res + 1;
    }
    uint16_t mask = ~(0xFFFF >> res);
    mask >>= (sizeof(uint16_t) * BITS_IN_BYTE - (from + 1));
    return ((inputValue & mask) >> to);
}

uint16_t BitOrderConverter::changeBitsOrder(uint16_t inputValue, uint32_t bits)
{
    uint16_t result = inputValue;
    if (bits > (sizeof(uint8_t)) * BITS_IN_BYTE) {
        result = getValueByBits(inputValue, bits - 1, BITS_IN_BYTE) +
                 (getValueByBits(inputValue, BITS_IN_BYTE - 1, 0) << (bits - BITS_IN_BYTE));
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
