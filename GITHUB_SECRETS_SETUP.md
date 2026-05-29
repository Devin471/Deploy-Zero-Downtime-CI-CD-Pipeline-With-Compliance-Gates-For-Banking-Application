# GitHub Actions Secrets Configuration for NovaPay Kubernetes Deployment

## Required Secrets for GitHub Actions CI/CD Pipeline

Add these secrets to your GitHub repository: **Settings → Secrets and variables → Actions**

### AWS Credentials (Required)

| Secret Name | Description | How to Get |
|---|---|---|
| `AWS_ACCESS_KEY_ID` | AWS IAM User Access Key ID | [AWS IAM Console](https://console.aws.amazon.com/iam/) |
| `AWS_SECRET_ACCESS_KEY` | AWS IAM User Secret Access Key | [AWS IAM Console](https://console.aws.amazon.com/iam/) |

### Kubernetes Configuration (Required)

| Secret Name | Description | How to Get |
|---|---|---|
| `KUBE_CONFIG_DATA` | Base64-encoded kubeconfig file | See instructions below |

---

## Step-by-Step Secret Setup

### 1. Generate AWS Access Keys

**For AWS IAM User:**
```bash
# Go to AWS Console → IAM → Users → Your User
# Click "Security credentials" tab
# Click "Create access key"
# Save the Access Key ID and Secret Access Key

# Example:
AWS_ACCESS_KEY_ID: AKIAIOSFODNN7EXAMPLE
AWS_SECRET_ACCESS_KEY: wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY
```

**Permissions Required:**
```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
        "ecr:GetAuthorizationToken",
        "ecr:BatchCheckLayerAvailability",
        "ecr:GetDownloadUrlForLayer",
        "ecr:PutImage",
        "ecr:InitiateLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:CompleteLayerUpload"
      ],
      "Resource": "*"
    }
  ]
}
```

### 2. Generate Kubernetes Config (KUBE_CONFIG_DATA)

**Get your kubeconfig:**
```bash
# From your Kubernetes master node or local machine:
cat ~/.kube/config | base64 -w 0

# Output will look like:
# LS0tLS1CRUdJTiBDRVJUSUZJQ0FURS0tLS0tCk1JSUJWekNDQVFhZ0F3SUIBCk1JQlhEVEl4TVRrd05qazBNemd5TXpOYkJnTlZCQU1...
```

**Convert and copy:**
```bash
# Option 1: Using xclip (Linux/Mac)
cat ~/.kube/config | base64 -w 0 | xclip -selection clipboard

# Option 2: Using pbcopy (Mac)
cat ~/.kube/config | base64 -w 0 | pbcopy

# Option 3: Manual (Windows/All platforms)
cat ~/.kube/config | base64 -w 0
# Copy entire output
```

---

## Add Secrets to GitHub

### Via GitHub Web Interface

1. Go to your repository
2. Click **Settings** → **Secrets and variables** → **Actions**
3. Click **New repository secret**
4. Add each secret:

**Secret 1: AWS_ACCESS_KEY_ID**
- Name: `AWS_ACCESS_KEY_ID`
- Secret: `AKIA...` (your access key)
- Click **Add secret**

**Secret 2: AWS_SECRET_ACCESS_KEY**
- Name: `AWS_SECRET_ACCESS_KEY`
- Secret: `wJalrXUtnFEM...` (your secret key)
- Click **Add secret**

**Secret 3: KUBE_CONFIG_DATA**
- Name: `KUBE_CONFIG_DATA`
- Secret: `LS0tLS1CRUdJTi8vQ09O...` (base64-encoded kubeconfig)
- Click **Add secret**

### Via GitHub CLI

```bash
# Install GitHub CLI: https://cli.github.com/

# Set secrets
gh secret set AWS_ACCESS_KEY_ID --body "AKIAIOSFODNN7EXAMPLE"
gh secret set AWS_SECRET_ACCESS_KEY --body "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY"
gh secret set KUBE_CONFIG_DATA --body "$(cat ~/.kube/config | base64 -w 0)"

# Verify
gh secret list
```

---

## Verify Secrets Are Set Correctly

```bash
# List all secrets (values are hidden)
gh secret list

# Test in workflow by echoing secret name
echo "AWS_ACCESS_KEY_ID is set: ${{ secrets.AWS_ACCESS_KEY_ID != '' }}"
```

---

## AWS IAM Policy for ECR Access

Create an IAM policy for your AWS user:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "ECRTokenAuth",
      "Effect": "Allow",
      "Action": "ecr:GetAuthorizationToken",
      "Resource": "*"
    },
    {
      "Sid": "ECRPushPull",
      "Effect": "Allow",
      "Action": [
        "ecr:BatchCheckLayerAvailability",
        "ecr:GetDownloadUrlForLayer",
        "ecr:PutImage",
        "ecr:InitiateLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:CompleteLayerUpload",
        "ecr:BatchGetImage",
        "ecr:GetImage"
      ],
      "Resource": "arn:aws:ecr:ap-southeast-1:731872836867:repository/*"
    },
    {
      "Sid": "ECRDescribe",
      "Effect": "Allow",
      "Action": [
        "ecr:DescribeRepositories",
        "ecr:DescribeImages"
      ],
      "Resource": "arn:aws:ecr:ap-southeast-1:731872836867:repository/*"
    }
  ]
}
```

---

## Kubernetes Config Example

Your `~/.kube/config` should look like:

```yaml
apiVersion: v1
clusters:
- cluster:
    certificate-authority-data: LS0tLS1CRUdJTi8vQ0VSVElGSUNBVEU...
    server: https://kubernetes.master.ip:6443
  name: kubernetes
