/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "logdogd.h"
#include "BugreportStoppedTimeoutThread.h"

#include <sys/file.h>
#include <android-base/properties.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const int LDD_LOGDOG_BUGREPORT_CHECK_MSEC = 100;

BugreportStoppedTimeoutThread::BugreportStoppedTimeoutThread(int msec)
 : TimeoutThreadBase("bugrepstoptimeo" ,msec),
   m_complete(false)
{
    setSleepTime(LDD_LOGDOG_BUGREPORT_CHECK_MSEC);

}

void BugreportStoppedTimeoutThread::threadProc()
{

    while(1)
    {
        std::string propValue = android::base::GetProperty(LDD_LOGDOG_BUGREPORT_PROPERTY, "");
        LDD_DEBUG_LOG("[%s(%d)] %s=%s", __FUNCTION__, __LINE__, LDD_LOGDOG_BUGREPORT_PROPERTY.c_str(), propValue.c_str());
        
        if ((propValue == LDD_LOGDOG_BUGREPORT_PROPERTY_VALUE) || isAbort())
        {

            LDD_INFO_LOG("[%s(%d)] BugreportStoppedTimeoutThread break!", __FUNCTION__, __LINE__);
            break;
        }

        usleep(sleepTime);
    }
}

}
}
}
