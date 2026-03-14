/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuthDataFactory.h"
#include "AuthDataRaw.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

AuthDataFactory::AuthDataFactory(
    std::shared_ptr<IFileSystemOperations> aFso,
    std::shared_ptr<IAuthDataFilesMgr> aDataMgr,
    std::unique_ptr<IOpenSslHelper> aOpenSslHelper,
    std::shared_ptr<IJsonParser> aJsonParser,
    std::shared_ptr<IValidityCounter> aValidityCounter,
    const std::string& aUniqueID)
    : m_fso(aFso)
    , m_authDataMgr(aDataMgr)
    , m_openSsl(std::move(aOpenSslHelper))
    , m_jsonParser(std::move(aJsonParser))
    , m_validityCounter(aValidityCounter)
    , m_uniqueID(aUniqueID)
{
}

bool
AuthDataFactory::validateAuthData(const AuthData& aData,
                                  const std::unique_ptr<AuthDataRaw>& raw) const
{
    bool res = true;

    if (m_uniqueID != aData.deviceUniqueID)
    {
        res = false;
        MLOGW(LogFuncId::DAUTH, InvalidSerialNumber);
    }

    if ((res == true) && (aData.samType == SAMType::INVALID))
    {
        res = false;
        MLOGW(LogFuncId::DAUTH, InvalidSamType);
    }

    if ((res == true) && (aData.certificateFileName != raw->crt_fname))
    {
        res = false;
        MLOGW(LogFuncId::DAUTH, CertFilenameInvalid,
              padLogParameter(raw->crt_fname.c_str(), FILE_NAME_LEN), aData.certificateFileName.c_str());
    }

    if ((res == true) && (aData.signatureFileName != raw->sig_fname))
    {
        res = false;
        MLOGW(LogFuncId::DAUTH, SigFilenameInvalid,
              padLogParameter(raw->sig_fname.c_str(), FILE_NAME_LEN), aData.signatureFileName.c_str());
    }

    return res;
}

bool AuthDataFactory::check_and_create(std::unique_ptr<AuthDataRaw>& rawData, AuthData& out)
{
    bool res = true;
    auto data_empty = [](const auto& x)
    {
        auto r = x->cfg.empty() || x->crt.empty() || x->sig.empty();
        return r;
    };

    auto ver = [&](const auto& x)
    {
        return m_openSsl->verifyFileSignature(x->cfg, x->crt, x->sig) == VerifyResult::VERIFIED;
    };

    auto par = [&](const auto& x, auto& y)
    {
        return m_jsonParser->parse(x, y) == ParsingResult::OK;
    };

    auto val = [&](const auto& x, const auto& y)
    {
        return validateAuthData(x, y) == true;
    };

    auto vc = [&](const auto& x)
    {
        return m_validityCounter->valid(x.timeStamp, x.validityCounter);
    };

    if (data_empty(rawData) || !ver(rawData) || !par(rawData->cfg, out) || !val(out, rawData) ||
        !vc(out))
    {
        res = false;
    }
    return res;
}

bool
AuthDataFactory::createAuthData_new(std::unique_ptr<AuthDataRaw> rawData, AuthData& out)
{
    bool res = false;

    if (check_and_create(rawData, out))
    {
        std::vector<std::string> oldFiles;

        if (m_authDataMgr->getAuthDataFiles(m_uniqueID, DAUTH_PATH, oldFiles))
        {
            res = m_fso->unlink_all(DAUTH_PATH + oldFiles[0],
                                    DAUTH_PATH + oldFiles[1],
                                    DAUTH_PATH + oldFiles[2]);
            if (res == true)
            {
                MLOGD(LogFuncId::DAUTH, OldAuthDataRemove);
            }
        }
        else
        {
            /* no currently dumped AuthData */
            res = true;
        }

        if ((res == true) && (out.install == true) &&
            (out.samType != SAMType::LOGGING_L1) && (out.samType != SAMType::LOGGING_L2))
        {
            res = m_fso->dumpAuthData(DAUTH_PATH + rawData->crt_fname, rawData->crt,
                                      DAUTH_PATH + rawData->sig_fname, rawData->sig,
                                      DAUTH_PATH + rawData->cfg_fname, rawData->cfg);
            if (res == true)
            {
                MLOGD(LogFuncId::DAUTH, DumpAuthData);
            }
        }
    }

    return res;
}

