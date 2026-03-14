#include "libVehicleConfig.h"
#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

int __system_property_get(const char* in, char* out)
{
    if (strlen(in) == 0) {
        return 0;
    }
    return 1;
}
int __system_property_set(const char*, const char* out)
{
    if (strlen(out) == 0) {
        return 0;
    }
    return 1;
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

