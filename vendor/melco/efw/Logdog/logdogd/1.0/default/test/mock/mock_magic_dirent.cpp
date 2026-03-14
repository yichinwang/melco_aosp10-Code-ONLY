#include "mock_magic.h"

/*
 * Wrap for scandir
 */

extern "C" int (*__mock_scandir)(const char *dirp, struct dirent ***namelist,
        int (*filter)(const struct dirent *),
        int (*compar)(const struct dirent **, const struct dirent **)) = nullptr;

extern "C" int __real_scandir(const char *dirp, struct dirent ***namelist,
        int (*filter)(const struct dirent *),
        int (*compar)(const struct dirent **, const struct dirent **));
extern "C" int __wrap_scandir(const char *dirp, struct dirent ***namelist,
        int (*filter)(const struct dirent *),
        int (*compar)(const struct dirent **, const struct dirent **))
{
    if (__mock_scandir)
    {
        return __mock_scandir(dirp, namelist, filter, compar);
    }
    return __real_scandir(dirp, namelist, filter, compar);
}
