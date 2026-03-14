/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IAuthData.h"
#include "DAuthDaemonLog.h"
#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

namespace {
    std::map<SAMType, std::vector<std::string>> clients = {
        {SAMType::LOGGING_L1,   {SE_CTX_TPAPPLOGGERD}},
        {SAMType::LOGGING_L2,   {
#ifdef DAUTH_TEST
                                 SE_CTX_DAUTH_TEST,
#endif
                                 SE_CTX_LOGDOGD,
                                 SE_CTX_LOGGERSERVICE}},
        {SAMType::DEBUGGING_L1, {SE_CTX_TPAPPLOGGERD,
                                 SE_CTX_SYSTEMSETTINGSERVICE,
                                 SE_CTX_UCONNECTSERVICE,
                                 SE_CTX_SAMSERVICE,
                                 SE_CTX_ALEXAADAPTERSERVICE,}},
        {SAMType::DEBUGGING_L2, {SE_CTX_LOGDOGD,
#ifdef DAUTH_TEST
                                 SE_CTX_DAUTH_TEST_JAVA,
                                 SE_CTX_DAUTH_TEST,
#endif

                                 SE_CTX_SYSTEMSETTINGSERVICE,
                                 SE_CTX_DEALERMODEHMI,
                                 SE_CTX_LOGGERSERVICE,
                                 SE_CTX_UCONNECTSERVICE,
                                 SE_CTX_SAMSERVICE,
                                 SE_CTX_ALEXAADAPTERSERVICE}}};
}

bool AuthData::isRelevant(const std::string& name)
{
    auto actualSamType = clients.find(this->samType);
    bool res = false;

    if (actualSamType != clients.end())
    {
        auto clients = actualSamType->second;
        if (std::find(clients.begin(), clients.end(), name) != clients.end())
        {
            MLOGD(LogFuncId::DAUTH, ClientAccepted, name);
            res = true;
        }
        else
        {
            MLOGW(LogFuncId::DAUTH, ClientNotAccepted, name);
        }
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, SamTypeNotFound);
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
