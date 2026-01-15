import dayjs from 'dayjs'
import utc from 'dayjs/plugin/utc'
import timezone from 'dayjs/plugin/timezone'

// 扩展 dayjs 功能
dayjs.extend(utc)
dayjs.extend(timezone)

// 设置默认时区为中国时区
dayjs.tz.setDefault('Asia/Shanghai')

/**
 * 格式化日期时间
 * 处理多种可能的日期格式，包括Java LocalDateTime数组格式
 * @param dateInput - 日期输入（可能是字符串、Date对象或数组）
 * @returns 格式化后的日期字符串
 */
export function formatDateTime(dateInput: any): string {
  // 如果输入为空，返回空字符串
  if (!dateInput) return '-'
  
  try {
    // 处理数组格式的日期（Java的LocalDateTime）
    if (Array.isArray(dateInput)) {
      // 提取数组中的年、月、日、时、分、秒
      // LocalDateTime数组格式通常为：[年, 月, 日, 时, 分, 秒, 纳秒]
      const year = dateInput[0]
      const month = dateInput[1] - 1 // 月份需要减1，因为JS月份从0开始
      const day = dateInput[2]
      const hour = dateInput[3] || 0
      const minute = dateInput[4] || 0
      const second = dateInput[5] || 0
      
      const date = new Date(year, month, day, hour, minute, second)
      return date.toLocaleString()
    }
    
    // 处理ISO格式的日期字符串
    if (typeof dateInput === 'string') {
      // 如果是ISO格式但没有时区信息，添加本地时区
      if (dateInput.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/) ||
          dateInput.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{1,7}$/)) {
        dateInput = dateInput + 'Z'
      }
    }
    
    // 默认处理
    const date = new Date(dateInput)
    if (isNaN(date.getTime())) {
      console.error('无效的日期:', dateInput)
      return '日期格式错误'
    }
    
    return date.toLocaleString()
  } catch (e) {
    console.error('日期格式化错误:', e, dateInput)
    return '日期格式错误'
  }
}