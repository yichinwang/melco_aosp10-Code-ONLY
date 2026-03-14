/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NativeClientCreator.h"
#include "ClientCreator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;

std::unique_ptr<INativeClient> NativeClientCreator::create()
{
    std::unique_ptr<INativeClient> nativeClient(ClientCreator::CreateNativeClient());
    return nativeClient;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
