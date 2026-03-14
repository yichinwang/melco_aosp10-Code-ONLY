/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XlsxReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

std::unique_ptr<IXlsxReader> IXlsxReader::create(const std::string& filePath)
{
    auto reader = std::make_unique<impl::XlsxReader>();
    if (!reader->initialize(filePath)) {
        reader.reset();
    }
    return reader;
}

namespace impl {

bool XlsxReader::initialize(const std::string& filePath) { return m_document.open(filePath); }

bool XlsxReader::getLastRowIndex(const std::string& sheetName, size_t& rowIndex)
{
    bool success = false;
    xlsx::Worksheet* sheet = m_document.getWorkbook().getWorksheet(sheetName);
    if (sheet) {
        rowIndex = sheet->getLastRowIndex();
        success = true;
    }
    return success;
}

bool XlsxReader::getCellValue(const std::string& sheetName,
                              size_t rowIndex,
                              const std::string& columnName,
                              std::string& value)
{
    bool success = false;
    xlsx::Worksheet* sheet = m_document.getWorkbook().getWorksheet(sheetName);
    if (sheet) {
        if (sheet->getCellValue(rowIndex, columnName, value)) {
            success = true;
        }
    }
    return success;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
