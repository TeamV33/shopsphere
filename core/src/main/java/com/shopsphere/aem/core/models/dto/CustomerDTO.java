package com.shopsphere.aem.core.models.dto;

/**
 * Authenticated or newly registered ShopSphere storefront customer profile.
 */
public class CustomerDTO {

    private String userId;
    private String fullName;
    private String email;
    private String phone;
    private boolean authenticated;
    private boolean newsletterOptIn;

    public String getUserId() {
        return userId;
    }

    public void setUserId(final String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(final String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(final boolean authenticated) {
        this.authenticated = authenticated;
    }

    public boolean isNewsletterOptIn() {
        return newsletterOptIn;
    }

    public void setNewsletterOptIn(final boolean newsletterOptIn) {
        this.newsletterOptIn = newsletterOptIn;
    }
}
