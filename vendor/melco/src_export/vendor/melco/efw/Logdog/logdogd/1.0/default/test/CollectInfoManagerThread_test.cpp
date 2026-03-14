/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CollectInfoRequestThread.h"
#include "LogBackupManager.h"
#include "cutils/properties.h"
#include "externalif/VehicleConfigClient.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "CollectInfoManagerThread.h"

#include <stdio.h>
#include <vector>

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CollectInfoManagerThread;
using mitsubishielectric::ahu::logdogdaemon::CollectInfoRequestThread;
using mitsubishielectric::ahu::logdogdaemon::IVehicleConfigReader;
using mitsubishielectric::ahu::logdogdaemon::LogBackupManager;
using mitsubishielectric::ahu::logdogdaemon::SamFunctionController;
using mitsubishielectric::ahu::logdogdaemon::VehicleConfigClient;

using mitsubishielectric::ahu::logdogdaemon::
    LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG;
using mitsubishielectric::ahu::logdogdaemon::
    LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_INTERNAL;
using mitsubishielectric::ahu::logdogdaemon::
    LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT;

CollectInfoManagerThread* obj_ = nullptr;
int requestNo;

class CollectInfoManagerThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // create thread object for the first call
        if (obj_ == nullptr)
        {
            obj_ = CollectInfoManagerThread::getInstance();
        }
        else
        {
            // restart thread before each test (except the first one)
            obj_->threadRestart();
            // do not put anything after sleep
            sleep(1);
        }
    }

    void TearDown() override
    {
    }
};

TEST_F(CollectInfoManagerThreadTest, CollectInfoAcquire)
{
    int requestNo;
    int outputKind;

    requestNo = 0;
    outputKind = 0;
    std::string infoDirName = "~/temp";
    mitsubishielectric::ahu::logdogdaemon::LDD_COLLECTINFO_REQUEST_KIND requestKind;
    outputKind = 0;
    requestKind = mitsubishielectric::ahu::logdogdaemon::LDD_COLLECTINFO_REQUEST_KIND::LDD_COLLECTINFO_REQUEST_KIND_SHIPMENT;
    obj_->setAcquireRequest(outputKind, requestKind);
//    obj_->setAcquireComplete(requestNo, infoDirName);
    sleep(1);
    requestKind = mitsubishielectric::ahu::logdogdaemon::LDD_COLLECTINFO_REQUEST_KIND::LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT;
    obj_->setAcquireRequest(outputKind, requestKind);
//    obj_->setAcquireComplete(requestNo, infoDirName);
    sleep(1);

}

TEST_F(CollectInfoManagerThreadTest, LogRequest)
{
    std::cerr << "CollectInfoManagerThreadTest_0" << std::endl;
    property_set("vendor.vcd", "running");
    VehicleConfigClient::getInstance().initialize();

    // requestNo
    //     = obj_->setAcquireRequest (0,
    //     LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    // /* Dirname must be empty!! */
    // obj_->setAcquireComplete (requestNo, "");
    // sleep (1);

    std::vector<int> samFunction;
    samFunction.push_back(1);

    SamFunctionController::getInstance().extMemExportEnable(samFunction);
    requestNo = obj_->setAcquireRequest(
        0, LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG);
    obj_->setAcquireComplete(requestNo, "");
    sleep(1);

    SamFunctionController::getInstance().extMemExportEnable(samFunction);
    requestNo = obj_->setAcquireRequest(
        0, LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG);
    obj_->setAcquireComplete(requestNo, "");
    sleep(1);

    const std::string key = "RET_FAIL";
    uint8_t value = 0;
    IVehicleConfigReader::create()->getByte(key, value);

    requestNo = obj_->setAcquireRequest(
        0, LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_INTERNAL);
    obj_->setAcquireComplete(requestNo, "");
    sleep(1);
}

TEST_F(CollectInfoManagerThreadTest, notifyRequestScreenCaptureResult)
{
    property_set("vendor.vcd", "stopped");
    VehicleConfigClient::getInstance().initialize();
    const std::string key = "RET_FAIL";
    uint8_t value = 0;
    IVehicleConfigReader::create()->getByte(key, value);

    obj_->notifyRequestScreenCaptureResult(false, (int)0, (int)0, "");
    sleep(1);

    property_set("vendor.vcd", "running");
    sleep(1);
}

TEST_F(CollectInfoManagerThreadTest, JoinThread)
{
    requestNo
        = obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->threadJoinCollectInfoAcquire(requestNo);
    sleep(1);
    obj_->setAcquireComplete(requestNo, "");
    sleep(1);
}

TEST_F(CollectInfoManagerThreadTest, FailedRequest)
{
    CollectInfoRequestThread* obj_req = new CollectInfoRequestThread(
        0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_req->getInfoDirName();
    LogBackupManager::getInstance()->notifyBackupFunctionSuspend();
    requestNo = obj_->setAcquireRequest(
        0, LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG);
    obj_->setAcquireComplete(requestNo, "");
    sleep(1);
}

TEST_F(CollectInfoManagerThreadTest, OverflowOfRequests)
{
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    obj_->setAcquireRequest(0, LDD_COLLECTINFO_REQUEST_KIND_SNAPSHOT);
    sleep(1);
}

TEST_F(CollectInfoManagerThreadTest, Destructor)
{
    CollectInfoManagerThread* obj2 = new CollectInfoManagerThread;
    delete obj2;
}

TEST_F(CollectInfoManagerThreadTest, StopThread)
{
    obj_->threadAbort();
    obj_->threadJoin();
    std::cerr << "CollectInfoManagerThreadTest_1" << std::endl;

    // we mustn't delete that we haven't created.
    // delete obj_;
}

} // namespace
