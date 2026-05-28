import React, { useState, useEffect } from 'react';
import { Card, Table, Empty, Spin, message, Select } from 'antd';
import { transactionAPI, accountAPI } from '../api';

const TransactionHistoryPage = () => {
    const [transactions, setTransactions] = useState([]);
    const [accounts, setAccounts] = useState([]);
    const [selectedAccountId, setSelectedAccountId] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchAccounts();
    }, []);

    useEffect(() => {
        if (selectedAccountId) {
            fetchTransactions(selectedAccountId);
        }
    }, [selectedAccountId]);

    const fetchAccounts = async () => {
        try {
            const response = await accountAPI.getUserAccounts();
            const accountsData = response.data.data;
            setAccounts(accountsData);
            if (accountsData.length > 0) {
                setSelectedAccountId(accountsData[0].id);
            }
        } catch (error) {
            message.error('Failed to load accounts');
        }
    };

    const fetchTransactions = async (accountId) => {
        setLoading(true);
        try {
            const response = await transactionAPI.getTransactionHistory(accountId);
            setTransactions(response.data.data.content || []);
        } catch (error) {
            message.error('Failed to load transactions');
        } finally {
            setLoading(false);
        }
    };

    const columns = [
        {
            title: 'Transaction ID',
            dataIndex: 'transactionId',
            key: 'transactionId',
        },
        {
            title: 'Type',
            dataIndex: 'transactionType',
            key: 'transactionType',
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
        <Card title="Transaction History">
            <Spin spinning={loading}>
                <Select
                    placeholder="Select account"
                    value={selectedAccountId}
                    onChange={setSelectedAccountId}
                    style={{ marginBottom: '20px', width: '300px' }}
                >
                    {accounts.map((acc) => (
                        <Select.Option key={acc.id} value={acc.id}>
                            {acc.accountNumber}
                        </Select.Option>
                    ))}
                </Select>

                {transactions.length === 0 ? (
                    <Empty description="No transactions found" />
                ) : (
                    <Table
                        columns={columns}
                        dataSource={transactions}
                        rowKey="id"
                        pagination={{ pageSize: 10 }}
                    />
                )}
            </Spin>
        </Card>
    );
};

export default TransactionHistoryPage;
