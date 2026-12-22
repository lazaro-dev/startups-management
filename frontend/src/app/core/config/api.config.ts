/**
 * A API é chamada pelo mesmo endereço da página: no `ng serve`, o `proxy.conf.mjs` repassa `/api`
 * ao backend; no container de produção, quem repassa é o nginx (`nginx.conf`). Assim não há CORS e
 * o sistema funciona por qualquer endereço (localhost, rede local ou túnel).
 */
export const API_URL = '/api';
