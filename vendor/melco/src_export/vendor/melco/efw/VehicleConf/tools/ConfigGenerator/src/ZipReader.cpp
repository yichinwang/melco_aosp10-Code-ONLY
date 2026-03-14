/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZipReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

bool ZipReader::open(const std::string& filePath)
{
    bool success = false;
    ZipArchiveHandle handle;
    int32_t result = OpenArchive(filePath.c_str(), &handle);
    if (result == 0) {
        success = true;
        m_handle.reset(handle);
    }
    return success;
}

bool ZipReader::read(const std::string& fileName, std::string& fileContent) const
{
    bool success = false;
    ZipEntry entry;
    int32_t result = FindEntry(m_handle.get(), ZipString(fileName.c_str()), &entry);
    if (result == 0) {
        fileContent.resize(entry.uncompressed_length);
        result = ExtractToMemory(m_handle.get(), &entry,
                                 reinterpret_cast<uint8_t*>(&fileContent[0]), fileContent.size());
        if (result == 0) {
            success = true;
        }
    }
    return success;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
