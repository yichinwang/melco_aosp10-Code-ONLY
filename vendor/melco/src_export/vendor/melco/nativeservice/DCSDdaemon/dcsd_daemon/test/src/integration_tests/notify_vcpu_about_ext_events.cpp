/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <CpuCom.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <string.h>

#include "CpuCom.h"
#include "CpuCommand.h"
#include "dcsd_event_reader.h"
#include "event_adapter.h"
#include "gpio_interrupt_handler.h"
#include "i2c_handler.h"
#include "inputdevice.h"
#include "protocol_handler.h"
#include "vcpu_informer.h"

#include "sysapi/isysstub.h"
#include "sysapi/system_methods_wrapper.h"

#include "helpers/button_control_builder.h"
#include "helpers/environment/environment.h"
#include "helpers/int_type_builder.h"
#include "helpers/knob_control_builder.h"
#include "helpers/substitutor/common.h"
#include "helpers/substitutor/irq_gpio_imitator.h"
#include "helpers/substitutor/system_call_substitutor.h"
#include "helpers/touch_builder.h"
#include "helpers/version_builder.h"

namespace units = com::mitsubishielectric::ahu;
using namespace units::dcsd_daemon;
using namespace units::cpucom;
using namespace units::common;

enum KeyPosition {
    KEY_ENTER_OR_BROWSE = 0x01,
    /**
     * Bit mask of "Screen off" button for HW key map.
     */
    KEY_SCREEN_OFF = 0x02,
    /**
     * Bit mask of "Mute" button for HW key map.
     */
    KEY_MUTE_LOCAL = 0x04,
    /**
     * @brief KEY_SCREEN_OFF_RSP Bit mask of "Screen off" button for responce
     */
    KEY_SCREEN_OFF_RSP = 0x08
};

enum {
    /**
     * @brief KEY_SUB_CMD
     */
    KEY_SUB_CMD = 0x07,
    /**
     * @brief SCROLLED_SUB_CMD
     */
    SCROLLED_SUB_CMD = 0x08,
    /**
     * @brief KEY_OP_CMD Key operation Message
     */
    KEY_OP_CMD = 0x11,
    /**
     * @brief KEY_OP_RSP Key operation Responce
     */
    KEY_OP_RSP = 0x80
};

namespace {
/**
 * @brief KEY_MAP_ST_NOTIFICATION V-CPU responce to DCSD HW Key map state or knob tune/scroll
 */
const CpuCommand KEY_MAP_ST_NOTIFICATION = std::make_pair(KEY_OP_CMD, KEY_OP_RSP);

const CpuCommand CPU_COMMAND_BUTTON = std::make_pair(KEY_OP_CMD, KEY_SUB_CMD);

const CpuCommand CPU_COMMAND_KNOB = std::make_pair(KEY_OP_CMD, SCROLLED_SUB_CMD);

const uint8_t RETRY_MAX_COUNT = 5;

const int TIMEOUT_ON_RETRY_MS = 550;

const int FIVE_TOUCH_MAX = 5;

const int VERSION_28 = 1;

const std::chrono::milliseconds CPU_RESPONSE_TIMEOUT_MS{10};

std::condition_variable notifier_;
std::mutex mutex_;
}  // namespace

class CpuComExt : public ICpuCom {
public:
    void send(const CpuCommand& command, const std::vector<uint8_t>& data) override
    {
        sendCount_++;
        cpuCommand_ = command;
        data_ = data;

        if (sendCount_ == 1) {
            notifier_.notify_all();
        }

        if (!withoutResponse_) {
            VCpuRespond rsp = makeExpectedResult(cpuCommand_, data_);
            listener_->onReceiveCommand(rsp.first, rsp.second);
        }
    }

    void subscribe(const CpuCommand&, ICpuCommandListener* listener) override
    {
        listener_ = listener;
    }

    void setCaseWithoutResponse(bool requiredCase) override { withoutResponse_ = requiredCase; }

    int getSendCount() override { return sendCount_; }

    VCpuRespond makeExpectedResult(const CpuCommand& cmd, const std::vector<uint8_t>& data)
    {
        VCpuRespond result;
        result.first = KEY_MAP_ST_NOTIFICATION;
        uint8_t rspData{};
        switch (cmd.second) {
        case KEY_SUB_CMD:
            rspData = (data[0] & KEY_ENTER_OR_BROWSE) | (data[0] & KEY_MUTE_LOCAL) |
                      (data[0] & KEY_SCREEN_OFF ? KEY_SCREEN_OFF_RSP : 0x00);
            result.first.second = KEY_SUB_CMD;
            break;

        case SCROLLED_SUB_CMD:
            rspData = (data[0] & 0x3F) | (((data[1] & 0x03) << 6) & 0xFF);
            result.first.second = SCROLLED_SUB_CMD;
            break;
        }

        result.second.push_back(rspData);
        return result;
    }

    CpuCommand getCommand() override { return cpuCommand_; }

    std::vector<uint8_t>& getData() override { return data_; }

private:
    CpuCommand cpuCommand_;
    std::vector<uint8_t> data_;
    ICpuCommandListener* listener_;
    bool withoutResponse_;
    int sendCount_;
};

class DcsdVCpuInformerExt : public DcsdVCpuInformer {
public:
    DcsdVCpuInformerExt(std::unique_ptr<ICpuCom> cpu)
        : DcsdVCpuInformer(std::move(cpu))
    {
    }

    CpuCommand getCommand() { return cpu_->getCommand(); }

    std::vector<uint8_t> getData() { return cpu_->getData(); }

    void setsendCase(bool requiredCase) { cpu_->setCaseWithoutResponse(requiredCase); }

    int getSendCount() { return cpu_->getSendCount(); }
};

