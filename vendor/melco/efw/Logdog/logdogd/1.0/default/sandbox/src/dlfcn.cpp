/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <algorithm>
#include <dlfcn.h>
#include <functional>
#include <list>
#include <map>
#include <stdio.h>
#include <string>

namespace sandbox {

bool sam_exportLogBackupExecute(std::string src, std::string dst, bool isCopy)
{
    printf("sam_exportLogBackupExecute(\"%s\", \"%s\", %s)\n", src.c_str(), dst.c_str(), isCopy ? "Copy" : "Move");
    return true;
}

struct DL {
    DL(std::string _soName)
        : soName(std::move(_soName))
    {
    }

    std::string soName;
    std::map<std::string, void*> soSyms;
};

std::list<DL> dlList = []() -> std::list<DL> {
    std::list<DL> result;
    {
        DL sam("/vendor/lib64/liblogdogxpt.so");
        sam.soSyms["exportLogBackupExecute"] = (void*)&sam_exportLogBackupExecute;
        result.push_back(sam);
    }
    return result;
}
                                   .
                                   operator()();

}  // namespace sandbox

extern "C" void* __real_dlopen(const char* file, int mode);

extern "C" void* __wrap_dlopen(const char* file, int mode)
{
    if (file) {
        std::string soName(file);
        auto it =
            std::find_if(sandbox::dlList.begin(), sandbox::dlList.end(),
                         [&soName](const sandbox::DL& so) -> bool { return so.soName == soName; });
        if (it != sandbox::dlList.end()) {
            return &(*it);
        }
        else {
            printf("__wrap_dlopen(\"%s\")\n", file);
        }
    }
    return __real_dlopen(file, mode);
}

extern "C" int __real_dlclose(void* handle);

extern "C" int __wrap_dlclose(void* handle)
{
    if (handle) {
        auto it = std::find_if(sandbox::dlList.begin(), sandbox::dlList.end(),
                               [&handle](const sandbox::DL& so) -> bool { return &so == handle; });
        if (it != sandbox::dlList.end()) {
            sandbox::dlList.erase(it);
            return 0;
        }
    }
    return __real_dlclose(handle);
}

extern "C" void* __real_dlsym(void* handle, const char* name);

extern "C" void* __wrap_dlsym(void* handle, const char* name)
{
    if (handle && name) {
        auto it = std::find_if(sandbox::dlList.begin(), sandbox::dlList.end(),
                               [&handle](const sandbox::DL& so) -> bool { return &so == handle; });
        if (it != sandbox::dlList.end()) {
            auto s = it->soSyms.find(name);
            if (s != it->soSyms.end()) {
                return s->second;
            }
            return nullptr;
        }
    }
    return __real_dlsym(handle, name);
}
