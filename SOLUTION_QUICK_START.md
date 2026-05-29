# 🚀 Quick Start: Pick Your Kubernetes Connectivity Solution

Choose **ONE** solution that best fits your infrastructure:

---

## 📊 Quick Comparison

| | **Solution 1** | **Solution 2** | **Solution 3** |
|---|---|---|---|
| **Name** | Public Endpoint | Self-Hosted Runner | Security Group |
| **Time** | 5 min ⚡ | 15 min | 10 min |
| **Complexity** | Easy ⭐ | Medium ⭐⭐ | Medium ⭐⭐ |
| **Cost** | $0-20 (NLB) | $0 (EC2 running) | $0 |
| **Speed** | ✅ Fast | ✅✅ Very Fast | ✅ Fast |
| **Security** | ⚠️ Public API | ✅✅ Private VPC | ⚠️ Firewall only |
| **Requires** | Public IP/DNS | EC2 in VPC | AWS CLI access |

---

## 🎯 Which Solution for YOU?

### **Choose Solution 1 if:**
- ✅ You want the **simplest setup**
- ✅ You have/can create a **public IP or AWS NLB**
- ✅ You're okay with Kubernetes API exposed to public internet (with firewall)
- ✅ Quick proof-of-concept needed

**→ See: [SOLUTION_1_PUBLIC_ENDPOINT.md](SOLUTION_1_PUBLIC_ENDPOINT.md)**

---

### **Choose Solution 2 if:**
- ✅ You have **EC2 instances in the same VPC**
- ✅ You want **fastest deployments** (no latency)
- ✅ You want **most secure setup** (private API stays private)
- ✅ You're deploying to **production**

**→ See: [SOLUTION_2_SELF_HOSTED_RUNNER.md](SOLUTION_2_SELF_HOSTED_RUNNER.md)**

---

### **Choose Solution 3 if:**
- ✅ You **already have a public endpoint** but connection fails
- ✅ You want to **avoid self-hosted complexity**
- ✅ You need **quick firewall fix**
- ✅ You're okay with public access to API port 6443

**→ See: [SOLUTION_3_SECURITY_GROUP.md](SOLUTION_3_SECURITY_GROUP.md)**

---

## ⚡ Quick Steps (All Solutions)

1. **Pick ONE solution above** ↑
2. **Follow the detailed guide** for that solution
3. **Update GitHub Secret** if needed (KUBE_CONFIG_DATA)
4. **Update workflow** if using Solution 2 (change `runs-on: ubuntu-latest` to `runs-on: self-hosted`)
5. **Push code**: `git push origin main`
6. **Monitor**: Watch GitHub Actions workflow for success ✅

---

## 📝 Implementation Checklist

### Solution 1: Public Endpoint
- [ ] Create public IP or AWS NLB for Kubernetes API
- [ ] Update kubeconfig: `kubectl config set-cluster kubernetes --server=https://YOUR_PUBLIC:6443`
- [ ] Test locally: `kubectl cluster-info`
- [ ] Encode kubeconfig: `cat ~/.kube/config | base64 -w 0`
- [ ] Add GitHub Secret: `KUBE_CONFIG_DATA`
- [ ] Update security group: Allow inbound 6443
- [ ] Push code: `git push origin main`

### Solution 2: Self-Hosted Runner
- [ ] Launch EC2 instance in same VPC as Kubernetes
- [ ] Install GitHub Actions runner on EC2
- [ ] Register runner with GitHub
- [ ] Update workflow: `runs-on: self-hosted`
- [ ] Verify runner shows "Idle" in GitHub Settings
- [ ] Test kubectl access: `kubectl cluster-info`
- [ ] Push code: `git push origin main`

### Solution 3: Security Group
- [ ] Find Kubernetes security group ID: `sg-xxxxx`
- [ ] Allow inbound TCP 6443: `aws ec2 authorize-security-group-ingress ...`
- [ ] Verify rule added: `aws ec2 describe-security-groups --group-ids sg-xxxxx`
- [ ] Test connectivity: `kubectl cluster-info`
- [ ] Push code: `git push origin main`

---

## 🔍 Verify Solution Works

After implementing your chosen solution:

```bash
# Test locally
kubectl cluster-info
kubectl get nodes
kubectl get all -n novapay

# All should work without timeout errors ✅

# Push to trigger GitHub Actions
git push origin main

# Monitor workflow in GitHub Actions tab
# You should see: ✅ Deploy successful
```

---

## ❓ FAQ

**Q: Which solution is recommended?**
A: For production: **Solution 2 (Self-Hosted Runner)** - fastest & most secure

**Q: Can I switch solutions later?**
A: Yes! Just implement a different one and update the workflow

**Q: Which solution is cheapest?**
A: **Solution 3** (free) or **Solution 1** ($20/month NLB) or **Solution 2** (EC2 running cost)

**Q: What if none of these work?**
A: See [KUBERNETES_CONNECTIVITY_FIX.md](KUBERNETES_CONNECTIVITY_FIX.md) for detailed troubleshooting

---

## 🚀 Next Steps

1. **Read the guide for your chosen solution** (links above)
2. **Follow all steps in that guide**
3. **Come back when ready to update workflow files**
4. **I'll help finalize the deployment**

**Which solution would you like to implement?** 👇
