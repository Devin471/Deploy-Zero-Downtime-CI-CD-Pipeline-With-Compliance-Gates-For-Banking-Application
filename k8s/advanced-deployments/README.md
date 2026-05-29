# Advanced Deployment Strategies - Blue-Green & Canary

This directory contains production-ready Kubernetes manifests for implementing advanced deployment strategies.

## 📋 Directory Structure

```
advanced-deployments/
├── blue-green/
│   ├── blue-deployment.yaml           # v1 (current stable)
│   ├── green-deployment.yaml          # v2 (new version)
│   ├── blue-green-service.yaml        # Traffic switch control
│
├── canary/
│   ├── canary-stable-deployment.yaml  # v1 (90% traffic)
│   ├── canary-canary-deployment.yaml  # v2 (10% traffic)
│   ├── canary-stable-service.yaml     # Routes to stable
│   ├── canary-canary-service.yaml     # Routes to canary
│   ├── canary-stable-ingress.yaml     # Stable ingress (90%)
│   ├── canary-canary-ingress.yaml     # Canary ingress (10%)
```

---

## 🔵 Blue-Green Deployment

### How It Works

Blue-Green deployment enables **instant, zero-downtime traffic switching** between two complete production environments.

- **Blue**: Current stable version (v1) running in production
- **Green**: New version (v2) deployed in parallel, fully tested before traffic switch
- **Service Selector**: Single switch point - changes one label to route all traffic

### Workflow

```
1. Deploy Blue (v1)
   └─> Service routes to Blue
   └─> Receives 100% traffic

2. Deploy Green (v2) in parallel
   └─> No traffic yet
   └─> Run tests against Green

3. Health checks pass on Green
   └─> Update Service selector: version: blue → version: green
   └─> Instant traffic switch to Green
   └─> Blue remains running for quick rollback

4. Rollback if needed (within seconds)
   └─> Update Service selector: version: green → version: blue
   └─> Traffic instantly returns to Blue
```

### Deployment Steps

```bash
# 1. Deploy Blue and Service
kubectl apply -f blue-deployment.yaml
kubectl apply -f blue-green-service.yaml
# Service now routes to BLUE (v1)

# 2. Deploy Green (parallel environment)
kubectl apply -f green-deployment.yaml
# Green is running but receives NO traffic yet

# 3. Test Green deployment
kubectl port-forward svc/myapp-service 3000:80 -n default &
curl http://localhost:3000/health
# Should show Blue responding

# 4. Switch traffic to Green (instant)
kubectl patch service myapp-service -p '{"spec":{"selector":{"version":"green"}}}'
# All traffic now goes to Green!

# 5. Verify Green is receiving traffic
kubectl port-forward svc/myapp-service 3000:80 -n default &
curl http://localhost:3000/health
# Should now show Green responding

# 6. Rollback to Blue if issues (within seconds)
kubectl patch service myapp-service -p '{"spec":{"selector":{"version":"blue"}}}'
# Traffic instantly returns to Blue
```

### Key Files

| File | Purpose |
|------|---------|
| `blue-deployment.yaml` | Blue v1 deployment - receives traffic initially |
| `green-deployment.yaml` | Green v2 deployment - tested before promotion |
| `blue-green-service.yaml` | Service with switchable selector for instant cutover |

### Advantages

✅ **Instant rollback** - Switch back to Blue in seconds if issues found
✅ **Zero-downtime** - Both versions running simultaneously during switch
✅ **Full testing** - Test Green completely before any traffic exposure
✅ **Simple** - Single service selector change controls traffic

### Rollback Procedure

```bash
# If issues detected after switching to Green
kubectl patch service myapp-service -p '{"spec":{"selector":{"version":"blue"}}}'

# Traffic instantly returns to Blue
# Blue environment was never stopped, so no service degradation
```

---

## 🟢 Canary Deployment

### How It Works

Canary deployment enables **gradual traffic shifting** to new versions, catching problems before full rollout.

- **Stable**: Current version (v1) receiving 90% of traffic
- **Canary**: New version (v2) receiving 10% of traffic
- **NGINX Ingress**: Controls traffic split via weight annotations
- **Gradual Increase**: Increase canary weight over time as confidence grows

