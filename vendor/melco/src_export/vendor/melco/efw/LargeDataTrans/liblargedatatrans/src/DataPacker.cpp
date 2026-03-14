/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataPacker.h"

#include <Pack.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace impl {

auto DataPacker::pack(TransferID transferID, uint32_t dataSize, uint16_t intervalCount) const
    -> std::vector<uint8_t>
{
    return common::pack(transferID, dataSize, intervalCount);
}

auto DataPacker::pack(TransferID transferID,
                      const std::vector<uint8_t>& data,
                      uint16_t splitSize) const -> std::vector<uint8_t>
{
    return common::pack(transferID, data, splitSize);
}

auto DataPacker::pack(TransferID transferID) const -> std::vector<uint8_t>
{
    return common::pack(transferID);
}

auto DataPacker::unpack(const std::vector<uint8_t>& data,
                        TransferID& transferID,
                        RequestResult& requestResult) const -> std::vector<uint8_t>::const_iterator
{
    return common::unpack(data, transferID, requestResult);
}

auto DataPacker::unpack(const std::vector<uint8_t>& data,
                        TransferID& transferID,
                        std::vector<uint8_t>& cyclicData,
                        CyclicReceiveCallbackStatus& status) const
    -> std::vector<uint8_t>::const_iterator
{
    return common::unpack(data, transferID, cyclicData, status);
}

}  // namespace impl
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
