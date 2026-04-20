// API 配置和工具函数

const API_BASE_URL = 'http://localhost:8080/api';

// 存储管理
const Storage = {
    set: (key, value) => {
        localStorage.setItem(key, JSON.stringify(value));
    },
    get: (key) => {
        const value = localStorage.getItem(key);
        return value ? JSON.parse(value) : null;
    },
    remove: (key) => {
        localStorage.removeItem(key);
    },
    clear: () => {
        localStorage.clear();
    }
};

// 获取Token
function getToken() {
    return Storage.get('token');
}

// 获取用户信息
function getUserInfo() {
    return Storage.get('userInfo');
}

// 设置用户信息
function setUserInfo(userInfo) {
    Storage.set('userInfo', userInfo);
}

// 退出登录
function logout() {
    Storage.clear();
    // 根据当前路径判断跳转地址
    const path = window.location.pathname;
    if (path.includes('/pages/')) {
        window.location.href = '../login.html';
    } else {
        window.location.href = 'login.html';
    }
}

// API请求封装
async function apiRequest(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const token = getToken();

    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };

    if (token && !options.skipAuth) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    try {
        const response = await fetch(url, {
            ...options,
            headers
        });

        const data = await response.json();

        if (data.code === 200) {
            return { success: true, data: data.data, message: data.message };
        } else {
            return { success: false, message: data.message || '请求失败' };
        }
    } catch (error) {
        console.error('API请求错误:', error);
        return { success: false, message: '网络请求失败，请检查连接' };
    }
}

