/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <chrono>
#include <iostream>
#include <thread>

#include "Error.h"
#include "libVehicleConfig.h"

#include "Action.h"
#include "ActionBuilder.h"
#include "AutoTest.h"

void showUsage()
{
    // clang-format off
    std::cout << "Usage: libvehicleconfig-testapp --action=<Action> <Options>" << std::endl <<
              std::endl << "Actions:" << std::endl <<
              " [init     init to defaults]" << std::endl <<
              " [getall   get all keys]" << std::endl <<
              " [get      get key (required options: -k -t)]" << std::endl <<
              " [set      set key (required options: -k -t -s)]" << std::endl <<
              " [autotest run autotest]" << std::endl <<
              std::endl << "Options:" << std::endl <<
              " [-s set value]" << std::endl <<
              " [-k key]" << std::endl <<
              " [-t type (Int, Byte, String, ByteArray)]" << std::endl <<
              " [-r repeat times]" << std::endl <<
              " [-d delay between repeats in ms]" << std::endl;
    // clang-format on
}

int main(int argc, char* argv[])
{
    using namespace com::mitsubishielectric::ahu::vehicleconfig;
    using com::mitsubishielectric::ahu::common::ERR_FAILED;
    using com::mitsubishielectric::ahu::common::ERR_SUCCESS;

    InitializeLibVehicleConfigLogMessages();

    auto result = ERR_FAILED;
    tools::ActionBuilder builder{};
    auto act = builder.createAction(argc, argv);

    if (act != nullptr)
        result = act->execute();
    else
        showUsage();

    TerminateLibVehicleConfigLogMessages();

    return result == ERR_SUCCESS ? 0 : -1;
}
