/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "VolatileMemoryManager.h"
#include "LogBackupManager.h"
#include "common/CommandUtil.h"
#include "logdogd.h"


namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

VolatileMemoryManager* VolatileMemoryManager::m_instance = nullptr;


VolatileMemoryManager* VolatileMemoryManager::getInstance()
{
    if (m_instance == nullptr)
    {
        m_instance = new VolatileMemoryManager();
    }

    return m_instance;
}

/**
 * Constructor
 */
VolatileMemoryManager::VolatileMemoryManager()
    : m_notifyBackup(false)
{
}

/**
 * Destructor
 */
VolatileMemoryManager::~VolatileMemoryManager()
{
}


bool VolatileMemoryManager::backupPrepareNotify()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    std::lock_guard<std::mutex> lock(vm_mtx);

    
    m_notifyBackup = true;
    LDD_INFO_LOG("[%s(%d)] Notify Snapshot Wait.", __FUNCTION__, __LINE__);

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return true;
}

bool VolatileMemoryManager::isBackupWait()
{
    
    if (m_notifyBackup)
    {
        LDD_INFO_LOG("[%s] Backup Waiting.", __FUNCTION__);
    }

    return m_notifyBackup;
}

void VolatileMemoryManager::notifySnapshotLogBackup()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    std::lock_guard<std::mutex> lock(vm_mtx);

    
    if (m_notifyBackup == true)
    {
        LDD_INFO_LOG("[%s] Backup start.", __FUNCTION__);

        
        LogBackupManager::getInstance()->notifySnapshotLogBackup();

        
        m_notifyBackup = false;
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

}
}
}
