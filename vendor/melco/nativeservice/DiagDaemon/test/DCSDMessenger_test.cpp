/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DCSDMessenger.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {
namespace test {


//namespace common = com::mitsubishielectric::ahu::common;

class DCSDMessengerTest : public ::testing::Test {
protected:
    std::shared_ptr<DCSDMessenger> mMessenger;
    std::shared_ptr<DCSDMessenger> mMessenger2;

    DCSDMessengerTest() { }
    void getMessenger()
    {
        mMessenger = DCSDMessenger::getInstance();
    }

    void getMessenger2()
    {
        mMessenger2 = DCSDMessenger::getInstance();
    }

    int getInstancesCountLocal()
    {
        return mMessenger.use_count();
    }

    static int getClientsCount()
    {
        return DCSDMessenger::getClientsCount();
    }

    static int isConnectedGlobal()
    {
        return DCSDMessenger::isConnected();
    }

    void resetInstance()
    {
        mMessenger = nullptr;
    }

    void resetInstance2()
    {
        mMessenger2 = nullptr;
    }
};

TEST_F(DCSDMessengerTest, DCSDMessenger_Initial_001)
{
    // No instances are generated yet
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);

    // Global instance is generated + local one
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);

    // Try to get instance twice - nothing will be changed
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);

    // Reset local instance
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
}

TEST_F(DCSDMessengerTest, DCSDMessenger_ConnectionSingleInstance_001)
{
    // Global instance is generated + local one, no connection
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check connection before and after reset but without disconnect
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_TRUE(mMessenger->connect());
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_TRUE(isConnectedGlobal());

    // Check connection after disconnect
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());

    // Check connection after instance reassign
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance();

    // Check several calls to connect and one to disconnect
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance();
}

TEST_F(DCSDMessengerTest, DCSDMessenger_ConnectionMultiInstance_002)
{
    // Just get and reset both instances
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    getMessenger2();
    ASSERT_EQ(getInstancesCountLocal(), 3);
    ASSERT_EQ(getClientsCount(), 2);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance2();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check first connection after second instantiating
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger2();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance2();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check first connection after second: instantiating, disconnect twice and reset
    getMessenger();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger2();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger2->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger2->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance2();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check connection of both connections
    getMessenger();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger2();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger2->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger2->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance2();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check connect after second instantiating and reset
    getMessenger();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger2();
    mMessenger->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance2();
    ASSERT_EQ(getInstancesCountLocal(), 2);
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->disconnect();
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());

    // Check connect after reset of the first one
    getMessenger();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    getMessenger2();
    mMessenger->disconnect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    resetInstance();
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_TRUE(mMessenger2->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger2->disconnect();
    ASSERT_EQ(getClientsCount(), 1);
    ASSERT_FALSE(mMessenger2->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance2();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());
}

TEST_F(DCSDMessengerTest, DCSDMessenger_SocketCallbacks_003)
{
    getMessenger();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    mMessenger->connect();
    ASSERT_TRUE(mMessenger->isConnected());
    ASSERT_TRUE(isConnectedGlobal());
    mMessenger->doOnConnectionClosed();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    // NOTE: potentially should restore connection,
    //  but seems has no sense in the current implementation:
    mMessenger->doOnConnectionResumed();
    ASSERT_FALSE(mMessenger->isConnected());
    ASSERT_FALSE(isConnectedGlobal());
    resetInstance();
    ASSERT_EQ(getInstancesCountLocal(), 0);
    ASSERT_EQ(getClientsCount(), 0);
    ASSERT_FALSE(isConnectedGlobal());
}

}  // namespace test
}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
