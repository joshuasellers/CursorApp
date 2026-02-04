# File Processing Fullstack Application

A fullstack application built with **Spring Boot** (Java) and **React** that allows users to upload files, store them, and analyze their content. This application demonstrates modern web development practices with a clean, scalable architecture.

## Table of Contents

1. [Project Overview](#project-overview)
2. [Getting Started](#getting-started)
3. [How It Works](#how-it-works)
4. [Project Structure](#project-structure)
5. [Key Concepts Explained](#key-concepts-explained)
6. [API Documentation](#api-documentation)
7. [Testing](#testing)
8. [Common Tasks](#common-tasks)
9. [Troubleshooting](#troubleshooting)
10. [Glossary](#glossary)
11. [Extending the Application](#extending-the-application)
12. [Next Steps](#next-steps)

---

## Project Overview

### What This Application Does

This application allows users to:
- **Upload files** of various types (text, images, documents, etc.) via the "Select File" tab
- **View a list** of all uploaded files with their metadata
- **Analyze files** to get detailed information about their content
- **Download files** that were previously uploaded via the "Download File" tab
- **Delete files** from the system

### Technology Stack

- **Backend**: Spring Boot 3.2.0 (Java 17)
- **Frontend**: React 18.2.0
- **Database**: H2 (in-memory database)
- **Build Tool**: Gradle
- **HTTP Client**: Axios

### Architecture Overview

```
┌─────────────┐      ┌──────────────────────────────────┐      ┌─────────────┐
│   React     │─────▶│      Spring Boot API Layer       │─────▶│  H2 Database│
│   Frontend  │      │  ┌──────────┐    ┌──────────┐   │      │             │
│             │      │  │   REST   │    │ GraphQL  │   │      │             │
│             │◀─────│  │Controller│    │ Resolver │   │◀─────│             │
└─────────────┘      │  └────┬─────┘    └────┬─────┘   │      └─────────────┘
                     │       │               │         │
                     │       └───────┬───────┘         │
                     │               │                 │
                     │       ┌───────▼───────┐         │
                     │       │ Service Layer │         │
                     │       │  (Business    │         │
                     │       │   Logic)      │         │
                     │       └───────┬───────┘         │
                     │               │                 │
                     └───────────────┼─────────────────┘
                                     │
                                     ▼
                            ┌─────────────────┐
                            │ File Storage    │
                            │  (FileSystem)   │
                            └─────────────────┘
```

**Key Design Principle**: The service layer is decoupled from the API layer, allowing REST and GraphQL to coexist or be swapped independently. Business logic lives in services, while controllers/resolvers are thin adapters.

---

## Getting Started

### Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
  - Check: `java -version`
  - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
  - On macOS, you can install via Homebrew: `brew install openjdk@17`
  
- **Node.js 18** or higher and npm
  - Check: `node --version` and `npm --version`
  - Download: [Node.js](https://nodejs.org/)

- **Gradle 7.6** or higher (optional - the project includes Gradle Wrapper)
  - Check: `gradle --version`
  - The project includes a Gradle wrapper, so you don't need to install Gradle separately

### Step 1: Clone or Navigate to the Project

```bash
cd cursorApp/CursorApp
```

### Step 2: Set Up the Backend

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. **Set Java 17** (if you have multiple Java versions):
   ```bash
   export JAVA_HOME=$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home
   export PATH=$JAVA_HOME/bin:$PATH
   ```
   (On macOS with Homebrew - adjust for your system)

2. Build the project (this will download dependencies):
   ```bash
   ./gradlew build
   ```
   On Windows, use: `gradlew.bat build`
   
   **Note**: If you get Java version errors, make sure Java 17 is set (see step 1 above)

3. Run the backend:
   ```bash
   ./gradlew bootRun
   ```
   On Windows, use: `gradlew.bat bootRun`
   
   **Note**: Keep this terminal window open - the backend runs in this process

4. Verify the backend is running:
   - Open your browser and go to: `http://localhost:8080`
   - You should see a Spring Boot error page (this is normal - it means the server is running)
   - Check the H2 database console at: `http://localhost:8080/h2-console`
     - JDBC URL: `jdbc:h2:mem:testdb`
     - Username: `sa`
     - Password: (leave empty)

### Step 3: Set Up the Frontend

1. Open a new terminal window and navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the React development server:
   ```bash
   npm start
   ```

4. The frontend should automatically open in your browser
   - **Primary port**: `http://localhost:3000`
   - **Alternative port**: If port 3000 is in use, React will automatically use `http://localhost:3001`
   - The backend CORS is configured to support both ports

### Step 4: Verify Everything Works

1. Make sure both backend (port 8080) and frontend (port 3000 or 3001) are running
2. In the browser, you should see the File Processing Application interface with two tabs:
   - **Select File**: Upload and manage files
   - **Download File**: Browse and download files from storage
3. Try uploading a text file using the "Select File" tab
4. Check that the file appears in the list and you can view its analysis
5. Switch to the "Download File" tab to download files

---

## How It Works

### The Big Picture

This is a **fullstack application**, meaning it has two main parts:

1. **Frontend (React)**: What users see and interact with in their web browser
2. **Backend (Spring Boot)**: The server that handles business logic, stores data, and processes files

These two parts communicate over the internet using **HTTP requests** (the same protocol that powers the web).

### Request Flow: What Happens When You Upload a File

Let's trace through what happens step-by-step when you upload a file:

1. **User selects a file** in the React UI (`FileUpload` component)
   - The file is selected from the user's computer

2. **React sends the file to the backend**
   - The `FileUpload` component calls `uploadFile()` from the API service
   - This sends an HTTP POST request to `http://localhost:8080/api/files/upload`
   - The file is sent as `multipart/form-data` (the standard way to send files over HTTP)

3. **Backend receives the request** (`FileController`)
   - The `FileController` receives the HTTP request
   - It extracts the file from the request

4. **FileService processes the file**
   - Generates a unique filename to prevent conflicts
   - Saves the file to the filesystem (in the `uploads/` directory)
   - Creates a `FileMetadata` object with information about the file

5. **FileMetadata is saved to the database**
   - The `FileMetadataRepository` saves the metadata to the H2 database
   - This stores information like filename, size, type, upload date, etc.

6. **FileAnalysisService analyzes the file**
   - For text files: counts words, lines, characters
   - For images: identifies format
   - Extracts file extension, MIME type, etc.

7. **Backend returns a response**
   - The controller converts the `FileMetadata` entity to a `FileUploadResponse` DTO
   - Returns this as JSON to the frontend

8. **React displays the result**
   - The frontend receives the response
   - Updates the UI to show the new file in the list
   - User can now view the file's analysis

### Component Interaction

The application follows a **layered architecture**:

```
Controller (API Layer)
    ↓ calls
Service (Business Logic Layer)
    ↓ calls
Repository (Data Access Layer)
    ↓ queries
Database
```

**Example Flow:**
1. `FileController` receives HTTP request
2. `FileController` calls `FileService.uploadFile()`
3. `FileService` calls `FileMetadataRepository.save()`
4. `FileMetadataRepository` saves to H2 database
5. Response flows back up the layers

### Data Flow

Data moves through the application in this pattern:

```
File (from user)
    ↓
MultipartFile (HTTP request)
    ↓
FileService processes → FileMetadata (Entity)
    ↓
FileMetadataRepository saves to Database
    ↓
FileMapper converts Entity → DTO
    ↓
FileUploadResponse (DTO sent to frontend)
    ↓
React displays in UI
```

**Why DTOs?** We use DTOs (Data Transfer Objects) instead of sending entities directly because:
- Entities contain internal database details we don't want to expose
- DTOs give us control over what data clients see
- Makes it easier to change the database without breaking the API

---

## Project Structure

### Backend Structure

```
CursorApp/
├── backend/
├── src/
│   ├── main/
│   │   ├── java/com/cursorapp/
│   │   │   ├── CursorAppApplication.java    # Main application entry point
│   │   │   ├── api/
│   │   │   │   └── rest/
│   │   │   │       └── FileController.java  # REST API endpoints
│   │   │   ├── service/
│   │   │   │   ├── FileService.java         # File operations (upload, delete, etc.)
│   │   │   │   └── FileAnalysisService.java # File content analysis
│   │   │   ├── model/
│   │   │   │   └── FileMetadata.java       # Database entity
│   │   │   ├── repository/
│   │   │   │   └── FileMetadataRepository.java # Database access
│   │   │   ├── dto/
│   │   │   │   ├── request/                # Request DTOs
│   │   │   │   └── response/               # Response DTOs
│   │   │   ├── mapper/
│   │   │   │   └── FileMapper.java         # Entity ↔ DTO conversion
│   │   │   └── config/
│   │   │       └── WebConfig.java          # CORS configuration
│   │   └── resources/
│   │       └── application.yml             # Application configuration
│   └── test/                                # Unit tests
├── build.gradle                             # Gradle build configuration
└── settings.gradle                          # Gradle settings
```

**Key Files Explained:**

- **CursorAppApplication.java**: The main class that starts the Spring Boot application
- **FileController.java**: Handles HTTP requests (REST endpoints)
- **FileService.java**: Contains business logic for file operations
- **FileAnalysisService.java**: Analyzes file content (word count, etc.)
- **FileMetadata.java**: Represents a file record in the database
- **FileMetadataRepository.java**: Handles database operations (save, find, delete)
- **DTOs**: Data Transfer Objects for API responses
- **FileMapper.java**: Converts between entities and DTOs
- **application.yml**: Configuration (database, file upload limits, etc.)

### Frontend Structure

```
├── frontend/
├── public/
│   └── index.html              # HTML template
├── src/
│   ├── components/
│   │   ├── FileUpload.jsx      # File upload component
│   │   ├── FileList.jsx        # List of uploaded files
│   │   └── FileAnalysis.jsx    # File analysis display
│   ├── services/
│   │   └── api.js              # API client (Axios)
│   ├── App.jsx                 # Main application component
│   ├── App.css                 # Application styles
│   ├── index.js                # React entry point
│   └── index.css               # Global styles
│   ├── package.json                # Node.js dependencies
│   └── .gitignore                  # Git ignore rules
└── README.md                       # This file
```

**Key Files Explained:**

- **App.jsx**: Main component that orchestrates the application with tab navigation
- **FileUpload.jsx**: Handles file selection and upload (used in "Select File" tab)
- **FileList.jsx**: Displays list of uploaded files (used in both tabs with different modes)
- **FileAnalysis.jsx**: Shows detailed analysis of a selected file
- **api.js**: Contains functions to communicate with the backend API

### User Interface Features

The application features a **tab-based interface**:

- **Select File Tab**:
  - Upload files using drag-and-drop or file picker
  - View list of all uploaded files with metadata
  - View detailed file analysis (word count, line count, etc.)
  - Delete files from the system
  - Download files

- **Download File Tab**:
  - Browse all available files in storage
  - Click on any file to download it
  - View file metadata (name, size, type, upload date)
  - Quick download functionality

---

## Key Concepts Explained

### Layered Architecture

We organize code into **layers**, each with a specific responsibility:

1. **Controller Layer** (API Layer)
   - Handles HTTP requests and responses
   - Validates input
   - Calls service layer
   - Converts between HTTP and application data

2. **Service Layer** (Business Logic Layer)
   - Contains business logic (the "what" and "why")
   - Coordinates between repositories
   - Handles complex operations
   - API-agnostic (can be used by REST or GraphQL)

3. **Repository Layer** (Data Access Layer)
   - Handles database operations
   - Abstracts database details
   - Provides methods to save, find, delete data

**Why separate layers?**
- **Maintainability**: Easy to find and change code
- **Testability**: Can test each layer independently
- **Flexibility**: Can swap out database or API style without affecting other layers
- **Reusability**: Service layer can be used by multiple API styles

### DTO Pattern

**DTO** stands for **Data Transfer Object**. It's a simple object that carries data between layers.

**Why use DTOs instead of exposing entities directly?**

1. **Security**: Entities might contain sensitive data or internal IDs
2. **Stability**: Database structure can change without breaking the API
3. **Flexibility**: Can combine data from multiple entities
4. **Control**: Only expose what clients need

**Example:**
- `FileMetadata` (Entity) has: `id`, `fileName`, `storagePath`, `uploadDate`
- `FileUploadResponse` (DTO) has: `id`, `fileName`, `uploadDate` (no `storagePath` - clients don't need it)

### Service Layer

The service layer contains **business logic** - the core functionality of your application.

**Why put logic in services, not controllers?**

- **Reusability**: Same logic can be used by REST controllers, GraphQL resolvers, or scheduled tasks
- **Testability**: Easier to test business logic without HTTP concerns
- **Separation of Concerns**: Controllers handle HTTP, services handle business logic
- **API Scalability**: Can add GraphQL later without duplicating logic

### API Scalability

The architecture is designed to easily support **GraphQL** in the future:

1. **Service Layer Abstraction**: All business logic is in services that return DTOs
2. **DTO Pattern**: Clean data transfer objects usable by both REST and GraphQL
3. **Thin API Layer**: Controllers/resolvers are thin adapters that delegate to services
4. **Mapper Layer**: Centralized conversion logic ensures consistency

**To add GraphQL later:**
- Add Spring GraphQL dependency
- Create GraphQL resolvers that use the same service layer
- Define GraphQL schema
- Both REST and GraphQL can coexist on different endpoints

---

## API Documentation

### Base URL

All API endpoints are prefixed with: `http://localhost:8080/api/files`

### Endpoints

#### 1. Upload File

**POST** `/api/files/upload`

Uploads a file to the server.

**Request:**
- Method: `POST`
- Content-Type: `multipart/form-data`
- Body: Form data with `file` field

**Example using curl:**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@/path/to/your/file.txt"
```

**Response (201 Created):**
```json
{
  "id": 1,
  "fileName": "a1b2c3d4-e5f6-7890-abcd-ef1234567890.txt",
  "originalFileName": "file.txt",
  "fileType": "txt",
  "fileSize": 1024,
  "uploadDate": "2024-01-15T10:30:00",
  "mimeType": "text/plain"
}
```

#### 2. Get All Files

**GET** `/api/files`

Retrieves a list of all uploaded files.

**Request:**
- Method: `GET`
- No body required

**Example using curl:**
```bash
curl http://localhost:8080/api/files
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "fileName": "a1b2c3d4-e5f6-7890-abcd-ef1234567890.txt",
    "originalFileName": "file.txt",
    "fileType": "txt",
    "fileSize": 1024,
    "uploadDate": "2024-01-15T10:30:00",
    "mimeType": "text/plain"
  }
]
```

#### 3. Get File Analysis

**GET** `/api/files/{id}`

Retrieves file metadata and analysis for a specific file.

**Request:**
- Method: `GET`
- Path parameter: `id` (file ID)

**Example using curl:**
```bash
curl http://localhost:8080/api/files/1
```

**Response (200 OK):**
```json
{
  "metadata": {
    "id": 1,
    "fileName": "a1b2c3d4-e5f6-7890-abcd-ef1234567890.txt",
    "originalFileName": "file.txt",
    "fileType": "txt",
    "fileSize": 1024,
    "uploadDate": "2024-01-15T10:30:00",
    "mimeType": "text/plain"
  },
  "analysis": {
    "fileName": "file.txt",
    "fileSize": 1024,
    "mimeType": "text/plain",
    "fileExtension": "txt",
    "lineCount": 10,
    "wordCount": 50,
    "characterCount": 300,
    "contentType": "text"
  }
}
```

#### 4. Download File

**GET** `/api/files/{id}/download`

Downloads a file by its ID.

**Request:**
- Method: `GET`
- Path parameter: `id` (file ID)

**Example using curl:**
```bash
curl -O http://localhost:8080/api/files/1/download
```

**Response (200 OK):**
- Content-Type: Based on file's MIME type
- Body: File binary data
- Headers: `Content-Disposition: attachment; filename="original-filename.txt"`

#### 5. Delete File

**DELETE** `/api/files/{id}`

Deletes a file and its metadata.

**Request:**
- Method: `DELETE`
- Path parameter: `id` (file ID)

**Example using curl:**
```bash
curl -X DELETE http://localhost:8080/api/files/1
```

**Response (204 No Content):**
- Empty body

### Testing with Postman

1. Import the collection or create requests manually
2. Set base URL: `http://localhost:8080/api/files`
3. For file upload, use "form-data" body type with key "file" and type "File"

---

## Testing

### Running Backend Tests

Navigate to the `CursorApp/backend` directory and run:

```bash
cd CursorApp/backend
export JAVA_HOME=$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
./gradlew test
```

On Windows:
```bash
cd CursorApp\backend
gradlew.bat test
```

### Test Files

- **FileControllerTest**: Tests REST API endpoints using MockMvc
- **FileServiceTest**: Tests file service business logic (mocks repository)
- **FileAnalysisServiceTest**: Tests file analysis functionality
- **FileMetadataRepositoryTest**: Tests database operations using H2 test database

### Why Testing is Important

- **Confidence**: Ensures code works as expected
- **Documentation**: Tests show how code should be used
- **Refactoring**: Safe to change code when tests pass
- **Regression Prevention**: Catches bugs when making changes

### Running Frontend Tests

Navigate to the `CursorApp/frontend` directory and run:

```bash
cd CursorApp/frontend
npm test
```

---

## Common Tasks

### How to Add a New Endpoint

1. **Add method to Service** (`FileService.java`):
   ```java
   public void newOperation(Long id) {
       // Business logic here
   }
   ```

2. **Add DTO if needed** (in `dto/response/`):
   ```java
   public class NewResponse {
       // Response fields
   }
   ```

3. **Add endpoint to Controller** (`CursorApp/backend/src/main/java/com/cursorapp/api/rest/FileController.java`):
   ```java
   @GetMapping("/new-endpoint/{id}")
   public ResponseEntity<NewResponse> newEndpoint(@PathVariable Long id) {
       fileService.newOperation(id);
       return ResponseEntity.ok(newResponse);
   }
   ```

4. **Add mapper method** (`FileMapper.java`) if converting entities to DTOs

5. **Write tests** in `CursorApp/backend/src/test/java/com/cursorapp/api/rest/FileControllerTest.java`

### How to Add a New File Analysis Feature

1. **Modify FileAnalysisService** (`CursorApp/backend/src/main/java/com/cursorapp/service/FileAnalysisService.java`):
   ```java
   public Map<String, Object> analyzeFile(MultipartFile file) {
       Map<String, Object> analysis = new HashMap<>();
       // Add new analysis logic
       analysis.put("newMetric", calculateNewMetric(file));
       return analysis;
   }
   ```

2. **Update tests** in `CursorApp/backend/src/test/java/com/cursorapp/service/FileAnalysisServiceTest.java`

### How to Modify the Database Schema

1. **Modify Entity** (`CursorApp/backend/src/main/java/com/cursorapp/model/FileMetadata.java`):
   ```java
   @Column
   private String newField;
   ```

2. **H2 will auto-update** (because `ddl-auto: create-drop` in `CursorApp/backend/src/main/resources/application.yml`)
   - For production, you'd use database migrations (Flyway/Liquibase)

3. **Update DTOs** if the new field should be exposed via API

4. **Update mapper** to include new field in conversions

---

## Troubleshooting

### Backend Won't Start

**Problem**: Backend fails to start or shows errors

**Solutions:**
1. Check Java version: `java -version` (should be 17+)
2. Check if port 8080 is already in use:
   ```bash
   lsof -i :8080  # Mac/Linux
   netstat -ano | findstr :8080  # Windows
   ```
3. Delete `build/` directory and rebuild: `./gradlew clean build`
4. Check logs in the console for specific error messages

### Frontend Won't Connect to Backend

**Problem**: Frontend shows errors when trying to connect to backend

**Solutions:**
1. Verify backend is running on port 8080
2. Check CORS configuration in `WebConfig.java` (should allow both ports 3000 and 3001)
3. Check browser console for CORS errors
4. Verify API URL in `frontend/src/services/api.js` is correct (`http://localhost:8080/api/files`)
5. **If frontend is on port 3001**: Make sure you've restarted the backend after CORS changes
6. Check that both services are running:
   - Backend: `curl http://localhost:8080/api/files` should return JSON
   - Frontend: Check the URL in your browser (should be localhost:3000 or 3001)

### Files Not Uploading

**Problem**: File upload fails or files don't appear (400 error)

**Solutions:**
1. Check file size (max 10MB by default - see `application.yml`)
2. Check that the file is not empty (0 bytes)
3. Check `uploads/` directory exists and is writable (created automatically in `backend/uploads/`)
4. Check backend logs for errors
5. Check browser console (F12) for detailed error messages
6. Verify database is running (H2 console)
7. **If you see 400 error**: Check browser console for the specific error message - the backend now returns detailed error messages
8. Make sure you're using the "Select File" tab for uploading

### Database Data Disappears

**Problem**: Data is lost when restarting the application

**Explanation**: H2 is configured as an in-memory database (`jdbc:h2:mem:testdb`), so data is lost when the application stops. This is normal for development.

**Solution**: To persist data, change `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/testdb  # File-based instead of in-memory
```

### How to Check if Backend is Running

1. Open browser: `http://localhost:8080`
2. You should see a Spring Boot error page (means server is running)
3. Or check: `http://localhost:8080/api/files` (should return JSON array)

### How to Check if Frontend is Running

1. Open browser: `http://localhost:3000` (or `http://localhost:3001` if 3000 is in use)
2. You should see the application interface with "Select File" and "Download File" tabs
3. Check browser console (F12) for errors

### How to View Logs

**Backend logs**: Check the terminal where you ran `./gradlew bootRun`

**Frontend logs**: Check browser console (F12 → Console tab)

---

## Glossary

### General Concepts

**Fullstack Application**: An application that has both a frontend (what users see and interact with) and a backend (server that handles business logic and data storage). The frontend and backend communicate over the internet.

**API (Application Programming Interface)**: A set of rules and protocols that allows different software applications to communicate with each other. In this project, the React frontend communicates with the Spring Boot backend through REST API endpoints.

**Endpoint**: A specific URL (web address) where an API can be accessed. For example, `GET /api/files` is an endpoint that retrieves a list of files.

**HTTP Methods**: Actions that can be performed on resources:
- **GET**: Retrieve data (like reading a file)
- **POST**: Create new data (like uploading a file)
- **DELETE**: Remove data (like deleting a file)
- **PUT/PATCH**: Update existing data

**MIME Type**: A standard way to indicate the nature and format of a file (e.g., `text/plain` for text files, `image/jpeg` for JPEG images, `application/pdf` for PDFs).

**Multipart/Form-Data**: A way to send files over HTTP. When you upload a file through a web form, it uses this format.

### Backend Terms

**Spring Boot**: A Java framework that makes it easy to create web applications. It handles a lot of the setup and configuration automatically, so you can focus on writing your application logic.

**Gradle**: A build tool for Java projects. It manages dependencies (external libraries your project needs) and compiles your code. Think of it as a recipe that tells your computer how to build your application.

**JPA (Java Persistence API)**: A Java standard for managing database operations. It lets you work with databases using Java objects instead of writing SQL queries directly.

**Entity**: A Java class that represents a table in your database. For example, `FileMetadata` is an entity that represents file information stored in the database.

**Repository**: A component that handles database operations (like saving, finding, or deleting data). It's like a helper that knows how to talk to the database.

**Service Layer**: The part of your application that contains business logic (the "what" and "why" of your application). Services use repositories to access data and perform operations.

**Controller**: The part of your application that handles HTTP requests from clients. It receives requests, calls the appropriate service, and returns responses.

**DTO (Data Transfer Object)**: A simple object used to transfer data between different parts of your application (like between the backend and frontend). DTOs don't contain business logic, just data.

**Mapper**: A component that converts between entities (database objects) and DTOs (API response objects). This keeps your database structure separate from what you expose to clients.

**H2 Database**: A lightweight, in-memory database written in Java. It's perfect for development and testing because it doesn't require a separate database server installation.

**In-Memory Database**: A database that stores data in your computer's RAM instead of on disk. When the application stops, the data is lost. Good for testing, but not for production.

**CORS (Cross-Origin Resource Sharing)**: A security feature that allows your React frontend (running on one port, like 3000 or 3001) to make requests to your Spring Boot backend (running on another port, like 8080). Without CORS configuration, browsers block these requests for security reasons. This application is configured to support both ports 3000 and 3001.

**Mock**: In testing, a mock is a fake object that simulates the behavior of a real object. For example, you might mock a repository so you can test a service without actually connecting to a database.

**Unit Test**: A test that checks if a single component (like a method or class) works correctly in isolation, usually by mocking its dependencies.

**Integration Test**: A test that checks if multiple components work together correctly, often using a real database.

### Frontend Terms

**React**: A JavaScript library for building user interfaces. It lets you create reusable components (like buttons, forms, lists) and build complex UIs by combining them.

**Component**: A reusable piece of UI code in React. For example, `FileUpload` is a component that handles file uploading functionality.

**JSX**: A syntax extension for JavaScript that lets you write HTML-like code in your JavaScript files. React uses JSX to describe what the UI should look like.

**Axios**: A JavaScript library that makes it easy to send HTTP requests to your backend API. It's like a messenger between your frontend and backend.

**State Management**: The way your React application keeps track of data that can change (like a list of uploaded files). When state changes, React automatically updates the UI.

**Responsive Design**: A design approach that makes your application look good and work well on different screen sizes (desktop, tablet, mobile).

**CSS (Cascading Style Sheets)**: A language used to style and format web pages. It controls colors, fonts, layouts, and visual appearance.

### API Terms

**REST (Representational State Transfer)**: A style of designing web APIs. REST APIs use standard HTTP methods (GET, POST, DELETE) and URLs to perform operations. It's the most common way to build APIs.

**RESTful**: An API that follows REST principles. RESTful APIs are simple, predictable, and easy to use.

**GraphQL**: An alternative to REST for building APIs. Instead of having multiple endpoints, GraphQL has a single endpoint where clients can request exactly the data they need. More flexible than REST but also more complex.

**Query (GraphQL)**: A request to read/fetch data in GraphQL. Similar to GET requests in REST.

**Mutation (GraphQL)**: A request to modify data (create, update, delete) in GraphQL. Similar to POST/PUT/DELETE requests in REST.

**Resolver (GraphQL)**: A function that handles a GraphQL query or mutation. It's similar to a controller method in REST.

**Schema (GraphQL)**: A description of what data types and operations are available in a GraphQL API. It's like a contract that defines what the API can do.

### Architecture Terms

**Layered Architecture**: An organization pattern where code is divided into layers (like Controller → Service → Repository). Each layer has a specific responsibility, making the code easier to understand and maintain.

**Separation of Concerns**: A design principle where different parts of your application handle different responsibilities. For example, controllers handle HTTP requests, services handle business logic, and repositories handle database operations.

**API-Agnostic**: Code that doesn't depend on a specific API style (REST or GraphQL). Service layer code is API-agnostic because it can be used by both REST controllers and GraphQL resolvers.

**Thin Layer**: A component that does minimal work and mostly delegates to other components. Controllers are "thin" because they just receive requests and call services, rather than containing business logic.

**Decoupled**: Components that are independent of each other. If components are decoupled, you can change one without affecting the others.

**MVP (Minimum Viable Product)**: The simplest version of a product that has enough features to be useful. In this case, a working file upload and analysis application.

### Testing Terms

**JUnit**: A testing framework for Java. It provides annotations and assertions to write and run tests.

**Mockito**: A Java library for creating mock objects in tests. It helps you test components in isolation.

**MockMvc**: A Spring Boot testing tool that simulates HTTP requests to your controllers, allowing you to test your REST API without starting a full web server.

**Test Coverage**: A measure of how much of your code is tested. Higher coverage means more of your code has been tested.

### Development Tools

**IDE (Integrated Development Environment)**: A software application that provides tools for writing, testing, and debugging code. Examples include IntelliJ IDEA, Eclipse, VS Code, and Cursor.

**Package Manager**: A tool that manages external libraries your project depends on. For Java, Gradle or Maven are package managers. For JavaScript/React, npm or yarn are package managers.

**Dependency**: An external library or framework that your project uses. For example, Spring Boot, React, and Axios are all dependencies.

**Build**: The process of compiling your code, running tests, and packaging your application so it can be run.

**Compile**: Converting your source code (human-readable) into machine-readable code that can be executed.

### File System Terms

**FileSystem**: The way your operating system organizes and stores files on disk. In this project, uploaded files are stored in the filesystem, while metadata is stored in the database.

**Storage Path**: The location where a file is stored on the filesystem (e.g., `/uploads/file123.txt`).

**Primary Key**: A unique identifier for each record in a database table. In this project, each file has an `id` that serves as its primary key.

**Metadata**: Data about data. File metadata includes information like file name, size, type, and upload date - but not the actual file content.

---

## Extending the Application

This codebase is designed to be easily extensible. You can quickly add new domains (Users, Products, Orders, etc.) by following the established patterns.

### Quick Start: Adding a New Domain

The fastest way to add a new domain is to follow the **Domain Template Guide** located at `docs/DOMAIN_TEMPLATE.md`. This guide provides a complete example using a User domain.

### Architecture Patterns

The application uses several base classes and interfaces that make extension easy:

1. **BaseEntity** - All entities extend this to get `id`, `createdAt`, `updatedAt`
2. **BaseRepository** - Generic repository interface for common operations
3. **BaseService** - Service interface with standard CRUD methods
4. **BaseController** - Abstract controller with standard REST endpoints
5. **BaseMapper** - Mapper interface for Entity ↔ DTO conversion

### Key Features for Extension

- **Global Exception Handling** - Consistent error responses across all endpoints
- **API Response Wrapper** - Standardized `ApiResponse<T>` format
- **Validation Framework** - Bean Validation with custom validators
- **Storage Service Interface** - Swappable storage implementations
- **Generic Frontend Components** - Reusable `DataList`, `DataForm`, `DataView`
- **Custom Hooks** - `useApi` and `useData` for frontend CRUD operations

### Example: Adding a User Domain

1. Create `User` entity extending `BaseEntity`
2. Create `UserRepository` extending `BaseRepository<User>`
3. Create `UserService` implementing `BaseService<User>`
4. Create DTOs (`UserRequest`, `UserResponse`)
5. Create `UserMapper` for conversions
6. Create `UserController` using `ApiResponse` wrapper

See `docs/DOMAIN_TEMPLATE.md` for the complete code example.

### Time to Add New Domain

Following the template, you can add a complete new domain (backend + frontend) in **15-30 minutes**.

### Configuration Profiles

The application supports multiple environments:
- **Development**: `application-dev.yml` (in-memory H2, debug logging)
- **Production**: `application-prod.yml` (file-based H2, info logging)

Set the active profile with: `spring.profiles.active=dev`

### API Documentation

Once the application is running, visit:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Next Steps

### Ideas for Extending the Application

1. **User Authentication**: Add login/signup functionality
2. **File Categories**: Allow users to organize files into folders/categories
3. **Search Functionality**: Search files by name, type, or content
4. **File Preview**: Preview images, PDFs, or text files in the browser
5. **Batch Operations**: Upload or delete multiple files at once
6. **File Sharing**: Generate shareable links for files
7. **Advanced Analysis**: Add more analysis features (sentiment analysis for text, image recognition, etc.)
8. **File Versioning**: Keep track of file versions when re-uploading
9. **Drag and Drop Improvements**: Enhanced drag-and-drop with progress indicators
10. **File Type Filtering**: Filter files by type in the download tab

### How to Add GraphQL Support

1. **Add GraphQL dependency** to `CursorApp/backend/build.gradle`:
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-graphql'
   ```

2. **Create GraphQL schema** in `CursorApp/backend/src/main/resources/graphql/schema.graphqls`:
   ```graphql
   type Query {
       files: [File]
       file(id: ID!): File
   }
   
   type Mutation {
       uploadFile(file: Upload!): File
       deleteFile(id: ID!): Boolean
   }
   
   type File {
       id: ID!
       fileName: String!
       originalFileName: String!
       fileSize: Int!
       uploadDate: String!
   }
   ```

3. **Create GraphQL resolvers** in `CursorApp/backend/src/main/java/com/cursorapp/api/graphql/`:
   ```java
   @Component
   public class FileQueryResolver implements GraphQLQueryResolver {
       private final FileService fileService;
       // Implement queries
   }
   ```

4. **Both REST and GraphQL can coexist** on different endpoints

### How to Switch to a Production Database

1. **Choose a database** (PostgreSQL, MySQL, etc.)

2. **Add dependency** to `CursorApp/backend/build.gradle` (if not already present):
   ```gradle
   runtimeOnly 'org.postgresql:postgresql'
   ```

3. **Update `CursorApp/backend/src/main/resources/application.yml`**:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/mydb
       username: myuser
       password: mypassword
     jpa:
       hibernate:
         ddl-auto: validate  # Don't auto-create tables in production
   ```

4. **Use database migrations** (Flyway or Liquibase) for schema changes

---

## License

This project is created for educational purposes and technical interviews.

---

## Support

If you encounter issues:
1. Check the [Troubleshooting](#troubleshooting) section
2. Review the logs (backend console or browser console)
3. Verify all prerequisites are installed correctly
4. Ensure both backend and frontend are running

Happy coding! 🚀

