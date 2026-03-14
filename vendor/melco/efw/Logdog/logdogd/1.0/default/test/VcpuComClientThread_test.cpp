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

#include "VcpuComClientThread.h"
#include "cutils/properties.h"

namespace
{

using com::mitsubishielectric::ahu::common::CpuCommand;
using mitsubishielectric::ahu::logdogdaemon::VcpuComClientThread;

const CpuCommand LDD_VCPU_EVENT_LOG_NOTIFY { 0xD3, 0x85 };
VcpuComClientThread* obj = nullptr;

class VcpuComClientThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
    }

    void TearDown() override
    {
        // revert system functions to default
    }
};

TEST_F(VcpuComClientThreadTest, initializeAndStartThread)
{
    std::cerr << "VcpuComClientThreadTest_0" << std::endl;

    obj = new VcpuComClientThread();

    obj->threadStart();
    sleep(1);
}

TEST_F(VcpuComClientThreadTest, threadProc)
{
    property_set("vendor.vpstart", "start");
    obj->threadRestart();
    sleep(1);
}

TEST_F(VcpuComClientThreadTest, sendMCPURebootRequest)
{
    obj->sendMCPURebootRequest();
}

TEST_F(VcpuComClientThreadTest, onReceiveCommandCallback)
{
    CpuCommand command = LDD_VCPU_EVENT_LOG_NOTIFY;
    std::vector<uint8_t> payload;
    obj->onReceiveCommandCallback(command, payload);
}

TEST_F(VcpuComClientThreadTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "VcpuComClientThreadTest_1" << std::endl;
}

} // namespace
