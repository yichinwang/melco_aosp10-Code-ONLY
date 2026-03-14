/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "devinfo_partition_config.h"

#include "devinfo_common.h"

#include "debug_logger.h"

#include <errno.h>
#include <fcntl.h>
#include <linux/fs.h>
#include <sys/ioctl.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

DevinfoPartitionConfig::DevinfoPartitionConfig(IIoDevice& ioDevice)
    : ioDevice_{ioDevice}
{
    auto blockSize = readBlockSize();

    blockSize = validateBlockSize(blockSize);

    if (blockSize > 0) {
        offset_ = blockSize * (DCSD_PARTITION_NUM - 1);
        size_ = blockSize * DCSD_PARTITION_SIZE_BLOCKS;
        MLOGI(log::id, log::DevinfoPartitionConfigValidBlockSize, blockSize, offset_, size_);
    }
    else {
        MLOGW(log::id, log::DevinfoPartitionConfigCannotGetBlockSize);
    }
}

uint32_t DevinfoPartitionConfig::validateBlockSize(uint32_t blockSize)
{
    uint32_t ret = 0;

    if (blockSize == EMMC_BLOCK_SIZE) {
        MLOGI(log::id, log::DevinfoPartitionConfigValidateBlockSizeEmmc);
        ret = EMMC_BLOCK_SIZE;
    }
    else if (blockSize == UFS_BLOCK_SIZE) {
        MLOGI(log::id, log::DevinfoPartitionConfigValidateBlockSizeUfs);
        ret = UFS_BLOCK_SIZE;
    }
    else {
        MLOGW(log::id, log::DevinfoPartitionConfigValidateBlockSizeInvalid, blockSize);
    }

    return ret;
}

uint32_t DevinfoPartitionConfig::readBlockSize()
{
    uint32_t blockSize = 0;
    const int fd = ioDevice_.open(FILE_PATH, O_RDONLY);

    if (fd > 0) {
        const int ret = ioDevice_.ioctl(fd, BLKPBSZGET, &blockSize);

        if (ret < 0) {
            MLOGW(log::id, log::DevinfoPartitionConfigReadBlockSizeCannotIoctl, ret, errno);
        }

        ioDevice_.close(fd);
    }
    else {
        MLOGW(log::id, log::DevinfoPartitionConfigReadBlockSizeCannotOpen, errno);
    }

    return blockSize;
}

uint32_t DevinfoPartitionConfig::getDcsdPartitionOffset() const { return offset_; }
uint32_t DevinfoPartitionConfig::getDcsdPartitionSize() const { return size_; }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
