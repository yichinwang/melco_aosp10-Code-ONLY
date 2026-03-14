#include <cutils/sockets.h>
#include <sys/socket.h>
#include <sys/un.h>

extern "C"
int socket_local_client(const char* a, int b, int type)
{
    return socket(AF_LOCAL, type, 0);
}
