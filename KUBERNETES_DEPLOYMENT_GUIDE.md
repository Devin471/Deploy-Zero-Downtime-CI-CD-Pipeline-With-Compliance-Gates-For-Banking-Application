# NovaPay Digital Bank - Kubernetes Deployment Guide

## 📋 Overview

This guide provides complete instructions for deploying NovaPay Digital Bank to a Kubernetes cluster using production-grade configurations and best practices for enterprise banking applications.

**Platform Details:**
- **Frontend:** React 18 + NGINX
- **Backend:** Spring Boot 3.2.0 (Java 21)
- **Database:** PostgreSQL 15
- **Orchestration:** Kubernetes (kubeadm)
- **Cloud:** AWS EC2 (ap-southeast-1)
- **Container Registry:** AWS ECR
- **Ingress:** NGINX Ingress Controller
- **CI/CD:** GitHub Actions

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    AWS EC2 (ap-southeast-1)                 │
│                    kubeadm Kubernetes Cluster                │
└─────────────────────────────────────────────────────────────┘
        │
        ├─── NGINX Ingress Controller ───────┐
        │                                      │
        ├─── novapay Namespace ───────────────┤
        │                                      │
        ├─ Frontend Pods (2x React)            │
        │  └─ NGINX Reverse Proxy              │
        │  └─ Health Check: /health            │
        │  └─ Port: 80                         │
        │                                      │
        ├─ Backend Pods (2x Spring Boot)       │
        │  └─ REST API                         │
        │  └─ Health Check: /api/health        │
        │  └─ Port: 8080                       │
        │                                      │
        ├─ PostgreSQL StatefulSet (1x)         │
        │  └─ Database: novapay                │
        │  └─ Port: 5432                       │
        │  └─ Volume: 50Gi PersistentVolume    │
        │                                      │
        └─── Services & ConfigMaps ───────────┘
```

---

## 📦 Prerequisites

### 1. Kubernetes Cluster
```bash
# kubeadm cluster with at least:
# - 3 master nodes
# - 2 worker nodes
# - Kubernetes v1.28+

kubectl version
kubectl cluster-info
```

### 2. NGINX Ingress Controller
```bash
# Install NGINX Ingress Controller
helm repo add ingress-nginx https://kubernetes.github.io/ingress-nginx
helm repo update
helm install ingress-nginx ingress-nginx/ingress-nginx \
  --namespace ingress-nginx \
  --create-namespace \
  --set controller.service.type=LoadBalancer
```

### 3. cert-manager (Optional but recommended for SSL/TLS)
```bash
# Install cert-manager for automatic SSL certificates
helm repo add jetstack https://charts.jetstack.io
helm repo update
helm install cert-manager jetstack/cert-manager \
  --namespace cert-manager \
  --create-namespace \
  --set installCRDs=true
```

### 4. AWS Credentials
- AWS IAM User with ECR push/pull permissions
- AWS ECR repositories created:
  - `731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend`
  - `731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-frontend`

### 5. Docker Images in ECR
- Both backend and frontend images should be pushed to AWS ECR
- Images should have tags: `latest`, commit SHA, and version-specific

---

## 🔐 GitHub Secrets Configuration

Add the following secrets to your GitHub repository:

| Secret Name | Description | Example |
|---|---|---|
| `AWS_ROLE_TO_ASSUME` | AWS IAM Role ARN for assume role | `arn:aws:iam::731872836867:role/github-actions-role` |
| `AWS_REGION` | AWS Region | `ap-southeast-1` |
| `KUBE_CONFIG_DATA` | Base64-encoded kubeconfig file | `LS0tLS1CRUdJTi... (base64)` |
| `ECR_REGISTRY` | AWS ECR Registry URL | `731872836867.dkr.ecr.ap-southeast-1.amazonaws.com` |
| `POSTGRES_PASSWORD` | PostgreSQL Password | `secure_password_here` |
| `JWT_SECRET` | JWT Secret Key | `generated_secret_key` |

### Generate GitHub Secrets

**1. Encode kubeconfig:**
```bash
cat ~/.kube/config | base64 -w 0 > kube_config_b64.txt
# Copy content to KUBE_CONFIG_DATA secret
```

**2. Generate secure passwords:**
```bash
# PostgreSQL password
openssl rand -base64 32

# JWT secret
openssl rand -base64 32
```

**3. AWS IAM Role for GitHub Actions:**
```bash
# Create trust policy
cat > trust-policy.json << EOF
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Federated": "arn:aws:iam::731872836867:oidc-provider/token.actions.githubusercontent.com"
      },
      "Action": "sts:AssumeRoleWithWebIdentity",
      "Condition": {
        "StringEquals": {
          "token.actions.githubusercontent.com:aud": "sts.amazonaws.com",
          "token.actions.githubusercontent.com:sub": "repo:YOUR_ORG/novapay-deployment:ref:refs/heads/main"
        }
      }
    }
  ]
}
EOF

