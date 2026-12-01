#ifndef __HOST_STUB_ASM_SYSCALL_H
#define __HOST_STUB_ASM_SYSCALL_H

#include <asm/ptrace.h>

/* The arm64 kernel spells the syscall-table entry type as this fn pointer. */
typedef long (*sys_call_ptr_t)(const struct pt_regs *);

#endif
