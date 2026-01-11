/**
 * 数据脱敏工具类
 */

/**
 * 手机号脱敏
 * @param {string} phone 手机号
 * @returns {string} 脱敏后的手机号 (如 138****8888)
 */
export function maskPhone(phone) {
    if (!phone || phone.length < 7) {
        return phone;
    }
    // 如果是 11 位手机号
    if (phone.length === 11) {
        return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2');
    }
    // 其他长度处理
    const len = phone.length;
    const prefixLen = Math.floor(len / 3);
    const suffixLen = Math.floor(len / 3);
    const maskLen = len - prefixLen - suffixLen;
    return phone.substring(0, prefixLen) + '*'.repeat(maskLen) + phone.substring(len - suffixLen);
}

/**
 * 姓名脱敏
 * @param {string} name 姓名
 * @returns {string} 脱敏后的姓名 (如 张*)
 */
export function maskName(name) {
    if (!name || name.length < 2) {
        return name;
    }
    return name.substring(0, 1) + '*'.repeat(name.length - 1);
}
