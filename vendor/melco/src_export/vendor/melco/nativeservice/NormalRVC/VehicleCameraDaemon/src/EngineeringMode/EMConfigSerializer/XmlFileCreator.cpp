/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <errno.h>

#include <algorithm>

#include "Base/FileWrapper/FileWrapperFactory.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "XmlFileCreator.h"

using std::pair;
using std::string;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

XmlFileCreator::XmlFileCreator(std::unique_ptr<ICameraEMConfigGenerator> generateCameraEMConfig,
                               IFileWrapperFactory& fileWrapperFactory)
    : mGenerateCameraEMConfig{std::move(generateCameraEMConfig)}
    , mFileWrapperFactory(fileWrapperFactory)

{
}

bool XmlFileCreator::createXmlFile(const string& fileName) const
{
    auto result = false;

    do {
        if (mGenerateCameraEMConfig == nullptr) {
            MLOGW(LogFuncId::NRVC, XmlFileCreator_createXmlFile_configGeneratorIsNull,
                  fileName.c_str());
            break;
        }

        std::string configText;
        if (!mGenerateCameraEMConfig->getCameraEMConfig(configText)) {
            MLOGW(LogFuncId::NRVC, XmlFileCreator_createXmlFile_generateCameraEMConfigFailed,
                  fileName.c_str());
            break;
        }
        std::unique_ptr<IFileWrapper> fileWrapper =
            mFileWrapperFactory.createFileWrapper(fileName, EOpenMode::WriteToFile);
        if (!fileWrapper) {
            MLOGW(LogFuncId::NRVC, LogId::XmlFileCreator_createXmlFile_openXmlFileForWriteFailed,
                  fileName.c_str(), errno);

            break;
        }
        if (!fileWrapper->writeFile(configText)) {
            MLOGW(LogFuncId::NRVC, LogId::XmlFileCreator_createXmlFile_writeToXmlFileFailed,
                  fileName.c_str(), errno);
            break;
        }
        result = true;

    } while (false);

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
