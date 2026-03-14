/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "BootDaemonLog.h"

namespace bootd = com::mitsubishielectric::ahu::bootdaemon::impl;

int main(int argc, char** argv)
{
    ::testing::InitGoogleTest(&argc, argv);
    bootd::InitializeLogMessages();
    auto res = RUN_ALL_TESTS();
    bootd::TerminateLogMessages();

    return res;
}
