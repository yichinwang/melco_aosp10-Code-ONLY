/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvtpParser.h"

#include "AvtpHeader.h"
#include "IAvtpListener.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

AvtpParser::AvtpParser(IAvtpListener& listener)
    : mListener{listener}
{
}

void AvtpParser::onReceive(const std::vector<uint8_t>& avtpPacket)
{
    if (avtpPacket.size() > sizeof(AvtpHeader)) {
        AvtpHeader header = {};
        std::copy_n(std::cbegin(avtpPacket), sizeof(AvtpHeader),
                    reinterpret_cast<uint8_t*>(&header));

        // Pass status from AVTP header and data without header to the client.
        std::vector<uint8_t> data(std::cbegin(avtpPacket) + sizeof(AvtpHeader),
                                  std::cend(avtpPacket));

        // Status is stored in the first five bits of statusLength field.
        uint8_t status = bswap_16(header.statusLength) >> 11;  // LCOV_EXCL_LINE
        mListener.onReceive(status, data);
    }
    else {
        MLOGW(LogId::AvtpReceiver_invalidPacket);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
