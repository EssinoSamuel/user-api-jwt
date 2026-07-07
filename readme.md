# API de Gestion des Utilisateurs

API REST sécurisée pour la gestion d'utilisateurs avec authentification JWT.

##  Stack Technique

- **Spring Boot** 3.5.16
- **Spring Security** avec JWT
- **Spring Data JPA**
- **H2 Database** (base de données embarquée)
- **Swagger/OpenAPI** pour la documentation
- **BCrypt** pour le hachage des mots de passe

## 📋 Prérequis

- Java 21
- Maven
- Postman (ou tout autre client API)

## 🚀 Lancement du projet

```bash
mvn spring-boot:run

L'application sera disponible sur : http://localhost:8083

📚 Documentation Swagger
La documentation interactive est disponible ici :

text
http://localhost:8083/swagger-ui.html
🔐 Flow d'authentification
1️⃣ Inscription
Endpoint : POST /api/auth/register

Body :

json
{
    "nom": "Samuel Tatchou",
    "email": "samuel@example.com",
    "motDePasse": "MonMotDePasse123"
}
Réponse (201 Created) :

json
{
    "id": 1,
    "nom": "Samuel Tatchou",
    "email": "samuel@example.com",
    "dateCreation": "2026-07-04T16:00:00"
}
2️⃣ Connexion
Endpoint : POST /api/auth/login

Body :

json
{
    "email": "samuel@example.com",
    "motDePasse": "MonMotDePasse123"
}
Réponse (200 OK) :

json
{
    "token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJzYW11ZWxAZXhhbXBsZS5jb20iLCJpYXQiOjE3ODMxNDI3NjUsImV4cCI6MTc4MzIyOTE2NX0.BMESByB6giyI1bleR84QdIymbl9wm6CFGy2uPB0FBmAwcpRPbYt35tkbR7F8aY0b"
}
3️⃣ Utiliser le token pour les endpoints protégés
Ajouter le token dans le header Authorization de chaque requête :

text
Authorization: Bearer <votre_token>
📋 Endpoints de l'API
Méthode	Endpoint	Description	Protection
POST	/api/auth/register	Créer un utilisateur	Public
POST	/api/auth/login	Authentification → JWT	Public
GET	/api/users	Lister les utilisateurs	JWT requis
GET	/api/users/{id}	Récupérer un utilisateur	JWT requis
PUT	/api/users/{id}	Modifier un utilisateur	JWT requis
DELETE	/api/users/{id}	Supprimer un utilisateur	JWT requis

src/main/java/com/tap/userapi/
├── controller/
│   ├── AuthController.java
│   └── UserController.java
├── service/
│   ├── AuthService.java
│   └── UserService.java
├── repository/
│   └── UserRepository.java
├── model/
│   └── User.java
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── UserResponse.java
│   ├── AuthResponse.java
│   └── UpdateUserRequest.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthFilter.java
│   ├── CustomUserDetailsService.java
│   └── SecurityConfig.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ErrorResponse.java
│   ├── ResourceNotFoundException.java
│   ├── EmailAlreadyExistsException.java
│   └── BadCredentialsException.java
└── config/
    ├── PasswordEncoderConfig.java
    └── OpenApiConfig.java

⚙️ Configuration
Le fichier application.properties contient les configurations principales :

Port : 8082

Base de données : H2 (mem:userdb)

Console H2 : http://localhost:8082/h2-console

Secret JWT : Configuré dans jwt.secret

Expiration JWT : 24h (86400000 ms)

🔧 Tests manuels
Inscription : POST /api/auth/register

Connexion : POST /api/auth/login → récupérer le token

Copier le token dans le header Authorization

Tester : GET /api/users avec le token

📝 Auteur
Samuel Essino - Formation 48 Full-Stack