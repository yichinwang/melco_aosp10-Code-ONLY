/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSystemOperations.h"
#include <string>
#include <fstream>
#include <dirent.h>
#include <sys/stat.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

IOErrorCode
FileSystemOperations::getFileContent(const std::string& fname, std::string& data)
{
    IOErrorCode res = access(fname, F_OK | R_OK);

    if (res == IOErrorCode::OK)
    {
        std::fstream file(fname.c_str(), std::fstream::in);
        if (file.is_open())
        {
            std::getline(file, data);
        }
        else
        {
            res = IOErrorCode::READ_ERROR;
            MLOGW(LogFuncId::DAUTH, ErrorReadingContentOf, fname);
        }
    }

    return res;
}

IOErrorCode
FileSystemOperations::access(const std::string& fname, int mode, bool is_file) const
{
    IOErrorCode res = IOErrorCode::NO_ACCESS;

    struct stat sb;

    if (stat(fname.c_str(), &sb) != -1)
    {
        if (is_file && ((sb.st_mode & S_IFMT) == S_IFDIR))
        {
            res = IOErrorCode::NOT_A_FILE;
        }
        else
        {
            if (::access(fname.c_str(), mode) == 0)
            {
                res = IOErrorCode::OK;
            }
            else
            {
                MLOGW(LogFuncId::DAUTH, CannotAccessToFile, fname);
            }

        }
    }

    return res;
}

IOErrorCode
FileSystemOperations::getFileContent(const std::string& fname, FileData& inData)
{
    IOErrorCode res = access(fname, F_OK | R_OK);

    if (res == IOErrorCode::OK)
    {
        std::fstream file(fname.c_str(), std::fstream::in);

        if (file.is_open())
        {
            file.seekg(0, file.end);
            int32_t flen = file.tellg();
            file.seekg(0, file.beg);

            if (flen > 0 && flen < MAX_FILE_LEN)
            {
                inData.resize(flen);
                file.read(reinterpret_cast<char *>(inData.data()), flen);
                if (flen == file.gcount())
                {
                    res = IOErrorCode::OK;
                }
                else
                {
                    res = IOErrorCode::READ_ERROR;
                    MLOGW(LogFuncId::DAUTH, ErrorReadingContentOf, fname);
                }
            }
            else
            {
                res = IOErrorCode::FILE_TOO_BIG;
                MLOGW(LogFuncId::DAUTH, FileReadIsToBig, fname, MAX_FILE_LEN);
            }
            file.close();
        }
        else
        {
            res = IOErrorCode::OPEN_FAILED;
            MLOGW(LogFuncId::DAUTH, FileOpenFailed, fname);
        }
    }

    return res;
}

IOErrorCode
FileSystemOperations::putFileContent(const std::string& fname, const FileData& outData)
{
    IOErrorCode res = IOErrorCode::OPEN_FAILED;

    std::fstream file(fname.c_str(), std::fstream::out | std::fstream::trunc);

    if (file.is_open())
    {
        uint32_t tellp = file.write(reinterpret_cast<const char*>(outData.data()), outData.size()).tellp();
        if (tellp == outData.size())
        {
            sync();
            res = IOErrorCode::OK;
        }
        else
        {
            res = IOErrorCode::WRITE_ERROR;
            MLOGW(LogFuncId::DAUTH, BytesWrittenNotEqualToSize);
        }

        file.close();
    }
    else
    {
        MLOGW(LogFuncId::DAUTH, FileOpenFailed, fname);
    }

    return res;
}

IOErrorCode
FileSystemOperations::unlink(const std::string& fname)
{
    IOErrorCode res = access(fname, F_OK | W_OK);

    if (res == IOErrorCode::OK)
    {
        if (::unlink(fname.c_str()) == 0)
        {
            sync();
        }
        else
        {
            res = IOErrorCode::NO_ACCESS;
        }
    }

    return res;
}

IOErrorCode
FileSystemOperations::getFilesFromPath(const std::string& path, std::vector<std::string>& outFiles) const
{
    IOErrorCode res = access(path, R_OK, false);

    DIR *dir;
    struct dirent *entry;
    if ((res == IOErrorCode::OK) && ((dir = opendir(path.c_str())) != NULL))
    {
        while ((entry = readdir(dir)) != NULL)
        {
            outFiles.push_back(entry->d_name);
        }
        res = IOErrorCode::OK;
        closedir(dir);
    }
    else
    {
        res = IOErrorCode::OPEN_FAILED;
        MLOGW(LogFuncId::DAUTH, DirectoryOpenFailed, path.c_str());
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
