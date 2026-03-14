/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigFile.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace {

using std::string;

const string XmlVersion = "1.0";

}  // namespace

#include <libxml/xmlsave.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ConfigFile::ConfigFile(IFileWrapperFactory& fileWrapperFactory)
    : mXmlFileWrapper(fileWrapperFactory)
    , mFileWrapperFactory(fileWrapperFactory)
{
}

bool ConfigFile::write(const std::string& fileName)
{
    auto result = false;

    MLOGD(LogFuncId::NRVC, LogId::ConfigFile_write_file_name_is, fileName.c_str());

    if (mConfigRoot) {
        auto configRootNode = mConfigRoot->serialize();
        if (configRootNode) {
            auto xmlDoc = xmlNewDoc(BAD_CAST XmlVersion.c_str());
            xmlDocSetRootElement(xmlDoc, configRootNode);

            result = mXmlFileWrapper.writeXmlFile(fileName, xmlDoc);

            xmlFreeDoc(xmlDoc);

            MLOGI(LogFuncId::NRVC,
                  result ? LogId::ConfigFile_write_write_success
                         : LogId::ConfigFile_write_write_fail,
                  fileName.c_str());
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigFile_write_config_root_node_is_null,
                  fileName.c_str());
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigFile_write_config_root_is_null);
    }

    return result;
}

bool ConfigFile::parse(const std::string& fileName)
{
    auto result = true;

    MLOGD(LogFuncId::NRVC, LogId::ConfigFile_parse_file_name_is, fileName.c_str());

    mConfigRoot = std::make_shared<ConfigRoot>(fileName, mFileWrapperFactory);

    if (!mConfigRoot->parse()) {
        MLOGW(LogFuncId::NRVC, LogId::ConfigFile_parse_file_failed_name_is, fileName.c_str());
        result = false;
    }

    return result;
}

IConfigRootPtr ConfigFile::configRoot() const { return mConfigRoot; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
