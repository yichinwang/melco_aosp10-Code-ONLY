/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <algorithm>
#include <list>
#include <stdio.h>
#include <string>

namespace sandbox {
std::list<FILE*> popenList;
}

extern "C" FILE* __real_popen(const char* command, const char* type);

extern "C" FILE* __wrap_popen(const char* command, const char* type)
{
    if (command && type) {
        std::string cmd(command);
        if (cmd.find("/vendor/bin/dmesg") == 0) {
            static char dmesg[] = "\n";
            return fmemopen(dmesg, sizeof(dmesg), type);
        }
        else if (cmd.find("/vendor/bin/top") == 0) {
            static char top[] = "\n";
            return fmemopen(top, sizeof(top), type);
        }
        else if (cmd.find("/vendor/bin/ps") == 0) {
            static char ps[] = "\n";
            return fmemopen(ps, sizeof(ps), type);
        }
        else if (cmd.find("/vendor/bin/rm") == 0) {
            static char rm[] = "\n";
            return fmemopen(rm, sizeof(rm), type);
        }
        else if (cmd.find("/vendor/bin/mkdir") == 0) {
            static char mkdir[] = "\n";
            return fmemopen(mkdir, sizeof(mkdir), type);
        }
        else if (cmd.find("/vendor/bin/gzip") == 0) {
            static char gzip[] = "\n";
            return fmemopen(gzip, sizeof(gzip), type);
        }
        else if (cmd.find("/vendor/bin/tar") == 0) {
            static char tar[] = "\n";
            return fmemopen(tar, sizeof(tar), type);
        }
        else if (cmd.find("/vendor/bin/cp") == 0) {
            static char cp[] = "\n";
            return fmemopen(cp, sizeof(cp), type);
        }
        else if (cmd.find("/vendor/bin/mv") == 0) {
            static char mv[] = "\n";
            return fmemopen(mv, sizeof(mv), type);
        }
        else if (cmd.find("/vendor/bin/mkdir") == 0) {
            static char mkdir[] = "\n";
            return fmemopen(mkdir, sizeof(mkdir), type);
        }
        else if (cmd.find("logcat") == 0) {
            static char logcat[] = "\n";
            return fmemopen(logcat, sizeof(logcat), type);
        }
        else {
            //            printf("__wrap_popen(\"%s\", \"%s\")\n", command, type);
        }
    }
    return __real_popen(command, type);
}

extern "C" int __real_pclose(FILE* stream);

extern "C" int __wrap_pclose(FILE* stream)
{
    if (stream) {
        auto it = std::find(sandbox::popenList.begin(), sandbox::popenList.end(), stream);
        if (it != sandbox::popenList.end()) {
            sandbox::popenList.erase(it);
            return fclose(stream);
        }
    }
    return __real_pclose(stream);
}
