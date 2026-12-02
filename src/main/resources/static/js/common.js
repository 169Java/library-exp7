/* 全局 axios 封装与通用工具：统一携带 JWT、处理 401 与提示 */
const TOKEN_KEY = 'library_token';
const USER_KEY = 'library_user';

const http = axios.create({ baseURL: '/api', timeout: 10000 });

http.interceptors.request.use(function (config) {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
        config.headers.Authorization = 'Bearer ' + token;
    }
    return config;
});

http.interceptors.response.use(
    function (response) {
        return response.data.data;
    },
    function (error) {
        const status = error.response ? error.response.status : 0;
        const body = error.response ? error.response.data : null;
        const message = (body && body.message) || (status ? '请求失败，请稍后重试' : '无法连接服务器，请确认后端已启动');

        if (status === 401) {
            localStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(USER_KEY);
            if (window.location.pathname !== '/login') {
                toast(message, 'error');
                setTimeout(function () {
                    window.location.href = '/login';
                }, 800);
            }
        }
        return Promise.reject(new Error(message));
    }
);

function currentUser() {
    try {
        return JSON.parse(localStorage.getItem(USER_KEY) || 'null');
    } catch (e) {
        return null;
    }
}

function toast(message, type) {
    let box = document.getElementById('toast-box');
    if (!box) {
        box = document.createElement('div');
        box.id = 'toast-box';
        document.body.appendChild(box);
    }
    const item = document.createElement('div');
    item.className = 'toast-item ' + (type || 'info');
    item.textContent = message;
    box.appendChild(item);
    setTimeout(function () {
        item.style.opacity = '0';
        item.style.transition = 'opacity .25s';
        setTimeout(function () {
            item.remove();
        }, 250);
    }, 2600);
}

async function logout() {
    try {
        await http.post('/auth/logout');
    } catch (e) {
        /* 忽略退出失败，直接清理本地令牌 */
    }
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    window.location.href = '/';
}

function esc(value) {
    return String(value == null ? '' : value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function fmtDate(value) {
    return value ? String(value) : '—';
}

function todayStr() {
    const d = new Date();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return d.getFullYear() + '-' + m + '-' + day;
}

function borrowStatusTag(record) {
    const fine = Number(record.fine || 0);
    if (record.status === 'RETURNED') {
        if (record.overdueDays > 0) {
            return '<span class="tag red">逾期归还 ' + record.overdueDays + ' 天</span>';
        }
        return '<span class="tag green">已归还</span>';
    }
    if (record.overdueDays > 0) {
        return '<span class="tag red">已逾期 ' + record.overdueDays + ' 天</span>' +
            (fine > 0 ? '<div class="sub">罚金 ¥' + fine.toFixed(2) + '</div>' : '');
    }
    return '<span class="tag orange">借阅中</span>';
}

function bookStatusTag(book) {
    return book.status === 1
        ? '<span class="tag green">上架</span>'
        : '<span class="tag red">下架</span>';
}
