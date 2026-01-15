/**
 * 格式化日期时间
 * 处理多种可能的日期格式，包括Java LocalDateTime数组格式
 * @param {any} dateInput - 日期输入（可能是字符串、Date对象或数组）
 * @returns {string} 格式化后的日期字符串
 */
export function formatDateTime(dateInput) {
  // 如果输入为空，返回空字符串
  if (!dateInput) return '';
  
  console.log('原始日期输入:', dateInput);
  
  try {
    // 处理数组格式的日期（Java的LocalDateTime）
    if (Array.isArray(dateInput) || (dateInput && typeof dateInput === 'object' && dateInput.constructor.name === 'Proxy' && dateInput[0] !== undefined)) {
      // 提取数组中的年、月、日、时、分、秒
      // LocalDateTime数组格式通常为：[年, 月, 日, 时, 分, 秒, 纳秒]
      const dateArray = Array.isArray(dateInput) ? dateInput : Array.from(dateInput);
      console.log('日期数组:', dateArray);
      
      // 注意：JavaScript的月份是从0开始的，而Java的月份是从1开始的
      const year = dateArray[0];
      const month = dateArray[1] - 1; // 月份需要减1
      const day = dateArray[2];
      const hour = dateArray[3] || 0;
      const minute = dateArray[4] || 0;
      const second = dateArray[5] || 0;
      
      const date = new Date(year, month, day, hour, minute, second);
      
      // 检查日期是否有效
      if (isNaN(date.getTime())) {
        console.error('无效的日期数组:', dateArray);
        return '日期格式错误';
      }
      
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
      });
    }
    
    // 处理ISO格式的日期字符串
    if (typeof dateInput === 'string') {
      // 如果是ISO格式但没有时区信息，添加'Z'表示UTC时间
      if (dateInput.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/) ||
          dateInput.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{1,7}$/)) {
        dateInput = dateInput + 'Z';
      }
    }
    
    // 尝试创建Date对象
    const date = new Date(dateInput);
    
    // 检查日期是否有效
    if (isNaN(date.getTime())) {
      console.error('无效的日期:', dateInput);
      return '日期格式错误';
    }
    
    // 返回本地化的日期字符串
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
      hour12: false
    });
  } catch (error) {
    console.error('日期格式化错误:', error, dateInput);
    return '日期格式错误';
  }
}