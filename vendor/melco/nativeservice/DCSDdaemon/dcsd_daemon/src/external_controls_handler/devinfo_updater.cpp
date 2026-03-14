/*
 * COPYRIGHT (C) 2019-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "devinfo_updater.h"
#include "DcsdLog.h"
#include "common/dcsd_constants.h"
#include "debug_logger.h"
#include <fcntl.h>
#include <limits.h>
#include <poll.h>
#include <thread>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

DevinfoUpdater::DevinfoUpdater(IIoDevice& ioDevice,
                               IExecutor& multiThreadExecutor,
                               IDcsdTypeReader& reader,
                               IDevinfoPartitionConfig& config)
    : ioDevice_{ioDevice}
    , multiThreadExecutor_{multiThreadExecutor}
    , partitionSize_{config.getDcsdPartitionSize()}
    , partitionOffset_{config.getDcsdPartitionOffset()}
{
    auto type = reader.GetCurrentCsdType();
    if (type.getType() == DisplayType::ACSD_TYPE) {
        processDisplay(type);
    }
}

void DevinfoUpdater::setDisplayResolutionAndAngle(DcsdType type)
{
    auto iter =
        std::find_if(DCSD_TYPES.begin(), DCSD_TYPES.end(),
                     [&type](std::pair<DcsdType, DisplayType> pair) { return type == pair.first; });

    if (iter != DCSD_TYPES.end()) {
        auto type = iter->second;
        processDisplay(type);
    }
}

void DevinfoUpdater::clearDevinfo()
{
    const std::vector<char> emptyPartition(partitionSize_, EMPTY_BYTE);
    startUpdatingThread(emptyPartition);
}

void DevinfoUpdater::processDisplay(DisplayType type)
{
    if (type_ != type && type_.getType() != DisplayType::ACSD_TYPE) {
        type_ = type;
        const auto partition = type_.toVector();
        startUpdatingThread(partition);
    }
}

void DevinfoUpdater::startUpdatingThread(const std::vector<char>& partition)
{
    std::function<void(void)> task =
        std::bind(&DevinfoUpdater::readAndUpdateMeDevinfoFile, this, partition);
    multiThreadExecutor_.execute(task);
}

bool DevinfoUpdater::readAndUpdateMeDevinfoFile(const std::vector<char> partitionToWrite)
{
    std::lock_guard<std::mutex> lock{mutex_};
    bool result = false;
    int mdInfoFd;
    std::vector<char> dataFile(partitionSize_, 0);

    for (int i = 0; i < 16; i++) {
        if ((mdInfoFd = ioDevice_.open(FILE_PATH, O_RDWR)) > 0) {
            if (readMeDevinfoFile(dataFile, mdInfoFd)) {
                if (partitionToWrite != dataFile) {
                    if (writeMeDevinfoFile(partitionToWrite, mdInfoFd)) {
                        MLOGI(id, ExtCtrlHandlerDevinfoUpdaterWriteSuccess);
                        LOGI("DevinfoUpdater: Write success");
                        result = true;
                    }
                    else {
                        MLOGW(id, ExtCtrlHandlerDevinfoUpdaterWriteError);
                        LOGE("DevinfoUpdater: file write failed");
                    }
                }
                else {
                    MLOGI(id, ExtCtrlHandlerDevinfoUpdaterSameInfoInPartition);
                    LOGI("DevinfoUpdater: Same info in the partition");
                }
            }
            else {
                MLOGW(id, ExtCtrlHandlerDevinfoUpdaterReadError);
                LOGE("DevinfoUpdater: file read failed");
            }
            ioDevice_.close(mdInfoFd);
            break;
        }
        else {
            MLOGW(id, ExtCtrlHandlerDevinfoUpdaterOpenError);
            LOGE("DevinfoUpdater: open failed, retry in 15 ms");
            std::this_thread::sleep_for(std::chrono::milliseconds(15));
        }
    }
    return result;
}

bool DevinfoUpdater::readMeDevinfoFile(std::vector<char>& file, int fd)
{
    ioDevice_.lseek(fd, partitionOffset_, SEEK_SET);
    const int size = ioDevice_.read(fd, file.data(), partitionSize_);
    return size == partitionSize_;
}

bool DevinfoUpdater::writeMeDevinfoFile(std::vector<char> file, int fd)
{
    if (file.size() > partitionSize_) {
        return false;
    }

    // align vector size to sub partition size
    file.resize(partitionSize_, 0);

    ioDevice_.lseek(fd, partitionOffset_, SEEK_SET);
    const int size = ioDevice_.write(fd, file.data(), partitionSize_);
    return size == partitionSize_;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
