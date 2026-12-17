package com.sunwai.auth;

import com.sunwai.user.User;

/**
 * MFA extension point — not implemented.
 * Wire a bean implementing this interface to enable MFA in the future.
 */
public interface MfaExtensionPoint {
    boolean isMfaRequired(User user);
    boolean verifyMfa(User user, String code);
}
