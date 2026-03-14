/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <flags.h>

int Flags::fdStorage = 0;
int Flags::epollFdStorage = 0;
int Flags::watchFd = 0;
bool Flags::shouldWakeUp = false;
