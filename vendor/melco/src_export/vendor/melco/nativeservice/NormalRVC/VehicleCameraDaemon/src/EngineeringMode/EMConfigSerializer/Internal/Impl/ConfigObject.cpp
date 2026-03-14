/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigObject.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::string;

ConfigObject::ConfigObject(const string& name, const string& xpath, xmlXPathContextPtr xPathContext)

    : mName(name)
    , mXPath(xpath)
    , mXPathContext(xPathContext)
{
}

const string& ConfigObject::xpath() const { return mXPath; }

string ConfigObject::buildXPath(const string& name)
{
    return string(mXPath).append("/").append(name);
}

xmlXPathObjectPtr ConfigObject::enumerateByXPath(const string& xpathExpression)
{
    auto xpathExpr = BAD_CAST xpathExpression.c_str();
    auto xpathObj = xmlXPathEvalExpression(xpathExpr, mXPathContext);
    if (!xpathObj) {
        MLOGW(LogFuncId::NRVC, LogId::ConfigObject_enumerateByXPath_path_to_xml_object_is_null_is,
              xpathExpression.c_str());
    }

    return xpathObj;
}

const string& ConfigObject::name() const { return mName; }

void ConfigObject::setName(const string& name) { mName = name; }

bool ConfigObject::getAttributeText(const string& attrXPath, string& value)
{
    auto xPathExpr = string("string(").append(xpath()).append("/@").append(attrXPath).append(")");

    MLOGI(LogFuncId::NRVC, LogId::ConfigObject_getAttributeText_xPathExpr_is, xPathExpr.c_str());

    auto attrNodeSet = enumerateByXPath(xPathExpr);
    auto result = false;

    if (attrNodeSet) {
        if (attrNodeSet->stringval) {
            value = reinterpret_cast<char*>(attrNodeSet->stringval);

            result = true;
        }

        xmlXPathFreeObject(attrNodeSet);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigObject_getAttributeText_attr_node_set_is_null_path_is,
              attrXPath.c_str());
        MLOGW(LogFuncId::NRVC, LogId::ConfigObject_getAttributeText_attrXPath_is,
              attrXPath.c_str());
        MLOGW(LogFuncId::NRVC, LogId::ConfigObject_getAttributeText_value_is, value.c_str());
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
