#include "FunctionalTestsConstants.h"

namespace com::mitsubishielectric::ahu::normalrvc {

private_handle_t PRIVATE_HANDLE{42};

ANativeWindowBuffer ANATIVE_WINDOW_BUFFER{reinterpret_cast<native_handle_t*>(&PRIVATE_HANDLE)};

size_t VEHICLE_SPEED_DATA_SIZE{6};
size_t VEHICLE_SPEED_GEN3_DATA_SIZE{2};

}  // namespace com::mitsubishielectric::ahu::normalrvc
