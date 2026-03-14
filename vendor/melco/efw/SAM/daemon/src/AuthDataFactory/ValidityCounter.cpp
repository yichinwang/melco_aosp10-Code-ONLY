/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ValidityCounter.h"

#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

ValidityCounter::ValidityCounter(std::shared_ptr<IFileSystemOperations> aFso)
    : m_fso(aFso)
{
    m_validityCounter = getValidityCounter();
    m_timeStamp = getTimeStamp();
}

bool ValidityCounter::valid(uint64_t dongleTimeStamp, uint16_t dongleValidityCounter) const
{
    bool res = true;

    if (dongleTimeStamp < m_timeStamp)
    {
        MLOGW(LogFuncId::DAUTH, TimestampCheckFailed, dongleTimeStamp, m_timeStamp);
        res = false;
    }

    if (res && dongleTimeStamp == m_timeStamp && m_validityCounter >= dongleValidityCounter)
    {
        MLOGW(LogFuncId::DAUTH, ValidityCounterExpired, m_validityCounter, dongleValidityCounter);
        res = false;
    }

    return res;
}

bool ValidityCounter::update(uint64_t dongleTimeStamp)
{
    bool res = true;

    if (dongleTimeStamp > m_timeStamp)
    {
        m_timeStamp = dongleTimeStamp;
        res = setTimeStamp(m_timeStamp);
        m_validityCounter = 1;
        res = res && setValidityCounter(m_validityCounter);
    }
    else if (dongleTimeStamp == m_timeStamp)
    {
        m_validityCounter += 1;
        res = setValidityCounter(m_validityCounter);
    }
    else
    {
        MLOGE(LogFuncId::DAUTH, UpdateInvalidTimestamp);
        res = false;
    }

    return res;
}

uint64_t ValidityCounter::getTimeStamp() const
{
    FileData tsData;
    uint64_t res;

    IOErrorCode ret = m_fso->getFileContent(TS_PATH, tsData);
    if (IOErrorCode::OK == ret)
    {
        std::istringstream convertor(std::string(tsData.begin(), tsData.end()));
        convertor >> res;

        if (convertor.fail())
        {
            res = 0;
            MLOGW(LogFuncId::DAUTH, TimeStampLoadFail, static_cast<int>(ret));
        }
    }
    else
    {
        res = 0;
    }

    MLOGD(LogFuncId::DAUTH, TimeStampLoaded, res);
    return res;
}

bool ValidityCounter::setTimeStamp(uint64_t inTS) const
{
    std::stringstream ss;
    std::string data;
    bool res = false;

    ss << inTS;
    ss >> data;
    IOErrorCode ret = m_fso->putFileContent(TS_PATH,
                                            std::vector<uint8_t>(data.begin(), data.end()));
    if (IOErrorCode::OK == ret)
    {
        res = true;
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, TimeStampStoreFail, static_cast<int>(ret));
    }

    return res;
}

uint16_t ValidityCounter::getValidityCounter() const
{
    FileData data;
    uint16_t res;

    IOErrorCode fsoStatus = m_fso->getFileContent(VC_PATH, data);
    if (fsoStatus == IOErrorCode::OK)
    {
        std::istringstream convertor(std::string(data.begin(), data.end()));
        convertor >> res;

        if (convertor.fail())
        {
            res = 0;
            MLOGW(LogFuncId::DAUTH, ValidityCounterConvertionFail);
        }
    }
    else
    {
        res = 0;
        MLOGW(LogFuncId::DAUTH, ValidityCounterLoadFail, static_cast<int>(fsoStatus));
    }

    MLOGD(LogFuncId::DAUTH, ValidityCounterLoaded, res);
    return res;
}

bool ValidityCounter::setValidityCounter(uint16_t vc) const
{
    std::stringstream ss;
    std::string data;
    bool res = true;

    ss << vc;
    ss >> data;
    IOErrorCode fsoStatus = m_fso->putFileContent(VC_PATH,
                                                  std::vector<uint8_t>(data.begin(), data.end()));
    if (fsoStatus == IOErrorCode::OK)
    {
        MLOGD(LogFuncId::DAUTH, ValidityCounterStoreSuccess, vc);
    }
    else
    {
        res = false;
        MLOGW(LogFuncId::DAUTH, ValidityCounterStoreFail, static_cast<int>(res));
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
