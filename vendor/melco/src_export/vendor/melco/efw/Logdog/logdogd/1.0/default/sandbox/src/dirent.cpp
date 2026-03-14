/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <dirent.h>
#include <list>
#include <stdio.h>
#include <string.h>
#include <string>

extern "C" int __real_scandir(const char* dirp,
                              struct dirent*** namelist,
                              int (*filter)(const struct dirent*),
                              int (*compar)(const struct dirent**, const struct dirent**));

extern "C" int __wrap_scandir(const char* dirp,
                              struct dirent*** namelist,
                              int (*filter)(const struct dirent*),
                              int (*compar)(const struct dirent**, const struct dirent**))
{
    if (dirp) {
        std::string dir(dirp);
        if (dir == "/storage") {
            std::list<std::string> dirs = {"self", "usbFFFF", "sdAAAA"};
            int r = -1;
            *namelist = (struct dirent**)malloc(sizeof(struct dirent*) * dirs.size());
            if (*namelist) {
                int n = 0;
                for (auto& i : dirs) {
                    struct dirent* t = (struct dirent*)malloc(sizeof(struct dirent));
                    if (t) {
                        strcpy(t->d_name, i.c_str());
                        (*namelist)[n++] = t;
                    }
                }
                r = n;
            }
            return r;
        }
        else {
            //            printf("__wrap_scandir(\"%s\", ...)\n", dirp);
        }
    }
    return __real_scandir(dirp, namelist, filter, compar);
}
