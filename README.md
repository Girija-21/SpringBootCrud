# Files CRUD – Spring Boot (Assignment-Ready)

A clean Spring Boot REST API that performs **CRUD on the local file system**.

## Endpoints
- `POST /files` — Upload a file (multipart `file`)
- `GET  /files` — List files
- `GET  /files/{filename}` — Download a file
- `PUT  /files/{filename}` — Replace file (multipart `file`)
- `DELETE /files/{filename}` — Delete file

## Run
1. Install Java 17+ and Maven.
2. Configure storage path in `src/main/resources/application.properties`:
   ```properties
   file.upload-dir=uploads
   ```
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Test with Postman/cURL at `http://localhost:8080`.

## Notes
- Content type is auto-detected on download (fallback: `application/octet-stream`).
- Uploads overwrite existing files of the same name (simplifies demo).
