/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <string.h>

#include "dcsd_event_reader.h"
#include "event_adapter.h"
#include "gpio_interrupt_handler.h"
#include "helpers/substitutor/common.h"
#include "i2c_handler.h"
#include "inputdevice.h"
#include "protocol_handler.h"

#include "sysapi/isysstub.h"
#include "sysapi/system_methods_wrapper.h"

#include "helpers/button_control_builder.h"
#include "helpers/environment/environment.h"
#include "helpers/int_type_builder.h"
#include "helpers/knob_control_builder.h"
#include "helpers/substitutor/irq_gpio_imitator.h"
#include "helpers/substitutor/system_call_substitutor.h"
#include "helpers/touch_builder.h"
#include "helpers/version_builder.h"

constexpr int FIVE_TOUCH_MAX = 5;
constexpr int TWO_TOUCH_MAX = 2;
constexpr int ONE_TOUCH_MAX = 1;

constexpr int VERSION_28 = 1;
constexpr int VERSION_29 = 0;

using namespace com::mitsubishielectric::ahu::dcsd_daemon;

class ITIDcsdEventListener : public IDcsdEventListener {
public:
    void notify(const DcsdEvent& event) override
    {
        dcsdEvent_ = event;  // storing last dcsdEvent
    }

    DcsdEvent getEvent() { return dcsdEvent_; }

private:
    DcsdEvent dcsdEvent_;
};

class I_MRL15860_ReadDcsdEvents : public ::testing::Test {
public:
    I_MRL15860_ReadDcsdEvents()
        : env_()
    {
    }
    DcsdDaemonEnvironment env_;
    std::shared_ptr<ITIDcsdEventListener> dcsdEventDevice_;

protected:
    void SetUp() override { env_.runDaemonThread(); }
    void TearDown() override
    {
        clearSysData();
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
        verify(rawPacket);
        env_.stopDaemonThread();
    }

    void verify(RawPacket rawPacket)
    {
        DcsdEvent event = dcsdEventDevice_->getEvent();

        // check message type
        ASSERT_EQ(getIntType(static_cast<MessageType>(event.id)), intType_);
        // check message size
        uint8_t rawDataSize =
            static_cast<uint8_t>(rawPacket.getRawPacket().size() - 2);  // minus crc size
        ASSERT_EQ(rawDataSize, event.data.size());

        // check message payload
        for (uint32_t i = 0; i < rawDataSize; i++) {
            ASSERT_EQ(rawPacket.getRawPacket()[i], event.data[i]);
        }

        // check crc
        ASSERT_EQ(rawPacket.getCrc(), event.crc);
    }

    void startUpDaemon()
    {
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
        env_.preInitializationDone();
        env_.waitTillSetupDone();

        dcsdEventDevice_ = std::make_shared<ITIDcsdEventListener>();
        env_.addExtraListener(std::static_pointer_cast<IDcsdEventListener>(dcsdEventDevice_));
        env_.listenersSetupFinished();
    }

private:
    void TestBody() override {}

    void clearSysData()
    {
        std::dynamic_pointer_cast<TouchDeviceImitator>(
            env_.system_->getImplementationByName(TOUCH_DEVICE_NAME))
            ->clearEvents();
    }

    IntType getIntType(MessageType messageType)
    {
        IntType ret;
        switch (messageType) {
        case MessageType::MSG_TYPE_KNOB_CTRL:
            ret = IntType::INT_TYPE_KNOB;
            break;
        case MessageType::MSG_TYPE_BUTTON_CTRL:
            ret = IntType::INT_TYPE_BUTTON;
            break;
        case MessageType::MSG_TYPE_MT2_10BIT:
        case MessageType::MSG_TYPE_MT2_11BIT:
        case MessageType::MSG_TYPE_MT5_10BIT:
        case MessageType::MSG_TYPE_MT5_11BIT:
        case MessageType::MSG_TYPE_TOUCH_LITE:
            ret = IntType::INT_TYPE_TOUCH;
            break;
        default:
            ret = IntType::INT_TYPE_INVALID;
            break;
        }
        return ret;
    }

    RawPacket intTypePacket_ = RawIntType(IntType::INT_TYPE_INVALID);
    IntType intType_;
};

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_5Mt_11Bit_FiveTouchesArePresent)
{
    constexpr static std::initializer_list<V28::Point> points = {
        {1, 2, 0, 0}, {3, 4, 0, 0}, {5, 6, 0, 0}, {7, 8, 0, 0}, {9, 9, 0, 0}};

    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouch5Mt11BitV28(points);
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V29_5Mt_11Bit_FiveTouchesArePresent)
{
    constexpr static std::initializer_list<V29::Point> points = {
        {1, 2}, {3, 4}, {5, 6}, {7, 8}, {9, 9}};

    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_8_4L_MT));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouch5Mt11BitV29(points);
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_2Mt_10Bit_Two_TouchesArePresent)
{
    constexpr static std::initializer_list<V28::Point> points = {{7, 8, 0, 0}, {9, 9, 0, 0}};

    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_8_4P_MT));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouch2Mt10Bit(points);
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_2Mt_11Bit_Two_TouchesArePresent)
{
    constexpr static std::initializer_list<V28::Point> points = {{7, 8, 0, 0}, {9, 9, 0, 0}};

    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, TWO_TOUCH_MAX, DCSD_12_0P_MT));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouch2Mt11Bit(points);
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_TL_10Bit_One_TouchIsPresent)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, ONE_TOUCH_MAX, DCSD84_NOMT));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouchLite(8, 3, false);
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V29_5Mt_11Bit_FiveTouchesArePresent_with_int_type)
{
    constexpr static std::initializer_list<V29::Point> points = {
        {1, 2}, {3, 4}, {5, 6}, {7, 8}, {9, 9}};

    env_.setupi2cVersion(RawVersion(VERSION_29, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_TOUCH;
    setIntType(intType);

    RawPacket rawPaket = RawTouch5Mt11BitV29(points);

    sendIntType();
    processMessage(rawPaket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_KnobEvents_Valid)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_KNOB;
    setIntType(intType);

    RawPacket rawPacket =
        RawKnobControl({10, KnobDirection::KNOB_INC_POS}, {10, KnobDirection::KNOB_INC_POS});
    sendIntType();
    processMessage(rawPacket);

    rawPacket =
        RawKnobControl({10, KnobDirection::KNOB_DEC_POS}, {10, KnobDirection::KNOB_DEC_POS});
    sendIntType();
    processMessage(rawPacket);

    rawPacket =
        RawKnobControl({0, KnobDirection::KNOB_NO_CHANGE}, {0, KnobDirection::KNOB_NO_CHANGE});
    sendIntType();
    processMessage(rawPacket);
}

TEST_F(I_MRL15860_ReadDcsdEvents, DISABLED_V28_ButtonEvents_Valid)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    const IntType intType = IntType::INT_TYPE_BUTTON;
    setIntType(intType);

    RawPacket rawPacket =
        RawButtonControl(ButtonMask::MUTE | ButtonMask::SCREEN_OFF | ButtonMask::BROWSE_ENTER);

    sendIntType();
    processMessage(rawPacket);

    rawPacket = RawButtonControl(ButtonMask::SCREEN_OFF | ButtonMask::BROWSE_ENTER);
    sendIntType();
    processMessage(rawPacket);

    rawPacket = RawButtonControl(ButtonMask::SCREEN_OFF);
    sendIntType();
    processMessage(rawPacket);
}
