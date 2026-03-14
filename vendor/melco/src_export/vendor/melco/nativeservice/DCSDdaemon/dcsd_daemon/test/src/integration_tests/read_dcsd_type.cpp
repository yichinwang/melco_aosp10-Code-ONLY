/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDCallback.h"
#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDNotifyer.h"
#include "helpers/environment/environment.h"
#include "helpers/substitutor/cable_link_imitator.h"
#include <gtest/gtest.h>

constexpr int FIVE_TOUCH_MAX = 5;
constexpr int VERSION_28 = 1;

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDCallback;
using HAL = com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDNotifyer;

class MockDcsdCallback final : public IDCSDCallback {
public:
    void notifyDcsdType(uint8_t dcsdType) override { dcsdType_ = dcsdType; }

    uint8_t getDcsdType() { return dcsdType_; }

private:
    uint8_t dcsdType_;
};

class I_MRL17000_ReadDcsdType : public ::testing::Test {
public:
    I_MRL17000_ReadDcsdType()
        : env_()
    {
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }

    void TearDown() override
    {
        env_.stopDaemonThread();
        env_.imitLinkTerminate();
    }

    void runImitations()
    {
        env_.imitLinkInt();
        env_.imitInterrupt();
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }

    void setupEnvironment(DcsdType dcsdType = DCSD_8_4L_MT)
    {
        env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, dcsdType));
        std::this_thread::sleep_for(std::chrono::milliseconds(5));

        env_.preInitializationDone();
        env_.waitTillSetupDone();
        env_.listenersSetupFinished();
    }

private:
    DcsdDaemonEnvironment env_;
};

TEST_F(I_MRL17000_ReadDcsdType, DISABLED_TestDcsdTypeNotification)
{
    android::sp<HAL> hal = HAL::getService();
    android::sp<MockDcsdCallback> cb = new MockDcsdCallback();
    hal->registerListener(cb);
    setupEnvironment(DCSD_10_25L_MT);
    runImitations();
    ASSERT_EQ(DCSD_10_25L_MT, cb->getDcsdType());
}