### Workflow

```
1. Deploy Stable (v1) + Canary (v2)
   ├─> Stable receives 90% of traffic
   ├─> Canary receives 10% of traffic
   └─> Both versions live

2. Monitor Canary metrics
   ├─> Error rates
   ├─> Response times
   ├─> Resource usage
   └─> User feedback

3. Increase Canary weight gradually
   ├─> 10% → 25% → 50% → 100%
   ├─> Monitor at each step
   └─> Rollback instantly if issues found

4. Complete rollout (Stable becomes Canary)
   └─> v2 fully in production
   └─> Remove old v1 deployment
```

### Deployment Steps

```bash
# 1. Deploy Stable (v1)
kubectl apply -f canary-stable-deployment.yaml
kubectl apply -f canary-stable-service.yaml
kubectl apply -f canary-stable-ingress.yaml
# Stable receives 100% of traffic (canary ingress disabled yet)

# 2. Deploy Canary (v2) with 10% weight
kubectl apply -f canary-canary-deployment.yaml
kubectl apply -f canary-canary-service.yaml
kubectl apply -f canary-canary-ingress.yaml
# Now: 90% to Stable, 10% to Canary

# 3. Monitor metrics
kubectl logs -f deployment/myapp-stable -n default
kubectl logs -f deployment/myapp-canary -n default
kubectl top pods -n default

# 4. Increase Canary weight (e.g., to 25%)
kubectl edit ingress myapp-canary -n default
# Change: nginx.ingress.kubernetes.io/canary-weight: "25"
# Save and exit

# 5. Continue increasing weight
# 10% → 25% → 50% → 100% (stable becomes new stable, remove old)

# 6. Rollback if issues (remove canary ingress)
kubectl delete ingress myapp-canary -n default
# All traffic returns to Stable immediately
```

### Traffic Weight Progression

```
Stage 1: Initial Test (10%)
├─> Monitor error rates, latency
├─> Check database compatibility
└─> Verify backwards compatibility

Stage 2: Expand Test (25%)
├─> Larger user base on Canary
├─> Monitor for edge cases
└─> Check under higher load

Stage 3: Major Rollout (50%)
├─> A/B test with larger audience
├─> Performance comparison
└─> Final validation

Stage 4: Complete Rollout (100%)
├─> Promote Canary to Stable
├─> Delete old Stable deployment
└─> Canary becomes new production
```

### Key Files

| File | Purpose |
|------|---------|
| `canary-stable-deployment.yaml` | Stable v1 deployment - 90% traffic |
| `canary-canary-deployment.yaml` | Canary v2 deployment - 10% traffic |
| `canary-stable-service.yaml` | Service routing to Stable |
| `canary-canary-service.yaml` | Service routing to Canary |
| `canary-stable-ingress.yaml` | Ingress for Stable (90% traffic) |
| `canary-canary-ingress.yaml` | Ingress for Canary (10% traffic, adjustable) |

### Advantages

✅ **Risk reduction** - Problems found with only 10% of users
✅ **Gradual rollout** - Increase traffic as confidence grows
✅ **Real production traffic** - Not synthetic tests, real user behavior
✅ **Easy rollback** - Remove canary ingress for instant fallback
✅ **Metrics-driven** - Data to inform promotion decision

### Advanced: Header-Based Canary Routing

Route specific users to Canary using HTTP headers:

```bash
# Edit canary ingress
kubectl edit ingress myapp-canary -n default

# Uncomment annotations:
# nginx.ingress.kubernetes.io/canary-by-header: "X-Canary"
# nginx.ingress.kubernetes.io/canary-by-header-value: "true"

# Now, requests with X-Canary: true header get v2:
curl -H "X-Canary: true" http://myapp.example.com
# Response from v2 (Canary)

curl http://myapp.example.com
# Response from v1 (Stable, if canary-weight < 100)
```

### Advanced: Cookie-Based Canary Routing

Route users with specific cookie to Canary (A/B testing):

