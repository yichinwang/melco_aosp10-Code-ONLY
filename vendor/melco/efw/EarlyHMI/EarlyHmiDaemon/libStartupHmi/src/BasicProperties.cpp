/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BasicProperties.h"
#include "EarlyHMIDaemonLog.h"
#include <cstdlib>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void BasicProperties::overrideRecursively(Json::Value& value, const Json::Value& other)
{
    for (const auto& name : other.getMemberNames()) {
        const Json::Value& otherValue = other[name];
        if (value.isMember(name) && value[name].isObject() && otherValue.isObject()) {
            overrideRecursively(value[name], otherValue);
        }
        else {
            value[name] = otherValue;
        }
    }
}

void BasicProperties::overrideWith(const BasicProperties& other)
{
    overrideRecursively(m_json, other.m_json);
}

void BasicProperties::readFrom(std::istream& stream)
{
    Json::Reader reader;

    reader.parse(stream, m_json, false);

    if (!reader.good()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_stream_parse_error,
              reader.getFormattedErrorMessages());
        m_json = Json::Value();
    }
}

void BasicProperties::readFrom(const std::string& jsonString)
{
    Json::Reader reader;

    reader.parse(jsonString, m_json, false);

    if (!reader.good()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_stream_parse_error,
              reader.getFormattedErrorMessages());
        m_json = Json::Value();
    }
}

uint32_t BasicProperties::getUIntParam(const std::string& name, uint32_t defaultValue) const
{
    Json::Value jsonValue = m_json.get(name, defaultValue);
    uint32_t value;
    if (!jsonValue.isIntegral() || jsonValue < 0) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_invalid_type_error,
              Json::ValueType::uintValue, jsonValue.type());

        value = defaultValue;
    }
    else {
        value = jsonValue.asUInt();
    }

    return value;
}

float BasicProperties::getFloatParam(const std::string& name, float defaultValue) const
{
    Json::Value jsonValue = m_json.get(name, defaultValue);
    float value;
    if (!jsonValue.isDouble()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_invalid_type_error,
              Json::ValueType::realValue, jsonValue.type());

        value = defaultValue;
    }
    else {
        value = jsonValue.asFloat();
    }

    return value;
}

std::string BasicProperties::getStringParam(const std::string& name,
                                            const std::string& defaultValue) const
{
    Json::Value jsonValue = m_json.get(name, defaultValue);
    std::string value;

    if (!jsonValue.isString()) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_invalid_type_error,
              Json::ValueType::stringValue, jsonValue.type());

        value = defaultValue;
    }
    else {
        value = jsonValue.asString();
    }

    return value;
}  // LCOV_EXCL_LINE

uint32_t BasicProperties::getARGBColorParam(const std::string& name, uint32_t defaultValue) const
{
    std::string stringValue = getStringParam(name, std::to_string(defaultValue));
    char* endPointer;

    errno = 0;
    u_long value = strtoul(stringValue.c_str(), &endPointer, 0);

    if ((value == ULONG_MAX && errno != 0) ||
        (endPointer < stringValue.c_str() + stringValue.length())) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::BasicProperties_color_decode_error,
              stringValue);
        value = defaultValue;
    }

    return value;
}

bool BasicProperties::isValid() const { return (m_json != Json::Value()); }

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
