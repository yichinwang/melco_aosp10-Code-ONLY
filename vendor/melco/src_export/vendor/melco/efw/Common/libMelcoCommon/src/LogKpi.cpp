/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstdio>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

/*
 * BootKPI Marker API for C/CPP code
 */
void printMarker(const char* makerName)
{
    FILE* fptr = NULL;
    fptr = fopen("/sys/kernel/debug/bootkpi/kpi_values", "w");

    if (NULL != fptr) {
        (makerName == NULL) ? fprintf(fptr, "%s", "DefaultMarker") : fprintf(fptr, "%s", makerName);
        fclose(fptr);
    }
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com