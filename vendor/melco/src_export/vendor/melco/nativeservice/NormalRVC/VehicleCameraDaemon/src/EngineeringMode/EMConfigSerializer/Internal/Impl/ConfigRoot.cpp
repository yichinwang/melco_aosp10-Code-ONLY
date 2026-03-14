/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigRoot.h"
#include "ConfigCamera.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::make_shared;
using std::string;
using std::unique_ptr;

namespace {
const string ConfigObjectName = "config";
const string CameraCfgStr = "cameraConfiguration";
const string CameraCfgPath = "/" + CameraCfgStr;

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ConfigRoot::ConfigRoot(const string& fileName, IFileWrapperFactory& fileWrapperFactory)
    : ConfigObject(ConfigObjectName, CameraCfgPath, nullptr)
    , mFileName(fileName)
    , mConfigXmlDoc(nullptr)
    , mXmlFileWrapper(fileWrapperFactory)
{
}

ConfigRoot::~ConfigRoot() { cleanUp(); }

bool ConfigRoot::parse()
{
    mCameras.clear();
    cleanUp();

    auto result = false;
    if (mXmlFileWrapper.readXmlFile(mFileName, &mConfigXmlDoc)) {
        if (createXPathContext()) {
            auto xpathExptr = buildXPath("*");
            auto xPathObject = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
                enumerateByXPath(xpathExptr), xmlXPathFreeObject);

            if (xPathObject != nullptr) {
                auto nodeSet = xPathObject->nodesetval;
                auto nodesCount = nodeSet->nodeNr;
                for (int i = 0; i < nodesCount; i++) {
                    auto nodePtr = static_cast<xmlNodePtr>(nodeSet->nodeTab[i]);
                    parseCameraNode(nodePtr);
                }

                result = true;
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_parse_xPathObject_is_null,
                      xpathExptr.c_str());
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_parse_readXmlFile_fail);
    }

    return result;
}

const IConfigCameraPtrVector& ConfigRoot::cameras() const { return mCameras; }

xmlNodePtr ConfigRoot::serialize() const
{
    auto configurationNode = xmlNewNode(nullptr, BAD_CAST CameraCfgStr.c_str());

    MLOGI(LogFuncId::NRVC, LogId::ConfigRoot_serialize_cameraConfiguration_start);

    for (const auto& icamera : mCameras) {
        auto camera = static_cast<ConfigCamera*>(icamera.get());
        auto cameraNode = camera->serialize();
        if (cameraNode) {
            xmlAddChild(configurationNode, cameraNode);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_serialize_camera_node_is_null,
                  icamera->width(), icamera->height(), icamera->name().c_str());
        }
    }

    return configurationNode;
}

void ConfigRoot::parseCameraNode(xmlNodePtr cameraXmlNodePtr)
{
    if (cameraXmlNodePtr->name) {
        auto cameraName = string(reinterpret_cast<const char*>(cameraXmlNodePtr->name));
        auto cameraXPath = buildXPath(cameraName);
        auto cameraXml = make_shared<ConfigCamera>(cameraName, cameraXPath, mXPathContext);

        if (cameraXml->parse()) {
            mCameras.push_back(cameraXml);
        }
    }
}

void ConfigRoot::cleanUp()
{
    if (mXPathContext != nullptr) {
        xmlXPathFreeContext(mXPathContext);
        mXPathContext = nullptr;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_cleanUp_path_to_context_is_null);
    }

    if (mConfigXmlDoc) {
        xmlFreeDoc(mConfigXmlDoc);
        mConfigXmlDoc = nullptr;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_cleanUp_config_xml_doc_is_null);
    }

    xmlCleanupParser();
}

bool ConfigRoot::createXPathContext()
{
    mXPathContext = xmlXPathNewContext(mConfigXmlDoc);
    if (mXPathContext == nullptr) {
        MLOGW(LogFuncId::NRVC, LogId::ConfigRoot_createXPathContext_path_to_context_is_null);
    }

    return mXPathContext != nullptr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