// API方法
const API = {
    // 用户相关
    user: {
        // 登录
        login: async (username, password) => {
            return await apiRequest('/user/login', {
                method: 'POST',
                skipAuth: true,
                body: JSON.stringify({ username, password })
            });
        },

        // 注册
        register: async (userData) => {
            return await apiRequest('/user/register', {
                method: 'POST',
                skipAuth: true,
                body: JSON.stringify(userData)
            });
        },

        // 获取用户信息
        getInfo: async () => {
            return await apiRequest('/user/info', {
                method: 'GET'
            });
        },

        // 更新用户信息
        update: async (userData) => {
            return await apiRequest('/user/update', {
                method: 'PUT',
                body: JSON.stringify(userData)
            });
        },

        // 管理员获取用户列表
        list: async (page = 1, size = 10, keyword = null) => {
            let url = `/user/list?page=${page}&size=${size}`;
            if (keyword) url += `&keyword=${keyword}`;
            return await apiRequest(url, { method: 'GET' });
        },

        // 管理员更新用户状态
        updateStatus: async (id, status) => {
            return await apiRequest(`/user/${id}/status?status=${status}`, { method: 'PUT' });
        },
        updateByAdmin: async (id, data) => {
            return await apiRequest(`/user/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data)
            });
        }
    },

    // 药品相关
    medicine: {
        list: async (page = 1, size = 10, keyword = '', categoryId = null) => {
            let url = `/medicine/list?page=${page}&size=${size}`;
            if (keyword) url += `&keyword=${keyword}`;
            if (categoryId) url += `&categoryId=${categoryId}`;
            return await apiRequest(url, { method: 'GET' });
        },
        detail: async (id) => {
            return await apiRequest(`/medicine/${id}`, { method: 'GET' });
        },
        search: async (q) => {
            return await apiRequest(`/medicine/search?q=${q}`, { method: 'GET' });
        },
        add: async (data) => {
            return await apiRequest('/medicine', {
                method: 'POST',
                body: JSON.stringify(data)
            });
        },
        update: async (id, data) => {
            return await apiRequest(`/medicine/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data)
            });
        },
        delete: async (id) => {
            return await apiRequest(`/medicine/${id}`, { method: 'DELETE' });
        }
    },

    // 购物车相关
    cart: {
        list: async () => {
            return await apiRequest('/cart/list', { method: 'GET' });
        },
        add: async (medicineId, quantity = 1) => {
            return await apiRequest('/cart/add', {
                method: 'POST',
                body: JSON.stringify({ medicineId, quantity })
            });
        },
        update: async (id, quantity) => {
            return await apiRequest(`/cart/${id}`, {
                method: 'PUT',
                body: JSON.stringify({ quantity })
            });
        },
        delete: async (id) => {
            return await apiRequest(`/cart/${id}`, { method: 'DELETE' });
        },
        clear: async () => {
            return await apiRequest('/cart/clear', { method: 'DELETE' });
        }
    },

    // 订单相关
    order: {
        create: async (orderData) => {
            return await apiRequest('/order/create', {
                method: 'POST',
                body: JSON.stringify(orderData)
            });
        },
        list: async (page = 1, size = 10, status = null) => {
            let url = `/order/list?page=${page}&size=${size}`;
            if (status !== null) url += `&status=${status}`;
            return await apiRequest(url, { method: 'GET' });
        },
        detail: async (id) => {
            return await apiRequest(`/order/${id}`, { method: 'GET' });
        },
        pay: async (orderId, paymentMethod) => {
            return await apiRequest('/order/pay', {
                method: 'POST',
                body: JSON.stringify({ orderId, paymentMethod })
            });
        },
        confirm: async (id) => {
            return await apiRequest(`/order/${id}/confirm`, { method: 'PUT' });
        },
        cancel: async (id) => {
            return await apiRequest(`/order/${id}/cancel`, { method: 'PUT' });
        },
        details: async (id) => {
            return await apiRequest(`/order/${id}/details`, { method: 'GET' });
        },
        listAll: async (page = 1, size = 10, status = null, orderNo = null) => {
            let url = `/order/listAll?page=${page}&size=${size}`;
            if (status !== null) url += `&status=${status}`;
            if (orderNo) url += `&orderNo=${orderNo}`;
            return await apiRequest(url, { method: 'GET' });
        },
        ship: async (id) => {
            return await apiRequest(`/order/${id}/ship`, { method: 'PUT' });
        }
    },

    // 库存相关
    inventory: {
        list: async (page = 1, size = 10, storeId = null) => {
            let url = `/inventory/list?page=${page}&size=${size}`;
            if (storeId) url += `&storeId=${storeId}`;
            return await apiRequest(url, { method: 'GET' });
        },
        add: async (data) => {
            return await apiRequest('/inventory', {
                method: 'POST',
                body: JSON.stringify(data)
            });
        },
        update: async (id, data) => {
            return await apiRequest(`/inventory/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data)
            });
        },
        delete: async (id) => {
            return await apiRequest(`/inventory/${id}`, { method: 'DELETE' });
        },
        alert: async () => {
            return await apiRequest('/inventory/alert', { method: 'GET' });
        }
    },

    // 门店相关
    store: {
        list: async (page = 1, size = 10) => {
            return await apiRequest(`/store/list?page=${page}&size=${size}`, { method: 'GET' });
        },
        all: async () => {
            return await apiRequest('/store/all', { method: 'GET' });
        },
        detail: async (id) => {
            return await apiRequest(`/store/${id}`, { method: 'GET' });
        },
        add: async (data) => {
            return await apiRequest('/store', { method: 'POST', body: JSON.stringify(data) });
        },
        update: async (id, data) => {
            return await apiRequest(`/store/${id}`, { method: 'PUT', body: JSON.stringify(data) });
        },
        delete: async (id) => {
            return await apiRequest(`/store/${id}`, { method: 'DELETE' });
        }
    },

    // 统计相关
    statistics: {
        dashboard: async () => {
            return await apiRequest('/statistics/dashboard', { method: 'GET' });
        }
    },

    // 收货地址相关
    address: {
        list: async () => {
            return await apiRequest('/address/list', { method: 'GET' });
        },
        add: async (data) => {
            return await apiRequest('/address', {
                method: 'POST',
                body: JSON.stringify(data)
            });
        },
        update: async (id, data) => {
            return await apiRequest(`/address/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data)
            });
        },
        delete: async (id) => {
            return await apiRequest(`/address/${id}`, { method: 'DELETE' });
        },
        setDefault: async (id) => {
            return await apiRequest(`/address/${id}/default`, { method: 'PUT' });
        }
    },

    // 收藏相关
    favorite: {
        list: async () => {
            return await apiRequest('/favorite/list', { method: 'GET' });
        },
        add: async (medicineId) => {
            return await apiRequest(`/favorite/add?medicineId=${medicineId}`, { method: 'POST' });
        },
        delete: async (id) => {
            return await apiRequest(`/favorite/${id}`, { method: 'DELETE' });
        },
        check: async (medicineId) => {
            return await apiRequest(`/favorite/check?medicineId=${medicineId}`, { method: 'GET' });
        }
    },

    // 积分相关
    points: {
        records: async (page = 1, size = 10) => {
            return await apiRequest(`/points/records?page=${page}&size=${size}`, { method: 'GET' });
        }
    },

    // 评价相关
    review: {
        add: async (data) => {
            return await apiRequest('/review/add', {
                method: 'POST',
                body: JSON.stringify(data)
            });
        },
        byMedicine: async (medicineId) => {
            return await apiRequest(`/review/medicine/${medicineId}`, { method: 'GET' });
        },
        list: async (page = 1, size = 10, status = null) => {
            let url = `/review/list?page=${page}&size=${size}`;
            if (status !== null) url += `&status=${status}`;
            return await apiRequest(url, { method: 'GET' });
        },
        approve: async (id, status) => {
            return await apiRequest(`/review/${id}/approve?status=${status}`, { method: 'PUT' });
        }
    },

    // 分类相关
    category: {
        list: async () => {
            return await apiRequest('/category/list', { method: 'GET' });
        },
        tree: async () => {
            return await apiRequest('/category/tree', { method: 'GET' });
        },
        add: async (data) => {
            return await apiRequest('/category', {
                method: 'POST',
                body: JSON.stringify(data)
            });
        },
        update: async (id, data) => {
            return await apiRequest(`/category/${id}`, {
                method: 'PUT',
                body: JSON.stringify(data)
            });
        },
        delete: async (id) => {
            return await apiRequest(`/category/${id}`, { method: 'DELETE' });
        }
    }
};

