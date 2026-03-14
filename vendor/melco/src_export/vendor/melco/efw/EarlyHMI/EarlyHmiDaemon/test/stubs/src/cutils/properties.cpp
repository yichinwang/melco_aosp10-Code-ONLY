#include "properties.h"
#include <cstring>
#include <map>
#include <string>

static std::map<std::string, const char*> globalPropertiesMap;

int property_get(const char* name, char* valueBuf, const char* defaultValue)
{
    if (!valueBuf)
        return 0;
    std::string strName(name);
    auto foundElement = globalPropertiesMap.find(strName);

    // Found
    if (foundElement != globalPropertiesMap.end()) {
        strncpy(valueBuf, foundElement->second, PROPERTY_VALUE_MAX - 1);
        valueBuf[PROPERTY_VALUE_MAX - 1] = 0;
        return strlen(valueBuf);
    }

    // Not found, using default
    if (defaultValue) {
        strncpy(valueBuf, defaultValue, PROPERTY_VALUE_MAX - 1);
        valueBuf[PROPERTY_VALUE_MAX - 1] = 0;
        return strlen(valueBuf);
    }

    // Not found, no default
    return 0;
}

int property_set(const char* key, const char* value)
{
    if (!key || !value)
        return -1;
    std::string strKey(key);
    globalPropertiesMap[strKey] = value;

    return 0;
}

void clear_property() { globalPropertiesMap.clear(); }
