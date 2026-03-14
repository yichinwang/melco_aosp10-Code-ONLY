/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "extnetd.h"

namespace extnetservice = com::mitsubishielectric::ahu::extnetservice;

/**
 * Native daemon lifecycle.
 */
int main()
{
    extnetservice::ExtNetD extnetd;
    extnetd.start();
    extnetd.stop();
    exit(EXIT_SUCCESS);
}