# Create IAM role
aws iam create-role \
  --role-name github-actions-role \
  --assume-role-policy-document file://trust-policy.json
```

---

## 🚀 Deployment Steps

### Step 1: Prepare Configuration Files

Edit the Kubernetes manifests in `k8s/` directory:

**k8s/secrets.yaml** - Update with your secrets
```bash
# Generate base64 values
echo -n "your_password" | base64

# Update the file with actual secrets
```

**k8s/ingress.yaml** - Update domain names
```yaml
# Replace 'novapay.example.com' with your actual domain
# Configure SSL certificates if needed
```

### Step 2: Manual Deployment (Optional)

If you want to deploy without GitHub Actions:

```bash
# Set AWS credentials
export AWS_ACCESS_KEY_ID=your_key
export AWS_SECRET_ACCESS_KEY=your_secret
export AWS_REGION=ap-southeast-1

# Login to ECR
aws ecr get-login-password --region ap-southeast-1 | \
  docker login --username AWS --password-stdin 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com

# Build and push images
docker-compose -f docker-compose.prod.yml build
docker tag novapay-backend:latest 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:latest
docker tag novapay-frontend:latest 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-frontend:latest

docker push 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:latest
docker push 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-frontend:latest

# Configure kubectl
export KUBECONFIG=~/.kube/config

# Apply manifests
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/postgres.yaml
sleep 15
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/ingress.yaml

# Verify deployment
kubectl get all -n novapay
```

### Step 3: Automated Deployment with GitHub Actions

1. Push code to main branch:
```bash
git add .
git commit -m "Kubernetes deployment configuration"
git push origin main
```

2. GitHub Actions will automatically:
   - Build Docker images
   - Push to AWS ECR
   - Deploy to Kubernetes cluster
   - Verify pod health
   - Display ingress URL

---

## ✅ Verification Commands

### Check Namespace
```bash
# Verify namespace was created
kubectl get namespace novapay

# Get namespace details
kubectl describe namespace novapay
```

### Check Deployments
```bash
# List all deployments
kubectl get deployments -n novapay

# Detailed deployment status
kubectl describe deployment backend -n novapay
kubectl describe deployment frontend -n novapay

# Deployment events
kubectl get events -n novapay --sort-by='.lastTimestamp'
```

### Check Pods
```bash
# List all running pods
kubectl get pods -n novapay -o wide

# Pod details with resource usage
kubectl top pods -n novapay

# Pod logs for backend
kubectl logs -n novapay -l app=novapay-api -c backend-api --tail=100

# Pod logs for frontend
kubectl logs -n novapay -l app=novapay-web -c frontend --tail=100

# Real-time pod logs
kubectl logs -f -n novapay -l app=novapay-api -c backend-api

# Previous pod logs (if crashed)
kubectl logs -n novapay <pod-name> -c <container-name> --previous
```

### Check Services
```bash
# List all services
kubectl get svc -n novapay -o wide

# Service details
kubectl describe svc backend-service -n novapay
kubectl describe svc frontend-service -n novapay

# Get service endpoints
kubectl get endpoints -n novapay
```

### Check Ingress
```bash
# List ingress resources
kubectl get ingress -n novapay -o wide

# Ingress details
kubectl describe ingress novapay-ingress -n novapay

# Get external IP/hostname
kubectl get ingress novapay-ingress -n novapay -o jsonpath='{.status.loadBalancer.ingress[0]}'

# Ingress events
kubectl get events -n novapay --field-selector involvedObject.kind=Ingress
```

### Check Database
```bash
# Check PostgreSQL pod status
kubectl get pods -n novapay -l app=novapay-database

# PostgreSQL logs
kubectl logs -n novapay postgres-0 -c postgres

# Connect to PostgreSQL pod
kubectl exec -it -n novapay postgres-0 -- psql -U novapay -d novapay

# Inside PostgreSQL:
# \dt  - list tables
# \l  - list databases
# SELECT * FROM accounts;
```

### Health Checks
```bash
# Test backend health endpoint
kubectl run curl-test --image=curlimages/curl:latest --rm -i --restart=Never -n novapay -- \
  curl -v http://backend-service:8080/api/health

# Test frontend health endpoint
kubectl run curl-test --image=curlimages/curl:latest --rm -i --restart=Never -n novapay -- \
  curl -v http://frontend-service:80/health

# Port forward to local machine
kubectl port-forward svc/backend-service 8080:8080 -n novapay
# Now access: http://localhost:8080/api/health

kubectl port-forward svc/frontend-service 3000:80 -n novapay
# Now access: http://localhost:3000
```

### Resource Usage
```bash
# Check resource usage of all pods
kubectl top pods -n novapay

