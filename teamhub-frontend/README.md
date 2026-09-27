# TeamHub Frontend

React + Vite frontend for the TeamHub Spring Boot backend.

## Requirements
- Node.js 20+ recommended
- TeamHub Spring Boot backend running on `http://localhost:8080`

## Run

```bash
npm install
npm run dev
```

Open the URL printed by Vite, normally `http://localhost:5173`.

## API base URL

Create a `.env` file:

```env
VITE_API_BASE_URL=http://localhost:8080
```

The frontend currently uses these backend routes:
- `POST /auth/login`
- `POST /users`
- `GET /users`
- `GET /teams`
- `POST /teams`
- `GET /teams/{teamId}/requirements`
- `POST /team-requirements`
- `GET /users/{userId}/recommended-teams`
- `POST /join-requests`
- `GET /join-requests/team/{teamId}`
- `PUT /join-requests/{requestId}/accept`
- `PUT /join-requests/{requestId}/reject`

If a route in the backend differs, change it in `src/api/api.js`.

## Notes
Messaging is intentionally a placeholder ("In Progress"). WebSocket/chat is not implemented yet.
