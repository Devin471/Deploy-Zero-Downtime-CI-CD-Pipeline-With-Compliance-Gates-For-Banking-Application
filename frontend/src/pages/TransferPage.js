import React, { useState, useEffect } from 'react';
import { Card, Form, Input, Button, Select, message, Spin } from 'antd';
import { transactionAPI, accountAPI } from '../api';

const TransferPage = () => {
    const [form] = Form.useForm();
    const [loading, setLoading] = useState(false);
    const [accounts, setAccounts] = useState([]);

    useEffect(() => {
        fetchAccounts();
    }, []);

    const fetchAccounts = async () => {
        try {
            const response = await accountAPI.getUserAccounts();
            setAccounts(response.data.data);
        } catch (error) {
            message.error('Failed to load accounts');
        }
    };

    const onFinish = async (values) => {
        setLoading(true);
        try {
            await transactionAPI.transfer({
                fromAccountId: parseInt(values.fromAccountId),
                toAccountId: parseInt(values.toAccountId),
                amount: parseFloat(values.amount),
                description: values.description,
            });

            message.success('Transfer completed successfully!');
            form.resetFields();
        } catch (error) {
            message.error(error.response?.data?.message || 'Transfer failed');
        } finally {
            setLoading(false);
        }
    };

    return (
        <Card title="Transfer Money" style={{ maxWidth: '500px', margin: '0 auto' }}>
            <Spin spinning={loading}>
                <Form
                    form={form}
                    layout="vertical"
                    onFinish={onFinish}
                >
                    <Form.Item
                        label="From Account"
                        name="fromAccountId"
                        rules={[{ required: true, message: 'Please select source account' }]}
                    >
                        <Select placeholder="Select source account">
                            {accounts.map((acc) => (
                                <Select.Option key={acc.id} value={acc.id}>
                                    {acc.accountNumber} - ${parseFloat(acc.balance).toFixed(2)}
                                </Select.Option>
                            ))}
                        </Select>
                    </Form.Item>

                    <Form.Item
                        label="To Account"
                        name="toAccountId"
                        rules={[{ required: true, message: 'Please select destination account' }]}
                    >
                        <Select placeholder="Select destination account">
                            {accounts.map((acc) => (
                                <Select.Option key={acc.id} value={acc.id}>
                                    {acc.accountNumber} - ${parseFloat(acc.balance).toFixed(2)}
                                </Select.Option>
                            ))}
                        </Select>
                    </Form.Item>

                    <Form.Item
                        label="Amount"
                        name="amount"
                        rules={[{ required: true, message: 'Please enter amount' }]}
                    >
                        <Input type="number" placeholder="0.00" step="0.01" />
                    </Form.Item>

                    <Form.Item
                        label="Description"
                        name="description"
                    >
                        <Input placeholder="Transfer description" />
                    </Form.Item>

                    <Form.Item>
                        <Button type="primary" htmlType="submit" block loading={loading} size="large">
                            Transfer Money
                        </Button>
                    </Form.Item>
                </Form>
            </Spin>
        </Card>
    );
};

export default TransferPage;
