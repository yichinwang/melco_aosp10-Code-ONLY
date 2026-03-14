/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/Worksheet.h"
#include "xlsx/Document.h"

namespace {

const char* const kRootElement = "worksheet";
const char* const kFileType =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml";
const char* const kNamespaceAttribute = "xmlns";
const char* const kNamespaceValue = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";

const char* const kRelNamespaceAttribute = "xmlns:r";
const char* const kRelNamespaceValue =
    "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

const char* const kSheetDataElement = "sheetData";
const char* const kRowElement = "row";
const char* const kRowIndexAttribute = "r";

const char* const kCellElement = "c";
const char* const kCellReferenceAttribute = "r";
const char* const kCellTypeAttribute = "t";
const char* const kCellTypeSharedStr = "s";
const char* const kCellTypeInlineStr = "inlineStr";

const char* const kValueElement = "v";
const char* const kInlineStrElement = "is";
const char* const kTextElement = "t";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

Worksheet::Worksheet(Document& document)
    : DocumentPart(document, kFileType)
    , m_sheetDataElement(nullptr)
{
}

size_t Worksheet::getLastRowIndex() const
{
    size_t rowIndex = 0;
    if (m_sheetDataElement) {
        auto lastRowElement = m_sheetDataElement->LastChildElement(kRowElement);
        if (lastRowElement) {
            while (!lastRowElement->FirstChildElement(kCellElement)) {
                lastRowElement = lastRowElement->PreviousSiblingElement(kRowElement);
            }
            if (lastRowElement) {
                rowIndex = lastRowElement->UnsignedAttribute(kRowIndexAttribute);
            }
        }
    }
    return rowIndex;
}

bool Worksheet::getCellValue(size_t rowIndex, const std::string& columnName, std::string& value)
{
    bool success = false;
    std::string rowIndexStr = std::to_string(rowIndex);
    auto rowElement = findRowElement(rowIndexStr);
    if (rowElement) {
        std::string cellReference = columnName + rowIndexStr;
        auto cellElement = findCellElement(rowElement, cellReference);
        if (cellElement) {
            tinyxml2::XMLElement* valueElement = nullptr;
            const char* cellType = cellElement->Attribute(kCellTypeAttribute);
            if (cellType && strcmp(cellType, kCellTypeInlineStr) == 0) {
                auto inlineStrElement = cellElement->FirstChildElement(kInlineStrElement);
                if (inlineStrElement) {
                    valueElement = inlineStrElement->FirstChildElement(kTextElement);
                }
            }
            else {
                valueElement = cellElement->FirstChildElement(kValueElement);
            }

            if (valueElement) {
                auto textNode = valueElement->FirstChild();
                if (textNode) {
                    const char* cellValue = textNode->Value();
                    if (cellValue) {
                        if (cellType && strcmp(cellType, kCellTypeSharedStr) == 0) {
                            size_t stringId = strtol(cellValue, nullptr, 10);
                            if (m_document.getWorkbook().getStringTable().getString(stringId,
                                                                                    value)) {
                                success = true;
                            }
                        }
                        else {
                            value = cellValue;
                            success = true;
                        }
                    }
                }
            }
        }
    }
    return success;
}

bool Worksheet::setCellValue(size_t rowIndex,
                             const std::string& columnName,
                             const std::string& value)
{
    bool success = false;
    std::string rowIndexStr = std::to_string(rowIndex);
    auto rowElement = findRowElement(rowIndexStr);
    if (!rowElement) {
        rowElement = addRowElement(rowIndexStr);
    }

    std::string cellReference = columnName + rowIndexStr;
    auto cellElement = findCellElement(rowElement, cellReference);
    if (!cellElement) {
        cellElement = addCellElement(rowElement, cellReference);
    }

    if (cellElement) {
        auto valueElement = m_xmlDoc.NewElement(kInlineStrElement);
        if (valueElement) {
            auto textElement = m_xmlDoc.NewElement(kTextElement);
            if (textElement) {
                valueElement->InsertEndChild(textElement);
                auto textNode = m_xmlDoc.NewText(value.c_str());
                if (textNode) {
                    textElement->InsertEndChild(textNode);
                    cellElement->DeleteChildren();
                    cellElement->SetAttribute(kCellTypeAttribute, kCellTypeInlineStr);
                    cellElement->InsertEndChild(valueElement);
                    success = true;
                }
            }
        }
    }

    return success;
}

bool Worksheet::doCreate()
{
    bool success = false;
    auto rootElement = m_xmlDoc.NewElement(kRootElement);
    if (rootElement) {
        rootElement->SetAttribute(kNamespaceAttribute, kNamespaceValue);
        rootElement->SetAttribute(kRelNamespaceAttribute, kRelNamespaceValue);
        m_xmlDoc.InsertEndChild(rootElement);

        m_sheetDataElement = m_xmlDoc.NewElement(kSheetDataElement);
        if (m_sheetDataElement) {
            rootElement->InsertEndChild(m_sheetDataElement);
            success = true;
        }
    }
    return success;
}

bool Worksheet::doOpen()
{
    bool success = false;
    auto rootElement = m_xmlDoc.FirstChildElement(kRootElement);
    if (rootElement) {
        m_sheetDataElement = rootElement->FirstChildElement(kSheetDataElement);
        if (m_sheetDataElement) {
            success = true;
        }
    }
    return success;
}

tinyxml2::XMLElement* Worksheet::findRowElement(const std::string& rowIndex)
{
    auto rowElement = m_sheetDataElement->FirstChildElement(kRowElement);
    while (rowElement) {
        if (rowElement->Attribute(kRowIndexAttribute, rowIndex.c_str())) {
            break;
        }
        rowElement = rowElement->NextSiblingElement(kRowElement);
    }
    return rowElement;
}

tinyxml2::XMLElement* Worksheet::findCellElement(tinyxml2::XMLElement* rowElement,
                                                 const std::string& cellReference)
{
    auto cellElement = rowElement->FirstChildElement(kCellElement);
    while (cellElement) {
        if (cellElement->Attribute(kCellReferenceAttribute, cellReference.c_str())) {
            break;
        }
        cellElement = cellElement->NextSiblingElement(kCellElement);
    }
    return cellElement;
}

tinyxml2::XMLElement* Worksheet::addRowElement(const std::string& rowIndex)
{
    tinyxml2::XMLElement* rowElement = nullptr;
    if (m_sheetDataElement) {
        rowElement = m_xmlDoc.NewElement(kRowElement);
        if (rowElement) {
            rowElement->SetAttribute(kRowIndexAttribute, rowIndex.c_str());
            m_sheetDataElement->InsertEndChild(rowElement);
        }
    }
    return rowElement;
}

tinyxml2::XMLElement* Worksheet::addCellElement(tinyxml2::XMLElement* rowElement,
                                                const std::string& cellReference)
{
    tinyxml2::XMLElement* cellElement = nullptr;
    if (rowElement) {
        cellElement = m_xmlDoc.NewElement(kCellElement);
        if (cellElement) {
            cellElement->SetAttribute(kCellReferenceAttribute, cellReference.c_str());
            rowElement->InsertEndChild(cellElement);
        }
    }
    return cellElement;
}

}  // namespace xlsx
}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
