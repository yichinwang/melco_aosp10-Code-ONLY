/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSystemProvider.h"
#include "EarlyHMIDaemonLog.h"

#include <cerrno>
#include <cstring>
#include <dirent.h>
#include <fcntl.h>
#include <fstream>
#include <sys/inotify.h>
#include <sys/stat.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

bool FileSystemProvider::getFileList(const std::string& dirPath,
                                     std::vector<std::string>& fileList,
                                     FileType fileType)
{
    std::vector<std::string> files;

    if (auto dir = opendir(dirPath.c_str())) {
        while (auto dirEntry = readdir(dir)) {
            if (fileType == FileType::ANY || dirEntry->d_type == uint8_t(fileType)) {
                files.emplace_back(dirEntry->d_name);
            }
        }
        closedir(dir);
        fileList = std::move(files);
        return true;
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::FileSystemProvider_getFileList_Failed_to_open_directory_P_dirPath_error,
              dirPath.c_str(), strerror(errno));
    }
    return false;
}

FileType FileSystemProvider::getFileType(const std::string& filePath)
{
    FileType fileType = FileType::NONE;

    struct stat fileStat = {};
    if (stat(filePath.c_str(), &fileStat) != -1) {
        fileType = FileType((fileStat.st_mode & S_IFMT) >> 12);
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::FileSystemProvider_getFileType_Failed_to_stat_file_P_filePath_error,
              filePath.c_str(), strerror(errno));
    }

    return fileType;
}

bool FileSystemProvider::readString(const std::string& filePath, std::string& fileContent)
{
    std::ifstream ifs(filePath);

    if (!ifs.is_open()) {
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::FileSystemProvider_readFile_Failed_to_open_file_P_filePath_error,
              filePath, strerror(errno));
        return false;
    }

    fileContent.assign((std::istreambuf_iterator<char>(ifs)), (std::istreambuf_iterator<char>()));

    return true;
}

bool FileSystemProvider::deleteFile(const std::string& filePath)
{
    bool success = true;

    if (unlink(filePath.c_str()) == -1) {
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::FileSystemProvider_deleteFile_Failed_to_delete_file_P_filePath_error,
              filePath, strerror(errno));
        success = false;
    }
    return success;
}

int FileSystemProvider::open(const std::string& filePath, FSPFlags oflags)
{
    int flag = -1;
    switch (oflags) {
    case FSPFlags::Read:
        flag = O_RDONLY;
        break;
    case FSPFlags::Write:
        flag = O_WRONLY;
        break;
    case FSPFlags::ReadWrite:
        flag = O_RDWR;
        break;
    default:
        return flag;
    }
    return ::open(filePath.c_str(), flag);
}

int FileSystemProvider::close(int fd) { return ::close(fd); }

int FileSystemProvider::inotify_init() { return ::inotify_init(); }

int FileSystemProvider::inotify_add_watch(int fileDescriptor, const std::string& path, int events)
{
    return (::inotify_add_watch(fileDescriptor, path.c_str(), events) != -1);
}

int FileSystemProvider::poll(pollfd* array, int size, int timeout)
{
    return ::poll(array, size, timeout);
}

bool FileSystemProvider::isFileReadable(const std::string& filePath)
{
    int fd = ::open(filePath.c_str(), O_RDONLY);
    if (fd >= 0) {
        close(fd);
        return true;
    }
    return false;
}

ssize_t FileSystemProvider::read(int fd, void* buf, size_t len) { return ::read(fd, buf, len); }

ssize_t FileSystemProvider::write(int fd, const void* buf, size_t len)
{
    return ::write(fd, buf, len);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
