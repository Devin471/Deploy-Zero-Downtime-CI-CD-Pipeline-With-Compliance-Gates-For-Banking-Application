# Solution 1: Use Public Kubernetes API Endpoint

## Overview
Update your Kubernetes API server address from private IP (172.31.47.137) to a **public IP or DNS endpoint** that GitHub Actions can reach.

---

## Step 1: Find Your Public Kubernetes Endpoint

### **Option A: AWS Network Load Balancer (Recommended)**
```bash
# Create NLB pointing to Kubernetes API
aws elbv2 create-network-load-balancer \
  --name k8s-api-nlb \
  --subnets subnet-xxxxx subnet-yyyyy \
  --type network \
  --scheme internet-facing \
  --region ap-southeast-1

# Get NLB DNS name
aws elbv2 describe-load-balancers \
  --names k8s-api-nlb \
  --query 'LoadBalancers[0].DNSName' \
  --region ap-southeast-1

# Example output: k8s-api-nlb-1234567890.elb.ap-southeast-1.amazonaws.com
```

### **Option B: AWS Elastic IP (Simple)**
```bash
# Allocate public IP
aws ec2 allocate-address --domain vpc --region ap-southeast-1

# Assign to your Kubernetes master node
aws ec2 associate-address \
  --instance-id i-1234567890abcdef0 \
  --public-ip 54.123.45.67 \
  --region ap-southeast-1

# Use: 54.123.45.67
```

### **Option C: Use Existing Public IP**
If your Kubernetes master already has a public IP:
```bash
aws ec2 describe-instances \
  --filters "Name=tag:Name,Values=kubernetes-master" \
  --query 'Reservations[0].Instances[0].PublicIpAddress' \
  --region ap-southeast-1
```

---

## Step 2: Update Kubeconfig with Public Endpoint

```bash
# 1. Get your current kubeconfig
cat ~/.kube/config > /tmp/kube-config-backup.yaml

# 2. Update server address (replace with YOUR public endpoint)
kubectl config set-cluster kubernetes \
  --server=https://YOUR_PUBLIC_ENDPOINT:6443 \
  --insecure-skip-tls-verify=false

# Examples:
# kubectl config set-cluster kubernetes --server=https://54.123.45.67:6443
# kubectl config set-cluster kubernetes --server=https://k8s-api-nlb-1234567890.elb.ap-southeast-1.amazonaws.com:6443

# 3. Verify it worked
kubectl config view --minify | grep server
# Should show: server: https://YOUR_PUBLIC_IP_OR_DNS:6443

# 4. Test connectivity
kubectl cluster-info
kubectl get nodes
```

---

## Step 3: Encode Kubeconfig for GitHub Secrets

```bash
# Encode to base64
cat ~/.kube/config | base64 -w 0 > /tmp/kube-config-base64.txt

# View the encoded value
cat /tmp/kube-config-base64.txt

# Copy the ENTIRE output (it will be very long)
```

---

## Step 4: Add GitHub Secret

1. Go to GitHub repository: **Settings → Secrets and variables → Actions**
2. Click **"New repository secret"**
3. **Name:** `KUBE_CONFIG_DATA`
4. **Value:** Paste the entire base64-encoded kubeconfig
5. Click **"Add secret"**

---

## Step 5: Security - Update Kubernetes API Security Group

Allow traffic from GitHub Actions IP to your Kubernetes API port 6443:

```bash
# Find your Kubernetes security group
K8S_SG=$(aws ec2 describe-security-groups \
  --filters "Name=tag:Name,Values=kubernetes-master-sg" \
  --query 'SecurityGroups[0].GroupId' \
  --region ap-southeast-1 \
  --output text)

# Allow inbound on port 6443 (replace 0.0.0.0/0 with specific IP if possible)
aws ec2 authorize-security-group-ingress \
  --group-id $K8S_SG \
  --protocol tcp \
  --port 6443 \
  --cidr 0.0.0.0/0 \
  --region ap-southeast-1

# Verify
aws ec2 describe-security-groups \
  --group-ids $K8S_SG \
  --region ap-southeast-1 \
  --query 'SecurityGroups[0].IpPermissions'
```

---

## Step 6: Test the Connection

```bash
# Test from GitHub Actions - push to main
git push origin main

# Monitor the workflow in GitHub Actions tab
# It should now successfully connect to Kubernetes!
```

---

## Verification Commands

```bash
# Test locally that kubeconfig works
kubectl cluster-info
kubectl get nodes
kubectl get all -n novapay

# Should all work without timeout errors
```

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Still getting timeout | Check security group allows port 6443 from 0.0.0.0/0 |
| Certificate errors | Verify TLS cert matches public endpoint DNS/IP |
| Connection refused | Public IP/DNS is not routing to Kubernetes API |

---

## Summary

✅ Created public endpoint (NLB or Elastic IP)
✅ Updated kubeconfig with public address
✅ Encoded kubeconfig to base64
✅ Added KUBE_CONFIG_DATA GitHub secret
✅ Updated security group to allow inbound 6443
✅ Tested connectivity

**Next:** Push your code and GitHub Actions should deploy successfully!
