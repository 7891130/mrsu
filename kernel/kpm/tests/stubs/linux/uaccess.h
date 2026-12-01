#ifndef __HOST_STUB_LINUX_UACCESS_H
#define __HOST_STUB_LINUX_UACCESS_H

#include <asm/ptrace.h>
#include <linux/errno.h>
#include <linux/err.h>
#include <linux/types.h>
#include <string.h>

#define __user
#define __kernel
#define __iomem

/*
 * PT_REGS_PARMn on arm64 read regs[n-1]. Only what the tested sources use is
 * given here; anything else would be guessing about the kernel ABI.
 */
#define PT_REGS_PARM1(x) ((x)->regs[0])
#define PT_REGS_PARM2(x) ((x)->regs[1])
#define PT_REGS_PARM3(x) ((x)->regs[2])

/* Set by the test to make the copy helpers report a fault. */
extern int host_uaccess_fault;

static inline int copy_to_user(void *to, const void *from, unsigned long n)
{
    if (host_uaccess_fault || !to || !from)
        return (int)n; /* bytes not copied */
    memcpy(to, from, n);
    return 0;
}

static inline long strncpy_from_user(char *dest, const char *src, long count)
{
    size_t len;

    if (host_uaccess_fault)
        return -EFAULT;
    if (!dest || !src || count <= 0)
        return -EINVAL;

    len = strlen(src);
    if (len >= (size_t)count)
        return -ENAMETOOLONG;

    memcpy(dest, src, len + 1);
    return (long)len;
}

#endif
