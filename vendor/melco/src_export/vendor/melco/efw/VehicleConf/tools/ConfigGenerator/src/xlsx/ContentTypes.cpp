/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/ContentTypes.h"
#include "xlsx/Document.h"

namespace {

const char* const kRootElement = "Types";
const char* const kNamespaceAttribute = "xmlns";
const char* const kNamespaceValue = "http://schemas.openxmlformats.org/package/2006/content-types";

const char* const kDefaultElement = "Default";
const char* const kDefaultExtAttribute = "Extension";
const char* const kDefaultTypeAttribute = "ContentType";

const char* const kOverrideElement = "Override";
const char* const kOverridePartAttribute = "PartName";
const char* const kOverrideTypeAttribute = "ContentType";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

ContentTypes::ContentTypes(Document& document)
    : m_document(document)
    , m_rootElement(nullptr)
{
}

bool ContentTypes::create(std::string filePath)
{
    bool success = false;
    auto xmlDecl = m_xmlDoc.NewDeclaration();
    if (xmlDecl) {
        m_xmlDoc.InsertEndChild(xmlDecl);
        m_rootElement = m_xmlDoc.NewElement(kRootElement);
        if (m_rootElement) {
            m_rootElement->SetAttribute(kNamespaceAttribute, kNamespaceValue);
            m_xmlDoc.InsertEndChild(m_rootElement);

            m_filePath = std::move(filePath);
            success = true;
        }
    }
    return success;
}

bool ContentTypes::open(std::string filePath)
{
    bool success = false;
    if (m_document.loadXmlDoc(filePath, m_xmlDoc)) {
        m_rootElement = m_xmlDoc.FirstChildElement(kRootElement);
        if (m_rootElement) {
            m_filePath = std::move(filePath);
            success = true;
        }
    }
    return success;
}

bool ContentTypes::save() { return m_document.storeXmlDoc(m_filePath, m_xmlDoc); }

bool ContentTypes::addExtensionType(const std::string& extension, const std::string& type)
{
    bool success = false;
    if (m_rootElement) {
        auto defaultElement = m_xmlDoc.NewElement(kDefaultElement);
        if (defaultElement) {
            defaultElement->SetAttribute(kDefaultExtAttribute, extension.c_str());
            defaultElement->SetAttribute(kDefaultTypeAttribute, type.c_str());
            m_rootElement->InsertEndChild(defaultElement);
            success = true;
        }
    }
    return success;
}

bool ContentTypes::addFileType(const std::string& filePath, const std::string& type)
{
    bool success = false;
    if (m_rootElement) {
        auto overrideElement = m_xmlDoc.NewElement(kOverrideElement);
        if (overrideElement) {
            overrideElement->SetAttribute(kOverridePartAttribute, ("/" + filePath).c_str());
            overrideElement->SetAttribute(kOverrideTypeAttribute, type.c_str());
            m_rootElement->InsertEndChild(overrideElement);
            success = true;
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
