# Virtual Try-On Web Application

A modern, AI-powered Virtual Try-On web application built with Spring Boot, Thymeleaf, and HuggingFace Diffusion models.

## Architecture

* **Backend**: Java 17, Spring Boot 3.2.5, Spring Security, Spring Data JPA.
* **Database**: PostgreSQL (Migrations managed by Flyway).
* **Frontend**: Thymeleaf with a modern dark glassmorphism design (Vanilla CSS, JS).
* **Storage**: Google Drive API integration for zero-cost image storage.
* **AI Engine**: `yisol/IDM-VTON` model running on Google Colab (via FastAPI/ngrok) or HuggingFace Spaces.

## Prerequisites

Before starting the app, you need to set up a few external services.

### 1. Database Setup
Ensure you have PostgreSQL installed and running.
Create a database named `tryondb`.
Update the credentials in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tryondb
    username: postgres
    password: your_password
```

### 2. Google Cloud Platform (OAuth2 & Drive API)
1. Go to the [Google Cloud Console](https://console.cloud.google.com/).
2. Create a new project.
3. Enable the **Google Drive API**.
4. Configure the OAuth Consent Screen.
5. Create OAuth 2.0 Client IDs (Web application).
   - Add Authorized redirect URIs: `http://localhost:8080/login/oauth2/code/google`
6. Copy the Client ID and Client Secret to `application.yml`:
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: "YOUR_GOOGLE_CLIENT_ID"
            client-secret: "YOUR_GOOGLE_CLIENT_SECRET"
```

### 3. Email SMTP Setup (For verification emails)
Update `application.yml` with your email credentials (e.g., Gmail App Password):
```yaml
spring:
  mail:
    username: your_email@gmail.com
    password: your_app_password
```

### 4. AI Backend Setup (Google Colab)
To use the free T4 GPU for image generation:
1. Upload `colab/idm_vton_server.ipynb` to Google Colab.
2. Run the notebook (Runtime -> Change runtime type -> T4 GPU).
3. The script will ask for an ngrok token (get one for free at ngrok.com).
4. The notebook will output a public ngrok URL (e.g., `https://xxxx-xx-xx...ngrok-free.app`).
5. Paste this URL into your `application.yml`:
```yaml
app:
  ai:
    colab:
      ngrok-url: "YOUR_NGROK_URL"
    mode: "colab" # Or "gradio" if using HF spaces fallback
```

## How to Start the App

Once the configuration in `application.yml` is complete, open a terminal in the root of the project (where `pom.xml` is located) and run:

```bash
# Using Maven Wrapper (Windows)
mvnw.cmd spring-boot:run

# Or using Maven directly if installed
mvn spring-boot:run
```

The app will start on `http://localhost:8080`.
Flyway will automatically create all the necessary database tables on the first run.
