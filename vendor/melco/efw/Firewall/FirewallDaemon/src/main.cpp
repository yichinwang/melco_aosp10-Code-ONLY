/**
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FirewallDaemon.h"
#include "FirewallDaemonLogDog.h"

namespace firewall = com::mitsubishielectric::ahu::firewall;

int main()
{
    firewall::FirewallDaemon firewallDaemon;
    firewallDaemon.start();
    firewallDaemon.stop();
    exit(EXIT_SUCCESS);
}
