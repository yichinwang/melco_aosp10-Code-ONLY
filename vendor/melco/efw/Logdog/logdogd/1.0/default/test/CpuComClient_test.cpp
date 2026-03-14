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

#include <vector>

#include "CpuComClient.h"
#include "CpuComm_mock.h"

namespace
{

using com::mitsubishielectric::ahu::cpucom::ICpuCom;
using mitsubishielectric::ahu::logdogdaemon::CpuComClient;
using mitsubishielectric::ahu::logdogdaemon::CpuCommand;

/* ************************** Cpucomm mock ********************************** */

uint8_t cpucomm_create_fail = 1;

std::unique_ptr<ICpuCom>
mock_cpucomm_create()
{
    if (!cpucomm_create_fail)
    {
        ICpuCom* obj = dynamic_cast<ICpuCom*>(new mock_ICpuCom());
        return std::unique_ptr<ICpuCom>(obj);
    }
    else
    {
        return nullptr;
    }
}

/* ************************************************************************** */

void receiveCommandCallback(const CpuCommand& command,
    const std::vector<uint8_t>& arr)
{
}

CpuComClient* obj = nullptr;

class CpuComClientTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        cpucomm_mock_create_set(&mock_cpucomm_create);
    }

    void TearDown() override
    {
        // revert system functions to default
        cpucomm_mock_create_set(nullptr);
    }
};

TEST_F(CpuComClientTest, callBeforeInit)
{
    std::cerr << "CpuComClientTest_0" << std::endl;
    CpuComClient* obj_ = new CpuComClient();

    CpuCommand command;
    obj_->subscribe(command);
    std::vector<uint8_t> data;
    obj_->send(command, data);

    delete obj_;
}

TEST_F(CpuComClientTest, initializeObject)
{
    cpucomm_create_fail = 0;
    obj = new CpuComClient();

    std::function<void(const CpuCommand&, const std::vector<uint8_t>&)> func;
    func = &receiveCommandCallback;
    obj->addReceiveCommandCallback(func);
}

TEST_F(CpuComClientTest, subscribe)
{
    CpuCommand command;
    obj->subscribe(command);
}

TEST_F(CpuComClientTest, send)
{
    CpuCommand command;
    std::vector<uint8_t> data;
    data.push_back(0);
    data.push_back(1);
    obj->send(command, data);
}

TEST_F(CpuComClientTest, deleteObject)
{
    delete obj;
    std::cerr << "CpuComClientTest_1" << std::endl;
}

} // namespace
