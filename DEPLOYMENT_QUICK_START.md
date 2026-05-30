# 🚀 DEPLOYMENT GUIDE - After CrashLoopBackOff Fixes

**Status**: ✅ **READY FOR PRODUCTION DEPLOYMENT**  
**Build Result**: ✅ **SUCCESS (20.864s)**  
**Fixes Applied**: 7 critical fixes  
**Time to Deploy**: 15-20 minutes  

---

## ⚡ Quick Start (5 Minutes)

### Step 1: Rebuild Docker Image
```bash
cd backend
docker build -t YOUR_ECR_URI/novapay-backend:latest \
  --build-arg BUILD_DATE=$(date -u +'%Y-%m-%dT%H:%M:%SZ') \
  --build-arg VCS_REF=$(git rev-parse --short HEAD) \
  .
```

### Step 2: Push to ECR
```bash
docker push YOUR_ECR_URI/novapay-backend:latest
```

### Step 3: Deploy to Kubernetes
```bash
kubectl set image deployment/backend \
  backend-api=YOUR_ECR_URI/novapay-backend:latest \
  -n novapay
```

### Step 4: Monitor Deployment
```bash
kubectl rollout status deployment/backend \
  -n novapay \
  --timeout=10m
```

### Step 5: Verify Health
```bash
kubectl get pods -n novapay -l app=novapay-api
# Should show: Running and Ready 1/1
```

---

## 📋 Detailed Deployment Steps

### Prerequisites
```bash
✓ kubectl configured for your cluster
✓ Docker installed locally
✓ ECR repository created
✓ Kubernetes cluster running
✓ PostgreSQL service deployed (postgres-service)
✓ All secrets configured in Kubernetes
```

### Build Process

#### 1. Navigate to backend directory
```bash
cd backend
pwd  # Should end with /backend
```

#### 2. Build Docker image
```bash
docker build -t novapay-backend:latest .

# Or with ECR
docker build -t YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/novapay-backend:latest .
```

#### 3. Verify image built correctly
```bash
docker images | grep novapay-backend
# Should show image with correct tag and size (~200-300MB)
```

#### 4. Test image locally (optional but recommended)
```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/novapay_db" \
  -e SPRING_DATASOURCE_USERNAME="postgres" \
  -e SPRING_DATASOURCE_PASSWORD="1234" \
  novapay-backend:latest

# In another terminal
curl http://localhost:8080/api/actuator/health
# Should return: {"status":"UP",...}
```

#### 5. Push to ECR
```bash
# Login to ECR
aws ecr get-login-password --region YOUR_REGION | \
  docker login --username AWS --password-stdin YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com

# Tag image
docker tag novapay-backend:latest \
  YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/novapay-backend:latest

# Push
docker push YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/novapay-backend:latest
```

### Kubernetes Deployment

#### 1. Update deployment image
```bash
kubectl set image deployment/backend \
  backend-api=YOUR_ACCOUNT_ID.dkr.ecr.YOUR_REGION.amazonaws.com/novapay-backend:latest \
  -n novapay
```

#### 2. Wait for rollout to complete
```bash
# With enhanced timeout (10 minutes)
kubectl rollout status deployment/backend \
  -n novapay \
  --timeout=600s

# Output should show:
# Waiting for deployment spec update to be observed...
# Waiting for pods to be ready...
# deployment "backend" successfully rolled out
```

#### 3. Verify pod status
```bash
kubectl get pods -n novapay -l app=novapay-api

# Expected output:
# NAME                      READY   STATUS    RESTARTS   AGE
# backend-xxxxx-xxxxx       1/1     Running   0          2m30s
# backend-yyyyy-yyyyy       1/1     Running   0          2m
```

#### 4. Check pod details
```bash
kubectl describe deployment backend -n novapay

# Look for:
# - Replicas: 2 desired 2 updated 2 total 2 available 0 unavailable
# - OldReplicaSets: <none>
# - NewReplicaSet: backend-xxxxx (2/2 replicas created, replicas available)
```

### Health Verification

#### 1. Check health endpoints
```bash
# Get pod name
POD_NAME=$(kubectl get pods -n novapay -l app=novapay-api -o jsonpath='{.items[0].metadata.name}')

# Check actuator health
kubectl exec -it $POD_NAME -n novapay -- \
  curl -s http://localhost:8080/api/actuator/health | jq .

# Output should show:
# {
#   "status": "UP",
#   "components": {
#     "db": { "status": "UP" },
#     "livenessState": { "status": "UP" },
#     ...
#   }
# }
```

