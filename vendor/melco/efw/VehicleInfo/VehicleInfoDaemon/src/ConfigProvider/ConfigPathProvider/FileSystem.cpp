#include "FileSystem.h"

#include <vector>

#include <dirent.h>
#include <sys/stat.h>
#include <sys/types.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

// LCOV_EXCL_START - this is external dependency and it's hard to simulate/test.
auto FileSystem::listDirContent(const std::string& path) -> std::vector<std::string>
{
    std::vector<std::string> files;

    if (isDirectory(path)) {
        auto dir = opendir(path.c_str());
        dirent* dirEntry;

        while ((dirEntry = readdir(dir)) != nullptr) {
            files.push_back(dirEntry->d_name);
        }

        closedir(dir);
    }

    return files;
}

auto FileSystem::isDirectory(const std::string& path) -> bool
{
    struct stat info;
    return stat(path.c_str(), &info) == 0 && S_ISDIR(info.st_mode);
}
// LCOV_EXCL_STOP

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
