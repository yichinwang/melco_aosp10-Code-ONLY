/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XlsxGenerator.h"

#include <iomanip>
#include <iostream>
#include <sstream>
#include <vector>

namespace {

const size_t kFirstRowIndex = 4;

const char* const kConfigSheetName = "ME_Config";
const char* const kIndexColumnTitle = "No.";
const char* const kKeyColumnTitle = "Key name";
const char* const kTypeColumnTitle = "Data Type";
const char* const kSizeColumnTitle = "Size/Length";
const char* const kValueColumnTitle = "Current Value";

const char* const kIndexColumnName = "A";
const char* const kKeyColumnName = "B";
const char* const kTypeColumnName = "C";
const char* const kSizeColumnName = "D";
const char* const kValueColumnName = "E";

const char* const kByteTypeStr = "Byte";
const char* const kIntTypeStr = "Int";
const char* const kStringTypeStr = "String";
const char* const kByteArrayTypeStr = "ByteArray";

std::string byteArrayToStr(const std::vector<uint8_t>& arr)
{
    std::stringstream stream;
    stream << std::hex << std::uppercase << std::setfill('0');
    for (auto&& value : arr) {
        stream << std::setw(2) << (int)value;
    }
    return stream.str();
}

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

void XlsxGenerator::generate(IXlsxWriter& xlsxWriter,
                             impl::VehicleConfigReaderInternal& configReader)
{
    std::vector<KeyInfo> keys;
    if (configReader.getAllKeys(keys) == 0) {
        xlsxWriter.setCellValue(kConfigSheetName, kFirstRowIndex - 1, kIndexColumnName,
                                kIndexColumnTitle);
        xlsxWriter.setCellValue(kConfigSheetName, kFirstRowIndex - 1, kKeyColumnName,
                                kKeyColumnTitle);
        xlsxWriter.setCellValue(kConfigSheetName, kFirstRowIndex - 1, kTypeColumnName,
                                kTypeColumnTitle);
        xlsxWriter.setCellValue(kConfigSheetName, kFirstRowIndex - 1, kSizeColumnName,
                                kSizeColumnTitle);
        xlsxWriter.setCellValue(kConfigSheetName, kFirstRowIndex - 1, kValueColumnName,
                                kValueColumnTitle);

        size_t rowIndex = kFirstRowIndex;
        size_t totalCount = 0;
        size_t successCount = 0;
        for (auto&& key : keys) {
            std::string value, type, size;

            bool isRead = false;
            if (key.second == KeyType::Byte) {
                uint8_t byteValue = 0;
                if (configReader.getByte(key.first, byteValue) == 0) {
                    type = kByteTypeStr;
                    value = std::to_string(byteValue);
                    size = std::to_string(sizeof(byteValue));
                    isRead = true;
                }
            }
            else if (key.second == KeyType::Int) {
                int32_t intValue = 0;
                if (configReader.getInt(key.first, intValue) == 0) {
                    type = kIntTypeStr;
                    value = std::to_string(intValue);
                    size = std::to_string(sizeof(intValue));
                    isRead = true;
                }
            }
            else if (key.second == KeyType::String) {
                if (configReader.getString(key.first, value) == 0) {
                    type = kStringTypeStr;
                    value = '"' + value + '"';
                    isRead = true;
                }
            }
            else if (key.second == KeyType::ByteArray) {
                std::vector<uint8_t> byteArrayValue;
                if (configReader.getByteArray(key.first, byteArrayValue) == 0) {
                    type = kByteArrayTypeStr;
                    value = byteArrayToStr(byteArrayValue);
                    size = std::to_string(byteArrayValue.size());
                    isRead = true;
                }
            }

            if (isRead) {
                bool isWritten = true;
                if (!xlsxWriter.setCellValue(kConfigSheetName, rowIndex, kIndexColumnName,
                                             std::to_string(successCount + 1))) {
                    isWritten = false;
                    std::cout << "Failed to set key index to " << kIndexColumnName << rowIndex
                              << " cell." << std::endl;
                }

                if (!xlsxWriter.setCellValue(kConfigSheetName, rowIndex, kKeyColumnName,
                                             key.first)) {
                    isWritten = false;
                    std::cout << "Failed to set key name to " << kKeyColumnName << rowIndex
                              << " cell." << std::endl;
                }

                if (!xlsxWriter.setCellValue(kConfigSheetName, rowIndex, kTypeColumnName, type)) {
                    isWritten = false;
                    std::cout << "Failed to set key type to " << kTypeColumnName << rowIndex
                              << " cell." << std::endl;
                }

                if (!xlsxWriter.setCellValue(kConfigSheetName, rowIndex, kSizeColumnName, size)) {
                    isWritten = false;
                    std::cout << "Failed to set key size to " << kSizeColumnName << rowIndex
                              << " cell." << std::endl;
                }

                if (!xlsxWriter.setCellValue(kConfigSheetName, rowIndex, kValueColumnName, value)) {
                    isWritten = false;
                    std::cout << "Failed to set key value to " << kValueColumnName << rowIndex
                              << " cell." << std::endl;
                }

                if (isWritten) {
                    ++successCount;
                    ++rowIndex;
                }
            }
            else {
                std::cout << "Failed to read " << key.first << std::endl;
            }
            ++totalCount;
        };

        if (xlsxWriter.saveChanges()) {
            std::cout << "XLSX generation complete: " << successCount << " successful, "
                      << totalCount - successCount << " failed." << std::endl;
        }
        else {
            std::cout << "Failed to save XLSX file." << std::endl;
        }
    }
    else {
        std::cout << "Failed to get all keys." << std::endl;
    }
}

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
