/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileLoader.h"

#include "VehicleInfoDaemonLog.h"

#include <fstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

auto FileLoader::getContent(const std::string& filePath) const -> std::string
{
    std::string content{};

    // LCOV_EXCL_START - this is external dependency and it's hard to simulate/test.
    if (!filePath.empty()) {
        MLOGI(LogFuncId::VID, LogId::FileLoader_getFileContent_LoadDataFromFile, filePath.c_str());
        std::ifstream contentStream{filePath, std::ios::in};
        if (contentStream.is_open()) {
            content = std::string{(std::istreambuf_iterator<char>(contentStream)),
                                  std::istreambuf_iterator<char>()};
            contentStream.close();
        }
        else {
            MLOGE(LogFuncId::VID_ERROR, LogId::FileLoader_getFileContent_Cannot_open_file,
                  filePath.c_str());

            MLOGE(LogFuncId::VID, LogId::FileLoader_getFileContent_Cannot_open_file,
                  filePath.c_str());
        }
    }
    // LCOV_EXCL_STOP

    return content;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
