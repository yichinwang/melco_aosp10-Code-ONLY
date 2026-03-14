/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDCallback.h"
#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDNotifyer.h"
#include "helpers/environment/environment.h"
#include "helpers/touch_builder.h"
#include "lvds_serializer/lvds_serializer.h"

#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDCallback;
using HAL = com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDNotifyer;

class MockedDcsdCallback final : public IDCSDCallback {
public:
    MockedDcsdCallback()
        : status_{false}
        , call_counter_{0}
    {
    }
    void notifyLinkStatus(bool status) override
    {
        status_ = status;
        call_counter_++;
    }

    bool getCurrentStatus() { return status_; }

    uint8_t getCallCounter() { return call_counter_; }

private:
    bool status_;
    uint8_t call_counter_;
};

constexpr int FIVE_TOUCH_MAX = 5;

constexpr int VERSION_28 = 1;

class I_MRL16797_LinkStatusNotification : public ::testing::Test {
public:
    I_MRL16797_LinkStatusNotification()
        : env_()
    {
    }
    void setupEnvironment(DcsdType type)
    {
        env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, type));
        std::this_thread::sleep_for(std::chrono::milliseconds(5));
        env_.preInitializationDone();
        env_.waitTillSetupDone();

        env_.listenersSetupFinished();
        // test preperations
    }

    void addGeneralRegisterValues()
    {
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x00);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x00);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x01);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x01);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x01);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x00);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x01);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x00);
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }

    void runTest(int sleep_value)
    {
        env_.imitLinkInt();
        std::this_thread::sleep_for(std::chrono::milliseconds(sleep_value));
        env_.stopDaemonThread();
        env_.imitLinkTerminate();
    }

private:
    DcsdDaemonEnvironment env_;
};

TEST_F(I_MRL16797_LinkStatusNotification, DISABLED_TestLinkStatusUpdate)
{
    android::sp<HAL> hal = HAL::getService();
    android::sp<MockedDcsdCallback> cb = new MockedDcsdCallback();
    hal->registerListener(cb);
    setupEnvironment(DCSD_10_25L_MT);
    addGeneralRegisterValues();
    runTest(810);
    ASSERT_EQ(4, cb->getCallCounter());
    ASSERT_FALSE(cb->getCurrentStatus());
}