```bash
# Edit canary ingress
kubectl edit ingress myapp-canary -n default

# Uncomment annotations:
# nginx.ingress.kubernetes.io/canary-by-cookie: "canary-user"
# nginx.ingress.kubernetes.io/canary-by-cookie-value: "true"

# Now, requests with canary-user=true cookie get v2:
curl -b "canary-user=true" http://myapp.example.com
# Response from v2 (Canary)
```

---

## 🔍 Comparison: Blue-Green vs Canary

| Aspect | Blue-Green | Canary |
|--------|-----------|--------|
| **Traffic Switch** | Instant (100% cutover) | Gradual (10% → 100%) |
| **Risk** | High (all users at once) | Low (10% initially) |
| **Rollback Speed** | Seconds | Seconds |
| **Testing** | Full environment before switch | Real production traffic |
| **Resource Cost** | 2x (both versions running) | 1.1x (mostly stable + small canary) |
| **Use Case** | Confidence in release | Testing risky changes |

---

## 📊 Monitoring During Deployment

### Key Metrics to Watch

```bash
# Pod count
kubectl get pods -n default -l app=myapp -w

# Logs from Stable
kubectl logs -f deployment/myapp-stable -n default

# Logs from Canary/Green
kubectl logs -f deployment/myapp-canary -n default
kubectl logs -f deployment/myapp-green -n default

# CPU/Memory usage
kubectl top pods -n default -l app=myapp

# Events
kubectl get events -n default --sort-by='.lastTimestamp'

# Service endpoints (shows which pods get traffic)
kubectl get endpoints myapp-service -n default -w
```

### Alerting (Prometheus Rules)

```yaml
# Example alert: High error rate on Canary
- alert: CanaryHighErrorRate
  expr: |
    rate(http_requests_total{version="canary",status=~"5.."}[5m]) > 0.05
  for: 5m
  action: REMOVE_CANARY_INGRESS
```

---

## 🛡️ Security Considerations

1. **RBAC**: Restrict who can switch traffic
   ```yaml
   # Only DevOps can patch services
   kind: ClusterRole
   rules:
   - apiGroups: [""]
     resources: ["services"]
     verbs: ["patch"]
   ```

2. **Network Policies**: Segment traffic
   ```bash
   # Pod can only communicate with its own version
   ```

3. **Pod Security**: Both versions must pass security scanning

---

## ⚙️ Prerequisites

- **Kubernetes cluster** (v1.20+)
- **NGINX Ingress Controller** (for Canary)
- **Metrics Server** (for monitoring: `kubectl get pod`)
- **Proper RBAC** permissions to manage deployments/services

---

## 🚀 Quick Start

### Blue-Green Deployment (5 minutes)

```bash
# 1. Deploy both versions
kubectl apply -f blue-deployment.yaml green-deployment.yaml blue-green-service.yaml

# 2. Verify both running
kubectl get pods -l app=myapp

# 3. Switch traffic
kubectl patch service myapp-service -p '{"spec":{"selector":{"version":"green"}}}'

# 4. Done!
```

### Canary Deployment (10 minutes)

```bash
# 1. Deploy stable version
kubectl apply -f canary-stable-deployment.yaml canary-stable-service.yaml canary-stable-ingress.yaml

# 2. Deploy canary version
kubectl apply -f canary-canary-deployment.yaml canary-canary-service.yaml canary-canary-ingress.yaml

# 3. Monitor
kubectl logs -f deployment/myapp-canary

# 4. Increase weight gradually
kubectl edit ingress myapp-canary  # Change canary-weight: "10" → "50"

# 5. Done!
```

---

## 📝 Notes

- Adjust `replicas` count based on load requirements
- Update `image` tags (v1, v2) to your actual image versions
- Configure DNS: `myapp.example.com` must resolve to Ingress IP
- Resource limits match NovaPay backend/frontend specs
- All health checks configured for fast deployment

---

## 🔗 Related Files

- [Kubernetes Deployment Guide](../KUBERNETES_DEPLOYMENT_GUIDE.md)
- [CI/CD Pipeline](../../.github/workflows/deploy.yml)
- [Main Deployments](../)
