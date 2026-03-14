/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuCom.h"

#include <memory>

using com::mitsubishielectric::ahu::cpucom::ICpuCom;

auto getCpuCom() -> std::unique_ptr<ICpuCom> { return ICpuCom::create(); }
