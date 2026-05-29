import React, { useState, useEffect } from 'react';
import { Card, Table, Empty, Spin, message } from 'antd';
import { accountAPI } from '../api';

const AccountsPage = () => {
    const [accounts, setAccounts] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchAccounts();
    }, []);

    const fetchAccounts = async () => {
        setLoading(true);
        try {
            const response = await accountAPI.getUserAccounts();
            setAccounts(response.data.data);
        } catch (error) {
            message.error('Failed to load accounts');
        } finally {
            setLoading(false);
        }
    };

    const columns = [
        {
            title: 'Account Number',
            dataIndex: 'accountNumber',
            key: 'accountNumber',
        },
        {
            title: 'Type',
            dataIndex: 'accountType',
            key: 'accountType',
        },
        {
            title: 'Balance',
            dataIndex: 'balance',
            key: 'balance',
            render: (balance) => <strong>${parseFloat(balance).toFixed(2)}</strong>,
        },
        {
            title: 'Status',
            dataIndex: 'accountStatus',
            key: 'accountStatus',
            render: (status) => <span style={{ color: status === 'ACTIVE' ? '#52c41a' : '#ff4d4f' }}>{status}</span>,
        },
        {
            title: 'Created',
            dataIndex: 'createdAt',
            key: 'createdAt',
            render: (date) => new Date(date).toLocaleDateString(),
        },
    ];

    return (
        <Spin spinning={loading}>
            <Card title="Your Bank Accounts">
                {accounts.length === 0 ? (
                    <Empty description="No accounts found" />
                ) : (
                    <Table
                        columns={columns}
                        dataSource={accounts}
                        rowKey="id"
                        pagination={{ pageSize: 10 }}
                    />
                )}
            </Card>
        </Spin>
    );
};

export default AccountsPage;
