#include <rb_ua_set_fa.h>

long RB_UaSetFileAttributes(const char *FilePath, const unsigned int ui32AttribSize, const unsigned char *ui8pAttribs)
{
#if defined(__linux__) || defined(__QNX__)
    return Ua_StandardSetFileAttributes(FilePath, ui32AttribSize, ui8pAttribs);
#else
    return 0;
#endif
}
