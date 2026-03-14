/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UpdateFileProvider.h"

#include "IZipFileReader.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static const std::string FIRMWARE_UPDATE_FILE = "firmware.bin";
static const std::string CONFIG_UPDATE_FILE = "configuration.tlv";

UpdateFileProvider::UpdateFileProvider(IZipFileReader& zipFileReader)
    : mZipFileReader{zipFileReader}
{
}

std::vector<uint8_t> UpdateFileProvider::readFwUpdateFile()
{
    return mZipFileReader.readEntryData(FIRMWARE_UPDATE_FILE);
}  // LCOV_EXCL_LINE

std::vector<uint8_t> UpdateFileProvider::readCfgUpdateFile()
{
    return mZipFileReader.readEntryData(CONFIG_UPDATE_FILE);
}  // LCOV_EXCL_LINE

bool UpdateFileProvider::isFwUpdateFileValid()
{
    return mZipFileReader.getEntrySize(FIRMWARE_UPDATE_FILE) > 0;
}

bool UpdateFileProvider::isCfgUpdateFileValid()
{
    return mZipFileReader.getEntrySize(CONFIG_UPDATE_FILE) > 0;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
