/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_hal_wrapper.h"
#include "DcsdLog.h"
#include "dcsd_constants.h"
#include "debug_logger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

DcsdHalWrapper::DcsdHalWrapper()
    : halService_{DcsdNotifyer::getService()}
    , parser_{}
    , exception_{"HalWrapper -> "}
{
}

void DcsdHalWrapper::notify(const DcsdEvent& event)
{
    if (halService_ != nullptr) {
        LOGI(" event id=%d", event.id);
        if (event.id == VERSION_DATA_ID) {
            auto msg = std::static_pointer_cast<VersionData>(parser_.parse(event));
            if (msg != nullptr) {
                halService_->notifyDcsdType(msg->getDcsdType());
            }
            else {
                MLOGW(id, HalInformerDcsdHalWrapperFailedToParseEvent);
                LOGE("Failed to parse, msg=null");
            }
        }
    }
    else {
        throw exception_("Connection to HAL service failed");
    }
}

void DcsdHalWrapper::notifyKnobStateChanged(uint8_t value, DcsdKnobDirection direction)
{
    if (halService_ != nullptr) {
        halService_->notify(0xFF, 0xFF, value, direction);
    }
    else {
        throw exception_("Connection to HAL service failed");
    }
}

void DcsdHalWrapper::onLinkStateChanged(bool st)
{
    if (halService_ != nullptr) {
        halService_->notifyLinkStatus(st);
    }
    else {
        throw exception_("Connection to HAL service failed");
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
