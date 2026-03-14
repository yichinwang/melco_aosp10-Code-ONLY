/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "capturescreen"

#include <cstring>
#include <csignal>

#include <iostream>
#include <map>

#include <unistd.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <grp.h>

#include <log/log.h>


#include "logdogcommand.h"
#include "commandinternal.h"

#define LDCS_DCMD LDC_GETSCREENCAPTURE_DCMD
#define LDCS_PIDS LDC_GETSCREENCAPTURE_DATA_PATH

#define LDCS_SNAPSHOT_FILENAME_MAX_LEN 256
#define LDCS_COMMAND_LEN 512

#define LDCS_GETSCREENCAPTURE_ADB_PATH "/data/local/tmp/logdog"
#define LDCS_ERROR_MSG_PREFIX "capturescreen:"
static const char *pipepath = NULL;
/**
 * move file
 * @param tp token ptr
 */
static void moveFile(char *tp)
{
    if (tp != NULL)
    {
        std::string srcPath = std::string(LDC_GETSCREENCAPTURE_TMP_PATH)  + "/" + tp;
        std::string dstPath = std::string(LDCS_GETSCREENCAPTURE_ADB_PATH) + "/" + tp;

        std::string cpCommand = "/system/bin/cp -f " + srcPath + " " + dstPath;
        system(cpCommand.c_str());

        std::string rmCommand = "/system/bin/rm -f " + srcPath;
        system(rmCommand.c_str());

        LDC_INFO_LOG("cp [%s]->[%s]", srcPath.c_str(), dstPath.c_str());
        LDC_INFO_LOG("rm [%s]", srcPath.c_str());
    }
}

/**
 * read filename
 * @param fp read fifo
 * @return 0:ok -1:error
 */
static int readFilename(FILE *fp)
{
    int ret = -1;
    if (!fp)
    {
        return ret;
    }
    char buf[LDCS_SNAPSHOT_FILENAME_MAX_LEN];
    char printbuf[LDCS_SNAPSHOT_FILENAME_MAX_LEN];
    memset(buf, 0, sizeof(buf));
    fread(buf, sizeof(buf), 1, fp);
    if (feof(fp) != 0)
    {
        buf[LDCS_SNAPSHOT_FILENAME_MAX_LEN - 1] = '\0';
        (void)strncpy(printbuf, buf, LDCS_SNAPSHOT_FILENAME_MAX_LEN - 1);
        const char prefix[] = LDCS_ERROR_MSG_PREFIX;
        int retcmp = strncmp(buf, prefix, strlen(prefix));
        if (retcmp != 0)
        {
            char *tp = strtok(buf, "\n");
            moveFile(tp);

            while (tp != NULL)
            {
                tp = strtok(NULL, "\n");
                moveFile(tp);
            }

            ret = 0;
        }

        printf("%s\n", printbuf);
    }

    fflush(stdout);

    return ret;
}

/**
 * unlink pipepath if created
 */
static void unlinklog()
{
    if (pipepath)
    {
        LDC_DEBUG_LOG("%s deleted %s", __FUNCTION__, pipepath);
        unlink(pipepath); // signal safe func
        pipepath = NULL;
    }
}

static int sigdebug;

/**
 * signal handler
 * @param signal signal
 */
void signal_handler(int signal)
{
    if (std::signal(signal, SIG_DFL) == SIG_ERR)
    {
        /* error */
    }
    unlinklog(); // for Ctrl-C or SIG
    sigdebug = signal;
}

/**
 * read filename and print
 * @param pid pid
 * @return 0:ok -1:error
 */
static int readFilenamePrint(pid_t pid)
{
    int ret = 0;
    // send command fifo to logdogd
    FILE *wfp = fopen(LDCS_DCMD, "wb");
    if (wfp)
    {
        int retComand = fprintf(wfp, "%u\n", pid);
        if (retComand >= 0)
        {
            fflush(wfp);
        }
        fclose(wfp);

        // open & read log fifo
        FILE *fp = fopen(pipepath, "rb");
        if (fp)
        {
            ret = readFilename(fp);
            fclose(fp);
        }
        else
        {
            LDC_DEBUG_LOG("fp == NULL");
            if (pipepath)
            {
                LDC_ERROR_LOG("pipepath:%s", pipepath);
                unlinklog();
                ret = -1;
            }
        }
    }
    else
    {
        LDC_ERROR_LOG("open error " LDCS_DCMD);
        ret = -1;
    }

    return ret;
}

/**
 * send command
 * @param cmdid cmd id
 * @return 0:ok -1: param error -2 send error
 */
static int sendCommand(pid_t pid)
{
    int ret = 0;
    // prepare read fifo
    const char dsrv[] = LDCS_PIDS "/%u";
    char pipebuf[sizeof(dsrv) + 21];
    snprintf(pipebuf, sizeof(pipebuf), dsrv, pid);
    LDC_INFO_LOG("%s %s", __FUNCTION__, pipebuf);

    // set signal action
    const int sigs[] = { SIGINT, SIGABRT, SIGFPE, SIGILL, SIGSEGV, SIGTERM, SIGHUP, };
    int sigNum = static_cast<int>(sizeof(sigs) / sizeof(sigs[0]));
    for (int i = 0; i < sigNum; i++)
    {
        if (std::signal(sigs[i], signal_handler) == SIG_ERR)
        {
            LDC_WARN_LOG("cannot set signal %d\n", i);
        }
    }

    int err = mkfifo(pipebuf, 00420);
    if (err != 0)
    {
        LDC_ERROR_LOG("mkfifo error %d %s", ret, pipebuf);
        ret = err;
    }
    else
    {
        pipepath = pipebuf;

        chmod(pipebuf, 0420);
        ret = readFilenamePrint(pid);

        if (sigdebug != 0)
        {
            LDC_INFO_LOG("caught signal %d", sigdebug);
        }

        unlinklog(); // for -d or error
    }

    return ret;
}

/**
 * main
 * @param argv argv
 * @return 0:ok -1:error
 */
int main(int /*argc*/, char *argv[])
{
    LDC_INFO_LOG("start");

    mkdir(LDCS_GETSCREENCAPTURE_ADB_PATH, S_IRWXU);

    int ret = sendCommand(getpid());

    LDC_INFO_LOG("finished %d", ret);
    return ret;
}

