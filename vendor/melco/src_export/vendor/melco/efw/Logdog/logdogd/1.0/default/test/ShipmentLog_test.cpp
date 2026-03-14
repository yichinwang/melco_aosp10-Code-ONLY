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

#include <future>

#include "ShipmentLog.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ShipmentLog;

ShipmentLog* obj = nullptr;

class ShipmentLogTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions

        // create thread object for the first call
        if (obj == nullptr)
        {
            obj = new ShipmentLog;
        }
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(ShipmentLogTest, isShipmentRequest)
{
    std::cerr << "ShipmentLogTest_0" << std::endl;

    struct SnapshotLogBackupInfo reqLogBackupInfo;
    reqLogBackupInfo.triggerType = LDD_TRIGGER_TYPE_EXTDEV;
    reqLogBackupInfo.outputKind = LDD_OUTPUT_KIND_STANDARD;
    reqLogBackupInfo.backupKind = LDD_EXT_KIND_SNAPSHOT;
    obj->isShipmentRequest(&reqLogBackupInfo);
}

TEST_F(ShipmentLogTest, DeleteObject)
{
    if (obj != nullptr)
    {
        delete obj;
    }

    std::cerr << "ShipmentLogTest_1" << std::endl;
}

} // namespace
