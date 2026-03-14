/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdlib.h>

#include "LogEncryptDaemon.h"

int main() {
    LogEncryptDaemon logEncryptDaemon;
    logEncryptDaemon.start();
    logEncryptDaemon.stop();
    exit(0);
}
