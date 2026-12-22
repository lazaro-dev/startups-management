// Repassa /api ao backend no `ng serve`. No container, API_PROXY_TARGET aponta para o serviço
// `backend` (docker-compose.dev.yml); fora dele, para o backend local.
export default {
  '/api': {
    target: process.env.API_PROXY_TARGET ?? 'http://localhost:8080',
    secure: false,
  },
};