bool
AuthDataFactory::createAuthData_boot(std::unique_ptr<AuthDataRaw> rawData, const std::vector<std::string>& oldFiles, AuthData& out)
{
    bool verifyRes = true;

    if (!check_and_create(rawData, out))
    {
        verifyRes = false;
    }

    if (!verifyRes)
    {
        MLOGD(LogFuncId::DAUTH, ExpiredAuthDataRemove);
        m_fso->unlink_all(DAUTH_PATH + oldFiles[0],
                          DAUTH_PATH + oldFiles[1],
                          DAUTH_PATH + oldFiles[2]);
    }

    return verifyRes;
}

bool
AuthDataFactory::createAuthData(const std::string& path, std::shared_ptr<ISecNotifier> secNotifier, bool is_boot)
{
    bool res = false;
    std::vector<std::string> authDataFiles;
    AuthData aData;

    //check the given path for presence of AuthData files
    if (m_authDataMgr->getAuthDataFiles(m_uniqueID, path, authDataFiles) == true)
    {
        MLOGD(LogFuncId::DAUTH, GotAuthData,
                padLogParameter(path.c_str(), FILE_NAME_LEN),
                padLogParameter(authDataFiles[0].c_str(), FILE_NAME_LEN),
                padLogParameter(authDataFiles[1].c_str(), FILE_NAME_LEN), authDataFiles[2].c_str());
        std::unique_ptr<AuthDataRaw> rawData = createAuthDataRaw(path, authDataFiles[0], authDataFiles[1], authDataFiles[2]);

        if (is_boot) /*stored AuthData will be used*/
        {
            res = createAuthData_boot(std::move(rawData), authDataFiles, aData);
        }
        else /*new AuthData received*/
        {
            res = createAuthData_new(std::move(rawData), aData);
        }

        if (res == true)
        {
            res = m_validityCounter->update(aData.timeStamp);
            if (res == true)
            {
                secNotifier->setAuthData(std::make_unique<AuthData>(aData));
                MLOGD(LogFuncId::DAUTH, AuthDataCreated);
            }
        }
        else
        {
            MLOGW(LogFuncId::DAUTH, AuthDataNotCreated);
        }
    }
    return res;
}

FileData AuthDataFactory::readRawData(const std::string& path)
{
    FileData data;
    m_fso->getFileContent(path, data);
    return data;
}

template <typename... Ts, typename... Tp>
std::unique_ptr<AuthDataRaw> AuthDataFactory::make_AuthDataRaw(const std::tuple<Ts...>& data, const Tp&...names)
{
    auto ret = std::make_unique<AuthDataRaw>();
    auto t = std::make_tuple(names...);

    ret->cfg = std::get<0>(data);
    ret->crt = std::get<1>(data);
    ret->sig = std::get<2>(data);

    ret->cfg_fname = std::get<0>(t);
    ret->crt_fname = std::get<1>(t);
    ret->sig_fname = std::get<2>(t);

    return ret;
}

template <typename... Ts> std::unique_ptr<AuthDataRaw>
AuthDataFactory::createAuthDataRaw(const std::string& path, const Ts&...args)
{
    std::tuple args_tuple = std::make_tuple(args...);
    std::tuple tuple {readRawData(path+"/"+std::get<0>(args_tuple)),
                        readRawData(path+"/"+std::get<1>(args_tuple)),
                        readRawData(path+"/"+std::get<2>(args_tuple))};

    std::unique_ptr<AuthDataRaw> ptr = make_AuthDataRaw(tuple, args...);
    return ptr;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
