/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UUID.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

bool operator<(const UUID& l, const UUID& r) { return l.id_ < r.id_; };
bool operator==(const UUID& l, const UUID& r) { return l.id_ == r.id_; };

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
