/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZipFileReader.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it uses system calls
// and cannot be covered by unit tests

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

ZipFileReader::~ZipFileReader() { closeArchive(); }

bool ZipFileReader::openArchive(const std::string& fileName)
{
    bool success = false;
    const auto result = OpenArchive(fileName.c_str(), &mHandle);
    if (result == 0) {
        success = true;
    }
    else {
        MLOGW(LogId::ZipFileReader_openArchive_cannotOpen, fileName.c_str());
    }

    return success;
}

int ZipFileReader::getEntrySize(const std::string& entryName)
{
    int entrySize = -1;

    ZipEntry entry;

    const auto result = FindEntry(mHandle, ZipString(entryName.c_str()), &entry);
    if (result == 0) {
        entrySize = entry.uncompressed_length;
    }
    else {
        MLOGW(LogId::ZipFileReader_getEntrySize_cannotFindEntry, entryName.c_str());
    }

    return entrySize;
}

std::vector<uint8_t> ZipFileReader::readEntryData(const std::string& entryName)
{
    std::vector<uint8_t> entryData;
    ZipEntry entry;
    auto result = FindEntry(mHandle, ZipString(entryName.c_str()), &entry);

    if (result == 0) {
        entryData.resize(entry.uncompressed_length);
        result = ExtractToMemory(mHandle, &entry, entryData.data(), entryData.size());

        if (result != 0) {
            MLOGW(LogId::ZipFileReader_readEntryData_cannotExtract, entryName.c_str());
        }
    }
    else {
        MLOGW(LogId::ZipFileReader_readEntryData_cannotFindEntry, entryName.c_str());
    }

    return entryData;
}

void ZipFileReader::closeArchive()
{
    if (mHandle != nullptr) {
        CloseArchive(mHandle);
        mHandle = nullptr;
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
