# Doctor-Secretary Relationship API Guide

## Overview

This guide documents the API endpoints and methods for managing doctor-secretary relationships in the allomed system. The functionality allows you to:

- Assign secretaries to doctors
- Retrieve lists of secretaries for a given doctor
- Retrieve lists of doctors for a given secretary
- Manage relationship status (ACTIVE, INACTIVE, etc.)
- Count relationships and check existence

## Key Components

### 1. Repository Methods (`DoctorSecretaryRepository`)

#### Basic Queries
- `findByDoctor(User doctor)` - Find relationships by doctor entity
- `findByDoctorId(Long doctorId)` - Find relationships by doctor ID
- `findBySecretaryId(Long secretaryId)` - Find relationships by secretary ID

#### Secretary Retrieval
- `findSecretariesByDoctorId(Long doctorId)` - **Main method to get secretaries for a doctor**
- `findSecretariesByDoctorIdAndStatus(Long doctorId, String status)` - Get active secretaries

#### Doctor Retrieval
- `findDoctorsBySecretaryId(Long secretaryId)` - Get doctors for a secretary
- `findDoctorsBySecretaryIdAndStatus(Long secretaryId, String status)` - Get active doctors

#### Utility Methods
- `existsByDoctorIdAndSecretaryId(Long doctorId, Long secretaryId)` - Check relationship existence
- `findByDoctorIdAndSecretaryId(Long doctorId, Long secretaryId)` - Get specific relationship
- `countSecretariesByDoctorId(Long doctorId)` - Count secretaries for doctor
- `countDoctorsBySecretaryId(Long secretaryId)` - Count doctors for secretary

### 2. Service Methods (`DoctorSecretaryService`)

#### Primary Methods
```java
// Get all secretaries for a doctor
List<User> getSecretariesForDoctor(Long doctorId)

// Get only active secretaries for a doctor
List<User> getActiveSecretariesForDoctor(Long doctorId)

// Assign a secretary to a doctor
DoctorSecretary assignSecretaryToDoctor(Long doctorId, Long secretaryId, String status)

// Remove secretary from doctor
boolean removeSecretaryFromDoctor(Long doctorId, Long secretaryId)
```

#### Management Methods
```java
// Update relationship status
DoctorSecretary updateRelationshipStatus(Long doctorId, Long secretaryId, String newStatus)

// Check if relationship exists
boolean relationshipExists(Long doctorId, Long secretaryId)

// Get specific relationship
DoctorSecretary getRelationship(Long doctorId, Long secretaryId)
```

### 3. REST API Endpoints

#### Get Secretaries for Doctor
```http
GET /api/doctor-secretary/doctor/{doctorId}/secretaries
GET /api/doctor-secretary/doctor/{doctorId}/secretaries/active
```

**Example Usage:**
```bash
# Get all secretaries for doctor with ID 1
curl -X GET "http://localhost:8080/api/doctor-secretary/doctor/1/secretaries" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get only active secretaries
curl -X GET "http://localhost:8080/api/doctor-secretary/doctor/1/secretaries/active" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Response:**
```json
[
  {
    "id": 2,
    "firstName": "Jane",
    "lastName": "Smith",
    "email": "jane.smith@example.com",
    "role": {
      "id": 3,
      "name": "SECRETARY"
    }
  },
  {
    "id": 3,
    "firstName": "Alice",
    "lastName": "Johnson",
    "email": "alice.johnson@example.com",
    "role": {
      "id": 3,
      "name": "SECRETARY"
    }
  }
]
```

#### Get Doctors for Secretary
```http
GET /api/doctor-secretary/secretary/{secretaryId}/doctors
GET /api/doctor-secretary/secretary/{secretaryId}/doctors/active
```

#### Assign Secretary to Doctor
```http
POST /api/doctor-secretary/assign
Content-Type: application/json

{
  "doctorId": 1,
  "secretaryId": 2,
  "status": "ACTIVE"
}
```

**Alternative with parameters:**
```http
POST /api/doctor-secretary/assign-params?doctorId=1&secretaryId=2&status=ACTIVE
```

#### Remove Secretary from Doctor
```http
DELETE /api/doctor-secretary/remove?doctorId=1&secretaryId=2
```

#### Update Relationship Status
```http
PUT /api/doctor-secretary/update-status?doctorId=1&secretaryId=2&newStatus=INACTIVE
```

#### Check Relationship Existence
```http
GET /api/doctor-secretary/exists?doctorId=1&secretaryId=2
```

**Response:**
```json
true
```

#### Count Relationships
```http
GET /api/doctor-secretary/doctor/{doctorId}/count
GET /api/doctor-secretary/secretary/{secretaryId}/count
```

## Usage Examples

### 1. Java Service Usage

```java
@Autowired
private DoctorSecretaryService doctorSecretaryService;

