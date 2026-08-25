import { defineStore } from "pinia";
import {
  approvePendingUser,
  fetchCurrentUser,
  loginWithPasswordApi,
  loginWithSmsApi,
  logoutApi,
  refreshAuthApi,
  registerAccountApi,
  sendSmsCodeApi
} from "../api/client";
import { normalizePhone } from "../auth/access";
import type {
  AuthPayload,
  RoleCode,
  RoleSummary,
  SmsScene,
  UserProfile
} from "../auth/types";

const STORAGE_KEY = "textile-erp-auth";

interface PersistedAuthState {
  accessToken: string | null;
  refreshToken: string | null;
  user: UserProfile | null;
}

function readPersistedState(): PersistedAuthState {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return { accessToken: null, refreshToken: null, user: null };
  }

  try {
    return JSON.parse(raw) as PersistedAuthState;
  } catch {
    return { accessToken: null, refreshToken: null, user: null };
  }
}

export const useAuthStore = defineStore("auth", {
  state: (): PersistedAuthState => ({
    accessToken: null,
    refreshToken: null,
    user: null
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.accessToken && state.refreshToken && state.user),
    roles: (state): RoleSummary[] => state.user?.roles ?? [],
    roleCodes: (state): RoleCode[] => state.user?.roles.map((role) => role.code) ?? [],
    permissions: (state): string[] => state.user?.permissions ?? [],
    isSuperAdmin: (state) => state.user?.isSuperAdmin ?? false,
    displayName: (state) => state.user?.displayName ?? state.user?.phone ?? "访客"
  },
  actions: {
    hydrate() {
      const persisted = readPersistedState();
      this.accessToken = persisted.accessToken;
      this.refreshToken = persisted.refreshToken;
      this.user = persisted.user;
    },
    persist() {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          accessToken: this.accessToken,
          refreshToken: this.refreshToken,
          user: this.user
        } satisfies PersistedAuthState)
      );
    },
    applyAuth(payload: AuthPayload) {
      this.accessToken = payload.accessToken;
      this.refreshToken = payload.refreshToken;
      this.user = payload.user;
      this.persist();
    },
    clearAuth() {
      this.accessToken = null;
      this.refreshToken = null;
      this.user = null;
      localStorage.removeItem(STORAGE_KEY);
    },
    async sendSmsCode(phone: string, scene: SmsScene) {
      return sendSmsCodeApi(normalizePhone(phone), scene);
    },
    async register(phone: string, smsCode: string, password: string) {
      return registerAccountApi(normalizePhone(phone), smsCode, password);
    },
    async loginWithPassword(phone: string, password: string) {
      const payload = await loginWithPasswordApi(normalizePhone(phone), password);
      this.applyAuth(payload);
      return payload;
    },
    async loginWithSms(phone: string, smsCode: string) {
      const payload = await loginWithSmsApi(normalizePhone(phone), smsCode);
      this.applyAuth(payload);
      return payload;
    },
    async refreshSession(): Promise<string | null> {
      if (!this.refreshToken) {
        return null;
      }

      try {
        const payload = await refreshAuthApi(this.refreshToken);
        this.applyAuth(payload);
        return payload.accessToken;
      } catch {
        this.clearAuth();
        return null;
      }
    },
    async restoreCurrentUser() {
      if (!this.isAuthenticated) {
        return;
      }

      try {
        this.user = await fetchCurrentUser();
        this.persist();
      } catch {
        this.clearAuth();
      }
    },
    async logout() {
      const refreshToken = this.refreshToken;
      const accessToken = this.accessToken;
      try {
        if (refreshToken || accessToken) {
          await logoutApi(refreshToken, accessToken);
        }
      } finally {
        this.clearAuth();
      }
    }
  }
});
