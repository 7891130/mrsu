#ifndef __HOST_STUB_ASM_PTRACE_H
#define __HOST_STUB_ASM_PTRACE_H

/*
 * `struct pt_regs` reduced to what the sucompat hooks touch.
 *
 * The kernel's arm64 layout is regs[31] + sp + pc + pstate; the hooks only ever
 * reach the first few registers through PT_REGS_PARMn(), so a plain array with
 * the same indexing is faithful enough, and it lets the test check that the
 * handler hands the original syscall exactly the registers it received.
 */
typedef unsigned long __uint64_t;

struct pt_regs {
    __uint64_t regs[31];
    __uint64_t sp;
    __uint64_t pc;
    __uint64_t pstate;
};

#endif
