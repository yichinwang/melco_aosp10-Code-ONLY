/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransMessageParser.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

auto LargeDataTransMessageParser::parse(const std::vector<uint8_t>& data)
    -> std::vector<LargeDataTransMessage>
{
    return mParser.parse(data);
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
