/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigGenerator.h"

#include <iostream>
#include <sstream>
#include <vector>

namespace {

const size_t kFirstRowIndex = 4;

const char* const kConfigSheetName = "ME_Config";
const char* const kKeyColumnName = "B";
const char* const kTypeColumnName = "C";
const char* const kValueColumnName = "E";

const char* const kByteTypeStr = "Byte";
const char* const kIntTypeStr = "Int";
const char* const kStringTypeStr = "String";
const char* const kByteArrayTypeStr = "ByteArray";

template <typename ValueType>
bool strToNum(const std::string& str, ValueType& value, long maxValue, int base = 10)
{
    bool success = false;
    char* end = nullptr;
    long longValue = strtol(str.c_str(), &end, base);
    if (end == &*str.end()) {
        if (longValue <= maxValue) {
            value = longValue;
            success = true;
        }
    }
    return success;
}

bool strToByteArray(const std::string& str, std::vector<uint8_t>& arr)
{
    bool result = true;
    uint8_t byte = 0;
    size_t bytesCount = str.size() / 2;
    for (size_t i = 0; i < bytesCount; i++) {
        if (strToNum(str.substr(i, 2), byte, UINT8_MAX, 16)) {
            arr.push_back(byte);
        }
        else {
            result = false;
            break;
        }
    }
    return result;
}

std::string trim(const std::string& str, const std::string& whitespace)
{
    std::string retStr;
    auto strBegin = str.find_first_not_of(whitespace);
    if (strBegin != std::string::npos) {
        auto strEnd = str.find_last_not_of(whitespace);
        auto strRange = strEnd - strBegin + 1;
        retStr = str.substr(strBegin, strRange);
    }

    return retStr;
}

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

void ConfigGenerator::generate(IXlsxReader& xlsxReader,
                               impl::VehicleConfigWriterInternal& configWriter)
{
    size_t lastRowIndex = 0;
    if (xlsxReader.getLastRowIndex(kConfigSheetName, lastRowIndex)) {
        size_t totalCount = lastRowIndex - kFirstRowIndex + 1;
        size_t successCount = 0;
        for (size_t i = kFirstRowIndex; i <= lastRowIndex; ++i) {
            std::string key, type, value;
            if (!xlsxReader.getCellValue(kConfigSheetName, i, kKeyColumnName, key)) {
                std::cout << "Failed to get key name from " << kKeyColumnName << i << " cell."
                          << std::endl;
                continue;
            }

            if (!xlsxReader.getCellValue(kConfigSheetName, i, kTypeColumnName, type)) {
                std::cout << "Failed to get key type from " << kTypeColumnName << i << " cell."
                          << std::endl;
                continue;
            }

            if (!xlsxReader.getCellValue(kConfigSheetName, i, kValueColumnName, value)) {
                std::cout << "Failed to get key value from " << kValueColumnName << i << " cell."
                          << std::endl;
                continue;
            }
            value = trim(value, " \r\n\t\"");

            bool isConverted = false;
            bool isWritten = false;
            if (type == kByteTypeStr) {
                uint8_t byteValue = 0;
                if (strToNum(value, byteValue, UINT8_MAX)) {
                    isConverted = true;
                    isWritten = (configWriter.setByte(key, byteValue) == 0);
                }
            }
            else if (type == kIntTypeStr) {
                int32_t intValue = 0;
                if (strToNum(value, intValue, INT32_MAX)) {
                    isConverted = true;
                    isWritten = (configWriter.setInt(key, intValue) == 0);
                }
            }
            else if (type == kStringTypeStr) {
                isConverted = true;
                isWritten = (configWriter.setString(key, value) == 0);
            }
            else if (type == kByteArrayTypeStr) {
                std::vector<uint8_t> byteArrayValue;
                if (strToByteArray(value, byteArrayValue)) {
                    isConverted = true;
                    isWritten = (configWriter.setByteArray(key, byteArrayValue.data(),
                                                           byteArrayValue.size()) == 0);
                }
            }
            else {
                std::cout << "Unknown " << type << " type for " << key << std::endl;
                continue;
            }

            if (!isConverted) {
                std::cout << "Wrong " << key << " value: \"" << value << "\" for " << type
                          << " type." << std::endl;
            }
            else if (!isWritten) {
                std::cout << "Failed to write " << key << " with value: \"" << value << "\" and "
                          << type << " type." << std::endl;
            }
            else {
                ++successCount;
            }
        }

        std::cout << "Config generation complete: " << successCount << " successful, "
                  << totalCount - successCount << " failed." << std::endl;
    }
    else {
        std::cout << "Failed to get row count for " << kConfigSheetName << " sheet." << std::endl;
    }
}

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
