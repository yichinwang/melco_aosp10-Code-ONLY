/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "FileWrapperFactory.h"
#include "FileWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <cstring>
#include <errno.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::unique_ptr<IFileWrapper> FileWrapperFactory::createFileWrapper(const std::string& path,
                                                                    const EOpenMode type)
{
    std::unique_ptr<IFileWrapper> fileWrapper;
    FILE* file = nullptr;
    if (path.empty()) {
        MLOGW(LogFuncId::NRVC, LogId::FileWrapperFactory_createFileWrapper_file_path_is_empty);
    }
    else {
        if (type == EOpenMode::ReadFromFile) {
            file = fopen(path.c_str(), "r");
        }
        else if (type == EOpenMode::WriteToFile) {
            file = fopen(path.c_str(), "w");
        }
        if (!file) {
            MLOGW(LogFuncId::NRVC, LogId::FileWrapperFactory_createFileWrapper_error,
                  std::strerror(errno));
            MLOGW(LogFuncId::NRVC, LogId::FileWrapperFactory_createFileWrapper_error_path,
                  path.c_str());
        }
        else {
            fileWrapper = std::make_unique<FileWrapper>(file, path);
        }
    }
    return fileWrapper;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
