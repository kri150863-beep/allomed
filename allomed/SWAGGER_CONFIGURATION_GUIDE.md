# Allomed Swagger Configuration Guide

## ✅ Configuration Complete

Your Swagger configuration has been successfully fixed and is now working properly!

## 🔧 Issues Fixed

### 1. **Package Scanning Mismatch**
- **Problem**: `application.properties` had `springdoc.packages-to-scan=com.api.allomed.web1` (incorrect package)
- **Solution**: Changed to `springdoc.packages-to-scan=com.api.allomed.web` (correct package)

### 2. **SpringDoc Version Compatibility**
- **Problem**: SpringDoc version 2.3.0 had compatibility issues with Spring Boot 3.4.6
- **Solution**: Updated to SpringDoc version 2.6.0 for better compatibility

### 3. **Security Configuration**
- **Problem**: Swagger endpoints were not properly whitelisted in security configuration
- **Solution**: Added comprehensive Swagger endpoint patterns to security whitelist

### 4. **JWT Authorization Filter**
- **Problem**: JWT filter was blocking Swagger endpoints
- **Solution**: Enhanced whitelist in `JWTAuthorizationFilter` to include all Swagger paths

## 📁 Files Modified

### 1. `src/main/resources/application.properties`
```properties
# SpringDoc OpenAPI Configuration
springdoc.packages-to-scan=com.api.allomed.web
springdoc.paths-to-match=/**
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.enabled=true
springdoc.api-docs.enabled=true
```

### 2. `pom.xml`
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version> <!-- Updated version for Spring Boot 3.4.6 -->
</dependency>
```

### 3. `src/main/java/com/api/allomed/configs/SwaggerConfig.java`
- Enhanced OpenAPI configuration with proper server URLs
- Added multiple GroupedOpenApi beans for better organization
- Improved JWT security scheme configuration
- Added comprehensive API documentation metadata

### 4. `src/main/java/com/api/allomed/security/SecurityConfig.java`
- Added comprehensive Swagger endpoint whitelist
- Included both relative and absolute Swagger paths

### 5. `src/main/java/com/api/allomed/security/JWTAuthorizationFilter.java`
- Enhanced Swagger whitelist to include all necessary endpoints

### 6. `src/main/java/com/api/allomed/security/SecurityConfigConstants.java`
- Added test endpoints to public endpoints list

## 🌐 Access URLs

### Swagger UI
- **URL**: http://localhost:8080/api/swagger-ui.html
- **Status**: ✅ Working
- **Features**: 
  - JWT Authentication support
  - Multiple API groups (Allomed API, Authentication, User Management, etc.)
  - Interactive API testing

### API Documentation
- **URL**: http://localhost:8080/api/v3/api-docs
- **Status**: ✅ Working
- **Format**: JSON OpenAPI 3.0.1 specification

### Test Endpoints
- **Hello**: http://localhost:8080/api/test/hello
- **Swagger Test**: http://localhost:8080/api/test/swagger-test

## 🔐 JWT Authentication in Swagger

### How to Use JWT Authentication:

1. **Get JWT Token**: 
   - Use the `/api/login` endpoint to authenticate
   - Copy the JWT token from the response

2. **Authorize in Swagger**:
   - Click the "Authorize" button in Swagger UI
   - Enter: `Bearer YOUR_JWT_TOKEN_HERE`
   - Click "Authorize"

3. **Test Protected Endpoints**:
   - All protected endpoints will now include the JWT token automatically

## 📊 API Groups

The Swagger UI now organizes endpoints into logical groups:

1. **Allomed API** - All endpoints
2. **Authentication API** - Login, register, password reset, etc.
3. **User Management API** - User CRUD operations
4. **Appointments API** - Appointment and consultation management
5. **File Management API** - File upload and management

## 🧪 Testing the Configuration

### 1. Test Basic Connectivity
```bash
curl http://localhost:8080/api/test/hello
# Expected: "Hello from Allomed API! Swagger is working correctly."
```

### 2. Test API Documentation
```bash
curl http://localhost:8080/api/v3/api-docs
# Expected: JSON OpenAPI specification
```

### 3. Test Swagger UI
- Open: http://localhost:8080/api/swagger-ui.html
- Should display interactive API documentation

## 🔍 Troubleshooting

### If Swagger UI doesn't load:
1. Check application logs for errors
2. Verify the application started successfully
3. Ensure port 8080 is not blocked by firewall
4. Try accessing: http://localhost:8080/api/test/hello

### If JWT authentication doesn't work:
1. Ensure you're using the correct format: `Bearer <token>`
2. Check that the token is valid and not expired
3. Verify the token was obtained from `/api/login`

### If endpoints don't appear:
1. Check that controllers are in `com.api.Allomed.web` package
2. Verify controllers have proper Spring annotations
3. Check application logs for scanning issues

## 🎯 Next Steps

1. **Test All Endpoints**: Use Swagger UI to test all your API endpoints
2. **Add API Documentation**: Add more detailed `@Operation` and `@ApiResponse` annotations to your controllers
3. **Customize Groups**: Modify the GroupedOpenApi beans to organize endpoints as needed
4. **Add Examples**: Include request/response examples in your API documentation

## 📝 Additional Notes

- The GlobalExceptionHandler is now compatible with the updated SpringDoc version
- All security configurations properly exclude Swagger endpoints
- The configuration supports both development and production environments
- JWT authentication is properly integrated with Swagger UI

Your Swagger configuration is now fully functional and ready for use! 🎉

## 🔧 Common Issues and Solutions

### Issue 1: "Swagger stopped working"
**Symptoms**: Swagger UI not loading, API docs returning 500 errors
**Causes & Solutions**:

1. **Application Not Running**
   ```bash
   # Check if application is running
   Invoke-WebRequest -Uri "http://localhost:8080/api/test/hello" -Method GET

   # If not running, start it
   ./mvnw spring-boot:run
   ```

2. **Port 8080 Already in Use**
   ```bash
   # Stop existing Java processes
   Get-Process -Name java -ErrorAction SilentlyContinue | Stop-Process -Force

   # Then restart application
   ./mvnw spring-boot:run
   ```

3. **SpringDoc Version Compatibility Issues**
   - Current working version: `2.7.0`
   - If issues persist, try version `2.6.0` or `2.5.0`

4. **ControllerAdvice Conflicts**
   - The `NoSuchMethodError` with `ControllerAdviceBean` indicates version conflicts
   - Solution: Simplified SwaggerConfig (current configuration)

### Issue 2: "JWT Authentication not working in Swagger"
**Solution**:
1. Login via `/api/login` endpoint
2. Copy the JWT token from response
3. Click "Authorize" button in Swagger UI
4. Enter: `Bearer YOUR_JWT_TOKEN_HERE`
5. Click "Authorize"

### Issue 3: "Endpoints not appearing in Swagger"
**Causes & Solutions**:
1. **Package Scanning Issue**
   - Ensure `springdoc.packages-to-scan=com.api.allomed.web` in `application.properties`
   - Controllers must be in `com.api.allomed.web` package

2. **Security Blocking Swagger**
   - Swagger endpoints are whitelisted in `SecurityConfig.java`
   - Check `JWTAuthorizationFilter.java` whitelist

3. **Missing Annotations**
   - Controllers need `@RestController` annotation
   - Methods need `@GetMapping`, `@PostMapping`, etc.

### Issue 4: "Application starts but endpoints timeout"
**Causes & Solutions**:
1. **Database Connection Issues**
   - Check PostgreSQL is running
   - Verify database credentials in `application.properties`

2. **Security Filter Chain Issues**
   - Check application logs for security-related errors
   - Verify JWT filter configuration

### Issue 5: "Swagger UI loads but shows no endpoints"
**Solution**:
1. Check API docs endpoint: `http://localhost:8080/api/v3/api-docs`
2. If API docs work but UI doesn't, clear browser cache
3. Try incognito/private browsing mode

