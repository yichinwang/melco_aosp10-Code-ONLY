/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "helpers/environment/environment.h"
#include "helpers/touch_builder.h"
#include "lvds_serializer/lvds_serializer.h"

#include <gtest/gtest.h>

#include "helpers/string_log_adapter.h"

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

constexpr int FIVE_TOUCH_MAX = 5;
// constexpr int TWO_TOUCH_MAX = 2;

constexpr int VERSION_28 = 1;
// constexpr int VERSION_29 = 0;

constexpr static std::array<std::pair<uint8_t, uint8_t>, 16> rg = {{{0x00, 0x00},
                                                                    {0x03, 0x03},
                                                                    {0x06, 0x06},
                                                                    {0x07, 0x07},
                                                                    {0x08, 0x08},
                                                                    {0x0c, 0x0c},
                                                                    {0x0d, 0x0d},
                                                                    {0x12, 0x12},
                                                                    {0x14, 0x14},
                                                                    {0x16, 0x16},
                                                                    {0x1e, 0x1e},
                                                                    {0x20, 0x20},
                                                                    {0x5a, 0x5a},
                                                                    {0x5b, 0x5b},
                                                                    {0xf4, 0xf4}}};

class I_MRL17814_RecordLVDSSerializerConfigToLogdog : public ::testing::Test {
public:
    I_MRL17814_RecordLVDSSerializerConfigToLogdog()
        : env_()
    {
    }
    void setupEnvironment(uint8_t version, uint8_t maxTouches, DcsdType type)
    {
        env_.setupi2cVersion(RawVersion(version, 2, 3, maxTouches, type));
        std::this_thread::sleep_for(std::chrono::milliseconds(5));
        env_.preInitializationDone();
        env_.waitTillSetupDone();

        for (std::pair<uint8_t, uint8_t> i : rg) {
            env_.addSubstitutedDataToRegister(i.first, i.second);
        }

        env_.listenersSetupFinished();
        // test preperations
    }

    void addGeneralRegisterValues()
    {
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x10);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x20);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x31);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x41);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x51);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x60);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x71);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x81);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0x90);
        env_.addSubstitutedDataToRegister(I2C_REGISTER_GENERAL_STS, 0xA1);
    }

    void checkOnInitialization()
    {
        ASSERT_EQ(env_.logdogRegistersAdapterImpl->to_write.size(), rg.size());
        auto rg_val = rg.begin();
        for (const std::pair<uint8_t, uint8_t>& i : env_.logdogRegistersAdapterImpl->to_write) {
            ASSERT_EQ(i.first, rg_val->first);
            ASSERT_EQ(i.second, rg_val->second);
            rg_val++;
        }
    }

    void checkOnStatuschangeTest(int times)
    {
        int records_number = 0;
        for (const std::pair<uint8_t, uint8_t>& i : env_.logdogRegistersAdapterImpl->to_write) {
            if (i.first == 0x0C) {
                records_number++;
            }
        }
        ASSERT_EQ(records_number, times + 1);
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }
    void TearDown() override { env_.logdogRegistersAdapterImpl->to_write.clear(); }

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

TEST_F(I_MRL17814_RecordLVDSSerializerConfigToLogdog, DISABLED_LogOnInitialization)
{
    setupEnvironment(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT);
    runTest(20);
    checkOnInitialization();
}

TEST_F(I_MRL17814_RecordLVDSSerializerConfigToLogdog, DISABLED_LogOnStatusChange)
{
    setupEnvironment(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT);
    addGeneralRegisterValues();
    runTest(310);
    checkOnStatuschangeTest(1);
}

TEST_F(I_MRL17814_RecordLVDSSerializerConfigToLogdog, DISABLED_LogOnStatusChangeTimeoutTest)
{
    setupEnvironment(VERSION_28, FIVE_TOUCH_MAX, DCSD_8_4L_MT);
    addGeneralRegisterValues();
    runTest(1000);
    checkOnStatuschangeTest(5);
}
