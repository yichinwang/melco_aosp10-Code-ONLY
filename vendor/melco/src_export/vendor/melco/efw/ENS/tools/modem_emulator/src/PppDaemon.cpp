/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <errno.h>
#include <iostream>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/wait.h>
#include <system_error>
#include <unistd.h>

#include "PppDaemon.h"

const std::string PppDaemon::PppDaemonPath = "/usr/sbin/pppd";

PppDaemon::PppDaemon(std::string ttyDevice)
    : mPid(-1)
    , mTtyDevice(ttyDevice)
{
}

PppDaemon::~PppDaemon() {}

void PppDaemon::startDaemon(const AtCommandsState& state)
{
    if (mPid != -1 && isRunning() == true) {
        std::cout << "PPP daemon is already running... " << std::endl;
        return;
    }
    std::cout << "Start PPP daemon, tty: " << mTtyDevice.c_str() << std::endl;

    // Params below should be taken from AtCommandsState, but there is nothing which can be used so
    // far
    // const char* const argv[] = {
    //    PppDaemonPath.c_str(),     "auth", "debug", "nodetach", "persist", "maxfail", "0",
    //    "192.168.1.1:192.168.1.2",
    //    mTtyDevice.c_str(),        NULL};

    const char* const argv[] = {PppDaemonPath.c_str(), "file", "/etc/ppp/options",
                                mTtyDevice.c_str(), NULL};

    mPid = fork();
    if (mPid == 0) {
        if (-1 == execv(argv[0], (char* const*)argv)) {
            throw std::system_error(errno, std::generic_category(), "execv PPP daemon failed");
        }
    }
    else if (mPid > 0) {
        std::cout << "PPP daemon PID = " << mPid << std::endl;
    }
    else {
        throw std::system_error(errno, std::generic_category(), "Fork failed");
    }
}

void PppDaemon::killDaemon()
{
    int status;
    pid_t pid;

    std::cout << "Kill PPP daemon" << std::endl;
    if (mPid > 0 && isRunning()) {
        kill(mPid, SIGINT);
        pid = waitpid(mPid, &status, 0);
        if (pid == -1) {
            throw std::system_error(errno, std::generic_category(), "waitpid failed");
        }
        else {
            std::cout << "Terminated PPP daemon PID: " << pid << std::endl;

            if (WIFEXITED(status)) {
                std::cout << "Normal termination of PPP daemon with exit status: "
                          << WEXITSTATUS(status) << std::endl;
            }

            if (WIFSIGNALED(status)) {
                std::cout << "PPP daemon is killed by signal: " << WTERMSIG(status)
                          << (WCOREDUMP(status) ? " (dumped core)" : "") << std::endl;
            }
            mPid = -1;
        }
    }
    else {
        std::cout << "PPP daemon is not running. Do nothing." << std::endl;
    }
}

bool PppDaemon::isRunning()
{
    if (mPid != -1) {
        int status;
        pid_t pid;
        kill(mPid, 0);
        pid = waitpid(mPid, &status, WNOHANG);
        if (pid == -1) {
            std::cout << "waitpid failed!" << std::endl;
        }
        else if (pid == 0) {
            // PPP daemon is not dead yet. Just ignore to avoid annoying logging.
        }
        else {
            std::cout << "Terminated PPP daemon PID: " << pid << std::endl;
            mPid = -1;
        }
    }
    return mPid != -1;
}