// Get all secretaries for a doctor
public List<User> getDoctorSecretaries(Long doctorId) {
    return doctorSecretaryService.getSecretariesForDoctor(doctorId);
}

// Get only active secretaries
public List<User> getActiveDoctorSecretaries(Long doctorId) {
    return doctorSecretaryService.getActiveSecretariesForDoctor(doctorId);
}

// Assign a secretary to a doctor
public void assignSecretary(Long doctorId, Long secretaryId) {
    try {
        DoctorSecretary relationship = doctorSecretaryService
            .assignSecretaryToDoctor(doctorId, secretaryId, "ACTIVE");
        System.out.println("Successfully assigned secretary to doctor");
    } catch (IllegalArgumentException e) {
        System.err.println("Assignment failed: " + e.getMessage());
    }
}

// Check if doctor has any secretaries
public boolean doctorHasSecretaries(Long doctorId) {
    return doctorSecretaryService.countSecretariesForDoctor(doctorId) > 0;
}
```

### 2. Frontend JavaScript Usage

```javascript
// Get secretaries for a doctor
async function getSecretariesForDoctor(doctorId) {
    try {
        const response = await fetch(`/api/doctor-secretary/doctor/${doctorId}/secretaries`, {
            headers: {
                'Authorization': `Bearer ${jwtToken}`,
                'Content-Type': 'application/json'
            }
        });
        
        if (response.ok) {
            const secretaries = await response.json();
            return secretaries;
        } else {
            throw new Error('Failed to fetch secretaries');
        }
    } catch (error) {
        console.error('Error fetching secretaries:', error);
        return [];
    }
}

// Assign secretary to doctor
async function assignSecretaryToDoctor(doctorId, secretaryId) {
    try {
        const response = await fetch('/api/doctor-secretary/assign', {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${jwtToken}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                doctorId: doctorId,
                secretaryId: secretaryId,
                status: 'ACTIVE'
            })
        });
        
        if (response.ok) {
            const relationship = await response.json();
            console.log('Successfully assigned secretary to doctor');
            return relationship;
        } else {
            throw new Error('Failed to assign secretary');
        }
    } catch (error) {
        console.error('Error assigning secretary:', error);
        return null;
    }
}
```

## Database Schema

The `doctor_secretaries` table structure:
```sql
CREATE TABLE doctor_secretaries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    secretary_id BIGINT NOT NULL,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (doctor_id) REFERENCES users(id),
    FOREIGN KEY (secretary_id) REFERENCES users(id),
    UNIQUE KEY unique_doctor_secretary (doctor_id, secretary_id)
);
```

## Status Values

Common status values used in the system:
- `ACTIVE` - Active relationship
- `INACTIVE` - Inactive relationship
- `SUSPENDED` - Temporarily suspended
- `TERMINATED` - Permanently terminated

## Error Handling

The API handles various error scenarios:

1. **Doctor not found** - Returns 404 when doctor ID doesn't exist
2. **Secretary not found** - Returns 404 when secretary ID doesn't exist
3. **Invalid roles** - Returns 400 when user roles are incorrect
4. **Relationship already exists** - Returns 400 when trying to create duplicate relationship
5. **Relationship not found** - Returns 404 when trying to update/delete non-existent relationship

## Security Considerations

- All endpoints require JWT authentication
- Role-based access control should be implemented
- Doctors should only access their own secretary relationships
- Secretaries should only access their assigned doctors
- Admin users can manage all relationships

## Testing

Use the Swagger UI to test the endpoints:
- **Swagger URL**: http://localhost:8080/api/swagger-ui.html
- Navigate to "Doctor-Secretary Management" section
- Use the "Authorize" button to add your JWT token
- Test the endpoints with sample data

## Next Steps

1. **Add role-based security** to restrict access based on user roles
2. **Implement audit logging** for relationship changes
3. **Add bulk operations** for managing multiple relationships
4. **Create notification system** for relationship status changes
5. **Add relationship history** tracking
