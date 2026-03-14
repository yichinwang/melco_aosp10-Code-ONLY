/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/DocumentPart.h"
#include "xlsx/Document.h"

namespace {
std::string getRelsPath(const std::string& filePath, std::string& dirPath)
{
    std::string relsPath;
    auto slashPos = filePath.find_last_of('/');
    if (slashPos != std::string::npos) {
        const char* fileName = filePath.c_str() + slashPos + 1;
        dirPath = filePath.substr(0, slashPos + 1);
        relsPath = dirPath + "_rels/" + fileName + ".rels";
    }
    return relsPath;
}
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

DocumentPart::DocumentPart(Document& document, std::string fileType)
    : m_document(document)
    , m_fileType(std::move(fileType))
    , m_rels(document)
{
}

bool DocumentPart::create(std::string filePath)
{
    bool success = false;
    auto xmlDecl = m_xmlDoc.NewDeclaration();
    if (xmlDecl) {
        m_xmlDoc.InsertEndChild(xmlDecl);

        std::string dirPath;
        std::string relsPath = getRelsPath(filePath, dirPath);
        if (m_rels.create(relsPath, dirPath)) {
            if (doCreate()) {
                if (m_document.getTypes().addFileType(filePath, m_fileType)) {
                    m_filePath = std::move(filePath);
                    success = true;
                }
            }
        }
    }
    return success;
}

bool DocumentPart::open(std::string filePath)
{
    bool success = false;
    if (m_document.loadXmlDoc(filePath, m_xmlDoc)) {
        std::string dirPath;
        std::string relsPath = getRelsPath(filePath, dirPath);
        /* Not checking for errors because not all parts have rels */
        m_rels.open(relsPath, dirPath);
        if (doOpen()) {
            m_filePath = std::move(filePath);
            success = true;
        }
    }
    return success;
}

bool DocumentPart::save()
{
    bool success = false;
    if (m_document.storeXmlDoc(m_filePath, m_xmlDoc)) {
        if (m_rels.save()) {
            if (doSave()) {
                success = true;
            }
        }
    }
    return success;
}

Relationships& DocumentPart::getRels() { return m_rels; }

bool DocumentPart::doCreate() { return true; }

bool DocumentPart::doOpen() { return true; }

bool DocumentPart::doSave() { return true; }

}  // namespace xlsx
}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
