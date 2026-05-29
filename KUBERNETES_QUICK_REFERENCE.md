# NovaPay Kubernetes Quick Reference Guide

## 🚀 Quick Start (5 Minutes)

### 1. Configure GitHub Secrets
```bash
# In GitHub repository settings, add these secrets:
KUBE_CONFIG_DATA=<base64-encoded kubeconfig>
AWS_ROLE_TO_ASSUME=arn:aws:iam::731872836867:role/github-actions-role
AWS_REGION=ap-southeast-1
```

### 2. Deploy to Kubernetes
```bash
git add .
git commit -m "Deploy to Kubernetes"
git push origin main
# GitHub Actions will automatically build, push to ECR, and deploy
```

### 3. Get Access URL
```bash
kubectl get ingress novapay-ingress -n novapay -o jsonpath='{.status.loadBalancer.ingress[0]}'
# Access at: http://<external-ip>
```

---

## 📋 Essential Commands

### View All Resources
```bash
# Everything in novapay namespace
kubectl get all -n novapay

# All pods
kubectl get pods -n novapay -o wide

# All services
kubectl get svc -n novapay

# All deployments
kubectl get deployments -n novapay

# Ingress information
kubectl get ingress -n novapay
```

### View Logs
```bash
# Backend logs (last 100 lines)
kubectl logs -n novapay -l app=novapay-api --tail=100

# Frontend logs
kubectl logs -n novapay -l app=novapay-web --tail=100

# Real-time logs
kubectl logs -f -n novapay -l app=novapay-api

# Logs from specific pod
kubectl logs -n novapay <pod-name>
```

### Port Forwarding
```bash
# Access backend API locally
kubectl port-forward svc/backend-service 8080:8080 -n novapay
# Then: curl http://localhost:8080/api/health

# Access frontend locally
kubectl port-forward svc/frontend-service 3000:80 -n novapay
# Then: open http://localhost:3000
```

### Execute Commands in Pods
```bash
# Connect to PostgreSQL
kubectl exec -it -n novapay postgres-0 -- psql -U novapay -d novapay

# Run bash in backend pod
kubectl exec -it -n novapay <backend-pod-name> -- /bin/bash

# Run curl from frontend pod
kubectl exec -it -n novapay <frontend-pod-name> -- curl http://backend-service:8080/api/health
```

### Scaling
```bash
# Scale backend to 3 replicas
kubectl scale deployment backend --replicas=3 -n novapay

# Scale frontend to 4 replicas
kubectl scale deployment frontend --replicas=4 -n novapay
```

### Updates & Rollouts
```bash
# Update image
kubectl set image deployment/backend \
  backend-api=731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:new-tag \
  -n novapay

# Watch rollout
kubectl rollout status deployment/backend -n novapay

# Restart deployment
kubectl rollout restart deployment/backend -n novapay

# View rollout history
kubectl rollout history deployment/backend -n novapay

# Rollback
kubectl rollout undo deployment/backend -n novapay
```

### Monitoring
```bash
# Pod resource usage
kubectl top pods -n novapay

# Node resource usage
kubectl top nodes

# Events in namespace
kubectl get events -n novapay --sort-by='.lastTimestamp'

# Detailed pod info
kubectl describe pod <pod-name> -n novapay
```

### Database
```bash
# Connect to PostgreSQL
kubectl exec -it -n novapay postgres-0 -- psql -U novapay -d novapay

# Inside psql:
# \dt - list tables
# \l - list databases
# SELECT * FROM accounts;
# \q - quit

# Check database size
kubectl exec -it -n novapay postgres-0 -- \
  psql -U novapay -d novapay -c "SELECT pg_size_pretty(pg_database_size('novapay'));"
```

---

## ✅ Health Checks

### API Health
```bash
# Direct HTTP call
curl http://backend-service:8080/api/health -n novapay

# From kubernetes pod
kubectl run curl-test --image=curlimages/curl:latest --rm -i --restart=Never -n novapay -- \
  curl http://backend-service:8080/api/health
```

