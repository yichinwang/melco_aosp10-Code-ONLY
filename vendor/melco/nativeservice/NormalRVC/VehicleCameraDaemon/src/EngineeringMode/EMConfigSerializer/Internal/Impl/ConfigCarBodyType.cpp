/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigCarBodyType.h"

#include <memory>
#include <sstream>

#include "ConfigDisplay.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace {

using std::string;
using std::unique_ptr;

const string ValueAttrName = "value";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

ConfigCarBodyType::ConfigCarBodyType(const string& name,
                                     const string& xpath,
                                     int value,
                                     xmlXPathContextPtr xPathContext)

    : ConfigObject(name, xpath, xPathContext)
    , mValue(value)
{
}

int ConfigCarBodyType::value() const { return mValue; }

const std::string& ConfigCarBodyType::name() const { return ConfigObject::name(); }

IConfigDisplayPtrVector ConfigCarBodyType::displays() const { return mDisplays; }

bool ConfigCarBodyType::parse()
{
    auto xpathExpression = buildXPath("*");
    auto xpathObject = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
        enumerateByXPath(xpathExpression), xmlXPathFreeObject);

    auto result = false;

    MLOGD(LogFuncId::NRVC, LogId::ConfigCarBodyType_parse_xpathExpression_is,
          xpathExpression.c_str());

    if (xpathObject != nullptr) {
        auto nodeSet = xpathObject->nodesetval;
        auto nodeCount = nodeSet->nodeNr;

        for (int i = 0; i < nodeCount; i++) {
            auto xmlNode = nodeSet->nodeTab[i];
            auto nodeName = (char*)(xmlNode->name);
            auto displayXPath = buildXPath(nodeName);
            auto display = make_shared<ConfigDisplay>(displayXPath, mXPathContext);

            if (display->parse()) {
                mDisplays.push_back(display);
            }
        }

        result = true;
        MLOGD(LogFuncId::NRVC, LogId::ConfigCarBodyType_parse_parse_success);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigCarBodyType_parse_fail_xpathObject_is_null,
              xpathExpression.c_str());
    }

    return result;
}

xmlNodePtr ConfigCarBodyType::serialize() const
{
    MLOGD(LogFuncId::NRVC, LogId::ConfigCarBodyType_serialize_config_carline_model);
    auto carLineModelNode = xmlNewNode(nullptr, BAD_CAST ConfigObject::name().c_str());

    xmlNewProp(carLineModelNode, BAD_CAST ValueAttrName.c_str(),
               BAD_CAST to_string(mValue).c_str());

    for (const auto& idisplay : mDisplays) {
        auto display = static_cast<ConfigDisplay*>(idisplay.get());
        auto displayNode = display->serialize();
        if (displayNode) {
            xmlAddChild(carLineModelNode, displayNode);
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::ConfigCarBodyType_serialize_fail_add_xml_child_displayNode_is_null,
                  ConfigObject::name().c_str());
        }
    }

    return carLineModelNode;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
