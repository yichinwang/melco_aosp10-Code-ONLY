#include "cmsd.h"
#include <cstdlib>

using namespace com::mitsubishielectric::ahu::fw::cms::cmsd;

int main() {
    Cmsd cmsd;
    cmsd.run();
    exit(EXIT_SUCCESS);
}
