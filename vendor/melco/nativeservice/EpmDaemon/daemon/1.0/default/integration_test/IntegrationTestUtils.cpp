/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IntegrationTestUtils.h"

#include "AecpHeader.h"
#include "AvtpHeader.h"
#include "Tbon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr uint64_t CONTROLLER_GUID = 0xecfa030087110000;

static void bswap_Aecp(AecpHeader& header)
{
    header.controllerGuid = bswap_64(header.controllerGuid);
    header.sequenceId = bswap_16(header.sequenceId);
    header.flagCommand = bswap_16(header.flagCommand);
    header.descriptorType = bswap_16(header.descriptorType);
    header.descriptorIndex = bswap_16(header.descriptorIndex);
}

std::vector<uint8_t> prepareRequestPacket(AecpHeader aecpHeader, const std::vector<uint8_t>& data)
{
    std::vector<uint8_t> packetBytes;

    aecpHeader.controllerGuid = CONTROLLER_GUID;

    bswap_Aecp(aecpHeader);

    const auto aecpHeaderPtr = reinterpret_cast<const uint8_t*>(&aecpHeader);

    packetBytes.insert(std::cend(packetBytes), aecpHeaderPtr, aecpHeaderPtr + sizeof(AecpHeader));

    packetBytes.insert(std::cend(packetBytes), std::cbegin(data), std::cend(data));

    return packetBytes;
}

std::vector<uint8_t> prepareResponsePacket(uint16_t avtpStatus,
                                           AecpHeader aecpHeader,
                                           const std::vector<uint8_t>& data)
{
    std::vector<uint8_t> packetBytes;

    const AvtpHeader avtpHeader = {
        .statusLength = bswap_16(avtpStatus << 11),
    };
    aecpHeader.controllerGuid = CONTROLLER_GUID;

    bswap_Aecp(aecpHeader);

    const auto avtpHeaderPtr = reinterpret_cast<const uint8_t*>(&avtpHeader);
    const auto aecpHeaderPtr = reinterpret_cast<const uint8_t*>(&aecpHeader);

    packetBytes.insert(std::cend(packetBytes), avtpHeaderPtr, avtpHeaderPtr + sizeof(AvtpHeader));
    packetBytes.insert(std::cend(packetBytes), aecpHeaderPtr, aecpHeaderPtr + sizeof(AecpHeader));

    packetBytes.insert(std::cend(packetBytes), std::cbegin(data), std::cend(data));

    return packetBytes;
}

std::vector<uint8_t> prepareSetControlRequestPacket(uint16_t descriptorIndex,
                                                    uint16_t sequenceId,
                                                    std::vector<TbonParameter> tbonData)
{
    tbonData.emplace_back(TbonParamType::UINT16, tbon_fromUint16(sequenceId));

    const auto tbonObjectBytes = toByteArray(tbonData);
    const auto tbonRootObjectBytes = toRootObject(tbonObjectBytes);

    return prepareRequestPacket(
        {
            .flagCommand = CONTROL_FLAG_COMMAND,
            .descriptorType = CONTROL_DESCRIPTOR,
            .descriptorIndex = descriptorIndex,
            .sequenceId = sequenceId,
        },
        tbonRootObjectBytes);
}

std::vector<uint8_t> prepareSetControlResponsePacket(uint16_t avtpStatus,
                                                     uint16_t descriptorIndex,
                                                     uint16_t sequenceId,
                                                     std::vector<TbonParameter> tbonData)
{
    tbonData.emplace_back(TbonParamType::UINT16, tbon_fromUint16(sequenceId));

    const auto tbonObjectBytes = toByteArray(tbonData);
    const auto tbonRootObjectBytes = toRootObject(tbonObjectBytes);

    return prepareResponsePacket(avtpStatus,
                                 {
                                     .flagCommand = CONTROL_FLAG_COMMAND,
                                     .descriptorIndex = descriptorIndex,
                                     .sequenceId = sequenceId,
                                 },
                                 tbonRootObjectBytes);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
