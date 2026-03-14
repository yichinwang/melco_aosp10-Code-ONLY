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

#include "LogBackupQueueController.h"

namespace
{

using ::SnapshotLogBackupInfo;
using mitsubishielectric::ahu::logdogdaemon::LogBackupQueueController;

LogBackupQueueController* queue_controller_obj = nullptr;
struct SnapshotLogBackupInfo loginfo_obj;
int result;

class LogBackupQueueControllerTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (queue_controller_obj == nullptr)
        {
            queue_controller_obj = &LogBackupQueueController::getInstance();
        }

        while (queue_controller_obj->isQueue())
        {
            queue_controller_obj->deleteExecQueue();
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(LogBackupQueueControllerTest, addQueue)
{
    std::cerr << "LogBackupQueueControllerTest_0" << std::endl;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->addQueue(loginfo_obj, &result);
}

TEST_F(LogBackupQueueControllerTest, getQueue)
{
    queue_controller_obj->getQueue();
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->getQueue();
}

TEST_F(LogBackupQueueControllerTest, deleteExecQueue)
{
    queue_controller_obj->deleteExecQueue();
}

TEST_F(LogBackupQueueControllerTest, deleteQueuingQueue)
{
    queue_controller_obj->deleteQueuingQueue();

    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->deleteQueuingQueue();

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->deleteQueuingQueue();
}

TEST_F(LogBackupQueueControllerTest, clearQueue)
{
    queue_controller_obj->clearQueue();

    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->clearQueue();

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    queue_controller_obj->clearQueue();
}

TEST_F(LogBackupQueueControllerTest, execQueue)
{
    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_HIGH;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_HIGH;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_GETSSLOG_COMMAND;
    queue_controller_obj->addQueue(loginfo_obj, &result);
    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_HIGH;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_CYCLICLOG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_RESOURCE_LOGGER;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_CYCLICLOG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_RESOURCE_LOGGER;
    loginfo_obj.backupKind = LDD_EXT_KIND_LOGGET;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    loginfo_obj.backupKind = LDD_EXT_KIND_LOGGET;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_RESOURCE_LOGGER;
    loginfo_obj.backupKind = LDD_EXT_KIND_LOGGET;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_MID;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_CYCLICLOG;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_DIAG;
    loginfo_obj.backupKind = LDD_EXT_KIND_LOGGET;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_RESOURCE_LOGGER;
    loginfo_obj.backupKind = LDD_EXT_KIND_LOGGET;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    loginfo_obj.priority = LDD_PRIORITY_INTERNAL_SPECIAL_LOW;
    loginfo_obj.triggerType = LDD_TRIGGER_TYPE_CYCLICLOG;
    loginfo_obj.backupKind = LDD_EXT_KIND_SNAPSHOT;
    queue_controller_obj->addQueue(loginfo_obj, &result);

    while (queue_controller_obj->isQueue())
    {
        queue_controller_obj->deleteExecQueue();
    }
    std::cerr << "LogBackupQueueControllerTest_1" << std::endl;
}

TEST_F(LogBackupQueueControllerTest, Destructor)
{
    LogBackupQueueController* obj = new LogBackupQueueController;
    delete obj;
}

} // namespace
