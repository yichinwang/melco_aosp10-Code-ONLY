/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/Relationships.h"
#include "xlsx/Document.h"

#include <android-base/parseint.h>
#include <android-base/strings.h>

namespace {

const char* const kRootElement = "Relationships";
const char* const kNamespaceAttribute = "xmlns";
const char* const kNamespaceValue = "http://schemas.openxmlformats.org/package/2006/relationships";

const char* const kRelationshipElement = "Relationship";
const char* const kRelationshipIdAttribute = "Id";
const char* const kRelationshipTargetAttribute = "Target";
const char* const kRelationshipTypeAttribute = "Type";
const char* const kRelationshipIdPrefix = "rId";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

Relationships::Relationships(Document& document)
    : m_document(document)
    , m_rootElement(nullptr)
    , m_nextId(1)
{
}

bool Relationships::create(std::string filePath, std::string dirPath)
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
            m_dirPath = std::move(dirPath);
            success = true;
        }
    }
    return success;
}

bool Relationships::open(std::string filePath, std::string dirPath)
{
    bool success = false;
    if (m_document.loadXmlDoc(filePath, m_xmlDoc)) {
        m_rootElement = m_xmlDoc.FirstChildElement(kRootElement);
        if (m_rootElement) {
            auto relElement = m_rootElement->FirstChildElement(kRelationshipElement);
            while (relElement) {
                const char* idStr = relElement->Attribute(kRelationshipIdAttribute);
                const char* target = relElement->Attribute(kRelationshipTargetAttribute);
                if (idStr && target) {
                    size_t id = 0;
                    if (parseId(idStr, id) && id >= m_nextId) {
                        m_nextId = id + 1;
                    }
                    m_cache.insert({idStr, dirPath + target});
                }
                relElement = relElement->NextSiblingElement(kRelationshipElement);
            }

            m_filePath = std::move(filePath);
            m_dirPath = std::move(dirPath);
            success = true;
        }
    }
    return success;
}

bool Relationships::save()
{
    bool success = false;
    /* Don't save empty relationships file */
    if (!m_cache.empty()) {
        success = m_document.storeXmlDoc(m_filePath, m_xmlDoc);
    }
    else {
        success = true;
    }
    return success;
}

bool Relationships::getRelationship(const std::string& id, std::string& filePath)
{
    bool success = false;
    auto it = m_cache.find(id);
    if (it != m_cache.end()) {
        filePath = it->second;
        success = true;
    }
    return success;
}

bool Relationships::addRelationship(const std::string& type,
                                    const std::string& filePath,
                                    std::string& id)
{
    bool success = false;
    if (m_rootElement) {
        auto relElement = m_xmlDoc.NewElement(kRelationshipElement);
        if (relElement) {
            id = kRelationshipIdPrefix + std::to_string(m_nextId);
            relElement->SetAttribute(kRelationshipIdAttribute, id.c_str());
            relElement->SetAttribute(kRelationshipTargetAttribute, filePath.c_str());
            relElement->SetAttribute(kRelationshipTypeAttribute, type.c_str());
            m_rootElement->InsertEndChild(relElement);

            m_cache.insert({id, m_dirPath + filePath});
            ++m_nextId;
            success = true;
        }
    }
    return success;
}

bool Relationships::parseId(const std::string& idStr, size_t& id)
{
    bool success = false;
    if (android::base::StartsWith(idStr, kRelationshipIdPrefix)) {
        if (android::base::ParseUint(idStr.c_str() + strlen(kRelationshipIdPrefix), &id)) {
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
