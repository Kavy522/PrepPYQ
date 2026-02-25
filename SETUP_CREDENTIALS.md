# Setting Up Application Credentials

## Google OAuth Setup

1. **Copy the template file:**
   ```bash
   cp src/main/resources/application.properties.template src/main/resources/application.properties
   ```

2. **Add your actual credentials:**
   - Open `src/main/resources/application.properties`
   - Replace `YOUR_GOOGLE_CLIENT_ID` with your actual Google OAuth client ID
   - Replace `YOUR_GOOGLE_CLIENT_SECRET` with your actual Google OAuth client secret

3. **Get Google OAuth Credentials:**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing one
   - Enable Google+ API or People API
   - Create OAuth 2.0 credentials for a web application
   - Add your redirect URI (e.g., `http://localhost:8080/login/oauth2/code/google`)

## Security Notes

- **Never commit** `application.properties` to version control
- The `.gitignore` file already prevents this
- Only share credentials securely with your team
- Consider using environment variables for production deployments
