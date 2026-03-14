/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DispatcherFactory.h"

#include "Dispatcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::unique_ptr<IDispatcher> DispatcherFactory::createDispatcher()
{
    return std::make_unique<Dispatcher>();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
