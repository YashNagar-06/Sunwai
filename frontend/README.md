# Sunwai — Frontend

React · TypeScript · Vite · Tailwind CSS · shadcn/ui

## Structure

```
frontend/
├── src/
│   ├── components/   # Shared UI components
│   ├── pages/        # Route-level page components
│   ├── lib/          # Utilities, API client
│   └── main.tsx      # Entry point
├── public/
├── index.html
├── vite.config.ts
├── tailwind.config.ts
├── tsconfig.json
└── .env.example      # Env variable template (no real values)
```

## Run locally

```powershell
cp .env.example .env   # set VITE_API_BASE_URL=http://localhost:8080
npm ci
npm run dev
```

## Build

```powershell
npm run build
```

## Lint

```powershell
npm run lint
```
