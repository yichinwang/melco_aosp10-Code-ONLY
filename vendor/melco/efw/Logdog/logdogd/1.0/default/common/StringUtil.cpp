/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <string>
#include <string.h>
#ifdef UNIT_TEST
#ifdef private
#undef private
#endif
#endif
#include <sstream>
#ifdef UNIT_TEST
#define private public
#endif
#include "StringUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

/**
 * Splitting character string by specified separator
 * @param[in] str - target character string
 * @param[in] sep - separator
 * @param[in] isContainEmpty - Empty contain flag
 * @return list of splitted strings
 */
std::vector<std::string> StringUtil::split(const std::string& str, const char sep, const bool isContainEmpty)
{
    std::vector<std::string> result;
    std::stringstream stream(str);
    std::string buffer;
    while (std::getline(stream, buffer, sep))
    {
        if (!isContainEmpty && buffer.empty())
        {
            continue;
        }
        result.push_back(buffer);
    }
    return result;
}

/**
 * Splitting character string by specified separator
 * @param[in] str - target character string
 * @param[in] sep - separator(string)
 * @return list of splitted strings
 */
std::vector<std::string> StringUtil::split(const std::string& str, const std::string sep)
{
    std::vector<std::string> result;
    auto sepLength = sep.length(); // Separator length
    if (sepLength == 0)
    {
        result.push_back(str);
    }
    else
    {
        auto offset = std::string::size_type(0);
        while (1) {
            auto pos = str.find(sep, offset);
            if (pos == std::string::npos) {
                result.push_back(str.substr(offset));
                break;
            }
            result.push_back(str.substr(offset, pos - offset));
            offset = pos + sepLength;
        }
    }

    return result;
}

/**
 * Deleting all space characters
 * @param[inout] str - target character string
 * @return void
 */
void StringUtil::deleteSpace(std::string& str)
{
    size_t pos;
    while ((pos = str.find_first_of(" ")) != std::string::npos)
    {
        str.erase(pos, 1);
    }
}

/**
 * Deleting all occurences of specified string
 * @param[inout] str - target character string
 * @param[in] target - string to be deleted
 * @return void
 */
void StringUtil::deleteSpecifiedString(std::string& str, const std::string target)
{
    if (target.empty() == false) {
        size_t pos;
        while ((pos = str.find(target)) != std::string::npos)
        {
            str.erase(pos, target.size());
        }
    }
}

/**
 * Converting string to integer
 * @param[in] strParam - string
 * @param[out] value - integer value
 * @return 0: success, -1: failure
 */
int StringUtil::convertValueFromString(const std::string& strParam, int* value, int base)
{
    // NOTE: the code is not resistant to the invalid values of base (may be crashed)
    if ((strParam.empty()) || (value == nullptr))
    {
        return -1;
    }

    char* err = nullptr;
    *value = static_cast<int>(strtol(strParam.c_str(), &err, base));

    if (*err != '\0')
    {
        return -1;
    }
    return 0;
}

/**
 * Converting string to float
 * @param[in] strParam - string
 * @param[out] value - float value
 * @return 0: success, -1: failure
 */
int StringUtil::convertValueFromString(const std::string& strParam, float* value)
{
    int ret = 0;
    if ((strParam.empty()) || (value == nullptr))
    {
        ret = -1;
    }
    else
    {
        char* err = nullptr;
        *value = strtof(strParam.c_str(), &err);

        if (*err != '\0')
        {
            ret = -1;
        }
    }

    return ret;
}

/**
 * Tests if this string beginning at the specified the specified prefix.
 * @param[in] str - string
 * @param[in] prefix
 * @return true: success, false: failure
 */
bool StringUtil::startsWith(const std::string& str, const std::string& prefix)
{
    bool ret;
    auto size = prefix.size();
    if (str.size() < size)
    {
        ret = false;
    }
    else
    {
        ret = (str.substr(0, size) == prefix);
    }

    return ret;
}

/**
 * Converting BCD char to string
 * @param[in] charBCD - unsigned char
 * @return string value
 */
std::string StringUtil::convertFromBCD(const uint8_t charBCD)
{
    static const char *const lut = "0123456789ABCDEF";
    std::string value = "";

    value += lut[charBCD >> 4];
    value += lut[charBCD & 0x0F];

    return value;
}

/**
 * Converting BCD char array to string
 * @param[in] aryBCD - unsigned char array
 * @return string value
 */
std::string StringUtil::convertFromBCD(const std::vector<uint8_t> aryBCD)
{
    std::string value = "";
    for (size_t i = 0; i < sizeof(uint8_t) * aryBCD.size(); ++i)
    {
        value += convertFromBCD(aryBCD[i]);
    }

    return value;
}

/**
 * Format String
 * @param[in] key - string
 * @param[in] value - string
 * @param[in] addLineCode - bool
 * @return string line
 */
std::string StringUtil::formatKeyValue(const std::string& key, const std::string& value, const bool addLineCode)
{
    if (key.find("vendor.logdog.") == 0)
    {
        // remove prefix from copy4logdog_prop
        return key.substr(strlen("vendor.logdog.")) + "=\"" + value + "\"" + (addLineCode ? "\n" : "");
    }
    return key + "=\"" + value + "\"" + (addLineCode ? "\n" : "");
}

/**
 * Format String
 * @param[in] name - string
 * @param[in] key - string
 * @param[in] value - string
 * @param[in] addLineCode - bool
 * @return string line
 */
std::string StringUtil::formatNameKeyValue(const std::string& name, const std::string& key, const std::string& value, const bool addLineCode)
{
    if (key.find("vendor.logdog.") == 0)
    {
        // remove prefix from copy4logdog_prop
        return name + "/" + key.substr(strlen("vendor.logdog.")) + "=\"" + value + "\"" + (addLineCode ? "\n" : "");
    }
    return name + "/" + key + "=\"" + value + "\"" + (addLineCode ? "\n" : "");
}

}
}
}
