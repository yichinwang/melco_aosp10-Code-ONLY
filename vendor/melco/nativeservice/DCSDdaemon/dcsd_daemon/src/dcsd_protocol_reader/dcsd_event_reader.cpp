/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <algorithm>
#include <vector>

#include "DcsdLog.h"
#include "dcsd_constants.h"
#include "dcsd_event_reader.h"
#include "debug_logger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

void DcsdEventReaderImpl::readEvent(const uint8_t* message, size_t size)
{
    DcsdEvent dcsdEvent = transformDataToEvent(message, size);
    if (dcsdEvent.id != INVALID_MSG_DESCRIPTOR.id) {
        notify(dcsdEvent);
    }
    else {
        MLOGW(id, DcsdEventReaderRetrieveInvalidEvent);
        LOGE("EventReader -> Invalid event");
    }
}

void DcsdEventReaderImpl::registerListener(std::weak_ptr<IDcsdEventListener> listener)
{
    listeners_.push_back(listener);
}

DcsdEvent DcsdEventReaderImpl::transformDataToEvent(const uint8_t* data, size_t size)
{
    DcsdEvent event;

    event.id = size > DCSD_MSG_DATA_OFFSET ? data[DCSD_MSG_ID_OFFSET] : INVALID_MSG_DESCRIPTOR.id;

    if (event.id != INVALID_MSG_DESCRIPTOR.id) {
        std::copy(data, data + UINT64_SIZE, reinterpret_cast<uint8_t*>(&event.timestamp));

        const uint8_t* start = data + DCSD_MSG_DATA_OFFSET;
        const uint8_t* end = data + size - UINT16_SIZE;
        std::copy(start, end, std::back_inserter(event.data));

        event.crc = static_cast<uint16_t>((data[size - 2] << 8) | data[size - 1]);
    }
    else {
        event.id = INVALID_MSG_DESCRIPTOR.id;
    }
    return event;
}

void DcsdEventReaderImpl::notify(const DcsdEvent& dcsdEvent)
{
    for (auto it = listeners_.begin(); it != listeners_.end(); it++) {
        auto listener = (*it).lock();
        if (listener) {
            listener->notify(dcsdEvent);
        }
        else {
            listeners_.erase(it--);
        }
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
