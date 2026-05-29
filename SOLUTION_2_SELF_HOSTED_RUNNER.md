# Solution 2: Use Self-Hosted GitHub Actions Runner

## Overview
Run GitHub Actions workflow inside your VPC on a self-hosted runner, which can access private Kubernetes API (172.31.47.137).

---

## Step 1: Prepare EC2 Instance for Runner

Choose an EC2 instance in the **same VPC and subnet** as your Kubernetes cluster.

```bash
# SSH into your EC2 instance (in same VPC as K8s)
ssh -i your-key.pem ec2-user@10.0.1.50

# Update system
sudo yum update -y
sudo yum install -y git curl docker

# Start Docker
sudo systemctl start docker
sudo usermod -aG docker $(whoami)

# Create runner directory
mkdir -p ~/actions-runner
cd ~/actions-runner
```

---

## Step 2: Download and Configure GitHub Actions Runner

```bash
# Get latest runner version from:
# https://github.com/actions/runner/releases

RUNNER_VERSION="2.45.0"

# Download runner
curl -o actions-runner-linux-x64-${RUNNER_VERSION}.tar.gz \
  https://github.com/actions/runner/releases/download/v${RUNNER_VERSION}/actions-runner-linux-x64-${RUNNER_VERSION}.tar.gz

# Extract
tar xzf actions-runner-linux-x64-${RUNNER_VERSION}.tar.gz

# Get registration token from GitHub
# 1. Go to repo Settings → Actions → Runners
# 2. Click "New self-hosted runner"
# 3. Copy the token
GITHUB_TOKEN="your_token_here"

# Configure runner
./config.sh \
  --url https://github.com/Devin471/Deploy-Zero-Downtime-CI-CD-Pipeline-With-Compliance-Gates-For-Banking-Application \
  --token $GITHUB_TOKEN \
  --name k8s-runner-1 \
  --work ~/actions-runner/_work \
  --labels k8s,docker

# Verify config
ls -la ~/actions-runner
```

---

## Step 3: Install and Start Runner as Service

```bash
# Install as systemd service
cd ~/actions-runner
sudo ./svc.sh install

# Start the service
sudo ./svc.sh start

# Check status
sudo ./svc.sh status
systemctl status actions-runner

# View logs
sudo journalctl -u actions-runner -f
```

---

## Step 4: Verify Runner is Ready

```bash
# Runner should appear in GitHub repo Settings → Actions → Runners
# Status should show: "Idle"

# SSH into runner and test connectivity
ssh -i your-key.pem ec2-user@10.0.1.50
kubectl cluster-info
kubectl get nodes
# Should work without timeout!
```

---

## Step 5: Update GitHub Workflow to Use Self-Hosted Runner

Replace the `ubuntu-latest` runner with `self-hosted`:

```yaml
# In .github/workflows/deploy.yml

# OLD:
# deploy-kubernetes:
#   runs-on: ubuntu-latest

# NEW:
  deploy-kubernetes:
    runs-on: self-hosted
```

Or with labels for more control:

```yaml
  deploy-kubernetes:
    runs-on: [self-hosted, k8s, docker]
```

---

## Step 6: Update kubeconfig Secret (Optional)

If your kubeconfig uses private IPs, you can simplify it since runner is in VPC:

```bash
# On runner EC2 instance, copy kubeconfig
cat ~/.kube/config | base64 -w 0

# Add to GitHub Secrets (same as before)
# Settings → Secrets and variables → Actions → KUBE_CONFIG_DATA
```

---

## Step 7: Test Deployment

```bash
# Push code to trigger workflow
git push origin main

# Monitor in GitHub Actions
# Workflow should now deploy successfully!
```

---

## Management Commands

```bash
# SSH into runner instance
ssh -i your-key.pem ec2-user@10.0.1.50

# Check runner status
sudo systemctl status actions-runner
sudo journalctl -u actions-runner -n 50

# Restart runner
sudo ./svc.sh stop
sudo ./svc.sh start

# View active workflows
cd ~/actions-runner/_work
ls -la

# Monitor resource usage
top
docker ps
kubectl get all -n novapay
```

---

## Advantages of Self-Hosted Runner

✅ Access to private Kubernetes API (no timeout errors)
✅ Faster deployments (EC2 instance closer to resources)
✅ Lower AWS API charges (no egress to public GitHub runners)
✅ Full control over environment (pre-installed tools)
✅ Can run multiple runners for parallelization

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Runner won't start | Check `~/.actions-runner/.runner` file permissions |
| Workflow doesn't find runner | Verify runner status is "Idle" in GitHub Settings |
| Kubernetes timeout | Verify EC2 runner is in same VPC/security group as K8s |
| Permission denied | Run `sudo systemctl restart actions-runner` |

---

## Cleanup (if needed)

```bash
# Remove runner from GitHub
cd ~/actions-runner
./config.sh remove --token $GITHUB_TOKEN

# Stop service
sudo ./svc.sh stop
sudo ./svc.sh uninstall

# Remove directory
cd ~
rm -rf ~/actions-runner
```

---

## Summary

✅ EC2 instance ready with Docker
✅ GitHub Actions runner installed and running
✅ Runner visible in GitHub Settings
✅ Workflow updated to use `runs-on: self-hosted`
✅ Kubernetes connectivity working from runner

**Next:** Push your code and watch deployment succeed!
