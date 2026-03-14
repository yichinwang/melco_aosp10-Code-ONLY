#include "LogdogCyclic.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

const std::shared_ptr<LogdogCyclic> LogdogCyclic::imit_test = std::make_shared<LogdogCyclic>(1);

}  // namespace logdoglib
}  // namespace ahu
}  // namespace mitsubishielectric
