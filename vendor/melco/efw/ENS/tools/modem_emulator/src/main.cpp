/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Modem.h"
#include <iostream>
#include <signal.h>
#include <system_error>

int main(int argc, char** argv)
{
    std::cout << "Start modem emulator" << std::endl;

    signal(SIGIO, SIG_IGN);

    std::unique_ptr<Modem> modem = std::make_unique<Modem>(argv[1]);

    try {
        modem->init();
        modem->start();
    }
    catch (std::invalid_argument& e) {
        std::cerr << "Exception: " << e.what() << std::endl;
    }
    catch (std::system_error& e) {
        std::cerr << "Exception: " << e.what() << std::endl;
    }

    return 0;
}
