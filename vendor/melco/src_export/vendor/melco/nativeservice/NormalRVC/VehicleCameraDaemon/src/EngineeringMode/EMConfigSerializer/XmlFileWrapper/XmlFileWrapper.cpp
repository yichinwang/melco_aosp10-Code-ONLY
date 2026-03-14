/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "XmlFileWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <cstring>
#include <libxml/xmlsave.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

XmlFileWrapper::XmlFileWrapper(IFileWrapperFactory& fileWrapperFactory)
    : mFileWrapperFactory{fileWrapperFactory} {};

bool XmlFileWrapper::readXmlFile(const std::string& fileName, xmlDocPtr* docPtr) const
{
    std::unique_ptr<IFileWrapper> fileWrapper =
        mFileWrapperFactory.createFileWrapper(fileName, EOpenMode::ReadFromFile);
    if (fileWrapper) {
        size_t sizeOfFile = fileWrapper->getFileSize();
        std::string bufString;
        if (fileWrapper->readFile(bufString, sizeOfFile) && (bufString.size() == sizeOfFile) &&
            (bufString.size() != 0)) {
            xmlChar bufXmlString[bufString.size()];
            strcpy(reinterpret_cast<char*>(bufXmlString), bufString.c_str());
            *docPtr = xmlParseDoc(bufXmlString);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::XmlFileWrapper_readXmlFile_read_file_fail,
                  fileName.c_str(), static_cast<uint32_t>(bufString.size()),
                  static_cast<uint32_t>(sizeOfFile));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::XmlFileWrapper_readXmlFile_open_file_fail, fileName.c_str());
    }

    return *docPtr != nullptr;
}

bool XmlFileWrapper::writeXmlFile(const std::string& fileName, xmlDocPtr xmlDoc) const
{
    bool result = false;
    xmlChar* xmlBuff = nullptr;
    int32_t bufferSize = 0;
    if (xmlDoc != nullptr) {
        xmlDocDumpFormatMemory(xmlDoc, &xmlBuff, &bufferSize, 1);
        if (xmlBuff != nullptr && bufferSize > 0) {
            std::string xmlBufString(reinterpret_cast<char*>(xmlBuff), bufferSize);
            xmlFree(xmlBuff);
            std::unique_ptr<IFileWrapper> fileWrapper =
                mFileWrapperFactory.createFileWrapper(fileName, EOpenMode::WriteToFile);
            if (fileWrapper) {
                result = fileWrapper->writeFile(xmlBufString);
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::XmlFileWrapper_writeXmlFile_open_file_fail,
                      fileName.c_str());
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::XmlFileWrapper_writeXmlFile_write_xml_fail, bufferSize,
                  fileName.c_str());
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::XmlFileWrapper_writeXmlFile_xml_doc_is_nullptr,
              fileName.c_str());
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
