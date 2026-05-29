import apiClient from './client';

// Authentication APIs
export const authAPI = {
    register: (userData) => apiClient.post('/v1/auth/register', userData),
    login: (credentials) => apiClient.post('/v1/auth/login', credentials),
    refreshToken: () => apiClient.post('/v1/auth/refresh-token'),
};

// Account APIs
export const accountAPI = {
    createAccount: (accountData) => apiClient.post('/v1/accounts', accountData),
    getUserAccounts: () => apiClient.get('/v1/accounts'),
    getAccountById: (accountId) => apiClient.get(`/v1/accounts/${accountId}`),
    getAccountBalance: (accountId) => apiClient.get(`/v1/accounts/${accountId}/balance`),
    deposit: (accountId, depositData) => apiClient.post(`/v1/accounts/${accountId}/deposit`, depositData),
    withdraw: (accountId, withdrawalData) => apiClient.post(`/v1/accounts/${accountId}/withdraw`, withdrawalData),
};

// Transaction APIs
export const transactionAPI = {
    transfer: (transferData) => apiClient.post('/v1/transactions/transfer', transferData),
    getTransactionHistory: (accountId, page = 0, size = 10) => 
        apiClient.get(`/v1/transactions/account/${accountId}?page=${page}&size=${size}`),
    getTransaction: (transactionId) => apiClient.get(`/v1/transactions/${transactionId}`),
};

// Payment APIs
export const paymentAPI = {
    createPayment: (paymentData) => apiClient.post('/v1/payments', paymentData),
    getPaymentHistory: (accountId, page = 0, size = 10) => 
        apiClient.get(`/v1/payments/account/${accountId}?page=${page}&size=${size}`),
    getPayment: (paymentId) => apiClient.get(`/v1/payments/${paymentId}`),
    cancelPayment: (paymentId) => apiClient.delete(`/v1/payments/${paymentId}`),
};

export default apiClient;