# Check node resource usage
kubectl top nodes

# Check resource requests vs usage
kubectl describe nodes | grep -A 5 "Allocated resources"
```

---

## 🔄 Deployment Update Procedures

### Rolling Update
```bash
# Update image for backend (triggers rolling update)
kubectl set image deployment/backend \
  backend-api=731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:v2.0 \
  -n novapay

# Monitor rollout progress
kubectl rollout status deployment/backend -n novapay --timeout=5m

# View rollout history
kubectl rollout history deployment/backend -n novapay

# Rollback to previous version
kubectl rollout undo deployment/backend -n novapay

# Rollback to specific revision
kubectl rollout undo deployment/backend --to-revision=1 -n novapay
```

### Force Rollout
```bash
# Force restart all pods for backend
kubectl rollout restart deployment/backend -n novapay

# Force restart all pods for frontend
kubectl rollout restart deployment/frontend -n novapay

# Wait for rollout to complete
kubectl rollout status deployment/backend -n novapay --timeout=5m
kubectl rollout status deployment/frontend -n novapay --timeout=5m
```

### Scale Deployments
```bash
# Scale backend to 3 replicas
kubectl scale deployment backend --replicas=3 -n novapay

# Scale frontend to 3 replicas
kubectl scale deployment frontend --replicas=3 -n novapay

# Monitor scaling
kubectl get pods -n novapay -l app=novapay-api
```

---

## 🐛 Troubleshooting Guide

### Issue: Pods stuck in Pending state

**Cause:** Insufficient resources or node affinity issues

**Solution:**
```bash
# Check pod events
kubectl describe pod <pod-name> -n novapay

# Check node resources
kubectl top nodes
kubectl describe nodes

# If affinity is the issue, reduce pod anti-affinity weight in k8s/backend.yaml or k8s/frontend.yaml
```

### Issue: ImagePullBackOff error

**Cause:** ECR credentials not configured or image doesn't exist

**Solution:**
```bash
# Verify ECR credentials
kubectl get secret docker-registry-credentials -n novapay -o yaml

# Re-create secret
aws ecr get-login-password --region ap-southeast-1 | \
  kubectl create secret docker-registry ecr-credentials \
  --docker-server=731872836867.dkr.ecr.ap-southeast-1.amazonaws.com \
  --docker-username=AWS \
  --docker-password-stdin \
  -n novapay

# Patch deployment to use new secret
kubectl patch serviceaccount default -p '{"imagePullSecrets": [{"name": "ecr-credentials"}]}' -n novapay

# Restart pods
kubectl rollout restart deployment/backend -n novapay
kubectl rollout restart deployment/frontend -n novapay
```

### Issue: Backend pods failing to connect to PostgreSQL

**Cause:** Database not ready or connection string incorrect

**Solution:**
```bash
# Verify PostgreSQL pod is running
kubectl get pods -n novapay -l app=novapay-database

# Check PostgreSQL logs
kubectl logs -n novapay postgres-0

# Test connectivity from backend pod
kubectl exec -it <backend-pod-name> -n novapay -- \
  curl -v http://postgres-service:5432

# Verify environment variables
kubectl exec -it <backend-pod-name> -n novapay -- env | grep SPRING_DATASOURCE

# Check secrets
kubectl get secrets -n novapay postgres-credentials -o yaml
```

### Issue: Health checks failing

**Cause:** Application not ready or endpoint not responding

**Solution:**
```bash
# Check pod logs
kubectl logs -n novapay <pod-name> -c <container-name>

# Port forward and test manually
kubectl port-forward pod/<pod-name> 8080:8080 -n novapay
curl http://localhost:8080/api/health

# Increase initial delay and timeout
# Edit k8s/backend.yaml or k8s/frontend.yaml and adjust:
# livenessProbe.initialDelaySeconds = 120
# readinessProbe.initialDelaySeconds = 60

# Apply changes
kubectl apply -f k8s/backend.yaml
```

### Issue: Ingress not getting External IP

**Cause:** LoadBalancer not provisioned or NGINX Ingress not installed

**Solution:**
```bash
# Verify NGINX Ingress Controller is running
kubectl get pods -n ingress-nginx

# Check ingress controller service
kubectl get svc -n ingress-nginx

# Manually configure if needed (for bare metal)
# Edit k8s/ingress.yaml and change:
# spec.type from LoadBalancer to NodePort
# Get node IP and port:
kubectl get svc novapay-ingress -n novapay
# Access via: http://<node-ip>:<node-port>
```

### Issue: Database migration failing

**Cause:** Schema doesn't exist or permissions issue

**Solution:**
```bash
# Connect to PostgreSQL
kubectl exec -it -n novapay postgres-0 -- psql -U novapay -d novapay

