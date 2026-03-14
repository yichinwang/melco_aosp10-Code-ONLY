/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "JsonParser.h"
#include "DAuthDaemonLog.h"
#include <cstring>
#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

/*
 * Sample configuration file:
 *
 * {"SAM":
 *   {"Version":"1.0",
 *    "ValidityCounter":"65535",
 *    "SignatureFileName":"739848515_SAM_DebuggingL2.sig",
 *    "CertificateFileName":"SAMcert.pem",
 *    "SAMType":"DebuggingL2",
 *    "Install":true,
 *    "ECUId":"739848515",
 *    "TimeStamp":"132073013194479015"}
 * }
 *
 */

template<typename T>
struct StringConverter
{
    bool stringToUInt(const std::string& str, T& out)
    {
        bool res = false;

        if (std::all_of(str.begin(), str.end(), ::isdigit))
        {
            std::stringstream convertor(str);
            convertor >> out;
            if (!convertor.fail() && convertor.eof())
            {
                res = true;
            }
        }

        return res;
    }
};

void printJson(const FileData& cfg)
{
    std::istringstream iss(std::string(cfg.begin(), cfg.end()));
    std::string item;
    while (std::getline(iss, item, '\n'))
    {
        MLOGD(LogFuncId::DAUTH, JSONLine, item.c_str());
    }
}

ParsingResult JsonParser::parse(const FileData& configFile, AuthData& aData)
{
    Json::Reader reader;
    Json::Value root;
    ParsingResult res = ParsingResult::JSON_CORRUPTED;

    printJson(configFile);
    if (reader.parse(std::string(configFile.begin(), configFile.end()), root, false))
    {
        if (root.isObject()
            && root[GROUP_SAM].isObject()
            && root[GROUP_SAM][SIGNATURE].isString()
            && root[GROUP_SAM][CERTIFICATE].isString()
            && root[GROUP_SAM][FORMAT_VERSION].isString()
            && root[GROUP_SAM][INSTALL].isBool()
            && root[GROUP_SAM][DEVICE_UNIQUE_ID].isString()
            && root[GROUP_SAM][TIME_STAMP].isString()
            && root[GROUP_SAM][VALIDITY_COUNTER].isString()
            && root[GROUP_SAM][SAM_TYPE].isString()
        )
        {
            res = ParsingResult::OK;

            aData.signatureFileName = root[GROUP_SAM][SIGNATURE].asString();
            aData.certificateFileName = root[GROUP_SAM][CERTIFICATE].asString();
            aData.version          = root[GROUP_SAM][FORMAT_VERSION].asString();
            aData.install          = root[GROUP_SAM][INSTALL].asBool();
            aData.deviceUniqueID   = root[GROUP_SAM][DEVICE_UNIQUE_ID].asString();
            aData.samType          = stringToSamType(root[GROUP_SAM][SAM_TYPE].asString());

            StringConverter<uint16_t> converter16;
            std::string strValidityCounter = root[GROUP_SAM][VALIDITY_COUNTER].asString();
            if (!converter16.stringToUInt(strValidityCounter, aData.validityCounter))
            {
                res = ParsingResult::JSON_PARSE_ERROR;
                MLOGW(LogFuncId::DAUTH, ValidityCounterError, strValidityCounter);
            }

            StringConverter<uint64_t> converter64;
            std::string strTimeStamp = root[GROUP_SAM][TIME_STAMP].asString();
            if (!converter64.stringToUInt(strTimeStamp, aData.timeStamp))
            {
                res = ParsingResult::JSON_PARSE_ERROR;
                MLOGW(LogFuncId::DAUTH, TimeStampError, strTimeStamp);
            }
        }
        else
        {
            res = ParsingResult::JSON_PARSE_ERROR;
            MLOGW(LogFuncId::DAUTH, JSONFileParseFailed);
        }
    }

    return res;
}

SAMType JsonParser::stringToSamType(const std::string& samType)
{
    SAMType res = SAMType::INVALID;

    MLOGD(LogFuncId::DAUTH, SamType, samType.c_str());
    if (samType == "LoggingL1") {
        res = SAMType::LOGGING_L1;
    } else if (samType == "LoggingL2") {
        res = SAMType::LOGGING_L2;
    } else if (samType == "DebuggingL1") {
        res = SAMType::DEBUGGING_L1;
    } else if (samType == "DebuggingL2") {
        res = SAMType::DEBUGGING_L2;
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
