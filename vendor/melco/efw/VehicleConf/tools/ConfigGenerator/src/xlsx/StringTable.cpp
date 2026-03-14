/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "xlsx/StringTable.h"

namespace {

const char* const kRootElement = "sst";
const char* const kFileType =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml";
const char* const kStringItemElement = "si";
const char* const kTextElement = "t";

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {
namespace xlsx {

StringTable::StringTable(Document& document)
    : DocumentPart(document, kFileType)
    , m_uncachedElement(nullptr)
{
}

bool StringTable::getString(size_t id, std::string& value)
{
    bool success = false;
    if (id >= m_cache.size()) {
        initializeCache(id);
    }

    if (id < m_cache.size()) {
        value = m_cache[id];
        success = true;
    }
    return success;
}

bool StringTable::doOpen()
{
    bool success = false;
    auto rootElement = m_xmlDoc.FirstChildElement(kRootElement);
    if (rootElement) {
        m_uncachedElement = rootElement->FirstChildElement(kStringItemElement);
        success = true;
    }
    return success;
}

void StringTable::initializeCache(size_t lastIndex)
{
    for (size_t index = m_cache.size(); index <= lastIndex; ++index) {
        if (!m_uncachedElement) {
            break;
        }

        const char* str = "";
        auto textElement = m_uncachedElement->FirstChildElement(kTextElement);
        if (textElement) {
            auto textNode = textElement->FirstChild();
            if (textNode) {
                const char* textValue = textNode->Value();
                if (textValue) {
                    str = textValue;
                }
            }
        }
        m_cache.push_back(str);
        m_uncachedElement = m_uncachedElement->NextSiblingElement(kStringItemElement);
    }
}

}  // namespace xlsx
}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
