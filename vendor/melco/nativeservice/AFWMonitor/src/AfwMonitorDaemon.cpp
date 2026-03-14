/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "afwmonitord"

#include <pthread.h>
#include <signal.h>
#include <sysexits.h>
#include <unistd.h>

#include "logdogd.h"
#include "AfwMonitorLogger.h"

using mitsubishielectric::ahu::afwmonitor::AfwMonitorLogger;

void startAfwMonitorLogger(void)
{
    AfwMonitorLogger* eventlogger = AfwMonitorLogger::getInstance();
    if (eventlogger != nullptr) {
        eventlogger->exec();
    }
}

int main() {
    int handle1;
    pthread_t id;
    handle1 = pthread_create(&id, NULL, (void *(*)(void*))startAfwMonitorLogger, NULL);
    pthread_join(id, NULL);
    return 0;
}
