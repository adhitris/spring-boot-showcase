# Google OAuth2 Integration Setup Guide

## Overview
Your Spring Boot application now supports Google OAuth2 authentication alongside traditional email/password login. Users can sign in using their Google accounts, and their information will be automatically synchronized.

## Features Implemented

### 1. **Dual Authentication System**
- Traditional email/password login
- Google OAuth2 login 
- Seamless user account creation for new OAuth2 users
- Automatic profile synchronization from Google

### 2. **OAuth2 User Management**
- New users are automatically registered when they sign in with Google
- Default role: `USER` (can be changed to `ADMIN` in database)
- Profile information (name, email, picture) synced from Google
- Provider tracking (`GOOGLE`) with provider ID storage

### 3. **Enhanced User Entity**
New fields added to support OAuth2:
- `provider` - OAuth2 provider name (GOOGLE, FACEBOOK, etc.)
- `providerId` - Unique ID from OAuth2 provider  
- `profilePicture` - URL to user's profile picture

### 4. **Audit Trail Integration**
All OAuth2 activities are logged:
- New user registration via OAuth2
- Profile updates from OAuth2 provider
- Successful OAuth2 logins
- User authentication events

## Google Cloud Console Setup

### Step 1: Create a Google Cloud Project
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable the Google+ API or Google Identity API

### Step 2: Configure OAuth2 Credentials
1. Navigate to **APIs & Services** > **Credentials**
2. Click **Create Credentials** > **OAuth 2.0 Client IDs**
3. Configure OAuth consent screen:
   - User Type: External (for testing) or Internal (for organization)
   - App name: Your application name
   - User support email: Your email
   - Developer contact information: Your email

### Step 3: Create OAuth2 Client ID
1. Application type: **Web application**
2. Name: Your app name
3. Authorized JavaScript origins:
   - `http://localhost:8080` (for development)
   - Your production domain
4. Authorized redirect URIs:
   - `http://localhost:8080/login/oauth2/code/google` (for development)
   - `https://yourdomain.com/login/oauth2/code/google` (for production)

### Step 4: Get Credentials
1. Copy the **Client ID** and **Client Secret**
2. Update `application.properties`:

```properties
# Google OAuth2 Configuration
spring.security.oauth2.client.registration.google.client-id=YOUR_ACTUAL_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_ACTUAL_GOOGLE_CLIENT_SECRET
spring.security.oauth2.client.registration.google.scope=openid,profile,email
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}
```

## Current Configuration

### application.properties
```properties
# Google OAuth2 Configuration (REPLACE WITH ACTUAL VALUES)
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
spring.security.oauth2.client.registration.google.scope=openid,profile,email
spring.security.oauth2.client.registration.google.redirect-uri={baseUrl}/login/oauth2/code/{registrationId}
spring.security.oauth2.client.provider.google.authorization-uri=https://accounts.google.com/o/oauth2/auth
spring.security.oauth2.client.provider.google.token-uri=https://oauth2.googleapis.com/token
spring.security.oauth2.client.provider.google.user-info-uri=https://www.googleapis.com/oauth2/v3/userinfo
spring.security.oauth2.client.provider.google.user-name-attribute=sub
```

## User Flow

### For New Users (Google OAuth2)
1. User clicks "Sign in with Google" on login page
2. Redirected to Google authorization
3. User authorizes the application
4. User is redirected back with authorization code
5. Application exchanges code for access token
6. User profile is retrieved from Google
7. New user account is created automatically
8. User is logged in and redirected to appropriate dashboard

### For Existing Users (Google OAuth2)
1. Same OAuth2 flow as above
2. Existing user account is located by email
3. Profile information is updated from Google (if changed)
4. User is logged in and redirected

### User Dashboards
- **Regular Users**: Redirected to `/web/dashboard`
- **Admin Users**: Redirected to `/audit` (audit trail dashboard)

## Security Features

### 1. **Role-Based Access Control**
- OAuth2 users get `USER` role by default
- Admin functions require `ADMIN` role
- Audit trails restricted to admin users

### 2. **Audit Logging**
All authentication events are logged:
- Login attempts (success/failure)
- User registration
- Profile updates
- Authorization events

### 3. **Session Management**
- Standard Spring Security session handling
- Logout clears OAuth2 tokens
- Session timeout protection

## Testing the Integration

### 1. **Access the Login Page**
Navigate to: `http://localhost:8080/login`

You should see:
- Traditional email/password form
- "Sign in with Google" button
- Clean separation between login methods

### 2. **Test Google OAuth2 Login**
1. Click "Sign in with Google"
2. You'll see an error until you configure real Google credentials
3. Once configured, you'll be redirected to Google's authorization server

### 3. **Test Traditional Login**
- Regular email/password login still works
- Existing users can continue using traditional authentication

## Next Steps

### 1. **Replace Placeholder Credentials**
Update `application.properties` with your actual Google OAuth2 credentials:
```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_ACTUAL_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_ACTUAL_CLIENT_SECRET
```

### 2. **Optional: Add More OAuth2 Providers**
The architecture supports additional providers (Facebook, GitHub, etc.):
- Add provider configuration to `application.properties`
- Update `OAuth2SuccessHandler` to handle different providers
- Add provider-specific buttons to login page

### 3. **Production Deployment**
- Update redirect URIs in Google Cloud Console
- Use HTTPS for production
- Configure proper domain-based URLs
- Set up environment-specific configurations

## File Structure

### New Files Created:
- `OAuth2SuccessHandler.java` - Handles successful OAuth2 authentication
- `CustomOAuth2UserService.java` - Loads user details from OAuth2 provider
- `DashboardController.java` - User dashboard for non-admin users
- `dashboard.html` - User dashboard template

### Modified Files:
- `SecurityConfig.java` - Added OAuth2 login configuration
- `User.java` - Added OAuth2 fields (provider, providerId, profilePicture)
- `AuditAction.java` - Added LOGIN_SUCCESS action
- `login.html` - Added Google Sign-In button
- `application.properties` - Added OAuth2 configuration
- `build.gradle` - Added OAuth2 client dependency

## Troubleshooting

### Common Issues:
1. **Circular Dependency Errors**: Fixed with `@Lazy` annotations
2. **Template Resolution**: Restart application after adding new templates
3. **OAuth2 Redirect URI Mismatch**: Ensure exact match in Google Console
4. **Missing Credentials**: Replace placeholder values with actual Google credentials

The Google OAuth2 integration is now fully functional and ready for use with proper Google Cloud Console configuration!
