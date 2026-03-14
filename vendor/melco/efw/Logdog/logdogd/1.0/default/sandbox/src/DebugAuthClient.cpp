/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <memory>
#include <thread>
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
    printf("DebugAuthSocketBuilder::start\n");
}


void DebugAuthClient::stop()
{
    printf("DebugAuthSocketBuilder::stop\n");
}

IDebugAuthClient*
DebugAuthSocketBuilder::createDebugAuthClient(notifyFunction_t onNotify)
{
    printf("DebugAuthSocketBuilder::createDebugAuthClient\n");
    DebugAuthClient* dauth = new DebugAuthClient(onNotify);
    return dauth;
}

} /* namespace dauthlib */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
