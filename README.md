# BusinessWeb Project - Vue + Java + PostgreSQL

Final school project for the Web Programming course, using Vue + Vuetify for the frontend, Java for the backend, and PostgreSQL for the database.

A dynamic, cross-platform web application designed for the management, exploration, and promotion of local businesses. It works as a commercial and social ecosystem where users can discover new local businesses, interact with their posts, take advantage of promotions, and leave their reviews.

## Technologies
- **Frontend:** Vue.js + Vuetify (Vite + TypeScript) in `/ProyectoBusinessWeb`
- **Backend:** Java (Spring Boot / Maven) in `/backend`
- **Database:** PostgreSQL (backup in `/BD/BaseDato.backup`)
- **Assets:** Images in `/Fotos`

## How to run
1. Restore the PostgreSQL backup from `/BD/BaseDato.backup`.
2. Configure the database connection in `backend/src/main/resources/application.properties`.
3. Run the Java backend (Maven / Spring Boot).
4. In `/ProyectoBusinessWeb`:
   ```bash
   npm install
   npm run dev
