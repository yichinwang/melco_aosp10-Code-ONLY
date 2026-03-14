/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "LogBackupThreadBase.h"
#include "ConfigFileManager.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogBackupThreadBase::LogBackupThreadBase()
 : ThreadBase("logbackup"),
   m_generationNum(0),
   m_running(false),
   m_deviceLocation(LDD_DEFAULT_DEVICE_LOCATION)

{
    setSleepTime(0); 
}

void LogBackupThreadBase::initialize()
{
}

void LogBackupThreadBase::threadProc()
{
    if (isBackupTrigger())
    {
        m_running = true; 
        logBackupExecute();

        threadPostProcess();
        m_running = false;  
    }
}


}
}
}
