/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <log/log.h>
#include <unistd.h>

#include "LogEncryptDaemon.h"
#include "LogEncryption.h"

#define INPUTNAME  "/data/vendor/logenc/input"
#define OUTNAME    "/data/vendor/logenc/out"
#define OUTKEYNAME "/data/vendor/logenc/decrypt_key"

using namespace com::mitsubishielectric::ahu::logenc;

void LogEncryptDaemon::start() {
    ALOGD(__PRETTY_FUNCTION__);

    while (access(INPUTNAME, R_OK) == -1) {
        ALOGD("Waiting for input file at " INPUTNAME "...");
        sleep(5);
    }
    ALOGD("Found input file, encrypting...");

    if (LogEncryption().encryptLogFile(INPUTNAME, OUTNAME, OUTKEYNAME) == EncryptError::OK) {
        ALOGD("Encryption successful!");
    } else {
        ALOGD("Failed to encrypt the file!");
    }
}

void LogEncryptDaemon::stop() {
    ALOGD(__PRETTY_FUNCTION__);
}
