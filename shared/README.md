# Shared Resources (Align Monorepo)

This folder contains shared specifications, constants, designs, and API schemas used across both the Next.js web application (`/web`) and the Android mobile native build (`/android-app`).

## Dynamic Schemas

### 1. User Profile (`/profiles/{userId}`)
```json
{
  "id": "string",
  "name": "string",
  "email": "string",
  "headline": "string",
  "bio": "string",
  "skills": "string[]",
  "interests": "string[]",
  "profilePhotoUrl": "string",
  "resumeUrl": "string",
  "resumeName": "string",
  "matchStatus": "number (0 = Connected, 1 = Passed)",
  "fcmToken": "string"
}
```

### 2. Job Class (`/jobs/{jobId}`)
```json
{
  "id": "string",
  "title": "string",
  "company": "string",
  "location": "string",
  "salary": "string",
  "skillsRequired": "string",
  "description": "string",
  "matchScore": "number (e.g. 94)",
  "isApplied": "boolean"
}
```

### 3. Messaging Channel (`/messages/{messageId}`)
```json
{
  "id": "string",
  "senderId": "string",
  "recipientId": "string",
  "text": "string",
  "timestamp": "number (epoch)"
}
```

## Global Constants

- **Support Email**: support@align.careers
- **Play Store Status**: Coming Soon (Beta Enrollment Active)
- **App Store Status**: Coming Soon
- **Platform Base URL**: https://align.careers