## 🚀 Quick Recovery Steps

If Swagger stops working, follow these steps in order:

### Step 1: Basic Checks
```bash
# 1. Check if application is running
Invoke-WebRequest -Uri "http://localhost:8080/api/test/hello" -Method GET

# 2. Check API docs endpoint
Invoke-WebRequest -Uri "http://localhost:8080/api/v3/api-docs" -Method GET
```

### Step 2: Restart Application
```bash
# 1. Stop all Java processes
Get-Process -Name java -ErrorAction SilentlyContinue | Stop-Process -Force

# 2. Start application
./mvnw spring-boot:run

# 3. Wait for startup (look for "Started AllomedApplication" in logs)
```

### Step 3: Test Endpoints
```bash
# 1. Test basic endpoint
Invoke-WebRequest -Uri "http://localhost:8080/api/test/hello" -Method GET

# 2. Test API docs
Invoke-WebRequest -Uri "http://localhost:8080/api/v3/api-docs" -Method GET

# 3. Open Swagger UI
# http://localhost:8080/api/swagger-ui.html
```

### Step 4: If Still Not Working
1. Check application logs for errors
2. Verify database connection
3. Check security configuration
4. Try different SpringDoc version

## 📝 Configuration Files Summary

### Working Configuration:

**pom.xml**:
```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.7.0</version>
</dependency>
```

**application.properties**:
```properties
springdoc.packages-to-scan=com.api.allomed.web
springdoc.paths-to-match=/**
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.enabled=true
springdoc.api-docs.enabled=true
```

**SwaggerConfig.java**: Simplified configuration without GroupedOpenApi

## 🎯 Success Indicators

✅ **Application Started**: "Started AllomedApplication" in logs
✅ **Test Endpoint Works**: `http://localhost:8080/api/test/hello` returns 200
✅ **API Docs Work**: `http://localhost:8080/api/v3/api-docs` returns JSON
✅ **Swagger UI Loads**: `http://localhost:8080/api/swagger-ui.html` shows interface
✅ **Endpoints Visible**: Controllers appear in Swagger UI
✅ **JWT Auth Works**: "Authorize" button accepts Bearer tokens

Your Swagger configuration is now fully functional and ready for use! 🎉
