/** Usuário logado, como a API devolve em `/auth/login` e `/auth/me`. */
export interface CurrentUser {
  /** Código da entidade. */
  code: number;
  name: string;
  login: string;
  /** Códigos dos papéis ativos (ver `PAPEL`); definem as permissões. */
  roles: number[];
  hasPhoto: boolean;
}

export interface LoginResponse {
  token: string;
  expiresAt: string;
  user: CurrentUser;
}

export interface NavigationItem {
  /** Grupo do menu. Ex.: `Acompanhamento`. */
  section: string;
  label: string;
  route: string;
  icon: string;
  /** Papéis que veem o item. O Administrador do Sistema vê todos. */
  roles: number[];
  badge?: string;
}
