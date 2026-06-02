# BudgetApp - System Zarządzania Wydatkami Grupowymi 💰

## 📝 Opis projektu
BudgetApp to fullstackowa aplikacja stworzona w ramach przedmiotu **Programowanie aplikacji serwerowych i rozproszonych Java**. 
Aplikacja umożliwia użytkownikom śledzenie swoich finansów, tworzenie grup znajomych oraz zautomatyzowane dzielenie i rozliczanie wspólnych wydatków (np. za wyjście na pizzę). 

Kluczowe funkcjonalności:
* Logowanie i autoryzacja za pomocą tokenów JWT.
* Komunikacja z backendem w całości oparta na architekturze **GraphQL**.
* Zarządzanie grupami, zapraszanie członków oraz automatyczny podział kosztów na wybranych dłużników.
* Dwuetapowy proces spłaty długów (oznaczenie jako opłacone przez dłużnika i potwierdzenie przez wierzyciela).
* Powiadomienia w czasie rzeczywistym z wykorzystaniem **WebSockets** (protokół STOMP).

## 👨‍💻 Autor
* **Imię i Nazwisko:** [Twoje Imię i Nazwisko]
* **Numer albumu:** [Twój numer indeksu]
* **Grupa laboratoryjna:** [Twoja grupa]

## 🛠 Technologie i narzędzia
Projekt to monorepozytorium (monorepo) składające się z dwóch głównych modułów, w pełni skonteneryzowanych przy użyciu Dockera:

**Backend:**
* Java 25
* Spring Boot (Web, Security, Data JPA)
* Spring for GraphQL
* Spring WebSocket (STOMP)
* Baza danych: MySQL 8.4

**Frontend:**
* Node.js 24 / React (Vite)

**CI/CD:**
* GitHub Actions
* SonarCloud (statyczna analiza kodu)

## 🚀 Jak uruchomić projekt lokalnie?

Wymagania wstępne: zainstalowany **Docker** oraz **Docker Compose**.

1. Sklonuj repozytorium na swój dysk:
   ```bash
   git clone [https://github.com/twoj-uzytkownik/fullstack-app.git](https://github.com/twoj-uzytkownik/fullstack-app.git)
   cd fullstack-app