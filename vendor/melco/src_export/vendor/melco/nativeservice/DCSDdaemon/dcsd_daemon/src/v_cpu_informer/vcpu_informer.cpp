/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <chrono>

#include "DcsdLog.h"
#include "DcsdParser.h"
#include "dcsd_constants.h"
#include "debug_logger.h"
#include "vcpu_informer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

/**
 * Bit mask of "Browse" or "Enter" button for HW key map.
 */
static const uint8_t KEY_ENTER_OR_BROWSE = 0x01;
/**
 * Bit mask of "Screen off" button for HW key map.
 */
static const uint8_t KEY_SCREEN_OFF = 0x02;
/**
 * Bit mask of "Mute" button for HW key map.
 */
static const uint8_t KEY_MUTE = 0x04;
/**
 * @brief KEY_SCREEN_OFF_RSP Bit mask of "Screen off" button for responce
 */
static const uint8_t KEY_SCREEN_OFF_RSP = 0x08;
/**
 * @brief KEY_SUB_CMD
 */
static const uint8_t KEY_SUB_CMD = 0x07;
/**
 * @brief SCROLLED_SUB_CMD
 */
static const uint8_t SCROLLED_SUB_CMD = 0x08;
/**
 * @brief KEY_OP_CMD Key operation Message
 */
static const uint8_t KEY_OP_CMD = 0x11;
/**
 * @brief KEY_OP_RSP Key operation Responce
 */
static const uint8_t KEY_OP_RSP = 0x80;

/**
 * V-CPU command of DCSD HW Key map state.
 *
 * Command definition:
 * CMD - 0x011h
 * SUB CMD - 0x07h
 * Data 1 - bit map with pressed keys: KEY_ENTER_OR_BROWSE | KEY_SCREEN_OFF | KEY_MUTE
 */
static const common::CpuCommand KEY_PRESSED_CMD = std::make_pair(KEY_OP_CMD, KEY_SUB_CMD);

/**
 * V-CPU command of KNOB state.
 *
 * Command definition:
 * CMD - 0x11h
 * SUB CMD - 0x08h
 * Data 1 - KNOB delta can be from 0 to 63.
 * Data 2 - bit map with knob key: VOL_DEC | VOL_INC
 */
static const common::CpuCommand VOL_SCROLLED_CMD = std::make_pair(KEY_OP_CMD, SCROLLED_SUB_CMD);

/**
 * Invalid V-CPU command. Should be never sent to V-CPU.
 */
static const common::CpuCommand INVALID_CMD = std::make_pair(0x00, 0x00);

/**
 * Required time to wait response from V-CPU
 */
static const std::chrono::milliseconds CPU_RESPONSE_TIMEOUT{100};

/**
 * @brief KEY_MAP_ST_NOTIFICATION V-CPU responce to DCSD HW Key map state or knob tune/scroll
 */
static const common::CpuCommand KEY_MAP_ST_NOTIFICATION = std::make_pair(KEY_OP_CMD, KEY_OP_RSP);

/**
 * Count of retry if responce didn't come
 */
static const uint8_t RETRY_MAX_COUNT = 5;

std::shared_ptr<DcsdVCpuInformer> DcsdVCpuInformer::me_ = nullptr;

DcsdVCpuInformer::DcsdVCpuInformer()
    : cpu_(cpucom::ICpuCom::create())
    , listener_(*this)
{
    cpu_->subscribe(KEY_MAP_ST_NOTIFICATION, &listener_);

    notifierThread = std::thread(&DcsdVCpuInformer::notifyHandler, this);
    notifierThread.detach();
}

DcsdVCpuInformer::DcsdVCpuInformer(std::unique_ptr<cpucom::ICpuCom> cpu)
    : cpu_(std::move(cpu))
    , listener_(*this)
{
    cpu_->subscribe(KEY_MAP_ST_NOTIFICATION, &listener_);

    notifierThread = std::thread(&DcsdVCpuInformer::notifyHandler, this);
    notifierThread.detach();
}

DcsdVCpuInformer::~DcsdVCpuInformer()
{
    std::unique_lock<std::mutex> lock(notifierThreadExit_);
    notifierThreadDone = true;
    cpuQueueNotifier_.notify_all();
    notifierThreadDone_.wait(lock);
}

std::shared_ptr<DcsdVCpuInformer> DcsdVCpuInformer::getInformer()
{
    if (me_ == nullptr) {
        try {
            // This is a trick to enable make_shared use private constructor
            struct MakeSharedEnabler : public DcsdVCpuInformer {};
            me_ = std::make_shared<MakeSharedEnabler>();
        }
        catch (const std::bad_alloc& ex) {
        }
    }
    return me_;
}

void DcsdVCpuInformer::notify(const DcsdEvent& event)
{
    common::CpuCommand cmd = INVALID_CMD;
    std::vector<uint8_t> data;

    DcsdParser parser;
    if (event.id == BUTTON_CTRL_ID) {
        auto p = std::static_pointer_cast<DcsdButtonControl>(parser.parse(event));
        uint8_t msgBody = (p->getScreenOffButtonDown() ? KEY_SCREEN_OFF : 0x00) |
                          (p->getMuteButtonDown() ? KEY_MUTE : 0x00) |
                          (p->getBrowiseEnterButtonDown() ? KEY_ENTER_OR_BROWSE : 0x00);
        cmd = KEY_PRESSED_CMD;
        data.push_back(msgBody);
    }

    if (cmd != INVALID_CMD) {
        cpuQueueMutex_.lock();
        cpuQueue_.push(std::make_pair(cmd, data));
        cpuQueueMutex_.unlock();
        cpuQueueNotifier_.notify_all();
    }
}

