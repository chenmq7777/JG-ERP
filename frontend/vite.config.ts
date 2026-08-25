import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";

const apiProxyTarget = process.env.VITE_API_PROXY_TARGET ?? "http://localhost:8081";

export default defineConfig({
  plugins: [vue()],
  build: {
    chunkSizeWarningLimit: 850,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes("node_modules")) {
            return undefined;
          }
          if (id.includes("element-plus")) {
            return "element-plus";
          }
          if (id.includes("vue-router") || id.includes("pinia") || id.includes("/vue/")) {
            return "vue-core";
          }
          if (id.includes("axios")) {
            return "network";
          }
          return "vendor";
        }
      }
    }
  },
  server: {
    host: "0.0.0.0",
    port: 5173,
    proxy: {
      "/api": {
        target: apiProxyTarget,
        changeOrigin: true
      }
    }
  }
});
