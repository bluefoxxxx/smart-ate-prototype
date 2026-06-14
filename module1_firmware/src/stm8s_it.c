/**
 * stm8s_it.c - 中断服务函数
 * IAR for STM8 项目中需将此文件加入编译
 *
 * UART1接收中断 -> 调用 uart.c 中的 UART1_RX_IRQHandler()
 */

#include "stm8s_it.h"
#include "uart.h"

/**
 * UART1 接收中断向量 (地址 0x13)
 * 在 IAR 中由 interrupt_vector.c 或 链接脚本映射
 */
INTERRUPT_HANDLER(UART1_RX_IRQHandler, 19)
{
    UART1_RX_IRQHandler();
}