void DcsdVCpuInformer::notifyHandler()
{
    std::unique_lock<std::mutex> lock(cpuQueueMutex_);
    while (!notifierThreadDone) {
        if (cpuQueue_.empty()) {
            cpuQueueNotifier_.wait(lock);
            continue;
        }

        auto notification = cpuQueue_.front();
        cpuQueue_.pop();
        if (notifyCpu(notification.first, notification.second)) {
            auto cmd = notification.first;
            MLOGW(id, VcpuInformerNotifyFail, cmd.first, cmd.second);
            LOGE("CpuCommand [%d,%d] was not sent VCpu does not respond\n", cmd.first, cmd.second);
        }
    }
    notifierThreadDone_.notify_all();
}

bool DcsdVCpuInformer::notifyCpu(const common::CpuCommand& cmd, const std::vector<uint8_t>& data)
{
    bool vcpuNotRespond = true;
    std::unique_lock<std::mutex> lock(cpuMutex_);

    cpuExpectedResult_ = makeExpectedResult(cmd, data);

    for (int counter = RETRY_MAX_COUNT; counter > 0; --counter) {
        if (cpuDeliveryStatus_) {
            cpuDeliveryStatus_ = false;
            vcpuNotRespond = false;
            break;
        }

        cpu_->send(cmd, data);
        cpuDeliveryNotifier_.wait_for(lock, CPU_RESPONSE_TIMEOUT);
    }
    return vcpuNotRespond;
}

void DcsdVCpuInformer::receiveCpuResult(const common::CpuCommand& cmd,
                                        const std::vector<uint8_t>& data)
{
    if (checkExpectedResult(cmd, data)) {
        cpuDeliveryStatus_ = true;
        cpuDeliveryNotifier_.notify_all();
    }
    else {
        MLOGW(id, VcpuInformerReceiveCpuResultUnexpected, cmd.first, cmd.second);
        LOGE("receiveCpuResult [%d,%d] was sent to VCpu but respond is unexpected\n", cmd.first,
             cmd.second);
    }
}

VCpuRespond DcsdVCpuInformer::makeExpectedResult(const common::CpuCommand& cmd,
                                                 const std::vector<uint8_t>& data)
{
    VCpuRespond result;
    result.first = KEY_MAP_ST_NOTIFICATION;
    uint8_t check = 0x00;
    switch (cmd.second) {
    case KEY_SUB_CMD: {
        check = (data[0] & KEY_ENTER_OR_BROWSE) | (data[0] & KEY_MUTE) |
                (data[0] & KEY_SCREEN_OFF ? KEY_SCREEN_OFF_RSP : 0x00);
        result.first.second = KEY_SUB_CMD;
        result.second = std::vector<uint8_t>{check};
    } break;
    case SCROLLED_SUB_CMD: {
        check = (data[0] & 0x3F) | (((data[1] & 0x03) << 6) & 0xFF);
        result.first.second = SCROLLED_SUB_CMD;
        result.second = std::vector<uint8_t>{0, 0, check};
    } break;
    }

    return result;
}

bool DcsdVCpuInformer::checkExpectedResult(const common::CpuCommand& cmd,
                                           const std::vector<uint8_t>& data)
{
    bool result = false;
    if (cmd.first == cpuExpectedResult_.first.first) {
        switch (cpuExpectedResult_.first.second) {
        case KEY_SUB_CMD:
            result = (cpuExpectedResult_.second[0] == data[0]);
            if (!result) {
                MLOGD(id, VcpuInformerCheckVcpuStateUnexpected, data[0],
                      cpuExpectedResult_.second[0]);
            }
            break;

        case SCROLLED_SUB_CMD:
            result = (cpuExpectedResult_.second[2] == data[2]);
            if (!result) {
                MLOGD(id, VcpuInformerCheckVcpuStateUnexpected, data[2],
                      cpuExpectedResult_.second[2]);
            }
            break;
        }
    }
    else {
        MLOGI(id, VcpuInformerCheckCmdIdInvalid, cmd.first, cpuExpectedResult_.first.first);
    }
    return result;
}

DcsdVCpuInformer::VCpuResponseListener::VCpuResponseListener(DcsdVCpuInformer& parent)
    : parent_(parent)
{
}
void DcsdVCpuInformer::VCpuResponseListener::onReceiveCommand(const common::CpuCommand& command,
                                                              const std::vector<uint8_t>& data)
{
    parent_.receiveCpuResult(command, data);
}

void DcsdVCpuInformer::notifyKnobStateChanged(uint8_t value, DcsdKnobDirection direction)
{
    common::CpuCommand cmd = VOL_SCROLLED_CMD;
    std::vector<uint8_t> data;

    data.push_back(value);
    data.push_back(direction);

    cpuQueueMutex_.lock();
    cpuQueue_.push(std::make_pair(cmd, data));
    cpuQueueMutex_.unlock();
    cpuQueueNotifier_.notify_all();
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