### Pod Status
```bash
# All pods should be "Running"
kubectl get pods -n novapay

# If "Pending" or "CrashLoopBackOff", check:
kubectl describe pod <pod-name> -n novapay
kubectl logs -n novapay <pod-name>
```

### Service Connectivity
```bash
# Backend service accessible
kubectl run test --image=curlimages/curl:latest --rm -i --restart=Never -n novapay -- \
  curl http://backend-service:8080/api/actuator/health

# Frontend service accessible
kubectl run test --image=curlimages/curl:latest --rm -i --restart=Never -n novapay -- \
  curl http://frontend-service/health
```

---

## 🔧 Configuration Changes

### Update Secrets
```bash
# Edit secret
kubectl edit secret jwt-secret -n novapay

# Update from file
kubectl create secret generic jwt-secret --from-literal=secret=new-value \
  --dry-run=client -o yaml | kubectl apply -f - -n novapay

# Restart pods to pick up new secrets
kubectl rollout restart deployment/backend -n novapay
```

### Update ConfigMap
```bash
# Edit nginx config
kubectl edit configmap nginx-config -n novapay

# Restart frontend to apply
kubectl rollout restart deployment/frontend -n novapay
```

### Update Resource Limits
```bash
# Edit deployment
kubectl edit deployment backend -n novapay

# Change resources.requests and resources.limits
# Save and exit
# Kubernetes will rollout changes
```

---

## 📊 Troubleshooting Quick Fixes

| Problem | Command |
|---------|---------|
| Pods in Pending | `kubectl describe pod <name> -n novapay` |
| ImagePullBackOff | Check ECR credentials: `kubectl get secret docker-registry-credentials -n novapay` |
| CrashLoopBackOff | View logs: `kubectl logs <pod-name> -n novapay` |
| Can't connect to DB | Check postgres pod: `kubectl get pods -l app=novapay-database -n novapay` |
| Ingress no external IP | Check NGINX controller: `kubectl get pods -n ingress-nginx` |
| Slow pod startup | Increase initialDelaySeconds in k8s/backend.yaml or k8s/frontend.yaml |
| High memory usage | Check logs for memory leaks: `kubectl logs <pod-name> -n novapay` |
| Pod restart loop | Edit pod and check resources: `kubectl top pod <pod-name> -n novapay` |

---

## 🔒 Security

### Check Security Policies
```bash
# Verify non-root users
kubectl get pods -n novapay -o jsonpath='{range .items[*]}{.metadata.name}{" -> "}{.spec.containers[0].securityContext.runAsUser}{"\n"}{end}'

# Verify read-only filesystem
kubectl get pods -n novapay -o jsonpath='{range .items[*]}{.metadata.name}{" -> "}{.spec.containers[0].securityContext.readOnlyRootFilesystem}{"\n"}{end}'

# Check network policies
kubectl get networkpolicies -n novapay
```

### Backup Database
```bash
# Create database dump
kubectl exec -i -n novapay postgres-0 -- \
  pg_dump -U novapay novapay > backup.sql

# Restore from dump
kubectl exec -i -n novapay postgres-0 -- \
  psql -U novapay novapay < backup.sql
```

---

## 📈 Performance Monitoring

### CPU and Memory
```bash
# Top resource consumers
kubectl top pods -n novapay --sort-by=cpu
kubectl top pods -n novapay --sort-by=memory

# Pod resource requests vs actual
kubectl get pods -n novapay -o custom-columns=\
NAME:.metadata.name,\
CPU_REQ:.spec.containers[0].resources.requests.cpu,\
CPU_LIM:.spec.containers[0].resources.limits.cpu,\
MEM_REQ:.spec.containers[0].resources.requests.memory,\
MEM_LIM:.spec.containers[0].resources.limits.memory
```

