/**
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <unistd.h>
#include <errno.h>

#include "LogdogExLoggerDaemon.h"

using namespace mitsubishielectric::ahu::logdogexloggerd;

int main()
{
    LogdogExLoggerDaemon* daemon = LogdogExLoggerDaemon::getInstance();

    if (daemon != nullptr)
    {
        daemon->start();
    }

    TEMP_FAILURE_RETRY(pause());
    
    if (daemon != nullptr)
    {
        daemon->stop();
    }

    return 0;
}
