/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DtcManager.h"
#include "CpuComClient.h"
#include "Log.h"
#include "TestFlags.h"
#include "gtest/gtest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

namespace common = com::mitsubishielectric::ahu::common;
namespace flags = com::mitsubishielectric::ahu::testflags;

class DtcManagerTest : public ::testing::Test {
private:
    std::shared_ptr<DtcManager> mManager;

protected:
    DtcManagerTest() { mManager = DtcManager::create(); }

    void terminate() { mManager->terminate(); }

    void notificationHandler(const std::string& event_name, int status)
    {
        mManager->notificationHandler(event_name, status);
    }

    std::string android_property_get() { return mManager->android_property_get(); }

    int android_property_set(const std::string& value)
    {
        return mManager->android_property_set(value);
    }

    uint8_t getVehicleInfo(std::string key) { return mManager->getVehicleInfo(key); }

    void setupProperty() { mManager->setupProperty(); }
};

TEST_F(DtcManagerTest, terminateTest) { terminate(); }

TEST_F(DtcManagerTest, android_property_get_test) { android_property_get(); }

TEST_F(DtcManagerTest, android_property_set_test) { EXPECT_EQ(android_property_set("value"), 1); }

TEST_F(DtcManagerTest, android_property_set_fail_test) { EXPECT_EQ(android_property_set(""), 0); }

TEST_F(DtcManagerTest, getVehicleInfo_test) { EXPECT_NE(getVehicleInfo("key"), 1); }

TEST_F(DtcManagerTest, getVehicleInfo_fail_test) { EXPECT_EQ(getVehicleInfo(""), 0); }

TEST_F(DtcManagerTest, setupProperty_test) { setupProperty(); }

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

