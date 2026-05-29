# 🔗 Fix Kubernetes Connectivity Error

## Problem
GitHub Actions workflow fails with:
```
dial tcp 172.31.47.137:6443: i/o timeout
Unable to connect to the server
```

## Root Cause
Your kubeconfig uses a **private IP address** (172.31.47.137) that GitHub Actions runners cannot reach. GitHub runners are on the public internet and cannot access VPC-private addresses.

---

## ⚡ Quick Fixes (Choose ONE)

### **Option 1: Use Public Kubernetes API Endpoint (FASTEST)**

Update your kubeconfig to use a public-facing endpoint instead of the private IP:

```bash
# 1. Check current server endpoint
kubectl config view --minify | grep server

# Output will show: server: https://172.31.47.137:6443 (WRONG)
# Need to change to a public address

# 2. Find your Kubernetes API endpoint
# If using AWS:
kubectl get endpoints kubernetes -n default
# or
aws ec2 describe-security-groups --group-ids <master-sg-id> --query 'SecurityGroups[0].IpPermissions'

# 3. Update kubeconfig with public IP/DNS
kubectl config set-cluster kubernetes --server=https://YOUR_PUBLIC_IP:6443
# or use AWS Network Load Balancer:
kubectl config set-cluster kubernetes --server=https://your-nlb-dns.elb.ap-southeast-1.amazonaws.com:6443

# 4. Verify update
kubectl config view --minify

# 5. Encode updated kubeconfig
cat ~/.kube/config | base64 -w 0
# Copy the entire output

# 6. Update GitHub Secret
# Go to: Repository Settings → Secrets and variables → Actions
# Edit KUBE_CONFIG_DATA and paste the new base64 value

# 7. Re-run workflow
```

---

### **Option 2: Use Self-Hosted GitHub Actions Runner (BEST for security)**

Run GitHub Actions runner inside your VPC so it has network access to the private Kubernetes API:

```bash
# On an EC2 instance in the same VPC:

# 1. Download GitHub Actions Runner
mkdir actions-runner && cd actions-runner
curl -o actions-runner-linux-x64-2.45.0.tar.gz https://github.com/actions/runner/releases/download/v2.45.0/actions-runner-linux-x64-2.45.0.tar.gz
tar xzf actions-runner-linux-x64-2.45.0.tar.gz

# 2. Configure runner
./config.sh --url https://github.com/Devin471/Deploy-Zero-Downtime-CI-CD-Pipeline-With-Compliance-Gates-For-Banking-Application --token <your-token>

# 3. Install and run
sudo ./svc.sh install
sudo ./svc.sh start

# 4. Update workflow to use self-hosted runner
# Edit .github/workflows/deploy.yml:
# Change: runs-on: ubuntu-latest
# To: runs-on: self-hosted
```

---

### **Option 3: Use AWS SSM Session Manager (SECURE TUNNEL)**

Create a secure tunnel to your Kubernetes API:

```bash
# 1. Install AWS Session Manager plugin
# Linux: https://docs.aws.amazon.com/systems-manager/latest/userguide/session-manager-working-with-install-plugin.html

# 2. Set up tunnel in kubeconfig
aws ec2-instance-connect send-ssh-public-key \
  --os-user ec2-user \
  --ssh-public-key file://~/.ssh/id_rsa.pub \
  --availability-zone ap-southeast-1a \
  --instance-id i-1234567890abcdef0

# 3. Create bastion host entry in kubeconfig
# See AWS documentation for details

# 4. Use bastion for kubectl commands
```

---

## ✅ Verification

After fixing, test connectivity:

```bash
# Manually test
kubectl cluster-info
kubectl get nodes
kubectl get pods -n novapay

# GitHub Actions will automatically retry on next push
```

---

## 📝 Prevention

When setting up Kubernetes for CI/CD:

1. **Always expose Kubernetes API publicly** (with security restrictions)
   ```bash
   # AWS Security Group: Allow port 6443 from GitHub runners IPs
   aws ec2 authorize-security-group-ingress \
     --group-id sg-xxxxxxxx \
     --protocol tcp --port 6443 \
     --cidr 0.0.0.0/0  # Restrict to specific IPs in production
   ```

2. **Use AWS Network Load Balancer** for high availability:
   ```bash
   # Routes to private K8s API endpoint
   # Exposes public DNS/IP
   ```

3. **Use Kubernetes API server cert rotation** to keep kubeconfig updated

---

## 🆘 Still Not Working?

Check these:

```bash
# 1. Verify kubeconfig syntax
kubectl config view

# 2. Test connectivity manually
curl -k https://YOUR_KUBERNETES_API:6443/api

# 3. Check security groups allow inbound 6443
aws ec2 describe-security-groups --group-ids sg-xxxxxxxx

# 4. Verify GitHub Actions secret is properly base64 encoded
echo $KUBE_CONFIG_DATA | base64 --decode | head

# 5. Check GitHub Actions runner IP has access
# Get runner IP: https://api.github.com/repos/YOUR_ORG/YOUR_REPO/actions/runners
```

---

## 🚀 Next Steps

1. Choose and apply one of the 3 options above
2. Re-run the workflow: `git push origin main`
3. Monitor: GitHub Actions → Your Workflow → Logs
4. Verify deployment: `kubectl get all -n novapay`

**Time to fix: 5-15 minutes** ⚡
