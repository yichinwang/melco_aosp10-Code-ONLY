/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cerrno>

#include <string>

#include "ConfigReaderImpl.h"
#include "MelcoCertProviderLog.h"

using namespace com::mitsubishielectric::ahu::common;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

ConfigReaderImpl::ConfigReaderImpl(std::unique_ptr<IFileOperation> fileOperationWrapper):
    mFileOperationWrapper(std::move(fileOperationWrapper))
{
}


bool ConfigReaderImpl::init(const std::string& cfgFileName)
{
    bool res = true;

    if (!mFileOperationWrapper->open(cfgFileName))
    {
        res = false;
        MLOGE(pki_certprovider_lib, ConfigFileOpenError,
        padLogParameter(cfgFileName.c_str(), FILE_NAME_LEN), strerror(errno));
    }

    if (res)
    {
        mSubjectName = mFileOperationWrapper->readLine();
        if (mSubjectName.empty())
        {
            res = false;
            MLOGW(pki_certprovider_lib, SubjectError, strerror(errno));
        }

        mIssuerName = mFileOperationWrapper->readLine();
        if (mIssuerName.empty())
        {
            res = false;
            MLOGW(pki_certprovider_lib, IssuerError, strerror(errno));
        }
    }

    mFileOperationWrapper->close();
    return res;
}

std::string ConfigReaderImpl::getIssuerName() const
{
    MLOGD(pki_certprovider_lib, CfgIssuerName, mIssuerName.c_str());
    return mIssuerName;
}

std::string ConfigReaderImpl::getSubjectName() const
{
    MLOGD(pki_certprovider_lib, CfgSubjectName, mSubjectName.c_str());
    return mSubjectName;
}


} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com
