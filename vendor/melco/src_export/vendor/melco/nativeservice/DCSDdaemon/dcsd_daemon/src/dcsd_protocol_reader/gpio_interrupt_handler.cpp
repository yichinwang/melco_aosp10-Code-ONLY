/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gpio_interrupt_handler.h"
#include "DcsdLog.h"
#include "debug_logger/debug_logger.h"
#include <fcntl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

namespace {

const char* const SYSFS_SER_LINK_DET_PATH =
    "/sys/devices/platform/soc/88c000.i2c/i2c-3/3-000c/link_detect";

const char* const SYSFS_GPIO_NUM_PATH = "/sys/class/gpio/gpio%d/%s";

constexpr unsigned int GPIO_POLL_TIMEOUT_MS = 200;
constexpr unsigned int LINK_POLL_TIMEOUT_MS = 1000;
constexpr unsigned int POLL_STR_DELAY_MS = 1200;

}  // namespace

int InterruptHandler::linkDetectFd = 0;

bool InterruptHandler::resumeHandled_ = true;
EVpdState InterruptHandler::vpdState_ = EVpdState::APP_START_NA;
std::mutex InterruptHandler::vpdMutex_;
std::condition_variable InterruptHandler::vpdCondVar_;

bool InterruptHandler::initSerLinkDetectReader(IIoDevice& ioDevice)
{
    if (!(linkDetectFd > 0)) {
        linkDetectFd = ioDevice.open(SYSFS_SER_LINK_DET_PATH, O_RDONLY);
    }

    return linkDetectFd > 0;
}

bool InterruptHandler::isCableLinkDetected(IIoDevice& ioDevice,
                                           IWaitWrapper& waitWrapper,
                                           IMutexWrapper& mutexWrapper)
{
    if (!initSerLinkDetectReader(ioDevice)) {
        LOGE("Failed to init serializer link status reader");
        MLOGW(id, DcsdProtocolReaderInterruptHandlerReaderInitFail);
        return false;
    }
    std::unique_lock<std::mutex> lock{vpdMutex_};
    vpdCondVar_.wait(lock, [] { return vpdState_ != EVpdState::APP_STOP; });
    if (!resumeHandled_) {
        MLOGI(id, InterruptHandlerDelayAfterResume);
        mutexWrapper.unlockUnique(lock);
        waitWrapper.sleepForMs(POLL_STR_DELAY_MS);
        mutexWrapper.lockUnique(lock);
        resumeHandled_ = true;
    }
    ioDevice.lseek(linkDetectFd, 0, SEEK_SET);
    uint8_t readData;
    const ssize_t size = ioDevice.read(linkDetectFd, &readData, 1);
    bool cableLinkState = readData == '1';
    bool single_symbol_size = size == 1;

    if (single_symbol_size) {
        LOGI("Cable link is %s", cableLinkState ? "DETECTED" : "NOT DETECTED");
        MLOGI(id, DcsdProtocolReaderInterruptHandlerReaderCableLinkStatus,
              cableLinkState ? "DETECTED" : "NOT DETECTED");
    }
    else {
        LOGE("Failed to read serializer cable link detect status, %zd", size);
        MLOGW(id, DcsdProtocolReaderInterruptHandlerReaderCableLinkStatusFail, size);
    }

    mutexWrapper.unlockUnique(lock);

    return single_symbol_size && cableLinkState;
}

void InterruptHandler::onSystemStateChange(EVpdState vpdState)
{
    std::lock_guard<std::mutex> lock{vpdMutex_};
    vpdState_ = vpdState;
    if (vpdState_ == EVpdState::APP_RESUME) {
        resumeHandled_ = false;
    }
    vpdCondVar_.notify_all();
}

void InterruptHandler::waitForCableLinkDetect(IIoDevice& ioDevice,
                                              IWaitWrapper& waitWrapper,
                                              IMutexWrapper& mutexWrapper)
{
    while (!isCableLinkDetected(ioDevice, waitWrapper, mutexWrapper)) {
        waitWrapper.sleepForMs(LINK_POLL_TIMEOUT_MS);
    }
}

bool InterruptHandler::isFinishPollingAndClose()
{
    auto closeFd = [& pollThreadFd_ = pollThreadFd_, this]() {
        ioDevice_.close(pollThreadFd_);
        return false;
    };
    return !finishPolling_ || closeFd();
}

