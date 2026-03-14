/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LargeDataTransTypes.h"

#include "Pack.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {

bool operator==(const TransferID& first, const TransferID& second) { return first.id == second.id; }

std::vector<uint8_t> toByteArray(const TransferID& in)
{
    return pack(in.command, in.subcommand, in.id);
}

std::size_t fromByteArray(const std::vector<uint8_t>& in, TransferID& out)
{
    return std::distance(in.begin(), unpack(in, out.command, out.subcommand, out.id));
}

}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
