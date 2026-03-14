/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "lvds_serializer.h"
#include "debug_logger.h"

#include <algorithm>
#include <cstdlib>
#include <fcntl.h>
#include <limits.h>
#include <poll.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

namespace {

constexpr int POLL_STR_DELAY_MS = 1200;

class SerialReader {
public:
    SerialReader(I2CRegister value)
        : exception_("SerialReader -> ")
    {
        int ret =
            snprintf(fs_address_.data(), fs_address_.size(), SYSFS_SER_LINK_RERISTERS_PATH, value);
        if (ret < 0 || ret >= PATH_MAX) {
            throw exception_("Failed to build path for 0x%x ", value);
        }
    }

    virtual ~SerialReader() = default;

    uint8_t readRegister(IIoDevice& ioDevice) const
    {
        char value[5] = {};

        int regFd_ = ioDevice.open(fs_address_.data(), O_NONBLOCK | O_RDONLY);
        if (regFd_ < 0) {
            throw exception_("Failed to open %s", fs_address_);
        }

        ioDevice.lseek(regFd_, 0, SEEK_SET);
        ssize_t size;
        size = ioDevice.read(regFd_, value, 4);

        if (size != 4) {
            ioDevice.close(regFd_);
            throw exception_("Failed to read %s", fs_address_);
        }

        ioDevice.close(regFd_);

        return std::strtoul(value, nullptr, 16) & 0xFF;
    }

private:
    std::array<char, PATH_MAX> fs_address_;
    ExceptionFactory exception_;
};
}  // namespace

LVDSSerializer::LVDSSerializer(IIoDevice& ioDevice,
                               IPeriodicTaskExecutor& periodicTaskExecutor,
                               IWaitWrapper& waitWrapper,
                               IMutexWrapper& mutexWrapper,
                               std::weak_ptr<LogdogAdapterImpl> logger)
    : ioDevice_{ioDevice}
    , periodicTaskExecutor_{periodicTaskExecutor}
    , waitWrapper_{waitWrapper}
    , mutexWrapper_{mutexWrapper}
    , logger_(logger)
    , checkStateNeeded(true)
    , resumeHandled_{true}
    , vpdState_{EVpdState::APP_START_NA}
{
}

LVDSSerializer::~LVDSSerializer()
{
    checkStateNeeded = false;
    taskFuture_.get();
}

void LVDSSerializer::start()
{
    auto task = std::bind(&LVDSSerializer::checkIfStateChangedAndNotify, this);
    auto termCondFunc = std::bind(&LVDSSerializer::isCheckStateNeeded, this);
    taskFuture_ = periodicTaskExecutor_.submit(task, termCondFunc);
}

std::vector<I2CRegValue> LVDSSerializer::getRegisters()
{
    std::vector<I2CRegValue> ret(REGISTERS.size());
    std::transform(REGISTERS.begin(), REGISTERS.end(), ret.begin(), [this](I2CRegValue rv) {
        try {
            fillRegister(rv);
        }
        catch (std::logic_error& er) {
            MLOGW(id, LvdsSerializerFailedToFillRegister, er.what());
            LOGE("%s", er.what());
        }
        return rv;
    });

    return ret;
}

void LVDSSerializer::fillRegister(I2CRegValue& value)
{
    try {
        value.second = SerialReader(value.first).readRegister(ioDevice_);
    }
    catch (...) {
    }
}

void LVDSSerializer::onInitialization() { logger_.onInitialization(getRegisters()); }

void LVDSSerializer::onSystemStateChange(EVpdState vpdState)
{
    std::lock_guard<std::mutex> lock{vpdMutex_};
    vpdState_ = vpdState;
    if (vpdState_ == EVpdState::APP_RESUME) {
        resumeHandled_ = false;
    }
    vpdCondVar_.notify_all();
}

bool LVDSSerializer::isCheckStateNeeded() const { return checkStateNeeded; }

void LVDSSerializer::checkIfStateChangedAndNotify()
{
    std::unique_lock<std::mutex> lock{vpdMutex_};
    waitWrapper_.wait(vpdCondVar_, lock, [this] { return vpdState_ != EVpdState::APP_STOP; });
    if (!resumeHandled_) {
        MLOGI(id, LvdsSerializerDelayAfterResume);
        mutexWrapper_.unlockUnique(lock);
        waitWrapper_.sleepForMs(POLL_STR_DELAY_MS);
        mutexWrapper_.lockUnique(lock);
        resumeHandled_ = true;
    }
    I2CRegValue rg{generalStatus_};
    try {
        fillRegister(rg);
    }
    catch (std::logic_error& er) {
        MLOGW(id, LvdsSerializerFailedToFillRegister, er.what());
        LOGE("%s", er.what());
    }

    if (rg != generalStatus_) {
        logger_.onStateChanged(rg);
        MLOGD(id, LvdsSerializerGeneralRegisterChanged, rg.second);

        bool linkStatus = rg.second & 0x01;
        if (linkStatus != (generalStatus_.second & 0x01)) {
            notifyLinkStateChanged(linkStatus);
            MLOGD(id, LvdsSerializerLinkStatusChanged, linkStatus);
        }
        generalStatus_ = rg;
    }
    mutexWrapper_.unlockUnique(lock);
    waitWrapper_.waitMs(READ_GENERAL_STATUS_DELAY_MS);
}

void LVDSSerializer::registerListener(std::weak_ptr<ISerializerEventListener> listener)
{
    listeners_.push_back(listener);
}

void LVDSSerializer::notifyLinkStateChanged(bool cableLinkState)
{
    std::lock_guard<std::mutex> lock(mutexForListeners_);
    std::vector<std::weak_ptr<ISerializerEventListener>> clarified;
    std::copy_if(listeners_.begin(), listeners_.end(), std::back_inserter(clarified),
                 [&cableLinkState](std::weak_ptr<ISerializerEventListener> i) {
                     bool ret = false;
                     auto listener = i.lock();
                     if (listener) {
                         listener->onLinkStateChanged(cableLinkState);
                         ret = true;
                     }
                     return ret;
                 });
    listeners_ = clarified;
}
}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
