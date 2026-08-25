declare module "vue-router" {
  interface RouteMeta {
    title?: string;
    requiresAuth?: boolean;
    guestOnly?: boolean;
    permissionCodes?: string[];
    moduleKey?: string;
  }
}

export {};
