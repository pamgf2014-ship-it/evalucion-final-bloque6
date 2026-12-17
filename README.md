# Sistema de Renta de Vehículos

Proyecto de evaluación final desarrollado con **Spring Boot 3**, **Angular** y **PostgreSQL 17 (Docker)**.

## Requisitos
- Docker Desktop
- Java 21 (JDK)
- Node.js y npm

## Cómo ejecutar el proyecto

### 1. Base de datos (PostgreSQL en Docker)
El contenedor debe estar encendido (`java-python-final-project`). Los scripts SQL se encuentran en la carpeta `/database`.

### 2. Backend (Spring Boot)
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
API disponible en: `http://localhost:8080/api`

### 3. Frontend (Angular)
```powershell
cd frontend
npm install
npm start
```
Aplicación disponible en: `http://localhost:4200`

## Credenciales de prueba
- **Número de empleado:** `EMP001`
- **Contraseña:** `admin123`

## Pruebas unitarias
```powershell
cd backend
.\mvnw.cmd test -Dtest=RentaServiceTest
```