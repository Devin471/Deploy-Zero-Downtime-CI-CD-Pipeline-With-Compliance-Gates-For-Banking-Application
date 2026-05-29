# Solution 3: Open Security Group for Public GitHub Runners

## Overview
Keep private Kubernetes API (172.31.47.137) but **open firewall** to allow GitHub Actions public runners to connect.

This involves:
1. Creating a bastion/proxy tunnel OR
2. Opening security group to GitHub runner IP ranges

---

## Option A: Allow GitHub Runner IPs to Kubernetes Security Group

### Step 1: Identify Your Kubernetes Security Group

```bash
# Find the security group for your K8s master node
aws ec2 describe-instances \
  --filters "Name=tag:Name,Values=kubernetes-master" \
  --query 'Reservations[0].Instances[0].SecurityGroups[0].GroupId' \
  --region ap-southeast-1

# Example output: sg-0a1b2c3d4e5f6g7h8
K8S_SG_ID="sg-0a1b2c3d4e5f6g7h8"
```

### Step 2: Get GitHub Actions Runner IP Ranges

```bash
# GitHub publishes their IP ranges in JSON format
curl -s https://api.github.com/meta | jq '.actions'

# Example output:
# [
#   "140.82.112.0/20",
#   "143.55.64.0/20"
# ]

# Or allow all (less secure):
GITHUB_CIDR="0.0.0.0/0"
```

### Step 3: Add Security Group Rule

```bash
# Allow GitHub Actions runners to access Kubernetes API
aws ec2 authorize-security-group-ingress \
  --group-id $K8S_SG_ID \
  --protocol tcp \
  --port 6443 \
  --cidr 0.0.0.0/0 \
  --region ap-southeast-1

# If you have specific GitHub IPs:
# aws ec2 authorize-security-group-ingress \
#   --group-id $K8S_SG_ID \
#   --protocol tcp \
#   --port 6443 \
#   --cidr 140.82.112.0/20 \
#   --region ap-southeast-1

# Verify rule added
aws ec2 describe-security-groups \
  --group-ids $K8S_SG_ID \
  --query 'SecurityGroups[0].IpPermissions' \
  --region ap-southeast-1
```

---

## Option B: Use SSH Tunnel / Bastion Host

If you want to be more secure and not open 6443 to public internet:

### Step 1: Create Bastion Instance

```bash
# Launch bastion/jump host EC2 instance in public subnet
aws ec2 run-instances \
  --image-id ami-0c55b159cbfafe1f0 \
  --instance-type t3.micro \
  --key-name your-key-pair \
  --security-group-ids sg-public-bastion \
  --subnet-id subnet-public \
  --region ap-southeast-1
```

### Step 2: Update kubeconfig to Use Bastion Tunnel

```bash
# Install SSM Session Manager plugin on bastion
sudo yum install -y session-manager-plugin

# Create SSH tunnel through bastion
ssh -i your-key.pem \
  -L 6443:172.31.47.137:6443 \
  -N ec2-user@<bastion-public-ip>

# In new terminal, update kubeconfig
kubectl config set-cluster kubernetes \
  --server=https://localhost:6443

# Test
kubectl cluster-info
```

### Step 3: Store Tunnel Command in GitHub Actions

```yaml
# In .github/workflows/deploy.yml
- name: Create SSH tunnel to Kubernetes API
  run: |
    mkdir -p ~/.ssh
    echo "${{ secrets.BASTION_SSH_KEY }}" > ~/.ssh/id_rsa
    chmod 600 ~/.ssh/id_rsa
    
    # Create tunnel in background
    ssh -i ~/.ssh/id_rsa \
      -L 6443:172.31.47.137:6443 \
      -N -f ec2-user@${{ secrets.BASTION_IP }}
    
    sleep 2  # Wait for tunnel to establish

- name: Deploy to Kubernetes
  run: |
    kubectl cluster-info
    kubectl apply -f k8s/
```

---

## Option C: Use AWS VPN or Direct Connect

For enterprise environments:

```bash
# AWS Site-to-Site VPN
# Connects GitHub to your VPC
# See: https://docs.aws.amazon.com/vpn/latest/s2svpn/

# AWS Direct Connect
# Dedicated network connection
# See: https://docs.aws.amazon.com/directconnect/
```

---

## Step 4: Keep kubeconfig Pointing to Private IP

```bash
# Your kubeconfig can stay with private IP
# IF security group now allows inbound 6443 from GitHub runners

# Verify kubeconfig has:
# server: https://172.31.47.137:6443

# Check connectivity
kubectl cluster-info
```

---

## Step 5: Test GitHub Actions Deployment

```bash
# Push code
git push origin main

# Check GitHub Actions workflow
# Should now connect to Kubernetes API successfully!
```

---

## Security Considerations

### Best Practices
```bash
# ✅ DO: Restrict to GitHub IP ranges only
aws ec2 authorize-security-group-ingress \
  --group-id sg-xxxxx \
  --protocol tcp --port 6443 \
  --cidr 140.82.112.0/20

# ❌ AVOID: Allowing 0.0.0.0/0 (allows anyone)
# Only if necessary for testing, then remove

# ✅ DO: Use bastion/tunnel for production
# ✅ DO: Rotate credentials regularly
# ✅ DO: Monitor API server logs for suspicious access
```

### Monitor Access

```bash
# View Kubernetes API server logs
kubectl logs -n kube-system -l component=kube-apiserver --tail=100

# View security group changes
aws ec2 describe-security-group-changes \
  --group-id sg-xxxxx \
  --region ap-southeast-1
```

---

## Comparison of Options

| Option | Security | Complexity | Cost | Speed |
|--------|----------|-----------|------|-------|
| Open 0.0.0.0/0 | ⚠️ Low | ⭐ Easy | Free | ⚡ Fast |
| Allow GitHub IPs only | ✅ Medium | ⭐⭐ Medium | Free | ⚡ Fast |
| SSH Bastion Tunnel | ✅✅ High | ⭐⭐⭐ Hard | Low | 🐢 Slower |
| VPN / Direct Connect | ✅✅✅ Enterprise | ⭐⭐⭐⭐ Complex | $$ | ⚡ Very Fast |

---

## Summary

✅ Identified Kubernetes security group
✅ Allowed inbound TCP 6443 (choose option A, B, or C)
✅ Verified security group rule applied
✅ Tested connectivity from GitHub Actions

**Next:** Push your code and watch deployment succeed!

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Still timeout | Verify rule actually added: `aws ec2 describe-security-groups --group-ids sg-xxxxx` |
| Tunnel won't establish | Check bastion instance is running: `aws ec2 describe-instances` |
| Connection refused | Port 6443 might be wrong, verify with: `netstat -tlnp \| grep 6443` |

