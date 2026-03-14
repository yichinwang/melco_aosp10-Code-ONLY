/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDCallback.h"
#include "com/mitsubishielectric/ahu/dcsdinterface/1.0/IDCSDNotifyer.h"
#include "helpers/environment/environment.h"
#include "helpers/int_type_builder.h"
#include "helpers/knob_control_builder.h"
#include "helpers/substitutor/cable_link_imitator.h"
#include <gtest/gtest.h>

constexpr int FIVE_TOUCH_MAX = 5;
constexpr int VERSION_28 = 1;

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
using com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDCallback;
using HAL = com::mitsubishielectric::ahu::dcsdinterface::V1_0::IDCSDNotifyer;

class MockDcsdCallback final : public IDCSDCallback {
public:
    void notifyKnobControl(uint8_t /* volumeVal */,
                           uint8_t /* volumeDir */,
                           uint8_t tuneVal,
                           uint8_t tuneDir) override
    {
        tuneKnobValue_ = tuneVal;
        tuneKnobDirection_ = tuneDir;
    }

    uint8_t getTuneKnobValue() { return tuneKnobValue_; }
    uint8_t getTuneKnobDirection() { return tuneKnobDirection_; }

    void notifyDcsdType(uint8_t dcsdType) override { dcsdType_ = dcsdType; }

    uint8_t getDcsdType() { return dcsdType_; }

private:
    uint8_t dcsdType_;
    uint8_t tuneKnobValue_;
    uint8_t tuneKnobDirection_;
};

class I_MRL17090_NotifyTuneKnobEvents : public ::testing::Test {
public:
    I_MRL17090_NotifyTuneKnobEvents()
        : env_()
    {
    }

protected:
    void SetUp() override { env_.runDaemonThread(); }

    void TearDown() override
    {
        clearSysData();
        env_.stopDaemonThread();
        env_.imitLinkTerminate();
    }

    void setIntType(IntType intType)
    {
        intType_ = intType;
        intTypePacket_ = RawIntType(intType_);
    }

    void sendIntType() { env_.addSubstitutedDataToI2C(intTypePacket_.getRawPacket()); }

    void processMessage(const RawPacket rawPacket)
    {
        env_.addSubstitutedDataToI2C(rawPacket.getRawPacket());
        env_.imitInterrupt();
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }

    void startUpDaemon()
    {
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
        env_.preInitializationDone();
        env_.waitTillSetupDone();
        env_.listenersSetupFinished();
    }

protected:
    DcsdDaemonEnvironment env_;

private:
    void clearSysData()
    {
        std::dynamic_pointer_cast<TouchDeviceImitator>(
            env_.system_->getImplementationByName(TOUCH_DEVICE_NAME))
            ->clearEvents();
    }

private:
    RawPacket intTypePacket_ = RawIntType(IntType::INT_TYPE_INVALID);
    IntType intType_;
};

TEST_F(I_MRL17090_NotifyTuneKnobEvents, DISABLED_TestTuneKnobEventNotification)
{
    android::sp<HAL> hal = HAL::getService();
    android::sp<MockDcsdCallback> cb = new MockDcsdCallback();
    hal->registerListener(cb);

    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_KNOB;
    setIntType(intType);

    RawPacket rawPacket =
        RawKnobControl({10, KnobDirection::KNOB_INC_POS}, {10, KnobDirection::KNOB_INC_POS});
    sendIntType();
    processMessage(rawPacket);
    ASSERT_EQ(DCSD_7_0L_MT_CL, cb->getDcsdType());
    ASSERT_EQ(10, cb->getTuneKnobValue());
    ASSERT_EQ(KnobDirection::KNOB_INC_POS, cb->getTuneKnobDirection());
}
