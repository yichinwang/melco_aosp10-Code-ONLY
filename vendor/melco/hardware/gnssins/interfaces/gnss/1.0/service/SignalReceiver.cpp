// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "vendor.mitsubishielectric.ahu.hardware.gnss@1.0-service"

#include "SignalReceiver.h"

#if defined(__linux__)
#include <sys/prctl.h>
#endif

#include <errno.h>
#include <stdlib.h>
#include <string.h>

#include <log/log.h>

struct SignalReceiverEnv
{
    sigset_t sigmask;
};

static void signalReceiverEnvCleanup(SignalReceiverEnv* env);
static void* signalReceiverProc(SignalReceiverEnv* env);
static void androidSetThreadName(const char* name);

SignalReceiver::SignalReceiver() :
    mIsRunning(false)
{
    sigemptyset(&mSigmask);
    pthread_sigmask(SIG_SETMASK, nullptr, &mSigmaskOld);
}

SignalReceiver::~SignalReceiver()
{
    tearDown();
}

int
SignalReceiver::setUp()
{
    if (mIsRunning) {
        return 0;
    }

    int ret = 0;

    sigemptyset(&mSigmask);
    sigaddset(&mSigmask, SIGTERM);
    sigaddset(&mSigmask, SIGUSR1);

    ret = pthread_sigmask(SIG_BLOCK, &mSigmask, &mSigmaskOld);
    if (ret != 0) {
        ALOGE("%s] pthread_sigmask: Error(%d)", __func__, ret);
        sigemptyset(&mSigmask);
        return ret;
    }

    return 0;
}

int
SignalReceiver::start()
{
    if (mIsRunning) {
        return 0;
    }

    int ret = 0;

    ret = sigismember(&mSigmask, SIGUSR1);
    if (ret != 1) {
        ALOGE("%s] setUp() should be executed before start()", __func__);
        return -EINVAL;
    }

    SignalReceiverEnv* env = new SignalReceiverEnv{};
    if (env == nullptr) {
        ALOGE("%s] new SignalReceiverEnv{} returns nullptr", __func__);
        return -ENOMEM;
    }

    memcpy(&(env->sigmask), &mSigmask, sizeof(sigset_t));

    ret = pthread_create(
        &mReceiverThread, nullptr,
        reinterpret_cast<void* (*)(void*)>(signalReceiverProc), env);
    if (ret != 0) {
        ALOGE("%s] pthread_create: Error(%d)", __func__, ret);
        delete env;
        return ret;
    }

    mIsRunning = true;

    return 0;
}

int
SignalReceiver::tearDown()
{
    int ret = 0;

    if (mIsRunning) {
        ret = pthread_kill(mReceiverThread, SIGUSR1);
        if (ret != 0) {
            ALOGW("%s] pthread_kill: Error(%d)", __func__, ret);
        }

        ret = pthread_join(mReceiverThread, nullptr);
        if (ret != 0) {
            ALOGW("%s] pthread_join: Error(%d)", __func__, ret);
        }

        mIsRunning = false;
    }

    if (sigismember(&mSigmask, SIGUSR1) == 1) {
        ret = pthread_sigmask(SIG_SETMASK, &mSigmaskOld, nullptr);
        if (ret != 0) {
            ALOGW("%s] pthread_sigmask: Error(%d)", __func__, ret);
        }

        sigemptyset(&mSigmask);
    }

    return ret;
}

static void
signalReceiverEnvCleanup(SignalReceiverEnv* env)
{
    delete env;
}

static void*
signalReceiverProc(SignalReceiverEnv* env)
{
    pthread_cleanup_push(
        reinterpret_cast<void (*)(void*)>(signalReceiverEnvCleanup), env);

    androidSetThreadName("SignalReceiver");

    if (env == nullptr) {
        ALOGE("%s] SignalReceiverEnv* env=%p", __func__, env);
        pthread_exit(nullptr);
    }

    int ret = 0;
    sigset_t* sigmask = &(env->sigmask);
    siginfo_t siginfo = {};

    ret = pthread_sigmask(SIG_BLOCK, sigmask, nullptr);
    if (ret != 0) {
        ALOGE("%s] pthread_sigmask: Error(%d)", __func__, ret);
        pthread_exit(nullptr);
    }

    while (true) {
        siginfo = {};
        ret = sigwaitinfo(sigmask, &siginfo);
        if (ret < 0) {
            if (errno != EINTR) {
                ALOGE("%s] sigwaitinfo: Error(%d)", __func__, ret);
                goto BAIL_;
            }
            continue;
        }

        ALOGI("%s] siginfo.si_signo=%d", __func__, siginfo.si_signo);

        switch(siginfo.si_signo) {
        case SIGTERM:
            // __cxa_finalize() should terminate global objects gracefully.
            ALOGI("%s] SIGTERM exit(EXIT_SUCCESS)", __func__);
            exit(EXIT_SUCCESS);
        case SIGUSR1:
            goto BAIL_;
        default:
            break;
        }
    }

BAIL_:
    pthread_exit(nullptr);
    pthread_cleanup_pop(0);

    return nullptr;
}

/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// shamelessly ripped from libutils

static void
androidSetThreadName(const char* name)
{
#if defined(__linux__)
    // Mac OS doesn't have this, and we build libutil for the host too
    int hasAt = 0;
    int hasDot = 0;
    const char *s = name;
    while (*s) {
        if (*s == '.') hasDot = 1;
        else if (*s == '@') hasAt = 1;
        s++;
    }
    int len = s - name;
    if (len < 15 || hasAt || !hasDot) {
        s = name;
    } else {
        s = name + len - 15;
    }
    prctl(PR_SET_NAME, (unsigned long) s, 0, 0, 0);
#endif
}
