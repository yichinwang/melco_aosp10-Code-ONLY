/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <errno.h>
#include <poll.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::pair;
using std::string;

FileWrapper::FileWrapper(FILE* file, const std::string& path)
    : mFile{file}
    , mPath{path} {};

FileWrapper::~FileWrapper()
{
    if (mFile) {
        if (std::fclose(mFile) == EOF) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_fclose_unsuccessful, mPath.c_str());
        }
        mPath = "";
        mFile = nullptr;
    }
}

size_t FileWrapper::readFile(string& buf, size_t count) const
{
    size_t result = -1;

    if (mFile) {
        if (buf.size() < count) {
            buf.resize(count);
        }

        result = fread(&buf[0], sizeof(string::value_type), buf.size(), mFile);

        if (result != count) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_readFile_error, mPath.c_str(),
                  static_cast<int>(feof(mFile)), std::strerror(errno));
        }
    }

    return result;
}

bool FileWrapper::writeFile(const string& buf) const
{
    bool result = false;

    if (mFile) {
        if (buf.size()) {
            result = fwrite(&buf[0], sizeof(string::value_type), buf.size(), mFile);
            if (result) {
                if (fflush(mFile)) {
                    MLOGW(LogFuncId::NRVC, LogId::FileWrapper_writeFile_flushDocumentFail,
                          mPath.c_str(), errno);
                    result = false;
                }

                sync();
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::FileWrapper_writeFile_writeDocumentFail,
                      mPath.c_str(), errno);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_writeFile_bufferIsEmpty, mPath.c_str(),
                  errno);
        }
    }

    return result;
}

size_t FileWrapper::getFileSize() const
{
    int result = 0;
    if (mFile) {
        auto res = fseek(mFile, 0, SEEK_END);

        if (res != 0) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_getFileSize_failed_to_set_file_position,
                  errno);
        }

        result = ftell(mFile);

        if (result == -1) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_getFileSize_failed_to_obtain_file_position,
                  errno);
        }
        res = fseek(mFile, 0, SEEK_SET);

        if (res != 0) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapper_getFileSize_failed_to_set_file_position,
                  errno);
        }
    }
    return static_cast<size_t>(result);
};

bool FileWrapper::seekFile(int64_t offset, FilePosition from) const
{
    int whence{};
    bool result = static_cast<bool>(mFile);
    switch (from) {
    case FilePosition::Start:
        whence = SEEK_SET;
        break;
    case FilePosition::Current:
        whence = SEEK_CUR;
        break;
    case FilePosition::End:
        whence = SEEK_END;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::FileWrapper_seekFile_seek_value_wrong);
        result = false;
    }

    if (result) {
        result = !fseek(mFile, offset, whence);
    }
    return result;
}

pair<bool, int16_t> FileWrapper::pollFile(int32_t timeout, int16_t events) const
{
    pair<bool, int16_t> result{false, -1};

    if (mFile) {
        pollfd pollRead;
        pollRead.fd = fileno(mFile);
        pollRead.events = events;

        auto pollRet = poll(&pollRead, 1, timeout);
        if (1 == pollRet) {
            result.first = true;
            result.second = pollRead.revents;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
