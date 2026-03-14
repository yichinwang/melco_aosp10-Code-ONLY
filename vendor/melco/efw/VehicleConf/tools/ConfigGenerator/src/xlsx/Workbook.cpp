/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/Workbook.h"
#include "xlsx/Document.h"

namespace {

const char* const kStringTablePath = "xl/sharedStrings.xml";

const char* const kRootElement = "workbook";
const char* const kFileType =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml";
const char* const kNamespaceAttribute = "xmlns";
const char* const kNamespaceValue = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";

const char* const kRelNamespaceAttribute = "xmlns:r";
const char* const kRelNamespaceValue =
    "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

const char* const kSheetRelType =
    "http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet";
const char* const kSheetsElement = "sheets";
const char* const kSheetElement = "sheet";
const char* const kSheetNameAttribute = "name";
const char* const kSheetIdAttribute = "sheetId";
const char* const kSheetRelIdAttribute = "r:id";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

Workbook::Workbook(Document& document)
    : DocumentPart(document, kFileType)
    , m_stringTable(document)
    , m_sheetsElement(nullptr)
    , m_nextId(1)
{
}

StringTable& Workbook::getStringTable() { return m_stringTable; }

Worksheet* Workbook::getWorksheet(const std::string& sheetName)
{
    Worksheet* sheet = nullptr;
    auto it = m_worksheets.find(sheetName);
    if (it != m_worksheets.end()) {
        if (!it->second.worksheet) {
            auto worksheet = std::make_unique<Worksheet>(m_document);
            if (worksheet->open(it->second.path)) {
                it->second.worksheet = std::move(worksheet);
            }
        }
        sheet = it->second.worksheet.get();
    }
    return sheet;
}

bool Workbook::addWorksheet(const std::string& sheetName)
{
    bool success = false;
    if (m_worksheets.find(sheetName) == m_worksheets.end()) {
        std::string sheetId = std::to_string(m_nextId);
        std::string sheetRelPath = "worksheets/sheet" + sheetId + ".xml";
        std::string sheetPath = "xl/" + sheetRelPath;

        auto sheet = std::make_unique<Worksheet>(m_document);
        if (sheet->create(sheetPath)) {
            std::string sheetRelId;
            if (getRels().addRelationship(kSheetRelType, sheetRelPath.c_str(), sheetRelId)) {
                if (m_sheetsElement) {
                    auto sheetElement = m_xmlDoc.NewElement(kSheetElement);
                    if (sheetElement) {
                        sheetElement->SetAttribute(kSheetNameAttribute, sheetName.c_str());
                        sheetElement->SetAttribute(kSheetIdAttribute, sheetId.c_str());
                        sheetElement->SetAttribute(kSheetRelIdAttribute, sheetRelId.c_str());
                        m_sheetsElement->InsertEndChild(sheetElement);

                        m_worksheets.insert(
                            {sheetName, WorksheetInfo{sheetPath, std::move(sheet)}});
                        ++m_nextId;
                        success = true;
                    }
                }
            }
        }
    }
    return success;
}

bool Workbook::doCreate()
{
    bool success = false;
    auto rootElement = m_xmlDoc.NewElement(kRootElement);
    if (rootElement) {
        rootElement->SetAttribute(kNamespaceAttribute, kNamespaceValue);
        rootElement->SetAttribute(kRelNamespaceAttribute, kRelNamespaceValue);
        m_xmlDoc.InsertEndChild(rootElement);

        m_sheetsElement = m_xmlDoc.NewElement(kSheetsElement);
        if (m_sheetsElement) {
            rootElement->InsertEndChild(m_sheetsElement);
            success = true;
        }
    }
    return success;
}

bool Workbook::doOpen()
{
    bool success = false;

    /* Not checking for errors because not all documents have string tables */
    m_stringTable.open(kStringTablePath);

    auto rootElement = m_xmlDoc.FirstChildElement(kRootElement);
    if (rootElement) {
        m_sheetsElement = rootElement->FirstChildElement(kSheetsElement);
        if (m_sheetsElement) {
            auto sheetElement = m_sheetsElement->FirstChildElement(kSheetElement);
            while (sheetElement) {
                const char* name = sheetElement->Attribute(kSheetNameAttribute);
                const char* relId = sheetElement->Attribute(kSheetRelIdAttribute);
                if (name && relId) {
                    std::string relPath;
                    if (getRels().getRelationship(relId, relPath)) {
                        size_t sheetId = sheetElement->UnsignedAttribute(kSheetIdAttribute);
                        if (sheetId >= m_nextId) {
                            m_nextId = sheetId + 1;
                        }
                        m_worksheets.insert({name, WorksheetInfo{relPath, nullptr}});
                    }
                }
                sheetElement = sheetElement->NextSiblingElement(kSheetElement);
            }
            success = true;
        }
    }
    return success;
}

bool Workbook::doSave()
{
    bool success = true;
    for (auto&& pair : m_worksheets) {
        if (pair.second.worksheet) {
            if (!pair.second.worksheet->save()) {
                success = false;
            }
        }
    }
    return success;
}

}  // namespace xlsx
}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
