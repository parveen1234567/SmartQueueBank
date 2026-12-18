import api from './axios';

const data = (promise) => promise.then((res) => res.data);


export const authApi = {
  sendRegistrationOtp: (body) =>
    data(api.post('/auth/register/send-otp', body)),

  verifyRegistrationOtp: (body) =>
    data(api.post('/auth/register/verify-otp', body)),

  login: (body) =>
    data(api.post('/auth/login', body)),

  me: () =>
    data(api.get('/auth/me')),
};


export const branchApi = { list: () => data(api.get('/branches')) };
export const serviceApi = { list: () => data(api.get('/services')) };

export const tokenApi = {
  generate: (body) => data(api.post('/tokens', body)),
  my: () => data(api.get('/tokens/my')),
  myActive: () => data(api.get('/tokens/my/active')),
  get: (id) => data(api.get(`/tokens/${id}`)),
  cancel: (id) => data(api.put(`/tokens/${id}/cancel`)),
};

export const queueApi = {
  forService: (serviceId, branchId) => data(api.get(`/queue/${serviceId}`, { params: { branchId } })),
  forBranch: (branchId) => data(api.get(`/queue/branch/${branchId}`)),
};

export const notificationApi = {
  my: () => data(api.get('/notifications/my')),
  markRead: (id) => data(api.put(`/notifications/${id}/read`)),
};

export const staffApi = {
  queue: () => data(api.get('/staff/queue')),
  callNext: (serviceId) => data(api.post('/staff/call-next', serviceId ? { serviceId } : {})),
  start: (id) => data(api.put(`/staff/tokens/${id}/start`)),
  complete: (id) => data(api.put(`/staff/tokens/${id}/complete`)),
  skip: (id) => data(api.put(`/staff/tokens/${id}/skip`)),
};

export const adminApi = {
  services: {
    list: () => data(api.get('/admin/services')),
    create: (body) => data(api.post('/admin/services', body)),
    update: (id, body) => data(api.put(`/admin/services/${id}`, body)),
    remove: (id) => data(api.delete(`/admin/services/${id}`)),
  },
  counters: {
    list: () => data(api.get('/admin/counters')),
    create: (body) => data(api.post('/admin/counters', body)),
    update: (id, body) => data(api.put(`/admin/counters/${id}`, body)),
    remove: (id) => data(api.delete(`/admin/counters/${id}`)),
  },
  staff: {
    list: () => data(api.get('/admin/staff')),
    create: (body) => data(api.post('/admin/staff', body)),
    update: (id, body) => data(api.put(`/admin/staff/${id}`, body)),
    assignCounter: (id, counterId) => data(api.put(`/admin/staff/${id}/assign-counter`, { counterId })),
    deactivate: (id) => data(api.delete(`/admin/staff/${id}`)),
  },
  branches: {
    list: () => data(api.get('/admin/branches')),
  },
  tokens: (params) => data(api.get('/admin/tokens', { params })),
  queues: () => data(api.get('/admin/queues')),
  analytics: (days = 7) => data(api.get('/admin/analytics', { params: { days } })),
};
