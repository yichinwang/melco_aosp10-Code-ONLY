/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSys.h"
#include <android-base/file.h>
#include <android-base/unique_fd.h>
#include <cerrno>
#include <dirent.h>
#include <fcntl.h>
#include <ftw.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <unistd.h>
#include <utility>

#include "Log.h"
#include <libVehicleConfigInternal.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using android::base::Dirname;
using android::base::unique_fd;

static constexpr char DIR_SEPARATOR = '/';

FileSys::FileSys(std::shared_ptr<IOSFileSystemAdapter> implFs)
    : mFileMode(S_IRUSR | S_IWUSR)
    , mErrCode(0)
    , mImplFs(std::move(implFs))
{
}

bool FileSys::openFd(const std::string& path, int flags, android::base::unique_fd& fd) const
{
    if ((fd = unique_fd(TEMP_FAILURE_RETRY(open(path.c_str(), flags, mFileMode)))) == -1) {
        mErrCode = errno;
    }

    return fd != -1;
}

bool FileSys::read(const std::string& path,
                   std::vector<uint8_t>& value,
                   size_t bytesToRead,
                   off64_t offset) const
{
    mErrCode = 0;
    int flags = O_RDONLY | O_CLOEXEC | O_BINARY | O_NOFOLLOW;
    unique_fd fd;
    bool isOk = openFd(path, flags, fd);
    if (isOk) {
        value.resize(bytesToRead);
        auto ptr = value.data();
        while (bytesToRead > 0) {
            ssize_t n = TEMP_FAILURE_RETRY(pread(fd, ptr, bytesToRead, offset));
            if (n == 0) {
                break;  // file ended
            }

            if (n == -1) {
                mErrCode = errno;
                isOk = false;
                break;
            }
            ptr += n;
            bytesToRead -= n;
            offset += n;
        }
    }

    return isOk;
}

bool FileSys::write(const std::string& path, const std::vector<uint8_t>& data, off64_t offset) const
{
    mErrCode = 0;
    int flags = O_CREAT | O_WRONLY | O_CLOEXEC | O_BINARY | O_NOFOLLOW;
    if (offset == 0)  // when we want rewrite all file
    {
        flags |= O_TRUNC;  // make file size == 0
    }
    unique_fd fd;
    bool isOk = openFd(path, flags, fd);
    if (isOk) {
        auto ptr = data.data();
        size_t bytesToWrite = data.size();
        while (bytesToWrite > 0) {
            ssize_t n = TEMP_FAILURE_RETRY(pwrite(fd, ptr, bytesToWrite, offset));
            if (n == 0) {
                break;  // when zero bytes has written, break to avoid infinite loop
            }

            if (n == -1) {
                mErrCode = errno;
                isOk = false;
                break;
            }

            ptr += n;
            bytesToWrite -= n;
            offset += n;
        }
    }

    if (fsync(fd) != 0) {
        isOk = false;
        mErrCode = errno;
    }

    return isOk;
}

bool FileSys::isFileExist(const std::string& path) const
{
    mErrCode = 0;
    struct stat st = {};
    bool exist = false;

    if (TEMP_FAILURE_RETRY(lstat(path.c_str(), &st)) != -1)
        exist = S_ISREG(st.st_mode);
    else
        mErrCode = errno;

    return exist;
}

bool FileSys::isDirExist(const std::string& path) const
{
    mErrCode = 0;
    struct stat st = {};
    bool exist = false;

    if (TEMP_FAILURE_RETRY(lstat(path.c_str(), &st)) != -1)
        exist = S_ISDIR(st.st_mode);
    else
        mErrCode = errno;

    return exist;
}

bool FileSys::getDirFileList(const std::string& path, std::vector<std::string>& files) const
{
    return getDirFileList(path, "", files);
}

bool FileSys::size(const std::string& path, size_t& valueSize) const
{
    bool isOk;
    mErrCode = 0;
    struct stat st = {};
    isOk = TEMP_FAILURE_RETRY(lstat(path.c_str(), &st)) != -1;
    if (isOk)
        valueSize = static_cast<size_t>(st.st_size);
    else
        mErrCode = errno;

    return isOk;
}

namespace {
int doRemove(const char* fpath, const struct stat* /*st*/, int /*tflag*/, struct FTW* ftwbuf)
{
    // level '0' is a parent directory e.g. 'mountPoint'
    if (fpath && ftwbuf && ftwbuf->level > 0) {
        remove(fpath);
    }

    return 0;  // To tell nftw() to continue
}
}  // namespace

bool FileSys::cleanDir(const std::string& dirPath) const
{
    // ftw - file tree walker
    // FTW_PHYS:  do not follow symbolic links
    // FTW_DEPTH: do handle directory content, before directory itself.
    int flags = FTW_PHYS | FTW_DEPTH;
    // Maximum number of directories that nftw() will hold open simultaneously
    int max_dirs = 16;
    bool isOk = false;
    mErrCode = 0;
    if (isDirExist(dirPath) && nftw(dirPath.c_str(), doRemove, max_dirs, flags) != -1)
        isOk = true;
    else
        mErrCode = errno;

    return isOk;
}

bool FileSys::mkDirsIfNeeded(const std::string& path, mode_t mode) const
{
    bool isOk = true;
    std::string pathWithoutFileName = Dirname(path);
    if (!isDirExist(pathWithoutFileName)) {
        isOk = mkDirsRecursively(pathWithoutFileName, mode);
    }
    return isOk;
}

/**
 * Create directories recursively.
 *
 * @param path - path with uncreated folders.
 * @param mode - permission for new folders.
 * @return true - on success; false - on error (call "FileSys::errCode()" for errno);
 */
bool FileSys::mkDirsRecursively(const std::string& path, mode_t mode) const
{
    auto iterator = path.begin();
    bool isOk = true;
    while (iterator++ != path.end() && isOk) {
        if (*iterator == DIR_SEPARATOR || iterator == path.end()) {
            isOk = mkDir(std::string(path.begin(), iterator), mode);
        }
    }
    return isOk;
}

/**
 * Create single folder.
 * If a folder exists, it don't treat as error.
 *
 * @param path - path to folder.
 * @param mode - permission for new folders.
 * @return true - on success; false - on error (call "FileSys::errCode()" for errno);
 */
bool FileSys::mkDir(const std::string& path, mode_t mode) const
{
    bool isOk = true;
    const int result = mImplFs->makeDirectory(path, mode);
    if (result != ioerror::SUCCESS) {
        if (result != EEXIST) {
            mErrCode = errno;
            isOk = false;
        }
    }
    return isOk;
}

int32_t FileSys::errCode() const { return mErrCode; }

bool FileSys::getDirFileList(const std::string& dirPath,
                             const std::string& subDirPath,
                             std::vector<std::string>& files) const
{
    bool isOk = true;
    DIR* currentDir = opendir((dirPath + subDirPath).c_str());
    if (currentDir) {
        while (dirent* dirEntry = readdir(currentDir)) {
            std::string filePath = subDirPath + dirEntry->d_name;
            if (dirEntry->d_type == DT_REG) {
                files.push_back(filePath);
            }
            else if (dirEntry->d_type == DT_DIR) {
                if (strcmp(dirEntry->d_name, ".") != 0 && strcmp(dirEntry->d_name, "..") != 0) {
                    getDirFileList(dirPath, filePath + "/", files);
                }
            }
        }
        closedir(currentDir);
    }
    else {
        isOk = false;
        mErrCode = errno;
    }
    return isOk;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
