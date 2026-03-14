/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NativeClientCreator.h"
#include "FileSystemOperations.h"
#include "stub/NativeClientStub.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

std::unique_ptr<INativeClient> NativeClientCreator::create()
{
    auto fso = std::make_shared<FileSystemOperations>();
    std::unique_ptr<INativeClient> nativeClient = std::make_unique<NativeClientStub>(fso);
    return nativeClient;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
