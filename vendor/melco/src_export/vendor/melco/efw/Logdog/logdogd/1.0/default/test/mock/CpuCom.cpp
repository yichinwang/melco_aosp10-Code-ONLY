#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include <iostream>

#include "CpuCom.h"
#include "CpuCommand.h"

#include "CpuComm_mock.h"

static cpucomm_mock_create_t cpucomm_mock_create = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void cpucomm_mock_create_set(cpucomm_mock_create_t cpucomm_mock_create_)
{
    cpucomm_mock_create = cpucomm_mock_create_;
}

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace cpucom {

    std::unique_ptr<ICpuCom> ICpuCom::create()
    {
        if (cpucomm_mock_create != nullptr)
        {
            return cpucomm_mock_create();
        }
        else
        {
            return nullptr;
        }
    }

    // void send(const common::CpuCommand& command, const std::vector<uint8_t>& data)
    // {
    //     cpucom_send_flag = true;
    //
    //     const CpuCommand CORRECT_COMMAND{0x85, 0x8F};
    //     std::vector<uint8_t> correct_data = {10, 0, 1};
    //
    //     if (CORRECT_COMMAND != command) {
    //         command_test_flag = false;
    //         return;
    //     }
    //     if (data != correct_data) {ß
    //         data_test_flag = false;
    //         return;
    //     }
    // }

}  // namespace cpucom
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