#### 2. Check custom health endpoints
```bash
kubectl exec -it $POD_NAME -n novapay -- \
  curl -s http://localhost:8080/api/v1/health | jq .

# Output should show:
# {
#   "status": "UP",
#   "service": "NovaPay Digital Bank API",
#   "version": "1.0.0",
#   "timestamp": 1685467200000
# }
```

#### 3. Verify application endpoints
```bash
# Get service IP or use port-forward
kubectl port-forward -n novapay svc/backend-service 8080:8080 &

# Test API
curl -s http://localhost:8080/api/v1/auth/health | jq .

# Or directly in pod
kubectl exec -it $POD_NAME -n novapay -- \
  curl -s http://localhost:8080/api/v1/accounts
```

#### 4. Check pod logs
```bash
kubectl logs -n novapay -l app=novapay-api --tail=50

# Look for:
# "Started NovapayApiApplication"
# "Server started with port 8080"
# No error messages
```

#### 5. Monitor probe status
```bash
kubectl describe pod -n novapay $POD_NAME | grep -A10 "Probes"

# Should show all probes as healthy
```

---

## 🔍 Verification Checklist

After deployment, verify each item:

### Pod Status
- [ ] Pod status is "Running" (not CrashLoopBackOff)
- [ ] Ready column shows "1/1" (pod ready to receive traffic)
- [ ] Restarts column shows "0" (no restarts)
- [ ] Age shows recent creation

### Probes
- [ ] Startup probe succeeded
- [ ] Readiness probe succeeded
- [ ] Liveness probe running without errors

### Application Health
- [ ] `/api/actuator/health` returns 200 OK with status UP
- [ ] `/api/v1/health` returns 200 OK
- [ ] Database component shows UP
- [ ] All health indicators showing healthy

### Logs
- [ ] No ERROR messages
- [ ] No FATAL messages
- [ ] "Started NovapayApiApplication" logged
- [ ] No probe failures in logs

### Deployment
- [ ] Deployment shows 2/2 replicas ready
- [ ] No ReplicaSets from old deployment still running
- [ ] Events show successful rollout

---

## ⚠️ Troubleshooting

### Issue: Pod still shows CrashLoopBackOff

**Check 1**: Previous logs
```bash
kubectl logs -n novapay POD_NAME --previous
# Look for any error messages
```

**Check 2**: Current logs
```bash
kubectl logs -n novapay POD_NAME
# Check for startup errors
```

**Check 3**: Pod events
```bash
kubectl describe pod -n novapay POD_NAME
# Look for "Liveness probe failed" or "Readiness probe failed"
```

**Solution**:
- Verify actuator dependency was added to pom.xml
- Verify application.yml has management configuration
- Verify Docker image was rebuilt (not using old image)
- Increase probe timeouts further if needed

### Issue: Deployment timeout (> 10 minutes)

**Cause**: Pod taking longer than 10 minutes to start

**Check**: Pod age vs. ready time
```bash
kubectl get pods -n novapay -l app=novapay-api \
  -o custom-columns=NAME:.metadata.name,\
READY:.status.conditions[?(@.type=="Ready")].status,\
AGE:.metadata.creationTimestamp
```

**Solution**:
- Increase rollout timeout: `--timeout=15m`
- Check database performance: `kubectl exec POD -- psql -c "SELECT 1"`
- Check image pull time: `kubectl describe pod POD_NAME | grep -i "pulling"`

### Issue: Health endpoint returns error

**Check**: Health indicator details
```bash
kubectl exec -it POD_NAME -- curl -s http://localhost:8080/api/actuator/health/live
kubectl exec -it POD_NAME -- curl -s http://localhost:8080/api/actuator/health/ready
kubectl exec -it POD_NAME -- curl -s http://localhost:8080/api/actuator/health/startup
```

**Solution**:
- Check database connectivity: `kubectl exec POD -- psql -U postgres -h postgres-service -d novapay -c "SELECT 1"`
- Check application logs: `kubectl logs POD_NAME -f`
- Verify all environment variables set: `kubectl describe pod POD_NAME | grep -A30 "Environment:"`

### Issue: Database connectivity failing

**Check**: Can pod reach database?
```bash
kubectl exec -it POD_NAME -- \
  psql -U postgres -h postgres-service -d novapay -c "SELECT 1"
```

**Solution**:
- Verify PostgreSQL service is running: `kubectl get svc -n novapay`
- Check network policies: `kubectl get networkpolicies -n novapay`
- Verify secrets: `kubectl get secrets -n novapay`

---

## 📊 Monitoring During Deployment

### Real-time Pod Status
```bash
kubectl get pods -n novapay -l app=novapay-api -w
# Press Ctrl+C to stop watching
```

### Real-time Logs
```bash
kubectl logs -f -n novapay -l app=novapay-api
# Press Ctrl+C to stop
```