# Check schema
\dn
\dt novapay.*

# Manually initialize schema from ConfigMap
kubectl get configmap postgres-init-config -n novapay -o jsonpath='{.data.init\.sql}' | \
  kubectl exec -i -n novapay postgres-0 -- psql -U novapay -d novapay
```

### Issue: Out of disk space

**Cause:** Logs or PersistentVolume full

**Solution:**
```bash
# Check disk usage
kubectl exec -it -n novapay postgres-0 -- df -h

# Clean logs
kubectl exec -it -n novapay postgres-0 -- rm -rf /var/log/postgresql/*

# Expand PersistentVolume (if supported by storage class)
kubectl patch pvc postgres-pvc -n novapay -p '{"spec":{"resources":{"requests":{"storage":"100Gi"}}}}'
```

---

## 🔒 Security Best Practices

### 1. Pod Security Policies
```bash
# Verify non-root containers
kubectl get pods -n novapay -o jsonpath='{range .items[*]}{.metadata.name}{"\t"}{.spec.containers[0].securityContext.runAsUser}{"\n"}{end}'

# Should show: backend-api 1000, frontend 101, postgres 999
```

### 2. Network Policies
```bash
# Verify network policies are applied
kubectl get networkpolicies -n novapay

# Test network isolation
kubectl run test-pod --image=busybox:latest --rm -i --restart=Never -n novapay -- \
  ping frontend-service
```

### 3. Secrets Management
```bash
# Don't view secrets in plain text
# WRONG: kubectl get secret jwt-secret -n novapay -o yaml
# RIGHT: kubectl get secret jwt-secret -n novapay -o jsonpath='{.data.secret}' | base64 --decode

# Use external secrets in production
# - AWS Secrets Manager
# - HashiCorp Vault
# - Azure Key Vault
```

### 4. RBAC (Role-Based Access Control)
```bash
# Verify RBAC is enabled
kubectl api-versions | grep rbac

# Check service account permissions
kubectl get rolebindings,clusterrolebindings -n novapay
```

---

## 📊 Monitoring and Logging

### Prometheus Metrics (Future)
```bash
# Install Prometheus
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm install prometheus prometheus-community/kube-prometheus-stack \
  -n monitoring \
  --create-namespace
```

### Grafana Dashboard (Future)
```bash
# Install Grafana
helm repo add grafana https://grafana.github.io/helm-charts
helm install grafana grafana/grafana \
  -n monitoring \
  --create-namespace
```

### Log Aggregation (Future)
```bash
# Install ELK Stack or Loki
# For now, use kubectl logs
```

---

## 🔄 Continuous Deployment Strategy

### Blue-Green Deployment
```bash
# Deploy new version to "green" environment
kubectl create deployment backend-green \
  --image=731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:v2.0 \
  -n novapay

# Test green environment
kubectl port-forward deployment/backend-green 8080:8080 -n novapay

# Switch traffic (update ingress)
# Point ingress to green service instead of blue

# Keep blue for rollback
```

### Canary Deployment
```bash
# Deploy 10% traffic to canary
# 90% to stable
# Monitor metrics
# Gradually increase canary traffic
# If issues, rollback

# Use Istio or Flagger for automated canary deployments
```

---

## 📞 Support and Contact

For issues or questions:
1. Check logs: `kubectl logs -f deployment/backend -n novapay`
2. Check events: `kubectl get events -n novapay`
3. Check pod status: `kubectl describe pod <pod-name> -n novapay`
4. Check cluster health: `kubectl cluster-info dump`

---

## ✅ Deployment Checklist

- [ ] Kubernetes cluster running (3+ master, 2+ worker nodes)
- [ ] NGINX Ingress Controller installed
- [ ] cert-manager installed (optional)
- [ ] AWS ECR repositories created
- [ ] Docker images built and pushed to ECR
- [ ] GitHub secrets configured
- [ ] kubeconfig base64 encoded in GITHUB_SECRETS
- [ ] k8s/secrets.yaml updated with production secrets
- [ ] k8s/ingress.yaml updated with domain names
- [ ] GitHub Actions deploy.yml workflow exists
- [ ] Domain DNS records configured (if using custom domain)
- [ ] SSL certificates requested (if using HTTPS)
- [ ] Tested git push to main branch
- [ ] Verified pod deployment success
- [ ] Tested API endpoints
- [ ] Tested web UI
- [ ] Verified logs are being collected
- [ ] Tested pod restart/recovery
- [ ] Tested scaling up/down
- [ ] Verified backup strategy for database
- [ ] Documented access procedures for team
- [ ] Set up monitoring/alerting (future)

---

**Last Updated:** May 29, 2026  
**Version:** 1.0.0  
**Status:** Production Ready  
**Maintained By:** NovaPay Engineering Team

