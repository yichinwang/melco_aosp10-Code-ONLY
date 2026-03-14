#include "mock_magic.h"

/*
 * Wrap for stat
 */

extern "C" int (*__mock_stat)(const char *path, struct stat *buf) = nullptr;

extern "C" int __real_stat(const char *path, struct stat *buf);
extern "C" int __wrap_stat(const char *path, struct stat *buf)
{
    if (__mock_stat)
    {
        return __mock_stat(path, buf);
    }
    return __real_stat(path, buf);
}
