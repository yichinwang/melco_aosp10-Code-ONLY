/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigCarLine.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <iostream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::make_shared;
using std::string;
using std::unique_ptr;

ConfigCarLine::ConfigCarLine(const string& name,
                             const string& xpath,
                             xmlXPathContextPtr xPathContext)

    : ConfigObject(name, xpath, xPathContext)
{
}

bool ConfigCarLine::parse()
{
    auto xpathExpression = buildXPath("*");
    auto xpathObject = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
        enumerateByXPath(xpathExpression), xmlXPathFreeObject);

    auto result = false;

    if (xpathObject != nullptr) {
        auto nodeSet = xpathObject->nodesetval;
        auto nodeCount = nodeSet->nodeNr;

        for (int i = 0; i < nodeCount; i++) {
            auto xmlNode = nodeSet->nodeTab[i];
            auto nodeName = reinterpret_cast<const char*>(xmlNode->name);

            auto carLineModelXPath = buildXPath(nodeName);
            auto carLineModelValue = parseCarLineModelValue(carLineModelXPath);
            if (!carLineModelValue) {
                MLOGW(LogFuncId::NRVC, LogId::ConfigCarLine_parse_fail_parse_carLine_model_value_is,
                      carLineModelXPath.c_str());
                continue;
            }

            auto carLineModel = make_shared<ConfigCarBodyType>(nodeName, carLineModelXPath,
                                                               carLineModelValue, mXPathContext);

            if (carLineModel->parse()) {
                mBodyTypes.push_back(carLineModel);
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::ConfigCarLine_parse_fail_parse_carLine_model,
                      carLineModel->value(), carLineModel->name().c_str());
            }
        }

        result = true;
        MLOGD(LogFuncId::NRVC, LogId::ConfigCarLine_parse_success_parse_carLine_mode,
              name().c_str());
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigCarLine_parse_fail_xpathObject_is_null);
    }

    return result;
}

xmlNodePtr ConfigCarLine::serialize() const
{
    MLOGD(LogFuncId::NRVC, LogId::ConfigCarLine_serialize_config_carline);
    auto carLineNode = xmlNewNode(nullptr, BAD_CAST ConfigObject::name().c_str());

    for (const auto& imodel : mBodyTypes) {
        auto model = static_cast<ConfigCarBodyType*>(imodel.get());
        auto carLineModelNode = model->serialize();
        if (carLineModelNode) {
            xmlAddChild(carLineNode, carLineModelNode);
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::ConfigCarLine_serialize_fail_add_xml_child_carLineModelNode_is_null,
                  model->value(), model->name().c_str());
        }
    }

    return carLineNode;
}

IConfigCarBodyTypePtrVector ConfigCarLine::bodyTypes() const { return mBodyTypes; }

const std::string& ConfigCarLine::name() const { return ConfigObject::name(); }

bool ConfigCarLine::parseCarLineModelValue(const string& carLineModelXPath)
{
    string xPath = string("number(").append(carLineModelXPath).append("/@value)");
    auto attrNodeSet = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
        enumerateByXPath(xPath), xmlXPathFreeObject);

    auto result = false;

    MLOGD(LogFuncId::NRVC, LogId::ConfigCarLine_parseCarLineModelValue_carLineModelXPath_is,
          carLineModelXPath.c_str());

    if (attrNodeSet != nullptr) {
        if (!isnan(attrNodeSet->floatval)) {
            result = (int)attrNodeSet->floatval;
            MLOGD(LogFuncId::NRVC, LogId::ConfigCarLine_parseCarLineModelValue_value_is_, result);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigCarLine_parseCarLineModelValue_value_is_nan);
        }

        result = true;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigCarLine_parseCarLineModelValue_attrNodeSet_is_null);
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
