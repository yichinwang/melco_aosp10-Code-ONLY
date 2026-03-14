#include "CpuCom.h"

using namespace com::mitsubishielectric::ahu::cpucom;
namespace flags = com::mitsubishielectric::ahu::testflags;

std::unique_ptr<ICpuCom> ICpuCom::create() { return std::unique_ptr<ICpuCom>(new impl::CpuCom); }

using CpuCommand = std::pair<uint8_t, uint8_t>;
impl::CpuCom::CpuCom() {}

impl::CpuCom::~CpuCom() {}
static const CpuCommand COMMAND_DTC_NOTIFICATION{0xD2, 0x85};
typedef enum {
    STATUS_FAULT_OCCURRED = 0x01,
    STATUS_SUCCEEDED = 0x02,
    STATUS_NOT_TESTED = 0x03
} DtcStatus_t;

void impl::CpuCom::send(const CpuCommand& command, const std::vector<uint8_t>& data)
{
    flags::set_cpu_com_testflag(true);
    if (command != COMMAND_DTC_NOTIFICATION) {
        flags::set_cpu_com_testflag(false);
        return;
    }

    if (4 != data.size()) {
        flags::set_cpu_com_testflag(false);
        return;
    }

    for (int i = 0; i < data.size() - 1; ++i) {
        if (0xFF != data[i]) {
            flags::set_cpu_com_testflag(false);
            return;
        }
    }

    if (data.back() != STATUS_SUCCEEDED) {
        flags::set_cpu_com_testflag(false);
    }
}

void impl::CpuCom::subscribe(const CpuCommand& command, ICpuCommandListener* listener) {}

void impl::CpuCom::subscribe(const std::list<CpuCommand>& commands, ICpuCommandListener* listener)
{
}

void impl::CpuCom::unsubscribe(const CpuCommand& command, ICpuCommandListener* listener) {}

void impl::CpuCom::setErrorCallback(ICpuCommandErrorListener* callback) {}
