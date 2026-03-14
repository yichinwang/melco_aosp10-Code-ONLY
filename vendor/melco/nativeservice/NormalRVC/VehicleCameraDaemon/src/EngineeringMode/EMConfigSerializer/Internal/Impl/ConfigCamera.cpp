/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigCamera.h"

#include <cstring>

#include "ConfigCarLine.h"
#include "ConfigDefaultCarLine.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace {

using std::string;
using std::unique_ptr;

const string CarLinesNodeName = "carLines";
const string CarLinesPath = CarLinesNodeName + "/";
const string CarLinesMask = CarLinesPath + "*";
const string DefaultNodeName = "default";
const string CameraResolutionWidthAttrName = "cameraResolution_Width";
const string CameraResolutionHeightAttrName = "cameraResolution_Height";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

ConfigCamera::ConfigCamera(const string& name, const string& xpath, xmlXPathContextPtr xPathContext)
    : ConfigObject{name, xpath, xPathContext}
    , mWidth{}
    , mHeight{}
{
}

IConfigCarLinePtrVector ConfigCamera::carLines() const { return mCarLines; }

IConfigDefaultCarLinePtr ConfigCamera::defaultCarLine() const { return mDefaultCarLine; }

const string& ConfigCamera::name() const { return ConfigObject::name(); }

uint16_t ConfigCamera::width() const { return mWidth; }

uint16_t ConfigCamera::height() const { return mHeight; }

void ConfigCamera::setWidth(uint16_t value) { mWidth = value; }

void ConfigCamera::setHeight(uint16_t value) { mHeight = value; }

void ConfigCamera::setName(const std::string& cameraName) { ConfigObject::setName(cameraName); }

bool ConfigCamera::parse()
{
    MLOGI(LogFuncId::NRVC, LogId::ConfigCamera_parse_start_function);
    auto result = false;

    if (parseResolution()) {
        auto xpathExpression = buildXPath(CarLinesMask);
        auto xpathObject = unique_ptr<xmlXPathObject, void (*)(xmlXPathObjectPtr)>(
            enumerateByXPath(xpathExpression), xmlXPathFreeObject);

        if (xpathObject != nullptr) {
            auto nodeSet = xpathObject->nodesetval;
            auto nodeCount = nodeSet->nodeNr;

            for (int i = 0; i < nodeCount; i++) {
                auto xmlNode = nodeSet->nodeTab[i];
                auto nodeName = (char*)(xmlNode->name);

                string carLineNodeName = string(CarLinesPath).append(nodeName);

                auto carLineXPath = buildXPath(carLineNodeName);

                if (!strcmp(nodeName, DefaultNodeName.c_str())) {
                    auto defaultCarLine =
                        make_shared<ConfigDefaultCarLine>(carLineXPath, mXPathContext);

                    if (defaultCarLine->parse()) {
                        mDefaultCarLine = defaultCarLine;
                    }
                    else {
                        MLOGW(LogFuncId::NRVC,
                              LogId::ConfigCamera_parse_fail_parse_default_car_line);
                    }

                    continue;
                }
                else {
                    MLOGW(LogFuncId::NRVC, LogId::ConfigCamera_parse_cant_find_default);
                }

                auto carLine = make_shared<ConfigCarLine>(nodeName, carLineXPath, mXPathContext);

                if (carLine->parse()) {
                    mCarLines.push_back(carLine);
                }
                else {
                    MLOGW(LogFuncId::NRVC, LogId::ConfigCamera_parse_cant_parse_carLine);
                }
            }

            result = true;
            MLOGI(LogFuncId::NRVC, LogId::ConfigCamera_parse_parse_success);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::ConfigCamera_parse_fail_parse_xpathObject_is_null);
        }
    }

    return result;
}

xmlNodePtr ConfigCamera::serialize() const
{
    MLOGI(LogFuncId::NRVC, LogId::ConfigCamera_serialize_config_default_carline);
    auto cameraNode = xmlNewNode(nullptr, BAD_CAST ConfigObject::name().c_str());
    auto carLinesNode = xmlNewNode(nullptr, BAD_CAST CarLinesNodeName.c_str());

    if (mDefaultCarLine) {
        auto defaultCarLineNode = mDefaultCarLine->serialize();
        xmlAddChild(carLinesNode, defaultCarLineNode);

        for (const auto& icarLine : mCarLines) {
            auto carLine = static_cast<ConfigCarLine*>(icarLine.get());
            auto carLineNode = carLine->serialize();
            if (carLineNode) {
                xmlAddChild(carLinesNode, carLineNode);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ConfigCamera_serialize_fail_default_carline_is_null);
    }

    xmlAddChild(cameraNode, carLinesNode);

    xmlNewProp(cameraNode, BAD_CAST CameraResolutionHeightAttrName.c_str(),
               BAD_CAST to_string(mHeight).c_str());

    xmlNewProp(cameraNode, BAD_CAST CameraResolutionWidthAttrName.c_str(),
               BAD_CAST to_string(mWidth).c_str());

    return cameraNode;
}

bool ConfigCamera::parseResolution()
{
    auto result = false;

    string attrValue;
    if (getAttributeText(CameraResolutionWidthAttrName, attrValue) &&
        stringToValue(attrValue, mWidth)) {
        if (getAttributeText(CameraResolutionHeightAttrName, attrValue) &&
            stringToValue(attrValue, mHeight)) {
            result = true;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
