/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XlsxWriter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

std::unique_ptr<IXlsxWriter> IXlsxWriter::create(const std::string& filePath)
{
    auto writer = std::make_unique<impl::XlsxWriter>();
    if (!writer->initialize(filePath)) {
        writer.reset();
    }
    return writer;
}

namespace impl {

bool XlsxWriter::initialize(const std::string& filePath) { return m_document.create(filePath); }

bool XlsxWriter::setCellValue(const std::string& sheetName,
                              size_t rowIndex,
                              const std::string& columnName,
                              const std::string& value)
{
    bool success = false;
    xlsx::Workbook& workbook = m_document.getWorkbook();
    xlsx::Worksheet* sheet = workbook.getWorksheet(sheetName);
    if (!sheet) {
        if (workbook.addWorksheet(sheetName)) {
            sheet = workbook.getWorksheet(sheetName);
        }
    }

    if (sheet) {
        if (sheet->setCellValue(rowIndex, columnName, value)) {
            success = true;
        }
    }
    return success;
}

bool XlsxWriter::saveChanges() { return m_document.save(); }

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
