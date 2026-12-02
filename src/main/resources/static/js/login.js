/* 登录页：保存 JWT 与用户信息，按角色跳转 */
document.getElementById('login-form').addEventListener('submit', async function (event) {
    event.preventDefault();
    const button = document.getElementById('btn-login');
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    if (!username || !password) {
        toast('请输入账号和密码', 'error');
        return;
    }

    button.disabled = true;
    button.textContent = '登录中...';
    try {
        const res = await http.post('/auth/login', { username: username, password: password });
        localStorage.setItem('library_token', res.token);
        localStorage.setItem('library_user', JSON.stringify({
            id: res.id,
            username: res.username,
            name: res.name,
            role: res.role
        }));
        toast('欢迎回来，' + res.name, 'success');
        setTimeout(function () {
            window.location.href = res.role === 'ADMIN' ? '/admin' : '/';
        }, 500);
    } catch (e) {
        toast(e.message, 'error');
        button.disabled = false;
        button.textContent = '登 录';
    }
});