### Pod Restart Count
```bash
# Pods with high restart counts
kubectl get pods -n novapay -o custom-columns=\
NAME:.metadata.name,\
RESTARTS:.status.containerStatuses[0].restartCount,\
READY:.status.conditions[?(@.type=="Ready")].status
```

### Network Traffic
```bash
# Incoming traffic to services
kubectl logs -n ingress-nginx -l app.kubernetes.io/name=ingress-nginx --tail=50

# Service access patterns
kubectl exec -n novapay -it postgres-0 -- \
  tail -f /var/log/postgresql/postgresql.log 2>/dev/null || echo "No logs available"
```

---

## 🔄 Update Procedures

### Zero-Downtime Update
```bash
# 1. Build new image
docker build -f backend/Dockerfile.production -t backend:v2.0 .

# 2. Push to ECR
docker tag backend:v2.0 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:v2.0
docker push 731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:v2.0

# 3. Update deployment
kubectl set image deployment/backend \
  backend-api=731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend:v2.0 \
  -n novapay

# 4. Monitor rollout
kubectl rollout status deployment/backend -n novapay --timeout=5m

# 5. If issues, rollback
kubectl rollout undo deployment/backend -n novapay
```

### Database Migration Update
```bash
# 1. Scale down backend to 1 replica
kubectl scale deployment backend --replicas=1 -n novapay

# 2. Wait for pod to be ready
kubectl wait --for=condition=ready pod -l app=novapay-api -n novapay --timeout=300s

# 3. Run migration (manually or via init script)
kubectl exec -it -n novapay postgres-0 -- psql -U novapay -d novapay -f migrations.sql

# 4. Scale back up
kubectl scale deployment backend --replicas=2 -n novapay

# 5. Verify health
kubectl rollout status deployment/backend -n novapay
```

---

## 🚨 Emergency Procedures

### Delete and Redeploy Everything
```bash
# WARNING: This deletes all data!
kubectl delete namespace novapay

# Redeploy
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/postgres.yaml
sleep 15
kubectl apply -f k8s/backend.yaml
kubectl apply -f k8s/frontend.yaml
kubectl apply -f k8s/ingress.yaml
```

### Force Delete Stuck Pod
```bash
# Force delete immediately (no graceful shutdown)
kubectl delete pod <pod-name> -n novapay --force --grace-period=0

# Kubernetes will create a replacement
```

### Emergency Restart
```bash
# Restart all deployments
kubectl rollout restart deployment/backend -n novapay
kubectl rollout restart deployment/frontend -n novapay

# Or delete and recreate
kubectl delete deployment backend -n novapay
kubectl apply -f k8s/backend.yaml
```

---

## 📚 Learning Resources

- [Kubernetes Official Docs](https://kubernetes.io/docs/)
- [kubectl Cheat Sheet](https://kubernetes.io/docs/reference/kubectl/cheatsheet/)
- [Spring Boot on Kubernetes](https://spring.io/guides/kubernetes/)
- [PostgreSQL in Kubernetes](https://www.postgresql.org/docs/current/)
- [NGINX Ingress Controller](https://kubernetes.github.io/ingress-nginx/)

---

## 📞 Support Matrix

| Issue | Contact | Command |
|-------|---------|---------|
| Pod crashes | DevOps Team | `kubectl logs <pod> -n novapay` |
| Database issue | DBA Team | `kubectl exec -it postgres-0 -n novapay -- psql` |
| API errors | Backend Team | `kubectl logs -l app=novapay-api -n novapay` |
| UI issues | Frontend Team | `kubectl logs -l app=novapay-web -n novapay` |
| Network issues | Infrastructure | `kubectl get networkpolicies -n novapay` |
| Ingress issues | DevOps Team | `kubectl describe ingress -n novapay` |

---

**Last Updated:** May 29, 2026  
**Version:** 1.0.0  
**Status:** Production Ready

