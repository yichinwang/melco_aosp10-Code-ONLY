/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded for a unit test coverage report because this class is responsible for internal
// file communication, that cannot be unit-tested
#include "FnumStorage.h"

#include "VehicleInfoDaemonLog.h"

#include <errno.h>
#include <fstream>
#include <sys/stat.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

FnumStorage::FnumStorage() {}

auto FnumStorage::read() -> std::vector<uint8_t>
{
    errno = 0;
    std::vector<uint8_t> data;
    std::ifstream file{mFileStoragePath, std::ios::binary};

    if (!file.is_open()) {
        MLOGW(LogFuncId::VID, LogId::FnumStorage_read_errorOpenFile, errno, strerror(errno));
    }
    else {
        file.seekg(0, file.end);
        const int fileLength = file.tellg();
        file.seekg(0, file.beg);

        if (fileLength == mFnumQuantity) {
            char buff[mFnumQuantity];
            file.read(buff, fileLength);
            data.insert(data.end(), buff, buff + fileLength);
        }
        else {
            MLOGI(LogFuncId::VID, LogId::FnumStorage_read_fileIsEmpty);
        }
    }

    return data;
}

auto FnumStorage::write(std::vector<uint8_t> data) -> void
{
    errno = 0;
    std::ofstream file{mFileStoragePath, std::ios::binary};

    if (!file.is_open()) {
        MLOGW(LogFuncId::VID, LogId::FnumStorage_write_errorOpenFile, errno, strerror(errno));
    }
    else {
        file.write(reinterpret_cast<const char*>(data.data()), data.size());
        chmod(mFileStoragePath, 0644);
    }
}

auto FnumStorage::clear() -> void { write({}); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
