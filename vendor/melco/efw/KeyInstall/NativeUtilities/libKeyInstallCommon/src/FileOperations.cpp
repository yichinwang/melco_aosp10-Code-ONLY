/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileOperations.h"

#include <dirent.h>
#include <fstream>
#include <stdio.h>
#include <sys/types.h>
#include <fcntl.h>
#include <unistd.h>
#include <cerrno>

#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {


static constexpr int32_t MAX_FILE_LEN = 8192;


IOErrorCodes
FileOperations::putFileContent(const std::string& fname, const std::vector<uint8_t>& blob,
                               bool mark_ro)
{
    //checking for file existence.
    IOErrorCodes res = access(fname, F_OK);

    if (res == IOErrorCodes::OK && mark_ro)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "File: %s already exist", fname.c_str());
    }
    // open file delete its content if file exists
    int fd = open(fname.c_str(), O_RDWR | O_CREAT | O_TRUNC, 0600);

    if (fd != -1)
    {
        auto vec_size = blob.size();

        if (vec_size < MAX_FILE_LEN)
        {
            int ret = write(fd, reinterpret_cast<const char*>(blob.data()), vec_size);
            if (ret == -1)
            {
                LOGW(GuardWrapperCommon::getGuard().getLogger(),
                    "Couldn't write %d bytes to device file: %s", vec_size, strerror(errno));
                res = IOErrorCodes::WRITE_ERROR;
            }
            else if (ret != (int) vec_size)
            {
                LOGW(GuardWrapperCommon::getGuard().getLogger(),
                    "Write returned %d, expected %d", ret, vec_size);
                res = IOErrorCodes::WRITE_ERROR;
            }
            else
            {
                fsync(fd);
                res = IOErrorCodes::OK;
            }
        }
        else
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "Data size is too big! Max len: %d", MAX_FILE_LEN);
            res = IOErrorCodes::FILE_TOO_BIG;
        }

        close(fd);
    }
    else
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to open file: %s", fname.c_str());
        res = IOErrorCodes::OPEN_FAILED;
    }
    return res;
}

IOErrorCodes FileOperations::getFileContent(const std::string& fname, std::vector<uint8_t>& blob)
{
    IOErrorCodes res = access(fname, F_OK | R_OK);
    if (res != IOErrorCodes::OK)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "No access to file: %s (%d)", fname.c_str(), (int)res);
    }

    std::fstream file(fname, std::ios_base::in);
    if (file.is_open())
    {
        file.seekg(0, file.end);
        int32_t flen = file.tellg();
        file.seekg(0, file.beg);

        if (flen > 0 && flen < MAX_FILE_LEN)
        {
            blob.resize(flen);
            file.read(reinterpret_cast<char*>(blob.data()), flen);

            if (flen == file.gcount())
            {
                res = IOErrorCodes::OK;
            }
            else
            {
                res = IOErrorCodes::READ_ERROR;
            }
        }
        else
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "File is too big! Max len: %d", MAX_FILE_LEN);
            res = IOErrorCodes::FILE_TOO_BIG;
        }
        file.close();
    }
    else
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "Failed to open file: %s", fname.c_str());
        res = IOErrorCodes::OPEN_FAILED;
    }
    return res;
}

IOErrorCodes FileOperations::access(const std::string& path, int mode) const
{
    IOErrorCodes res = IOErrorCodes::OK;

    if (::access(path.c_str(), mode) != 0)
    {
        res = IOErrorCodes::NO_ACCESS;
    }

    return res;
}

namespace {
bool skipFolder(const std::string &folderName)
{
    std::vector<std::string> skipNames{
        ".",
        "..",
        "emulated",
        "self"
    };
    return std::any_of(std::begin(skipNames), std::end(skipNames),
                       [folderName](const std::string &skipName) {
        return (skipName.compare(folderName) == 0);
    });
}
}

std::vector<std::string> FileOperations::getSubFolders(const std::string& folderName)
{
    // Nice C++17 filesystem seems to be not available, so have to go this way
    std::unique_ptr<DIR, std::function<int(DIR*)>> inputFolder(opendir(folderName.c_str()),
                                                               closedir);
    std::vector<std::string> retVal;
    struct dirent *childFolder = readdir(inputFolder.get());
    while (childFolder)
    {
        if ((childFolder->d_type == DT_DIR) && !skipFolder(childFolder->d_name))
        {
            LOGD(GuardWrapperCommon::getGuard().getLogger(),
                "Found external storage %s", childFolder->d_name);
            retVal.push_back(folderName + childFolder->d_name);
        }
        childFolder = readdir(inputFolder.get());
    }
    return retVal;
}

IOErrorCodes FileOperations::removeFile(const std::string &fname) const
{
    IOErrorCodes res = IOErrorCodes::OK;
    auto retVal = std::remove(fname.c_str());

    if (retVal != 0)
    {
        res = IOErrorCodes::REMOVE_ERROR;
    }

    return res;
}

IOErrorCodes FileOperations::unlink(const std::string &fname) const
{
    return (::unlink(fname.c_str()) == 0 ? IOErrorCodes::OK : IOErrorCodes::OPEN_FAILED);
};

} // libkeyinstallcommon
} // ahu
} // mitsubishielectric
} // com
