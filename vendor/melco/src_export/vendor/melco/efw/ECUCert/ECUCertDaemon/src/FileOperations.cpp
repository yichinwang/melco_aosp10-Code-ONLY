/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileOperations.h"

#include <dirent.h>
#include <fcntl.h>
#include <unistd.h>
#include <cerrno>
#include "ECUCertLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

bool FileOperations::removeFile(const std::string& input)
{
    bool res = true;
    if (input.empty())
    {
        MLOGD(ecucert_daemon, EmptyFileName);
        res = false;
    }

    if (res)
    {
        MLOGD(ecucert_daemon, FileName, input.c_str());
        if(std::remove(input.c_str()) != 0)
        {
            MLOGD(ecucert_daemon, RmError, strerror(errno));
            res = false;
        }
    }
    return res;
}

bool FileOperations::copyFile(const std::string& input, const std::string& output)
{
    int input_fd = -1, output_fd = -1;
    ssize_t ret_in, ret_out;
    char buffer[BUF_SIZE];
    bool res = true;

    if (input.empty() || output.empty())
    {
        MLOGD(ecucert_daemon, EmptyFileName);
        res = false;
    }

    if (res)
    {
        /* Create input file descriptor */
         MLOGD(ecucert_daemon, FileName, input.c_str());
        input_fd = open(input.c_str(), O_RDONLY);
        if (input_fd == -1) {
            MLOGD(ecucert_daemon, IfError, strerror(errno));
            res = false;
        }
    }

    if (res)
    {
        MLOGD(ecucert_daemon, FileName, output.c_str());
        /* Create output file descriptor */
        output_fd = open(output.c_str(), O_WRONLY | O_CREAT | O_TRUNC, 0600);
        if (output_fd == -1) {
            MLOGD(ecucert_daemon, OfError, strerror(errno));
            res = false;
        }
    }

    if (res)
    {
        /* Copy process */
        while ((ret_in = read(input_fd, &buffer, BUF_SIZE)) > 0) {
            ret_out = write(output_fd, &buffer, (ssize_t) ret_in);
            if (ret_out != ret_in) {
                MLOGD(ecucert_daemon, RWError, strerror(errno));
                /* Write error */
                res = false;
                break;
            }
        }
    }

    if (res)
    {
        fsync(output_fd);
    }

    /* Close file descriptors */
    close (input_fd);
    close (output_fd);

    return res;
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
