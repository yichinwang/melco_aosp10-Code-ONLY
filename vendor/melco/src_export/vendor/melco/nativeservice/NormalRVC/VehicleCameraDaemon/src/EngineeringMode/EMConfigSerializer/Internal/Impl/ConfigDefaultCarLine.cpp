/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigDefaultCarLine.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::make_shared;
using std::string;
using std::unique_ptr;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const string DefaultNodeName = "default";

}  // namespace

ConfigDefaultCarLine::ConfigDefaultCarLine(const string& xpath, xmlXPathContextPtr xPathContext)
    : ConfigObject(DefaultNodeName, xpath, xPathContext)
{
}

IConfigDisplayPtr ConfigDefaultCarLine::display() const { return mDisplay; }

bool ConfigDefaultCarLine::parse()
{
    auto xpathExpression = buildXPath("*");
    auto xpathObject = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
        enumerateByXPath(xpathExpression), xmlXPathFreeObject);

    auto result = false;

    if (xpathObject) {
        MLOGD(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_parse_config_display);
        auto nodeSet = xpathObject->nodesetval;
        auto xmlNode = nodeSet->nodeTab[0];
        auto nodeName = (char*)(xmlNode->name);

        auto displayXPath = buildXPath(nodeName);

        mDisplay = make_shared<ConfigDisplay>(displayXPath, mXPathContext);

        if (mDisplay->parse()) {
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_parse_success_parse_config_display);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_parse_fail_parse_display);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_parse_xpathObject_is_null);
    }

    return result;
}

xmlNodePtr ConfigDefaultCarLine::serialize() const
{
    MLOGD(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_serialize_config_carline);
    xmlNodePtr defaultCarLineNode = nullptr;
    auto displayNode = mDisplay->serialize();

    if (displayNode) {
        defaultCarLineNode = xmlNewNode(nullptr, BAD_CAST DefaultNodeName.c_str());
        xmlAddChild(defaultCarLineNode, displayNode);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigDefaultCarLine_serialize_displayNode_is_null);
    }

    return defaultCarLineNode;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
