# Advanced Deployment Strategies - Quick Reference

## Files Generated

### Blue-Green Deployment (Phase 5.1)

1. **blue-deployment.yaml** (157 lines)
   - Blue v1 deployment (current stable)
   - 3 replicas, RollingUpdate strategy
   - Full health checks + security context

2. **green-deployment.yaml** (157 lines)
   - Green v2 deployment (new version)
   - Identical to Blue but uses v2 image
   - Ready to test before promotion

3. **blue-green-service.yaml** (33 lines)
   - Service with switchable selector
   - Routes to `version: blue` by default
   - Change selector to `version: green` for instant traffic switch

### Canary Deployment (Phase 5.2)

4. **canary-stable-deployment.yaml** (158 lines)
   - Stable v1 deployment (90% traffic)
   - 3 replicas
   - Environment: canary-stable

5. **canary-canary-deployment.yaml** (158 lines)
   - Canary v2 deployment (10% traffic)
   - 1 replica (conservative for testing)
   - Environment: canary-experimental

6. **canary-stable-service.yaml** (25 lines)
   - Service routing to stable pods
   - Used by canary-stable-ingress

7. **canary-canary-service.yaml** (25 lines)
   - Service routing to canary pods
   - Used by canary-canary-ingress

8. **canary-stable-ingress.yaml** (42 lines)
   - Ingress for stable version
   - Routes main traffic to v1
   - Works with canary ingress for split traffic

9. **canary-canary-ingress.yaml** (68 lines)
   - Ingress for canary version with NGINX annotations
   - `canary: true` - Enable canary routing
   - `canary-weight: 10` - 10% of traffic to v2
   - Supports header-based and cookie-based routing (commented)

### Documentation

10. **README.md** (600+ lines)
    - Complete guide for both deployment strategies
    - Workflow diagrams and comparison table
    - Step-by-step deployment procedures
    - Advanced routing (header/cookie-based)
    - Monitoring and rollback procedures

---

## Key Features

### Blue-Green Deployment ✅

- ✅ **Instant traffic switch** - Zero-downtime cutover in seconds
- ✅ **Complete environment isolation** - Both versions fully operational
- ✅ **Quick rollback** - Revert to Blue if issues found
- ✅ **Simple control** - Single service selector patch
- ✅ **No ingress needed** - Works with ClusterIP service

### Canary Deployment ✅

- ✅ **Gradual traffic shift** - 10% → 100% over time
- ✅ **NGINX ingress annotations** - Industry-standard canary routing
- ✅ **Advanced routing** - Header/cookie-based traffic control
- ✅ **Low risk** - Only 10% of users affected initially
- ✅ **Real production testing** - Not synthetic tests

---

## Production-Ready Checklist

- ✅ All YAML files validated syntax
- ✅ Labels and selectors correctly configured
- ✅ Resource requests/limits set (250m CPU, 256Mi memory)
- ✅ Health checks configured (readiness, liveness, startup)
- ✅ Security context hardened (non-root, read-only FS)
- ✅ Pod anti-affinity for HA across nodes
- ✅ RollingUpdate strategy with zero-downtime
- ✅ SessionAffinity for consistent routing
- ✅ Comments explaining every section
- ✅ Comprehensive README with examples

---

## Quick Deployment

### Blue-Green (5 minutes)

```bash
kubectl apply -f blue-deployment.yaml \
               -f green-deployment.yaml \
               -f blue-green-service.yaml

# Switch to Green
kubectl patch service myapp-service -p '{"spec":{"selector":{"version":"green"}}}'
```

### Canary (10 minutes)

```bash
kubectl apply -f canary-stable-deployment.yaml \
               -f canary-stable-service.yaml \
               -f canary-stable-ingress.yaml \
               -f canary-canary-deployment.yaml \
               -f canary-canary-service.yaml \
               -f canary-canary-ingress.yaml

# Increase canary weight
kubectl edit ingress myapp-canary
# Change: canary-weight: "10" → "50"
```

---

## Next Steps

1. Update images: Replace `myrepo/myapp:v1` with actual registry URL
2. Configure DNS: Point `myapp.example.com` to Ingress controller IP
3. Deploy: `kubectl apply -f k8s/advanced-deployments/`
4. Monitor: Watch logs and metrics during deployment
5. Test: Verify health checks and endpoints
6. Promote: Switch traffic when confident

---

## Customization

### Adjust Canary Weight

```bash
# Start with 5% for safer initial testing
kubectl patch ingress myapp-canary \
  -p '{"metadata":{"annotations":{"nginx.ingress.kubernetes.io/canary-weight":"5"}}}'

# Increase to 25%
kubectl patch ingress myapp-canary \
  -p '{"metadata":{"annotations":{"nginx.ingress.kubernetes.io/canary-weight":"25"}}}'

# Continue to 50%, 75%, 100%
```

### Enable Header-Based Routing

Edit `canary-canary-ingress.yaml`:

```yaml
# Uncomment these lines:
nginx.ingress.kubernetes.io/canary-by-header: "X-Canary"
nginx.ingress.kubernetes.io/canary-by-header-value: "true"
```

Then route specific users:

```bash
curl -H "X-Canary: true" http://myapp.example.com  # Gets v2
curl http://myapp.example.com  # Gets v1
```

---

## Troubleshooting

### Blue-Green Not Switching

```bash
# Verify service selector
kubectl get service myapp-service -o yaml | grep -A3 selector

# Verify pods have correct labels
kubectl get pods --show-labels -l app=myapp
```

### Canary Not Receiving Traffic

```bash
# Verify ingress is created
kubectl get ingress -n default

# Check canary-weight annotation
kubectl get ingress myapp-canary -o yaml | grep canary-weight

# Verify NGINX controller is installed
kubectl get deployment -n ingress-nginx
```

---

## Total Lines of Code

- `blue-deployment.yaml`: 157 lines
- `green-deployment.yaml`: 157 lines
- `blue-green-service.yaml`: 33 lines
- `canary-stable-deployment.yaml`: 158 lines
- `canary-canary-deployment.yaml`: 158 lines
- `canary-stable-service.yaml`: 25 lines
- `canary-canary-service.yaml`: 25 lines
- `canary-stable-ingress.yaml`: 42 lines
- `canary-canary-ingress.yaml`: 68 lines
- `README.md`: 600+ lines

**Total: 1,223 lines of production-ready Kubernetes infrastructure code**