contexts:
- context:
    cluster: kubernetes
    user: kubernetes-admin
  name: kubernetes-admin@kubernetes
current-context: kubernetes-admin@kubernetes
kind: Config
preferences: {}
users:
- name: kubernetes-admin
  user:
    client-certificate-data: LS0tLS1CRUdJTi8vQ0VSVElGSUNBVEU...
    client-key-data: LS0tLS1CRUdJTi8vUlNBIFBSSVZBVEUgS0VZLS0t...
```

---

## Troubleshooting

### "Invalid Secret Name"
- Secret names must be alphanumeric and underscore
- ✅ Correct: `AWS_ACCESS_KEY_ID`
- ❌ Incorrect: `aws-access-key-id`

### "Secret Not Found in Workflow"
- Ensure exact spelling in workflow: `${{ secrets.SECRET_NAME }}`
- Secrets are case-sensitive
- May take up to 1 minute to propagate

### "Base64 Decoding Failed"
- Ensure kubeconfig is encoded with `-w 0` flag
- `base64 -w 0 ~/.kube/config` (not `base64 ~/.kube/config`)

### "Access Denied to ECR"
- Verify AWS user has correct IAM permissions
- Check AWS region: `ap-southeast-1`
- Verify ECR repositories exist:
  - `731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-backend`
  - `731872836867.dkr.ecr.ap-southeast-1.amazonaws.com/novapay-frontend`

### "Kubectl Authentication Failed"
- Verify kubeconfig is valid: `kubectl cluster-info`
- Check base64 encoding has no line breaks
- Ensure kubeconfig has correct permissions

---

## Security Best Practices

### ✅ DO:
- [x] Rotate access keys regularly (every 90 days)
- [x] Use IAM roles instead of access keys when possible
- [x] Use separate AWS user for CI/CD (not root)
- [x] Limit IAM permissions to minimum required
- [x] Use environment branch protection
- [x] Rotate kubeconfig after sensitive operations

### ❌ DON'T:
- ❌ Commit secrets to Git
- ❌ Share secrets via email or chat
- ❌ Use root AWS account credentials
- ❌ Store plain-text kubeconfig files
- ❌ Skip repository secret encryption
- ❌ Use overly permissive IAM policies

---

## Rotating Secrets

### AWS Access Keys

```bash
# Create new access key
aws iam create-access-key --user-name novapay-ci-user

# Update GitHub secrets with new key
gh secret set AWS_ACCESS_KEY_ID --body "NEW_KEY_ID"
gh secret set AWS_SECRET_ACCESS_KEY --body "NEW_SECRET_KEY"

# Delete old access key
aws iam delete-access-key --access-key-id OLD_KEY_ID --user-name novapay-ci-user

# Verify
aws iam list-access-keys --user-name novapay-ci-user
```

### Kubernetes Config

```bash
# Generate new certificate on master node
kubeadm kubeconfig user --org=system:masters \
  --client-name=kubernetes-admin > admin.conf

# Base64 encode
cat admin.conf | base64 -w 0

# Update GitHub secret
gh secret set KUBE_CONFIG_DATA --body "NEW_BASE64_CONFIG"
```

---

## Testing Secrets in Workflow

Add this debug step to your workflow to verify secrets are accessible:

```yaml
- name: Verify Secrets
  run: |
    echo "✅ AWS_ACCESS_KEY_ID is set: $([ -z '${{ secrets.AWS_ACCESS_KEY_ID }}' ] && echo 'NO' || echo 'YES')"
    echo "✅ AWS_SECRET_ACCESS_KEY is set: $([ -z '${{ secrets.AWS_SECRET_ACCESS_KEY }}' ] && echo 'NO' || echo 'YES')"
    echo "✅ KUBE_CONFIG_DATA is set: $([ -z '${{ secrets.KUBE_CONFIG_DATA }}' ] && echo 'NO' || echo 'YES')"
```

---

## Related Files

- `.github/workflows/deploy.yml` - GitHub Actions workflow using these secrets
- `KUBERNETES_DEPLOYMENT_GUIDE.md` - Deployment documentation
- `KUBERNETES_QUICK_REFERENCE.md` - Quick reference guide

---

**Last Updated:** May 29, 2026  
**Version:** 1.0.0  
**Status:** Production Ready

