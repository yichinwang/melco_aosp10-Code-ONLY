/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


#include "PathFormatter.h"
#include <sstream>
#include <iomanip>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

constexpr char PathFormatter::keyNameConst[];
constexpr char PathFormatter::hidKeyNameConst[];
constexpr char PathFormatter::certNameConst[];
constexpr char PathFormatter::certCANameConst[];

std::string PathFormatter::formatKeyPath(int UID, const std::string& alias,
                                         const std::string& basePath, bool hidden)
{
    std::stringstream ss;
    std::string fileName;

    ss << basePath;
    if (hidden) {
        ss << "." << UID << hidKeyNameConst << alias;
        fileName = ss.str();
    } else {
        ss << UID << keyNameConst << alias;
        fileName = ss.str();
    }

    return fileName;
}

std::string PathFormatter::formatCertPath(int UID, const std::string& alias,
                                          const std::string& basePath)
{
    std::stringstream ss;
    std::string fileName;

    ss << basePath << UID << certNameConst << alias;
    fileName = ss.str();

    return fileName;
}

std::string PathFormatter::formatCACertPath(int UID, const std::string& alias,
                                            const std::string& basePath)
{
    std::stringstream ss;
    std::string fileName;

    ss << basePath << UID << certCANameConst << alias;
    fileName = ss.str();

    return fileName;
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
