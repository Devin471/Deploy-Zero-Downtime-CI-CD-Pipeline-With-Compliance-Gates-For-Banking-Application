import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from 'antd';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import TopNavigation from './components/TopNavigation';

// Pages
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import AccountsPage from './pages/AccountsPage';
import TransferPage from './pages/TransferPage';
import TransactionHistoryPage from './pages/TransactionHistoryPage';

const { Content } = Layout;

const App = () => {
    return (
        <BrowserRouter>
            <AuthProvider>
                <Routes>
                    {/* Public Routes */}
                    <Route path="/login" element={<LoginPage />} />
                    <Route path="/register" element={<RegisterPage />} />

                    {/* Protected Routes */}
                    <Route
                        path="/dashboard"
                        element={
                            <ProtectedRoute>
                                <Layout>
                                    <TopNavigation />
                                    <Content style={{ padding: '24px' }}>
                                        <DashboardPage />
                                    </Content>
                                </Layout>
                            </ProtectedRoute>
                        }
                    />
                    <Route
                        path="/accounts"
                        element={
                            <ProtectedRoute>
                                <Layout>
                                    <TopNavigation />
                                    <Content style={{ padding: '24px' }}>
                                        <AccountsPage />
                                    </Content>
                                </Layout>
                            </ProtectedRoute>
                        }
                    />
                    <Route
                        path="/transfer"
                        element={
                            <ProtectedRoute>
                                <Layout>
                                    <TopNavigation />
                                    <Content style={{ padding: '24px' }}>
                                        <TransferPage />
                                    </Content>
                                </Layout>
                            </ProtectedRoute>
                        }
                    />
                    <Route
                        path="/transactions"
                        element={
                            <ProtectedRoute>
                                <Layout>
                                    <TopNavigation />
                                    <Content style={{ padding: '24px' }}>
                                        <TransactionHistoryPage />
                                    </Content>
                                </Layout>
                            </ProtectedRoute>
                        }
                    />

                    {/* Catch all - redirect to dashboard if authenticated, login otherwise */}
                    <Route path="/" element={<Navigate to="/dashboard" replace />} />
                    <Route path="*" element={<Navigate to="/dashboard" replace />} />
                </Routes>
            </AuthProvider>
        </BrowserRouter>
    );
};

export default App;
