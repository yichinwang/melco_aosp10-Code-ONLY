/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/Document.h"

namespace {

const char* const kContentTypesPath = "[Content_Types].xml";
const char* const kRelsPath = "_rels/.rels";
const char* const kWorkbookPath = "xl/workbook.xml";

const char* const kRelsExtension = ".rels";
const char* const kRelsType = "application/vnd.openxmlformats-package.relationships+xml";
const char* const kOfficeDocRel =
    "http://purl.oclc.org/ooxml/officeDocument/relationships/officeDocument";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

Document::Document()
    : m_types(*this)
    , m_rels(*this)
    , m_workbook(*this)
{
}

bool Document::create(std::string filePath)
{
    bool success = false;
    if (m_types.create(kContentTypesPath) && m_types.addExtensionType(kRelsExtension, kRelsType)) {
        std::string workbookRelId;
        if (m_rels.create(kRelsPath) &&
            m_rels.addRelationship(kOfficeDocRel, kWorkbookPath, workbookRelId)) {
            if (m_workbook.create(kWorkbookPath)) {
                m_filePath = std::move(filePath);
                success = true;
            }
        }
    }
    return success;
}

bool Document::open(std::string filePath)
{
    bool success = false;
    if (m_zipReader.open(filePath)) {
        if (m_types.open(kContentTypesPath)) {
            if (m_rels.open(kRelsPath)) {
                if (m_workbook.open(kWorkbookPath)) {
                    m_filePath = std::move(filePath);
                    success = true;
                }
            }
        }
    }
    return success;
}

bool Document::save()
{
    bool success = false;
    if (m_zipWriter.open(m_filePath)) {
        if (m_workbook.save()) {
            if (m_rels.save()) {
                if (m_types.save()) {
                    if (m_zipWriter.close()) {
                        success = true;
                    }
                }
            }
        }
    }
    return success;
}

ContentTypes& Document::getTypes() { return m_types; }

Workbook& Document::getWorkbook() { return m_workbook; }

bool Document::loadXmlDoc(const std::string& filePath, tinyxml2::XMLDocument& xmlDoc)
{
    bool success = false;
    std::string fileContent;
    if (m_zipReader.read(filePath, fileContent)) {
        if (xmlDoc.Parse(fileContent.c_str()) == tinyxml2::XML_SUCCESS) {
            success = true;
        }
    }
    return success;
}

bool Document::storeXmlDoc(const std::string& filePath, tinyxml2::XMLDocument& xmlDoc)
{
    bool success = false;
    /* "true" means "compact", i.e. without newlines and indentation */
    tinyxml2::XMLPrinter printer(nullptr, true);
    xmlDoc.Print(&printer);
    if (m_zipWriter.write(filePath, printer.CStr())) {
        success = true;
    }
    return success;
}

}  // namespace xlsx
}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