class I_MRL17073_NotifyVCPU : public ::testing::Test {
public:
    DcsdDaemonEnvironment env_;
    std::shared_ptr<DcsdVCpuInformerExt> dcsdVcpuInformerExt_;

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

    void startUpDaemon()
    {
        env_.preInitializationDone();
        env_.waitTillSetupDone();

        dcsdVcpuInformerExt_ = std::make_shared<DcsdVCpuInformerExt>(std::make_unique<CpuComExt>());
        env_.addExtraListener(std::static_pointer_cast<IDcsdEventListener>(dcsdVcpuInformerExt_));

        env_.listenersSetupFinished();
    }

    void sendMessage(const std::vector<uint8_t>& data)
    {
        env_.addSubstitutedDataToI2C(intTypePacket_.getRawPacket());
        env_.addSubstitutedDataToI2C(data);

        env_.imitInterrupt();
        std::this_thread::sleep_for(std::chrono::milliseconds(350));
    }

    void sendMessageWithoutResponce(const std::vector<uint8_t>& data)
    {
        std::unique_lock<std::mutex> lock(mutex_);
        env_.addSubstitutedDataToI2C(intTypePacket_.getRawPacket());
        env_.addSubstitutedDataToI2C(data);

        dcsdVcpuInformerExt_->setsendCase(true);

        env_.imitInterrupt();
        notifier_.wait_for(lock, CPU_RESPONSE_TIMEOUT_MS);

        std::this_thread::sleep_for(std::chrono::milliseconds(TIMEOUT_ON_RETRY_MS));

        ASSERT_EQ(RETRY_MAX_COUNT, dcsdVcpuInformerExt_->getSendCount());
    }

    void processMessage(const RawPacket rawPacket)
    {
        sendMessage(rawPacket.getRawPacket());

        verify(rawPacket);
    }

    void verify(RawPacket rawPacket)
    {
        CpuCommand cmd = std::make_pair<uint8_t>(0, 0);
        if (dcsdVcpuInformerExt_->getCommand() == CPU_COMMAND_KNOB) {
            cmd = CPU_COMMAND_KNOB;
            ASSERT_EQ(rawPacket.getRawPacket()[0] & 0x3f, dcsdVcpuInformerExt_->getData()[0]);
            ASSERT_EQ((rawPacket.getRawPacket()[0] & 0xc0) >> 6,
                      dcsdVcpuInformerExt_->getData()[1] & 0x03);
        }
        else if (dcsdVcpuInformerExt_->getCommand() == CPU_COMMAND_BUTTON) {
            cmd = CPU_COMMAND_BUTTON;
            ASSERT_EQ(rawPacket.getRawPacket()[0] & 0x07,
                      dcsdVcpuInformerExt_->getData()[0] & 0x07);
        }

        ASSERT_EQ(cmd, dcsdVcpuInformerExt_->getCommand());
    }

private:
    void TestBody() override {}

    void clearSysData()
    {
        std::dynamic_pointer_cast<TouchDeviceImitator>(
            env_.system_->getImplementationByName(TOUCH_DEVICE_NAME))
            ->clearEvents();
    }

    RawPacket intTypePacket_ = RawIntType(IntType::INT_TYPE_INVALID);
    IntType intType_;
};

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_Mute_ScreenOff_BrowseEnter)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket =
        RawButtonControl(ButtonMask::MUTE | ButtonMask::SCREEN_OFF | ButtonMask::BROWSE_ENTER);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_Mute_ScreenOff)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::MUTE | ButtonMask::SCREEN_OFF);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_Mute_BrowseEnter)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::MUTE | ButtonMask::BROWSE_ENTER);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_Mute)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::MUTE);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_ScreenOff_BrowseEnter)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::SCREEN_OFF | ButtonMask::BROWSE_ENTER);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_ScreenOff)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::SCREEN_OFF);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_BrowseEnter)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::BROWSE_ENTER);
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_Empty)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(static_cast<ButtonMask>(0));
    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_KnobEvent_IncPos)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_KNOB);

    RawPacket rawPacket =
        RawKnobControl({20, KnobDirection::KNOB_INC_POS}, {0, KnobDirection::KNOB_NO_CHANGE});
    sendMessage(rawPacket.getRawPacket());
    verify(rawPacket);

    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_KnobEvent_DecPos)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_KNOB);

    RawPacket rawPacket =
        RawKnobControl({30, KnobDirection::KNOB_DEC_POS}, {0, KnobDirection::KNOB_NO_CHANGE});
    sendMessage(rawPacket.getRawPacket());
    verify(rawPacket);

    processMessage(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_KnobEvent_NoChange)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_KNOB);

    RawPacket rawPacket =
        RawKnobControl({0, KnobDirection::KNOB_NO_CHANGE}, {0, KnobDirection::KNOB_NO_CHANGE});
    sendMessage(rawPacket.getRawPacket());
    verify(rawPacket);
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_ButtonEvent_WithoutResponce)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_BUTTON);

    RawPacket rawPacket = RawButtonControl(ButtonMask::SCREEN_OFF);
    sendMessageWithoutResponce(rawPacket.getRawPacket());
}

TEST_F(I_MRL17073_NotifyVCPU, DISABLED_V28_KnobEvent_WithoutResponce)
{
    env_.setupi2cVersion(RawVersion(VERSION_28, 2, 3, FIVE_TOUCH_MAX, DCSD_7_0L_MT_CL));
    startUpDaemon();

    setIntType(IntType::INT_TYPE_KNOB);

    RawPacket rawPacket =
        RawKnobControl({30, KnobDirection::KNOB_DEC_POS}, {0, KnobDirection::KNOB_NO_CHANGE});

    sendMessageWithoutResponce(rawPacket.getRawPacket());
}
