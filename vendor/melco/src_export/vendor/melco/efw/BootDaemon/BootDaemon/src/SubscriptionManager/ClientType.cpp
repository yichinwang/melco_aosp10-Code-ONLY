/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ClientType.h>

#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

static const std::unordered_map<ClientType, const char*> kClientTypeToStringMap = {
    {ClientType::EarlyHmi, "EHMI"},
    {ClientType::CameraDaemon, "CAMERADAEMON"},
    {ClientType::UnknownType, "Unknown"},
};

const char* clientTypeToStr(ClientType type)
{
    const char* clientTypeName = "Unknown";

    if (kClientTypeToStringMap.count(type)) {
        clientTypeName = kClientTypeToStringMap.at(type);
    }

    return clientTypeName;
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
