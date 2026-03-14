/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DiagDaemonLog.h"
#include "MeDevInfoConfig.h"
#include "MeDevInfoDevice.h"

#include <errno.h>
#include <fcntl.h>
#include <linux/fs.h>
#include <limits.h>
#include <Log.h>
#include <stdint.h>
#include <sys/ioctl.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

MeDevInfoDevice::MeDevInfoDevice() :
    mPartionSize(0),
    mMeDevInfoConfig(nullptr)
{
}

void MeDevInfoDevice::initialize(std::shared_ptr<IMeDevInfoConfig> meDevInfoConfig)
{
    mMeDevInfoConfig = meDevInfoConfig;
    mPartionSize = readBlockSize();
}

uint32_t MeDevInfoDevice::getPartionSize()
{
    return mPartionSize;
}

uint32_t MeDevInfoDevice::getImageSize()
{
    return mMeDevInfoConfig->getImageSize();
}

bool MeDevInfoDevice::validatePartition(int partition)
{
    uint32_t partitionsAvailable = 0;
    if (getPartionSize() > 0 && getImageSize() > mMeDevInfoConfig->getImageOffset() / getPartionSize()) {
        partitionsAvailable =
            (getImageSize() - mMeDevInfoConfig->getImageOffset()) / getPartionSize();
    }
    if (partition > 0 && partition <= partitionsAvailable) {
        return true;
    }
    MLOGE(common::diag_daemon, SubpartitionUpdate_InvalidPartition, partition);
    return false;
}

bool MeDevInfoDevice::storePartition(int partition, const std::string& source)
{
    return store(1, 0, source,
        partition, mMeDevInfoConfig->getImageOffset(), mMeDevInfoConfig->getMeDevInfoPath(), false);
}

bool MeDevInfoDevice::storePartitionTmp(int partition)
{
    return store(partition, mMeDevInfoConfig->getImageOffset(), mMeDevInfoConfig->getMeDevInfoPath(),
        1, 0, mMeDevInfoConfig->getBackupTmpPath(), true);
}

int MeDevInfoDevice::openDevice()
{
    return open(mMeDevInfoConfig->getMeDevInfoPath(), O_RDONLY);
}

void MeDevInfoDevice::closeDevice(int fd)
{
    if (fd > 0) {
        close(fd);
    }
}

int MeDevInfoDevice::getBlockSize(int fd, uint32_t& blockSize)
{
    return ioctl(fd, BLKPBSZGET, &blockSize);
}

FILE* MeDevInfoDevice::openDstFile(const std::string& destination, bool isAlwaysNew)
{
    FILE* file = isAlwaysNew ? nullptr : fopen(destination.c_str(), "rb+");
    if (file == nullptr) {
        file = fopen(destination.c_str(), "wb+");
        if (file == nullptr) {
            // error will be handled on caller side
        }
    }
    return file;
}

bool MeDevInfoDevice::store(int partitionSrc, int partitionSrcOffset, const std::string& source,
                            int partitionDst, int partitionDstOffset, const std::string& destination,
                            bool isAlwaysNew)
{
    if (validatePartition(partitionSrc) == false || validatePartition(partitionDst) == false)
        return false;
    if (partitionSrcOffset < 0 || partitionDstOffset < 0)
        return false;
    const int partionSize = getPartionSize();
    int startOffsetDst;
    int startOffsetSrc;
    //check for overflow of integers
    if(partionSize == 0) {
        startOffsetDst = partitionDstOffset;
        startOffsetSrc = partitionSrcOffset;
    } else {
        if (partitionDst - 1 == 0){
            startOffsetDst = partitionDstOffset;
        } else {
            int partStartOffsetDst = (partitionDst - 1) * partionSize;
            if (partStartOffsetDst / partionSize == (partitionDst - 1)) {
                if (partStartOffsetDst < (INT_MAX - partitionDstOffset)) {
                    startOffsetDst = partitionDstOffset + partStartOffsetDst;
                } else return false; 
            } else return false;
        }

        if (partitionSrc - 1 == 0){
            startOffsetSrc = partitionSrcOffset;
        } else {
            int partStartOffsetSrc = (partitionSrc - 1) * partionSize;
            if (partStartOffsetSrc / partionSize == (partitionSrc - 1)) {
                if (partStartOffsetSrc < (INT_MAX - partitionSrcOffset)) {
                    startOffsetSrc = partitionSrcOffset + partStartOffsetSrc;
                } else return false; 
            } else return false;
        }
    }
    std::vector<char> bufferSource(partionSize);

    FILE* fDst = openDstFile(destination.c_str(), isAlwaysNew);
    if (fDst == NULL) {
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToOpenFiles, destination.c_str());
        return false;
    }

    FILE* fSrc = fopen(source.c_str(), "rb");
    if (fSrc == NULL) {
        (void)fclose(fDst);
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToOpenFiles, source.c_str());
        return false;
    }

    if (fseek(fSrc, startOffsetSrc, SEEK_SET) != 0) {
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToSeekFile);
        (void)fclose(fSrc);
        (void)fclose(fDst);
        return false;
    }

    size_t readBytes = fread(&bufferSource[0], 1, partionSize, fSrc);
    MLOGI(common::diag_daemon, SubpartitionUpdate_Parameters, startOffsetSrc,
        partionSize, readBytes, source.c_str());
    if (readBytes == 0 || readBytes > partionSize) {
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToReadBuffer, readBytes);
        (void)fclose(fSrc);
        (void)fclose(fDst);
        return false;
    }

    if (fseek(fDst, startOffsetDst, SEEK_SET) != 0) {
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToSeekFile);
        (void)fclose(fSrc);
        (void)fclose(fDst);
        return false;
    }
    const size_t wroteBytes = fwrite(&bufferSource[0], 1, readBytes, fDst);
    if ((wroteBytes == 0U) || (wroteBytes != readBytes)) {
        (void)fclose(fSrc);
        (void)fclose(fDst);
        MLOGE(common::diag_daemon, SubpartitionUpdate_Write_Error, wroteBytes, destination.c_str());
        return false;
    }

    (void)fclose(fSrc);
    (void)fclose(fDst);
    MLOGI(common::diag_daemon, SubpartitionUpdate_Ok);
    return true;
}

uint32_t MeDevInfoDevice::readBlockSize()
{
    uint32_t blockSize = 0;
    const int fd = openDevice();

    if (fd > 0) {
        const int ret = getBlockSize(fd, blockSize);
        if (ret < 0) {
            blockSize = 0;
            MLOGE(common::diag_daemon, SubpartitionUpdate_ReadBlockSize_Error, ret, errno);
        }
        closeDevice(fd);
    }
    else {
        MLOGE(common::diag_daemon, SubpartitionUpdate_UnableToOpenFiles,
            mMeDevInfoConfig->getMeDevInfoPath());
    }

    return blockSize;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
