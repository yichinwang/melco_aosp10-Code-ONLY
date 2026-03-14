/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdMessageObject.h"
#include "dcsd_event_listener.h"
#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

DcsdMessageObject::DcsdMessageObject(uint8_t id)
    : id_{id}
    , timestamp_{}
    , crc_{}
{
}

void DcsdMessageObject::updateWithDcsdEvent(const DcsdEvent& event)
{
    timestamp_ = event.timestamp;
    crc_ = event.crc;
}

uint8_t DcsdMessageObject::getId() const { return id_; }

uint64_t DcsdMessageObject::getTimestamp() const { return timestamp_; }

uint16_t DcsdMessageObject::getCrc() const { return crc_; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com