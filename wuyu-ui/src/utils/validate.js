/** 表单校验规则工具 */
export const validateRules = {
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 2, max: 20, message: '用户名长度2-20个字符', trigger: 'blur' },
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur' },
    ],
    email: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    ],
    phone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
    ],
};
