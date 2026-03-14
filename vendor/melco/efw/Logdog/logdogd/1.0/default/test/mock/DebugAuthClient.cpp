/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DebugAuthClient.h"


namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauthlib {

DebugAuthClient::DebugAuthClient(notifyFunction_t onNotify):
    m_notify_handler(onNotify)
{
}

DebugAuthClient::~DebugAuthClient()
{

}

void DebugAuthClient::start()
{
}


void DebugAuthClient::stop()
{

}

void DebugAuthClient::Notify(bool enabled, uint32_t seqId)
{
    m_notify_handler(enabled, seqId);
}

IDebugAuthClient*
DebugAuthSocketBuilder::createDebugAuthClient(notifyFunction_t onNotify)
{
    DebugAuthClient* dauth = new DebugAuthClient(onNotify);
    return dauth;
}

} /* namespace dauthlib */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
