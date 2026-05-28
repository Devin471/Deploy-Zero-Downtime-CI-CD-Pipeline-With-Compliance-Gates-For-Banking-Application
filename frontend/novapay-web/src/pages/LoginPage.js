import React, { useState } from 'react';
import { Form, Input, Button, Card, message, Row, Col, Typography } from 'antd';
import { MailOutlined, LockOutlined } from '@ant-design/icons';
import { useNavigate, Link } from 'react-router-dom';
import { authAPI } from '../api';
import { useAuth } from '../context/AuthContext';

const { Title, Text } = Typography;

const LoginPage = () => {
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const { login } = useAuth();
    const [form] = Form.useForm();

    const onFinish = async (values) => {
        setLoading(true);
        try {
            const response = await authAPI.login({
                email: values.email,
                password: values.password,
            });

            const { accessToken, refreshToken, user } = response.data.data;
            login(user, accessToken, refreshToken);

            message.success('Login successful!');
            navigate('/dashboard');
        } catch (error) {
            message.error(error.response?.data?.message || 'Login failed');
        } finally {
            setLoading(false);
        }
    };

    return (
        <Row justify="center" align="middle" style={{ minHeight: '100vh', background: '#f0f2f5' }}>
            <Col xs={24} sm={20} md={16} lg={12} xl={8}>
                <Card style={{ boxShadow: '0 2px 8px rgba(0,0,0,0.1)' }}>
                    <div style={{ textAlign: 'center', marginBottom: '30px' }}>
                        <Title level={2} style={{ margin: 0 }}>💳 NovaPay</Title>
                        <Text type="secondary">Digital Banking Platform</Text>
                    </div>

                    <Form form={form} layout="vertical" onFinish={onFinish} autoComplete="off">
                        <Form.Item
                            label="Email"
                            name="email"
                            rules={[
                                { required: true, message: 'Please enter your email' },
                                { type: 'email', message: 'Please enter a valid email' },
                            ]}
                        >
                            <Input prefix={<MailOutlined />} placeholder="Email" size="large" />
                        </Form.Item>

                        <Form.Item
                            label="Password"
                            name="password"
                            rules={[{ required: true, message: 'Please enter your password' }]}
                        >
                            <Input.Password prefix={<LockOutlined />} placeholder="Password" size="large" />
                        </Form.Item>

                        <Form.Item>
                            <Button type="primary" htmlType="submit" block loading={loading} size="large">
                                Login
                            </Button>
                        </Form.Item>

                        <div style={{ textAlign: 'center' }}>
                            Don't have an account? <Link to="/register">Register here</Link>
                        </div>
                    </Form>

                    <div style={{ marginTop: '20px', padding: '10px', background: '#f5f5f5', borderRadius: '4px' }}>
                        <Text type="secondary" style={{ fontSize: '12px' }}>
                            Demo Credentials:<br/>
                            Email: john.doe@novapay.com<br/>
                            Password: Password@123
                        </Text>
                    </div>
                </Card>
            </Col>
        </Row>
    );
};

export default LoginPage;
