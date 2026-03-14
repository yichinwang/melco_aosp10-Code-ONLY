/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "VolatileMemoryManager.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::VolatileMemoryManager;

VolatileMemoryManager* obj = nullptr;

TEST(VolatileMemoryManagerTest, initialize)
{
    std::cerr << "VolatileMemoryManagerTest_0" << std::endl;
    obj = VolatileMemoryManager::getInstance();

    obj->backupPrepareNotify();
    obj->isBackupWait();
    obj->notifySnapshotLogBackup();
    std::cerr << "VolatileMemoryManagerTest_1" << std::endl;
}

} // namespace
