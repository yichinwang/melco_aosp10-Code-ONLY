/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeMessageConfigProvider.h"

namespace {
constexpr int MAX_DATA_SIZE = 247;
constexpr int MAX_PARAM_COUNT = 10;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

int ChangeMessageConfigProvider::getMaxDataSize() { return MAX_DATA_SIZE; }
int ChangeMessageConfigProvider::getMaxParamCount() { return MAX_PARAM_COUNT; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
