# Post Password Reset Steps - Confluence Documentation

## Overview
This document outlines the necessary steps to update system configurations after a password reset for the README service account.

---

## Step 1: Update Password in Process ID Dashboard

**Objective:** Update the service account password in the Process ID management system.

**Instructions:**
1. Navigate to the Process ID Dashboard
2. Follow the detailed instructions at: [Process ID Dashboard Password Update Guide](https://link-to-process-id-dashboard)
3. Locate your service account
4. Update the password field with the new password
5. Save and verify the changes

**Important Notes:**
- Ensure you have proper administrative access
- Document the change for audit purposes
- Verify the update was successful before proceeding to next step

---

## Step 2: Update Concord Secret (Username/Password)

**Objective:** Replace the existing Concord secret with a new one containing the updated password.

**⚠️ Important:** You cannot directly modify an existing Concord secret. You must delete the old secret and create a new one.

### Substeps:

#### 2.1 Delete Existing Secret
1. Access the Concord interface at: [https://concord.prod.walmart.com/#/org/dv-channel-performance/secret/PublishReadmeUsingSVCDVREADME/info](https://concord.prod.walmart.com/#/org/dv-channel-performance/secret/PublishReadmeUsingSVCDVREADME/info)
2. Navigate to the secret: `PublishReadmeUsingSVCDVREADME`
3. Delete the existing secret
4. **Document all existing properties** before deletion (name, description, permissions, etc.)

#### 2.2 Create New Secret
1. Create a new secret with the same name: `PublishReadmeUsingSVCDVREADME`
2. Configure with identical properties as the deleted secret:
   - Same username
   - **New password** (the updated one)
   - Same permissions and access controls
   - Same description and metadata
3. Verify the secret is created successfully
4. Test access to ensure functionality

**Verification Steps:**
- Confirm the new secret appears in the secrets list
- Verify permissions are correctly set
- Test that dependent processes can access the secret

---

## Step 3: Update Akeyless Secret

**Objective:** Update the password in the Akeyless secret management system.

**Path:** `/Prod/WCNP/homeoffice/dv-kys-api-prod-group/read-me/read-me-data`

### Instructions:
1. Access Akeyless secret management interface
2. Navigate to the specified path: `/Prod/WCNP/homeoffice/dv-kys-api-prod-group/read-me/read-me-data`
3. Locate the password field within the `read-me-data` secret
4. Update with the new password
5. Save the changes
6. Verify the update was successful

**Security Considerations:**
- Ensure you have appropriate access rights to modify secrets at this path
- Follow principle of least privilege
- Document the change in your change management system

---

## Post-Update Verification Checklist

After completing all three steps, perform the following verification:

- [ ] Process ID Dashboard reflects the new password
- [ ] Concord secret `PublishReadmeUsingSVCDVREADME` is accessible with new credentials
- [ ] Akeyless secret at specified path contains updated password
- [ ] All dependent services/applications can authenticate successfully
- [ ] No authentication errors in logs
- [ ] End-to-end functionality test passes

---

## Rollback Procedure

In case of issues, follow these rollback steps:

1. **Process ID Dashboard:** Revert to previous password if original is still valid
2. **Concord:** Delete new secret and recreate with previous password
3. **Akeyless:** Update secret back to previous password value

---

## Contacts and Support

- **Process ID Dashboard Support:** [Contact Information]
- **Concord Support:** [Contact Information]  
- **Akeyless Support:** [Contact Information]
- **Emergency Contact:** [24/7 Support Contact]

---

## Document Information

- **Created:** [Date]
- **Last Updated:** [Date]
- **Version:** 1.0
- **Owner:** [Team/Individual]
- **Review Cycle:** Quarterly

---

*This document should be kept up to date with any changes to the password reset process or system configurations.*
