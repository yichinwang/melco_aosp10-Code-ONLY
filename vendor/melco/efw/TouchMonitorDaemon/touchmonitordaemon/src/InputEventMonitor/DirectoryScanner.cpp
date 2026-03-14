/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DirectoryScanner.h"

#include <dirent.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

std::vector<std::string> DirectoryScanner::scanDirectory(const std::string& dir)
{
    std::vector<std::string> content;

    DIR* inputDevDir = opendir(dir.c_str());
    dirent* de;

    while ((de = readdir(inputDevDir))) {
        // skip "." and ".."
        if (de->d_name[0] == '.') {
            continue;
        }

        content.emplace_back(de->d_name);
    }

    closedir(inputDevDir);

    return content;
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
