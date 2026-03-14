/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuthDataFilesMgr.h"
#include <regex>
#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

namespace {
    static const std::string CFG_EXTENSION = "json";
    static const std::string CRT_EXTENSION = "der";
    static const std::string SIG_EXTENSION = "sig";
    static const std::string CRT_FILENAME  = "SAMcert.pem";
    const uint32_t ADATA_FILES_AMOUNT = 3;
}

/*
 * Regex for correct configuration file format:
 *    (Debugging|Logging) - Debugging or Logging
 *    [1|2]       - 1 or 2
 *    \\.         - mandatory dot
 */
#define RGX_CFG_FILE "_SAM_(Debugging|Logging)L[1|2]\\.json"

bool getSignatureFileName(const std::string& manifestFileName, std::string& signatureFileName)
{
    bool res = false;
    size_t extPos = manifestFileName.find(CFG_EXTENSION);
    if (extPos != std::string::npos)
    {
        signatureFileName = manifestFileName;
        signatureFileName.replace(extPos, CFG_EXTENSION.length(), SIG_EXTENSION);
        res = true;
    }
    else
    {
        MLOGE(LogFuncId::DAUTH, SigFilenameConstructFailed, manifestFileName.c_str());
    }
    return res;
}

AuthDataFilesMgr::AuthDataFilesMgr(std::shared_ptr<IFileSystemOperations> aFso)
    : mFso(aFso)
{
}

std::vector<std::string>
AuthDataFilesMgr::getRelevantFiles(const std::vector<std::string>& files,
                                   const std::string& uniqueID) const
{
    std::vector<std::string> relevantFiles;

    if (uniqueID.length())
    {
        std::regex regex(uniqueID + RGX_CFG_FILE);

        for (const std::string fname : files)
        {
            if (std::regex_match(fname, regex) == true)
            {
                relevantFiles.push_back(fname);
                MLOGD(LogFuncId::DAUTH, FilesMgrFileFound, fname.c_str());
            }
            else
            {
                MLOGD(LogFuncId::DAUTH, FilesMgrFileFoundNotRelevant, fname.c_str());
            }
        }
    }

    return relevantFiles;
}

bool AuthDataFilesMgr::getAuthDataFiles(const std::string& uniqueID,
                                        const std::string &path,
                                        std::vector<std::string>& out) const
{
    bool res = false;

    std::vector<std::string> allFiles;
    if (mFso->getFilesFromPath(path, allFiles) == IOErrorCode::OK
        && allFiles.size() >= ADATA_FILES_AMOUNT)
    {
        auto relevantFiles = getRelevantFiles(allFiles, uniqueID);
        if (relevantFiles.size() >= 1)
        {
            out.resize(3);
            out[0] = relevantFiles[0];
            out[1] = CRT_FILENAME;
            MLOGD(LogFuncId::DAUTH, FilesMgrSelectedFile,
                    padLogParameter(CFG_EXTENSION.c_str(), FILE_EXT_LEN), out[0].c_str());
            MLOGD(LogFuncId::DAUTH, FilesMgrSelectedFile,
                    padLogParameter(CRT_EXTENSION.c_str(), FILE_EXT_LEN), out[1].c_str());
            if (getSignatureFileName(out[0], out[2]))
            {
                MLOGD(LogFuncId::DAUTH, FilesMgrSelectedFile,
                        padLogParameter(SIG_EXTENSION.c_str(), FILE_EXT_LEN), out[2].c_str());
                res = true;
            }
        }
        else
        {
            MLOGW(LogFuncId::DAUTH, FilesMgrNoFilesCorrectId, uniqueID.c_str());
        }
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
