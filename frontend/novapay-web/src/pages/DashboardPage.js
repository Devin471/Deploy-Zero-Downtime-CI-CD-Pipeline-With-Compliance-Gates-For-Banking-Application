import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Table, Empty, Spin, message } from 'antd';
import { WalletOutlined, SwapOutlined, DollarOutlined } from '@ant-design/icons';
import { accountAPI, transactionAPI } from '../api';
import { useAuth } from '../context/AuthContext';

const DashboardPage = () => {
    const { user } = useAuth();
    const [accounts, setAccounts] = useState([]);
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [totalBalance, setTotalBalance] = useState(0);

    useEffect(() => {
        fetchUserAccounts();
    }, []);

    const fetchUserAccounts = async () => {
        setLoading(true);
        try {
            const response = await accountAPI.getUserAccounts();
            const accountsData = response.data.data;
            setAccounts(accountsData);

            // Calculate total balance
            const total = accountsData.reduce((sum, acc) => sum + parseFloat(acc.balance || 0), 0);
            setTotalBalance(total);

            // Fetch transactions for first account
            if (accountsData.length > 0) {
                const transResponse = await transactionAPI.getTransactionHistory(accountsData[0].id, 0, 5);
                setTransactions(transResponse.data.data.content || []);
            }
        } catch (error) {
            message.error('Failed to load accounts');
        } finally {
            setLoading(false);
        }
    };

    const columns = [
        {
            title: 'Type',
            dataIndex: 'transactionType',
            key: 'transactionType',
            render: (type) => <span style={{ color: type === 'TRANSFER' ? '#1890ff' : '#52c41a' }}>{type}</span>,
        },
        {
            title: 'Amount',
            dataIndex: 'amount',
            key: 'amount',
            render: (amount) => <strong>${parseFloat(amount).toFixed(2)}</strong>,
        },
        {
            title: 'Status',
            dataIndex: 'transactionStatus',
            key: 'transactionStatus',
        },
        {
            title: 'Date',
            dataIndex: 'createdAt',
            key: 'createdAt',
            render: (date) => new Date(date).toLocaleDateString(),
        },
    ];

    return (
        <Spin spinning={loading}>
            <div style={{ marginBottom: '30px' }}>
                <h1>Welcome, {user?.firstName}! 👋</h1>
            </div>

            {/* Summary Cards */}
            <Row gutter={16} style={{ marginBottom: '30px' }}>
                <Col xs={24} sm={12} md={8}>
                    <Card>
                        <Statistic
                            title="Total Balance"
                            value={totalBalance}
                            prefix={<DollarOutlined />}
                            valueStyle={{ color: '#1890ff' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={12} md={8}>
                    <Card>
                        <Statistic
                            title="Active Accounts"
                            value={accounts.length}
                            prefix={<WalletOutlined />}
                            valueStyle={{ color: '#52c41a' }}
                        />
                    </Card>
                </Col>
                <Col xs={24} sm={12} md={8}>
                    <Card>
                        <Statistic
                            title="Recent Transactions"
                            value={transactions.length}
                            prefix={<SwapOutlined />}
                            valueStyle={{ color: '#fa8c16' }}
                        />
                    </Card>
                </Col>
            </Row>

            {/* Accounts List */}
            <Card title="Your Accounts" style={{ marginBottom: '30px' }}>
                {accounts.length === 0 ? (
                    <Empty description="No accounts found" />
                ) : (
                    <Row gutter={16}>
                        {accounts.map((account) => (
                            <Col key={account.id} xs={24} sm={12} md={8}>
                                <Card type="inner" hoverable>
                                    <p><strong>{account.accountType}</strong></p>
                                    <p>Account: {account.accountNumber}</p>
                                    <p style={{ fontSize: '20px', fontWeight: 'bold', color: '#1890ff' }}>
                                        ${parseFloat(account.balance).toFixed(2)}
                                    </p>
                                </Card>
                            </Col>
                        ))}
                    </Row>
                )}
            </Card>

            {/* Recent Transactions */}
            <Card title="Recent Transactions">
                {transactions.length === 0 ? (
                    <Empty description="No transactions found" />
                ) : (
                    <Table
                        columns={columns}
                        dataSource={transactions}
                        pagination={false}
                        rowKey="id"
                    />
                )}
            </Card>
        </Spin>
    );
};

export default DashboardPage;
