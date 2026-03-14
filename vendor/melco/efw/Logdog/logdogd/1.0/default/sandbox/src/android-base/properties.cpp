/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <android-base/properties.h>
#include <cutils/properties.h>

#include <map>
#include <string.h>
#include <string>

namespace sandbox {

std::map<std::string, std::string> properties = {{"vendor.vcd", "running"}};

}

extern "C" int property_get(const char* key, char* value, const char* default_value)
{
    if (!key || !value || !default_value) {
        return -1;
    }

    auto it = sandbox::properties.find(key);
    if (it == sandbox::properties.end()) {
        strcpy(value, default_value);
        return strlen(default_value);
    }

    const char* s = it->second.c_str();
    strcpy(value, s);
    return strlen(s);
}

extern "C" int property_set(const char* key, const char* value)
{
    if (!key || !value) {
        return -1;
    }

    sandbox::properties[key] = value;
    return 0;
}

namespace android {
namespace base {

std::string GetProperty(const std::string& key, const std::string& default_value)
{
    auto it = sandbox::properties.find(key);
    if (it == sandbox::properties.end()) {
        return default_value;
    }

    return it->second;
}

bool SetProperty(const std::string& key, const std::string& value)
{
    sandbox::properties[key] = value;
    return true;
}

}  // namespace base
}  // namespace android