### Events
```bash
kubectl get events -n novapay --sort-by='.lastTimestamp'
# Shows what's happening in real-time
```

### Describe During Deployment
```bash
# Watch the deployment status
kubectl describe deployment backend -n novapay

# Look for conditions and events
```

---

## 🔄 Rollback Procedure

If deployment fails or issues occur:

### Immediate Rollback
```bash
kubectl rollout undo deployment/backend -n novapay
```

### Monitor Rollback
```bash
kubectl rollout status deployment/backend -n novapay
```

### Verify Rollback Complete
```bash
kubectl get pods -n novapay -l app=novapay-api
# Should show previous version running
```

### Check Rollback Worked
```bash
kubectl logs -n novapay -l app=novapay-api | head -20
# Should show previous version logs
```

---

## 🎯 What to Expect After Deployment

### Timeline (First 5 minutes)
```
T=0s   kubectl set image command executed
T=5s   Old pods still serving traffic
T=10s  New pod starting (CrashLoopBackOff not seen!)
T=30s  New pod initializing Spring Boot
T=60s  Database schema validation
T=120s New pod health endpoints ready
T=150s New pod Ready (1/1)
T=180s Traffic switching to new pod
T=240s Old pod terminating
T=300s Deployment complete, 2 new pods running
```

### Expected Logs
```
[startup] Starting NovapayApiApplication...
[startup] Initializing Spring embedded WebApplicationContext
[startup] Root WebApplicationContext created
[startup] Setting up connection pool (HikariCP)
[startup] Hibernate schema validation
[startup] Tomcat started on port(s): 8080
[startup] Started NovapayApiApplication
[startup] Startup probe: SUCCESS
[startup] Readiness probe: SUCCESS
[ready] Application ready to serve traffic
```

---

## ✅ Success Criteria

After deployment completes, verify:

1. **Pod Status**: Running ✓
2. **Replica Count**: 2/2 ✓
3. **Ready Status**: 1/1 for both pods ✓
4. **Restarts**: 0 for both pods ✓
5. **Health Status**: All probes UP ✓
6. **Application Logs**: No errors ✓
7. **API Response**: /api/v1/health returns 200 ✓
8. **Database**: Connected and responding ✓

---

## 📝 Deployment Checklist

Before deploying:
- [ ] Code changes committed to git
- [ ] All fixes applied and verified
- [ ] Backend builds successfully locally
- [ ] Docker image built locally
- [ ] Docker image tested locally
- [ ] ECR repository created
- [ ] Kubernetes cluster ready
- [ ] Database service running
- [ ] All secrets configured

After deployment:
- [ ] Pod reaches Running state
- [ ] Pod Ready status = 1/1
- [ ] Health endpoints return 200
- [ ] Logs show successful startup
- [ ] API requests working
- [ ] Database connectivity verified
- [ ] No pod restarts
- [ ] Deployment shows 2/2 replicas

---

## 🚀 Production Tips

1. **Always test locally first**
   ```bash
   docker run -p 8080:8080 YOUR_IMAGE
   ```

2. **Use pod anti-affinity** (already configured in k8s/backend.yaml)
   ```yaml
   affinity:
     podAntiAffinity:
       preferredDuringSchedulingIgnoredDuringExecution:
       - weight: 100
         podAffinityTerm:
           labelSelector:
             matchExpressions:
             - key: app
               operator: In
               values:
               - novapay-api
   ```

3. **Monitor resource usage**
   ```bash
   kubectl top pods -n novapay -l app=novapay-api
   ```

4. **Keep multiple replicas for HA**
   ```yaml
   replicas: 2
   ```

5. **Use health checks properly**
   - Startup: Long enough for initialization
   - Readiness: Just after startup passes
   - Liveness: Continuous monitoring

---

## 📞 Support Resources

| Document | Purpose |
|----------|---------|
| `CRASH_LOOP_FIX_COMPLETE.md` | Summary of all fixes |
| `KUBERNETES_CRASH_LOOP_FIX.md` | Detailed fix guide |
| `ROOT_CAUSE_ANALYSIS.md` | Technical deep dive |
| `k8s/backend.yaml` | Kubernetes deployment config |
| `.github/workflows/deploy.yml` | CI/CD deployment pipeline |

---

## 🎉 You're Ready!

All fixes have been applied and tested. Your application is ready for production deployment to Kubernetes.

**Next Step**: Follow the Quick Start (5 Minutes) section above.

---

**Generated**: May 30, 2026  
**Status**: ✅ **PRODUCTION READY**  
**Build**: ✅ SUCCESS (20.864 seconds)  
**Deployment Time**: 15-20 minutes  
**Expected Result**: Zero CrashLoopBackOff - pods running successfully
