/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"
#include "TestFlags.h"
#include "gtest/gtest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

class CpuComClientTest : public ::testing::Test {
public:
    CpuComClientTest() {}

protected:
    void SetUp() override { client = std::make_unique<CpuComClient>(nullptr); }

    void SetUp(std::function<std::unique_ptr<cpucom::ICpuCom>()> cpuComCreator)
    {
        client = std::make_unique<CpuComClient>(cpuComCreator);
    }

    bool start() { return client->start(); }

    void stop() { client->stop(); }

    std::unique_ptr<CpuComClient> client = nullptr;
};

TEST_F(CpuComClientTest, MRL_3571_UT_001)
{
    SetUp([] { return nullptr; });
    EXPECT_FALSE(start());
}

TEST_F(CpuComClientTest, MRL_3571_UT_002)
{
    SetUp([] { return nullptr; });
    stop();
}

TEST_F(CpuComClientTest, MRL_3571_UT_003)
{
    SetUp(std::function<std::unique_ptr<cpucom::ICpuCom>()>(cpucom::ICpuCom::create));
    EXPECT_TRUE(start());
}

TEST_F(CpuComClientTest, MRL_3571_UT_004)
{
    // SetUp(std::function<std::unique_ptr<cpucom::ICpuCom>()>(cpucom::ICpuCom::create));
    EXPECT_TRUE(start());
    stop();
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
