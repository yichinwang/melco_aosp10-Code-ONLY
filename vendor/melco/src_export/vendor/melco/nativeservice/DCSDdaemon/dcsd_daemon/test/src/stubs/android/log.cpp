/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "android/log.h"
#include <iostream>
#include <stdarg.h>

int __android_log_print(int prio, char const* tag, char const* fmt, ...)
{
    va_list args;
    char buf[1024];
    va_start(args, fmt);
    vsprintf(buf, fmt, args);
    va_end(args);
    std::string str;
    str += std::to_string(prio) + ' ';
    str += tag;
    str += ' ';
    str += buf;
    std::cout << str << '\n';
    return 0;
}
