/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XMLConfigSerializer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

XMLConfigSerializer::XMLConfigSerializer(IConfigImporter<ConfigData>& internalCfgImporter,
                                         IConfigImporter<ConfigData>& externalCfgImporter,
                                         IConfigImporter<CurrentConfigData>& defaultCfgImporter,
                                         IConfigExporter<ConfigData>& internalCfgExporter,
                                         IConfigExporter<ConfigData>& externalCfgExporter,
                                         IConfigExporter<CurrentConfigData>& defaultCfgExporter)

    : mInternalCfgImporter(internalCfgImporter)
    , mExternalCfgImporter(externalCfgImporter)
    , mDefaultCfgImporter(defaultCfgImporter)
    , mInternalCfgExporter(internalCfgExporter)
    , mExternalCfgExporter(externalCfgExporter)
    , mDefaultCfgExporter(defaultCfgExporter)
{
}

bool XMLConfigSerializer::exportConfig(const ConfigData& cfgData, bool isExternal)
{
    return isExternal ? mExternalCfgExporter.exportConfig(cfgData)
                      : mInternalCfgExporter.exportConfig(cfgData);
}

bool XMLConfigSerializer::importConfig(ConfigData& cfgData, bool isExternal)
{
    return isExternal ? mExternalCfgImporter.importConfig(cfgData)
                      : mInternalCfgImporter.importConfig(cfgData);
}

bool XMLConfigSerializer::exportCurrentConfig(const CurrentConfigData& curCfgData)
{
    return mDefaultCfgExporter.exportConfig(curCfgData);
}

bool XMLConfigSerializer::importCurrentConfig(CurrentConfigData& curCfgData)
{
    return mDefaultCfgImporter.importConfig(curCfgData);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
