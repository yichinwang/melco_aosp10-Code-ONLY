/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "FileCopyThread.h"
#include "logdogd.h"

#include <sys/file.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

FileCopyThread::FileCopyThread(std::string srcFolderPath, std::string dstFolderPath, int msec)
 : TimeoutThreadBase("filecopy", msec),
   m_srcFolderPath(srcFolderPath),
   m_dstFolderPath(dstFolderPath)
{
}

void FileCopyThread::threadProc()
{
    execFileCopy();
}

void FileCopyThread::execFileCopy()
{
    
    std::vector<std::string> fileList;
    CommandUtil::getFileList(m_srcFolderPath, fileList);

    LDD_DEBUG_LOG("[%s] execFileCopy size[%d].", __FUNCTION__, (int)fileList.size());

    int count = 0;
    for (auto fname : fileList)
    {
        if (isAbort())
        {
            
            LDD_INFO_LOG("[%s] abort.", __FUNCTION__);
            break;
        }

        count++;
        std::string srcFilePath = m_srcFolderPath + "/" + fname;
        std::string dstFilePath = m_dstFolderPath + "/" + fname;
        LDD_DEBUG_LOG("[%s] fullname[%s].", __FUNCTION__, srcFilePath.c_str());

        
        FILE* fp = CommandUtil::openFile(srcFilePath, "rb+");
        if (fp)
        {
            
            LDD_DEBUG_LOG("[%s] count[%d] openFile lock before(fd=%d) fileName[%s].", __FUNCTION__, count, fileno(fp), srcFilePath.c_str());
            flock(fileno(fp),LOCK_EX);
            LDD_DEBUG_LOG("[%s] count[%d] openFile lock after (fd=%d) fileName[%s].", __FUNCTION__, count, fileno(fp), srcFilePath.c_str());

            



            
            CommandUtil::copyFile(srcFilePath, dstFilePath);
            LDD_DEBUG_LOG("[%s] count[%d] Copy File[%s -> %s].", __FUNCTION__, count, srcFilePath.c_str(), dstFilePath.c_str());

            
            flock(fileno(fp),LOCK_UN);
            LDD_DEBUG_LOG("[%s] count[%d] openFile unlock(fd=%d) fileName[%s].", __FUNCTION__, count, fileno(fp), srcFilePath.c_str());

            
            CommandUtil::closeFile(fp);
        }
    }
}

}
}
}
