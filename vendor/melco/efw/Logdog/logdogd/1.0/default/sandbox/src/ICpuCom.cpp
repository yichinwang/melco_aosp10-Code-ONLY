/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <CpuCom.h>
#include <functional>
#include <stdio.h>

namespace sandbox {

namespace common = com::mitsubishielectric::ahu::common;
using com::mitsubishielectric::ahu::cpucom::ICpuCommandErrorListener;
using com::mitsubishielectric::ahu::cpucom::ICpuCommandListener;

class CpuCom : public com::mitsubishielectric::ahu::cpucom::ICpuCom {
public:
    virtual void send(const common::CpuCommand& command, const std::vector<uint8_t>& data) override;
    virtual void subscribe(const common::CpuCommand& command,
                           ICpuCommandListener* listener) override;
    virtual void subscribe(const std::list<common::CpuCommand>& commands,
                           ICpuCommandListener* listener) override;
    virtual void unsubscribe(const common::CpuCommand& command,
                             ICpuCommandListener* listener) override;
    virtual void unsubscribe(const std::list<common::CpuCommand>& commands,
                             ICpuCommandListener* listener) override;
    virtual void setErrorCallback(ICpuCommandErrorListener* callback) override;
};

void CpuCom::send(const common::CpuCommand& command, const std::vector<uint8_t>& data)
{
    printf("CpuCom::send\n");
}

void CpuCom::subscribe(const common::CpuCommand& command, ICpuCommandListener* listener)
{
    printf("CpuCom::subscribe\n");
}

void CpuCom::subscribe(const std::list<common::CpuCommand>& commands, ICpuCommandListener* listener)
{
    printf("CpuCom::subscribe\n");
}

void CpuCom::unsubscribe(const common::CpuCommand& command, ICpuCommandListener* listener)
{
    printf("CpuCom::unsubscribe\n");
}

void CpuCom::unsubscribe(const std::list<common::CpuCommand>& commands,
                         ICpuCommandListener* listener)
{
    printf("CpuCom::unsubscribe\n");
}

void CpuCom::setErrorCallback(ICpuCommandErrorListener* callback)
{
    printf("CpuCom::setErrorCallback\n");
}

using ICpuComCreate_f =
    std::function<std::unique_ptr<com::mitsubishielectric::ahu::cpucom::ICpuCom>()>;
ICpuComCreate_f cpuCom_def =
    []() -> std::unique_ptr<com::mitsubishielectric::ahu::cpucom::ICpuCom> {
    return std::unique_ptr<com::mitsubishielectric::ahu::cpucom::ICpuCom>(new CpuCom());
};
ICpuComCreate_f cpuCom_f = cpuCom_def;

}  // namespace sandbox

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace cpucom {

std::unique_ptr<ICpuCom> ICpuCom::create()
{
    if (sandbox::cpuCom_f) {
        return sandbox::cpuCom_f();
    }

    return sandbox::cpuCom_def();
}

}  // namespace cpucom
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
