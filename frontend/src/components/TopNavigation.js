import React from 'react';
import { Layout, Menu, Button, Dropdown, Avatar, Space } from 'antd';
import { LogoutOutlined, UserOutlined, DashboardOutlined, AccountBookOutlined, SwapOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const { Header } = Layout;

const TopNavigation = () => {
    const navigate = useNavigate();
    const { user, logout } = useAuth();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const userMenu = [
        {
            label: 'Profile',
            key: 'profile',
            icon: <UserOutlined />,
            onClick: () => navigate('/profile'),
        },
        {
            type: 'divider',
        },
        {
            label: 'Logout',
            key: 'logout',
            icon: <LogoutOutlined />,
            onClick: handleLogout,
            danger: true,
        },
    ];

    return (
        <Header style={{ background: '#fff', padding: '0 24px', boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', height: '100%' }}>
                <div style={{ fontSize: '20px', fontWeight: 'bold', color: '#1890ff' }}>
                    💳 NovaPay Digital Bank
                </div>

                <Menu
                    mode="horizontal"
                    style={{ flex: 1, marginLeft: '50px', border: 'none' }}
                    items={[
                        {
                            label: 'Dashboard',
                            key: 'dashboard',
                            icon: <DashboardOutlined />,
                            onClick: () => navigate('/dashboard'),
                        },
                        {
                            label: 'Accounts',
                            key: 'accounts',
                            icon: <AccountBookOutlined />,
                            onClick: () => navigate('/accounts'),
                        },
                        {
                            label: 'Transfer',
                            key: 'transfer',
                            icon: <SwapOutlined />,
                            onClick: () => navigate('/transfer'),
                        },
                    ]}
                />

                <Dropdown menu={{ items: userMenu }} trigger={['click']}>
                    <Space style={{ cursor: 'pointer' }}>
                        <Avatar icon={<UserOutlined />} />
                        <span>{user?.firstName} {user?.lastName}</span>
                    </Space>
                </Dropdown>
            </div>
        </Header>
    );
};

export default TopNavigation;