// 显示提示信息
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type}`;
    alertDiv.textContent = message;
    alertDiv.style.position = 'fixed';
    alertDiv.style.top = '20px';
    alertDiv.style.left = '50%';
    alertDiv.style.transform = 'translateX(-50%)';
    alertDiv.style.zIndex = '9999';
    alertDiv.style.minWidth = '300px';
    alertDiv.style.textAlign = 'center';

    document.body.appendChild(alertDiv);

    setTimeout(() => {
        alertDiv.style.transition = 'opacity 0.5s';
        alertDiv.style.opacity = '0';
        setTimeout(() => {
            document.body.removeChild(alertDiv);
        }, 500);
    }, 3000);
}

// 显示加载动画
function showLoading(element) {
    const loadingDiv = document.createElement('div');
    loadingDiv.className = 'loading';
    loadingDiv.style.margin = '20px auto';
    loadingDiv.style.display = 'block';
    element.innerHTML = '';
    element.appendChild(loadingDiv);
}

// 检查登录状态
function checkAuth() {
    const token = getToken();
    const userInfo = getUserInfo();

    if (!token || !userInfo) {
        window.location.href = 'login.html';
        return false;
    }
    return true;
}

// 格式化日期
function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// 格式化价格
function formatPrice(price) {
    return `¥${parseFloat(price).toFixed(2)}`;
}

// 角色映射
const ROLE_MAP = {
    1: '顾客',
    2: '员工',
    3: '管理员'
};

// 订单状态映射
const ORDER_STATUS_MAP = {
    0: '待支付',
    1: '已支付',
    2: '配送中',
    3: '已完成',
    4: '已取消'
};

// 支付方式映射
const PAYMENT_METHOD_MAP = {
    1: '支付宝',
    2: '微信',
    3: '银行卡'
};
