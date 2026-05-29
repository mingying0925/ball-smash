import request from '../utils/request';

// 获取可用线材列表
export const getMaterials = () => {
  return request.get('/stringing/materials');
};

// 计算价格
export const calculatePrice = (params) => {
  return request.post('/stringing/calculate', params);
};

// 创建穿线订单
export const createOrder = (params) => {
  return request.post('/stringing/orders', params);
};

// 获取我的订单
export const getMyOrders = (userId) => {
  return request.get('/stringing/orders/my', { params: { userId } });
};

// 获取订单详情
export const getOrderDetail = (id) => {
  return request.get(`/stringing/orders/${id}`);
};

// 取消订单
export const cancelOrder = (id) => {
  return request.put(`/stringing/orders/${id}/cancel`);
};
