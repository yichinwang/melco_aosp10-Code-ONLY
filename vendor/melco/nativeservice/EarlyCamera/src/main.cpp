/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef _TEST_

#include "Log/LogConstants.h"
#include <EarlyCamera.h>

using EarlyCamera = com::mitsubishielectric::ahu::earlycamera::EarlyCamera;

int main(int argc, char** argv)
{
    com::mitsubishielectric::ahu::earlycamera::EarlyLogI("EarlyCamera:: main startup");

    com::mitsubishielectric::ahu::earlycamera::EarlyLogI("EarlyCamera:: [%d] arguments:", argc);

    for (int i = 0; i < argc; ++i) {
        com::mitsubishielectric::ahu::earlycamera::EarlyLogI("EarlyCamera:: [%d] [%s]:", i,
                                                             argv[i]);
    }
    std::string commandLine;

    if (argc > 1)
        commandLine = argv[1];

    EarlyCamera earlyCamera;

    if (earlyCamera.init(commandLine)) {
        earlyCamera.start();
        earlyCamera.deinit();
        earlyCamera.stop();
    }

    com::mitsubishielectric::ahu::earlycamera::EarlyLogI("EarlyCamera:: main finishing");
    return 0;
}

#endif
