package com.project.campusissuereporter.data

/**
 * Admin Configuration
 * 
 * This object contains the list of admin email addresses.
 * Users with these emails will be directed to the admin dashboard.
 * 
 * To add or remove admin users, simply update the ADMIN_EMAILS list below.
 */
object AdminConfig {
    
    /**
     * List of admin email addresses
     * Add or remove emails here to manage admin access
     */
    private val ADMIN_EMAILS = setOf(
        "admin@campus.edu",
        "admin@university.edu",
        "campusadmin@edu.com"
    )
    
    /**
     * Check if the given email has admin privileges
     * 
     * @param email The email address to check
     * @return true if the email is in the admin list, false otherwise
     */
    fun isAdminEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return ADMIN_EMAILS.contains(email.lowercase().trim())
    }
    
    /**
     * Get all admin emails (for debugging/testing purposes)
     * DO NOT expose this in production UI
     */
    fun getAdminEmails(): Set<String> = ADMIN_EMAILS
}
