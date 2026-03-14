/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MeDevInfoConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

// 256KB
const uint32_t ME_DEVINFO_IMAGE_SIZE = 256 * 1024;
const uint32_t ME_DEVINFO_IMAGE_OFFSET = 0;

const char* MeDevInfoConfig::getMeDevInfoPath()
{
    return "/dev/block/bootdevice/by-name/me-devinfo";
}

const char* MeDevInfoConfig::getBackupPath()
{
    return "/data/vendor/diagdaemon/backup/me-dev.dat";
}

const char* MeDevInfoConfig::getBackupTmpPath()
{
    return "/data/vendor/diagdaemon/backup/me-dev.tmp";
}

uint32_t MeDevInfoConfig::getImageSize()
{
    return ME_DEVINFO_IMAGE_SIZE;
}

uint32_t MeDevInfoConfig::getImageOffset()
{
    return ME_DEVINFO_IMAGE_OFFSET;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com