void InterruptHandler::handler()
{
    pollfd pollDesc{pollThreadFd_, POLLPRI | POLLERR, 0};
    char irqGpioVal;

    if (!informOnceDone) {
        informOnceDone = true;
        onFirstConnect_();
    }

    ioDevice_.lseek(pollDesc.fd, 0, SEEK_SET);
    ssize_t size = ioDevice_.read(pollDesc.fd, &irqGpioVal, 1);

    while (size == 1 && irqGpioVal == '0') {
        int ret_ = onInterrupt_();

        if (ret_ < 0) {
            bool cableLinkState = isCableLinkDetected(ioDevice_, waitWrapper_, mutexWrapper_);

            if (!cableLinkState) {
                waitForCableLinkDetect(ioDevice_, waitWrapper_, mutexWrapper_);
            }
            else {
                break;
            }
        }

        ioDevice_.lseek(pollDesc.fd, 0, SEEK_SET);
        size = ioDevice_.read(pollDesc.fd, &irqGpioVal, 1);
    }

    int ret;
    do {
        std::unique_lock<std::mutex> lock{vpdMutex_};
        waitWrapper_.wait(vpdCondVar_, lock, [] { return vpdState_ != EVpdState::APP_STOP; });
        if (!resumeHandled_) {
            MLOGI(id, InterruptHandlerDelayAfterResume);
            mutexWrapper_.unlockUnique(lock);
            waitWrapper_.sleepForMs(POLL_STR_DELAY_MS);
            mutexWrapper_.lockUnique(lock);
            resumeHandled_ = true;
        }
        mutexWrapper_.unlockUnique(lock);
        ret = ioDevice_.poll(&pollDesc, 1, GPIO_POLL_TIMEOUT_MS);
    } while (!ret);

    if (ret < 0) {
        LOGE("IntHandler -> Failed to poll, %d", ret);
        MLOGW(id, DcsdProtocolReaderInterruptHandlerReaderPollFail, ret);
        finishPolling_ = true;
    }
}

void InterruptHandler::terminate()
{
    finishPolling_ = true;
    if (InterruptHandler::linkDetectFd > 0) {
        ioDevice_.close(InterruptHandler::linkDetectFd);
        InterruptHandler::linkDetectFd = 0;
    }
}

InterruptHandler::InterruptHandler(IIoDevice& ioDevice,
                                   IPeriodicTaskExecutor& periodicTaskExecutor,
                                   IWaitWrapper& waitWrapper,
                                   IMutexWrapper& mutexWrapper,
                                   uint32_t gpioIrqNum,
                                   InterruptFunc interruptFunc,
                                   SerialLoggerFunc firstConnection)
    : ioDevice_{ioDevice}
    , periodicTaskExecutor_{periodicTaskExecutor}
    , waitWrapper_{waitWrapper}
    , mutexWrapper_{mutexWrapper}
    , gpioIrqNum_{gpioIrqNum}
    , onInterrupt_{interruptFunc}
    , finishPolling_{false}
    , exception_{"IntHandler -> "}
    , onFirstConnect_{firstConnection}
    , informOnceDone(false)
{
    std::array<char, PATH_MAX> path;

    const char* const SYSFS_GPIO_DIR_ATTR = "direction";
    const char* const DCSD_TS_IRQ_GPIO_DIR = "in";
    writeAttribute(SYSFS_GPIO_DIR_ATTR, DCSD_TS_IRQ_GPIO_DIR);
    const char* const SYSFS_GPIO_EDGE_ATTR = "edge";
    const char* const DCSD_TS_IRQ_GPIO_EDGE = "falling";
    writeAttribute(SYSFS_GPIO_EDGE_ATTR, DCSD_TS_IRQ_GPIO_EDGE);
    const char* const SYSFS_GPIO_VALUE_ATTR = "value";
    const auto result = snprintf(path.data(), PATH_MAX, SYSFS_GPIO_NUM_PATH, DCSD_TS_IRQ_GPIO_NUM,
             SYSFS_GPIO_VALUE_ATTR);
    if (result < 0) {
        terminate();
        throw exception_("Failed to create path for GPIO %d", DCSD_TS_IRQ_GPIO_NUM);
    }


    LOGI("Opening IRQ GPIO, %s", path.data());
    pollThreadFd_ = ioDevice_.open(path.data(), O_RDONLY);
    if (pollThreadFd_ < 0) {
        terminate();
        throw exception_("Failed to open %s", path.data());
    }

    std::function<void(void)> handlerTask = std::bind(&InterruptHandler::handler, this);
    std::function<int(void)> termCondFunc =
        std::bind(&InterruptHandler::isFinishPollingAndClose, this);
    taskFuture_ = periodicTaskExecutor_.submit(handlerTask, termCondFunc);
    if (!initSerLinkDetectReader(ioDevice_)) {
        terminate();
        throw exception_("Failed to init serializer link status reader\n");
    }
}

InterruptHandler::~InterruptHandler()
{
    terminate();
    taskFuture_.get();
}

void InterruptHandler::writeAttribute(const char* attr, const char* value)
{
    std::array<char, PATH_MAX> path;

    if (snprintf(path.data(), path.size(), SYSFS_GPIO_NUM_PATH, gpioIrqNum_, attr) < 0) {
        terminate();
        throw exception_("writeAttribute() failed to create path for GPIO %d\n", gpioIrqNum_);
    }
    const int fd = ioDevice_.open(path.data(), O_WRONLY);
    if (fd < 0) {
        terminate();
        throw exception_("writeAttribute() failed to open %s for writing\n", path.data());
    }

    const ssize_t size = ioDevice_.write(fd, static_cast<const void*>(value), strlen(value));
    ioDevice_.close(fd);
    if (size < 0) {
        terminate();
        throw exception_("Failed to set attribute %s to %s\n", attr, value);
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
